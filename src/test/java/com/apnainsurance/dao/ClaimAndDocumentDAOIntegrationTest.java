package com.apnainsurance.dao;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.apnainsurance.dao.interfaces.ClaimDAO;
import com.apnainsurance.dao.interfaces.ClaimStatusHistoryDAO;
import com.apnainsurance.dao.interfaces.CustomerDAO;
import com.apnainsurance.dao.interfaces.CustomerPolicyDAO;
import com.apnainsurance.dao.interfaces.DocumentDAO;
import com.apnainsurance.dao.interfaces.PolicyDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.Claim;
import com.apnainsurance.entity.ClaimStatusHistory;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.Document;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.ApprovalStatus;
import com.apnainsurance.enums.ClaimStatus;
import com.apnainsurance.enums.CustomerPolicyStatus;
import com.apnainsurance.enums.DocumentCategory;
import com.apnainsurance.enums.Gender;
import com.apnainsurance.enums.PaymentFrequency;
import com.apnainsurance.enums.PaymentStatus;
import com.apnainsurance.enums.PolicyStatus;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.enums.UserStatus;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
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
class ClaimAndDocumentDAOIntegrationTest {

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private CustomerDAO customerDAO;

    @Autowired
    private ProviderDAO providerDAO;

    @Autowired
    private PolicyDAO policyDAO;

    @Autowired
    private CustomerPolicyDAO customerPolicyDAO;

    @Autowired
    private ClaimDAO claimDAO;

    @Autowired
    private ClaimStatusHistoryDAO historyDAO;

    @Autowired
    private DocumentDAO documentDAO;

    private User customerUser;
    private CustomerPolicy customerPolicy;

    @BeforeEach
    void setUpFixture() {
        User cu = new User();
        cu.setEmail("claim.customer@apnainsurance.in");
        cu.setPasswordHash("$2a$10$hashed");
        cu.setRole(UserRole.CUSTOMER);
        cu.setStatus(UserStatus.ACTIVE);
        customerUser = userDAO.save(cu);

        Customer customer = new Customer();
        customer.setUserId(customerUser.getUserId());
        customer.setFirstName("Vikas");
        customer.setLastName("Mehta");
        customer.setMobile("9988776655");
        customer.setDob(LocalDate.of(1992, 8, 20));
        customer.setGender(Gender.MALE);
        Customer savedCustomer = customerDAO.save(customer);

        User pu = new User();
        pu.setEmail("claim.provider@apnainsurance.in");
        pu.setPasswordHash("$2a$10$hashed");
        pu.setRole(UserRole.PROVIDER);
        pu.setStatus(UserStatus.ACTIVE);
        User savedProviderUser = userDAO.save(pu);

        Provider provider = new Provider();
        provider.setUserId(savedProviderUser.getUserId());
        provider.setCompanyName("Suraksha Life");
        provider.setRegistrationNo("REG-CLM-01");
        provider.setGstNo("08AABCS0001F1Z1");
        provider.setContactNumber("9111222333");
        provider.setCompanyAddress("Jaipur");
        provider.setApprovalStatus(ApprovalStatus.APPROVED);
        Provider savedProvider = providerDAO.save(provider);

        Policy policy = new Policy();
        policy.setProviderId(savedProvider.getProviderId());
        policy.setCategoryId(1);
        policy.setProductCode("LIFE-CLM-100");
        policy.setPolicyName("Suraksha Shield");
        policy.setCoverageAmount(new BigDecimal("3000000.00"));
        policy.setMinSumInsured(new BigDecimal("500000.00"));
        policy.setMaxSumInsured(new BigDecimal("5000000.00"));
        policy.setPremiumAmount(new BigDecimal("11000.00"));
        policy.setPremiumPaymentFrequency(PaymentFrequency.YEARLY);
        policy.setDurationMonths(120);
        policy.setMinAge(18);
        policy.setMaxAge(60);
        policy.setStatus(PolicyStatus.ACTIVE);
        Policy savedPolicy = policyDAO.save(policy);

        CustomerPolicy cp = new CustomerPolicy();
        cp.setCustomerId(savedCustomer.getCustomerId());
        cp.setPolicyId(savedPolicy.getPolicyId());
        cp.setPolicyNumber("POL-2026-CLM999");
        cp.setPurchaseDate(LocalDate.now().minusMonths(1));
        cp.setExpiryDate(LocalDate.now().plusMonths(11));
        cp.setPremiumPaid(new BigDecimal("11000.00"));
        cp.setStatus(CustomerPolicyStatus.ACTIVE);
        customerPolicy = customerPolicyDAO.save(cp);
    }

    @Test
    void testClaimHistoryAndByteaDocumentStorage_PostgreSQL() {
        Claim claim = new Claim();
        claim.setCustomerPolicyId(customerPolicy.getCustomerPolicyId());
        claim.setClaimType("CRITICAL_ILLNESS");
        claim.setIncidentDate(LocalDate.now().minusDays(3));
        claim.setClaimAmount(new BigDecimal("400000.00"));
        claim.setDescription("Cardiac surgery claim");
        claim.setStatus(ClaimStatus.CLAIM_SUBMITTED);
        claim.setPaymentStatus(PaymentStatus.PENDING);
        Claim savedClaim = claimDAO.save(claim);
        assertNotNull(savedClaim.getClaimId());

        ClaimStatusHistory h1 = new ClaimStatusHistory();
        h1.setClaimId(savedClaim.getClaimId());
        h1.setStatus(ClaimStatus.CLAIM_SUBMITTED);
        h1.setComments("Initial claim filed");
        historyDAO.save(h1);

        ClaimStatusHistory h2 = new ClaimStatusHistory();
        h2.setClaimId(savedClaim.getClaimId());
        h2.setStatus(ClaimStatus.UNDER_REVIEW);
        h2.setComments("Medical documents under verification");
        historyDAO.save(h2);

        List<ClaimStatusHistory> timeline = historyDAO.findByClaimId(savedClaim.getClaimId());
        assertEquals(2, timeline.size());
        assertEquals(ClaimStatus.CLAIM_SUBMITTED, timeline.get(0).getStatus());
        assertEquals(ClaimStatus.UNDER_REVIEW, timeline.get(1).getStatus());

        byte[] samplePdfBytes = "%PDF-1.7 Discharge Summary Binary Payload".getBytes(StandardCharsets.UTF_8);
        Document doc = new Document();
        doc.setUserId(customerUser.getUserId());
        doc.setDocumentCategory(DocumentCategory.CLAIM_DOCUMENT);
        doc.setFileName("discharge_summary.pdf");
        doc.setFileType("application/pdf");
        doc.setFileSize((long) samplePdfBytes.length);
        doc.setFileData(samplePdfBytes);
        Document savedDoc = documentDAO.save(doc);

        documentDAO.linkDocumentToClaim(savedClaim.getClaimId(), savedDoc.getDocumentId(), "Discharge Summary");

        List<Document> metadataList = documentDAO.findMetadataByClaimId(savedClaim.getClaimId());
        assertEquals(1, metadataList.size());
        assertNull(metadataList.get(0).getFileData());

        Optional<Document> downloaded = documentDAO.findByIdWithData(savedDoc.getDocumentId());
        assertTrue(downloaded.isPresent());
        assertArrayEquals(samplePdfBytes, downloaded.get().getFileData());
    }
}
