package org.reynolds.uniaffordables.modules.auth.dto;

public record UserSignupDTO(
        String fullName,
        String email,
        String phoneNumber
) {
}
