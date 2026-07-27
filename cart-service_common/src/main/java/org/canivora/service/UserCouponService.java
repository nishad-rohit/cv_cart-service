package org.canivora.service;

import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.UserCouponDto;

public interface UserCouponService {

	RequestWrapperDTO<UserCouponDto, UserCouponDto> addUserCoupon(UserCouponDto userCouponDto);
    
}
