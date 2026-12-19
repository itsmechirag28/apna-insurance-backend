package com.apnainsurance.bo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.apnainsurance.bo.implementation.ClaimBOImpl;
import com.apnainsurance.bo.implementation.ClaimTrackingBOImpl;
import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.dao.interfaces.ClaimDAO;
import com.apnainsurance.dao.interfaces.ClaimStatusHistoryDAO;
import com.apnainsurance.dao.interfaces.CustomerDAO;
import com.apnainsurance.dao.interfaces.CustomerPolicyDAO;
import com.apnainsurance.dao.interfaces.DocumentDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.entity.Claim;
import com.apnainsurance.entity.ClaimStatusHistory;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.enums.ClaimStatus;
import com.apnainsurance.enums.CustomerPolicyStatus;
import com.apnainsurance.enums.PaymentStatus;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.UnauthorizedActionException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class ClaimAndTrackingBOTest {

    @Mock
    private ClaimDAO claimDAO;

    @Mock
    private ClaimStatusHistoryDAO historyDAO;

    @Mock
    private CustomerPolicyDAO customerPolicyDAO;

    @Mock
    private CustomerDAO customerDAO;

    @Mock
    private DocumentDAO documentDAO;

    @Mock
    private ProviderDAO providerDAO;

    @Mock
    private NotificationBO notificationBO;

    private ClaimBOImpl claimBO;
    private ClaimTrackingBOImpl claimTrackingBO;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        claimBO = new ClaimBOImpl(claimDAO, historyDAO, customerPolicyDAO, customerDAO, notificationBO);
        claimTrackingBO = new ClaimTrackingBOImpl(claimDAO, historyDAO, documentDAO, providerDAO, notificationBO);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    void testSubmitClaim_Success() {
        Customer customer = new Customer();
        customer.setCustomerId(11);
        customer.setUserId(101);

        CustomerPolicy activePolicy = buildActiveCustomerPolicy(70, 11, 101, 10, 201);

        when(customerDAO.findByUserId(101)).thenReturn(Optional.of(customer));
        when(customerPolicyDAO.findById(70)).thenReturn(Optional.of(activePolicy));
        when(claimDAO.save(any(Claim.class))).thenAnswer(inv -> {
            Claim c = inv.getArgument(0);
            c.setClaimId(301);
            return c;
        });
        when(historyDAO.save(any(ClaimStatusHistory.class))).thenAnswer(inv -> {
            ClaimStatusHistory h = inv.getArgument(0);
            h.setHistoryId(1);
            return h;
        });

        Claim submitted = claimBO.submitClaim(
                101,
                70,
                "CRITICAL_ILLNESS",
                LocalDate.now().minusDays(2),
                new BigDecimal("250000.00"),
                "Hospitalization claim under Life rider"
        );

        assertNotNull(submitted);
        assertEquals(301, submitted.getClaimId());
        assertEquals(ClaimStatus.CLAIM_SUBMITTED, submitted.getStatus());
        assertEquals(1, submitted.getStatusHistory().size());
        verify(notificationBO, times(1)).sendNotification(eq(201), anyString(), anyString());
    }

    @Test
    void testSubmitClaim_InactivePolicy_ThrowsException() {
        Customer customer = new Customer();
        customer.setCustomerId(11);
        customer.setUserId(101);

        CustomerPolicy expiredPolicy = buildActiveCustomerPolicy(70, 11, 101, 10, 201);
        expiredPolicy.setStatus(CustomerPolicyStatus.EXPIRED);

        when(customerDAO.findByUserId(101)).thenReturn(Optional.of(customer));
        when(customerPolicyDAO.findById(70)).thenReturn(Optional.of(expiredPolicy));

        assertThrows(BusinessValidationException.class, () ->
                claimBO.submitClaim(
                        101,
                        70,
                        "MATURITY",
                        LocalDate.now().minusDays(1),
                        new BigDecimal("100000.00"),
                        "Test"
                ));
    }

    @Test
    void testSubmitClaim_InvalidMonetaryAmounts_ThrowsException() {
        assertThrows(BusinessValidationException.class, () ->
                claimBO.submitClaim(101, 70, "DEATH_BENEFIT", LocalDate.now(), BigDecimal.ZERO, "Zero claim"));

        Customer customer = new Customer();
        customer.setCustomerId(11);
        customer.setUserId(101);
        CustomerPolicy activePolicy = buildActiveCustomerPolicy(70, 11, 101, 10, 201);

        when(customerDAO.findByUserId(101)).thenReturn(Optional.of(customer));
        when(customerPolicyDAO.findById(70)).thenReturn(Optional.of(activePolicy));

        assertThrows(BusinessValidationException.class, () ->
                claimBO.submitClaim(
                        101,
                        70,
                        "DEATH_BENEFIT",
                        LocalDate.now().minusDays(1),
                        new BigDecimal("9900000.00"),
                        "Exceeds coverage"
                ));
    }

    @Test
    void testSubmitClaim_InvalidIncidentDates_ThrowsException() {
        assertThrows(BusinessValidationException.class, () ->
                claimBO.submitClaim(
                        101,
                        70,
                        "ACCIDENTAL",
                        LocalDate.now().plusDays(3),
                        new BigDecimal("50000.00"),
                        "Future date"
                ));
    }

    @Test
    void testUpdateClaimMilestone_Success() {
        Provider provider = new Provider();
        provider.setProviderId(10);
        provider.setUserId(201);

        CustomerPolicy cp = buildActiveCustomerPolicy(70, 11, 101, 10, 201);
        Claim claim = new Claim();
        claim.setClaimId(301);
        claim.setCustomerPolicyId(70);
        claim.setStatus(ClaimStatus.UNDER_REVIEW);
        claim.setPaymentStatus(PaymentStatus.PENDING);
        claim.setCustomerPolicy(cp);

        when(providerDAO.findByUserId(201)).thenReturn(Optional.of(provider));
        when(claimDAO.findById(301)).thenReturn(Optional.of(claim));
        when(historyDAO.findByClaimId(301)).thenReturn(List.of(new ClaimStatusHistory()));
        when(documentDAO.findMetadataByClaimId(301)).thenReturn(Collections.emptyList());

        Claim updated = claimTrackingBO.updateClaimMilestone(
                301, 201, ClaimStatus.APPROVED, "All hospital and policy documents verified.");

        assertNotNull(updated);
        verify(claimDAO).updateClaimStatus(301, ClaimStatus.APPROVED,
                "All hospital and policy documents verified.", PaymentStatus.SUCCESS);
        verify(historyDAO).save(any(ClaimStatusHistory.class));
        verify(notificationBO).sendNotification(eq(101), anyString(), anyString());
    }

    @Test
    void testUpdateClaimMilestone_UnauthorizedProvider_ThrowsException() {
        Provider wrongProvider = new Provider();
        wrongProvider.setProviderId(99);
        wrongProvider.setUserId(299);

        CustomerPolicy cp = buildActiveCustomerPolicy(70, 11, 101, 10, 201);
        Claim claim = new Claim();
        claim.setClaimId(301);
        claim.setStatus(ClaimStatus.CLAIM_SUBMITTED);
        claim.setCustomerPolicy(cp);

        when(providerDAO.findByUserId(299)).thenReturn(Optional.of(wrongProvider));
        when(claimDAO.findById(301)).thenReturn(Optional.of(claim));

        assertThrows(UnauthorizedActionException.class, () ->
                claimTrackingBO.updateClaimMilestone(301, 299, ClaimStatus.UNDER_REVIEW, "Reviewing"));
    }

    private CustomerPolicy buildActiveCustomerPolicy(int cpId, int customerId, int customerUserId,
                                                     int providerId, int providerUserId) {
        Customer c = new Customer();
        c.setCustomerId(customerId);
        c.setUserId(customerUserId);

        Provider pr = new Provider();
        pr.setProviderId(providerId);
        pr.setUserId(providerUserId);

        Policy p = new Policy();
        p.setPolicyId(50);
        p.setProviderId(providerId);
        p.setCoverageAmount(new BigDecimal("5000000.00"));
        p.setProvider(pr);

        CustomerPolicy cp = new CustomerPolicy();
        cp.setCustomerPolicyId(cpId);
        cp.setCustomerId(customerId);
        cp.setPolicyId(50);
        cp.setPolicyNumber("POL-2026-ABC123");
        cp.setPurchaseDate(LocalDate.now().minusMonths(2));
        cp.setExpiryDate(LocalDate.now().plusMonths(10));
        cp.setStatus(CustomerPolicyStatus.ACTIVE);
        cp.setCustomer(c);
        cp.setPolicy(p);
        return cp;
    }
}
