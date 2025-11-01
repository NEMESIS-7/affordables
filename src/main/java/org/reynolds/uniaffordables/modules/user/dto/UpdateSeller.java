package org.reynolds.uniaffordables.modules.user.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateSeller{
    private String address;
    private UUID sellerId;
    private String businessName;
    private String city;
    private Map<String, String> references;
}
