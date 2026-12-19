package com.apnainsurance.bo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.apnainsurance.bo.implementation.DocumentBOImpl;
import com.apnainsurance.bo.implementation.NotificationBOImpl;
import com.apnainsurance.bo.implementation.RenewalBOImpl;
import com.apnainsurance.dao.interfaces.ClaimDAO;
import com.apnainsurance.dao.interfaces.CustomerDAO;
import com.apnainsurance.dao.interfaces.CustomerPolicyDAO;
import com.apnainsurance.dao.interfaces.DocumentDAO;
import com.apnainsurance.dao.interfaces.NotificationDAO;
import com.apnainsurance.dao.interfaces.PaymentDAO;
import com.apnainsurance.dao.interfaces.PolicyApplicationDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.dao.interfaces.RenewalDAO;
import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.CustomerPolicy;
import com.apnainsurance.entity.Document;
import com.apnainsurance.entity.Notification;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.Renewal;
import com.apnainsurance.enums.CustomerPolicyStatus;
import com.apnainsurance.enums.DocumentCategory;
import com.apnainsurance.enums.RenewalStatus;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.util.ReferenceGeneratorUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class RenewalNotificationAndDocumentBOTest {

    @Mock
    private RenewalDAO renewalDAO;

    @Mock
    private CustomerPolicyDAO customerPolicyDAO;

    @Mock
    private CustomerDAO customerDAO;

    @Mock
    private ProviderDAO providerDAO;

    @Mock
    private PaymentDAO paymentDAO;

    @Mock
    private NotificationDAO notificationDAO;

    @Mock
    private UserDAO userDAO;

    @Mock
    private DocumentDAO documentDAO;

    @Mock
    private ClaimDAO claimDAO;

    @Mock
    private PolicyApplicationDAO policyApplicationDAO;

    private NotificationBOImpl notificationBO;
    private RenewalBOImpl renewalBO;
    private DocumentBOImpl documentBO;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        notificationBO = new NotificationBOImpl(notificationDAO, userDAO);
        renewalBO = new RenewalBOImpl(
                renewalDAO, customerPolicyDAO, customerDAO, providerDAO,
                paymentDAO, notificationBO, new ReferenceGeneratorUtil());
        documentBO = new DocumentBOImpl(
                documentDAO, userDAO, providerDAO, claimDAO, policyApplicationDAO);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    void testRequestAndApproveRenewal_Success() {
        Customer customer = new Customer();
        customer.setCustomerId(11);
        customer.setUserId(101);
        customer.setFirstName("Sneha");
        customer.setLastName("Patel");

        Provider provider = new Provider();
        provider.setProviderId(10);
        provider.setUserId(201);

        Policy policy = new Policy();
        policy.setPolicyId(50);
        policy.setProviderId(10);
        policy.setPremiumAmount(new BigDecimal("15000.00"));
        policy.setDurationMonths(12);
        policy.setProvider(provider);

        CustomerPolicy cp = new CustomerPolicy();
        cp.setCustomerPolicyId(70);
        cp.setCustomerId(11);
        cp.setPolicyId(50);
        cp.setPolicyNumber("POL-2026-REN001");
        cp.setExpiryDate(LocalDate.now().plusDays(10));
        cp.setStatus(CustomerPolicyStatus.ACTIVE);
        cp.setCustomer(customer);
        cp.setPolicy(policy);

        when(customerDAO.findByUserId(101)).thenReturn(Optional.of(customer));
        when(customerPolicyDAO.findById(70)).thenReturn(Optional.of(cp));
        when(renewalDAO.hasPendingRenewal(70)).thenReturn(false);
        when(renewalDAO.save(any(Renewal.class))).thenAnswer(inv -> {
            Renewal r = inv.getArgument(0);
            r.setRenewalId(401);
            return r;
        });

        Renewal requested = renewalBO.requestPolicyRenewal(101, 70, "Annual renewal");
        assertNotNull(requested);
        assertEquals(RenewalStatus.PENDING, requested.getStatus());

        when(providerDAO.findByUserId(201)).thenReturn(Optional.of(provider));
        when(renewalDAO.findById(401)).thenReturn(Optional.of(requested));

        renewalBO.decideRenewalRequest(401, 201, RenewalStatus.APPROVED, "Renewed for 12 months");
        verify(renewalDAO).updateRenewalStatus(401, RenewalStatus.APPROVED, "Renewed for 12 months");
        verify(customerPolicyDAO).updateExpiryAndStatus(
                eq(70), eq(cp.getExpiryDate().plusMonths(12)),
                eq(new BigDecimal("15000.00")), eq(CustomerPolicyStatus.ACTIVE));
    }

    @Test
    void testRequestRenewal_DuplicatePending_ThrowsException() {
        Customer customer = new Customer();
        customer.setCustomerId(11);
        customer.setUserId(101);

        CustomerPolicy cp = new CustomerPolicy();
        cp.setCustomerPolicyId(70);
        cp.setCustomerId(11);
        cp.setStatus(CustomerPolicyStatus.ACTIVE);

        when(customerDAO.findByUserId(101)).thenReturn(Optional.of(customer));
        when(customerPolicyDAO.findById(70)).thenReturn(Optional.of(cp));
        when(renewalDAO.hasPendingRenewal(70)).thenReturn(true);

        assertThrows(BusinessValidationException.class, () ->
                renewalBO.requestPolicyRenewal(101, 70, "Duplicate request"));
    }

    @Test
    void testNotificationRetrievalAndMarkRead_Success() {
        Notification n = new Notification();
        n.setNotificationId(1);
        n.setUserId(101);
        n.setTitle("Policy Approved");
        n.setMessage("Your policy is active");
        n.setIsRead(false);

        when(notificationDAO.findByUserId(101)).thenReturn(List.of(n));
        when(notificationDAO.findById(1)).thenReturn(Optional.of(n));
        when(notificationDAO.markAsRead(1, 101)).thenReturn(true);

        List<Notification> list = notificationBO.getUserNotifications(101);
        assertEquals(1, list.size());
        assertTrue(notificationBO.markNotificationAsRead(1, 101));
    }

    @Test
    void testUploadProviderDocument_InvalidMimeAndEmptyBoundary_ThrowsException() {
        assertThrows(BusinessValidationException.class, () ->
                documentBO.uploadProviderDocument(201, DocumentCategory.PROVIDER_LICENSE,
                        "empty.pdf", "application/pdf", new byte[0]));

        assertThrows(BusinessValidationException.class, () ->
                documentBO.uploadProviderDocument(201, DocumentCategory.PROVIDER_LICENSE,
                        "virus.exe", "application/x-msdownload", new byte[]{1, 2, 3}));

        byte[] sixMb = new byte[6 * 1024 * 1024];
        assertThrows(BusinessValidationException.class, () ->
                documentBO.uploadProviderDocument(201, DocumentCategory.PROVIDER_LICENSE,
                        "huge.pdf", "application/pdf", sixMb));
    }

    @Test
    void testUploadProviderDocument_ValidPdf_Success() {
        Provider provider = new Provider();
        provider.setProviderId(10);
        provider.setUserId(201);

        when(providerDAO.findByUserId(201)).thenReturn(Optional.of(provider));
        when(documentDAO.save(any(Document.class))).thenAnswer(inv -> {
            Document d = inv.getArgument(0);
            d.setDocumentId(901);
            return d;
        });

        byte[] pdfBytes = "%PDF-1.4 sample content".getBytes();
        Document saved = documentBO.uploadProviderDocument(
                201, DocumentCategory.PROVIDER_LICENSE, "irdai_license.pdf", "application/pdf", pdfBytes);

        assertNotNull(saved);
        assertEquals(901, saved.getDocumentId());
        assertEquals(10, saved.getProviderId());
        assertEquals((long) pdfBytes.length, saved.getFileSize());
    }
}
