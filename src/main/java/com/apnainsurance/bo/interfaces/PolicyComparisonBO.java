package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.Policy;
import java.util.List;
public interface PolicyComparisonBO {
    List<Policy> comparePolicies(List<Integer> policyIds);
}
