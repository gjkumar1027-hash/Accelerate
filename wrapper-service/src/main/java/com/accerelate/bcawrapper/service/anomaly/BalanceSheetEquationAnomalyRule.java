package com.accerelate.bcawrapper.service.anomaly;

import com.accerelate.bcawrapper.model.Finding;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Sanity check specific to the balance-sheet tab: totalAssets - totalLiabilities
 * should equal netWorth. A mismatch usually means one figure wasn't updated
 * when the others were.
 */
@Component
public class BalanceSheetEquationAnomalyRule implements AnomalyRule {

    private static final double TOLERANCE = 1.0;

    @Override
    public List<Finding> check(Map<String, Map<String, Object>> fieldsByTab) {
        Map<String, Object> balanceSheet = fieldsByTab.get("balance-sheet");
        if (balanceSheet == null) {
            return List.of();
        }
        Double assets = asDouble(balanceSheet.get("totalAssets"));
        Double liabilities = asDouble(balanceSheet.get("totalLiabilities"));
        Double netWorth = asDouble(balanceSheet.get("netWorth"));
        if (assets == null || liabilities == null || netWorth == null) {
            return List.of();
        }
        double expected = assets - liabilities;
        if (Math.abs(expected - netWorth) > TOLERANCE) {
            return List.of(new Finding(
                    "anomaly",
                    Finding.Severity.WARNING,
                    "balance-sheet",
                    "netWorth",
                    "totalAssets (" + assets + ") - totalLiabilities (" + liabilities + ") = " + expected
                            + ", which does not match reported netWorth (" + netWorth + ")"
            ));
        }
        return List.of();
    }

    private Double asDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value instanceof String s) {
            try {
                return Double.parseDouble(s.replaceAll("[^0-9.\\-]", ""));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
