package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.PolicyComparisonBO;
import com.apnainsurance.dao.interfaces.PolicyDAO;
import com.apnainsurance.entity.Policy;
import com.apnainsurance.enums.PolicyStatus;
import com.apnainsurance.exception.BusinessValidationException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class PolicyComparisonBOImpl implements PolicyComparisonBO {

    private static final int MIN_COMPARE_POLICIES = 2;
    private static final int MAX_COMPARE_POLICIES = 4;

    private final PolicyDAO policyDAO;

    public PolicyComparisonBOImpl(PolicyDAO policyDAO) {
        this.policyDAO = policyDAO;
    }

    @Override
    public List<Policy> comparePolicies(List<Integer> policyIds) {
        if (policyIds == null || policyIds.isEmpty()) {
            throw new BusinessValidationException("Please select between 2 and 4 Life Insurance policies to compare");
        }

        LinkedHashSet<Integer> uniqueIds = new LinkedHashSet<>(policyIds);
        if (uniqueIds.size() < MIN_COMPARE_POLICIES) {
            throw new BusinessValidationException("At least 2 distinct policies must be selected for comparison");
        }
        if (uniqueIds.size() > MAX_COMPARE_POLICIES) {
            throw new BusinessValidationException("A maximum of 4 policies can be compared simultaneously");
        }

        List<Integer> idList = new ArrayList<>(uniqueIds);
        List<Policy> activePolicies = policyDAO.findActivePoliciesByIds(idList);

        if (activePolicies.size() != idList.size()) {
            throw new BusinessValidationException(
                    "One or more selected policies are invalid, inactive, or unavailable for comparison"
            );
        }

        for (Policy policy : activePolicies) {
            if (policy.getCategoryId() != 1 || policy.getStatus() != PolicyStatus.ACTIVE) {
                throw new BusinessValidationException("Only active Life Insurance policies can be compared");
            }
        }

        Map<Integer, Policy> policyById = activePolicies.stream()
                .collect(Collectors.toMap(Policy::getPolicyId, Function.identity()));

        List<Policy> orderedComparison = new ArrayList<>();
        for (Integer id : idList) {
            orderedComparison.add(policyById.get(id));
        }
        return orderedComparison;
    }
}
