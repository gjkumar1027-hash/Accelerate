package com.accerelate.bcawrapper.service;

import com.accerelate.bcawrapper.model.Finding;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Completeness checks - every field a service's responseMapping declares is
 * treated as required. A null/blank value means the downstream source
 * didn't return it, which upstream (credit application) data should never do.
 */
@Component
public class ValidationEngine {

    public List<Finding> validate(Map<String, Map<String, Object>> fieldsByTab) {
        List<Finding> findings = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> tabEntry : fieldsByTab.entrySet()) {
            String tabId = tabEntry.getKey();
            for (Map.Entry<String, Object> fieldEntry : tabEntry.getValue().entrySet()) {
                Object value = fieldEntry.getValue();
                boolean missing = value == null || (value instanceof String s && s.isBlank());
                if (missing) {
                    findings.add(new Finding(
                            "completeness",
                            Finding.Severity.ERROR,
                            tabId,
                            fieldEntry.getKey(),
                            "Required field '" + fieldEntry.getKey() + "' was not returned by the " + tabId + " source"
                    ));
                }
            }
        }
        return findings;
    }
}
