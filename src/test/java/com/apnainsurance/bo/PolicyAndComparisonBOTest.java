package com.apnainsurance.bo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.apnainsurance.bo.implementation.PolicyBOImpl;
import com.apnainsurance.bo.implementation.PolicyComparisonBOImpl;
import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.dao.interfaces.AdminActivityDAO;
import com.apnainsurance.dao.interfaces.PolicyDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.enums.ApprovalStatus;
import com.apnainsurance.enums.PaymentFrequency;
import com.apnainsurance.enums.PolicyStatus;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class PolicyAndComparisonBOTest {

    @Mock
    private PolicyDAO policyDAO;

    @Mock
    private ProviderDAO providerDAO;

    @Mock
    private AdminActivityDAO adminActivityDAO;

    @Mock
    private UserDAO userDAO;

    @Mock
    private NotificationBO notificationBO;

    private PolicyBOImpl policyBO;
    private PolicyComparisonBOImpl policyComparisonBO;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        policyBO = new PolicyBOImpl(policyDAO, providerDAO, adminActivityDAO, userDAO, notificationBO);
        policyComparisonBO = new PolicyComparisonBOImpl(policyDAO);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    void testCreateLifeInsurancePolicy_Success() {
        Provider approvedProvider = new Provider();
        approvedProvider.setProviderId(10);
        approvedProvider.setUserId(201);
        approvedProvider.setCompanyName("Bharosa Life");
        approvedProvider.setApprovalStatus(ApprovalStatus.APPROVED);

        Policy draft = buildSamplePolicy(null, "life-term-01", "Jeevan Raksha Term", PolicyStatus.PENDING_APPROVAL);

        when(providerDAO.findByUserId(201)).thenReturn(Optional.of(approvedProvider));
        when(policyDAO.existsByProductCode("LIFE-TERM-01")).thenReturn(false);
        when(policyDAO.save(any(Policy.class))).thenAnswer(inv -> {
            Policy p = inv.getArgument(0);
            p.setPolicyId(50);
            return p;
        });

        Policy created = policyBO.createLifeInsurancePolicy(201, draft);

        assertNotNull(created);
        assertEquals(50, created.getPolicyId());
        assertEquals(1, created.getCategoryId());
        assertEquals(PolicyStatus.PENDING_APPROVAL, created.getStatus());
        verify(notificationBO).notifyAllAdmins(anyString(), anyString());
    }

    @Test
    void testCreatePolicy_UnapprovedProvider_ThrowsException() {
        Provider pendingProvider = new Provider();
        pendingProvider.setProviderId(10);
        pendingProvider.setUserId(201);
        pendingProvider.setApprovalStatus(ApprovalStatus.PENDING);

        Policy draft = buildSamplePolicy(null, "LIFE-TERM-02", "New Term Plan", PolicyStatus.PENDING_APPROVAL);
        when(providerDAO.findByUserId(201)).thenReturn(Optional.of(pendingProvider));

        assertThrows(UnauthorizedActionException.class, () ->
                policyBO.createLifeInsurancePolicy(201, draft));

        verify(policyDAO, never()).save(any());
    }

    @Test
    void testCreatePolicy_NonLifeInsuranceCategory_ThrowsValidationException() {
        Provider approvedProvider = new Provider();
        approvedProvider.setProviderId(10);
        approvedProvider.setUserId(201);
        approvedProvider.setApprovalStatus(ApprovalStatus.APPROVED);

        Policy invalidCategoryPolicy = buildSamplePolicy(null, "HEALTH-01", "Health Care", PolicyStatus.PENDING_APPROVAL);
        invalidCategoryPolicy.setCategoryId(2);

        when(providerDAO.findByUserId(201)).thenReturn(Optional.of(approvedProvider));

        assertThrows(BusinessValidationException.class, () ->
                policyBO.createLifeInsurancePolicy(201, invalidCategoryPolicy));
    }

    @Test
    void testGetActivePolicies_SuccessAndEmptyResultSet() {
        Policy p1 = buildSamplePolicy(1, "LIFE-1", "Term Plan A", PolicyStatus.ACTIVE);
        when(policyDAO.findByStatus(PolicyStatus.ACTIVE)).thenReturn(List.of(p1));

        List<Policy> active = policyBO.getActiveLifeInsurancePolicies();
        assertEquals(1, active.size());

        when(policyDAO.findByStatus(PolicyStatus.ACTIVE)).thenReturn(Collections.emptyList());
        assertTrue(policyBO.getActiveLifeInsurancePolicies().isEmpty());
    }

    @Test
    void testComparePolicies_BoundaryMinimumTwo_Success() {
        Policy p1 = buildSamplePolicy(1, "LIFE-1", "Plan 1", PolicyStatus.ACTIVE);
        Policy p2 = buildSamplePolicy(2, "LIFE-2", "Plan 2", PolicyStatus.ACTIVE);

        when(policyDAO.findActivePoliciesByIds(List.of(1, 2))).thenReturn(List.of(p1, p2));

        List<Policy> compared = policyComparisonBO.comparePolicies(List.of(1, 2));
        assertEquals(2, compared.size());
        assertEquals(1, compared.get(0).getPolicyId());
        assertEquals(2, compared.get(1).getPolicyId());
    }

    @Test
    void testComparePolicies_ThreeActivePolicies_Success() {
        Policy p1 = buildSamplePolicy(1, "LIFE-1", "Plan 1", PolicyStatus.ACTIVE);
        Policy p2 = buildSamplePolicy(2, "LIFE-2", "Plan 2", PolicyStatus.ACTIVE);
        Policy p3 = buildSamplePolicy(3, "LIFE-3", "Plan 3", PolicyStatus.ACTIVE);

        when(policyDAO.findActivePoliciesByIds(List.of(1, 2, 3))).thenReturn(List.of(p1, p2, p3));

        List<Policy> compared = policyComparisonBO.comparePolicies(List.of(1, 2, 3));
        assertEquals(3, compared.size());
    }

    @Test
    void testComparePolicies_BoundaryMaximumFour_Success() {
        Policy p1 = buildSamplePolicy(1, "LIFE-1", "Plan 1", PolicyStatus.ACTIVE);
        Policy p2 = buildSamplePolicy(2, "LIFE-2", "Plan 2", PolicyStatus.ACTIVE);
        Policy p3 = buildSamplePolicy(3, "LIFE-3", "Plan 3", PolicyStatus.ACTIVE);
        Policy p4 = buildSamplePolicy(4, "LIFE-4", "Plan 4", PolicyStatus.ACTIVE);

        when(policyDAO.findActivePoliciesByIds(List.of(1, 2, 3, 4))).thenReturn(List.of(p1, p2, p3, p4));

        List<Policy> compared = policyComparisonBO.comparePolicies(List.of(1, 2, 3, 4));
        assertEquals(4, compared.size());
    }

    @Test
    void testComparePolicies_SinglePolicy_ThrowsException() {
        assertThrows(BusinessValidationException.class, () ->
                policyComparisonBO.comparePolicies(List.of(1)));
    }

    @Test
    void testComparePolicies_MoreThanFourPolicies_ThrowsException() {
        assertThrows(BusinessValidationException.class, () ->
                policyComparisonBO.comparePolicies(List.of(1, 2, 3, 4, 5)));
    }

    @Test
    void testComparePolicies_InvalidOrInactivePolicy_ThrowsException() {
        Policy p1 = buildSamplePolicy(1, "LIFE-1", "Plan 1", PolicyStatus.ACTIVE);
        when(policyDAO.findActivePoliciesByIds(List.of(1, 99))).thenReturn(List.of(p1));

        assertThrows(BusinessValidationException.class, () ->
                policyComparisonBO.comparePolicies(List.of(1, 99)));
    }

    @Test
    void testGetPolicyById_MissingRecord_ThrowsNotFound() {
        when(policyDAO.findById(999)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> policyBO.getPolicyById(999));
    }

    private Policy buildSamplePolicy(Integer id, String code, String name, PolicyStatus status) {
        Policy p = new Policy();
        p.setPolicyId(id);
        p.setProviderId(10);
        p.setCategoryId(1);
        p.setProductCode(code);
        p.setPolicyName(name);
        p.setCoverageAmount(new BigDecimal("5000000.00"));
        p.setMinSumInsured(new BigDecimal("1000000.00"));
        p.setMaxSumInsured(new BigDecimal("10000000.00"));
        p.setPremiumAmount(new BigDecimal("12000.00"));
        p.setPremiumPaymentFrequency(PaymentFrequency.YEARLY);
        p.setDurationMonths(120);
        p.setMinAge(18);
        p.setMaxAge(60);
        p.setStatus(status);
        return p;
    }
}
