package org.canivora.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ReqResConstant {
    CART("CART", "Cart"),
    CART_RULE("CART_RULE", "CartRule"),
	CATELOG_RULE("CATELOG_RULE", "CatelogRule"),
	COUPON_CODE("COUPON_CODE", "CouponCode"),
	USER_COUPON("USER_COUPON", "UserCoupon");
    private final String code;
    private final String description;
}
