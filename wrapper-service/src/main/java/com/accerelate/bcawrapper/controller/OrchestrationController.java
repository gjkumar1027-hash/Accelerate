package com.accerelate.bcawrapper.controller;

import com.accerelate.bcawrapper.model.AuditEntry;
import com.accerelate.bcawrapper.service.AuditLogService;
import com.accerelate.bcawrapper.service.BcaOrchestrationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * The intelligent data-orchestration surface: one call gets every tab's
 * data plus validation, cross-source reconciliation, anomaly findings,
 * a straight-through-processing decision, and the full audit trail.
 */
@RestController
public class OrchestrationController {

    private final BcaOrchestrationService orchestrationService;
    private final AuditLogService auditLogService;

    public OrchestrationController(BcaOrchestrationService orchestrationService, AuditLogService auditLogService) {
        this.orchestrationService = orchestrationService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/api/bca/{applicationId}/summary")
    public Map<String, Object> getSummary(@PathVariable String applicationId) {
        return orchestrationService.buildSummary(applicationId);
    }

    @GetMapping("/api/audit/{applicationId}")
    public List<AuditEntry> getAuditTrail(@PathVariable String applicationId) {
        return auditLogService.getTrail(applicationId);
    }
}
