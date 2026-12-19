package com.apnainsurance.dto.response;

import com.apnainsurance.enums.DocumentCategory;
import java.time.LocalDateTime;

public class DocumentResponseDTO {

    private Integer documentId;
    private Integer userId;
    private Integer providerId;
    private DocumentCategory documentCategory;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private LocalDateTime uploadedAt;

    public DocumentResponseDTO() {
    }

    public DocumentResponseDTO(Integer documentId, Integer userId, Integer providerId,
                               DocumentCategory documentCategory, String fileName,
                               String fileType, Long fileSize, LocalDateTime uploadedAt) {
        this.documentId = documentId;
        this.userId = userId;
        this.providerId = providerId;
        this.documentCategory = documentCategory;
        this.fileName = fileName;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.uploadedAt = uploadedAt;
    }

    public Integer getDocumentId() { return documentId; }
    public void setDocumentId(Integer documentId) { this.documentId = documentId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getProviderId() { return providerId; }
    public void setProviderId(Integer providerId) { this.providerId = providerId; }
    public DocumentCategory getDocumentCategory() { return documentCategory; }
    public void setDocumentCategory(DocumentCategory documentCategory) { this.documentCategory = documentCategory; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}
