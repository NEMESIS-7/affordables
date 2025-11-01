package org.reynolds.uniaffordables.modules.user.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUser{
    private UUID userID;
    private String email;
    private String fullName;
    private String phone;
}
