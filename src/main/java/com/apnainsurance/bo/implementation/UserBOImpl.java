package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.UserBO;
import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.UserStatus;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import com.apnainsurance.util.PasswordUtil;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserBOImpl implements UserBO {

    private final UserDAO userDAO;
    private final PasswordUtil passwordUtil;

    public UserBOImpl(UserDAO userDAO, PasswordUtil passwordUtil) {
        this.userDAO = userDAO;
        this.passwordUtil = passwordUtil;
    }

    @Override
    public User authenticateUser(String email, String rawPassword) {
        if (email == null || email.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new BusinessValidationException("Email and password are required");
        }

        User user = userDAO.findByEmail(email.trim())
                .orElseThrow(() -> new UnauthorizedActionException("Invalid email or password"));

        if (!passwordUtil.matches(rawPassword, user.getPasswordHash())) {
            throw new UnauthorizedActionException("Invalid email or password");
        }

        if (user.getStatus() == UserStatus.SUSPENDED || user.getStatus() == UserStatus.INACTIVE) {
            throw new UnauthorizedActionException("Account is " + user.getStatus() + ". Please contact Admin.");
        }

        return user;
    }

    @Override
    public User getUserById(Integer userId) {
        return userDAO.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));
    }

    @Override
    public User getUserByEmail(String email) {
        return userDAO.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    @Override
    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    @Override
    @Transactional
    public boolean updateUserStatus(Integer userId, UserStatus status) {
        if (status == null) {
            throw new BusinessValidationException("User status cannot be null");
        }
        getUserById(userId);
        return userDAO.updateStatus(userId, status);
    }

    @Override
    @Transactional
    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < 8) {
            throw new BusinessValidationException("New password must be at least 8 characters long");
        }
        User user = getUserById(userId);
        if (!passwordUtil.matches(oldPassword, user.getPasswordHash())) {
            throw new UnauthorizedActionException("Current password is incorrect");
        }
        return userDAO.updatePassword(userId, passwordUtil.hashPassword(newPassword));
    }
}
