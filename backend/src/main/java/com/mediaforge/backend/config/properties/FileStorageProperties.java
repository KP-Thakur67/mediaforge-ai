package com.mediaforge.backend.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Getter
@Setter
@Validated
@Component
@ConfigurationProperties(prefix = "app.file")
public class FileStorageProperties {

    private String uploadDir = "uploads";

    private long maxFileSize = 10_485_760L; // 10 MB

    private List<String> allowedExtensions = List.of("jpg", "jpeg", "png", "webp", "pdf");
}