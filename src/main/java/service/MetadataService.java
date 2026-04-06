package com.compliance.service;

import com.compliance.model.ParsedQuery;
import com.compliance.model.TableMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;

@Service
public class MetadataService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public ParsedQuery enrichWithMetadata(ParsedQuery parsedQuery) {
        if (parsedQuery.getTableName() == null) {
            System.out.println("[METADATA] Pas de nom de table trouvé, impossible d'enrichir");
            return parsedQuery;
        }

        String owner = parsedQuery.getTableOwner() != null ?
                parsedQuery.getTableOwner() : "COMPLIANCE";
        String tableName = parsedQuery.getTableName().toUpperCase();

        System.out.println("[METADATA] Recherche des métadonnées pour " + owner + "." + tableName);

        try {
            TableMetadata metadata = new TableMetadata();
            metadata.setOwner(owner);
            metadata.setTableName(tableName);

            String sql = """
                SELECT 
                    (SELECT COUNT(*) FROM USER_TAB_COLUMNS 
                     WHERE TABLE_NAME = ?) as column_count,
                    
                    (SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END 
                     FROM USER_TAB_COLUMNS 
                     WHERE TABLE_NAME = ? 
                       AND DATA_TYPE IN ('CLOB', 'BLOB', 'NCLOB', 'LONG')) as has_lob,
                    
                    t.AVG_ROW_LEN as row_size_bytes,
                    
                    (SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END 
                     FROM USER_TAB_COLUMNS 
                     WHERE TABLE_NAME = ? 
                       AND DATA_TYPE IN ('VARCHAR2', 'VARCHAR', 'CHAR') 
                       AND DATA_LENGTH > 4000) as has_large_varchar,
                    
                    t.NUM_ROWS as num_rows,
                    t.LAST_ANALYZED as last_analyzed,
                    
                    (SELECT COUNT(*) FROM USER_INDEXES 
                     WHERE TABLE_NAME = ?) as index_count
                    
                FROM USER_TABLES t
                WHERE t.TABLE_NAME = ?
                """;

            jdbcTemplate.query(sql, rs -> {
                        if (rs.next()) {
                            metadata.setColumnCount(rs.getInt("column_count"));
                            System.out.println("[METADATA] Colonnes : " + metadata.getColumnCount());

                            metadata.setHasLob(rs.getInt("has_lob") == 1);
                            System.out.println("[METADATA] Présence LOB : " + metadata.isHasLob());

                            int rowSizeBytes = rs.getInt("row_size_bytes");
                            metadata.setAvgRowSizeBytes(rowSizeBytes);
                            System.out.println("[METADATA] Taille ligne : " + rowSizeBytes + " bytes");

                            metadata.setHasLargeVarchar(rs.getInt("has_large_varchar") == 1);
                            System.out.println("[METADATA] VARCHAR > 4000 : " + metadata.isHasLargeVarchar());

                            metadata.setNumRows(rs.getLong("num_rows"));
                            System.out.println("[METADATA] Nombre de lignes : " + metadata.getNumRows());

                            Timestamp lastAnalyzed = rs.getTimestamp("last_analyzed");
                            if (lastAnalyzed != null) {
                                metadata.setLastAnalyzed(lastAnalyzed.toLocalDateTime());
                            }

                            metadata.setIndexCount(rs.getLong("index_count"));
                            metadata.setHasIndex(metadata.getIndexCount() > 0);

                            boolean isLargeTable = (metadata.getNumRows() > 1_000_000) || (rowSizeBytes > 2000);
                            metadata.setIsLargeTable(isLargeTable);
                            System.out.println("[METADATA] Large table : " + isLargeTable);

                            parsedQuery.setTableMetadata(metadata);

                            parsedQuery.setColumnCount(metadata.getColumnCount());
                            parsedQuery.setHasLob(metadata.isHasLob());
                            parsedQuery.setAvgRowSizeBytes(metadata.getAvgRowSizeBytes());
                            parsedQuery.setHasLargeVarchar(metadata.isHasLargeVarchar());
                            parsedQuery.setNumRows(metadata.getNumRows());
                            parsedQuery.setIsLargeTable(metadata.isLargeTable());
                        } else {
                            System.out.println("[METADATA] Table non trouvée : " + tableName);
                        }
                    },
                    tableName,  // pour column_count
                    tableName,  // pour has_lob
                    tableName,  // pour has_large_varchar
                    tableName,  // pour index_count
                    tableName); // pour WHERE final

        } catch (Exception e) {
            System.err.println("[METADATA] Erreur : " + e.getMessage());
            e.printStackTrace();
        }

        return parsedQuery;
    }
}