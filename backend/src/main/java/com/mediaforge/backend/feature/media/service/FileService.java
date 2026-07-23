package com.mediaforge.backend.feature.media.service;

import com.mediaforge.backend.feature.auth.entity.User;
import com.mediaforge.backend.feature.media.dto.response.FileResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {

    FileResponse uploadFile(MultipartFile file, User currentUser);

    List<FileResponse> getCurrentUserFiles(User user);

    FileResponse getFileById(Long id, User user);

    Resource downloadFile(Long id, User user);

    void deleteFile(Long id, User user);
}