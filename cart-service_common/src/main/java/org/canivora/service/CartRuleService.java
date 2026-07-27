package org.canivora.service;

import org.canivora.dto.AddCartDto;
import org.canivora.dto.CartRuleDto;
import org.canivora.dto.CouponCodeDto;
import org.canivora.dto.RequestWrapperDTO;

import javax.validation.Valid;

import java.time.LocalDateTime;
import java.util.List;

public interface CartRuleService {
    RequestWrapperDTO<CartRuleDto, CartRuleDto> addCartRule(CartRuleDto catalogRuleDto);
    RequestWrapperDTO<Object, List<CartRuleDto>> getAllCartRule(Integer page, Integer size);
    RequestWrapperDTO<Object, CartRuleDto> getCartRuleById(@Valid String cartRuleId);
    RequestWrapperDTO<Object, CartRuleDto> updateCartRule(CartRuleDto catalogRuleDto);
    RequestWrapperDTO<String, Object> deleteCartRuleById(@Valid String cartRuleId);
	RequestWrapperDTO<CartRuleDto, CartRuleDto>  autoGenerateCoupon(CartRuleDto cartRuleDto);
	RequestWrapperDTO<CartRuleDto, Object>  deleteCouponById(CartRuleDto cartRuleDto);
	RequestWrapperDTO<Object, List<CartRuleDto>> getAllCartRuleBetweenCurrentDate(LocalDateTime currentDate);
	RequestWrapperDTO<String, CouponCodeDto> getCouponById(String couponCode);
	RequestWrapperDTO<String, AddCartDto> getDiscountedPriceByCoupon(String couponCode, String token, String userId, String currencyCode);
}
