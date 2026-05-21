package com.ecm.clot_api.repository;

import com.ecm.clot_api.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findTopByIdentifierOrderByExpiresAtDesc(String identifier);

    @Modifying
    @Transactional
    @Query("DELETE FROM PasswordResetToken t WHERE t.identifier = :identifier")
    void deleteAllByIdentifier(String identifier);
}
