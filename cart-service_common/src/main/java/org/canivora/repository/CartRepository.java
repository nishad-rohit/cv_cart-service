package org.canivora.repository;

import org.canivora.entity.CartEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CartRepository extends JpaRepository<CartEntity, String>, JpaSpecificationExecutor<CartEntity> {
    CartEntity findByUserId(String userId);
}
