package com.accerelate.bcawrapper.service.anomaly;

import com.accerelate.bcawrapper.model.Finding;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Flags any monetary-looking field (name ends in Amount/Value/Assets/Liabilities/Worth)
 * whose value parses as a negative number.
 */
@Component
public class NegativeAmountAnomalyRule implements AnomalyRule {

    private static final String[] MONETARY_SUFFIXES = {"Amount", "Value", "Assets", "Liabilities", "Worth"};

    @Override
    public List<Finding> check(Map<String, Map<String, Object>> fieldsByTab) {
        List<Finding> findings = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> tabEntry : fieldsByTab.entrySet()) {
            for (Map.Entry<String, Object> fieldEntry : tabEntry.getValue().entrySet()) {
                if (!looksMonetary(fieldEntry.getKey())) {
                    continue;
                }
                Double numeric = asDouble(fieldEntry.getValue());
                if (numeric != null && numeric < 0) {
                    findings.add(new Finding(
                            "anomaly",
                            Finding.Severity.WARNING,
                            tabEntry.getKey(),
                            fieldEntry.getKey(),
                            "'" + fieldEntry.getKey() + "' is negative (" + numeric + "), which is implausible for a monetary field"
                    ));
                }
            }
        }
        return findings;
    }

    private boolean looksMonetary(String fieldName) {
        for (String suffix : MONETARY_SUFFIXES) {
            if (fieldName.endsWith(suffix)) {
                return true;
            }
        }
        return false;
    }

    private Double asDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value instanceof String s) {
            try {
                return Double.parseDouble(s.replaceAll("[^0-9.\\-]", ""));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
