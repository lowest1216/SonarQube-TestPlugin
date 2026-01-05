package org.sonar.rules.gates;

import org.sonar.rules.metrics.ClassMetrics;

public class OversizeGate implements Gate {
    private final int locThreshold;
    private final int codeLocThreshold;
    private final int methodThreshold;
    private final int fieldThreshold;
    private final int importThreshold;

    public OversizeGate(int locThreshold, int codeLocThreshold, int methodThreshold,
                        int fieldThreshold, int importThreshold) {
        this.locThreshold = locThreshold;
        this.codeLocThreshold = codeLocThreshold;
        this.methodThreshold = methodThreshold;
        this.fieldThreshold = fieldThreshold;
        this.importThreshold = importThreshold;
    }

    @Override
    public GateResult evaluate(ClassMetrics m) {
        boolean hit =
                m.structuralLoc() >= locThreshold
                && m.methodCount() >= methodThreshold
                && (m.codeLoc() >= codeLocThreshold
                    || m.fieldCount() >= fieldThreshold
                    || m.importCount() >= importThreshold);

        String detail = String.format(
                "LOC=%d(>=%d), methods=%d(>=%d), ELOC=%d(>=%d) or fields=%d(>=%d) or imports=%d(>=%d)",
                m.structuralLoc(), locThreshold,
                m.methodCount(), methodThreshold,
                m.codeLoc(), codeLocThreshold,
                m.fieldCount(), fieldThreshold,
                m.importCount(), importThreshold
        );

        return new GateResult(hit, "oversized", detail);
    }
}
