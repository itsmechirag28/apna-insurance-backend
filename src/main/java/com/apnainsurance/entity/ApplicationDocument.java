package com.apnainsurance.entity;

import java.util.Objects;

public class ApplicationDocument {

    private Integer applicationDocumentId;
    private Integer applicationId;
    private Integer documentId;
    private String documentLabel;
    private Document document;

    public ApplicationDocument() {
    }

    public ApplicationDocument(Integer applicationDocumentId, Integer applicationId,
                               Integer documentId, String documentLabel) {
        this.applicationDocumentId = applicationDocumentId;
        this.applicationId = applicationId;
        this.documentId = documentId;
        this.documentLabel = documentLabel;
    }

    public Integer getApplicationDocumentId() { return applicationDocumentId; }
    public void setApplicationDocumentId(Integer applicationDocumentId) { this.applicationDocumentId = applicationDocumentId; }
    public Integer getApplicationId() { return applicationId; }
    public void setApplicationId(Integer applicationId) { this.applicationId = applicationId; }
    public Integer getDocumentId() { return documentId; }
    public void setDocumentId(Integer documentId) { this.documentId = documentId; }
    public String getDocumentLabel() { return documentLabel; }
    public void setDocumentLabel(String documentLabel) { this.documentLabel = documentLabel; }
    public Document getDocument() { return document; }
    public void setDocument(Document document) {
        this.document = document;
        if (document != null && document.getDocumentId() != null) {
            this.documentId = document.getDocumentId();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ApplicationDocument that)) return false;
        return Objects.equals(applicationDocumentId, that.applicationDocumentId);
    }

    @Override
    public int hashCode() { return Objects.hash(applicationDocumentId); }
}
