package org.sonar.rules.gates;

import org.sonar.rules.metrics.ClassMetrics;

public class CohesionGate implements Gate {
    private final boolean enable;
    private final double shareThreshold;
    private final int minMethods;

    public CohesionGate(boolean enable, double shareThreshold, int minMethods) {
        this.enable = enable;
        this.shareThreshold = shareThreshold;
        this.minMethods = minMethods;
    }

    @Override
    public GateResult evaluate(ClassMetrics m) {
        if (!enable) return new GateResult(false, "lowCohesion", "disabled");

        // フィールド参照メソッドが少ないとノイズになりやすいので抑制
        if (m.cohesionMethodsUsed() < minMethods) {
            return new GateResult(false, "lowCohesion",
                    String.format("methodsUsed=%d(<%d) skip", m.cohesionMethodsUsed(), minMethods));
        }

        boolean hit = m.fieldShareRatio() <= shareThreshold;

        String detail = String.format(
                "fieldShareRatio=%.2f(<=%.2f), methodsUsed=%d(>=%d)",
                m.fieldShareRatio(), shareThreshold,
                m.cohesionMethodsUsed(), minMethods
        );

        return new GateResult(hit, "lowCohesion", detail);
    }
}
