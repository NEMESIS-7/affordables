package org.reynolds.uniaffordables.modules.payment.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@Table(
        name = "sub_account",
        indexes = {
                @Index(name = "idx_subaccount_seller", columnList = "seller_id")
        }
)
public class SubAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID subAccountId;

    @JsonProperty("business_name")
    private String businessName;

    @JsonProperty("settlement_bank")
    private String settlementBank;

    @JsonProperty("account_number")
    private String accountNumber;

    @JsonProperty("percentage_charge")
    private double percentageCharge;

    @Column(name = "seller_id", unique = true, nullable = false)
    private UUID sellerId;

    @JsonProperty("subaccount_code")
    private String subAccountCode;

    private String provider;
}