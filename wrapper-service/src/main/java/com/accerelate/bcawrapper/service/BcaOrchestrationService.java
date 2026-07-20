package com.accerelate.bcawrapper.service;

import com.accerelate.bcawrapper.model.AuditEntry;
import com.accerelate.bcawrapper.model.Finding;
import com.accerelate.bcawrapper.model.ServiceDefinition;
import com.accerelate.bcawrapper.model.StpDecision;
import com.accerelate.bcawrapper.registry.ServiceRegistry;
import com.accerelate.bcawrapper.service.anomaly.AnomalyDetector;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The orchestration layer: for a given application, fan out to every
 * registered service, assemble the data, and run it through validation,
 * cross-source reconciliation, and anomaly detection to produce a single
 * straight-through-processing decision with full lineage.
 */
@Service
public class BcaOrchestrationService {

    private final ServiceRegistry registry;
    private final DynamicServiceClient client;
    private final FieldMapper fieldMapper;
    private final ValidationEngine validationEngine;
    private final ReconciliationEngine reconciliationEngine;
    private final AnomalyDetector anomalyDetector;
    private final StpDecisionEngine stpDecisionEngine;
    private final AuditLogService auditLogService;

    public BcaOrchestrationService(ServiceRegistry registry, DynamicServiceClient client, FieldMapper fieldMapper,
                                    ValidationEngine validationEngine, ReconciliationEngine reconciliationEngine,
                                    AnomalyDetector anomalyDetector, StpDecisionEngine stpDecisionEngine,
                                    AuditLogService auditLogService) {
        this.registry = registry;
        this.client = client;
        this.fieldMapper = fieldMapper;
        this.validationEngine = validationEngine;
        this.reconciliationEngine = reconciliationEngine;
        this.anomalyDetector = anomalyDetector;
        this.stpDecisionEngine = stpDecisionEngine;
        this.auditLogService = auditLogService;
    }

    public Map<String, Object> buildSummary(String applicationId) {
        Map<String, Map<String, Object>> fieldsByTab = new LinkedHashMap<>();

        for (ServiceDefinition definition : registry.list()) {
            long start = System.currentTimeMillis();
            String status = "SUCCESS";
            Map<String, Object> mapped = Map.of();
            try {
                Map<String, Object> raw = client.fetch(definition, Map.of("applicationId", applicationId));
                mapped = fieldMapper.map(raw, definition.getResponseMapping());
                fieldsByTab.put(definition.getTabId(), mapped);
            } catch (Exception e) {
                status = "FAILED: " + e.getMessage();
            } finally {
                long duration = System.currentTimeMillis() - start;
                auditLogService.record(new AuditEntry(
                        applicationId, definition.getTabId(), definition.getServiceName(),
                        definition.getBaseUrl() + definition.getPathTemplate(),
                        Instant.now(), duration, status
                ));
            }
        }

        List<Finding> validationFindings = validationEngine.validate(fieldsByTab);
        List<Finding> reconciliationFindings = reconciliationEngine.reconcile(fieldsByTab);
        List<Finding> anomalyFindings = anomalyDetector.detect(fieldsByTab);
        StpDecision decision = stpDecisionEngine.decide(validationFindings, reconciliationFindings, anomalyFindings);

        Map<String, Object> findings = new LinkedHashMap<>();
        findings.put("validation", validationFindings);
        findings.put("reconciliation", reconciliationFindings);
        findings.put("anomalies", anomalyFindings);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("applicationId", applicationId);
        summary.put("generatedAt", Instant.now().toString());
        summary.put("tabs", fieldsByTab);
        summary.put("findings", findings);
        summary.put("stpDecision", decision);
        summary.put("auditTrail", auditLogService.getTrail(applicationId));
        return summary;
    }
}
