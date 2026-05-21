package com.ecm.clot_api.repository;

import com.ecm.clot_api.entity.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SizeRepository extends JpaRepository<Size, Long> {

    Optional<Size> findBySizeNameIgnoreCase(String sizeName);

    boolean existsBySizeNameIgnoreCase(String sizeName);
}
