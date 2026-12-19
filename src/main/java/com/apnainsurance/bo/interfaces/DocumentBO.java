package com.apnainsurance.bo.interfaces;
import com.apnainsurance.entity.Document;
import com.apnainsurance.enums.DocumentCategory;
import java.util.List;
public interface DocumentBO {
    Document uploadProviderDocument(Integer providerUserId, DocumentCategory category, String fileName, String fileType, byte[] fileData);
    Document uploadAndLinkClaimDocument(Integer customerUserId, Integer claimId, String documentLabel, String fileName, String fileType, byte[] fileData);
    Document uploadAndLinkApplicationDocument(Integer customerUserId, Integer applicationId, String documentLabel, String fileName, String fileType, byte[] fileData);
    Document downloadDocument(Integer documentId);
    List<Document> getProviderDocumentMetadata(Integer providerId);
    List<Document> getClaimDocumentMetadata(Integer claimId);
    List<Document> getApplicationDocumentMetadata(Integer applicationId);
}
