package com.biosign.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biosign.entity.Document;
import com.biosign.entity.User;

public interface DocumentRepository
        extends JpaRepository<Document, Long> {

    long countByUser(User user);

    long countByUserAndStatus(User user, String status);

    List<Document> findTop5ByUserOrderByUploadedAtDesc(User user);

    List<Document> findByUserOrderByUploadedAtDesc(User user);

    List<Document> findByUserAndStatusOrderByUploadedAtDesc(
            User user,
            String status);

    Optional<Document> findByDocumentHash(String documentHash);
}