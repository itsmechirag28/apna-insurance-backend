package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.ClaimStatusHistory;
import java.util.List;

public interface ClaimStatusHistoryDAO extends BaseDAO<ClaimStatusHistory, Integer> {
    List<ClaimStatusHistory> findByClaimId(Integer claimId);
}
