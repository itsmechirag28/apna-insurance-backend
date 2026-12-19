package com.apnainsurance.mapper;

import com.apnainsurance.dto.response.DocumentResponseDTO;
import com.apnainsurance.entity.Document;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class DocumentMapper {

    public DocumentResponseDTO toResponseDTO(Document doc) {
        if (doc == null) {
            return null;
        }
        return new DocumentResponseDTO(
                doc.getDocumentId(),
                doc.getUserId(),
                doc.getProviderId(),
                doc.getDocumentCategory(),
                doc.getFileName(),
                doc.getFileType(),
                doc.getFileSize(),
                doc.getUploadedAt()
        );
    }

    public List<DocumentResponseDTO> toResponseDTOList(List<Document> docs) {
        if (docs == null || docs.isEmpty()) {
            return Collections.emptyList();
        }
        return docs.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }
}
