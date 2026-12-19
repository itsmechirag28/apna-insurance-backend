package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.CustomerDAO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.Gender;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.enums.UserStatus;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerDAOImpl implements CustomerDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_JOIN_SELECT = """
            SELECT c.customer_id, c.user_id, c.first_name, c.last_name, c.mobile, c.dob, c.gender, c.address,
                   u.email, u.role, u.status AS user_status, u.created_at AS user_created_at
            FROM customers c
            JOIN users u ON c.user_id = u.user_id
            """;

    private final RowMapper<Customer> customerRowMapper = (rs, rowNum) -> {
        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setUserId(rs.getInt("user_id"));
        customer.setFirstName(rs.getString("first_name"));
        customer.setLastName(rs.getString("last_name"));
        customer.setMobile(rs.getString("mobile"));

        Date dob = rs.getDate("dob");
        if (dob != null) {
            customer.setDob(dob.toLocalDate());
        }

        String genderStr = rs.getString("gender");
        if (genderStr != null) {
            customer.setGender(Gender.valueOf(genderStr));
        }
        customer.setAddress(rs.getString("address"));

        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setEmail(rs.getString("email"));
        user.setRole(UserRole.valueOf(rs.getString("role")));
        user.setStatus(UserStatus.valueOf(rs.getString("user_status")));
        Timestamp userCreatedAt = rs.getTimestamp("user_created_at");
        if (userCreatedAt != null) {
            user.setCreatedAt(userCreatedAt.toLocalDateTime());
        }
        customer.setUser(user);
        return customer;
    };

    public CustomerDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Customer save(Customer customer) {
        String sql = """
                INSERT INTO customers (user_id, first_name, last_name, mobile, dob, gender, address)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"customer_id"});
            ps.setInt(1, customer.getUserId());
            ps.setString(2, customer.getFirstName());
            ps.setString(3, customer.getLastName());
            ps.setString(4, customer.getMobile());
            ps.setDate(5, Date.valueOf(customer.getDob()));
            if (customer.getGender() != null) {
                ps.setString(6, customer.getGender().name());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.setString(7, customer.getAddress());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            customer.setCustomerId(keyHolder.getKey().intValue());
        }
        return findById(customer.getCustomerId()).orElse(customer);
    }

    @Override
    public Optional<Customer> findById(Integer customerId) {
        String sql = BASE_JOIN_SELECT + " WHERE c.customer_id = ?";
        List<Customer> results = jdbcTemplate.query(sql, customerRowMapper, customerId);
        return results.stream().findFirst();
    }

    @Override
    public List<Customer> findAll() {
        String sql = BASE_JOIN_SELECT + " ORDER BY c.customer_id ASC";
        return jdbcTemplate.query(sql, customerRowMapper);
    }

    @Override
    public boolean update(Customer customer) {
        String sql = """
                UPDATE customers
                SET first_name = ?, last_name = ?, mobile = ?, dob = ?, gender = ?, address = ?
                WHERE customer_id = ?
                """;
        int rows = jdbcTemplate.update(sql,
                customer.getFirstName(),
                customer.getLastName(),
                customer.getMobile(),
                Date.valueOf(customer.getDob()),
                customer.getGender() != null ? customer.getGender().name() : null,
                customer.getAddress(),
                customer.getCustomerId());
        return rows > 0;
    }

    @Override
    public boolean deleteById(Integer customerId) {
        String sql = "DELETE FROM customers WHERE customer_id = ?";
        return jdbcTemplate.update(sql, customerId) > 0;
    }

    @Override
    public Optional<Customer> findByUserId(Integer userId) {
        String sql = BASE_JOIN_SELECT + " WHERE c.user_id = ?";
        List<Customer> results = jdbcTemplate.query(sql, customerRowMapper, userId);
        return results.stream().findFirst();
    }

    @Override
    public boolean existsByMobile(String mobile) {
        String sql = "SELECT COUNT(*) FROM customers WHERE mobile = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, mobile);
        return count != null && count > 0;
    }
}
