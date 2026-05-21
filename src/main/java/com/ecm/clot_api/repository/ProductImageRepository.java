package com.ecm.clot_api.repository;

import com.ecm.clot_api.entity.ProductImages;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImages, Long> {

    List<ProductImages> findByProductProductId(Long productId);

    @Query("SELECT pi FROM ProductImages pi WHERE pi.product.productId = :productId ORDER BY pi.productImageId")
    List<ProductImages> findAllByProductIdOrdered(@Param("productId") Long productId);

    void deleteByProductProductId(Long productId);
}
