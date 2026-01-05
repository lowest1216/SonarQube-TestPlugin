package org.sonar.rules.gates;

import org.sonar.rules.metrics.ClassMetrics;

public class MaxMethodGate implements Gate {
    private final boolean enable;
    private final int threshold;

    public MaxMethodGate(boolean enable, int threshold) {
        this.enable = enable;
        this.threshold = threshold;
    }

    @Override
    public GateResult evaluate(ClassMetrics m) {
        if (!enable) return new GateResult(false, "maxMethod", "disabled");

        boolean hit = m.maxMethodLoc() >= threshold;
        String detail = String.format(
                "maxMethod=%s, maxMethodLoc=%d(>=%d)",
                m.maxMethodName(), m.maxMethodLoc(), threshold
        );

        return new GateResult(hit, "maxMethod", detail);
    }
}
