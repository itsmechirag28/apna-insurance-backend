package com.apnainsurance.entity;

import java.util.Objects;

public class ClaimDocument {

    private Integer claimDocumentId;
    private Integer claimId;
    private Integer documentId;
    private String documentLabel;
    private Document document;

    public ClaimDocument() {
    }

    public ClaimDocument(Integer claimDocumentId, Integer claimId, Integer documentId, String documentLabel) {
        this.claimDocumentId = claimDocumentId;
        this.claimId = claimId;
        this.documentId = documentId;
        this.documentLabel = documentLabel;
    }

    public Integer getClaimDocumentId() { return claimDocumentId; }
    public void setClaimDocumentId(Integer claimDocumentId) { this.claimDocumentId = claimDocumentId; }
    public Integer getClaimId() { return claimId; }
    public void setClaimId(Integer claimId) { this.claimId = claimId; }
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
        if (!(o instanceof ClaimDocument that)) return false;
        return Objects.equals(claimDocumentId, that.claimDocumentId);
    }

    @Override
    public int hashCode() { return Objects.hash(claimDocumentId); }
}
