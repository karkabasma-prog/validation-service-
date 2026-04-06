package com.compliance.service;

import com.compliance.model.ComplianceResult;
import com.compliance.model.ParsedQuery;
import com.compliance.model.TableMetadata;
import com.compliance.model.Violation;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DroolsRuleEngineService {

    @Autowired
    private KieContainer kieContainer;

    @Autowired
    private SqlParserService sqlParserService;

    public ComplianceResult analyze(String sql) {
        System.out.println("\n========================================");
        System.out.println("[DROOLS] Analyse de la requête : " + sql);

        // 1. Parser la requête
        ParsedQuery parsedQuery = sqlParserService.parse(sql);

        System.out.println("[DEBUG] hasSelectStar = " + parsedQuery.isHasSelectStar());
        System.out.println("[DEBUG] tableName = " + parsedQuery.getTableName());

        // 2. Créer des métadonnées mockées
        if (parsedQuery.isHasSelectStar() && parsedQuery.getTableName() != null) {
            System.out.println("[DROOLS] SELECT * détecté - Création de métadonnées mockées");

            TableMetadata mockMetadata = new TableMetadata();
            mockMetadata.setOwner(parsedQuery.getTableOwner());
            mockMetadata.setTableName(parsedQuery.getTableName());
            mockMetadata.setColumnCount(12);
            mockMetadata.setHasLob(true);
            mockMetadata.setAvgRowSizeBytes(500);
            mockMetadata.setNumRows(1000L);
            mockMetadata.setIsLargeTable(false);
            mockMetadata.setHasLargeVarchar(false);
            mockMetadata.setIndexCount(0L);

            parsedQuery.setTableMetadata(mockMetadata);
            parsedQuery.setColumnCount(12);
            parsedQuery.setHasLob(true);
            parsedQuery.setAvgRowSizeBytes(500);
            parsedQuery.setNumRows(1000L);
            parsedQuery.setIsLargeTable(false);
            parsedQuery.setHasLargeVarchar(false);

            System.out.println("[MOCK] Métadonnées : colonnes=12, hasLob=true, numRows=1000");
        }

        // 3. Créer une session Drools
        KieSession kieSession = kieContainer.newKieSession();

        // 4. Insérer le fait
        kieSession.insert(parsedQuery);

        // 5. Exécuter les règles
        int rulesFired = kieSession.fireAllRules();
        System.out.println("[DROOLS] Règles déclenchées : " + rulesFired);

        // 6. Récupérer les violations
        List<Violation> violations = getViolationsFromSession(kieSession);
        kieSession.dispose();

        // 7. Déterminer la décision
        String decision = getDecision(violations);
        System.out.println("[DROOLS] Décision : " + decision);
        System.out.println("========================================\n");

        // 8. Construire le résultat
        ComplianceResult result = new ComplianceResult();
        result.setRequestId(UUID.randomUUID().toString());
        result.setTimestamp(LocalDateTime.now().toString());
        result.setDecision(decision);
        result.setViolations(violations);
        result.setParsedQuery(parsedQuery);

        return result;
    }

    @SuppressWarnings("unchecked")
    private List<Violation> getViolationsFromSession(KieSession kieSession) {
        List<Violation> violations = new ArrayList<>();
        org.kie.api.runtime.rule.FactHandle[] factHandles = kieSession.getFactHandles().toArray(new org.kie.api.runtime.rule.FactHandle[0]);
        for (org.kie.api.runtime.rule.FactHandle handle : factHandles) {
            Object obj = kieSession.getObject(handle);
            if (obj instanceof Violation) {
                violations.add((Violation) obj);
            }
        }
        return violations;
    }

    private String getDecision(List<Violation> violations) {
        for (Violation v : violations) {
            if ("ERROR".equals(v.getSeverity()) || "CRITICAL".equals(v.getSeverity())) {
                return "REJECT";
            }
        }
        if (!violations.isEmpty()) {
            return "WARNING";
        }
        return "ALLOW";
    }
}