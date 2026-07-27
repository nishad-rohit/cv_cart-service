package org.canivora.repository;

import org.canivora.entity.CartItemInventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CartItemInventoryRepository extends JpaRepository<CartItemInventoryEntity, String>,
        JpaSpecificationExecutor<CartItemInventoryEntity> {
}
