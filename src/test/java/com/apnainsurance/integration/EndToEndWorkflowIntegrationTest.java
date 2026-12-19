package com.apnainsurance.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "/schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Transactional
class EndToEndWorkflowIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testCompleteApnaInsuranceEndToEndWorkflows() throws Exception {
        // WORKFLOW A: Customer Registration and Login
        Map<String, Object> customerReg = new LinkedHashMap<>();
        customerReg.put("email", "toufiq.customer@apnainsurance.in");
        customerReg.put("password", "Customer@123");
        customerReg.put("firstName", "Mohammad");
        customerReg.put("lastName", "Toufiq");
        customerReg.put("mobile", "9876543210");
        customerReg.put("dob", "2000-06-08");
        customerReg.put("gender", "MALE");
        customerReg.put("address", "Govind Nagar, Kota, Rajasthan");

        mockMvc.perform(post("/api/auth/register/customer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerReg)))
                .andExpect(status().isCreated());

        String customerJwt = loginAndGetToken("toufiq.customer@apnainsurance.in", "Customer@123");
        assertNotNull(customerJwt);

        // WORKFLOW B: Provider Registration -> License Upload -> Admin Approval
        Map<String, Object> providerReg = new LinkedHashMap<>();
        providerReg.put("email", "contact@jeevanraksha.in");
        providerReg.put("password", "Provider@123");
        providerReg.put("companyName", "Jeevan Raksha Life Assurance Ltd");
        providerReg.put("registrationNo", "IRDAI-2026-8899");
        providerReg.put("gstNo", "08AABCJ8899F1Z2");
        providerReg.put("contactNumber", "9123456780");
        providerReg.put("companyAddress", "Mumbai, Maharashtra");
        providerReg.put("websiteUrl", "https://jeevanraksha.in");

        MvcResult providerRegResult = mockMvc.perform(post("/api/auth/register/provider")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(providerReg)))
                .andExpect(status().isCreated())
                .andReturn();

        int providerId = readDataNode(providerRegResult).get("providerId").asInt();
        String providerJwt = loginAndGetToken("contact@jeevanraksha.in", "Provider@123");

        MockMultipartFile licensePdf = new MockMultipartFile(
                "file",
                "irdai_certificate.pdf",
                "application/pdf",
                "%PDF-1.7 IRDAI Life License Certificate".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/documents/provider")
                        .file(licensePdf)
                        .param("category", "PROVIDER_LICENSE")
                        .header("Authorization", "Bearer " + providerJwt))
                .andExpect(status().isCreated());

        String adminJwt = loginAndGetToken("admin@apnainsurance.com", "Admin@123");
        Map<String, Object> providerApproval = Map.of("decision", "APPROVED");

        mockMvc.perform(patch("/api/providers/" + providerId + "/approval")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(providerApproval)))
                .andExpect(status().isOk());

        // WORKFLOW C: Provider Creates Policies -> Admin Approval -> Customer Views
        int policyId1 = createLifePolicy(providerJwt, "LIFE-E2E-101", "Jeevan Suraksha Term",
                new BigDecimal("5000000.00"), new BigDecimal("12000.00"));
        int policyId2 = createLifePolicy(providerJwt, "LIFE-E2E-102", "Jeevan Samriddhi Whole Life",
                new BigDecimal("10000000.00"), new BigDecimal("22000.00"));

        Map<String, Object> policyApproval = Map.of(
                "decision", "ACTIVE",
                "remarks", "Approved for Life Insurance catalog"
        );
        mockMvc.perform(patch("/api/policies/" + policyId1 + "/approval")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(policyApproval)))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/policies/" + policyId2 + "/approval")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(policyApproval)))
                .andExpect(status().isOk());

        MvcResult activePoliciesResult = mockMvc.perform(get("/api/policies/active"))
                .andExpect(status().isOk())
                .andReturn();
        assertTrue(readDataNode(activePoliciesResult).size() >= 2);

        // WORKFLOW D: Customer Selects 2-4 Policies -> Side-by-Side Comparison
        Map<String, Object> compareRequest = Map.of("policyIds", List.of(policyId1, policyId2));
        MvcResult compareResult = mockMvc.perform(post("/api/policies/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(compareRequest)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode compareData = readDataNode(compareResult);
        assertEquals(2, compareData.get("comparedCount").asInt());
        assertEquals("Life Insurance", compareData.get("categoryName").asText());
        assertEquals(policyId1, compareData.get("lowestPremiumPolicyId").asInt());
        assertEquals(policyId2, compareData.get("highestCoveragePolicyId").asInt());

        // WORKFLOW E: Customer Applies -> Payment Processing -> Policy Purchase
        Map<String, Object> appRequest = Map.of(
                "policyId", policyId1,
                "remarks", "Applying for 20-year Life Term cover"
        );
        mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + customerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appRequest)))
                .andExpect(status().isCreated());

        MvcResult myPoliciesBeforePay = mockMvc.perform(get("/api/payments/my-policies")
                        .header("Authorization", "Bearer " + customerJwt))
                .andExpect(status().isOk())
                .andReturn();
        int customerPolicyId = readDataNode(myPoliciesBeforePay).get(0).get("customerPolicyId").asInt();

        Map<String, Object> paymentReq = new LinkedHashMap<>();
        paymentReq.put("customerPolicyId", customerPolicyId);
        paymentReq.put("amount", new BigDecimal("12000.00"));
        paymentReq.put("paymentType", "INITIAL_PURCHASE");
        paymentReq.put("simulateSuccess", true);

        mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + customerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentReq)))
                .andExpect(status().isCreated());

        MvcResult myPoliciesAfterPay = mockMvc.perform(get("/api/payments/my-policies")
                        .header("Authorization", "Bearer " + customerJwt))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals("ACTIVE", readDataNode(myPoliciesAfterPay).get(0).get("status").asText());

        // WORKFLOW F: Customer Submits Claim -> Provider Reviews -> Customer Tracks
        Map<String, Object> claimReq = new LinkedHashMap<>();
        claimReq.put("customerPolicyId", customerPolicyId);
        claimReq.put("claimType", "CRITICAL_ILLNESS");
        claimReq.put("incidentDate", LocalDate.now().toString());
        claimReq.put("claimAmount", new BigDecimal("300000.00"));
        claimReq.put("description", "Hospitalization under Life critical illness rider");

        MvcResult claimResult = mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + customerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimReq)))
                .andExpect(status().isCreated())
                .andReturn();
        int claimId = readDataNode(claimResult).get("claimId").asInt();

        MockMultipartFile claimDoc = new MockMultipartFile(
                "file",
                "hospital_report.pdf",
                "application/pdf",
                "%PDF-1.7 Hospital Report".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/documents/claim/" + claimId)
                        .file(claimDoc)
                        .param("label", "Hospital Report")
                        .header("Authorization", "Bearer " + customerJwt))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/claims/" + claimId + "/status")
                        .header("Authorization", "Bearer " + providerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("status", "UNDER_REVIEW", "comments", "Verifying medical report"))))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/claims/" + claimId + "/status")
                        .header("Authorization", "Bearer " + providerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("status", "APPROVED", "comments", "Claim approved for payout"))))
                .andExpect(status().isOk());

        MvcResult trackingResult = mockMvc.perform(get("/api/claims/" + claimId + "/tracking")
                        .header("Authorization", "Bearer " + customerJwt))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode trackingData = readDataNode(trackingResult);
        assertEquals("APPROVED", trackingData.get("currentStatus").asText());
        assertEquals(3, trackingData.get("milestones").size());

        // WORKFLOW G: Customer Requests Renewal -> Provider Approves Renewal
        MvcResult renewalReqResult = mockMvc.perform(post("/api/renewals")
                        .header("Authorization", "Bearer " + customerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("customerPolicyId", customerPolicyId, "remarks", "Renewing for next term"))))
                .andExpect(status().isCreated())
                .andReturn();
        int renewalId = readDataNode(renewalReqResult).get("renewalId").asInt();

        mockMvc.perform(patch("/api/renewals/" + renewalId + "/decision")
                        .header("Authorization", "Bearer " + providerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("decision", "APPROVED", "remarks", "Renewal approved"))))
                .andExpect(status().isOk());

        // WORKFLOW H: Internal Notifications Retrieved & Marked Read
        MvcResult customerNotifs = mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + customerJwt))
                .andExpect(status().isOk())
                .andReturn();
        assertTrue(readDataNode(customerNotifs).size() >= 3);

        mockMvc.perform(patch("/api/notifications/read-all")
                        .header("Authorization", "Bearer " + customerJwt))
                .andExpect(status().isOk());

        // WORKFLOW I: Admin Views Dashboard Statistics & Audit Logs
        MvcResult dashboardResult = mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode stats = readDataNode(dashboardResult);
        assertTrue(stats.get("activePolicies").asLong() >= 2);
        assertTrue(stats.get("purchasedPolicies").asLong() >= 1);
        assertTrue(stats.get("totalClaims").asLong() >= 1);

        MvcResult activitiesResult = mockMvc.perform(get("/api/admin/activities")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andReturn();
        assertTrue(readDataNode(activitiesResult).size() >= 3);
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return readDataNode(result).get("token").asText();
    }

    private int createLifePolicy(String providerJwt, String code, String name,
                                 BigDecimal coverage, BigDecimal premium) throws Exception {
        Map<String, Object> policyReq = new LinkedHashMap<>();
        policyReq.put("productCode", code);
        policyReq.put("policyName", name);
        policyReq.put("coverageAmount", coverage);
        policyReq.put("minSumInsured", new BigDecimal("500000.00"));
        policyReq.put("maxSumInsured", new BigDecimal("20000000.00"));
        policyReq.put("premiumAmount", premium);
        policyReq.put("premiumPaymentFrequency", "YEARLY");
        policyReq.put("durationMonths", 240);
        policyReq.put("minAge", 18);
        policyReq.put("maxAge", 60);
        policyReq.put("description", "Comprehensive Life Insurance protection");
        policyReq.put("eligibilityCriteria", "Indian resident aged 18 to 60");
        policyReq.put("keyBenefits", "Death benefit, terminal illness cover, tax benefits");
        policyReq.put("coverageDetails", "100% sum assured payout");
        policyReq.put("exclusions", "Suicide within first 12 months");
        policyReq.put("termsConditions", "Standard IRDAI Life Insurance terms apply");

        MvcResult result = mockMvc.perform(post("/api/policies")
                        .header("Authorization", "Bearer " + providerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(policyReq)))
                .andExpect(status().isCreated())
                .andReturn();
        return readDataNode(result).get("policyId").asInt();
    }

    private JsonNode readDataNode(MvcResult result) throws Exception {
        String json = result.getResponse().getContentAsString();
        return objectMapper.readTree(json).get("data");
    }
}
