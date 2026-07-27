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
public class CatelogSettingsDto {
	private String settingsId;  // ID of the settings

    private String priority;  // Priority (String)

    private List<String> channels;  // List of selected channels (multi-select)

    private List<String> customerGroups;  // List of selected customer groups (multi-select)
    
    private List<String> cartChannels;  // List of selected channels (multi-select)

    private List<String> cartCustomerGroups;  // List of selected customer groups (multi-select)

    private Boolean status;
}
