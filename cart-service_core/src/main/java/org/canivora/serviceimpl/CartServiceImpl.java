package org.canivora.serviceimpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.CartConstant;
import org.canivora.constant.CartConstant_Ar;
import org.canivora.dto.AddCartDto;
import org.canivora.dto.AddressDto;
import org.canivora.dto.CartItemDto;
import org.canivora.dto.CatelogRuleDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.booking.CheckoutRequestDTO;
import org.canivora.dto.master.ChannelDto;
import org.canivora.dto.master.CoreConfigDto;
import org.canivora.dto.master.FlatRateDto;
import org.canivora.dto.product.ProductOrderedInventoryDto;
import org.canivora.dto.shipping.RateCalculationDto;
import org.canivora.entity.CartEntity;
import org.canivora.entity.CartItemEntity;
import org.canivora.enums.Error;
import org.canivora.enums.*;
import org.canivora.exception.CustomGlobalException;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.CartMapper;
import org.canivora.mapper.CartNewMapper;
import org.canivora.repository.CartItemRepository;
import org.canivora.repository.CartRepository;
import org.canivora.service.CartService;
import org.canivora.service.integration.BookingService;
import org.canivora.service.integration.MasterService;
import org.canivora.service.integration.ProductService;
import org.canivora.service.integration.ShippingService;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.CommonUtils;
import org.canivora.utils.MessageUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@Slf4j
@RequiredArgsConstructor
@Service
@Validated
public class CartServiceImpl implements CartService{
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final MasterService masterService;
    private final ShippingService shippingService;
    private final BookingService bookingService;
    private final ProductService productService;
    private final CatelogRuleServiceImpl catalogRuleService;
    private final MessageUtil messageUtil;

    @Override
    public RequestWrapperDTO<AddCartDto, AddCartDto> addCart(AddCartDto cartDto) {
        try {
            if (isCartDtoInvalidToCreate(cartDto)){
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.CART.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
            CartEntity existCartEntity=cartRepository.findByUserId(cartDto.getUserId());
            if (!CommonUtil.isNullOrEmpty(existCartEntity) && !CommonUtil.isNullOrEmpty(existCartEntity.getCartItem())){
                throw new DuplicateRecordException(Error.ERROR_DUPLICATE_REQUEST.getDescription());
            }
             ChannelDto channelDto=null;
            if (!CommonUtil.isNullOrEmpty(cartDto.getChannelId())){
                channelDto= masterService.getChannelById(cartDto.getChannelId());
            }else {
                channelDto= masterService.getDefaultChannel();
            }
            if (CommonUtil.isNullOrEmpty(channelDto)){
                log.error("No Channel found ");
            }
            CartEntity savedCartEntity= cartRepository.save(CartMapper.mapToCartEntity(cartDto, channelDto, existCartEntity));
            AddCartDto cartDto1= CartMapper.mapToAddCartDto(savedCartEntity);
            cartDto1.getCartItems().stream().map(CartItemDto::getProduct).collect(Collectors.toList());
            cartDto.getCartItems().stream().forEach(orderItemMap ->{
            	if (!CommonUtil.isNullOrEmpty(orderItemMap.getProductType()) && "Booking".equalsIgnoreCase(orderItemMap.getProductType())){
            		CheckoutRequestDTO request = new CheckoutRequestDTO();
            		request.setBookingId(orderItemMap.getCheckoutResponse().getBookingId());
            		request.setSlotIds(orderItemMap.getCheckoutResponse().getSlotIds());
            		request.setDate(orderItemMap.getCheckoutResponse().getDate());
            		request.setCartId(savedCartEntity.getCartId());
	            	bookingService.checkoutBooking(request, cartDto.getUserId());
            	}
            });
            return CommonRequestWrapperUtil.buildRequestWrapper(cartDto, ReqResConstant.CART.getDescription(), cartDto1,
                    ReqResConstant.CART.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, cartDto.getLocale().equalsIgnoreCase("EN")
                    		?CartConstant.ADDED_CART_SUCCESS_MSG:CartConstant_Ar.ADDED_CART_SUCCESS_MSG));
            }catch (DuplicateRecordException e){
            	e.printStackTrace();
                 throw new DuplicateRecordException(Error.ERROR_DUPLICATE_REQUEST.getDescription());
            }catch (CustomGlobalException ex){
             	throw new CustomGlobalException(ex.getCode(), ex.getMessage(), ex.getHttpStatus());
        }
    }

    @Override
    public RequestWrapperDTO<String, AddCartDto> getCartsByUserIdAndCurrency(String userId, String currencyCode, String locale) {
        try {
            CartEntity cartEntity=cartRepository.findByUserId(userId);
            if (CommonUtil.isNullOrEmpty(cartEntity)){
                throw new RecordNotFoundException(CartConstant.RECORD_DOES_NOT_EXIST);
            }
            RequestWrapperDTO<Object, List<CatelogRuleDto>> response  = null;
            List<CatelogRuleDto> promotionList = null;
            try {
              response = catalogRuleService.getAllCatelogRuleBetweenCurrentDate(LocalDateTime.now());
              promotionList = response.getResponse().get(ReqResConstant.CATELOG_RULE.getDescription());
            }
            catch (Exception e)
            {
            	response = null;
            	promotionList = null;
            }

        return CommonRequestWrapperUtil.buildRequestWrapper(userId, ReqResConstant.CART.getDescription(),
                CartMapper.mapToAddCartWithCurrency(cartEntity, currencyCode, locale, promotionList, null),
                ReqResConstant.CART.getDescription(),
                CommonUtils.getStatus(HttpStatus.OK, locale.equalsIgnoreCase("EN")
                		?CartConstant.ADDED_CART_SUCCESS_MSG:CartConstant_Ar.ADDED_CART_SUCCESS_MSG));
        } catch (RecordNotFoundException e)
        {
             throw new RecordNotFoundException(e.getMessage());
        }
    }
    @Override
    public RequestWrapperDTO<String, Object> deleteCartById(String cartId) {
        try {
            if (StringUtils.isBlank(cartId) || isCartIdValid(cartId)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
            cartRepository.findById(cartId) .orElseThrow(RecordNotFoundException::new);
            cartRepository.deleteById(cartId);
            return CommonRequestWrapperUtil.buildRequestWrapper(cartId, ReqResConstant.CART.getDescription(),
                    null, ReqResConstant.CART.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.DELETED_CART_SUCCESS_MSG));
         } catch (Exception e)
        {
        	 e.printStackTrace();
            throw new CustomGlobalException(Error.ERROR_DELETE.getCode(), e.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<AddCartDto, AddCartDto> updateCart(AddCartDto cartDto) {
        try {
            if (!CommonUtil.isNullOrEmpty(cartDto.getUserId())){
                List<CartItemDto> cartItemDtos =cartDto.getCartItems().stream()
                        .filter(cartItemDto -> cartItemDto.getProductId()!=null).collect(Collectors.toList());
                cartDto.setCartItems(cartItemDtos);
                
                    CartEntity cartEntity = cartRepository.findByUserId(cartDto.getUserId());
                    if (CommonUtil.isNullOrEmpty(cartEntity)){
                        throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
                    }
                
                 CartEntity cartEntity1= CartNewMapper.updateToCart(cartDto, cartEntity);
                 CartEntity savedCart=cartRepository.save(cartEntity1);
                 cartDto.getCartItems().forEach(orderItemMap ->{
                 	if (!CommonUtil.isNullOrEmpty(orderItemMap.getProductType()) && "Booking".equalsIgnoreCase(orderItemMap.getProductType())){
                 		CheckoutRequestDTO request = new CheckoutRequestDTO();
                		request.setBookingId(orderItemMap.getCheckoutResponse().getBookingId());
                		request.setSlotIds(orderItemMap.getCheckoutResponse().getSlotIds());
                		request.setDate(orderItemMap.getCheckoutResponse().getDate());
                		request.setCartId(savedCart.getCartId());
    	            	bookingService.checkoutBooking(request, cartDto.getUserId());
                 	}
                 });
                return CommonRequestWrapperUtil.buildRequestWrapper(cartDto, ReqResConstant.CART.getDescription(),
                        CartMapper.mapToAddCartDto(savedCart), ReqResConstant.CART.getDescription(),
                        CommonUtils.getStatus(HttpStatus.OK, cartDto.getLocale().equalsIgnoreCase("EN")
                        		?CartConstant.UPDATED_CART_SUCCESS_MSG:CartConstant_Ar.UPDATED_CART_SUCCESS_MSG));
             }
            return CommonRequestWrapperUtil.buildRequestWrapper(cartDto, ReqResConstant.CART.getDescription(),
                    null, ReqResConstant.CART.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, cartDto.getLocale().equalsIgnoreCase("EN")
                    		?CartConstant.UPDATED_CART_FAILED_MSG:CartConstant_Ar.UPDATED_CART_FAILED_MSG));
        } catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
        } catch (CustomGlobalException e)
        {
            throw new CustomGlobalException(e.getCode(), e.getMessage());
        }
     }

    @Override
    public RequestWrapperDTO<String, Object> deleteCartByCartIdAndProductId(String cartId, String productId) {
        try {
            CartEntity cartEntity=cartRepository.findById(cartId).orElseThrow(RecordNotFoundException::new);

            if (StringUtils.isBlank(cartId) || isCartIdValid(cartId)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
            CartItemEntity cartItemEntity = cartItemRepository.findByCartCartIdAndProductId(cartId, productId).
                    orElseThrow(RecordNotFoundException::new);

            cartItemRepository.deleteById(cartItemEntity.getCartItemId());

            BigDecimal totalTaxAmount = cartEntity.getCartItem().stream()
                    .filter(taxAmount -> taxAmount.getTaxAmount() != null && taxAmount.getTaxAmount().compareTo(BigDecimal.ZERO) > 0)
                    .map(CartItemEntity::getTaxAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalTaxAmount.compareTo(BigDecimal.ZERO)>0){
                cartEntity.setTaxTotal(totalTaxAmount);
                cartEntity.setBaseTaxTotal(totalTaxAmount);
                cartEntity.setBaseTaxTotal(totalTaxAmount);
            }else {
                cartEntity.setTaxTotal(BigDecimal.ZERO);
                cartEntity.setBaseTaxTotal(BigDecimal.ZERO);
                cartEntity.setBaseTaxTotal(BigDecimal.ZERO);
            }
            BigDecimal grandTotal = cartEntity.getCartItem().stream()
                    .map(CartItemEntity::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (!CommonUtil.isNullOrEmpty(grandTotal )){
                cartEntity.setGrandTotal(grandTotal.add(cartEntity.getTaxTotal()));
                cartEntity.setBaseGrandTotal(grandTotal.add(cartEntity.getTaxTotal()));
                cartEntity.setBaseSubTotal(grandTotal);
                cartEntity.setSubTotal(grandTotal);
            }else {
                cartEntity.setGrandTotal(BigDecimal.ZERO);
                cartEntity.setBaseGrandTotal(BigDecimal.ZERO);
                cartEntity.setBaseSubTotal(BigDecimal.ZERO);
                cartEntity.setSubTotal(BigDecimal.ZERO);
            }
            if (!CommonUtil.isNullOrEmpty(cartEntity.getCartItem())){
                cartEntity.setItemsQty(BigDecimal.valueOf(cartEntity.getCartItem().size()));
                cartEntity.setItemsCount(cartEntity.getCartItem().size());

            }else {
                cartEntity.setItemsQty(BigDecimal.ZERO);
                cartEntity.setItemsCount(0);
            }

            CartEntity saveCartEntity=cartRepository.save(cartEntity);

            return CommonRequestWrapperUtil.buildRequestWrapper(cartId, ReqResConstant.CART.getDescription(),
                    CartMapper.mapToAddCartDto(saveCartEntity), ReqResConstant.CART.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.DELETED_CART_ITEM_SUCCESS_MSG));
        } catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_DELETE.getCode(), Error.ERROR_DELETE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, AddCartDto> getCartByCartIdAndCityId(String cartId, String cityId,	String currencyCode, String coreConfigId) {
        try {
            CartEntity cartEntity=cartRepository.findById(cartId).orElse(null);
            if (CommonUtil.isNullOrEmpty(cartEntity)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            CoreConfigDto coreConfigRecord = masterService.getCoreConfigById(coreConfigId);
            assert cartEntity != null;
            AddCartDto cartDto =  CartMapper.mapToAddCartWithCurrency(cartEntity, currencyCode, null, null, null);
            if (!CommonUtil.isNullOrEmpty(cartDto) && coreConfigRecord.getCode().contains("sales.shippingMethods.emirates")){
                RateCalculationDto rateCalculationDto=new RateCalculationDto();
                rateCalculationDto.setCalculationCurrencyCode(currencyCode);
                rateCalculationDto.setDestinationCity(cityId);
                Double totalWeight = cartDto.getCartItems().stream()
                        .filter(Objects::nonNull)
                        .mapToDouble(item -> Optional.ofNullable(item.getWeight()).orElse(10.0))
                        .sum();
                rateCalculationDto.setWeight(String.valueOf(totalWeight));
                int vendorCount=1;
                Set<String> vendorId= cartDto.getCartItems().stream().map(CartItemDto::getVendorId).collect(Collectors.toSet());
                if (!CommonUtil.isNullOrEmpty(vendorId)){
                    vendorCount = vendorCount * vendorId.size();
                }
                RateCalculationDto rateCalculationDto1= shippingService.calculatePriceRate(rateCalculationDto);
                if (!CommonUtil.isNullOrEmpty(rateCalculationDto1)){
                    BigDecimal totalPrice = new BigDecimal(rateCalculationDto1.getTotalPrice());
                    cartDto.setShippingAmount(totalPrice.multiply(BigDecimal.valueOf(vendorCount)));
                    cartDto.setGrandTotal(cartDto.getGrandTotal().add(cartDto.getShippingAmount()));
                }
            }
            if (!CommonUtil.isNullOrEmpty(cartDto) && coreConfigRecord.getCode().contains("sales.shippingMethods.flatRate")){

                FlatRateDto flatRateDto=masterService.getFlatRateByCityName(cityId);
                if (CommonUtil.isNullOrEmpty(flatRateDto)){
                    cartDto.setShippingAmount(BigDecimal.ZERO);
                }
                if (flatRateDto.getFlatType().equals(FlatRateType.ORDER)){
                    cartDto.setShippingAmount(flatRateDto.getRate());
                    cartDto.setGrandTotal(cartDto.getGrandTotal().add(cartDto.getShippingAmount()));
                    cartDto.setFlatType(flatRateDto.getFlatType());
                }else {
                    BigDecimal bigDecimal=flatRateDto.getRate().multiply(BigDecimal.valueOf(cartDto.getCartItems().size()));
                    if (!CommonUtil.isNullOrEmpty(bigDecimal)){
                        cartDto.setShippingAmount(bigDecimal);
                        cartDto.setFlatType(flatRateDto.getFlatType());
                        cartDto.setGrandTotal(cartDto.getGrandTotal().add(cartDto.getShippingAmount()));
                    }
                }
            }
            if (!CommonUtil.isNullOrEmpty(cartDto.getShippingAmount()) || !CommonUtil.isNullOrEmpty(cartEntity.getShippingAmount())){
                cartEntity.setShippingAmount(cartDto.getShippingAmount());
                cartEntity.setFlatType(cartDto.getFlatType());
                cartEntity.setGrandTotal(cartDto.getGrandTotal());
                cartRepository.save(cartEntity);
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(cartId, ReqResConstant.CART.getDescription(),
                    cartDto  , ReqResConstant.CART.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS));
        } catch (Exception e)
        {
             throw new RecordNotFoundException(e.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<String, AddCartDto> getCartByCartId(String cartId, String currencyCode) {
        try {
            CartEntity cartEntity=cartRepository.findById(cartId).orElse(null);
            if (CommonUtil.isNullOrEmpty(cartEntity)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            assert cartEntity != null;
            return CommonRequestWrapperUtil.buildRequestWrapper(cartId, ReqResConstant.CART.getDescription(),
                    CartNewMapper.mapToAddCartDto(cartEntity, currencyCode), ReqResConstant.CART.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<AddressDto, AddCartDto> fedexShipmentAmount(AddressDto addressDto) {
        try {

            if (addressDto.getCountry().equals("AE")){
            	if ("EN".equalsIgnoreCase(addressDto.getLocale())) {
            		throw new RecordNotFoundException(CartConstant.FEDEX_DELIVEREY_NOT_AVAILABLE);
            	} else if ("AR".equalsIgnoreCase(addressDto.getLocale())) {
            		throw new RecordNotFoundException(CartConstant_Ar.FEDEX_DELIVEREY_NOT_AVAILABLE_AR);
            	}
            }
            CartEntity cartEntity=cartRepository.findById(addressDto.getCartId()).orElse(null);
            if (CommonUtil.isNullOrEmpty(cartEntity)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            assert cartEntity != null;
            AddCartDto cartDto = CartMapper.mapToAddCartWithCurrency(cartEntity, addressDto.getCurrencyCode(), null, null, null);
            // CartMapper.mapToCartDetailsDto(cartEntity);
            if (CommonUtil.isNullOrEmpty(cartDto)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            List<RateCalculationDto> entityList = cartEntity.getCartItem()
                    .stream()
                    .filter(Objects::nonNull)
                    .map(cartItem -> {
                        addressDto.setUserId(cartItem.getVendorId());
                        return shippingService.calculateFedexPriceRate(addressDto);
                    })
                    .collect(Collectors.toList());

            if (CommonUtil.isNullOrEmpty(entityList)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            BigDecimal totalAmount = entityList.stream()
                    .map(rateCalculationDto -> {
                        String totalPriceStr = rateCalculationDto.getTotalPriceAED();
                        // Convert the String to BigDecimal
                        return new BigDecimal(totalPriceStr);
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            RateCalculationDto rateCalculationDto=new RateCalculationDto();
            rateCalculationDto.setCalculationCurrencyCode("AED");
            rateCalculationDto.setTotalPrice(totalAmount.toString());

            if (!CommonUtil.isNullOrEmpty(rateCalculationDto.getTotalPrice())){
                BigDecimal totalPrice = new BigDecimal(rateCalculationDto.getTotalPrice());
                cartDto.setShippingAmount(totalPrice);
                cartDto.setGrandTotal(cartDto.getGrandTotal().add(cartDto.getShippingAmount()));
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(addressDto, ReqResConstant.CART.getDescription(),
                    cartDto, ReqResConstant.CART.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, addressDto.getLocale().equalsIgnoreCase("EN")
                    		?CartConstant.SUCCESS:CartConstant_Ar.SUCCESS));
        } catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(e.getMessage());
        }
    }


    private boolean isCartDtoInvalidToCreate(AddCartDto cartDto) {
        return cartDto == null  || CommonUtil.isNullOrEmpty(cartDto.getUserId()) || CommonUtil.isNullOrEmpty(cartDto.getIsGuest()) ||
                CommonUtil.isNullOrEmpty(cartDto.getCartItems());
    }

    private boolean isCartIdValid(String cart) {
        return !StringUtils.contains(cart, SequencePrefix.CRT.toString());
    }

	@Override
	public RequestWrapperDTO<String, String> validateProductQuantity(String productId, int productQty,
			int quantity) {
		try {
			ProductOrderedInventoryDto productOrderedInventoryDto = productService.findOrderedProductQuantity(productId);
			int productReserve = CommonUtil.isNullOrEmpty(productOrderedInventoryDto) ? 0 
					: productOrderedInventoryDto.getQuantity().intValue();
	        int productCount = productQty - productReserve;
	        boolean isEquals=false;
	        if (productCount == quantity){
	            isEquals=true;
	        }
	
	        if (productCount < quantity && !isEquals) {
	            throw new CustomGlobalException(Error.ERROR_INVALID_PRODUCT_QTY.getCode(),
	                    Error.ERROR_INVALID_PRODUCT_QTY.getDescription());
	        }
	        return CommonRequestWrapperUtil.buildRequestWrapper(null, ReqResConstant.CART.getDescription(),
                    "Product Quantity Available", ReqResConstant.CART.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS));
		}catch (CustomGlobalException e)
        {
            throw new CustomGlobalException(e.getCode(), e.getMessage());
        }
		
	}

}