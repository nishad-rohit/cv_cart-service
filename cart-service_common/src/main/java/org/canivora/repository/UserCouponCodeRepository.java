package org.canivora.repository;

import java.util.List;

import org.canivora.entity.UserCouponCodeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface UserCouponCodeRepository extends JpaRepository<UserCouponCodeEntity, String>, JpaSpecificationExecutor<UserCouponCodeEntity> {

	List<UserCouponCodeEntity> findByCouponCodeAndUserId(String couponCode, String userId);
	int countByCouponCode(String couponCode);
}
