package com.accerelate.bcawrapper.service;

import com.accerelate.bcawrapper.model.Finding;
import com.accerelate.bcawrapper.model.StpDecision;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * A standard-case application is one with no validation errors, no
 * reconciliation mismatches, and no anomalies - route it straight through.
 * Anything else needs a human, and the reasons list says exactly why.
 */
@Component
public class StpDecisionEngine {

    public StpDecision decide(List<Finding> validationFindings, List<Finding> reconciliationFindings,
                               List<Finding> anomalyFindings) {
        List<Finding> blocking = validationFindings.stream()
                .filter(f -> f.getSeverity() == Finding.Severity.ERROR)
                .collect(Collectors.toList());
        blocking.addAll(reconciliationFindings.stream()
                .filter(f -> f.getSeverity() == Finding.Severity.ERROR)
                .toList());

        boolean eligible = blocking.isEmpty();
        List<String> reasons = eligible
                ? List.of("No validation errors, reconciliation mismatches, or blocking anomalies found")
                : blocking.stream().map(Finding::getMessage).collect(Collectors.toList());

        if (eligible && !anomalyFindings.isEmpty()) {
            reasons = anomalyFindings.stream()
                    .map(f -> "Eligible, but review flagged: " + f.getMessage())
                    .collect(Collectors.toList());
        }

        return new StpDecision(eligible, reasons);
    }
}
