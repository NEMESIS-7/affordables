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
public class UpdateSellerDetails {
    private UUID sellerId;
    private String field;
    private Object value;
}
