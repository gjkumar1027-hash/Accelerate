package com.accerelate.bcawrapper.service.anomaly;

import com.accerelate.bcawrapper.model.Finding;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Runs every registered AnomalyRule bean. Adding a new anomaly check - rule-based
 * today, model-based tomorrow - means adding a new AnomalyRule @Component; this
 * class never changes.
 */
@Component
public class AnomalyDetector {

    private final List<AnomalyRule> rules;

    public AnomalyDetector(List<AnomalyRule> rules) {
        this.rules = rules;
    }

    public List<Finding> detect(Map<String, Map<String, Object>> fieldsByTab) {
        List<Finding> findings = new ArrayList<>();
        for (AnomalyRule rule : rules) {
            findings.addAll(rule.check(fieldsByTab));
        }
        return findings;
    }
}
