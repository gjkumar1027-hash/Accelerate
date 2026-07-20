package com.accerelate.bcawrapper.model;

/**
 * Declares that a field on one tab should agree with a field on another tab.
 * New rules are config, not code - see reconciliation-rules.json.
 */
public class ReconciliationRule {

    private String description;
    private String tabA;
    private String fieldA;
    private String tabB;
    private String fieldB;

    public ReconciliationRule() {
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTabA() {
        return tabA;
    }

    public void setTabA(String tabA) {
        this.tabA = tabA;
    }

    public String getFieldA() {
        return fieldA;
    }

    public void setFieldA(String fieldA) {
        this.fieldA = fieldA;
    }

    public String getTabB() {
        return tabB;
    }

    public void setTabB(String tabB) {
        this.tabB = tabB;
    }

    public String getFieldB() {
        return fieldB;
    }

    public void setFieldB(String fieldB) {
        this.fieldB = fieldB;
    }
}
