package org.sonar.rules.gates;

import org.sonar.rules.metrics.ClassMetrics;

public class MaxParamsGate implements Gate {
    private final boolean enable;
    private final int threshold;

    public MaxParamsGate(boolean enable, int threshold) {
        this.enable = enable;
        this.threshold = threshold;
    }

    @Override
    public GateResult evaluate(ClassMetrics m) {
        if (!enable) return new GateResult(false, "maxParams", "disabled");

        boolean hit = m.maxParams() >= threshold;
        String detail = String.format("maxParams=%d(>=%d), avgParams=%.2f",
                m.maxParams(), threshold, m.avgParams());

        return new GateResult(hit, "maxParams", detail);
    }
}
