package com.compliance.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "compliance_results")
public class ComplianceResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false, unique = true)
    private String requestId;

    @Column(name = "timestamp", nullable = false)
    private String timestamp;

    @Column(name = "decision", nullable = false)
    private String decision;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "compliance_result_id")
    private List<Violation> violations;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "parsed_query_id")
    private ParsedQuery parsedQuery;

    // Constructeurs
    public ComplianceResult() {}

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public List<Violation> getViolations() { return violations; }
    public void setViolations(List<Violation> violations) { this.violations = violations; }

    public ParsedQuery getParsedQuery() { return parsedQuery; }
    public void setParsedQuery(ParsedQuery parsedQuery) { this.parsedQuery = parsedQuery; }
}