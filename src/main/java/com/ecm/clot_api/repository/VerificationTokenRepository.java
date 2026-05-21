package com.ecm.clot_api.repository;

import com.ecm.clot_api.entity.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {

    Optional<VerificationToken> findTopByEmailOrderByExpiresAtDesc(String email);

    Optional<VerificationToken> findTopByPhoneOrderByExpiresAtDesc(String phone);

    @Modifying
    @Transactional
    @Query("DELETE FROM VerificationToken t WHERE t.email = :email")
    void deleteAllByEmail(String email);

    @Modifying
    @Transactional
    @Query("DELETE FROM VerificationToken t WHERE t.phone = :phone")
    void deleteAllByPhone(String phone);
}
