package org.reynolds.uniaffordables.modules.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.user.enums.Roles;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private UUID userId;
    private SellerResponse sellers;
    private String email;
    private String fullName;
    private String phone;
    private Roles role;
    private Timestamp createdAt;
    private List<Object> reviews;
    private Object verificationCodeExpiresAt;
    private Boolean enabled;
}
