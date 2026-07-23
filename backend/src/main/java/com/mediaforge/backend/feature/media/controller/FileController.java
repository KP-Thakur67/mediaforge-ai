package com.mediaforge.backend.feature.media.controller;

import com.mediaforge.backend.common.dto.ApiResponse;
import com.mediaforge.backend.feature.auth.security.CustomUserDetails;
import com.mediaforge.backend.feature.media.dto.response.FileResponse;
import com.mediaforge.backend.feature.media.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<FileResponse>> upload(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        FileResponse response = fileService.uploadFile(file, userDetails.getUser());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("File uploaded successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FileResponse>>> listFiles(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        List<FileResponse> files = fileService.getCurrentUserFiles(userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.success(files));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FileResponse>> getFile(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        FileResponse response = fileService.getFileById(id, userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        FileResponse metadata = fileService.getFileById(id, userDetails.getUser());
        Resource resource = fileService.downloadFile(id, userDetails.getUser());

        String contentDisposition = ContentDisposition.attachment()
                .filename(metadata.getOriginalFilename())
                .build()
                .toString();

        long contentLength;
        try {
            contentLength = resource.contentLength();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .contentType(MediaType.parseMediaType(metadata.getContentType()))
                .contentLength(contentLength)
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFile(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        fileService.deleteFile(id, userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.success("File deleted successfully"));
    }
}