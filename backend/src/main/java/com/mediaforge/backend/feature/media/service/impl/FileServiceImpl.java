package com.mediaforge.backend.feature.media.service.impl;

import com.mediaforge.backend.common.exception.BadRequestException;
import com.mediaforge.backend.common.exception.FileStorageException;
import com.mediaforge.backend.common.exception.ResourceNotFoundException;
import com.mediaforge.backend.config.properties.FileStorageProperties;
import com.mediaforge.backend.feature.auth.entity.User;
import com.mediaforge.backend.feature.media.dto.response.FileResponse;
import com.mediaforge.backend.feature.media.entity.FileEntity;
import com.mediaforge.backend.feature.media.mapper.FileMapper;
import com.mediaforge.backend.feature.media.repository.FileRepository;
import com.mediaforge.backend.feature.media.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class FileServiceImpl implements FileService {

    private static final String IMAGE_TYPE_PREFIX = "image/";
    private static final String PDF_TYPE = "application/pdf";

    private final FileRepository fileRepository;
    private final FileMapper fileMapper;
    private final FileStorageProperties storageProperties;

    public FileServiceImpl(FileRepository fileRepository,
                           FileMapper fileMapper,
                           FileStorageProperties storageProperties) {
        this.fileRepository = fileRepository;
        this.fileMapper = fileMapper;
        this.storageProperties = storageProperties;
    }

    @Override
    public FileResponse uploadFile(MultipartFile file, User currentUser) {
        validateFile(file);

        String originalFilename = file.getOriginalFilename();
        String extension = extractExtension(originalFilename);
        validateExtension(extension);
        validateContentType(file.getContentType());

        Path uploadPath = resolveUploadDirectory();
        String storedFilename = generateUniqueFilename(uploadPath, extension);
        Path targetPath = uploadPath.resolve(storedFilename);

        writeToDisk(file, targetPath);

        FileEntity fileEntity = FileEntity.builder()
                .originalFilename(originalFilename)
                .storedFilename(storedFilename)
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .fileExtension(extension)
                .storagePath(targetPath.toString())
                .uploadedBy(currentUser)
                .build();

        fileRepository.save(fileEntity);

        return fileMapper.toResponse(fileEntity);
    }

    @Override
    public List<FileResponse> getCurrentUserFiles(User user) {
        return fileRepository.findByUploadedByIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(fileMapper::toResponse)
                .toList();
    }

    @Override
    public FileResponse getFileById(Long id, User user) {
        FileEntity fileEntity = findOwnedFileOrThrow(id, user);
        return fileMapper.toResponse(fileEntity);
    }

    @Override
    public Resource downloadFile(Long id, User user) {
        FileEntity fileEntity = findOwnedFileOrThrow(id, user);
        Path filePath = Paths.get(fileEntity.getStoragePath());

        if (!Files.exists(filePath)) {
            throw new ResourceNotFoundException("File", "id", id);
        }

        try {
            return new UrlResource(filePath.toUri());
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("File", "id", id);
        }
    }

    @Override
    public void deleteFile(Long id, User user) {
        FileEntity fileEntity = findOwnedFileOrThrow(id, user);
        Path filePath = Paths.get(fileEntity.getStoragePath());

        deletePhysicalFile(filePath, id);

        fileRepository.delete(fileEntity);
    }

    private void deletePhysicalFile(Path filePath, Long id) {
        try {
            boolean deleted = Files.deleteIfExists(filePath);
            if (!deleted) {
                log.warn("Physical file already missing on disk for file id {} at path {}", id, filePath);
            }
        } catch (IOException ex) {
            throw new FileStorageException("Failed to delete file from disk", ex);
        }
    }

    private FileEntity findOwnedFileOrThrow(Long id, User user) {
        return fileRepository.findByIdAndUploadedById(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("File", "id", id));
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty");
        }
        if (file.getSize() > storageProperties.getMaxFileSize()) {
            throw new BadRequestException(
                    "File exceeds maximum allowed size of " + (storageProperties.getMaxFileSize() / (1024 * 1024)) + "MB");
        }
    }

    private String extractExtension(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BadRequestException("File must have a valid extension");
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
        if (extension.isBlank()) {
            throw new BadRequestException("File must have a valid extension");
        }
        return extension;
    }

    private void validateExtension(String extension) {
        if (!storageProperties.getAllowedExtensions().contains(extension)) {
            throw new BadRequestException("Unsupported file extension: " + extension);
        }
    }

    private void validateContentType(String contentType) {
        boolean isImage = contentType != null && contentType.startsWith(IMAGE_TYPE_PREFIX);
        boolean isPdf = PDF_TYPE.equals(contentType);

        if (!isImage && !isPdf) {
            throw new BadRequestException("Unsupported content type: " + contentType);
        }
    }

    private Path resolveUploadDirectory() {
        Path uploadPath = Paths.get(storageProperties.getUploadDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException ex) {
            throw new FileStorageException("Failed to create upload directory", ex);
        }
        return uploadPath;
    }

    private String generateUniqueFilename(Path uploadPath, String extension) {
        String storedFilename;
        do {
            storedFilename = UUID.randomUUID() + "." + extension;
        } while (Files.exists(uploadPath.resolve(storedFilename)));
        return storedFilename;
    }

    private void writeToDisk(MultipartFile file, Path targetPath) {
        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new FileStorageException("Failed to store uploaded file", ex);
        }
    }
}