package com.apnainsurance.dao.interfaces;

import com.apnainsurance.entity.ApplicationDocument;
import com.apnainsurance.entity.ClaimDocument;
import com.apnainsurance.entity.Document;
import java.util.List;
import java.util.Optional;

public interface DocumentDAO extends BaseDAO<Document, Integer> {
    Optional<Document> findByIdWithData(Integer documentId);
    List<Document> findMetadataByUserId(Integer userId);
    List<Document> findMetadataByProviderId(Integer providerId);
    List<Document> findMetadataByClaimId(Integer claimId);
    List<Document> findMetadataByApplicationId(Integer applicationId);
    ClaimDocument linkDocumentToClaim(Integer claimId, Integer documentId, String documentLabel);
    ApplicationDocument linkDocumentToApplication(Integer applicationId, Integer documentId, String documentLabel);
}
