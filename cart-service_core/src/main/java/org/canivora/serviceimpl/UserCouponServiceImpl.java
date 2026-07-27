package org.canivora.serviceimpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.CartConstant;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.UserCouponDto;
import org.canivora.entity.UserCouponCodeEntity;
import org.canivora.enums.Error;
import org.canivora.enums.ReqResConstant;
import org.canivora.exception.CustomGlobalException;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.mapper.UserCouponMapper;
import org.canivora.repository.UserCouponCodeRepository;
import org.canivora.service.UserCouponService;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.CommonUtils;
import org.hibernate.exception.ConstraintViolationException;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserCouponServiceImpl implements UserCouponService {
    private final UserCouponCodeRepository userCouponCodeRepository;
    
	@Override
	public RequestWrapperDTO<UserCouponDto, UserCouponDto> addUserCoupon(UserCouponDto userCouponDto) {
        try {
            if (CommonUtil.isNullOrEmpty(userCouponDto)) {
                throw new CustomGlobalException(
                        String.format(Error.ERROR_CREATE.getDescription(), ReqResConstant.USER_COUPON.getDescription()),
                        Error.ERROR_CREATE.getCode()
                );
            }
            UserCouponCodeEntity savedUserCoupon = userCouponCodeRepository.save(UserCouponMapper.mapToEntity(userCouponDto));
            if (CommonUtil.isNullOrEmpty(savedUserCoupon)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(
            		userCouponDto,
                    ReqResConstant.USER_COUPON.getDescription(),
                    UserCouponMapper.mapToDto(savedUserCoupon),
                    ReqResConstant.USER_COUPON.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS)
            );
        } catch (Exception ex) {
        	ex.printStackTrace();
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(CartConstant.NAME + " " + CartConstant.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
    }

    

}