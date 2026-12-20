package com.carworld.order.repository;

import com.carworld.order.model.Order;
import com.carworld.order.model.OrderStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class OrderRepository {
    private static final RowMapper<Order> ROW_MAPPER = (rs, row) -> new Order(
            rs.getObject("id", UUID.class), rs.getObject("user_id", UUID.class),
            rs.getObject("vehicle_id", UUID.class), rs.getBigDecimal("amount"), rs.getString("currency"),
            OrderStatus.valueOf(rs.getString("status")), rs.getString("payment_reference"),
            rs.getTimestamp("created_at").toInstant(), rs.getTimestamp("updated_at").toInstant());

    private final JdbcTemplate jdbc;

    public OrderRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Order create(UUID userId, UUID vehicleId, java.math.BigDecimal amount) {
        return jdbc.queryForObject("""
                INSERT INTO orders (user_id, vehicle_id, amount)
                VALUES (?, ?, ?) RETURNING *
                """, ROW_MAPPER, userId, vehicleId, amount);
    }

    public List<Order> findByUserId(UUID userId) {
        return jdbc.query("SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC", ROW_MAPPER, userId);
    }

    public Optional<Order> findByIdAndUserId(UUID id, UUID userId) {
        return jdbc.query("SELECT * FROM orders WHERE id = ? AND user_id = ?", ROW_MAPPER, id, userId)
                .stream().findFirst();
    }

    public Optional<Order> cancelPending(UUID id, UUID userId) {
        return jdbc.query("""
                UPDATE orders SET status = 'CANCELLED', updated_at = now()
                WHERE id = ? AND user_id = ? AND status = 'PENDING_PAYMENT' RETURNING *
                """, ROW_MAPPER, id, userId).stream().findFirst();
    }

    public Optional<Order> markPaid(UUID id, String paymentReference) {
        return jdbc.query("""
                UPDATE orders SET status = 'PAID', payment_reference = ?, updated_at = now()
                WHERE id = ? AND status = 'PENDING_PAYMENT' RETURNING *
                """, ROW_MAPPER, paymentReference, id).stream().findFirst();
    }
}
