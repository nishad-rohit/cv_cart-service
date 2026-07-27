package org.canivora.mapper;

import lombok.RequiredArgsConstructor;
import org.canivora.constant.CartConstant;
import org.canivora.dto.AddCartDto;
import org.canivora.dto.CartItemDto;
import org.canivora.dto.CatelogRuleDto;
import org.canivora.dto.master.ChannelDto;
import org.canivora.dto.master.CurrencyExchangeDto;
import org.canivora.dto.master.TaxRateDto;
import org.canivora.dto.product.ProductCustomerGroupPriceDto;
import org.canivora.dto.product.ProductDto;
import org.canivora.dto.product.ProductOrderedInventoryDto;
import org.canivora.dto.user.UserShopDto;
import org.canivora.entity.CartEntity;
import org.canivora.entity.CartItemEntity;
import org.canivora.entity.CartItemInventoryEntity;
import org.canivora.entity.CartRuleEntity;
import org.canivora.enums.Error;
import org.canivora.enums.ProductType;
import org.canivora.exception.CustomGlobalException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.service.integration.BookingService;
import org.canivora.service.integration.MasterService;
import org.canivora.service.integration.ProductService;
import org.canivora.service.integration.UserService;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.CommonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CartMapper {
     private static MasterService masterService;
    private static ProductService productService;
    private static BookingService bookingService;
    private static UserService userService;

    @Autowired
    public CartMapper(MasterService masterService, ProductService productService, BookingService bookingService, UserService userService){
         CartMapper.masterService=masterService;
        CartMapper.productService=productService;
        CartMapper.bookingService=bookingService;
        CartMapper.userService=userService;
    }

    public static CartEntity mapToCartEntity(AddCartDto cartDto, ChannelDto channelDto, CartEntity existCartEntity){
        CartEntity cartEntity=null;
        if (CommonUtil.isNullOrEmpty(existCartEntity)){
            cartEntity=new CartEntity();
        }else {
            cartEntity=existCartEntity;
        }
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        cartEntity.setCreatedAt(createdAt);
        cartEntity.setUpdatedAt(createdAt);
        cartEntity.setCreatedBy(cartDto.getUserId());
        cartEntity.setUpdatedBy(cartDto.getUserId());
        cartEntity.setUserId(cartDto.getUserId());
        cartEntity.setIsGuest(cartDto.getIsGuest());
        cartEntity.setIsGift(cartDto.getIsGift());
        if (!CommonUtil.isNullOrEmpty(cartDto.getCartCurrencyCode())){
            cartEntity.setCartCurrencyCode(cartDto.getCartCurrencyCode());
        }else {
            cartEntity.setCartCurrencyCode(channelDto.getBaseCurrency());
            cartEntity.setBaseCurrencyCode(channelDto.getBaseCurrency());
        }
        cartEntity.setCartItem(mapToCartItemEntity(cartEntity, cartDto));
        cartEntity.setItemsCount(cartEntity.getCartItem()
                .stream()
                        .filter(cartItemEntity -> cartItemEntity.getProductId()!=null)
                .mapToInt(CartItemEntity::getQuantity).sum());
        cartEntity.setItemsQty(BigDecimal.valueOf(cartDto.getCartItems().size()));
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
                .map(CartItemEntity::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (!CommonUtil.isNullOrEmpty(grandTotal)){
            cartEntity.setGrandTotal(grandTotal.add(totalTaxAmount));
            cartEntity.setBaseGrandTotal(grandTotal.add(totalTaxAmount));
            cartEntity.setBaseSubTotal(grandTotal);
            cartEntity.setSubTotal(grandTotal);
        }else {
            cartEntity.setGrandTotal(BigDecimal.ZERO);
            cartEntity.setBaseGrandTotal(BigDecimal.ZERO);
            cartEntity.setBaseSubTotal(BigDecimal.ZERO);
            cartEntity.setSubTotal(BigDecimal.ZERO);
        }
        ChannelDto channelDetails=masterService.getDefaultChannel();
        if (!CommonUtil.isNullOrEmpty(channelDetails)){
            cartEntity.setBaseCurrencyCode(channelDetails.getBaseCurrency());
            cartEntity.setGlobalCurrencyCode(channelDetails.getBaseCurrency());
            cartEntity.setChannelCurrencyCode(channelDetails.getBaseCurrency());
        }
        if (!CommonUtil.isNullOrEmpty(cartDto.getChannelId())){
            cartEntity.setChannelId(cartDto.getChannelId());
        }else {
            cartEntity.setChannelId(channelDetails.getChannelId());
        }
        return cartEntity;
    }

    public static List<CartItemEntity> mapToCartItemEntity(CartEntity savedCartEntity, AddCartDto cartDto) {
      return   cartDto.getCartItems().stream()
              .filter(cartItemDto -> cartItemDto.getProductId()!=null)
              .map(cartItem -> {
            ProductDto productDto=productService.findProductById(cartItem.getProductId(), cartDto.getLocale());
                  if (CommonUtil.isNullOrEmpty(productDto)){
                      throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), CartConstant.ADDED_CART_FAILED_MSG);
                  }
                  if (productDto.getProductType().equals(ProductType.CONFIGURAL)){
                      throw new CustomGlobalException(Error.ERROR_INVALID_TYPE.getCode(), CartConstant.PRODUCT_TYPE);
                  }
          if (!CommonUtil.isNullOrEmpty(cartItem) && !CommonUtil.isNullOrEmpty(productDto)){
              ProductOrderedInventoryDto productOrderedInventoryDto= productService.findOrderedProductQuantity(cartItem.getProductId());
              if (!CommonUtil.isNullOrEmpty(productOrderedInventoryDto) &&
                      productDto.getProductQty() - productOrderedInventoryDto.getQuantity() < cartItem.getQuantity() ){
                       throw new CustomGlobalException(Error.ERROR_INVALID_PRODUCT_QTY.getCode(), Error.ERROR_INVALID_PRODUCT_QTY.getDescription());
               }
                CartItemEntity cartItemEntity=new CartItemEntity();
                cartItemEntity.setCart(savedCartEntity);
                Date in = new Date();
                LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
                cartItemEntity.setQuantity(cartItem.getQuantity());
                cartItemEntity.setSku(productDto.getSku());
                cartItemEntity.setType(productDto.getProductType().name());
                cartItemEntity.setProductName(productDto.getName());
                cartItemEntity.setCouponCode("");
                cartItemEntity.setIsGuestCheckOut(productDto.getIsGuestCheckOut());
                cartItemEntity.setLocale(cartDto.getLocale());
                if (!CommonUtil.isNullOrEmpty(cartItem.getWeight())) {
                    cartItemEntity.setWeight(cartItem.getWeight());
                     cartItemEntity.setTotalWeight(cartItem.getWeight() * (double) cartItem.getQuantity());
                    cartItemEntity.setBaseTotalWeight(cartItemEntity.getTotalWeight());
                  }
                 cartItemEntity.setCreatedAt(createdAt);
                cartItemEntity.setDescription(productDto.getDescription());
              //  cartItemEntity.setIsGuestCheckOut(cartItem.getIsGuestCheckOut());
                cartItemEntity.setProductId(cartItem.getProductId());
                cartItemEntity.setVendorId(cartItem.getVendorId());
                if (!CommonUtil.isNullOrEmpty(productDto.getProductImageUrl())){
                    cartItemEntity.setProductImageUrl(productDto.getProductImageUrl().get(0));
                }
              cartItemEntity.setVendorShopName(productDto.getVendorShopName());
              if (CommonUtil.isNullOrEmpty(productDto.getVendorShopName())){
                    UserShopDto userShopDto = userService.getUserShopById(productDto.getVendorId());
                    if (!CommonUtil.isNullOrEmpty(userShopDto)){
                        cartItemEntity.setVendorShopName(userShopDto.getShopTitle());
                    }
                }
                ChannelDto channelDetails=masterService.getDefaultChannel();
                BigDecimal totalAmount=BigDecimal.ZERO;
                if (!CommonUtil.isNullOrEmpty(channelDetails) && !CommonUtil.isNullOrEmpty(savedCartEntity.getCartCurrencyCode())){
                         if (!CommonUtil.isNullOrEmpty(productDto.getSpecialPrice())  && productDto.getSpecialPrice().
                                compareTo(BigDecimal.ZERO)>0) {
                            CurrencyExchangeDto taxRateDto=masterService.convertCurrency(channelDetails.getBaseCurrency(),
                                    cartDto.getCartCurrencyCode(), productDto.getSpecialPrice());
                            if (!CommonUtil.isNullOrEmpty(taxRateDto)){
                                totalAmount=taxRateDto.getRate().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
                                cartItemEntity.setPrice(taxRateDto.getRate());
                                cartItemEntity.setBasePrice(taxRateDto.getRate());
                                cartItemEntity.setDiscountAmount(taxRateDto.getRate());
                                cartItemEntity.setBaseDiscountAmount(taxRateDto.getRate());
                            }
                        }else {
                            CurrencyExchangeDto taxRateDto=masterService.convertCurrency(channelDetails.getBaseCurrency(),
                                    savedCartEntity.getCartCurrencyCode(), productDto.getPrice());
                            if (!CommonUtil.isNullOrEmpty(taxRateDto)){
                                totalAmount=taxRateDto.getRate().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
                                cartItemEntity.setPrice(taxRateDto.getRate());
                                cartItemEntity.setBasePrice(taxRateDto.getRate());
                            }
                        }
                }
                if (!CommonUtil.isNullOrEmpty(productDto.getTaxCategory())){
                    TaxRateDto taxRateDto= masterService.findTaxByCategoryName(productDto.getTaxCategory());
                    if (!CommonUtil.isNullOrEmpty(taxRateDto)){
                        cartItemEntity.setTaxPercent(taxRateDto.getTaxRate());
                         BigDecimal percentageAmount= totalAmount.multiply(taxRateDto.getTaxRate())
                                 .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_DOWN);
                         cartItemEntity.setTaxAmount(percentageAmount);
                        cartItemEntity.setBaseTaxAmount(percentageAmount);
                        cartItemEntity.setTaxPercent(taxRateDto.getTaxRate());
                        savedCartEntity.setTaxTotal(cartItemEntity.getTaxAmount());
                    }else {
                        cartItemEntity.setTaxAmount(BigDecimal.ZERO);
                        cartItemEntity.setBaseTaxAmount(BigDecimal.ZERO);
                        cartItemEntity.setTaxPercent(BigDecimal.ZERO);
                        savedCartEntity.setTaxTotal(BigDecimal.ZERO);
                    }
                }else {
                    cartItemEntity.setTaxAmount(BigDecimal.ZERO);
                    cartItemEntity.setBaseTaxAmount(BigDecimal.ZERO);
                    cartItemEntity.setTaxPercent(BigDecimal.ZERO);
                    savedCartEntity.setTaxTotal(BigDecimal.ZERO);
                }
                 cartItemEntity.setTotal(totalAmount);
                cartItemEntity.setBaseTotal(cartItemEntity.getTotal());
                cartItemEntity.setDiscountPercent(BigDecimal.valueOf(0));
                cartItemEntity.setDiscountAmount(BigDecimal.valueOf(0));
                cartItemEntity.setBaseDiscountAmount(BigDecimal.valueOf(0));
                cartItemEntity.setCustomPrice(BigDecimal.valueOf(0));
                cartItemEntity.setTaxCategoryId(cartItem.getTaxCategory());
                cartItemEntity.setCartItemInventory(Collections.singletonList(mapToCartItemInventoryEntity(cartItemEntity, cartItem, productDto)));
                return cartItemEntity;
            }
          return null;
      }).collect(Collectors.toList());
    }
    public static CartItemInventoryEntity mapToCartItemInventoryEntity(CartItemEntity savedCartItemEntity,
                                                                       CartItemDto cartDto, ProductDto productDto) {
        CartItemInventoryEntity cartItemInventoryEntity=new CartItemInventoryEntity();
        cartItemInventoryEntity.setCartItem(savedCartItemEntity);
        cartItemInventoryEntity.setQty(cartDto.getQuantity());
        cartItemInventoryEntity.setInventorySourceId(productDto.getInventorySourceId());
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        cartItemInventoryEntity.setCreatedAt(createdAt);
        cartItemInventoryEntity.setUpdatedAt(createdAt);
        return cartItemInventoryEntity;
    }
    public static AddCartDto mapToAddCartDto(CartEntity cartEntity) {
        AddCartDto cartDto=new AddCartDto();
        cartDto.setUserId(cartEntity.getUserId());
        cartDto.setCartId(cartEntity.getCartId());
        cartDto.setIsGift(cartEntity.getIsGift());
        cartDto.setIsGuest(cartEntity.getIsGuest());
        cartDto.setCartCurrencyCode(cartEntity.getCartCurrencyCode());
        cartDto.setChannelId(cartEntity.getChannelId());
         cartDto.setCartItems(cartEntity.getCartItem().stream().map(cartItem -> {
             ProductDto productDto=productService.findProductById(cartItem.getProductId(), cartItem.getLocale());
            CartItemDto dto=new CartItemDto();
             dto.setIsGuestCheckOut(productDto.getIsGuestCheckOut());
             dto.setReserveQty(productDto.getReserveQty());
             dto.setProductId(cartItem.getProductId());
            dto.setPrice(cartItem.getPrice());
            dto.setProductName(cartItem.getProductName());
            dto.setSku(cartItem.getSku());
            dto.setType(cartItem.getType());
            dto.setQuantity(cartItem.getQuantity());
            dto.setProductQty(productDto.getProductQty());
            dto.setVendorId(cartItem.getVendorId());
            dto.setVendorShopName(cartItem.getVendorShopName());
            dto.setTaxAmount(cartItem.getTaxAmount());
            dto.setTotalAmount(cartItem.getTotal());
             dto.setProductImageUrl(cartItem.getProductImageUrl());
             dto.setTaxPercent(cartItem.getTaxPercent().intValue());
             dto.setProductImageUrl(cartItem.getProductImageUrl());
             dto.setDiscountPrice(cartItem.getDiscountAmount());
             setDiscountPrice(cartItem, productDto, dto);

             dto.setProductType(cartItem.getType());
             return dto;
        }).sorted(Comparator.comparing(CartItemDto::getProductId)).collect(Collectors.toList()));
        BigDecimal totalDiscountPrice = cartDto.getCartItems().stream()
                .map(cartItem -> Optional.ofNullable(cartItem.getDiscountPrice()).orElse(BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cartDto.setDiscountPrice(totalDiscountPrice);
        cartDto.setCartCurrencyCode(cartEntity.getCartCurrencyCode());
        cartDto.setChannelId(cartEntity.getChannelId());
        cartDto.setTaxTotal(cartEntity.getTaxTotal());
        cartDto.setSubTotal(cartEntity.getSubTotal());
        cartDto.setGrandTotal(cartEntity.getSubTotal().add(cartDto.getTaxTotal()));
         return cartDto;
     }

    public static AddCartDto mapToAddCartWithCurrency(CartEntity cartEntity, String currency){
        return mapToAddCartWithCurrency(cartEntity, currency, null, null, null);
    }

    public static AddCartDto mapToAddCartWithCurrency(CartEntity cartEntity, String currency, String locale
    		, List<CatelogRuleDto> promotionList, CartRuleEntity cartRuleEntity) {
        AddCartDto cartDto = new AddCartDto();
        cartDto.setUserId(cartEntity.getUserId());
        cartDto.setCartId(cartEntity.getCartId());
        cartDto.setIsGift(cartEntity.getIsGift());
        cartDto.setIsGuest(cartEntity.getIsGuest());
        cartDto.setCartCurrencyCode(currency);
        BigDecimal exchangeRate;
        String cartCurrencyCode = CommonUtil.isNullOrEmpty(cartDto.getCartCurrencyCode()) ?
                cartEntity.getCartCurrencyCode() : cartDto.getCartCurrencyCode();
        CurrencyExchangeDto exchangeRateDto = masterService.convertCurrency(cartEntity.getCartCurrencyCode(), cartCurrencyCode, BigDecimal.ONE);
        exchangeRate = exchangeRateDto.getRate();
        cartDto.setCartItems(cartEntity.getCartItem().stream()
                .map(cartItem -> mapCartItem(cartItem, exchangeRate, locale, cartEntity,
                        promotionList, cartRuleEntity, currency))
                .sorted(Comparator.comparing(CartItemDto::getProductId))
                .collect(Collectors.toList()));
        if (!CommonUtil.isNullOrEmpty(cartDto.getCartItems())){
            BigDecimal taxAmount = cartDto.getCartItems().stream()
                    .map(cartItem -> Optional.ofNullable(cartItem.getTaxAmount()).orElse(BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal subTotal = cartDto.getCartItems().stream()
                    .map(cartItem -> Optional.ofNullable(cartItem.getTotalAmount()).orElse(BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalDiscountPrice = cartDto.getCartItems().stream()
                    .map(cartItem -> Optional.ofNullable(cartItem.getDiscountPrice()).orElse(BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal promotionDiscountAmount = cartDto.getCartItems().stream()
                    .map(cartItem -> Optional.ofNullable(cartItem.getPromotionDiscountAmount()).orElse(BigDecimal.ZERO))
                    .findAny().get();
            cartDto.setDiscountPrice(totalDiscountPrice);
            BigDecimal grandTotal = taxAmount.add(subTotal);
            cartDto.setSubTotal(subTotal);
            cartDto.setTaxTotal(taxAmount);
            cartDto.setGrandTotal(grandTotal.subtract(totalDiscountPrice));
            cartDto.setPromotionDiscountAmount(promotionDiscountAmount);
        }

        return cartDto;
    }

    private static CartItemDto mapCartItem(CartItemEntity cartItem, BigDecimal exchangeRate, String locale, CartEntity cart
    		, List<CatelogRuleDto> promotionList, CartRuleEntity cartRuleEntity, String currency) {
    	ProductDto productDto = productService.findProductById(cartItem.getProductId(), locale);
    		CartItemDto dto = new CartItemDto();
    		dto.setProductId(cartItem.getProductId());
            if (!CommonUtil.isNullOrEmpty(productDto.getUrlKey())){
                dto.setUrlKey(productDto.getUrlKey());
            }
        BigDecimal price = BigDecimal.ZERO;
      //  BigDecimal tax = BigDecimal.ZERO;
        if (!CommonUtil.isNullOrEmpty(cart.getCartCurrencyCode()) && !cart.getCartCurrencyCode().equals(currency)){
            price = productDto.getPrice().multiply(exchangeRate);
            if (!CommonUtil.isNullOrEmpty(productDto.getSpecialPrice())){
                price = productDto.getSpecialPrice().multiply(exchangeRate);;
            }
        }else {
            price=productDto.getPrice();
            if (!CommonUtil.isNullOrEmpty(productDto.getSpecialPrice())){
                price = productDto.getSpecialPrice();
            }
        }


     		BigDecimal discountedPrice = price;
    		if (!CommonUtil.isNullOrEmpty(promotionList)) {
    	        CommonUtils.applyPromotionsToProduct(promotionList, productDto, null);
    	    }
    		if (cartRuleEntity != null) {
    		    
    		    // ✅ Check Maximum Quantity Restriction
    		    if (!CommonUtil.isNullOrEmpty(cartRuleEntity.getMaximumQuantity()) &&
    		        cartItem.getQuantity() > cartRuleEntity.getMaximumQuantity()) {
    		    	throw new RecordNotFoundException(CartConstant.COUPON_MAX_QTY_EXCEEDED);
    		    }

    		    // ✅ Check Buy X Quantity Requirement
    		    if (!CommonUtil.isNullOrEmpty(cartRuleEntity.getBuyXQuantity()) &&
    		        cartItem.getQuantity() < cartRuleEntity.getBuyXQuantity()) {
    		    	throw new RecordNotFoundException(CartConstant.COUPON_MIN_QTY_REQUIRED);
    		    }
    		    
    		    // ✅ Apply Discount if Valid
    		    CommonUtils.applyPromotionsToProduct(null, productDto, cartRuleEntity);
    		}

    		// ✅ Set Prices and Promotion
    		dto.setPrice(price);
    		dto.setPromotionAmount(productDto.getPromotionAmount());
    		discountedPrice = (dto.getPromotionAmount() != null) ? dto.getPromotionAmount() : price;
    		dto.setPromotionDiscountAmount(cartRuleEntity != null ? cartRuleEntity.getDiscountAmount() : BigDecimal.ZERO);

    		// ✅ Calculate Total Amount after Discount
    		BigDecimal totalAmount = discountedPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()));
    		dto.setTotalAmount(totalAmount);

    		// ✅ Apply Tax if applicable
    		if (!CommonUtil.isNullOrEmpty(productDto.getTaxCategory())) {
                TaxRateDto taxRateDto = masterService.findTaxByCategoryName(productDto.getTaxCategory());
                if (!CommonUtil.isNullOrEmpty(taxRateDto)) {
                     BigDecimal percentageAmount = totalAmount.multiply(taxRateDto.getTaxRate())
                            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_DOWN);
                    dto.setTaxAmount(percentageAmount);
                }
            }
    		dto.setProductQty(productDto.getProductQty());
    		dto.setProductName(cartItem.getProductName());
    		dto.setSku(cartItem.getSku());
    		dto.setType(cartItem.getType());
    		dto.setQuantity(cartItem.getQuantity());
    		dto.setIsGuestCheckOut(cartItem.getIsGuestCheckOut());
    		dto.setVendorId(cartItem.getVendorId());
            if (!CommonUtil.isNullOrEmpty(cartItem.getVendorShopName())){
                dto.setVendorShopName(cartItem.getVendorShopName());
            }else {
              UserShopDto userShopDto = userService.getUserShopById(cartItem.getVendorId());
              if (!CommonUtil.isNullOrEmpty(userShopDto)){
                  dto.setVendorShopName(userShopDto.getShopTitle());
              }
            }
    		dto.setProductImageUrl(cartItem.getProductImageUrl());
    		dto.setReserveQty(productDto != null ? productDto.getReserveQty() : 0);
    		dto.setProductType(cartItem.getType());

    		// ✅ Handle Booking Details

    		  /*  CheckoutResponseDTO userBookingResponse = bookingService.findBookingByUserId(cart.getUserId());
                if (!CommonUtil.isNullOrEmpty(userBookingResponse)){
                    CheckoutDTO checkout = new CheckoutDTO();
                    checkout.setBookingId(userBookingResponse.getBookingId());
                    checkout.setSlotIds(userBookingResponse.getSlotIds());
                    checkout.setSlotInfo(userBookingResponse.getSlotInfo());
                    dto.setCheckoutResponse(checkout);
                    return dto;

                }*/
    		return dto;
}

    private static void setDiscountPrice(CartItemEntity cartItem, ProductDto productDto, CartItemDto dto) {
        if (!CommonUtil.isNullOrEmpty(productDto != null ? productDto.getProductCustomerGroupPrice() : null)) {
            if (isGuestUser(cartItem)) {
                applyDiscountForGroup(cartItem, productDto, dto, "Guest");
            } else {
                applyDiscountForGroup(cartItem, productDto, dto, "General");
            }
        }
    }
    private static boolean isGuestUser(CartItemEntity cartItem) {
        return cartItem.getCart().getIsGuest() || cartItem.getCart().getUserId().contains("GUEST");
    }

    private static void applyDiscountForGroup(CartItemEntity cartItem, ProductDto productDto, CartItemDto dto, String groupName) {
        ProductCustomerGroupPriceDto productCustomerGroupPrice = productDto.getProductCustomerGroupPrice().stream()
                .filter(productCustomer -> productCustomer.getCustomerGroupName().equals(groupName))
                .findFirst().orElse(null);

        if (!CommonUtil.isNullOrEmpty(productCustomerGroupPrice)) {
            if (productCustomerGroupPrice.getValueType().equalsIgnoreCase("Fixed") &&
                    productCustomerGroupPrice.getQty() >= cartItem.getQuantity()) {
                dto.setDiscountPrice(productCustomerGroupPrice.getValue());
            } else if (!CommonUtil.isNullOrEmpty(productCustomerGroupPrice.getValueType()) &&
                    productCustomerGroupPrice.getValueType().equalsIgnoreCase("Discount")) {
                dto.setDiscountPrice(productDto.getPrice().subtract(productCustomerGroupPrice.getValue()));
            }
        }
    }
    /*private static BigDecimal getConvertedValue(BigDecimal value, BigDecimal exchangeRate) {
        return (exchangeRate != null) ? value.multiply(exchangeRate) : BigDecimal.ZERO;
    }*/
}
