package com.apnainsurance.bo.implementation;

import com.apnainsurance.bo.interfaces.DocumentBO;
import com.apnainsurance.dao.interfaces.ClaimDAO;
import com.apnainsurance.dao.interfaces.DocumentDAO;
import com.apnainsurance.dao.interfaces.PolicyApplicationDAO;
import com.apnainsurance.dao.interfaces.ProviderDAO;
import com.apnainsurance.dao.interfaces.UserDAO;
import com.apnainsurance.entity.Claim;
import com.apnainsurance.entity.Document;
import com.apnainsurance.entity.PolicyApplication;
import com.apnainsurance.entity.Provider;
import com.apnainsurance.enums.DocumentCategory;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.exception.ResourceNotFoundException;
import com.apnainsurance.exception.UnauthorizedActionException;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentBOImpl implements DocumentBO {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024L * 1024L;
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/jpg",
            "image/png"
    );

    private final DocumentDAO documentDAO;
    private final UserDAO userDAO;
    private final ProviderDAO providerDAO;
    private final ClaimDAO claimDAO;
    private final PolicyApplicationDAO policyApplicationDAO;

    public DocumentBOImpl(DocumentDAO documentDAO, UserDAO userDAO, ProviderDAO providerDAO,
                          ClaimDAO claimDAO, PolicyApplicationDAO policyApplicationDAO) {
        this.documentDAO = documentDAO;
        this.userDAO = userDAO;
        this.providerDAO = providerDAO;
        this.claimDAO = claimDAO;
        this.policyApplicationDAO = policyApplicationDAO;
    }

    @Override
    @Transactional
    public Document uploadProviderDocument(Integer providerUserId, DocumentCategory category,
                                           String fileName, String fileType, byte[] fileData) {
        validateFile(fileName, fileType, fileData);
        Provider provider = providerDAO.findByUserId(providerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "userId", providerUserId));

        Document doc = new Document();
        doc.setUserId(providerUserId);
        doc.setProviderId(provider.getProviderId());
        doc.setDocumentCategory(category != null ? category : DocumentCategory.PROVIDER_LICENSE);
        doc.setFileName(fileName.trim());
        doc.setFileType(fileType.trim().toLowerCase());
        doc.setFileSize((long) fileData.length);
        doc.setFileData(fileData);

        return documentDAO.save(doc);
    }

    @Override
    @Transactional
    public Document uploadAndLinkClaimDocument(Integer customerUserId, Integer claimId,
                                               String documentLabel, String fileName,
                                               String fileType, byte[] fileData) {
        validateFile(fileName, fileType, fileData);
        userDAO.findById(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", customerUserId));

        Claim claim = claimDAO.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", "claimId", claimId));

        if (claim.getCustomerPolicy() == null
                || claim.getCustomerPolicy().getCustomer() == null
                || !claim.getCustomerPolicy().getCustomer().getUserId().equals(customerUserId)) {
            throw new UnauthorizedActionException("You can only upload documents to your own claims");
        }

        Document doc = new Document();
        doc.setUserId(customerUserId);
        doc.setProviderId(null);
        doc.setDocumentCategory(DocumentCategory.CLAIM_DOCUMENT);
        doc.setFileName(fileName.trim());
        doc.setFileType(fileType.trim().toLowerCase());
        doc.setFileSize((long) fileData.length);
        doc.setFileData(fileData);

        Document savedDoc = documentDAO.save(doc);
        documentDAO.linkDocumentToClaim(claimId, savedDoc.getDocumentId(), documentLabel);
        return savedDoc;
    }

    @Override
    @Transactional
    public Document uploadAndLinkApplicationDocument(Integer customerUserId, Integer applicationId,
                                                     String documentLabel, String fileName,
                                                     String fileType, byte[] fileData) {
        validateFile(fileName, fileType, fileData);
        userDAO.findById(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", customerUserId));

        PolicyApplication app = policyApplicationDAO.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("PolicyApplication", "applicationId", applicationId));

        Document doc = new Document();
        doc.setUserId(customerUserId);
        doc.setProviderId(null);
        doc.setDocumentCategory(DocumentCategory.APPLICATION_DOCUMENT);
        doc.setFileName(fileName.trim());
        doc.setFileType(fileType.trim().toLowerCase());
        doc.setFileSize((long) fileData.length);
        doc.setFileData(fileData);

        Document savedDoc = documentDAO.save(doc);
        documentDAO.linkDocumentToApplication(app.getApplicationId(), savedDoc.getDocumentId(), documentLabel);
        return savedDoc;
    }

    @Override
    public Document downloadDocument(Integer documentId) {
        return documentDAO.findByIdWithData(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "documentId", documentId));
    }

    @Override
    public List<Document> getProviderDocumentMetadata(Integer providerId) {
        return documentDAO.findMetadataByProviderId(providerId);
    }

    @Override
    public List<Document> getClaimDocumentMetadata(Integer claimId) {
        return documentDAO.findMetadataByClaimId(claimId);
    }

    @Override
    public List<Document> getApplicationDocumentMetadata(Integer applicationId) {
        return documentDAO.findMetadataByApplicationId(applicationId);
    }

    private void validateFile(String fileName, String fileType, byte[] fileData) {
        if (fileName == null || fileName.isBlank()) {
            throw new BusinessValidationException("File name is required");
        }
        if (fileData == null || fileData.length == 0) {
            throw new BusinessValidationException("Uploaded file cannot be empty");
        }
        if (fileData.length > MAX_FILE_SIZE_BYTES) {
            throw new BusinessValidationException("File size exceeds maximum allowed limit of 5 MB");
        }
        if (fileType == null || !ALLOWED_MIME_TYPES.contains(fileType.trim().toLowerCase())) {
            throw new BusinessValidationException("Unsupported file type. Allowed formats: PDF, JPEG, PNG");
        }
    }
}
