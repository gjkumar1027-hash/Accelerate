package com.accerelate.bcawrapper.model;

/**
 * A single issue surfaced by the validation, reconciliation, or anomaly
 * engines - shape is deliberately identical across all three so the UI
 * can render them uniformly regardless of which engine produced them.
 */
public class Finding {

    public enum Severity { ERROR, WARNING }

    private final String category;
    private final Severity severity;
    private final String tabId;
    private final String field;
    private final String message;

    public Finding(String category, Severity severity, String tabId, String field, String message) {
        this.category = category;
        this.severity = severity;
        this.tabId = tabId;
        this.field = field;
        this.message = message;
    }

    public String getCategory() {
        return category;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getTabId() {
        return tabId;
    }

    public String getField() {
        return field;
    }

    public String getMessage() {
        return message;
    }
}
