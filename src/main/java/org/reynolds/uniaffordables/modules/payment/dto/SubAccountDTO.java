package org.reynolds.uniaffordables.modules.payment.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class SubAccountDTO {
    private UUID sellerId;
    private String businessName;
    private String settlementBank;
    private String accountNumber;
}
