package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@JsonInclude(JsonInclude.Include.NON_NULL)
 @NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class UserCouponDto {
	 private String userCouponId;
		
		private String couponCode;
		
		private String userId;
		
		private int usageCount;
		private String orderId;
}
