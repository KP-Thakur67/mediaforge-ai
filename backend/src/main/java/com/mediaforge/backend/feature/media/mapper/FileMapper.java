package com.mediaforge.backend.feature.media.mapper;

import com.mediaforge.backend.feature.media.dto.response.FileResponse;
import com.mediaforge.backend.feature.media.entity.FileEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface FileMapper {

    @Mapping(target = "uploadedAt", source = "createdAt")
    FileResponse toResponse(FileEntity entity);
}