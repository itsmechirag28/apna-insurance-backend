package com.apnainsurance.dao.implementation;

import com.apnainsurance.dao.interfaces.DocumentDAO;
import com.apnainsurance.entity.ApplicationDocument;
import com.apnainsurance.entity.ClaimDocument;
import com.apnainsurance.entity.Document;
import com.apnainsurance.enums.DocumentCategory;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class DocumentDAOImpl implements DocumentDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final String METADATA_COLUMNS = """
            d.document_id, d.user_id, d.provider_id, d.document_category,
            d.file_name, d.file_type, d.file_size, d.uploaded_at
            """;

    private final RowMapper<Document> metadataRowMapper = (rs, rowNum) -> {
        Document doc = new Document();
        doc.setDocumentId(rs.getInt("document_id"));
        doc.setUserId(rs.getInt("user_id"));
        doc.setProviderId(rs.getObject("provider_id", Integer.class));
        doc.setDocumentCategory(DocumentCategory.valueOf(rs.getString("document_category")));
        doc.setFileName(rs.getString("file_name"));
        doc.setFileType(rs.getString("file_type"));
        doc.setFileSize(rs.getLong("file_size"));
        Timestamp uploadedAt = rs.getTimestamp("uploaded_at");
        if (uploadedAt != null) {
            doc.setUploadedAt(uploadedAt.toLocalDateTime());
        }
        return doc;
    };

    private final RowMapper<Document> fullDocumentRowMapper = (rs, rowNum) -> {
        Document doc = metadataRowMapper.mapRow(rs, rowNum);
        if (doc != null) {
            doc.setFileData(rs.getBytes("file_data"));
        }
        return doc;
    };

    public DocumentDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Document save(Document document) {
        String sql = """
                INSERT INTO documents (
                    user_id, provider_id, document_category, file_name, file_type, file_size, file_data
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"document_id"});
            ps.setInt(1, document.getUserId());
            if (document.getProviderId() != null) {
                ps.setInt(2, document.getProviderId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, (document.getDocumentCategory() != null
                    ? document.getDocumentCategory() : DocumentCategory.OTHER).name());
            ps.setString(4, document.getFileName());
            ps.setString(5, document.getFileType());
            ps.setLong(6, document.getFileSize());
            ps.setBytes(7, document.getFileData());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            document.setDocumentId(keyHolder.getKey().intValue());
        }
        return findById(document.getDocumentId()).orElse(document);
    }

    @Override
    public Optional<Document> findById(Integer documentId) {
        String sql = "SELECT " + METADATA_COLUMNS + " FROM documents d WHERE d.document_id = ?";
        List<Document> results = jdbcTemplate.query(sql, metadataRowMapper, documentId);
        return results.stream().findFirst();
    }

    @Override
    public Optional<Document> findByIdWithData(Integer documentId) {
        String sql = "SELECT " + METADATA_COLUMNS + ", d.file_data FROM documents d WHERE d.document_id = ?";
        List<Document> results = jdbcTemplate.query(sql, fullDocumentRowMapper, documentId);
        return results.stream().findFirst();
    }

    @Override
    public List<Document> findAll() {
        String sql = "SELECT " + METADATA_COLUMNS + " FROM documents d ORDER BY d.uploaded_at DESC";
        return jdbcTemplate.query(sql, metadataRowMapper);
    }

    @Override
    public boolean update(Document document) {
        String sql = """
                UPDATE documents
                SET document_category = ?, file_name = ?, file_type = ?, file_size = ?, file_data = ?
                WHERE document_id = ?
                """;
        return jdbcTemplate.update(sql,
                document.getDocumentCategory().name(),
                document.getFileName(),
                document.getFileType(),
                document.getFileSize(),
                document.getFileData(),
                document.getDocumentId()) > 0;
    }

    @Override
    public boolean deleteById(Integer documentId) {
        String sql = "DELETE FROM documents WHERE document_id = ?";
        return jdbcTemplate.update(sql, documentId) > 0;
    }

    @Override
    public List<Document> findMetadataByUserId(Integer userId) {
        String sql = "SELECT " + METADATA_COLUMNS + " FROM documents d WHERE d.user_id = ? ORDER BY d.uploaded_at DESC";
        return jdbcTemplate.query(sql, metadataRowMapper, userId);
    }

    @Override
    public List<Document> findMetadataByProviderId(Integer providerId) {
        String sql = "SELECT " + METADATA_COLUMNS + " FROM documents d WHERE d.provider_id = ? ORDER BY d.uploaded_at DESC";
        return jdbcTemplate.query(sql, metadataRowMapper, providerId);
    }

    @Override
    public List<Document> findMetadataByClaimId(Integer claimId) {
        String sql = "SELECT " + METADATA_COLUMNS + """
                FROM documents d
                JOIN claim_documents cd ON d.document_id = cd.document_id
                WHERE cd.claim_id = ?
                ORDER BY d.uploaded_at DESC
                """;
        return jdbcTemplate.query(sql, metadataRowMapper, claimId);
    }

    @Override
    public List<Document> findMetadataByApplicationId(Integer applicationId) {
        String sql = "SELECT " + METADATA_COLUMNS + """
                FROM documents d
                JOIN application_documents ad ON d.document_id = ad.document_id
                WHERE ad.application_id = ?
                ORDER BY d.uploaded_at DESC
                """;
        return jdbcTemplate.query(sql, metadataRowMapper, applicationId);
    }

    @Override
    public ClaimDocument linkDocumentToClaim(Integer claimId, Integer documentId, String documentLabel) {
        String sql = "INSERT INTO claim_documents (claim_id, document_id, document_label) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"claim_document_id"});
            ps.setInt(1, claimId);
            ps.setInt(2, documentId);
            ps.setString(3, documentLabel);
            return ps;
        }, keyHolder);

        ClaimDocument link = new ClaimDocument();
        if (keyHolder.getKey() != null) {
            link.setClaimDocumentId(keyHolder.getKey().intValue());
        }
        link.setClaimId(claimId);
        link.setDocumentId(documentId);
        link.setDocumentLabel(documentLabel);
        return link;
    }

    @Override
    public ApplicationDocument linkDocumentToApplication(Integer applicationId, Integer documentId, String documentLabel) {
        String sql = "INSERT INTO application_documents (application_id, document_id, document_label) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"application_document_id"});
            ps.setInt(1, applicationId);
            ps.setInt(2, documentId);
            ps.setString(3, documentLabel);
            return ps;
        }, keyHolder);

        ApplicationDocument link = new ApplicationDocument();
        if (keyHolder.getKey() != null) {
            link.setApplicationDocumentId(keyHolder.getKey().intValue());
        }
        link.setApplicationId(applicationId);
        link.setDocumentId(documentId);
        link.setDocumentLabel(documentLabel);
        return link;
    }
}
