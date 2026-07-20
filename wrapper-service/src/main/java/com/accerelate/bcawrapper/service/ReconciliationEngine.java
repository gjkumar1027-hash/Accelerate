package com.accerelate.bcawrapper.service;

import com.accerelate.bcawrapper.model.Finding;
import com.accerelate.bcawrapper.model.ReconciliationRule;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Cross-source consistency checks - the same real-world fact (e.g. an
 * ownership percentage) reported by two different upstream systems should
 * agree. Rules are config (reconciliation-rules.json), not code, so a new
 * pair of fields to reconcile never requires a Java change.
 */
@Component
public class ReconciliationEngine {

    private final ObjectMapper objectMapper;
    private List<ReconciliationRule> rules = List.of();

    public ReconciliationEngine(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    void loadRules() throws Exception {
        try (InputStream in = new ClassPathResource("reconciliation-rules.json").getInputStream()) {
            rules = objectMapper.readValue(in, new TypeReference<List<ReconciliationRule>>() {
            });
        }
    }

    public List<Finding> reconcile(Map<String, Map<String, Object>> fieldsByTab) {
        List<Finding> findings = new ArrayList<>();
        for (ReconciliationRule rule : rules) {
            Map<String, Object> tabAFields = fieldsByTab.get(rule.getTabA());
            Map<String, Object> tabBFields = fieldsByTab.get(rule.getTabB());
            if (tabAFields == null || tabBFields == null) {
                continue;
            }
            Object valueA = tabAFields.get(rule.getFieldA());
            Object valueB = tabBFields.get(rule.getFieldB());
            if (valueA == null || valueB == null) {
                continue;
            }
            if (!Objects.equals(String.valueOf(valueA), String.valueOf(valueB))) {
                findings.add(new Finding(
                        "reconciliation",
                        Finding.Severity.ERROR,
                        rule.getTabA() + " / " + rule.getTabB(),
                        rule.getFieldA() + " vs " + rule.getFieldB(),
                        rule.getDescription() + " — found '" + valueA + "' (" + rule.getTabA() + ") vs '"
                                + valueB + "' (" + rule.getTabB() + ")"
                ));
            }
        }
        return findings;
    }
}
