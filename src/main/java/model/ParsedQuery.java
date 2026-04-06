package com.compliance.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "parsed_queries")
public class ParsedQuery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Champs de base
    @Column(name = "original_sql", columnDefinition = "TEXT")
    private String originalSql;

    @Column(name = "has_select_star")
    private boolean hasSelectStar;

    @Column(name = "table_owner")
    private String tableOwner;

    @Column(name = "table_name")
    private String tableName;

    @ElementCollection
    @CollectionTable(name = "parsed_query_literals", joinColumns = @JoinColumn(name = "parsed_query_id"))
    @Column(name = "literal")
    private List<String> literals;

    // Métadonnées Oracle
    private Integer columnCount;
    private Boolean hasLob;
    private Integer avgRowSizeBytes;
    private Integer avgRowSizeBits;
    private Boolean hasLargeVarchar;
    private Long numRows;
    private Boolean isLargeTable;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "table_metadata_id")
    private TableMetadata tableMetadata;

    // Hints
    private boolean hasHints;
    private boolean hasFullHint;
    private boolean hasIndexHint;
    private boolean hasParallelHint;
    private int parallelDegree;
    private boolean hasAppendHint;
    private boolean hasUseNlHint;
    private boolean hasUseHashHint;
    private boolean hasLeadingHint;

    @ElementCollection
    @CollectionTable(name = "parsed_query_hints_list", joinColumns = @JoinColumn(name = "parsed_query_id"))
    @Column(name = "hint")
    private List<String> hintsList;

    @ElementCollection
    @CollectionTable(name = "parsed_query_hint_types", joinColumns = @JoinColumn(name = "parsed_query_id"))
    @Column(name = "hint_type")
    private List<String> hintTypes;

    // Injection SQL
    private boolean hasSqlInjectionPattern;

    @Column(name = "injection_pattern_detected")
    private String injectionPatternDetected;

    // DCL
    private boolean hasDclCommand;

    @Column(name = "dcl_command_detected")
    private String dclCommandDetected;

    public ParsedQuery() {
        this.hintsList = new ArrayList<>();
        this.hintTypes = new ArrayList<>();
        this.literals = new ArrayList<>();
    }

    // Getters et Setters (gardez ceux que vous avez déjà)
    // Ajoutez l'id
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    // ... tous vos autres getters/setters existants ...
    public String getOriginalSql() { return originalSql; }
    public void setOriginalSql(String originalSql) { this.originalSql = originalSql; }

    public boolean isHasSelectStar() { return hasSelectStar; }
    public void setHasSelectStar(boolean hasSelectStar) { this.hasSelectStar = hasSelectStar; }

    public String getTableOwner() { return tableOwner; }
    public void setTableOwner(String tableOwner) { this.tableOwner = tableOwner; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public List<String> getLiterals() { return literals; }
    public void setLiterals(List<String> literals) { this.literals = literals; }

    public Integer getColumnCount() { return columnCount; }
    public void setColumnCount(Integer columnCount) { this.columnCount = columnCount; }

    public Boolean getHasLob() { return hasLob; }
    public void setHasLob(Boolean hasLob) { this.hasLob = hasLob; }

    public Integer getAvgRowSizeBytes() { return avgRowSizeBytes; }
    public void setAvgRowSizeBytes(Integer avgRowSizeBytes) {
        this.avgRowSizeBytes = avgRowSizeBytes;
        if (avgRowSizeBytes != null) {
            this.avgRowSizeBits = avgRowSizeBytes * 8;
        }
    }

    public Integer getAvgRowSizeBits() { return avgRowSizeBits; }

    public Boolean getHasLargeVarchar() { return hasLargeVarchar; }
    public void setHasLargeVarchar(Boolean hasLargeVarchar) { this.hasLargeVarchar = hasLargeVarchar; }

    public Long getNumRows() { return numRows; }
    public void setNumRows(Long numRows) { this.numRows = numRows; }

    public Boolean getIsLargeTable() { return isLargeTable; }
    public void setIsLargeTable(Boolean isLargeTable) { this.isLargeTable = isLargeTable; }

    public TableMetadata getTableMetadata() { return tableMetadata; }
    public void setTableMetadata(TableMetadata tableMetadata) { this.tableMetadata = tableMetadata; }

    public boolean isHasHints() { return hasHints; }
    public void setHasHints(boolean hasHints) { this.hasHints = hasHints; }

    public boolean isHasFullHint() { return hasFullHint; }
    public void setHasFullHint(boolean hasFullHint) { this.hasFullHint = hasFullHint; }

    public boolean isHasIndexHint() { return hasIndexHint; }
    public void setHasIndexHint(boolean hasIndexHint) { this.hasIndexHint = hasIndexHint; }

    public boolean isHasParallelHint() { return hasParallelHint; }
    public void setHasParallelHint(boolean hasParallelHint) { this.hasParallelHint = hasParallelHint; }

    public int getParallelDegree() { return parallelDegree; }
    public void setParallelDegree(int parallelDegree) { this.parallelDegree = parallelDegree; }

    public boolean isHasAppendHint() { return hasAppendHint; }
    public void setHasAppendHint(boolean hasAppendHint) { this.hasAppendHint = hasAppendHint; }

    public boolean isHasUseNlHint() { return hasUseNlHint; }
    public void setHasUseNlHint(boolean hasUseNlHint) { this.hasUseNlHint = hasUseNlHint; }

    public boolean isHasUseHashHint() { return hasUseHashHint; }
    public void setHasUseHashHint(boolean hasUseHashHint) { this.hasUseHashHint = hasUseHashHint; }

    public boolean isHasLeadingHint() { return hasLeadingHint; }
    public void setHasLeadingHint(boolean hasLeadingHint) { this.hasLeadingHint = hasLeadingHint; }

    public List<String> getHintsList() { return hintsList; }
    public void setHintsList(List<String> hintsList) { this.hintsList = hintsList; }
    public void addHint(String hint) { this.hintsList.add(hint); }

    public List<String> getHintTypes() { return hintTypes; }
    public void setHintTypes(List<String> hintTypes) { this.hintTypes = hintTypes; }
    public void addHintType(String type) { this.hintTypes.add(type); }

    public boolean isHasSqlInjectionPattern() { return hasSqlInjectionPattern; }
    public void setHasSqlInjectionPattern(boolean hasSqlInjectionPattern) {
        this.hasSqlInjectionPattern = hasSqlInjectionPattern;
    }

    public String getInjectionPatternDetected() { return injectionPatternDetected; }
    public void setInjectionPatternDetected(String injectionPatternDetected) {
        this.injectionPatternDetected = injectionPatternDetected;
    }

    public boolean isHasDclCommand() { return hasDclCommand; }
    public void setHasDclCommand(boolean hasDclCommand) { this.hasDclCommand = hasDclCommand; }

    public String getDclCommandDetected() { return dclCommandDetected; }
    public void setDclCommandDetected(String dclCommandDetected) {
        this.dclCommandDetected = dclCommandDetected;
    }

    @Override
    public String toString() {
        return "ParsedQuery{" +
                "originalSql='" + originalSql + '\'' +
                ", hasSelectStar=" + hasSelectStar +
                ", tableOwner='" + tableOwner + '\'' +
                ", tableName='" + tableName + '\'' +
                ", columnCount=" + columnCount +
                ", hasLob=" + hasLob +
                ", avgRowSizeBytes=" + avgRowSizeBytes +
                ", numRows=" + numRows +
                ", isLargeTable=" + isLargeTable +
                ", hasHints=" + hasHints +
                ", parallelDegree=" + parallelDegree +
                '}';
    }
}