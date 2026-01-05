package org.sonar.rules.metrics;

public record ClassMetrics(
        String className,
        int structuralLoc,
        int codeLoc,
        int commentLines,
        double commentRatio,
        int methodCount,
        int publicMethodCount,

        // ★追加：公開面の比率
        double publicMethodRatio,

        int fieldCount,
        int importCount,
        String maxMethodName,
        int maxMethodLoc,

        // WMC（合計）
        int wmc,

        // ★追加：平均WMC
        double avgMethodWmc,

        double fieldShareRatio,
        int cohesionMethodsUsed,

        // ★追加：最大引数数 / 平均引数数
        int maxParams,
        double avgParams,

        String maxMethodWmcName,
        int maxMethodWmc,
        int maxMethodWmcBooleanOps,
        int maxMethodWmcFlowPoints
) { }
