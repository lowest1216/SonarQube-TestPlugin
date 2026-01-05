package org.sonar.rules.gates;

import org.sonar.rules.metrics.ClassMetrics;

public class MaxMethodWmcGate implements Gate {
  private final boolean enable;
  private final int threshold;

  public MaxMethodWmcGate(boolean enable, int threshold) {
    this.enable = enable;
    this.threshold = threshold;
  }

  @Override
  public GateResult evaluate(ClassMetrics m) {
    if (!enable) return new GateResult(false, "maxMethodWmc", "disabled");

    boolean hit = m.maxMethodWmc() >= threshold;
    String detail = String.format(
        "maxMethodWmc=%s:%d(>=%d), &&||=%d, flow=%d",
        m.maxMethodWmcName(), m.maxMethodWmc(), threshold,
        m.maxMethodWmcBooleanOps(), m.maxMethodWmcFlowPoints()
    );
    return new GateResult(hit, "maxMethodWmc", detail);
  }
}