package com.ecm.clot_api.repository;

import com.ecm.clot_api.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByBrandBrandId(Long brandId);

    List<Product> findDistinctByColorsColorId(Long colorId);

    List<Product> findDistinctBySizesSizeId(Long sizeId);

    List<Product> findByCategoryCategoryId(Long categoryId);

    List<Product> findDistinctByColorsColorIdIn(List<Long> colorIds);

    List<Product> findDistinctBySizesSizeIdIn(List<Long> sizeIds);

    List<Product> findDistinctByColorsColorIdInAndSizesSizeIdIn(List<Long> colorIds, List<Long> sizeIds);

    @Query("SELECT p FROM Product p WHERE LOWER(p.productName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Product> searchByName(@Param("name") String productName);

    @Query("SELECT DISTINCT p FROM Product p JOIN p.colors c WHERE p.brand.brandId = :brandId AND c.colorId = :colorId")
    List<Product> findByBrandAndColor(@Param("brandId") Long brandId, @Param("colorId") Long colorId);
}
