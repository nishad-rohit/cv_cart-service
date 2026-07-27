package org.canivora.service;

import java.time.LocalDateTime;
import java.util.List;

import javax.validation.Valid;

import org.canivora.dto.CatelogRuleDto;
import org.canivora.dto.RequestWrapperDTO;

public interface CatelogRuleService {
	RequestWrapperDTO<CatelogRuleDto, CatelogRuleDto> addCatelogRule(CatelogRuleDto catalogRuleDto);
    RequestWrapperDTO<Object, List<CatelogRuleDto>> getAllCatelogRule(Integer page, Integer size);
    RequestWrapperDTO<Object, CatelogRuleDto> getCatelogRuleById(@Valid String catelogRuleId);
    RequestWrapperDTO<Object, CatelogRuleDto> updateCatelogRule(CatelogRuleDto catalogRuleDto);
    RequestWrapperDTO<String, Object> deleteCatelogRuleById(@Valid String catelogRuleId);
	RequestWrapperDTO<Object, List<CatelogRuleDto>> getAllCatelogRuleBetweenCurrentDate(LocalDateTime currentDate);
}
