package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.Customer;
import java.util.Optional;

public interface CustomerDAO extends BaseDAO<Customer, Integer> {
    Optional<Customer> findByUserId(Integer userId);
    boolean existsByMobile(String mobile);
}
