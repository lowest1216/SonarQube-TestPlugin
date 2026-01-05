package org.sonar.rules.gates;

public record GateResult(boolean hit, String key, String detail) { }
