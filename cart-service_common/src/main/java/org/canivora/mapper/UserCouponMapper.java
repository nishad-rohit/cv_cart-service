package org.canivora.mapper;

import lombok.RequiredArgsConstructor;

import org.canivora.dto.UserCouponDto;
import org.canivora.entity.UserCouponCodeEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserCouponMapper {

    public static UserCouponDto mapToDto(UserCouponCodeEntity entity) {
        if (entity == null) {
            return null;
        }
        UserCouponDto dto = new UserCouponDto();
        dto.setUserCouponId(entity.getUserCouponId());
        dto.setCouponCode(entity.getCouponCode());
        dto.setUserId(entity.getUserId());
        dto.setUsageCount(entity.getUsageCount());
        dto.setOrderId(entity.getOrderId());
        return dto;
    }

    public static UserCouponCodeEntity mapToEntity(UserCouponDto dto) {
        if (dto == null) {
            return null;
        }
        UserCouponCodeEntity entity = new UserCouponCodeEntity();
        entity.setCouponCode(dto.getCouponCode());
        entity.setUserId(dto.getUserId());
        entity.setUsageCount(dto.getUsageCount());
        entity.setOrderId(dto.getOrderId());
        return entity;
    }

    public static void updateEntity(UserCouponCodeEntity entity, UserCouponDto dto) {
        if (entity == null || dto == null) {
            return;
        }
        entity.setCouponCode(dto.getCouponCode());
        entity.setUserId(dto.getUserId());
        entity.setUsageCount(dto.getUsageCount());
        entity.setOrderId(dto.getOrderId());
    }
}

