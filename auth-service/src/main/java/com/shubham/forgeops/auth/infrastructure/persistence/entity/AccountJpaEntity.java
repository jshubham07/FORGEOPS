package com.shubham.forgeops.auth.infrastructure.persistence.entity;

import com.shubham.forgeops.auth.domain.enums.Role;
import com.shubham.forgeops.auth.domain.model.Account;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountJpaEntity
{

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 320)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Convert(converter = com.shubham.forgeops.auth.infrastructure.persistence.converter.AesGcmStringConverter.class)
    @Column(name = "display_name", nullable = false, length = 512)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Role role;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public AccountJpaEntity(Account account)
    {
        this.id = account.id();
        this.email = account.email();
        this.passwordHash = account.passwordHash();
        this.displayName = account.displayName();
        this.role = account.role();
        this.active = account.active();
        this.createdAt = account.createdAt();
        this.updatedAt = account.updatedAt();
    }

    public Account toDomain()
    {
        return new Account(id, email, passwordHash, displayName, role, active, createdAt, updatedAt);
    }

}
