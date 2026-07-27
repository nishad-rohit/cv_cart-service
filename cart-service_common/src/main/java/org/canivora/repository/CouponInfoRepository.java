package org.canivora.repository;

import javax.transaction.Transactional;

import org.canivora.entity.CartRuleEntity;
import org.canivora.entity.CouponCodeInfoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CouponInfoRepository extends JpaRepository<CouponCodeInfoEntity, String>, JpaSpecificationExecutor<CouponCodeInfoEntity> {
	
	@Transactional
	void deleteByCartRule(CartRuleEntity entity);
}
