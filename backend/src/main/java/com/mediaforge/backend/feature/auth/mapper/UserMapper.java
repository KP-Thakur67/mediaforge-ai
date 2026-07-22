package com.mediaforge.backend.feature.auth.mapper;

import com.mediaforge.backend.feature.auth.dto.RegisterRequest;
import com.mediaforge.backend.feature.auth.dto.response.UserResponse;
import com.mediaforge.backend.feature.auth.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "enabled", ignore = true)
    @Mapping(target = "emailVerified", ignore = true)
    @Mapping(target = "password", source = "password")
    User toEntity(RegisterRequest request);

    UserResponse toResponse(User user);
}