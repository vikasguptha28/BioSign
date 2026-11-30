package com.biosign.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.biosign.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByPhone(String phone);

    Optional<User> findByGovernmentIdNumber(String governmentIdNumber);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByGovernmentIdNumber(String governmentIdNumber);

}