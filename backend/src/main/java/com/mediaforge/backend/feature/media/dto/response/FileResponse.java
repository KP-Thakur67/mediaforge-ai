package com.mediaforge.backend.feature.media.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileResponse {

    private Long id;
    private String originalFilename;
    private String contentType;
    private Long fileSize;
    private String fileExtension;
    private LocalDateTime uploadedAt;
}