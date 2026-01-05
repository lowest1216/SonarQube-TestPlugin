package org.sonar.rules.gates;

import org.sonar.rules.metrics.ClassMetrics;

public class PublicSurfaceGate implements Gate {
    private final boolean enable;
    private final double ratioThreshold;
    private final int minMethods;
    private final int minPublicMethods;

    public PublicSurfaceGate(boolean enable, double ratioThreshold, int minMethods, int minPublicMethods) {
        this.enable = enable;
        this.ratioThreshold = ratioThreshold;
        this.minMethods = minMethods;
        this.minPublicMethods = minPublicMethods;
    }

    @Override
    public GateResult evaluate(ClassMetrics m) {
        if (!enable) return new GateResult(false, "publicSurface", "disabled");
        if (m.methodCount() < minMethods || m.publicMethodCount() < minPublicMethods) {
            return new GateResult(false, "publicSurface",
                    String.format("methods=%d(<%d) or public=%d(<%d) skip",
                            m.methodCount(), minMethods, m.publicMethodCount(), minPublicMethods));
        }

        boolean hit = m.publicMethodRatio() >= ratioThreshold;
        String detail = String.format("publicRatio=%.2f(>=%.2f), public=%d, methods=%d",
                m.publicMethodRatio(), ratioThreshold, m.publicMethodCount(), m.methodCount());

        return new GateResult(hit, "publicSurface", detail);
    }
}
