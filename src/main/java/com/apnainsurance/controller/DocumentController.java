package com.apnainsurance.controller;

import com.apnainsurance.bo.interfaces.DocumentBO;
import com.apnainsurance.dto.response.ApiResponseDTO;
import com.apnainsurance.dto.response.DocumentResponseDTO;
import com.apnainsurance.entity.Document;
import com.apnainsurance.enums.DocumentCategory;
import com.apnainsurance.exception.BusinessValidationException;
import com.apnainsurance.mapper.DocumentMapper;
import com.apnainsurance.security.UserPrincipal;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentBO documentBO;
    private final DocumentMapper documentMapper;

    public DocumentController(DocumentBO documentBO, DocumentMapper documentMapper) {
        this.documentBO = documentBO;
        this.documentMapper = documentMapper;
    }

    @PostMapping(value = "/provider", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ApiResponseDTO<DocumentResponseDTO>> uploadProviderDoc(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "category", defaultValue = "PROVIDER_LICENSE") DocumentCategory category) {
        Document saved = documentBO.uploadProviderDocument(principal.getUserId(), category,
                file.getOriginalFilename(), file.getContentType(), extractBytes(file));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.ok("Provider document stored in PostgreSQL", documentMapper.toResponseDTO(saved)));
    }

    @PostMapping(value = "/claim/{claimId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<DocumentResponseDTO>> uploadClaimDoc(
            @PathVariable Integer claimId,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "label", required = false) String label) {
        Document saved = documentBO.uploadAndLinkClaimDocument(principal.getUserId(), claimId, label,
                file.getOriginalFilename(), file.getContentType(), extractBytes(file));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.ok("Claim document uploaded", documentMapper.toResponseDTO(saved)));
    }

    @PostMapping(value = "/application/{applicationId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponseDTO<DocumentResponseDTO>> uploadApplicationDoc(
            @PathVariable Integer applicationId,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "label", required = false) String label) {
        Document saved = documentBO.uploadAndLinkApplicationDocument(principal.getUserId(), applicationId, label,
                file.getOriginalFilename(), file.getContentType(), extractBytes(file));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.ok("Application document uploaded", documentMapper.toResponseDTO(saved)));
    }

    @GetMapping("/provider/{providerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROVIDER')")
    public ResponseEntity<ApiResponseDTO<List<DocumentResponseDTO>>> getProviderDocs(@PathVariable Integer providerId) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Provider documents fetched",
                documentMapper.toResponseDTOList(documentBO.getProviderDocumentMetadata(providerId))));
    }

    @GetMapping("/claim/{claimId}")
    public ResponseEntity<ApiResponseDTO<List<DocumentResponseDTO>>> getClaimDocs(@PathVariable Integer claimId) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Claim documents fetched",
                documentMapper.toResponseDTOList(documentBO.getClaimDocumentMetadata(claimId))));
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<ApiResponseDTO<List<DocumentResponseDTO>>> getApplicationDocs(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Application documents fetched",
                documentMapper.toResponseDTOList(documentBO.getApplicationDocumentMetadata(applicationId))));
    }

    @GetMapping("/{documentId}/download")
    public ResponseEntity<byte[]> download(@PathVariable Integer documentId) {
        Document doc = documentBO.downloadDocument(documentId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(doc.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="" + doc.getFileName() + """)
                .contentLength(doc.getFileSize())
                .body(doc.getFileData());
    }

    private byte[] extractBytes(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessValidationException("Uploaded file must not be empty");
        }
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new BusinessValidationException("Failed to read file: " + ex.getMessage());
        }
    }
}
