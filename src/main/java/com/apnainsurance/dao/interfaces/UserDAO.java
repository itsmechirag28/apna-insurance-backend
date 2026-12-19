package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.User;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.enums.UserStatus;
import java.util.List;
import java.util.Optional;

public interface UserDAO extends BaseDAO<User, Integer> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRole(UserRole role);
    boolean updateStatus(Integer userId, UserStatus status);
    boolean updatePassword(Integer userId, String newPasswordHash);
}
