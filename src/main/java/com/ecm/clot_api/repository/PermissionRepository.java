package com.ecm.clot_api.repository;

import com.ecm.clot_api.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByNameIgnoreCase(String name);
}
