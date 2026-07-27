package org.canivora.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.canivora.entity.CartRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CartRuleRepository extends JpaRepository<CartRuleEntity, String>, JpaSpecificationExecutor<CartRuleEntity> {

	@Query(value = "SELECT * FROM tbl_cart_rules r WHERE :currentDate BETWEEN "
			+ "r.starts_from AND r.ends_till AND r.status = 'true'", nativeQuery = true)
	List<CartRuleEntity> findAllByCurrentDate(LocalDateTime currentDate);
}
