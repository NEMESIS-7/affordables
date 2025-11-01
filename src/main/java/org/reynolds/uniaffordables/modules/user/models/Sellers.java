package org.reynolds.uniaffordables.modules.user.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.reynolds.uniaffordables.modules.user.enums.SellerStatus;
import org.reynolds.uniaffordables.modules.user.util.HashMapConverter;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Table(
        name = "sellers",
        indexes = {
                @Index(name = "idx_seller_user", columnList = "user_id"),
                @Index(name = "idx_seller_status", columnList = "status")
        }
)
public class Sellers implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID sellerId;

    @Column(name = "user_id", unique = true, nullable = false)
    private UUID userId;

    @Column(unique = true, nullable = false)
    private String businessName;

    @Column(unique = true, nullable = false)
    private String ownerName;

    @JdbcTypeCode(SqlTypes.JSON)
    @Convert(attributeName = "userReferences", converter = HashMapConverter.class)
    private Map<String, String> userReferences = new HashMap<>();

    @Column(unique = true, nullable = false)
    private String sellerIdCard;

    @Column(nullable = false, updatable = false)
    @JsonIgnore
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @CreationTimestamp
    private Timestamp createdAt;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private SellerStatus status;

    private String address;
    private String city;
    private String region;
}