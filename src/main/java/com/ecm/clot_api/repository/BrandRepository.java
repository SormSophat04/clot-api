package com.ecm.clot_api.repository;

import com.ecm.clot_api.entity.Brand;
import com.ecm.clot_api.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {

    Optional<Category> findByBrandNameIgnoreCase(String brandName);

    boolean existsByBrandNameIgnoreCase(String brandName);
}
