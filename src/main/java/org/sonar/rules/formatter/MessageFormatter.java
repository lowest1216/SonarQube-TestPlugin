package org.sonar.rules.formatter;

import java.util.List;

import org.sonar.rules.gates.GateResult;
import org.sonar.rules.metrics.ClassMetrics;

public class MessageFormatter {

    public String format(ClassMetrics m, List<GateResult> hits) {
        String header = String.format(
                "God Class candidate: LOC=%d, ELOC=%d, methods=%d (public=%d, ratio=%.0f%%), fields=%d, imports=%d, comments=%d (ratio=%.0f%%), "
              + "maxMethod=%s (LOC=%d), WMC=%d (avg=%.2f), params(max=%d, avg=%.2f), fieldShareRatio=%.0f%% (methodsUsed=%d), "
              + "maxWmcMethod=%s (WMC=%d, &&||=%d, flow=%d).",
                m.structuralLoc(),
                m.codeLoc(),
                m.methodCount(),
                m.publicMethodCount(),
                m.publicMethodRatio() * 100.0,
                m.fieldCount(),
                m.importCount(),
                m.commentLines(),
                m.commentRatio() * 100.0,
                m.maxMethodName(),
                m.maxMethodLoc(),
                m.wmc(),
                m.avgMethodWmc(),
                m.maxParams(),
                m.avgParams(),
                m.fieldShareRatio() * 100.0,
                m.cohesionMethodsUsed(),
                m.maxMethodWmcName(),
                m.maxMethodWmc(),
                m.maxMethodWmcBooleanOps(),
                m.maxMethodWmcFlowPoints()
        );

        StringBuilder sb = new StringBuilder();
        sb.append(header).append("\n");
        sb.append("Triggered by:\n");
        for (GateResult r : hits) {
            sb.append(" - ").append(r.key()).append(": ").append(r.detail()).append("\n");
        }
        sb.append("Consider splitting responsibilities, extracting services, and reducing branching/field scope.");

        return sb.toString();
    }
}
