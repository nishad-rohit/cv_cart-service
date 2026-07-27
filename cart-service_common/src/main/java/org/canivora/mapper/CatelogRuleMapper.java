package org.canivora.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.canivora.dto.CatelogConditions;
import org.canivora.dto.CatelogRuleDto; // Import CatelogSettingsDto
import org.canivora.dto.CatelogSettingsDto;
import org.canivora.entity.CatelogConditionEntity;
import org.canivora.entity.CatelogRuleEntity;
import org.canivora.entity.CatelogSettingsEntity;  // Import CatelogSettingsEntity
import org.canivora.enums.ActionType;

public class CatelogRuleMapper {

    // Method to map CatalogRuleEntity to CatalogRuleDto
    public static CatelogRuleDto mapToDto(CatelogRuleEntity catalogRuleEntity) {
        if (catalogRuleEntity == null) {
            return null;
        }

        CatelogRuleDto dto = new CatelogRuleDto();
        dto.setCatalogRuleId(catalogRuleEntity.getCatelogRuleId());
        dto.setName(catalogRuleEntity.getName());
        dto.setDescription(catalogRuleEntity.getDescription());
        dto.setActionType(catalogRuleEntity.getActionType().name());
        dto.setDiscountAmount(catalogRuleEntity.getDiscountAmount());
        dto.setEndOtherRules(catalogRuleEntity.getEndOtherRules());
        dto.setStatus(catalogRuleEntity.getStatus());
        dto.setMarketingTimeFrom(catalogRuleEntity.getMarketingTimeFrom());
        dto.setMarketingTimeTo(catalogRuleEntity.getMarketingTimeTo());

        // Mapping CatelogConditions
        if (catalogRuleEntity.getConditions() != null) {
            CatelogConditions conditions = new CatelogConditions();
            conditions.setConditionType(catalogRuleEntity.getConditionType());  // Set the type of condition
            conditions.setConditions(
                catalogRuleEntity.getConditions()
                    .stream()
                    .map(CatelogConditionMapper::mapToDto)  // Map each condition
                    .collect(Collectors.toList())
            );
            dto.setConditions(conditions);
        }

        // Mapping CatelogSettingsEntity to CatelogSettingsDto
        if (catalogRuleEntity.getSettings() != null) {
            CatelogSettingsDto settingsDto = new CatelogSettingsDto();
            settingsDto.setSettingsId(catalogRuleEntity.getSettings().getSettingsId());
            settingsDto.setPriority(catalogRuleEntity.getSettings().getPriority());
            settingsDto.setChannels(catalogRuleEntity.getSettings().getChannels());
            settingsDto.setCustomerGroups(catalogRuleEntity.getSettings().getCustomerGroups());
            settingsDto.setStatus(catalogRuleEntity.getSettings().getStatus());
            dto.setSettings(settingsDto);
        }

        return dto;
    }

    // Method to map CatalogRuleDto to CatalogRuleEntity
    public static CatelogRuleEntity mapToEntity(CatelogRuleDto catalogRuleDto) {
        if (catalogRuleDto == null) {
            return null;
        }

        CatelogRuleEntity entity = new CatelogRuleEntity();
        entity.setName(catalogRuleDto.getName());
        entity.setDescription(catalogRuleDto.getDescription());
        entity.setActionType(ActionType.valueOf(catalogRuleDto.getActionType()));
        entity.setDiscountAmount(catalogRuleDto.getDiscountAmount());
        entity.setEndOtherRules(catalogRuleDto.getEndOtherRules());
        entity.setStatus(catalogRuleDto.getStatus());
        entity.setMarketingTimeFrom(catalogRuleDto.getMarketingTimeFrom());
        entity.setMarketingTimeTo(catalogRuleDto.getMarketingTimeTo());
        entity.setConditionType(catalogRuleDto.getConditions().getConditionType());
        // Mapping CatelogConditions
     // Mapping CatelogConditions
        if (catalogRuleDto.getConditions() != null && catalogRuleDto.getConditions().getConditions() != null) {
            List<CatelogConditionEntity> conditionEntities = catalogRuleDto.getConditions().getConditions()  // Access the conditions list
                .stream()
                .map(CatelogConditionMapper::mapToEntity)  // Map each condition
                .collect(Collectors.toList());

            // Ensure both sides of the relationship are properly set
            conditionEntities.forEach(condition -> condition.setCatelogRule(entity)); // Set the parent in each condition
            entity.setConditions(conditionEntities); // Set the conditions in the entity
        }


        // Mapping CatelogSettingsDto to CatelogSettingsEntity
        if (catalogRuleDto.getSettings() != null) {
            CatelogSettingsEntity settingsEntity = new CatelogSettingsEntity();
            settingsEntity.setPriority(catalogRuleDto.getSettings().getPriority());  // Ensure correct data type for priority
            settingsEntity.setChannels(catalogRuleDto.getSettings().getChannels());
            settingsEntity.setCustomerGroups(catalogRuleDto.getSettings().getCustomerGroups());
            settingsEntity.setStatus(catalogRuleDto.getSettings().getStatus());

            // Do not manually set settingsId here. Hibernate will handle it automatically.
            entity.setSettings(settingsEntity);
        }

        return entity;
    }
    
    


    // Method to update an existing CatalogRuleEntity with CatalogRuleDto values
    public static CatelogRuleEntity mapToUpdateEntity(CatelogRuleDto catalogRuleDto, CatelogRuleEntity catalogRuleEntity) {
        if (catalogRuleDto == null || catalogRuleEntity == null) {
            return null;
        }

        catalogRuleEntity.setName(catalogRuleDto.getName());
        catalogRuleEntity.setDescription(catalogRuleDto.getDescription());
        catalogRuleEntity.setActionType(ActionType.valueOf(catalogRuleDto.getActionType()));
        catalogRuleEntity.setDiscountAmount(catalogRuleDto.getDiscountAmount());
        catalogRuleEntity.setEndOtherRules(catalogRuleDto.getEndOtherRules());
        catalogRuleEntity.setStatus(catalogRuleDto.getStatus());
        catalogRuleEntity.setMarketingTimeFrom(catalogRuleDto.getMarketingTimeFrom());
        catalogRuleEntity.setMarketingTimeTo(catalogRuleDto.getMarketingTimeTo());
        catalogRuleEntity.setConditionType(catalogRuleDto.getConditions().getConditionType());

        // Mapping CatelogConditions
        if (catalogRuleDto.getConditions() != null && catalogRuleDto.getConditions().getConditions() != null) {
        	catalogRuleEntity.setConditions(
                catalogRuleDto.getConditions().getConditions()  // Access the conditions list
                    .stream()
                    .map(CatelogConditionMapper::mapToEntity)  // Map each condition
                    .collect(Collectors.toList())
            );
        }

        // Mapping CatelogSettingsDto to CatelogSettingsEntity
        if (catalogRuleDto.getSettings() != null && catalogRuleEntity.getSettings()!=null) {
        	catalogRuleEntity.getSettings().setPriority(catalogRuleDto.getSettings().getPriority());
            catalogRuleEntity.getSettings().setChannels(catalogRuleDto.getSettings().getChannels());
            catalogRuleEntity.getSettings().setCustomerGroups(catalogRuleDto.getSettings().getCustomerGroups());
            catalogRuleEntity.getSettings().setStatus(catalogRuleDto.getSettings().getStatus());
            catalogRuleEntity.setSettings(catalogRuleEntity.getSettings());
        }

        return catalogRuleEntity;
    }
}
