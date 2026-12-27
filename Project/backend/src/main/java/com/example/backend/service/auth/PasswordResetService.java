
package com.example.backend.service.auth;

import com.example.backend.dto.auth.ForgotPasswordRequest;
import com.example.backend.dto.auth.PasswordResetResponse;
import com.example.backend.dto.auth.ResetPasswordRequest;
import com.example.backend.entity.auth.PasswordResetToken;
import com.example.backend.entity.user.User;
import com.example.backend.repository.auth.PasswordResetTokenRepository;
import com.example.backend.repository.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository) {

        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
    }

    @Transactional
    public PasswordResetResponse forgotPassword(ForgotPasswordRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null || !user.isActive()) {
            return new PasswordResetResponse(
                    "If an account exists with this email, password reset instructions will be sent."
            );
        }

        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);

        String tokenValue = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);

        PasswordResetToken token = tokenRepository.findByUser(user)
                .orElseGet(PasswordResetToken::new);

        token.setUser(user);
        token.renew(tokenValue, LocalDateTime.now().plusMinutes(15));

        tokenRepository.save(token);

        return new PasswordResetResponse(
                "If an account exists with this email, password reset instructions will be sent."
        );
    }

    @Transactional
    public PasswordResetResponse resetPassword(ResetPasswordRequest request) {

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        PasswordResetToken token = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid or expired reset token"
                ));

        if (token.isUsed() || token.isExpired(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Invalid or expired reset token"
            );
        }

        User user = token.getUser();

        if (!user.isActive()) {
            throw new IllegalArgumentException("Your account is inactive");
        }

        user.changePassword(request.getNewPassword());
        token.markUsed();

        userRepository.save(user);
        tokenRepository.save(token);

        return new PasswordResetResponse("Password reset successful");
    }
}
