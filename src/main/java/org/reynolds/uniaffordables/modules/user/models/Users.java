package org.reynolds.uniaffordables.modules.user.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.reynolds.uniaffordables.modules.user.enums.Roles;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(
        indexes = {
                @Index(name = "idx_userId", columnList = "userId"),
                @Index(name = "id_email", columnList = "email"),
                @Index(name = "idx_phone", columnList = "phone")
        }
)
public class Users implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID userId;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String fullName;

    private String phone;

    @Enumerated(EnumType.STRING)
    private Roles role;

    @CreationTimestamp
    private Timestamp createdAt;

    private boolean isEnabled;

    private Timestamp lastLoggedIn;

    @UpdateTimestamp
    private Timestamp updatedAt;

}