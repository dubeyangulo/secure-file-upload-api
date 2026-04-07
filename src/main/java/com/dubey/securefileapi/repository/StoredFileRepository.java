package com.dubey.securefileapi.repository;

import com.dubey.securefileapi.entity.StoredFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {
    List<StoredFile> findByOwnerUsername(String ownerUsername);
    Optional<StoredFile> findByIdAndOwnerUsername(Long id, String ownerUsername);
}