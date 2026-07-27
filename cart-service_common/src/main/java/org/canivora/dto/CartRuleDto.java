package org.canivora.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.canivora.enums.ActionType;
import org.canivora.enums.ConditionType;
import org.canivora.enums.CouponType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class CartRuleDto {
    private String cartRuleId;
    private String name;
    private String description;
    
 // Conditions
    private CatelogConditions conditions;
    
    private CouponType couponType;
    private String autoGenerateCoupon;
    private String couponCode;
    private int userPerCoupon;
    private int usagePerCustomer;
    
    private ActionType actionType;
    private LocalDateTime startsFrom;
    private LocalDateTime endsTill;
    private int timesUsed;

    private int discountQuantity;

    private int buyXQuantity;
    private int maximumQuantity;
    
    private CouponInfoDto couponInfoDto;
    
    private String endOfOtherRules;

    private Boolean applyToShipping;

    private Boolean freeShipping;
    
    private String status;
    
    private ConditionType conditionType;
    
    private BigDecimal discountAmount;
    private Boolean endOtherRules;
    private int sortOrder;
    private CatelogSettingsDto settings;
    
    private List<String> couponCodes;
}
