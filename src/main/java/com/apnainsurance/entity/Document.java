package com.apnainsurance.entity;

import com.apnainsurance.enums.DocumentCategory;
import java.time.LocalDateTime;
import java.util.Objects;

public class Document {

    private Integer documentId;
    private Integer userId;
    private Integer providerId;
    private DocumentCategory documentCategory;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private byte[] fileData;
    private LocalDateTime uploadedAt;

    public Document() {
    }

    public Document(Integer documentId, Integer userId, Integer providerId,
                    DocumentCategory documentCategory, String fileName, String fileType,
                    Long fileSize, byte[] fileData, LocalDateTime uploadedAt) {
        this.documentId = documentId;
        this.userId = userId;
        this.providerId = providerId;
        this.documentCategory = documentCategory;
        this.fileName = fileName;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.fileData = fileData;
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
    public byte[] getFileData() { return fileData; }
    public void setFileData(byte[] fileData) { this.fileData = fileData; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Document document)) return false;
        return Objects.equals(documentId, document.documentId);
    }

    @Override
    public int hashCode() { return Objects.hash(documentId); }

    @Override
    public String toString() {
        return "Document{documentId=" + documentId + ", userId=" + userId + ", providerId=" + providerId + ", documentCategory=" + documentCategory + ", fileName='" + fileName + "', fileSize=" + fileSize + ", binaryLoaded=" + (fileData != null) + '}';
    }
}
