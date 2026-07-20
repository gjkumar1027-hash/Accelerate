package com.accerelate.bcawrapper.model;

import java.util.List;

public class StpDecision {

    private final boolean eligible;
    private final List<String> reasons;

    public StpDecision(boolean eligible, List<String> reasons) {
        this.eligible = eligible;
        this.reasons = reasons;
    }

    public boolean isEligible() {
        return eligible;
    }

    public List<String> getReasons() {
        return reasons;
    }
}
