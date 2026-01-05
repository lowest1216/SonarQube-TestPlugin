package org.sonar.rules.gates;

import org.sonar.rules.metrics.ClassMetrics;

public class WmcGate implements Gate {
    private final boolean enable;
    private final int threshold;

    public WmcGate(boolean enable, int threshold) {
        this.enable = enable;
        this.threshold = threshold;
    }

    @Override
    public GateResult evaluate(ClassMetrics m) {
        if (!enable) return new GateResult(false, "wmc", "disabled");

        boolean hit = m.wmc() >= threshold;
        String detail = String.format("WMC=%d(>=%d)", m.wmc(), threshold);

        return new GateResult(hit, "wmc", detail);
    }
}
