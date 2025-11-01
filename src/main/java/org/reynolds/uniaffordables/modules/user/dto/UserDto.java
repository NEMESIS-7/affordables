package org.reynolds.uniaffordables.modules.user.dto;

import org.reynolds.uniaffordables.modules.user.enums.Roles;

import java.sql.Timestamp;
import java.util.UUID;

public record UserDto(
        UUID userId,
        String email,
        String fullName,
        String phone,
        Roles role,
        Timestamp createdAt,
        boolean isEnabled,
        Timestamp lastLoggedIn,
        Timestamp updatedAt
) {
}
