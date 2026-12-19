package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.PaymentDAO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.Payment;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.enums.PaymentStatus;
import com.apnainsurance.enums.PaymentType;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentDAOImpl implements PaymentDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_JOIN_SELECT = """
            SELECT pay.payment_id, pay.customer_id, pay.customer_policy_id, pay.amount,
                   pay.payment_type, pay.payment_status, pay.transaction_reference, pay.payment_date,
                   c.first_name, c.last_name,
                   cp.policy_number, cp.policy_id,
                   p.policy_name
            FROM payments pay
            JOIN customers c ON pay.customer_id = c.customer_id
            JOIN customer_policies cp ON pay.customer_policy_id = cp.customer_policy_id
            JOIN policies p ON cp.policy_id = p.policy_id
            """;

    private final RowMapper<Payment> paymentRowMapper = (rs, rowNum) -> {
        Payment payment = new Payment();
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setCustomerId(rs.getInt("customer_id"));
        payment.setCustomerPolicyId(rs.getInt("customer_policy_id"));
        payment.setAmount(rs.getBigDecimal("amount"));
        payment.setPaymentType(PaymentType.valueOf(rs.getString("payment_type")));
        payment.setPaymentStatus(PaymentStatus.valueOf(rs.getString("payment_status")));
        payment.setTransactionReference(rs.getString("transaction_reference"));

        Timestamp paymentDate = rs.getTimestamp("payment_date");
        if (paymentDate != null) {
            payment.setPaymentDate(paymentDate.toLocalDateTime());
        }

        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setFirstName(rs.getString("first_name"));
        customer.setLastName(rs.getString("last_name"));
        payment.setCustomer(customer);

        Policy policy = new Policy();
        policy.setPolicyId(rs.getInt("policy_id"));
        policy.setPolicyName(rs.getString("policy_name"));

        CustomerPolicy cp = new CustomerPolicy();
        cp.setCustomerPolicyId(rs.getInt("customer_policy_id"));
        cp.setPolicyNumber(rs.getString("policy_number"));
        cp.setPolicy(policy);
        payment.setCustomerPolicy(cp);

        return payment;
    };

    public PaymentDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Payment save(Payment payment) {
        String sql = """
                INSERT INTO payments (
                    customer_id, customer_policy_id, amount, payment_type, payment_status, transaction_reference
                ) VALUES (?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"payment_id"});
            ps.setInt(1, payment.getCustomerId());
            ps.setInt(2, payment.getCustomerPolicyId());
            ps.setBigDecimal(3, payment.getAmount());
            ps.setString(4, payment.getPaymentType().name());
            ps.setString(5, (payment.getPaymentStatus() != null
                    ? payment.getPaymentStatus() : PaymentStatus.PENDING).name());
            ps.setString(6, payment.getTransactionReference());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            payment.setPaymentId(keyHolder.getKey().intValue());
        }
        return findById(payment.getPaymentId()).orElse(payment);
    }

    @Override
    public Optional<Payment> findById(Integer paymentId) {
        String sql = BASE_JOIN_SELECT + " WHERE pay.payment_id = ?";
        List<Payment> results = jdbcTemplate.query(sql, paymentRowMapper, paymentId);
        return results.stream().findFirst();
    }

    @Override
    public List<Payment> findAll() {
        String sql = BASE_JOIN_SELECT + " ORDER BY pay.payment_date DESC";
        return jdbcTemplate.query(sql, paymentRowMapper);
    }

    @Override
    public boolean update(Payment payment) {
        String sql = "UPDATE payments SET amount = ?, payment_type = ?, payment_status = ? WHERE payment_id = ?";
        return jdbcTemplate.update(sql,
                payment.getAmount(),
                payment.getPaymentType().name(),
                payment.getPaymentStatus().name(),
                payment.getPaymentId()) > 0;
    }

    @Override
    public boolean deleteById(Integer paymentId) {
        String sql = "DELETE FROM payments WHERE payment_id = ?";
        return jdbcTemplate.update(sql, paymentId) > 0;
    }

    @Override
    public Optional<Payment> findByTransactionReference(String transactionReference) {
        String sql = BASE_JOIN_SELECT + " WHERE pay.transaction_reference = ?";
        List<Payment> results = jdbcTemplate.query(sql, paymentRowMapper, transactionReference);
        return results.stream().findFirst();
    }

    @Override
    public List<Payment> findByCustomerId(Integer customerId) {
        String sql = BASE_JOIN_SELECT + " WHERE pay.customer_id = ? ORDER BY pay.payment_date DESC";
        return jdbcTemplate.query(sql, paymentRowMapper, customerId);
    }

    @Override
    public List<Payment> findByCustomerPolicyId(Integer customerPolicyId) {
        String sql = BASE_JOIN_SELECT + " WHERE pay.customer_policy_id = ? ORDER BY pay.payment_date DESC";
        return jdbcTemplate.query(sql, paymentRowMapper, customerPolicyId);
    }

    @Override
    public boolean updatePaymentStatus(Integer paymentId, PaymentStatus status) {
        String sql = "UPDATE payments SET payment_status = ? WHERE payment_id = ?";
        return jdbcTemplate.update(sql, status.name(), paymentId) > 0;
    }
}
