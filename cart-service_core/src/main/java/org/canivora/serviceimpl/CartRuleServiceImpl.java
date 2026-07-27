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
import org.canivora.dto.AddCartDto;
import org.canivora.dto.CartRuleDto;
import org.canivora.dto.CatelogRuleDto;
import org.canivora.dto.CouponCodeDto;
import org.canivora.dto.CouponInfoDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.UserDto;
import org.canivora.entity.CartEntity;
import org.canivora.entity.CartRuleEntity;
import org.canivora.entity.CouponCodeEntity;
import org.canivora.entity.CouponCodeInfoEntity;
import org.canivora.entity.UserCouponCodeEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.enums.ReqResConstant;
import org.canivora.exception.CustomGlobalException;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.CartMapper;
import org.canivora.mapper.CartRuleMapper;
import org.canivora.mapper.CouponCodeInfoMapper;
import org.canivora.mapper.CouponCodeMapper;
import org.canivora.repository.CartRepository;
import org.canivora.repository.CartRuleRepository;
import org.canivora.repository.CouponCodesRepository;
import org.canivora.repository.CouponInfoRepository;
import org.canivora.repository.UserCouponCodeRepository;
import org.canivora.service.CartRuleService;
import org.canivora.serviceimpl.integration.UserServiceImpl;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.CommonUtils;
import org.canivora.utils.CouponCodeGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CartRuleServiceImpl implements CartRuleService {
    private final CartRuleRepository cartRuleRepository;
    private final CouponInfoRepository couponInfoRepository;
    private final CouponCodesRepository couponCodeRepository;
    private final CatelogRuleServiceImpl catelogRuleService;
    private final CartRepository cartRepository;
    private final UserServiceImpl userService;
    private final UserCouponCodeRepository userCouponCodeRepository;
    
    @Override
    public RequestWrapperDTO<CartRuleDto, CartRuleDto> addCartRule(CartRuleDto cartRuleDto) {
        try {
            if (cartRuleDtoInvalidToCreate(cartRuleDto)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.CITY.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
            CartRuleEntity saveCatalogRule=cartRuleRepository.save(CartRuleMapper.mapToEntity(cartRuleDto));
            if (CommonUtil.isNullOrEmpty(saveCatalogRule)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(cartRuleDto, ReqResConstant.CART_RULE.getDescription(),
                    CartRuleMapper.mapToDto(saveCatalogRule), ReqResConstant.CART_RULE.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS));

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

    private boolean cartRuleDtoInvalidToCreate(CartRuleDto cartRuleDto) {
        return cartRuleDto == null || CommonUtil.isNullOrEmpty(cartRuleDto.getSettings()) && 
        		CommonUtil.isNullOrEmpty(cartRuleDto.getSettings().getCartChannels()) ||
                CommonUtil.isNullOrEmpty(cartRuleDto.getSettings().getCartCustomerGroups() ) 
                || CommonUtil.isNullOrEmpty(cartRuleDto.getDiscountAmount());
    }

    @Override
    public RequestWrapperDTO<Object, List<CartRuleDto>> getAllCartRule(Integer page, Integer size) {
        try {
            Page<CartRuleEntity> cartRuleList = cartRuleRepository
            		.findAll(CommonUtils.getPageRequest(page, size, Sort.by(Sort.Order.desc("cartRuleId"))));
            if (CommonUtil.isNullOrEmpty(cartRuleList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(cartRuleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, ReqResConstant.CART_RULE.getDescription(),
            		cartRuleList.stream().map(CartRuleMapper::mapToDto).collect(Collectors.toList()),
                    ReqResConstant.CART_RULE.getDescription(), CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS), pageDetails);

         } catch (Exception e)
        {
        	 e.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, CartRuleDto> getCartRuleById(String cartRuleId) {
        try {
            if (StringUtils.isBlank(cartRuleId) ) {
                throw new RecordNotFoundException();
            }
            CartRuleEntity savedCatalogRule = cartRuleRepository.findById(cartRuleId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedCatalogRule)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(cartRuleId, ReqResConstant.CART_RULE.getDescription(),
                    CartRuleMapper.mapToDto(savedCatalogRule), ReqResConstant.CART_RULE.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS));
         } catch (Exception e)
        {
        	 e.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, CartRuleDto> updateCartRule(CartRuleDto catalogRuleDto) {
        try {
            if (StringUtils.isBlank(catalogRuleDto.getCartRuleId()) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            CartRuleEntity savedSliderEntity = cartRuleRepository.findById(catalogRuleDto.getCartRuleId()).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));

            CartRuleEntity saveCatalogRule=cartRuleRepository.save(CartRuleMapper.mapToUpdateEntity(catalogRuleDto, savedSliderEntity));
            if (CommonUtil.isNullOrEmpty(saveCatalogRule)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(catalogRuleDto, ReqResConstant.CART_RULE.getDescription(),
                    CartRuleMapper.mapToDto(saveCatalogRule), ReqResConstant.CART_RULE.getDescription(), CommonUtils.getStatus(HttpStatus.OK,
                            CartConstant.SUCCESS));
         }catch (RecordNotFoundException e) {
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
    public RequestWrapperDTO<String, Object> deleteCartRuleById(String cartRuleId) {
        try {
            if (StringUtils.isBlank(cartRuleId) ) {
                throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
            }
            CartRuleEntity savedSliderEntity = cartRuleRepository.findById(cartRuleId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));

            if (CommonUtil.isNullOrEmpty(savedSliderEntity)) {
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.CITY.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
            couponInfoRepository.deleteByCartRule(savedSliderEntity);
           // cartRuleRepository.deleteById(cartRuleId);
            return CommonRequestWrapperUtil.buildRequestWrapper(cartRuleId, ReqResConstant.CART_RULE.getDescription(), null,
                    ReqResConstant.CART_RULE.getDescription(), CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS));
         } catch (Exception e)
        {
        	 e.printStackTrace();
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Transactional
    @Override
    public RequestWrapperDTO<CartRuleDto, CartRuleDto> autoGenerateCoupon(CartRuleDto cartRuleDto) {
        try {
            // Validate input
            if (CommonUtil.isNullOrEmpty(cartRuleDto)) {
                throw new CustomGlobalException(
                    String.format(Error.ERROR_CREATE.getDescription(), Domain.CITY.getDescription()),
                    Error.ERROR_CREATE.getCode()
                );
            }
            if (StringUtils.isBlank(cartRuleDto.getCartRuleId())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            // Fetch existing cart rule entity
            CartRuleEntity cartEntity = cartRuleRepository.findById(cartRuleDto.getCartRuleId())
                .orElseThrow(() -> new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));

            // Fetch previous coupon codes (Ensure it's eagerly fetched)
            List<CouponCodeEntity> previousCoupons = couponCodeRepository.findByCouponCodeInfoEntity(cartEntity.getCouponCodeInfo());

            // Generate new coupon codes
            CouponInfoDto couponInfoDto = cartRuleDto.getCouponInfoDto();
            List<String> generatedCoupons = CouponCodeGenerator.generateCouponCodes(
                couponInfoDto.getCouponQuantity(),
                couponInfoDto.getCouponLength(),
                couponInfoDto.getCodeFormat(),
                couponInfoDto.getCodePrefix(),
                couponInfoDto.getCodeSuffix()
            );
            couponInfoDto.setExpiryDate(cartEntity.getEndsTill());

            // Convert generated coupon codes to DTOs
            List<CouponCodeDto> newCouponCodes = CouponCodeMapper.mapToCouponCodeDtos(generatedCoupons, couponInfoDto, cartEntity);

            if (newCouponCodes.isEmpty()) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }

            // Convert CouponInfoDto to entity
            CouponCodeInfoEntity couponInfoEntity;

            if (cartRuleDto.getCouponInfoDto() != null && cartRuleDto.getCouponInfoDto().getCouponInfoId() != null) {
                couponInfoEntity = couponInfoRepository.findById(cartRuleDto.getCouponInfoDto().getCouponInfoId())
                                                       .orElseThrow(() -> new RecordNotFoundException("Coupon Info not found"));

                CouponCodeInfoMapper.updateEntity(couponInfoEntity, couponInfoDto); // Update existing entity
            } else {
                couponInfoEntity = CouponCodeInfoMapper.mapToEntity(couponInfoDto); // Create new entity
            }

            couponInfoEntity.setCartRule(cartEntity); // Associate with CartRuleEntity

            // Convert and store new generated coupons
            List<CouponCodeEntity> newCouponEntities = newCouponCodes.stream()
                .map(dto -> {
                    CouponCodeEntity entity = CouponCodeMapper.mapToEntity(dto);
                    entity.setCouponCodeInfoEntity(couponInfoEntity); // Associate with coupon info
                    return entity;
                })
                .collect(Collectors.toList());

            // Merge previous and new coupons
            List<CouponCodeEntity> allCoupons = new ArrayList<>(previousCoupons);
            allCoupons.addAll(newCouponEntities);

            // Save Coupon Info first to ensure ID is generated
            couponInfoEntity.setCouponCodes(allCoupons); // Set all coupons in info entity
            couponInfoRepository.save(couponInfoEntity);

            // Link cart rule to coupon info
            cartEntity.setCouponCodeInfo(couponInfoEntity);
            cartRuleRepository.save(cartEntity);

            // Map all coupons back to DTOs
            List<CouponCodeDto> allCouponDtos = allCoupons.stream()
                .map(CouponCodeMapper::mapToDto)
                .collect(Collectors.toList());

            // Set all coupons in the response
            couponInfoDto.setCouponCodes(allCouponDtos);

            return CommonRequestWrapperUtil.buildRequestWrapper(
                cartRuleDto,
                ReqResConstant.CART_RULE.getDescription(),
                CartRuleMapper.mapToDto(cartEntity),
                ReqResConstant.CART_RULE.getDescription(),
                CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS)
            );

        } catch (Exception ex) {
            ex.printStackTrace();
            if (ex.getCause() instanceof ConstraintViolationException &&
                StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(CartConstant.NAME + " " + CartConstant.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }


	@Override
	public RequestWrapperDTO<CartRuleDto, Object> deleteCouponById(CartRuleDto cartRuleDto) {
        try {
            if (CommonUtil.isNullOrEmpty(cartRuleDto.getCouponCodes()) ) {
            	throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.CITY.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
            
            cartRuleDto.getCouponCodes().forEach(e -> couponCodeRepository.deleteById(e));
            
            return CommonRequestWrapperUtil.buildRequestWrapper(cartRuleDto, ReqResConstant.CART_RULE.getDescription(), null,
                    ReqResConstant.CART_RULE.getDescription(), CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS_COUPON_DELETE));
         } catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }
	
	@Override
	public RequestWrapperDTO<Object, List<CartRuleDto>> getAllCartRuleBetweenCurrentDate(
			LocalDateTime currentDate) {
        try {
        	List<CartRuleEntity> cartRuleList = cartRuleRepository
        			.findAllByCurrentDate(currentDate);

            if (CommonUtil.isNullOrEmpty(cartRuleList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(
                    null,
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    cartRuleList.stream().map(CartRuleMapper::mapToDto).collect(Collectors.toList()),
                    ReqResConstant.CATELOG_RULE.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS));
        } catch (Exception e) {
        	e.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }
	
	@Override
    public RequestWrapperDTO<String, CouponCodeDto> getCouponById(String couponCode) {
        try {
            if (StringUtils.isBlank(couponCode) ) {
                throw new RecordNotFoundException();
            }
             CouponCodeEntity savedCouponRule = couponCodeRepository.findByCouponCode(couponCode);
            if (CommonUtil.isNullOrEmpty(savedCouponRule)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(couponCode, ReqResConstant.COUPON_CODE.getDescription(),
                    CouponCodeMapper.mapToDto(savedCouponRule), ReqResConstant.COUPON_CODE.getDescription(),
                    CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS));
         } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

	@Override
	public RequestWrapperDTO<String, AddCartDto> getDiscountedPriceByCoupon(String couponCode, String token,
			String currencyCode, String locale) {
		try {
			    if (isCouponExpired(couponCode, LocalDateTime.now())) {
			        throw new RecordNotFoundException(CartConstant.COUPON_EXPIRED);
			    }

			    UserDto userDetails = userService.getUserByToken(token.replace("Bearer ", "").trim());
			    CouponCodeEntity couponCodeEntry = couponCodeRepository.findByCouponCode(couponCode);

			    if (CommonUtil.isNullOrEmpty(couponCodeEntry)) {
			        throw new RecordNotFoundException(Error.COUPON_NOT_FOUND.getDescription());
			    }

			    CartRuleEntity cartRuleEntity = couponCodeEntry.getCouponCodeInfoEntity().getCartRule();

			    if (CommonUtil.isNullOrEmpty(userDetails) || CommonUtil.isNullOrEmpty(cartRuleEntity)) {
			        throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
			    }

			    // ✅ Fetch total coupon usage count
			    int totalCouponUsage = userCouponCodeRepository.countByCouponCode(couponCode);
			    
			    // ✅ Check total coupon usage limit (userPerCoupon)
			    if (!CommonUtil.isNullOrEmpty(cartRuleEntity.getUserPerCoupon()) && 
			        totalCouponUsage >= cartRuleEntity.getUserPerCoupon()) {
			        throw new RecordNotFoundException(CartConstant.COUPON_LIMIT_REACHED);
			    }

			    // ✅ Fetch user's history of using this coupon
			    List<UserCouponCodeEntity> userCouponHistory = 
			        userCouponCodeRepository.findByCouponCodeAndUserId(couponCode, userDetails.getUserId());

			    // ✅ Check individual user usage limit (usagePerCustomer)
			    if (!CommonUtil.isNullOrEmpty(userCouponHistory) && 
			        !CommonUtil.isNullOrEmpty(cartRuleEntity.getUsagePerCustomer()) &&
			        userCouponHistory.size() >= cartRuleEntity.getUsagePerCustomer()) {
			        throw new RecordNotFoundException(CartConstant.COUPON_ALREADY_USED);
			    }

			    CartEntity cartEntity = cartRepository.findByUserId(userDetails.getUserId());
			    RequestWrapperDTO<Object, List<CatelogRuleDto>> response = null;
			    List<CatelogRuleDto> promotionList = null;

			    try {
			        response = catelogRuleService.getAllCatelogRuleBetweenCurrentDate(LocalDateTime.now());
			        promotionList = response.getResponse().get(ReqResConstant.CATELOG_RULE.getDescription());
			    } catch (Exception e) {
			        response = null;
			        promotionList = null;
			    }

			    if (CommonUtil.isNullOrEmpty(cartEntity)) {
			        throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
			    }

			    return CommonRequestWrapperUtil.buildRequestWrapper(
			        null, ReqResConstant.CART.getDescription(),
			        CartMapper.mapToAddCartWithCurrency(cartEntity, currencyCode, locale, promotionList, cartRuleEntity),
			        ReqResConstant.CART.getDescription(),
			        CommonUtils.getStatus(HttpStatus.OK, CartConstant.SUCCESS)
			    );

			} catch (Exception e) {
			    e.printStackTrace();
			    throw new RecordNotFoundException(e.getMessage());
			}
		}
	
	
	
	public Boolean isCouponExpired(String couponCode, LocalDateTime currentDate) {
        try {
        	boolean isCouponExpired = couponCodeRepository
        			.isCouponExpired(couponCode, currentDate);

            if (CommonUtil.isNullOrEmpty(isCouponExpired)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return isCouponExpired;
        } catch (Exception e) {
        	return false;
        }
    }

}