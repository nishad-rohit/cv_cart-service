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
public class CatelogRuleDto {

	// General
    private String catalogRuleId;
    private String name;
    private String description;

    // Conditions
    private CatelogConditions conditions;

    // Actions
    private String actionType; // Enum value as String for easier mapping
    private Double discountAmount;
    private Boolean endOtherRules;

    // Settings
    private Integer priority;
    private Boolean status;

    // Marketing Time
    private LocalDateTime marketingTimeFrom;
    private LocalDateTime marketingTimeTo;
    private CatelogSettingsDto settings;
}
