package com.compliance.service;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class RuleEngineService {

    public List<String> evaluate(String sql, boolean hasSelectStar, String tableName, List<String> literals) {
        List<String> violations = new ArrayList<>();

        if (hasSelectStar) {
            violations.add("ERROR: SELECT * est interdit sur la table " + tableName);
        }

        if (!literals.isEmpty()) {
            violations.add("WARNING: Valeurs codées en dur détectées : " + literals);
        }

        return violations;
    }

    public String getDecision(List<String> violations) {
        for (String v : violations) {
            if (v.startsWith("ERROR")) {
                return "REJECT";
            }
        }
        if (!violations.isEmpty()) {
            return "WARNING";
        }
        return "ALLOW";
    }
}