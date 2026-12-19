package com.apnainsurance.entity;

import com.apnainsurance.enums.Gender;
import java.time.LocalDate;
import java.util.Objects;

public class Customer {

    private Integer customerId;
    private Integer userId;
    private String firstName;
    private String lastName;
    private String mobile;
    private LocalDate dob;
    private Gender gender;
    private String address;
    private User user;

    public Customer() {
    }

    public Customer(Integer customerId, Integer userId, String firstName, String lastName,
                    String mobile, LocalDate dob, Gender gender, String address) {
        this.customerId = customerId;
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.mobile = mobile;
        this.dob = dob;
        this.gender = gender;
        this.address = address;
    }

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public User getUser() { return user; }
    public void setUser(User user) {
        this.user = user;
        if (user != null && user.getUserId() != null) {
            this.userId = user.getUserId();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer customer)) return false;
        return Objects.equals(customerId, customer.customerId) && Objects.equals(userId, customer.userId);
    }

    @Override
    public int hashCode() { return Objects.hash(customerId, userId); }

    @Override
    public String toString() {
        return "Customer{customerId=" + customerId + ", userId=" + userId + ", firstName='" + firstName + "', lastName='" + lastName + "', mobile='" + mobile + "', dob=" + dob + ", gender=" + gender + '}';
    }
}
