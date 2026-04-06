-- ============================================
-- SQL Compliance Engine - Database Schema
-- ============================================

-- Créer la base de données si elle n'existe pas
CREATE DATABASE IF NOT EXISTS platform_sql 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE platform_sql;

-- ============================================
-- Table: table_metadata
-- ============================================
CREATE TABLE IF NOT EXISTS table_metadata (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner VARCHAR(255),
    table_name VARCHAR(255) NOT NULL,
    column_count INT,
    has_lob BOOLEAN,
    avg_row_size_bytes INT,
    has_large_varchar BOOLEAN,
    num_rows BIGINT,
    is_large_table BOOLEAN,
    last_analyzed TIMESTAMP NULL,
    index_count BIGINT,
    has_index BOOLEAN,
    UNIQUE KEY uk_table_metadata (owner, table_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: parsed_queries
-- ============================================
CREATE TABLE IF NOT EXISTS parsed_queries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    original_sql LONGTEXT,
    has_select_star BOOLEAN,
    table_owner VARCHAR(255),
    table_name VARCHAR(255),
    table_metadata_id BIGINT,
    column_count INT,
    has_lob BOOLEAN,
    avg_row_size_bytes INT,
    avg_row_size_bits INT,
    has_large_varchar BOOLEAN,
    num_rows BIGINT,
    is_large_table BOOLEAN,
    has_hints BOOLEAN,
    has_full_hint BOOLEAN,
    has_index_hint BOOLEAN,
    has_parallel_hint BOOLEAN,
    parallel_degree INT,
    has_append_hint BOOLEAN,
    has_use_nl_hint BOOLEAN,
    has_use_hash_hint BOOLEAN,
    has_leading_hint BOOLEAN,
    has_sql_injection_pattern BOOLEAN,
    injection_pattern_detected VARCHAR(255),
    has_dcl_command BOOLEAN,
    dcl_command_detected VARCHAR(255),
    CONSTRAINT fk_parsed_query_metadata 
        FOREIGN KEY (table_metadata_id) 
        REFERENCES table_metadata(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: parsed_query_literals
-- ============================================
CREATE TABLE IF NOT EXISTS parsed_query_literals (
    parsed_query_id BIGINT NOT NULL,
    literal VARCHAR(255),
    CONSTRAINT fk_pql_parsed_query 
        FOREIGN KEY (parsed_query_id) 
        REFERENCES parsed_queries(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: parsed_query_hints_list
-- ============================================
CREATE TABLE IF NOT EXISTS parsed_query_hints_list (
    parsed_query_id BIGINT NOT NULL,
    hint VARCHAR(255),
    CONSTRAINT fk_pqh_parsed_query 
        FOREIGN KEY (parsed_query_id) 
        REFERENCES parsed_queries(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: parsed_query_hint_types
-- ============================================
CREATE TABLE IF NOT EXISTS parsed_query_hint_types (
    parsed_query_id BIGINT NOT NULL,
    hint_type VARCHAR(255),
    CONSTRAINT fk_pqht_parsed_query 
        FOREIGN KEY (parsed_query_id) 
        REFERENCES parsed_queries(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: violations
-- ============================================
CREATE TABLE IF NOT EXISTS violations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_id VARCHAR(255) NOT NULL,
    rule_name VARCHAR(255) NOT NULL,
    severity VARCHAR(50) NOT NULL,
    message LONGTEXT,
    suggestion LONGTEXT,
    action VARCHAR(50),
    compliance_result_id BIGINT,
    INDEX idx_violations_rule_id (rule_id),
    INDEX idx_violations_severity (severity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Table: compliance_results
-- ============================================
CREATE TABLE IF NOT EXISTS compliance_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id VARCHAR(255) NOT NULL UNIQUE,
    timestamp VARCHAR(255) NOT NULL,
    decision VARCHAR(50) NOT NULL,
    parsed_query_id BIGINT,
    CONSTRAINT fk_cr_parsed_query 
        FOREIGN KEY (parsed_query_id) 
        REFERENCES parsed_queries(id) ON DELETE SET NULL,
    INDEX idx_compliance_decision (decision),
    INDEX idx_compliance_request_id (request_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Ajouter la clé étrangère pour violations
-- ============================================
ALTER TABLE violations 
ADD CONSTRAINT fk_violations_compliance_result 
FOREIGN KEY (compliance_result_id) 
REFERENCES compliance_results(id) ON DELETE CASCADE;

-- ============================================
-- Créer les index pour les performances
-- ============================================
CREATE INDEX idx_parsed_queries_table_name ON parsed_queries(table_name);
CREATE INDEX idx_parsed_queries_has_select_star ON parsed_queries(has_select_star);
CREATE INDEX idx_parsed_queries_has_sql_injection ON parsed_queries(has_sql_injection_pattern);
CREATE INDEX idx_parsed_queries_has_dcl ON parsed_queries(has_dcl_command);
CREATE INDEX idx_table_metadata_has_lob ON table_metadata(has_lob);
CREATE INDEX idx_table_metadata_is_large_table ON table_metadata(is_large_table);

-- ============================================
-- Données de test (optionnel)
-- ============================================
-- INSERT INTO table_metadata (owner, table_name, column_count, has_lob, avg_row_size_bytes, num_rows, is_large_table)
-- VALUES ('COMPLIANCE', 'EMPLOYEES', 15, false, 256, 50000, false);
