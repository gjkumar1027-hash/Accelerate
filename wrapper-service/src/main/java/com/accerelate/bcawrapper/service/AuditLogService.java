package com.accerelate.bcawrapper.service;

import com.accerelate.bcawrapper.model.AuditEntry;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * In-memory data-lineage trail: which service produced each tab's data,
 * when, how long it took, and whether it succeeded - grouped per application.
 */
@Component
public class AuditLogService {

    private final Map<String, List<AuditEntry>> trailsByApplication = new ConcurrentHashMap<>();

    public void record(AuditEntry entry) {
        trailsByApplication
                .computeIfAbsent(entry.getApplicationId(), id -> new CopyOnWriteArrayList<>())
                .add(entry);
    }

    public List<AuditEntry> getTrail(String applicationId) {
        return trailsByApplication.getOrDefault(applicationId, List.of());
    }
}
