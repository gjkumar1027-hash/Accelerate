package com.accerelate.bcawrapper.service.anomaly;

import com.accerelate.bcawrapper.model.Finding;

import java.util.List;
import java.util.Map;

/**
 * One anomaly check over the full set of fetched tab data. Today's
 * implementations are hand-written heuristics; a future ML-based detector
 * (e.g. an isolation-forest or learned-threshold model) is a drop-in
 * implementation of this same interface - the orchestration layer and API
 * shape never need to change.
 */
public interface AnomalyRule {
    List<Finding> check(Map<String, Map<String, Object>> fieldsByTab);
}
