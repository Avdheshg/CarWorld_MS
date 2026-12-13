package com.carworld.catalog.repository;

import com.carworld.catalog.model.Vehicle;
import com.carworld.catalog.model.VehicleCondition;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.math.BigDecimal;

@Repository
public class VehicleRepository {

    private static final RowMapper<Vehicle> VEHICLE_ROW_MAPPER = VehicleRepository::mapVehicle;

    private final JdbcTemplate jdbc;

    public VehicleRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Vehicle> findPage(VehicleCondition condition, String brand, String bodyType,
                                  String fuelType, BigDecimal minPrice, BigDecimal maxPrice,
                                  BigDecimal minMileage, BigDecimal maxMileage,
                                  String sort, int limit, int offset) {
        StringBuilder sql = new StringBuilder("SELECT * FROM vehicles WHERE condition = ?");
        List<Object> args = new ArrayList<>();
        args.add(condition.name());
        addFilter(sql, args, "brand", brand);
        addFilter(sql, args, "body_type", bodyType);
        addFilter(sql, args, "fuel_type", fuelType);
        addRange(sql, args, "price", ">=", minPrice);
        addRange(sql, args, "price", "<=", maxPrice);
        addRange(sql, args, "mileage", ">=", minMileage);
        addRange(sql, args, "mileage", "<=", maxMileage);

        // Sort columns come from this allowlist; request values never enter SQL directly.
        String sortColumn = switch (sort == null ? "" : sort.replaceFirst("^-", "")) {
            case "price" -> "price";
            case "mileage" -> "mileage";
            case "rating" -> "rating";
            case "engine" -> "engine";
            case "seatingCapacity" -> "seating_capacity";
            case "travel" -> "travel";
            case "emi" -> "emi";
            case "name" -> "name";
            default -> "name";
        };
        String direction = sort != null && sort.startsWith("-") ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(sortColumn).append(' ').append(direction)
                .append(" NULLS LAST, id ASC LIMIT ? OFFSET ?");
        args.add(limit);
        args.add(offset);
        return jdbc.query(sql.toString(), VEHICLE_ROW_MAPPER, args.toArray());
    }

    public long count(VehicleCondition condition, String brand, String bodyType, String fuelType,
                      BigDecimal minPrice, BigDecimal maxPrice, BigDecimal minMileage, BigDecimal maxMileage) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM vehicles WHERE condition = ?");

        List<Object> args = new ArrayList<>();
        args.add(condition.name());

        addFilter(sql, args, "brand", brand);
        addFilter(sql, args, "body_type", bodyType);
        addFilter(sql, args, "fuel_type", fuelType);
        addRange(sql, args, "price", ">=", minPrice);
        addRange(sql, args, "price", "<=", maxPrice);
        addRange(sql, args, "mileage", ">=", minMileage);
        addRange(sql, args, "mileage", "<=", maxMileage);

        return jdbc.queryForObject(sql.toString(), Long.class, args.toArray());
    }

    public Optional<Vehicle> findByName(VehicleCondition condition, String name) {
        return jdbc.query("SELECT * FROM vehicles WHERE condition = ? AND lower(name) = lower(?)",
                        VEHICLE_ROW_MAPPER, condition.name(), name)
                .stream().findFirst();
    }

    private static void addFilter(StringBuilder sql, List<Object> args, String column, String value) {
        if (value != null && !value.isBlank()) {
            sql.append(" AND lower(").append(column).append(") = lower(?)");
            args.add(value.trim());
        }
    }

    private static void addRange(StringBuilder sql, List<Object> args, String column, String operator, java.math.BigDecimal value) {
        if (value != null) {
            sql.append(" AND ").append(column).append(' ').append(operator).append(" ?");
            args.add(value);
        }
    }

    private static Vehicle mapVehicle(ResultSet rs, int rowNum) throws SQLException {
        return new Vehicle(
                rs.getObject("id", UUID.class), VehicleCondition.valueOf(rs.getString("condition")),
                rs.getString("brand"), rs.getString("name"), rs.getBigDecimal("price"),
                rs.getBigDecimal("rating"), rs.getString("body_type"), rs.getBigDecimal("mileage"),
                (Integer) rs.getObject("engine"), rs.getString("transmission"), rs.getString("fuel_type"),
                (Integer) rs.getObject("seating_capacity"), rs.getString("travel"), rs.getString("city"),
                rs.getString("emi"), rs.getString("summary"), rs.getString("cover_link"),
                readTextArray(rs.getArray("good")), readTextArray(rs.getArray("bad")),
                readTextArray(rs.getArray("images"))
        );
    }

    private static List<String> readTextArray(Array sqlArray) throws SQLException {
        if (sqlArray == null) return List.of();
        Object raw = sqlArray.getArray();
        if (raw instanceof String[] values) return List.of(values);
        Object[] values = (Object[]) raw;
        List<String> result = new ArrayList<>(values.length);
        for (Object value : values) result.add(String.valueOf(value));
        return List.copyOf(result);
    }
}
