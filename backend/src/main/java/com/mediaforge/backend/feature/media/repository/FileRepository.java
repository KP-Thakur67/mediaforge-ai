package com.mediaforge.backend.feature.media.repository;

import com.mediaforge.backend.feature.media.entity.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileRepository extends JpaRepository<FileEntity, Long> {

    List<FileEntity> findByUploadedByIdOrderByCreatedAtDesc(Long uploadedById);

    Optional<FileEntity> findByIdAndUploadedById(Long id, Long uploadedById);
}