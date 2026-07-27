package org.canivora.mapper;

import lombok.RequiredArgsConstructor;
import org.canivora.dto.AddCartDto;
import org.canivora.dto.CartItemDto;
import org.canivora.dto.master.ChannelDto;
import org.canivora.dto.master.CurrencyExchangeDto;
import org.canivora.dto.master.TaxRateDto;
import org.canivora.dto.product.ProductDto;
import org.canivora.dto.product.ProductOrderedInventoryDto;
import org.canivora.entity.CartEntity;
import org.canivora.entity.CartItemEntity;
import org.canivora.entity.CartItemInventoryEntity;
import org.canivora.enums.Error;
import org.canivora.exception.CustomGlobalException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.service.integration.MasterService;
import org.canivora.service.integration.ProductService;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.CommonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CartNewMapper {
     private static MasterService masterService;
    private static ProductService productService;

    @Autowired
    public CartNewMapper(MasterService masterService, ProductService productService ){
         CartNewMapper.masterService=masterService;
        CartNewMapper.productService=productService;
     }
    public static AddCartDto mapToAddCartDto(CartEntity cartEntity, String currencyCode) {
        AddCartDto cartDto = new AddCartDto();
        BigDecimal exchangeRate = null;
        cartDto.setUserId(cartEntity.getUserId());
        cartDto.setCartId(cartEntity.getCartId());
        cartDto.setIsGift(cartEntity.getIsGift());
        cartDto.setIsGuest(cartEntity.getIsGuest());
        cartDto.setChannelId(cartEntity.getChannelId());

        if (!CommonUtil.isNullOrEmpty(currencyCode)) {
            ChannelDto channelDto = masterService.getDefaultChannel();
            if (!CommonUtil.isNullOrEmpty(channelDto)) {
                CurrencyExchangeDto taxRateDto = masterService.convertCurrency(channelDto.getBaseCurrency(), currencyCode, BigDecimal.ONE);
                exchangeRate = (taxRateDto != null) ? taxRateDto.getRate() : null;
            }
        }

        BigDecimal finalExchangeRate = exchangeRate;
        cartDto.setCartItems(cartEntity.getCartItem().stream()
                        .sorted(Comparator.comparing(CartItemEntity::getCreatedAt))
                .map(cartItem -> {
            ProductDto productDto = productService.findProductById(cartItem.getProductId(), cartItem.getLocale());
            CartItemDto dto = new CartItemDto();
            dto.setProductId(cartItem.getProductId());
            BigDecimal price = productDto.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            dto.setPrice(CommonUtils.getConvertedValue(price, finalExchangeRate));
            if (!CommonUtil.isNullOrEmpty(productDto.getSpecialPrice())){
                BigDecimal specialPrice = productDto.getSpecialPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
                dto.setPrice(CommonUtils.getConvertedValue(specialPrice, finalExchangeRate));
            }
            dto.setProductName(cartItem.getProductName());
            dto.setSku(cartItem.getSku());
            dto.setType(cartItem.getType());
            dto.setQuantity(cartItem.getQuantity());
            dto.setIsGuestCheckOut(cartItem.getIsGuestCheckOut());
            dto.setVendorId(cartItem.getVendorId());
            dto.setVendorShopName(cartItem.getVendorShopName());
          //  dto.setTaxAmount(CommonUtils.getConvertedValue(cartItem.getTaxAmount(), finalExchangeRate));
            dto.setTotalAmount(CommonUtils.getConvertedValue(cartItem.getTotal(), finalExchangeRate));
            dto.setProductImageUrl(cartItem.getProductImageUrl());
            dto.setTaxPercent(cartItem.getTaxPercent().intValue());
            dto.setProductImageUrl(cartItem.getProductImageUrl());
            dto.setProductQty(productDto.getProductQty());
            dto.setProduct(productDto);
            if (!CommonUtil.isNullOrEmpty(productDto.getTaxCategory())) {
                TaxRateDto taxRateDto = masterService.findTaxByCategoryName(productDto.getTaxCategory());
                if (!CommonUtil.isNullOrEmpty(taxRateDto)) {
                     BigDecimal percentageAmount = dto.getPrice().multiply(taxRateDto.getTaxRate())
                            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_DOWN);
                    dto.setTaxAmount(percentageAmount);
                 }
            }
            return dto;
        })
                //.sorted(Comparator.comparing(CartItemDto::getProductId))
                .collect(Collectors.toList()));
        cartDto.setChannelId(cartEntity.getChannelId());

        BigDecimal totalPrice = cartDto.getCartItems().stream()
                 .map(cartItem -> cartItem.getPrice() != null ? cartItem.getPrice() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalTaxAmount = cartDto.getCartItems().stream()
                .map(cartItem -> cartItem.getTaxAmount() != null ? cartItem.getTaxAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (!CommonUtil.isNullOrEmpty(totalPrice)) {
            cartDto.setSubTotal(totalPrice.setScale(2, RoundingMode.HALF_DOWN));
        }

        if (!CommonUtil.isNullOrEmpty(totalTaxAmount)) {
            cartDto.setTaxTotal(totalTaxAmount.setScale(2, RoundingMode.HALF_DOWN));
        }

        cartDto.setCartCurrencyCode(currencyCode);
         if (cartEntity.getShippingAmount() != null && !currencyCode.equals(cartEntity.getCartCurrencyCode())) {
             cartDto.setShippingAmount(CommonUtils.getConvertedValue(cartEntity.getShippingAmount(), finalExchangeRate));
             cartDto.setFlatType(cartEntity.getFlatType());
        }else {
             cartDto.setShippingAmount(BigDecimal.ZERO);
             cartDto.setShippingAmount(cartEntity.getShippingAmount());
         }

        BigDecimal subTotal = cartDto.getSubTotal() != null ? cartDto.getSubTotal() : BigDecimal.ZERO;
        BigDecimal taxTotal = cartDto.getTaxTotal() != null ? cartDto.getTaxTotal() : BigDecimal.ZERO;
        BigDecimal shippingAmount = cartDto.getShippingAmount() != null ? cartDto.getShippingAmount() : BigDecimal.ZERO;
        BigDecimal finalGrandTotal = subTotal.add(taxTotal).add(shippingAmount);
        cartDto.setGrandTotal(finalGrandTotal.setScale(2, RoundingMode.HALF_DOWN));
        return cartDto;
    }


    public static CartEntity updateToCart(AddCartDto cartDto, CartEntity cartEntity) {
        List<CartItemEntity> updatedItems = cartEntity.getCartItem();
        List<CartItemDto> cartItemDtos = cartDto.getCartItems().stream()
                .filter(cartItemDto -> cartItemDto.getProductId() != null).collect(Collectors.toList());
        if (CommonUtil.isNullOrEmpty(cartItemDtos)) {
            throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
        }

        ChannelDto channelDetails = masterService.getDefaultChannel();
        String cartCurrencyCode = CommonUtil.isNullOrEmpty(cartDto.getCartCurrencyCode()) ?
                cartEntity.getCartCurrencyCode() : cartDto.getCartCurrencyCode();
        CurrencyExchangeDto exchangeRateDto = masterService.convertCurrency(channelDetails.getBaseCurrency(), cartCurrencyCode, BigDecimal.ONE);

        for (CartItemDto cartItem : cartItemDtos) {
            CartItemEntity existingItem = updatedItems.stream()
                    .filter(item -> item.getProductId().equals(cartItem.getProductId()))
                    .findFirst().orElse(null);
            try {
	            if (existingItem != null) {
	                updateExistingCartItem(existingItem, cartItem, cartDto, exchangeRateDto);
	            } else {
	                CartItemEntity newItem = getCartItemEntity(cartEntity, cartItem, cartCurrencyCode, cartDto.getLocale());
	                updatedItems.add(newItem);
	            }
            }
            catch(Exception e)
            {
            	continue;
            }
        }

        cartEntity.setCartItem(updatedItems);
        updateCartEntityDetails(cartEntity, cartDto, channelDetails);

        return cartEntity;
    }

    private static void updateExistingCartItem(CartItemEntity existingItem, CartItemDto cartItem,
                                               AddCartDto cartDto, CurrencyExchangeDto exchangeRateDto) {
        ProductDto productDto = productService.findProductById(cartItem.getProductId(), cartDto.getLocale());
        if (CommonUtil.isNullOrEmpty(productDto)) {
            return;
        }

        validateProductQuantity(productDto, cartItem);
        updateCartItemDetails(existingItem, cartItem, productDto, exchangeRateDto, cartDto.getCartCurrencyCode());
        updateCartItemTax(existingItem, productDto);
    }

    private static void validateProductQuantity(ProductDto productDto, CartItemDto existingItem) {
        ProductOrderedInventoryDto productOrderedInventoryDto = productService.findOrderedProductQuantity(existingItem.getProductId());
        int productReserve = CommonUtil.isNullOrEmpty(productOrderedInventoryDto) ? 0 : productOrderedInventoryDto.getQuantity().intValue();
        int productCount = productDto.getProductQty() - productReserve;
        boolean isEquals=false;
        if (productCount == existingItem.getQuantity()){
            isEquals=true;
        }

        if (!CommonUtil.isNullOrEmpty(productOrderedInventoryDto) && productCount < existingItem.getQuantity() && !isEquals) {
            throw new CustomGlobalException(Error.ERROR_INVALID_PRODUCT_QTY.getCode(),
                    Error.ERROR_INVALID_PRODUCT_QTY.getDescription());
        }
    }

    private static void updateCartItemDetails(CartItemEntity existingItem, CartItemDto cartItem, ProductDto productDto,
                                              CurrencyExchangeDto exchangeRateDto, String currency) {
        existingItem.setQuantity(cartItem.getQuantity());
        existingItem.setSku(productDto.getSku());
        existingItem.setType(productDto.getProductType().name());
        existingItem.setProductName(productDto.getName());
        existingItem.setProductImageUrl(CommonUtil.isNullOrEmpty(productDto.getProductImageUrl()) ?
                null : productDto.getProductImageUrl().get(0));
        existingItem.setTotalWeight(cartItem.getWeight());
        existingItem.setBaseTotalWeight(cartItem.getWeight());
        existingItem.setDescription(productDto.getDescription());
         BigDecimal priceToUse = CommonUtil.isNullOrEmpty(productDto.getSpecialPrice())
                 || productDto.getSpecialPrice().compareTo(BigDecimal.ZERO) <= 0
                ? productDto.getPrice() : productDto.getSpecialPrice();
        BigDecimal totalPrice = priceToUse.multiply(BigDecimal.valueOf(cartItem.getQuantity()));

        existingItem.setPrice(priceToUse);
        existingItem.setBaseTotal(totalPrice);
        if (!existingItem.getCart().getCartCurrencyCode().equals(currency)){
            existingItem.setBasePrice(totalPrice.multiply(exchangeRateDto.getRate()));
            existingItem.setTotal(totalPrice.multiply(exchangeRateDto.getRate()));
            existingItem.setBaseTotal(existingItem.getTotal());
        }else {
            existingItem.setBasePrice(totalPrice);
            existingItem.setTotal(totalPrice);
            existingItem.setBaseTotal(existingItem.getTotal());
        }
    }

    private static void updateCartItemTax(CartItemEntity existingItem, ProductDto productDto) {
        if (!CommonUtil.isNullOrEmpty(productDto.getTaxCategory())) {
            TaxRateDto taxRateDto = masterService.findTaxByCategoryName(productDto.getTaxCategory());
            if (!CommonUtil.isNullOrEmpty(taxRateDto)) {
                existingItem.setTaxPercent(taxRateDto.getTaxRate());
                BigDecimal percentageAmount = existingItem.getPrice().multiply(taxRateDto.getTaxRate())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_DOWN);
                BigDecimal totalTax = percentageAmount.multiply(BigDecimal.valueOf(existingItem.getQuantity()));
                existingItem.setTaxAmount(totalTax);
                existingItem.setBaseTaxAmount(totalTax);
            } else {
                setZeroTax(existingItem);
            }
        } else {
            setZeroTax(existingItem);
        }
    }

    private static void setZeroTax(CartItemEntity item) {
        item.setTaxAmount(BigDecimal.ZERO);
        item.setBaseTaxAmount(BigDecimal.ZERO);
        item.setTaxPercent(BigDecimal.ZERO);
    }

    private static void updateCartEntityDetails(CartEntity cartEntity, AddCartDto cartDto, ChannelDto channelDetails) {
        cartEntity.setUserId(cartDto.getUserId());
        cartEntity.setIsGuest(cartDto.getIsGuest());
        cartEntity.setCartCurrencyCode(cartDto.getCartCurrencyCode());

        BigDecimal totalTaxAmount = cartEntity.getCartItem().stream()
                .map(CartItemEntity::getTaxAmount)
                .filter(tax -> tax != null && tax.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cartEntity.setTaxTotal(totalTaxAmount);
        cartEntity.setBaseTaxTotal(totalTaxAmount);

        BigDecimal totalPrice = cartEntity.getCartItem().stream()
                .map(CartItemEntity::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cartEntity.setGrandTotal(totalPrice.add(cartEntity.getTaxTotal()).setScale(2, RoundingMode.HALF_DOWN));
        cartEntity.setBaseGrandTotal(totalPrice.add(cartEntity.getTaxTotal()).setScale(2, RoundingMode.HALF_DOWN));
        cartEntity.setBaseSubTotal(totalPrice.setScale(2, RoundingMode.HALF_DOWN));
        cartEntity.setSubTotal(totalPrice.setScale(2, RoundingMode.HALF_DOWN));

        if (!CommonUtil.isNullOrEmpty(channelDetails)) {
            cartEntity.setBaseCurrencyCode(channelDetails.getBaseCurrency());
            cartEntity.setGlobalCurrencyCode(channelDetails.getBaseCurrency());
            cartEntity.setChannelCurrencyCode(channelDetails.getBaseCurrency());
        }

        cartEntity.setItemsCount(cartEntity.getCartItem().stream().mapToInt(CartItemEntity::getQuantity).sum());
        cartEntity.setItemsQty(BigDecimal.valueOf(cartDto.getCartItems().size()));
    }

    static CartItemEntity getCartItemEntity(CartEntity cartEntity, CartItemDto cartItem, String currencyCode, String cartLocaleCode) {
        ProductDto productDto = productService.findProductById(cartItem.getProductId(), cartLocaleCode);
        if (CommonUtil.isNullOrEmpty(productDto)) {
            throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
        }

        validateProductQuantity(productDto, cartItem);
        CartItemEntity cartItemEntity = new CartItemEntity();
        cartItemEntity.setCart(cartEntity);
        cartItemEntity.setQuantity(cartItem.getQuantity());
        cartItemEntity.setVendorId(cartItem.getVendorId());
        cartItemEntity.setVendorShopName(cartItem.getVendorShopName());
        cartItemEntity.setSku(productDto.getSku());
        cartItemEntity.setType(productDto.getProductType().name());
        cartItemEntity.setProductName(productDto.getName());
        cartItemEntity.setProductImageUrl(CommonUtil.isNullOrEmpty(productDto.getProductImageUrl()) ? null : productDto.getProductImageUrl().get(0));
        cartItemEntity.setCouponCode("");
        cartItemEntity.setDescription(productDto.getDescription());
        cartItemEntity.setWeight(cartItem.getWeight());
        cartItemEntity.setBaseTotalWeight(cartItem.getWeight());
        cartItemEntity.setCreatedAt(LocalDateTime.now());
        cartItemEntity.setProductId(cartItem.getProductId());
        cartItemEntity.setIsGuestCheckOut(productDto.getIsGuestCheckOut());
        ChannelDto channelDetails = masterService.getDefaultChannel();
        if (CommonUtil.isNullOrEmpty(channelDetails)) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
        updatePriceAndTax(cartItemEntity, cartEntity, productDto, channelDetails, currencyCode);
        CartItemInventoryEntity cartItemInventoryEntity = new CartItemInventoryEntity();
        cartItemInventoryEntity.setQty(cartItem.getQuantity());
        cartItemInventoryEntity.setInventorySourceId(cartItem.getProductId());
        cartItemInventoryEntity.setCartItem(cartItemEntity);

        return cartItemEntity;
    }

    private static void updatePriceAndTax(CartItemEntity cartItemEntity, CartEntity cartEntity, ProductDto productDto,
                                          ChannelDto channelDetails, String currencyCode) {
        BigDecimal priceToUse = BigDecimal.ZERO;
        if (!CommonUtil.isNullOrEmpty(productDto.getSpecialPrice()) && productDto.getSpecialPrice().compareTo(BigDecimal.ZERO) < 0){
            priceToUse = productDto.getSpecialPrice();
        }else {
            priceToUse = productDto.getPrice();
        }
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (!channelDetails.getBaseCurrency().equals(currencyCode)){
            CurrencyExchangeDto exchangeRateDto = masterService.convertCurrency(channelDetails.getBaseCurrency(), currencyCode, priceToUse);
            if (CommonUtil.isNullOrEmpty(exchangeRateDto)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
             totalAmount = exchangeRateDto.getRate().multiply(BigDecimal.valueOf(cartItemEntity.getQuantity()));
            cartItemEntity.setPrice(exchangeRateDto.getRate());
            cartItemEntity.setBasePrice(exchangeRateDto.getRate());
            cartItemEntity.setTotal(divideByHundred(totalAmount));
            cartItemEntity.setBaseTotal(totalAmount);
        }else {
            totalAmount = priceToUse.multiply(BigDecimal.valueOf(cartItemEntity.getQuantity()));
            cartItemEntity.setPrice(priceToUse);
            cartItemEntity.setBasePrice(priceToUse);
            cartItemEntity.setTotal(divideByHundred(totalAmount));
            cartItemEntity.setBaseTotal(totalAmount);
        }
        if (!CommonUtil.isNullOrEmpty(productDto.getTaxCategory())) {
            TaxRateDto taxRateDto = masterService.findTaxByCategoryName(productDto.getTaxCategory());
            if (!CommonUtil.isNullOrEmpty(taxRateDto)) {
                cartItemEntity.setTaxPercent(taxRateDto.getTaxRate());
                BigDecimal percentageAmount = totalAmount.multiply(taxRateDto.getTaxRate())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_DOWN);
                cartItemEntity.setTaxAmount(percentageAmount);
                cartItemEntity.setBaseTaxAmount(percentageAmount);
                cartEntity.setTaxTotal(cartItemEntity.getTaxAmount());
            } else {
                setZeroTax(cartItemEntity, cartEntity);
            }
        } else {
            setZeroTax(cartItemEntity, cartEntity);
        }
    }

    private static void setZeroTax(CartItemEntity cartItemEntity, CartEntity cartEntity) {
        cartItemEntity.setTaxAmount(BigDecimal.ZERO);
        cartItemEntity.setBaseTaxAmount(BigDecimal.ZERO);
        cartItemEntity.setTaxPercent(BigDecimal.ZERO);
        cartEntity.setTaxTotal(BigDecimal.ZERO);
    }

    public static BigDecimal divideByHundred(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO; // Prevent NullPointerException
        }
        return amount.setScale(2, RoundingMode.FLOOR); // Truncate to 2 decimal places
    }


}
