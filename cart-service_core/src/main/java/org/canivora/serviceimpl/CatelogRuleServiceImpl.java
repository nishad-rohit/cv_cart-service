package org.canivora.serviceimpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.constant.CartConstant;
import org.canivora.dto.CatelogRuleDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.entity.CatelogRuleEntity;
import org.canivora.enums.Error;
import org.canivora.enums.ReqResConstant;
import org.canivora.exception.CustomGlobalException;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.CatelogRuleMapper;
import org.canivora.repository.CatelogRuleRepository;
import org.canivora.service.CatelogRuleService;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.CommonUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CatelogRuleServiceImpl implements CatelogRuleService {

    private final CatelogRuleRepository catelogRuleRepository;

    @Override
    public RequestWrapperDTO<CatelogRuleDto, CatelogRuleDto> addCatelogRule(CatelogRuleDto catelogRuleDto) {
        try {
            if (catelogRuleDtoInvalidToCreate(catelogRuleDto)) {
                throw new CustomGlobalException(
                        String.format(Error.ERROR_CREATE.getDescription(), ReqResConstant.CATELOG_RULE.getDescription()),
                        Error.ERROR_CREATE.getCode()
                );
            }
            CatelogRuleEntity savedCatelogRule = catelogRuleRepository.save(CatelogRuleMapper.mapToEntity(catelogRuleDto));
            if (CommonUtil.isNullOrEmpty(savedCatelogRule)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(
                    catelogRuleDto,
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    CatelogRuleMapper.mapToDto(savedCatelogRule),
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS)
            );
        } catch (Exception ex) {
        	ex.printStackTrace();
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(CartConstant.NAME + " " + CartConstant.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
    }

    private boolean catelogRuleDtoInvalidToCreate(CatelogRuleDto catelogRuleDto) {
        return catelogRuleDto == null || CommonUtil.isNullOrEmpty(catelogRuleDto.getSettings().getChannels()) ||
                CommonUtil.isNullOrEmpty(catelogRuleDto.getSettings().getCustomerGroups()) ||
                CommonUtil.isNullOrEmpty(catelogRuleDto.getDiscountAmount());
    }

    @Override
    public RequestWrapperDTO<Object, List<CatelogRuleDto>> getAllCatelogRule(Integer page, Integer size) {
        try {
        	Page<CatelogRuleEntity> catelogRuleList = catelogRuleRepository
        			.findAll(CommonUtils.getPageRequest(page, size, Sort.by(Sort.Order.desc("catelogRuleId"))));

            if (CommonUtil.isNullOrEmpty(catelogRuleList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(catelogRuleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(
                    null,
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    catelogRuleList.stream().map(CatelogRuleMapper::mapToDto).collect(Collectors.toList()),
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS), pageDetails);
        } catch (Exception e) {
        	e.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, CatelogRuleDto> getCatelogRuleById(String catelogRuleId) {
        try {
            if (StringUtils.isBlank(catelogRuleId)) {
                throw new RecordNotFoundException();
            }
            CatelogRuleEntity savedCatelogRule = catelogRuleRepository.findById(catelogRuleId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedCatelogRule)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(
                    catelogRuleId,
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    CatelogRuleMapper.mapToDto(savedCatelogRule),
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS)
            );
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, CatelogRuleDto> updateCatelogRule(CatelogRuleDto catelogRuleDto) {
        try {
            if (StringUtils.isBlank(catelogRuleDto.getCatalogRuleId())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            CatelogRuleEntity savedCatelogRuleEntity = catelogRuleRepository
            		.findById(catelogRuleDto.getCatalogRuleId()).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));

            CatelogRuleEntity updatedCatelogRule = catelogRuleRepository
            		.save(CatelogRuleMapper.mapToUpdateEntity(catelogRuleDto, savedCatelogRuleEntity));
            if (CommonUtil.isNullOrEmpty(updatedCatelogRule)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(
                    catelogRuleDto,
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    CatelogRuleMapper.mapToDto(updatedCatelogRule),
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS)
            );
        } catch (RecordNotFoundException e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(CartConstant.NAME + " " + CartConstant.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteCatelogRuleById(String catelogRuleId) {
        try {
            if (StringUtils.isBlank(catelogRuleId)) {
                throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
            }
            CatelogRuleEntity savedCatelogRuleEntity = catelogRuleRepository.findById(catelogRuleId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));

            if (CommonUtil.isNullOrEmpty(savedCatelogRuleEntity)) {
                throw new CustomGlobalException(
                        String.format(Error.ERROR_NO_RECORD.getDescription(), ReqResConstant.CATELOG_RULE.getDescription()),
                        Error.ERROR_NO_RECORD.getCode()
                );
            }
            catelogRuleRepository.deleteById(catelogRuleId);
            return CommonRequestWrapperUtil.buildRequestWrapper(
                    catelogRuleId,
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    null,
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS)
            );
        } catch (Exception e) {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

	@Override
	public RequestWrapperDTO<Object, List<CatelogRuleDto>> getAllCatelogRuleBetweenCurrentDate(
			LocalDateTime currentDate) {
        try {
        	List<CatelogRuleEntity> catelogRuleList = catelogRuleRepository
        			.findAllByCurrentDate(currentDate);

            if (CommonUtil.isNullOrEmpty(catelogRuleList)) {
                return CommonRequestWrapperUtil.buildRequestWrapper(
                        null,
                        ReqResConstant.CATELOG_RULE.getDescription(), null,
                        ReqResConstant.CATELOG_RULE.getDescription(),
                        CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS));
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(
                    null,
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    catelogRuleList.stream().map(CatelogRuleMapper::mapToDto).collect(Collectors.toList()),
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS));
        } catch (Exception e) {
        	e.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }
}

