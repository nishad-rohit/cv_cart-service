package org.canivora.mapper;

import org.canivora.entity.CartRuleEntity;
import org.canivora.entity.CatelogConditionEntity;
import org.canivora.entity.CatelogSettingsEntity;
import org.canivora.enums.ConditionType;
import org.canivora.enums.CouponType;

import java.util.List;
import java.util.stream.Collectors;

import org.canivora.dto.CartRuleDto;
import org.canivora.dto.CatelogConditions;
import org.canivora.dto.CatelogSettingsDto;

public class CartRuleMapper {
	 public static CartRuleDto mapToDto(CartRuleEntity cartRuleEntity) {
		 if (cartRuleEntity == null) {
	         return null;
	     }

	     CartRuleDto dto = new CartRuleDto();
	     dto.setCartRuleId(cartRuleEntity.getCartRuleId());
	     dto.setName(cartRuleEntity.getName());
	     dto.setDescription(cartRuleEntity.getDescription());
	     dto.setActionType(cartRuleEntity.getActionType());
	     dto.setDiscountAmount(cartRuleEntity.getDiscountAmount());
	     dto.setEndOfOtherRules(cartRuleEntity.getEndOfOtherRules());
	     dto.setStatus(cartRuleEntity.getStatus());
	     dto.setStartsFrom(cartRuleEntity.getStartsFrom());
	     dto.setEndsTill(cartRuleEntity.getEndsTill());
	     dto.setAutoGenerateCoupon(cartRuleEntity.getAutoGenerateCoupon());
	     dto.setCouponCode(cartRuleEntity.getCouponCode());
	     dto.setUserPerCoupon(cartRuleEntity.getUserPerCoupon());
	     dto.setUsagePerCustomer(cartRuleEntity.getUsagePerCustomer());
	     dto.setFreeShipping(cartRuleEntity.getFreeShipping());
	     dto.setApplyToShipping(cartRuleEntity.getApplyToShipping());
	     dto.setBuyXQuantity(cartRuleEntity.getBuyXQuantity());
	     dto.setMaximumQuantity(cartRuleEntity.getMaximumQuantity());
	     dto.setDiscountQuantity(cartRuleEntity.getDiscountQuantity());
	     dto.setActionType(cartRuleEntity.getActionType());
	     dto.setCouponType(cartRuleEntity.getCouponType());
	     // Mapping CartConditions
	     if (cartRuleEntity.getConditions() != null && cartRuleEntity.getConditionType()!=null) {
	    	 CatelogConditions conditions = new CatelogConditions();
	         conditions.setConditionType(cartRuleEntity.getConditionType().toString());  // Set the type of condition
	         conditions.setConditions(
	             cartRuleEntity.getConditions()
	                 .stream()
	                 .map(CatelogConditionMapper::mapToDto)  // Map each condition
	                 .collect(Collectors.toList())
	         );
	         dto.setConditions(conditions);
	     }
	     
	     if (dto.getCouponType()!=null && dto.getCouponType().equals(CouponType.SPECIFIC_COUPON)
	        	 	&& "true".equalsIgnoreCase(dto.getAutoGenerateCoupon()))
	        {
	    	 dto.setCouponInfoDto(CouponCodeInfoMapper.mapToDto(cartRuleEntity.getCouponCodeInfo()));
	        }
	
	     // Mapping CartSettingsEntity to CartSettingsDto
	     if (cartRuleEntity.getSettings() != null) {
	         CatelogSettingsDto settingsDto = new CatelogSettingsDto();
	         settingsDto.setSettingsId(cartRuleEntity.getSettings().getSettingsId());
	         settingsDto.setPriority(cartRuleEntity.getSettings().getPriority());
	         settingsDto.setCartChannels(cartRuleEntity.getSettings().getCartChannels());
	         settingsDto.setCartCustomerGroups(cartRuleEntity.getSettings().getCartCustomerGroups());
	         settingsDto.setStatus(cartRuleEntity.getSettings().getStatus());
	         dto.setSettings(settingsDto);
	     }
	
	     return dto;
     }

	    public static  CartRuleEntity mapToEntity(CartRuleDto cartRuleDto) {
	        if (cartRuleDto == null) {
	            return null;
	        }
	        
	        CartRuleEntity entity = new CartRuleEntity();
		     entity.setCartRuleId(cartRuleDto.getCartRuleId());
		     entity.setName(cartRuleDto.getName());
		     entity.setDescription(cartRuleDto.getDescription());
		     entity.setActionType(cartRuleDto.getActionType());
		     entity.setDiscountAmount(cartRuleDto.getDiscountAmount());
		     entity.setEndOfOtherRules(cartRuleDto.getEndOfOtherRules());
		     entity.setStatus(cartRuleDto.getStatus());
		     entity.setStartsFrom(cartRuleDto.getStartsFrom());
		     entity.setEndsTill(cartRuleDto.getEndsTill());
		     entity.setAutoGenerateCoupon(cartRuleDto.getAutoGenerateCoupon());
		     entity.setCouponCode(cartRuleDto.getCouponCode());
		     entity.setUserPerCoupon(cartRuleDto.getUserPerCoupon());
		     entity.setUsagePerCustomer(cartRuleDto.getUsagePerCustomer());
		     entity.setFreeShipping(cartRuleDto.getFreeShipping());
		     entity.setApplyToShipping(cartRuleDto.getApplyToShipping());
		     entity.setBuyXQuantity(cartRuleDto.getBuyXQuantity());
		     entity.setMaximumQuantity(cartRuleDto.getMaximumQuantity());
		     entity.setDiscountQuantity(cartRuleDto.getDiscountQuantity());
		     entity.setCouponType(cartRuleDto.getCouponType());
		     if (cartRuleDto.getConditions()!=null)
		     {
		    	 entity.setConditionType(ConditionType.valueOf(cartRuleDto.getConditions().getConditionType()));
		     }
	        if (cartRuleDto.getConditions() != null && cartRuleDto.getConditions().getConditions() != null) {
	        	List<CatelogConditionEntity> conditionEntities  = cartRuleDto.getConditions().getConditions()  // Access the conditions list
	                .stream()
	                .map(CatelogConditionMapper::mapToEntity)  // Map each condition
	                .collect(Collectors.toList());

	            // Ensure both sides of the relationship are properly set
	            conditionEntities.forEach(condition -> condition.setCartRule(entity)); // Set the parent in each condition
	            entity.setConditions(conditionEntities); // Set the conditions in the entity
	        }

	        if (cartRuleDto.getCouponType()!=null && cartRuleDto.getCouponType().equals(CouponType.SPECIFIC_COUPON)
	        	 	&& "Yes".equalsIgnoreCase(cartRuleDto.getAutoGenerateCoupon()))
	        {
	        	entity.setCouponCodeInfo(CouponCodeInfoMapper.mapToEntity(cartRuleDto.getCouponInfoDto()));
	        }

	        // Mapping CatelogSettingsDto to CatelogSettingsEntity
	        if (cartRuleDto.getSettings() != null) {
	            CatelogSettingsEntity settingsEntity = new CatelogSettingsEntity();
	            settingsEntity.setPriority(cartRuleDto.getSettings().getPriority());  // Ensure correct data type for priority
	            settingsEntity.setCartChannels(cartRuleDto.getSettings().getCartChannels());
	            settingsEntity.setCartCustomerGroups(cartRuleDto.getSettings().getCartCustomerGroups());
	            settingsEntity.setStatus(cartRuleDto.getSettings().getStatus());

	            // Do not manually set settingsId here. Hibernate will handle it automatically.
	            entity.setSettings(settingsEntity);
	        }
	        return entity;
	    }

	    public static  CartRuleEntity mapToUpdateEntity(CartRuleDto cartRuleDto, CartRuleEntity entity) {
	        if (cartRuleDto == null || entity == null) {
	            return null;
	        }

		     entity.setName(cartRuleDto.getName());
		     entity.setDescription(cartRuleDto.getDescription());
		     entity.setActionType(cartRuleDto.getActionType());
		     entity.setDiscountAmount(cartRuleDto.getDiscountAmount());
		     entity.setEndOfOtherRules(cartRuleDto.getEndOfOtherRules());
		     entity.setStatus(cartRuleDto.getStatus());
		     entity.setStartsFrom(cartRuleDto.getStartsFrom());
		     entity.setEndsTill(cartRuleDto.getEndsTill());
		     entity.setAutoGenerateCoupon(cartRuleDto.getAutoGenerateCoupon());
		     entity.setCouponCode(cartRuleDto.getCouponCode());
		     entity.setUserPerCoupon(cartRuleDto.getUserPerCoupon());
		     entity.setUsagePerCustomer(cartRuleDto.getUsagePerCustomer());
		     entity.setFreeShipping(cartRuleDto.getFreeShipping());
		     entity.setApplyToShipping(cartRuleDto.getApplyToShipping());
		     entity.setBuyXQuantity(cartRuleDto.getBuyXQuantity());
		     entity.setMaximumQuantity(cartRuleDto.getMaximumQuantity());
		     entity.setDiscountQuantity(cartRuleDto.getDiscountQuantity());
		     entity.setCouponType(cartRuleDto.getCouponType());
		     if (cartRuleDto.getConditions()!=null)
		     {
		    	 entity.setConditionType(ConditionType.valueOf(cartRuleDto.getConditions().getConditionType()));
		     }
		  // Mapping CatelogConditions
		        if (cartRuleDto.getConditions() != null && cartRuleDto.getConditions().getConditions() != null) {
		        	entity.setConditions(
		        			cartRuleDto.getConditions().getConditions()  // Access the conditions list
		                    .stream()
		                    .map(CatelogConditionMapper::mapToEntity)  // Map each condition
		                    .collect(Collectors.toList())
		            );
		        }
		        
		        if (cartRuleDto.getCouponType()!=null && cartRuleDto.getCouponType().equals(CouponType.SPECIFIC_COUPON)
		        	 	&& "Yes".equalsIgnoreCase(cartRuleDto.getAutoGenerateCoupon()))
		        {
		        	entity.setCouponCodeInfo(CouponCodeInfoMapper.mapToEntity(cartRuleDto.getCouponInfoDto()));
		        }

		        // Mapping CatelogSettingsDto to CatelogSettingsEntity
		        if (cartRuleDto.getSettings() != null && entity.getSettings()!=null) {
		        	entity.getSettings().setPriority(cartRuleDto.getSettings().getPriority());
		        	entity.getSettings().setCartChannels(cartRuleDto.getSettings().getCartChannels());
		            entity.getSettings().setCartCustomerGroups(cartRuleDto.getSettings().getCartCustomerGroups());
		            entity.getSettings().setStatus(cartRuleDto.getSettings().getStatus());
		            entity.setSettings(entity.getSettings());
		        }
	        return entity;
	    }
	}


