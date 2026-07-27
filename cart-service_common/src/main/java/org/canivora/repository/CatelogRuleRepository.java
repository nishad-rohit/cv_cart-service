package org.canivora.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.canivora.entity.CatelogRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CatelogRuleRepository  extends JpaRepository<CatelogRuleEntity, String>, JpaSpecificationExecutor<CatelogRuleEntity> {

	@Query(value = "SELECT * FROM tbl_catelog_rule r WHERE :currentDate BETWEEN "
			+ "r.marketing_time_from AND r.marketing_time_to AND r.status = true", nativeQuery = true)
    List<CatelogRuleEntity> findAllByCurrentDate(@Param("currentDate") LocalDateTime currentDate);


}
