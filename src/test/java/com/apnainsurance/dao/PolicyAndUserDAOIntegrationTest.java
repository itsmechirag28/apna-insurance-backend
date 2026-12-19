package com.apnainsurance.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.apnainsurance.dao.interfaces.PolicyDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.ApprovalStatus;
import com.apnainsurance.enums.PaymentFrequency;
import com.apnainsurance.enums.PolicyStatus;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.enums.UserStatus;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "/schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Transactional
class PolicyAndUserDAOIntegrationTest {

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private ProviderDAO providerDAO;

    @Autowired
    private PolicyDAO policyDAO;

    private Provider testProvider;

    @BeforeEach
    void setUpProvider() {
        User user = new User();
        user.setEmail("dao.provider@apnainsurance.in");
        user.setPasswordHash("$2a$10$hashedpasswordvalue");
        user.setRole(UserRole.PROVIDER);
        user.setStatus(UserStatus.ACTIVE);
        User savedUser = userDAO.save(user);

        Provider provider = new Provider();
        provider.setUserId(savedUser.getUserId());
        provider.setCompanyName("Test Life Assurance Co");
        provider.setRegistrationNo("REG-TEST-001");
        provider.setGstNo("08AABCT0001F1Z9");
        provider.setContactNumber("9876500001");
        provider.setCompanyAddress("Kota, Rajasthan");
        provider.setApprovalStatus(ApprovalStatus.APPROVED);
        testProvider = providerDAO.save(provider);
    }

    @Test
    void testSaveAndCompareActivePolicies_PostgreSQL() {
        Policy p1 = createPolicy("LIFE-DAO-01", "Jeevan Anand", new BigDecimal("10000.00"), PolicyStatus.ACTIVE);
        Policy p2 = createPolicy("LIFE-DAO-02", "Jeevan Umang", new BigDecimal("14500.00"), PolicyStatus.ACTIVE);
        Policy p3 = createPolicy("LIFE-DAO-03", "Draft Policy", new BigDecimal("9000.00"), PolicyStatus.PENDING_APPROVAL);

        assertNotNull(p1.getPolicyId());
        assertNotNull(p2.getPolicyId());
        assertEquals("Life Insurance", p1.getCategory().getCategoryName());
        assertEquals("Test Life Assurance Co", p1.getProvider().getCompanyName());

        List<Policy> activeForCompare = policyDAO.findActivePoliciesByIds(
                List.of(p1.getPolicyId(), p2.getPolicyId(), p3.getPolicyId()));
        assertEquals(2, activeForCompare.size());
    }

    @Test
    void testSearchActivePolicies_EmptyResultSet_ReturnsEmptyList() {
        List<Policy> results = policyDAO.searchActivePolicies(
                "NonExistentPolicyKeywordXYZ", new BigDecimal("500.00"), null, 30);
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    private Policy createPolicy(String code, String name, BigDecimal premium, PolicyStatus status) {
        Policy p = new Policy();
        p.setProviderId(testProvider.getProviderId());
        p.setCategoryId(1);
        p.setProductCode(code);
        p.setPolicyName(name);
        p.setCoverageAmount(new BigDecimal("2500000.00"));
        p.setMinSumInsured(new BigDecimal("500000.00"));
        p.setMaxSumInsured(new BigDecimal("5000000.00"));
        p.setPremiumAmount(premium);
        p.setPremiumPaymentFrequency(PaymentFrequency.YEARLY);
        p.setDurationMonths(180);
        p.setMinAge(18);
        p.setMaxAge(65);
        p.setStatus(status);
        return policyDAO.save(p);
    }
}
