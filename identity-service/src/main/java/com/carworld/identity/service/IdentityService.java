package com.carworld.identity.service;

import com.carworld.identity.dto.IdentityResponses.AuthResponse;
import com.carworld.identity.exception.EmailAlreadyRegisteredException;
import com.carworld.identity.exception.InvalidCredentialsException;
import com.carworld.identity.exception.InvalidResetTokenException;
import com.carworld.identity.model.UserAccount;
import com.carworld.identity.repository.UserAccountRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class IdentityService {
    private static final Logger log = LoggerFactory.getLogger(IdentityService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final long RESET_TOKEN_LIFETIME_SECONDS = 15 * 60;
    private static final String GENERIC_RESET_MESSAGE =
            "If an account exists for that email, password reset instructions have been sent.";

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenService accessTokens;
    private final PasswordResetEmailService resetEmail;

    public IdentityService(UserAccountRepository users, PasswordEncoder passwordEncoder,
                           AccessTokenService accessTokens, PasswordResetEmailService resetEmail) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.accessTokens = accessTokens;
        this.resetEmail = resetEmail;
    }

    public AuthResponse register(String name, String email, String password, String passwordConfirm) {
        ensurePasswordsMatch(password, passwordConfirm);
        ensureBcryptLength(password);
        UserAccount user;
        try {
            user = users.create(name.trim(), normalizeEmail(email), passwordEncoder.encode(password));
        } catch (DuplicateKeyException exception) {
            throw new EmailAlreadyRegisteredException();
        }
        log.info("Identity account created: userId={}", user.id());
        return authResponse(user);
    }

    public AuthResponse login(String email, String password) {
        UserAccountRepository.AccountWithPassword account = users.findCredentialByEmail(normalizeEmail(email))
                .orElse(null);
        if (account == null || !passwordEncoder.matches(password, account.passwordHash())) {
            log.warn("Identity login failed: invalid credentials");
            throw new InvalidCredentialsException();
        }
        log.info("Identity login succeeded: userId={}", account.user().id());
        return authResponse(account.user());
    }

    public String requestPasswordReset(String email) {
        log.debug("Password reset requested");
        users.findByEmail(normalizeEmail(email)).ifPresent(user -> {
            byte[] randomBytes = new byte[32];
            SECURE_RANDOM.nextBytes(randomBytes);
            String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
            users.setResetToken(user.id(), sha256(rawToken), Instant.now().plusSeconds(RESET_TOKEN_LIFETIME_SECONDS));
            try {
                resetEmail.sendResetLink(user, rawToken);
                log.info("Password reset email sent");
            } catch (RuntimeException mailFailure) {
                users.clearResetToken(user.id());
                log.warn("Password reset email delivery failed ({})", mailFailure.getClass().getSimpleName());
                // Do not expose whether an account exists or whether delivery failed.
            }
        });
        return GENERIC_RESET_MESSAGE;
    }

    public void resetPassword(String token, String password, String passwordConfirm) {
        ensurePasswordsMatch(password, passwordConfirm);
        ensureBcryptLength(password);
        int updated = users.updatePasswordWithValidResetToken(
                sha256(token), Instant.now(), passwordEncoder.encode(password));
        if (updated != 1) {
            throw new InvalidResetTokenException();
        }
        log.info("Password reset completed");
    }

    public UserAccount getProfile(String subject) {
        try {
            return users.findById(java.util.UUID.fromString(subject))
                    .orElseThrow(InvalidCredentialsException::new);
        } catch (IllegalArgumentException exception) {
            throw new InvalidCredentialsException();
        }
    }

    private AuthResponse authResponse(UserAccount user) {
        AccessTokenService.Token token = accessTokens.issue(user);
        return new AuthResponse(token.value(), "Bearer", token.expiresIn(), user);
    }

    private static void ensurePasswordsMatch(String password, String confirmation) {
        if (!password.equals(confirmation)) {
            throw new IllegalArgumentException("Password and confirmation do not match");
        }
    }

    private static void ensureBcryptLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password must be at most 72 UTF-8 bytes");
        }
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
