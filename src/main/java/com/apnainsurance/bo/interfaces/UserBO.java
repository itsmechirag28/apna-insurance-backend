package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.UserStatus;
import java.util.List;
public interface UserBO {
    User authenticateUser(String email, String rawPassword);
    User getUserById(Integer userId);
    User getUserByEmail(String email);
    List<User> getAllUsers();
    boolean updateUserStatus(Integer userId, UserStatus status);
    boolean changePassword(Integer userId, String oldPassword, String newPassword);
}
