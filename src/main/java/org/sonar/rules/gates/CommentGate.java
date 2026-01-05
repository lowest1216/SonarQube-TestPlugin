package org.sonar.rules.gates;

import org.sonar.rules.metrics.ClassMetrics;

public class CommentGate implements Gate {
    private final boolean enable;
    private final double ratioThreshold;
    private final int codeLocThreshold;

    public CommentGate(boolean enable, double ratioThreshold, int codeLocThreshold) {
        this.enable = enable;
        this.ratioThreshold = ratioThreshold;
        this.codeLocThreshold = codeLocThreshold;
    }

    @Override
    public GateResult evaluate(ClassMetrics m) {
        boolean hit = enable
                && m.commentRatio() >= ratioThreshold
                && m.codeLoc() >= codeLocThreshold;

        String detail = String.format(
                "ratio=%.2f(>=%.2f), ELOC=%d(>=%d)",
                m.commentRatio(), ratioThreshold,
                m.codeLoc(), codeLocThreshold
        );

        return new GateResult(hit, "commentHeavy", detail);
    }
}
