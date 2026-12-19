package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.Claim;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public interface ClaimBO {
    Claim submitClaim(Integer customerUserId, Integer customerPolicyId, String claimType, LocalDate incidentDate, BigDecimal claimAmount, String description);
    Claim getClaimById(Integer claimId);
    List<Claim> getClaimsByCustomerId(Integer customerId);
    List<Claim> getClaimsByProviderId(Integer providerId);
    List<Claim> getAllClaims();
}
