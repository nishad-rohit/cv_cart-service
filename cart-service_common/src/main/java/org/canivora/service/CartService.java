package org.canivora.service;

import org.canivora.dto.AddCartDto;
import org.canivora.dto.AddressDto;
import org.canivora.dto.RequestWrapperDTO;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;

@Validated
public interface CartService {
    RequestWrapperDTO<AddCartDto, AddCartDto> addCart(AddCartDto cartDto);
    RequestWrapperDTO<String, AddCartDto> getCartsByUserIdAndCurrency(String userId, String currencyCode, String locale);
    RequestWrapperDTO<String, AddCartDto> getCartByCartId(String cartId, String currencyCode);
    RequestWrapperDTO<String, Object> deleteCartById(@Valid String cartId);
    RequestWrapperDTO<AddCartDto, AddCartDto> updateCart(AddCartDto cartDto);
    RequestWrapperDTO<String, Object> deleteCartByCartIdAndProductId(String cartId, String productId);

    RequestWrapperDTO<String, AddCartDto> getCartByCartIdAndCityId(String cartId, String cityId, String currencyCode, String coreConfigId);

    RequestWrapperDTO<AddressDto, AddCartDto> fedexShipmentAmount(AddressDto addressDto);
	RequestWrapperDTO<String, String> validateProductQuantity(String productId, int productQty, int quantity);
}