package org.canivora.mapper;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.canivora.dto.CouponCodeDto;
import org.canivora.dto.CouponInfoDto;
import org.canivora.entity.CouponCodeInfoEntity;
import org.canivora.repository.UserCouponCodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CouponCodeInfoMapper {
	
	private static UserCouponCodeRepository userCouponRepo;
	
	@Autowired
    public CouponCodeInfoMapper(UserCouponCodeRepository userCouponRepo) {
		CouponCodeInfoMapper.userCouponRepo = userCouponRepo;
	}
	
    public static CouponCodeInfoEntity mapToEntity(CouponInfoDto dto) {
        if (dto == null) {
            return null;
        }
        CouponCodeInfoEntity entity = new CouponCodeInfoEntity();
        entity.setCouponInfoId(dto.getCouponInfoId());
        entity.setCouponQuantity(dto.getCouponQuantity());
        entity.setCouponLength(dto.getCouponLength());
        entity.setCodeFormat(dto.getCodeFormat());
        entity.setCodePrefix(dto.getCodePrefix());
        entity.setCodeSuffix(dto.getCodeSuffix());
        entity.setCreatedAt(dto.getCreatedAt());
        entity.setUpdatedAt(dto.getUpdatedAt());

        // Break circular dependency: Do not map couponCodes directly
        return entity;
    }

    public static CouponInfoDto mapToDto(CouponCodeInfoEntity entity) {
        if (entity == null) {
            return null;
        }
        CouponInfoDto dto = new CouponInfoDto();
        dto.setCouponInfoId(entity.getCouponInfoId());
        dto.setCouponQuantity(entity.getCouponQuantity());
        dto.setCouponLength(entity.getCouponLength());
        dto.setCodeFormat(entity.getCodeFormat());
        dto.setCodePrefix(entity.getCodePrefix());
        dto.setCodeSuffix(entity.getCodeSuffix());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        // ✅ Set the couponCodes list while avoiding circular dependency
        if (entity.getCouponCodes() != null) {
            dto.setCouponCodes(entity.getCouponCodes().stream()
                .map(coupon -> {
                    CouponCodeDto couponDto = new CouponCodeDto();
                    couponDto.setCouponId(coupon.getCouponId());
                    couponDto.setCouponCode(coupon.getCouponCode());
                    couponDto.setCreatedDate(coupon.getCreatedDate());
                    couponDto.setExpirationDate(coupon.getExpirationDate());
                    couponDto.setTimesUsed(userCouponRepo.countByCouponCode(coupon.getCouponCode()));
                    couponDto.setCreatedAt(coupon.getCreatedAt());
                    couponDto.setUpdatedAt(coupon.getUpdatedAt());
                    return couponDto;
                })
                .collect(Collectors.toList()));
        }

        return dto;
    }
    
    public static void updateEntity(CouponCodeInfoEntity entity, CouponInfoDto dto) {
        if (entity == null || dto == null) {
            return;
        }

        if (dto.getCouponQuantity() != 0) {
            entity.setCouponQuantity(dto.getCouponQuantity());
        }
        if (dto.getCouponLength() != 0) {
            entity.setCouponLength(dto.getCouponLength());
        }
        if (dto.getCodeFormat() != null) {
            entity.setCodeFormat(dto.getCodeFormat());
        }
        if (dto.getCodePrefix() != null) {
            entity.setCodePrefix(dto.getCodePrefix());
        }
        if (dto.getCodeSuffix() != null) {
            entity.setCodeSuffix(dto.getCodeSuffix());
        }

        entity.setUpdatedAt(LocalDateTime.now()); // Update timestamp
    }



}
