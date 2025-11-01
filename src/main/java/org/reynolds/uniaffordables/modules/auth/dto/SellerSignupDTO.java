package org.reynolds.uniaffordables.modules.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SellerSignupDTO {
    private UUID userId;
    private String businessName;
    private String streetAddress;
    private String city;
    private String region;
    private Map<String, String> userReferences = new HashMap<>();
}