package org.reynolds.uniaffordables.modules.auth.dto;

public record VerifyUserDTO(
        String email,
        String phone,
        String verificationCode
) {
}
