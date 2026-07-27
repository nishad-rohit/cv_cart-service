package org.canivora.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class CatelogConditionDto {

	private String attribute;
	private String attributeType;
    private String conditionType;
    private String value;
    private String conditionId;
}
