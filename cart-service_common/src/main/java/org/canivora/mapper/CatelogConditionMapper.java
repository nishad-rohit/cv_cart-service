package org.canivora.mapper;

import org.canivora.dto.CatelogConditionDto;
import org.canivora.entity.CatelogConditionEntity;

public class CatelogConditionMapper {

    // Map CatelogConditionEntity to CatelogConditionDto
    public static CatelogConditionDto mapToDto(CatelogConditionEntity entity) {
        if (entity == null) {
            return null;
        }

        CatelogConditionDto dto = new CatelogConditionDto();
        dto.setAttribute(entity.getAttribute());
        dto.setConditionType(entity.getConditionType());
        dto.setAttributeType(entity.getAttributeType());
        dto.setValue(entity.getValue());
        dto.setConditionId(entity.getCondition_id());
        return dto;
    }

    // Map CatelogConditionDto to CatelogConditionEntity
    public static CatelogConditionEntity mapToEntity(CatelogConditionDto dto) {
        if (dto == null) {
            return null;
        }

        CatelogConditionEntity entity = new CatelogConditionEntity();
        entity.setAttribute(dto.getAttribute());
        entity.setConditionType(dto.getConditionType());
        entity.setAttributeType(dto.getAttributeType());
        entity.setValue(dto.getValue());
        return entity;
    }
}
