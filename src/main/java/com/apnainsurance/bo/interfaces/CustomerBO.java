package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.Customer;
import com.apnainsurance.entity.Recommendation;
import com.apnainsurance.enums.Gender;
import java.time.LocalDate;
import java.util.List;
public interface CustomerBO {
    Customer registerCustomer(String email, String rawPassword, String firstName, String lastName, String mobile, LocalDate dob, Gender gender, String address);
    Customer getCustomerById(Integer customerId);
    Customer getCustomerByUserId(Integer userId);
    List<Customer> getAllCustomers();
    Customer updateCustomerProfile(Integer customerId, Integer requestingUserId, String firstName, String lastName, String mobile, LocalDate dob, Gender gender, String address);
    List<Recommendation> getRecommendationsForCustomer(Integer customerId);
}
