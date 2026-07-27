package org.canivora.utils;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.ObjectUtils;
import org.canivora.constant.CartConstant;
import org.canivora.dto.StatusResponse;
import org.canivora.dto.CatelogRuleDto;
import org.canivora.dto.product.ProductDto;
import org.canivora.entity.CartRuleEntity;
import org.canivora.enums.ActionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;

@Component
public class CommonUtils {
    public static List<StatusResponse> getStatus(HttpStatus httpStatus, String message) {
        StatusResponse status = new StatusResponse();
        status.setCode(String.valueOf(httpStatus.value()));
        status.setMessage(message);
        return Collections.singletonList(status);
    }
    public static BigDecimal getConvertedValue(BigDecimal value, BigDecimal exchangeRate) {
        return (exchangeRate != null) ? value.multiply(exchangeRate).setScale(2, RoundingMode.HALF_DOWN) : BigDecimal.ZERO;
    }
    
    public static PageRequest getPageRequest(@Nullable Integer page, @Nullable Integer size,
            String sortBy) {
		return PageRequest.of(ObjectUtils.isEmpty(page) ? CartConstant.DEFAULT_PAGE : page
		, ObjectUtils.isEmpty(size) ? CartConstant.DEFAULT_PAGE_SIZE : size,
		Sort.by(Sort.Direction.DESC, sortBy));
		}
    
    public static PageRequest getPageRequest(@Nullable int page, @Nullable int size, Sort sort) {
		return PageRequest.of(page, size, sort);
	}
    
    public static ProductDto applyPromotionsToProduct(List<CatelogRuleDto> promotionList, ProductDto productDto1, CartRuleEntity cartRuleDto) {
        if (promotionList == null || promotionList.isEmpty() && productDto1 != null && cartRuleDto!=null) {
        	if (!CommonUtil.isNullOrEmpty(cartRuleDto.getConditions()))
        	{
	        	for (var condition : cartRuleDto.getConditions()) {
	                if (condition == null) {
	                    continue;
	                }
	
	                // Apply category-based promotion
	                if ("category".equalsIgnoreCase(condition.getAttribute()) 
	                        && "contain".equalsIgnoreCase(condition.getConditionType()) 
	                        && productDto1.getCategoryId() != null 
	                        && !productDto1.getCategoryId().isEmpty() 
	                        && productDto1.getCategoryId().contains(condition.getValue())) {
	
	                    applyDiscount(cartRuleDto, productDto1);
	                }
	
	                // Apply attribute-based promotion
	                if (productDto1.getProductAttribute() != null 
	                        && !productDto1.getProductAttribute().isEmpty() 
	                        && !"category".equalsIgnoreCase(condition.getAttribute())) {
	
	                    for (var e1 : productDto1.getProductAttribute()) {
	                        if (e1 != null && e1.getAttributeValue() != null 
	                                && e1.getAttributeValue().equalsIgnoreCase(condition.getValue()) 
	                                && e1.getAttributeCode() != null 
	                                && e1.getAttributeCode().equalsIgnoreCase(condition.getAttribute())) {
	
	                            applyDiscount(cartRuleDto, productDto1);
	                        }
	                    }
	                }
	            }
        	}
        	else {
        		 applyDiscount(cartRuleDto, productDto1);
        	}
        
        }
        else {
	        for (CatelogRuleDto promotion : promotionList) {
	            if (promotion == null || promotion.getConditions() == null || promotion.getConditions().getConditions() == null) {
	                continue; // Skip invalid promotions
	            }
	
	            for (var condition : promotion.getConditions().getConditions()) {
	                if (condition == null) {
	                    continue;
	                }
	
	                // Apply category-based promotion
	                if ("category".equalsIgnoreCase(condition.getAttribute()) 
	                        && "contain".equalsIgnoreCase(condition.getConditionType()) 
	                        && productDto1.getCategoryId() != null 
	                        && !productDto1.getCategoryId().isEmpty() 
	                        && productDto1.getCategoryId().contains(condition.getValue())) {
	
	                    applyDiscount(promotion, productDto1);
	                }
	
	                // Apply attribute-based promotion
	                if (productDto1.getProductAttribute() != null 
	                        && !productDto1.getProductAttribute().isEmpty() 
	                        && !"category".equalsIgnoreCase(condition.getAttribute())) {
	
	                    for (var e1 : productDto1.getProductAttribute()) {
	                        if (e1 != null && e1.getAttributeValue() != null 
	                                && e1.getAttributeValue().equalsIgnoreCase(condition.getValue()) 
	                                && e1.getAttributeCode() != null 
	                                && e1.getAttributeCode().equalsIgnoreCase(condition.getAttribute())) {
	
	                            applyDiscount(promotion, productDto1);
	                        }
	                    }
	                }
	            }
	        }
        }
		return productDto1;
    }

    /**
     * Applies a discount to a product based on a given promotion.
     */
    private static void applyDiscount(CatelogRuleDto promotion, ProductDto productDto1) {
        if (promotion.getDiscountAmount() == null || productDto1.getPrice() == null) {
            return; // Exit if no discount or price is available
        }

        if ("FIXED_AMOUNT".equalsIgnoreCase(promotion.getActionType())) {
            productDto1.setPromotionAmount(
                productDto1.getPrice().subtract(new BigDecimal(promotion.getDiscountAmount().toString()))
            );
        } else {
            BigDecimal hundred = new BigDecimal("100");
            BigDecimal discountMultiplier = BigDecimal.ONE.subtract(
                new BigDecimal(promotion.getDiscountAmount().toString()).divide(hundred, 10, RoundingMode.HALF_UP)
            );
            productDto1.setPromotionAmount(
                productDto1.getPrice().multiply(discountMultiplier).setScale(2, RoundingMode.HALF_UP)
            );
        }
    }
    
    private static void applyDiscount(CartRuleEntity promotion, ProductDto productDto1) {
        if (promotion.getDiscountAmount() == null || productDto1.getPrice() == null) {
            return; // Exit if no discount or price is available
        }

        if (promotion.getActionType().equals(ActionType.FIXED_AMOUNT)) {
            productDto1.setPromotionAmount(
                productDto1.getPrice().subtract(new BigDecimal(promotion.getDiscountAmount().toString()))
            );
        } else {
            BigDecimal hundred = new BigDecimal("100");
            BigDecimal discountMultiplier = BigDecimal.ONE.subtract(
                new BigDecimal(promotion.getDiscountAmount().toString()).divide(hundred, 10, RoundingMode.HALF_UP)
            );
            productDto1.setPromotionAmount(
                productDto1.getPrice().multiply(discountMultiplier).setScale(2, RoundingMode.HALF_UP)
            );
        }
    }


}
