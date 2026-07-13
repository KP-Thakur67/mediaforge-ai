package com.mediaforge.backend.feature.auth.mapper;

import com.mediaforge.backend.feature.auth.dto.RegisterRequest;
import com.mediaforge.backend.feature.auth.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Maps between RegisterRequest and User.
 *
 * unmappedTargetPolicy = ERROR forces every User field to be explicitly
 * accounted for below (either mapped from the source or ignored), so a
 * new field added to User later fails the build until this mapper is
 * updated — rather than silently leaving it null at runtime.
 *
 * No password encoding happens here — "password" is mapped as a raw
 * passthrough from the request. Encoding is the service layer's
 * responsibility (Phase 3B service TODO / a future phase once
 * PasswordEncoder exists).
 */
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
}