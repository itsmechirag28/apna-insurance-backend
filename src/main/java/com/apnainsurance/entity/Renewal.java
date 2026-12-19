package com.apnainsurance.entity;

import com.apnainsurance.enums.RenewalStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Renewal {

    private Integer renewalId;
    private Integer customerPolicyId;
    private BigDecimal renewalPremium;
    private LocalDate renewalDate;
    private RenewalStatus status;
    private String remarks;
    private CustomerPolicy customerPolicy;

    public Renewal() {
    }

    public Renewal(Integer renewalId, Integer customerPolicyId, BigDecimal renewalPremium,
                   LocalDate renewalDate, RenewalStatus status, String remarks) {
        this.renewalId = renewalId;
        this.customerPolicyId = customerPolicyId;
        this.renewalPremium = renewalPremium;
        this.renewalDate = renewalDate;
        this.status = status;
        this.remarks = remarks;
    }

    public Integer getRenewalId() { return renewalId; }
    public void setRenewalId(Integer renewalId) { this.renewalId = renewalId; }
    public Integer getCustomerPolicyId() { return customerPolicyId; }
    public void setCustomerPolicyId(Integer customerPolicyId) { this.customerPolicyId = customerPolicyId; }
    public BigDecimal getRenewalPremium() { return renewalPremium; }
    public void setRenewalPremium(BigDecimal renewalPremium) { this.renewalPremium = renewalPremium; }
    public LocalDate getRenewalDate() { return renewalDate; }
    public void setRenewalDate(LocalDate renewalDate) { this.renewalDate = renewalDate; }
    public RenewalStatus getStatus() { return status; }
    public void setStatus(RenewalStatus status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public CustomerPolicy getCustomerPolicy() { return customerPolicy; }
    public void setCustomerPolicy(CustomerPolicy customerPolicy) {
        this.customerPolicy = customerPolicy;
        if (customerPolicy != null && customerPolicy.getCustomerPolicyId() != null) {
            this.customerPolicyId = customerPolicy.getCustomerPolicyId();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Renewal renewal)) return false;
        return Objects.equals(renewalId, renewal.renewalId);
    }

    @Override
    public int hashCode() { return Objects.hash(renewalId); }

    @Override
    public String toString() {
        return "Renewal{renewalId=" + renewalId + ", customerPolicyId=" + customerPolicyId + ", renewalPremium=" + renewalPremium + ", status=" + status + '}';
    }
}
