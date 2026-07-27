package org.canivora.repository;

import org.canivora.entity.CartItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItemEntity, String>, JpaSpecificationExecutor<CartItemEntity> {
    Optional<CartItemEntity> findByCartCartIdAndProductId(String cartId, String productId);
 }