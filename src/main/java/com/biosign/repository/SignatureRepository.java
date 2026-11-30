package com.biosign.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biosign.entity.Signature;
import com.biosign.entity.User;

public interface SignatureRepository extends JpaRepository<Signature, Long> {

    Optional<Signature> findByUser(User user);
    Optional<Signature> findBySignatureId(String signatureId);

    boolean existsByUser(User user);
}