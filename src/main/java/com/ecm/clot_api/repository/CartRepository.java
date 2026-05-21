package com.ecm.clot_api.repository;

import com.ecm.clot_api.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    List<Cart> findByUserUserId(Long userId);

    @Query("SELECT c FROM Cart c JOIN FETCH c.product WHERE c.user.userId = :userId")
    List<Cart> findByUserWithProduct(@Param("userId") Long userId);

    Optional<Cart> findByUserUserIdAndProductProductId(Long userId, Long productId);

    boolean existsByUserUserIdAndProductProductId(Long userId, Long productId);

    void deleteByUserUserId(Long userId);

    void deleteByUserUserIdAndProductProductId(Long userId, Long productId);

    void deleteByProductProductId(Long productId);

    long countByUserUserId(Long userId);
}
