package com.biosign.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.biosign.entity.Fingerprint;
import com.biosign.entity.User;

@Repository
public interface FingerprintRepository extends JpaRepository<Fingerprint, Long> {

    // Find fingerprint by user
    Optional<Fingerprint> findByUser(User user);

    // Check if user already has a fingerprint
    boolean existsByUser(User user);

    // Find by fingerprint hash
    Optional<Fingerprint> findByFingerprintHash(String fingerprintHash);

}