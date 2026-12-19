package com.apnainsurance.entity.view;

public class DashboardStatistics {

    private Long totalCustomers;
    private Long totalProviders;
    private Long totalPolicies;
    private Long activePolicies;
    private Long totalClaims;
    private Long purchasedPolicies;

    public DashboardStatistics() {
    }

    public DashboardStatistics(Long totalCustomers, Long totalProviders, Long totalPolicies,
                               Long activePolicies, Long totalClaims, Long purchasedPolicies) {
        this.totalCustomers = totalCustomers;
        this.totalProviders = totalProviders;
        this.totalPolicies = totalPolicies;
        this.activePolicies = activePolicies;
        this.totalClaims = totalClaims;
        this.purchasedPolicies = purchasedPolicies;
    }

    public Long getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(Long totalCustomers) { this.totalCustomers = totalCustomers; }
    public Long getTotalProviders() { return totalProviders; }
    public void setTotalProviders(Long totalProviders) { this.totalProviders = totalProviders; }
    public Long getTotalPolicies() { return totalPolicies; }
    public void setTotalPolicies(Long totalPolicies) { this.totalPolicies = totalPolicies; }
    public Long getActivePolicies() { return activePolicies; }
    public void setActivePolicies(Long activePolicies) { this.activePolicies = activePolicies; }
    public Long getTotalClaims() { return totalClaims; }
    public void setTotalClaims(Long totalClaims) { this.totalClaims = totalClaims; }
    public Long getPurchasedPolicies() { return purchasedPolicies; }
    public void setPurchasedPolicies(Long purchasedPolicies) { this.purchasedPolicies = purchasedPolicies; }
}
