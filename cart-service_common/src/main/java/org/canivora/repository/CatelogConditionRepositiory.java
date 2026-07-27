package org.canivora.repository;

import java.util.List;

import org.canivora.entity.CatelogConditionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CatelogConditionRepositiory  extends JpaRepository<CatelogConditionEntity, String>,
JpaSpecificationExecutor<CatelogConditionEntity> {

	List<CatelogConditionEntity> findByAttributeAndValue(String attribute, String value);

}
