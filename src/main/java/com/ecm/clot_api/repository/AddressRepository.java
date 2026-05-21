package com.ecm.clot_api.repository;

import com.ecm.clot_api.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUserUserIdOrderByDefaultAddressDescAddressIdDesc(Long userId);

    Optional<Address> findByAddressIdAndUserUserId(Long addressId, Long userId);

    Optional<Address> findByUserUserIdAndDefaultAddressTrue(Long userId);

    Optional<Address> findFirstByUserUserIdOrderByAddressIdAsc(Long userId);

    boolean existsByUserUserIdAndDefaultAddressTrue(Long userId);

    @Modifying
    @Query("UPDATE Address a SET a.defaultAddress = false WHERE a.user.userId = :userId")
    void clearDefaultForUser(@Param("userId") Long userId);
}
