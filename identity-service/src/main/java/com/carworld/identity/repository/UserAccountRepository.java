package com.carworld.identity.repository;

import com.carworld.identity.model.UserAccount;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UserAccountRepository {
    private static final RowMapper<UserAccount> USER_MAPPER = (rs, rowNum) -> new UserAccount(
            rs.getObject("id", UUID.class), rs.getString("name"), rs.getString("email"),
            rs.getTimestamp("created_at").toInstant());

    private final JdbcTemplate jdbc;

    public UserAccountRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public UserAccount create(String name, String email, String passwordHash) {
        return jdbc.queryForObject("""
                INSERT INTO user_accounts (name, email, password_hash)
                VALUES (?, ?, ?)
                RETURNING id, name, email, created_at
                """, USER_MAPPER, name, email, passwordHash);
    }

    public Optional<UserAccount> findByEmail(String email) {
        return jdbc.query("SELECT id, name, email, created_at FROM user_accounts WHERE email = ?",
                        USER_MAPPER, email).stream().findFirst();
    }

    // Authentication uses this method to retrieve the password hash without exposing it in API models.
    public Optional<AccountWithPassword> findCredentialByEmail(String email) {
        return jdbc.query("""
                        SELECT id, name, email, password_hash, created_at
                        FROM user_accounts WHERE email = ?
                        """, (rs, rowNum) -> new AccountWithPassword(
                        new UserAccount(rs.getObject("id", UUID.class), rs.getString("name"),
                                rs.getString("email"), rs.getTimestamp("created_at").toInstant()),
                        rs.getString("password_hash")), email)
                .stream().findFirst();
    }

    public Optional<UserAccount> findById(UUID id) {
        return jdbc.query("SELECT id, name, email, created_at FROM user_accounts WHERE id = ?",
                        USER_MAPPER, id).stream().findFirst();
    }

    public void setResetToken(UUID userId, String tokenHash, Instant expiresAt) {
        jdbc.update("UPDATE user_accounts SET reset_token_hash = ?, reset_expires_at = ? WHERE id = ?",
                tokenHash, Timestamp.from(expiresAt), userId);
    }

    public int updatePasswordWithValidResetToken(String tokenHash, Instant now, String passwordHash) {
        return jdbc.update("""
                UPDATE user_accounts
                SET password_hash = ?, reset_token_hash = NULL, reset_expires_at = NULL,
                    password_changed_at = now(), updated_at = now()
                WHERE reset_token_hash = ? AND reset_expires_at > ?
                """, passwordHash, tokenHash, Timestamp.from(now));
    }

    public void clearResetToken(UUID userId) {
        jdbc.update("UPDATE user_accounts SET reset_token_hash = NULL, reset_expires_at = NULL WHERE id = ?", userId);
    }

    public record AccountWithPassword(UserAccount user, String passwordHash) {}
}
