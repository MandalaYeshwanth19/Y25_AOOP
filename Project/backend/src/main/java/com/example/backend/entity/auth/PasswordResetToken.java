
package com.example.backend.entity.auth;

import com.example.backend.entity.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private Boolean used = false;

    public PasswordResetToken() {
    }

    public Long getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public Boolean getUsed() {
        return used;
    }

    public boolean isUsed() {
        return Boolean.TRUE.equals(used);
    }

    public void renew(String token, LocalDateTime expiresAt) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token cannot be empty");
        }

        this.token = token;
        this.expiresAt = Objects.requireNonNull(
                expiresAt,
                "Expiry time cannot be null"
        );
        this.used = false;
    }

    public boolean isExpired(LocalDateTime currentTime) {
        Objects.requireNonNull(currentTime, "Current time cannot be null");

        return expiresAt == null || !expiresAt.isAfter(currentTime);
    }

    public void markUsed() {
        this.used = true;
    }
}
