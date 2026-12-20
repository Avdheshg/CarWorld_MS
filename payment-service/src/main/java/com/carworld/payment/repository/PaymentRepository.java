package com.carworld.payment.repository;

import com.carworld.payment.model.Payment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class PaymentRepository {
    private static final RowMapper<Payment> MAPPER = (rs, row) -> new Payment(
            rs.getObject("id", UUID.class), rs.getObject("order_id", UUID.class), rs.getObject("user_id", UUID.class),
            rs.getBigDecimal("amount"), rs.getString("currency"), rs.getString("status"),
            rs.getString("stripe_session_id"), rs.getString("checkout_url"),
            rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant());
    private final JdbcTemplate jdbc;

    public PaymentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Payment> findByOrder(UUID orderId) {
        return jdbc.query("SELECT * FROM payments WHERE order_id = ? ORDER BY created_at DESC LIMIT 1", MAPPER, orderId).stream().findFirst();
    }

    public Payment create(UUID orderId, UUID userId, java.math.BigDecimal amount, String currency, String sessionId, String checkoutUrl) {
        return jdbc.queryForObject("""
                INSERT INTO payments (order_id, user_id, amount, currency, status, stripe_session_id, checkout_url)
                VALUES (?, ?, ?, ?, 'COMPLETED', ?, ?) RETURNING *
                """, MAPPER, orderId, userId, amount, currency, sessionId, checkoutUrl);
    }
}
