package org.sonar.rules.gates;

import org.sonar.rules.metrics.ClassMetrics;

public class AvgMethodWmcGate implements Gate {
    private final boolean enable;
    private final double threshold;
    private final int minMethods;

    public AvgMethodWmcGate(boolean enable, double threshold, int minMethods) {
        this.enable = enable;
        this.threshold = threshold;
        this.minMethods = minMethods;
    }

    @Override
    public GateResult evaluate(ClassMetrics m) {
        if (!enable) return new GateResult(false, "avgMethodWmc", "disabled");
        if (m.methodCount() < minMethods) {
            return new GateResult(false, "avgMethodWmc",
                    String.format("methods=%d(<%d) skip", m.methodCount(), minMethods));
        }

        boolean hit = m.avgMethodWmc() >= threshold;
        String detail = String.format("avgMethodWmc=%.2f(>=%.2f), WMC=%d, methods=%d",
                m.avgMethodWmc(), threshold, m.wmc(), m.methodCount());

        return new GateResult(hit, "avgMethodWmc", detail);
    }
}
