package com.accerelate.bcawrapper.model;

import java.time.Instant;

/**
 * One record of "where did this tab's data come from and when" - the
 * lineage/traceability trail for an application's aggregated data.
 */
public class AuditEntry {

    private final String applicationId;
    private final String tabId;
    private final String serviceName;
    private final String sourceUrl;
    private final Instant fetchedAt;
    private final long durationMillis;
    private final String status;

    public AuditEntry(String applicationId, String tabId, String serviceName, String sourceUrl,
                       Instant fetchedAt, long durationMillis, String status) {
        this.applicationId = applicationId;
        this.tabId = tabId;
        this.serviceName = serviceName;
        this.sourceUrl = sourceUrl;
        this.fetchedAt = fetchedAt;
        this.durationMillis = durationMillis;
        this.status = status;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public String getTabId() {
        return tabId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public Instant getFetchedAt() {
        return fetchedAt;
    }

    public long getDurationMillis() {
        return durationMillis;
    }

    public String getStatus() {
        return status;
    }
}
