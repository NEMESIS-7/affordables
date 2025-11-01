package org.reynolds.uniaffordables.modules.auth.dto;

public record LoginRequestWrapper(
        String email,
        String phone
) {
}
