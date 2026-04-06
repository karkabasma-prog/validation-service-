package com.compliance.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "table_metadata")
public class TableMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner")
    private String owner;

    @Column(name = "table_name", nullable = false)
    private String tableName;

    @Column(name = "column_count")
    private int columnCount;

    @Column(name = "has_lob")
    private boolean hasLob;

    @Column(name = "avg_row_size_bytes")
    private int avgRowSizeBytes;

    @Column(name = "has_large_varchar")
    private boolean hasLargeVarchar;

    @Column(name = "num_rows")
    private long numRows;

    @Column(name = "is_large_table")
    private boolean isLargeTable;

    @Column(name = "last_analyzed")
    private LocalDateTime lastAnalyzed;

    @Column(name = "index_count")
    private long indexCount;

    @Column(name = "has_index")
    private boolean hasIndex;

    public TableMetadata() {}

    // Getters et Setters
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public int getColumnCount() { return columnCount; }
    public void setColumnCount(int columnCount) { this.columnCount = columnCount; }

    public boolean isHasLob() { return hasLob; }
    public void setHasLob(boolean hasLob) { this.hasLob = hasLob; }

    public int getAvgRowSizeBytes() { return avgRowSizeBytes; }
    public void setAvgRowSizeBytes(int avgRowSizeBytes) { this.avgRowSizeBytes = avgRowSizeBytes; }

    public boolean isHasLargeVarchar() { return hasLargeVarchar; }
    public void setHasLargeVarchar(boolean hasLargeVarchar) { this.hasLargeVarchar = hasLargeVarchar; }

    public long getNumRows() { return numRows; }
    public void setNumRows(long numRows) { this.numRows = numRows; }

    public boolean isLargeTable() { return isLargeTable; }
    public void setIsLargeTable(boolean isLargeTable) { this.isLargeTable = isLargeTable; }

    public LocalDateTime getLastAnalyzed() { return lastAnalyzed; }
    public void setLastAnalyzed(LocalDateTime lastAnalyzed) { this.lastAnalyzed = lastAnalyzed; }

    public long getIndexCount() { return indexCount; }
    public void setIndexCount(long indexCount) { this.indexCount = indexCount; }

    public boolean isHasIndex() { return hasIndex; }
    public void setHasIndex(boolean hasIndex) { this.hasIndex = hasIndex; }
}