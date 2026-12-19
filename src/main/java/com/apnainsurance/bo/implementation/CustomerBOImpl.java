package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.CustomerBO;
import com.apnainsurance.dao.interfaces.CustomerDAO;
import com.apnainsurance.dao.interfaces.RecommendationDAO;
import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.Recommendation;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.Gender;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.enums.UserStatus;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.DuplicateResourceException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import com.apnainsurance.util.PasswordUtil;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerBOImpl implements CustomerBO {

    private final UserDAO userDAO;
    private final CustomerDAO customerDAO;
    private final RecommendationDAO recommendationDAO;
    private final PasswordUtil passwordUtil;

    public CustomerBOImpl(UserDAO userDAO, CustomerDAO customerDAO,
                          RecommendationDAO recommendationDAO, PasswordUtil passwordUtil) {
        this.userDAO = userDAO;
        this.customerDAO = customerDAO;
        this.recommendationDAO = recommendationDAO;
        this.passwordUtil = passwordUtil;
    }

    @Override
    @Transactional
    public Customer registerCustomer(String email, String rawPassword, String firstName, String lastName,
                                     String mobile, LocalDate dob, Gender gender, String address) {
        if (email == null || email.isBlank()) {
            throw new BusinessValidationException("Email address is required");
        }
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new BusinessValidationException("Password must be at least 8 characters long");
        }
        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            throw new BusinessValidationException("First name and last name are required");
        }
        if (mobile == null || !mobile.matches("^[0-9]{10,15}$")) {
            throw new BusinessValidationException("Mobile number must be 10 to 15 digits");
        }
        validateAdultDob(dob);

        String normalizedEmail = email.trim().toLowerCase();
        if (userDAO.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("An account already exists with email: " + normalizedEmail);
        }

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordUtil.hashPassword(rawPassword));
        user.setRole(UserRole.CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);
        User savedUser = userDAO.save(user);

        Customer customer = new Customer();
        customer.setUserId(savedUser.getUserId());
        customer.setFirstName(firstName.trim());
        customer.setLastName(lastName.trim());
        customer.setMobile(mobile.trim());
        customer.setDob(dob);
        customer.setGender(gender);
        customer.setAddress(address);

        Customer savedCustomer = customerDAO.save(customer);
        savedCustomer.setUser(savedUser);
        return savedCustomer;
    }

    @Override
    public Customer getCustomerById(Integer customerId) {
        return customerDAO.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "customerId", customerId));
    }

    @Override
    public Customer getCustomerByUserId(Integer userId) {
        return customerDAO.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "userId", userId));
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerDAO.findAll();
    }

    @Override
    @Transactional
    public Customer updateCustomerProfile(Integer customerId, Integer requestingUserId,
                                          String firstName, String lastName, String mobile,
                                          LocalDate dob, Gender gender, String address) {
        Customer existing = getCustomerById(customerId);
        if (!existing.getUserId().equals(requestingUserId)) {
            throw new UnauthorizedActionException("You are not authorized to modify another customer's profile");
        }
        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            throw new BusinessValidationException("First name and last name are required");
        }
        if (mobile == null || !mobile.matches("^[0-9]{10,15}$")) {
            throw new BusinessValidationException("Mobile number must be 10 to 15 digits");
        }
        validateAdultDob(dob);

        existing.setFirstName(firstName.trim());
        existing.setLastName(lastName.trim());
        existing.setMobile(mobile.trim());
        existing.setDob(dob);
        existing.setGender(gender);
        existing.setAddress(address);

        customerDAO.update(existing);
        return getCustomerById(customerId);
    }

    @Override
    public List<Recommendation> getRecommendationsForCustomer(Integer customerId) {
        getCustomerById(customerId);
        return recommendationDAO.findByCustomerId(customerId);
    }

    private void validateAdultDob(LocalDate dob) {
        if (dob == null || !dob.isBefore(LocalDate.now())) {
            throw new BusinessValidationException("Valid date of birth in the past is required");
        }
        int age = Period.between(dob, LocalDate.now()).getYears();
        if (age < 18) {
            throw new BusinessValidationException("Customer must be at least 18 years old for Life Insurance");
        }
    }
}
