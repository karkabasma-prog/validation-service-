package com.compliance.controller;

import com.compliance.model.ComplianceResult;
import com.compliance.service.DroolsRuleEngineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/compliance")
public class ComplianceController {

    @Autowired
    private DroolsRuleEngineService droolsRuleEngineService;

    @GetMapping("/status")
    public String status() {
        return "SQL Compliance Engine with Drools is running!";
    }

    @PostMapping("/analyze")
    public ResponseEntity<ComplianceResult> analyze(@RequestBody String sql) {
        ComplianceResult result = droolsRuleEngineService.analyze(sql);

        if (result.getDecision().equals("REJECT")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(result);
        }
        return ResponseEntity.ok(result);
    }
}