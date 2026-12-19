package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.Recommendation;
import java.util.List;

public interface RecommendationDAO extends BaseDAO<Recommendation, Integer> {
    List<Recommendation> findByCustomerId(Integer customerId);
}
