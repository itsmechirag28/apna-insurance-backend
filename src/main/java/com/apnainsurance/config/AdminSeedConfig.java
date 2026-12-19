package com.apnainsurance.config;

import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.User;
import com.apnainsurance.enums.UserRole;
import com.apnainsurance.enums.UserStatus;
import com.apnainsurance.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminSeedConfig {

    private static final Logger logger = LoggerFactory.getLogger(AdminSeedConfig.class);

    @Bean
    public CommandLineRunner seedDefaultAdmin(UserDAO userDAO, PasswordUtil passwordUtil) {
        return args -> {
            if (userDAO.findByRole(UserRole.ADMIN).isEmpty()) {
                User admin = new User();
                admin.setEmail("admin@apnainsurance.com");
                admin.setPasswordHash(passwordUtil.hashPassword("Admin@123"));
                admin.setRole(UserRole.ADMIN);
                admin.setStatus(UserStatus.ACTIVE);
                User savedAdmin = userDAO.save(admin);
                logger.info("Seeded default Admin account (userId={}, email={})",
                        savedAdmin.getUserId(), savedAdmin.getEmail());
            }
        };
    }
}
