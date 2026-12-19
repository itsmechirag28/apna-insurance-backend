package com.apnainsurance.bo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.apnainsurance.bo.implementation.CustomerBOImpl;
import com.apnainsurance.bo.implementation.ProviderBOImpl;
import com.apnainsurance.bo.implementation.UserBOImpl;
import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.dao.interfaces.AdminActivityDAO;
import com.apnainsurance.dao.interfaces.CustomerDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.dao.interfaces.RecommendationDAO;
import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.ApprovalStatus;
import com.apnainsurance.enums.Gender;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.enums.UserStatus;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.DuplicateResourceException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import com.apnainsurance.util.PasswordUtil;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class AuthAndProfileBOTest {

    @Mock
    private UserDAO userDAO;

    @Mock
    private CustomerDAO customerDAO;

    @Mock
    private ProviderDAO providerDAO;

    @Mock
    private RecommendationDAO recommendationDAO;

    @Mock
    private AdminActivityDAO adminActivityDAO;

    @Mock
    private NotificationBO notificationBO;

    private PasswordUtil passwordUtil;
    private UserBOImpl userBO;
    private CustomerBOImpl customerBO;
    private ProviderBOImpl providerBO;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        passwordUtil = new PasswordUtil();
        userBO = new UserBOImpl(userDAO, passwordUtil);
        customerBO = new CustomerBOImpl(userDAO, customerDAO, recommendationDAO, passwordUtil);
        providerBO = new ProviderBOImpl(userDAO, providerDAO, adminActivityDAO, notificationBO, passwordUtil);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    void testRegisterCustomer_Success() {
        when(userDAO.existsByEmail("rahul.sharma@example.com")).thenReturn(false);
        when(userDAO.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setUserId(101);
            return u;
        });
        when(customerDAO.save(any(Customer.class))).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setCustomerId(11);
            return c;
        });

        Customer saved = customerBO.registerCustomer(
                "Rahul.Sharma@example.com",
                "SecurePass123",
                "Rahul",
                "Sharma",
                "9876543210",
                LocalDate.of(1998, 5, 15),
                Gender.MALE,
                "Kota, Rajasthan"
        );

        assertNotNull(saved);
        assertEquals(11, saved.getCustomerId());
        assertEquals(101, saved.getUserId());
        assertEquals("rahul.sharma@example.com", saved.getUser().getEmail());
        assertTrue(passwordUtil.matches("SecurePass123", saved.getUser().getPasswordHash()));
    }

    @Test
    void testRegisterCustomer_DuplicateEmail_ThrowsException() {
        when(userDAO.existsByEmail("existing@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () ->
                customerBO.registerCustomer(
                        "existing@example.com",
                        "SecurePass123",
                        "Amit",
                        "Verma",
                        "9876543211",
                        LocalDate.of(1995, 3, 10),
                        Gender.MALE,
                        "Jaipur"
                ));

        verify(customerDAO, never()).save(any());
    }

    @Test
    void testRegisterCustomer_EmptyFields_ThrowsValidationException() {
        assertThrows(BusinessValidationException.class, () ->
                customerBO.registerCustomer(
                        "   ",
                        "SecurePass123",
                        "",
                        "Verma",
                        "9876543211",
                        LocalDate.of(1995, 3, 10),
                        Gender.MALE,
                        "Jaipur"
                ));
    }

    @Test
    void testRegisterCustomer_UnderageBoundary_ThrowsValidationException() {
        LocalDate minorDob = LocalDate.now().minusYears(17);

        assertThrows(BusinessValidationException.class, () ->
                customerBO.registerCustomer(
                        "minor@example.com",
                        "SecurePass123",
                        "Aryan",
                        "Singh",
                        "9876543212",
                        minorDob,
                        Gender.MALE,
                        "Kota"
                ));
    }

    @Test
    void testRegisterProvider_Success() {
        when(userDAO.existsByEmail("corp@bharosalife.in")).thenReturn(false);
        when(providerDAO.existsByRegistrationNo("IRDAI-LIFE-901")).thenReturn(false);
        when(providerDAO.existsByGstNo("08AABCB1234F1Z5")).thenReturn(false);

        when(userDAO.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setUserId(201);
            return u;
        });
        when(providerDAO.save(any(Provider.class))).thenAnswer(inv -> {
            Provider p = inv.getArgument(0);
            p.setProviderId(21);
            return p;
        });

        Provider saved = providerBO.registerProvider(
                "corp@bharosalife.in",
                "ProviderPass123",
                "Bharosa Life Insurance Ltd",
                "irdai-life-901",
                "08aabcb1234f1z5",
                "9123456789",
                "Mumbai, Maharashtra",
                "https://bharosalife.in"
        );

        assertNotNull(saved);
        assertEquals(21, saved.getProviderId());
        assertEquals(ApprovalStatus.PENDING, saved.getApprovalStatus());
        assertEquals("IRDAI-LIFE-901", saved.getRegistrationNo());
        verify(notificationBO, times(1))
                .notifyAllAdmins(anyString(), contains("Bharosa Life Insurance Ltd"));
    }

    @Test
    void testAuthenticateUser_SuccessAndInvalidPassword() {
        User user = new User();
        user.setUserId(101);
        user.setEmail("rahul@example.com");
        user.setPasswordHash(passwordUtil.hashPassword("CorrectPass123"));
        user.setRole(UserRole.CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);

        when(userDAO.findByEmail("rahul@example.com")).thenReturn(Optional.of(user));

        User authenticated = userBO.authenticateUser("rahul@example.com", "CorrectPass123");
        assertEquals(101, authenticated.getUserId());

        assertThrows(UnauthorizedActionException.class, () ->
                userBO.authenticateUser("rahul@example.com", "WrongPassword"));
    }

    @Test
    void testUpdateCustomerProfile_OtherUser_ThrowsUnauthorized() {
        Customer existing = new Customer();
        existing.setCustomerId(11);
        existing.setUserId(101);
        existing.setFirstName("Rahul");
        existing.setLastName("Sharma");
        existing.setMobile("9876543210");
        existing.setDob(LocalDate.of(1998, 5, 15));

        when(customerDAO.findById(11)).thenReturn(Optional.of(existing));

        assertThrows(UnauthorizedActionException.class, () ->
                customerBO.updateCustomerProfile(
                        11,
                        999,
                        "Hacked",
                        "Name",
                        "9876543210",
                        LocalDate.of(1998, 5, 15),
                        Gender.MALE,
                        "Unknown"
                ));
    }

    @Test
    void testGetCustomerById_MissingRecord_ThrowsNotFound() {
        when(customerDAO.findById(404)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> customerBO.getCustomerById(404));
    }
}
