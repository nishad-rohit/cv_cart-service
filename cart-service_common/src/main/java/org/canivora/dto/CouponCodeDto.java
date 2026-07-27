package org.canivora.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class CouponCodeDto {
	 	private String couponId;
	    private String couponCode;
	    private LocalDateTime createdDate;
	    private LocalDateTime expirationDate;
	    private int timesUsed;
	    private LocalDateTime createdAt;
	    private LocalDateTime updatedAt;
	    private CouponInfoDto couponCodeInfo;
}
