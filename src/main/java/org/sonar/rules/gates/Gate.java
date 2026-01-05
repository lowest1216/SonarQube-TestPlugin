package org.sonar.rules.gates;

import org.sonar.rules.metrics.ClassMetrics;

public interface Gate {
    GateResult evaluate(ClassMetrics m);
}
