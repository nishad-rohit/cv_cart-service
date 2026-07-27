package org.canivora.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.canivora.dto.CouponCodeDto;
import org.canivora.dto.CouponInfoDto;
import org.canivora.entity.CartRuleEntity;
import org.canivora.entity.CouponCodeEntity;
import org.canivora.entity.CouponCodeInfoEntity;

public class CouponCodeMapper {
    public static CouponCodeEntity mapToEntity(CouponCodeDto dto) {
        if (dto == null) {
            return null;
        }
        CouponCodeEntity entity = new CouponCodeEntity();
        entity.setCouponId(dto.getCouponId());
        entity.setCouponCode(dto.getCouponCode());
        entity.setCreatedDate(dto.getCreatedDate());
        entity.setExpirationDate(dto.getExpirationDate());
        entity.setTimesUsed(dto.getTimesUsed());
        entity.setCreatedAt(dto.getCreatedAt());
        entity.setUpdatedAt(dto.getUpdatedAt());

        // Break circular dependency: Map CouponInfoEntity without setting back references
        if (dto.getCouponCodeInfo() != null) {
            entity.setCouponCodeInfoEntity(new CouponCodeInfoEntity()); // Create a placeholder
            entity.getCouponCodeInfoEntity().setCouponInfoId(dto.getCouponCodeInfo().getCouponInfoId());
        }
        return entity;
    }

    public static CouponCodeDto mapToDto(CouponCodeEntity entity) {
        if (entity == null) {
            return null;
        }
        CouponCodeDto dto = new CouponCodeDto();
        dto.setCouponId(entity.getCouponId());
        dto.setCouponCode(entity.getCouponCode());
        dto.setCreatedDate(entity.getCreatedDate());
        dto.setExpirationDate(entity.getExpirationDate());
        dto.setTimesUsed(entity.getTimesUsed());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        // Set only the CouponInfo ID to break circular dependency
        if (entity.getCouponCodeInfoEntity() != null) {
            CouponInfoDto couponInfoDto = new CouponInfoDto();
            couponInfoDto.setCouponInfoId(entity.getCouponCodeInfoEntity().getCouponInfoId());
            couponInfoDto.setCartRuleId(entity.getCouponCodeInfoEntity().getCartRule().getCartRuleId());
            dto.setCouponCodeInfo(couponInfoDto);
        }
        return dto;
    }

    
    public static List<CouponCodeDto> mapToCouponCodeDtos(List<String> couponCodes, CouponInfoDto couponInfoDto
    		, CartRuleEntity cartEntity) {
        return couponCodes.stream()
            .map(code -> {
                CouponCodeDto dto = new CouponCodeDto();
                dto.setCouponCode(code);
                dto.setCreatedDate(LocalDateTime.now()); // Current timestamp for creation
                dto.setExpirationDate(cartEntity.getEndsTill()); // Expiration from CouponInfoDto
                dto.setTimesUsed(0); // Default usage count
                dto.setCreatedAt(LocalDateTime.now());
                dto.setUpdatedAt(LocalDateTime.now());
                dto.setCouponCodeInfo(couponInfoDto); // Associate with CouponInfoDto
                return dto;
            })
            .collect(Collectors.toList());
    }

}
