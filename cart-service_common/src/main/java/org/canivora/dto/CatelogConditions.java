package org.canivora.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class CatelogConditions {
	private String conditionType;  // Type of conditions (e.g., 'select')
    private List<CatelogConditionDto> conditions; 
}
