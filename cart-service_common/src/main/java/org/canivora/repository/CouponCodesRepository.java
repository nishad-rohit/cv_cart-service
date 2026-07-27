package org.canivora.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.canivora.entity.CouponCodeEntity;
import org.canivora.entity.CouponCodeInfoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CouponCodesRepository extends JpaRepository<CouponCodeEntity, String>, JpaSpecificationExecutor<CouponCodeEntity> {

	List<CouponCodeEntity> findByCouponCodeInfoEntity(CouponCodeInfoEntity couponCodeInfo);
	CouponCodeEntity findByCouponCode(String couponCode);
	
	@Query(value = "SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM tbl_coupon_codes r "
            + "WHERE r.coupon_code = :couponCode AND r.expiration_date < :currentDate", nativeQuery = true)
	boolean isCouponExpired(@Param("couponCode") String couponCode, @Param("currentDate") LocalDateTime currentDate);

}
