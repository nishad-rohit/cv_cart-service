package org.canivora.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class CouponInfoDto {
	private String couponInfoId;
    private int couponQuantity;
    private int couponLength;
    private String codeFormat;
    private String codePrefix;
    private String codeSuffix;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String cartRuleId;
    private List<CouponCodeDto> couponCodes;
    private LocalDateTime expiryDate;
}
