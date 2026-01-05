package org.sonar.rules;

import java.util.ArrayList;
import java.util.List;

import org.sonar.check.Rule;
import org.sonar.check.RuleProperty;
import org.sonar.plugins.java.api.IssuableSubscriptionVisitor;
import org.sonar.plugins.java.api.JavaFileScannerContext;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.rules.formatter.MessageFormatter;
import org.sonar.rules.gates.CohesionGate;
import org.sonar.rules.gates.CommentGate;
import org.sonar.rules.gates.Gate;
import org.sonar.rules.gates.GateResult;
import org.sonar.rules.gates.MaxMethodGate;
import org.sonar.rules.gates.MaxMethodWmcGate;
import org.sonar.rules.gates.OversizeGate;
import org.sonar.rules.gates.WmcGate;
import org.sonar.rules.metrics.ClassMetrics;
import org.sonar.rules.metrics.ClassMetricsCollector;
import org.sonar.rules.util.DtoHeuristics;
import org.sonar.rules.util.FileClassifier;

@Rule(key = "god-class-candidate")
public class GodClassCandidateCheck extends IssuableSubscriptionVisitor {

    // -----------------------------
    // 既存：サイズ系
    // -----------------------------
    @RuleProperty(key = "locThreshold", description = "構造LOC（{〜}）の閾値", defaultValue = "300")
    public int locThreshold = 300;

    @RuleProperty(key = "codeLocThreshold", description = "実コード行（ELOC）の閾値", defaultValue = "200")
    public int codeLocThreshold = 200;

    @RuleProperty(key = "methodThreshold", description = "メソッド数の閾値", defaultValue = "20")
    public int methodThreshold = 20;

    @RuleProperty(key = "fieldThreshold", description = "フィールド数の閾値", defaultValue = "10")
    public int fieldThreshold = 10;

    @RuleProperty(key = "importThreshold", description = "import数の閾値", defaultValue = "20")
    public int importThreshold = 20;

    @RuleProperty(key = "commentRatioThreshold", description = "コメント割合の閾値", defaultValue = "0.30")
    public double commentRatioThreshold = 0.30;

    @RuleProperty(key = "enableCommentGate", description = "コメント割合による検出を有効化", defaultValue = "true")
    public boolean enableCommentGate = true;

    @RuleProperty(key = "skipDtoLike", description = "DTOの簡易排除", defaultValue = "false")
    public boolean skipDtoLike = false;

    // -----------------------------
    // 追加：最大メソッド / WMC / 低凝集
    // -----------------------------
    @RuleProperty(key = "enableMaxMethodGate", description = "最大メソッドLOCゲートを有効化", defaultValue = "true")
    public boolean enableMaxMethodGate = true;

    @RuleProperty(key = "maxMethodLocThreshold", description = "最大メソッドLOCの閾値（ブロック{〜}基準の概算）", defaultValue = "80")
    public int maxMethodLocThreshold = 80;

    @RuleProperty(key = "enableWmcGate", description = "WMC相当（分岐数合計）ゲートを有効化", defaultValue = "true")
    public boolean enableWmcGate = true;

    @RuleProperty(key = "wmcThreshold", description = "WMC相当（分岐数合計）の閾値", defaultValue = "60")
    public int wmcThreshold = 60;

    // ★追加：最大メソッドWMC（ホットスポット）
    @RuleProperty(key = "enableMaxMethodWmcGate", description = "最大メソッドWMCゲートを有効化", defaultValue = "true")
    public boolean enableMaxMethodWmcGate = true;

    @RuleProperty(key = "maxMethodWmcThreshold", description = "最大メソッドWMCの閾値", defaultValue = "20")
    public int maxMethodWmcThreshold = 20;

    @RuleProperty(key = "enableCohesionGate", description = "低凝集（LCOM風：フィールド共有率）ゲートを有効化", defaultValue = "true")
    public boolean enableCohesionGate = true;

    @RuleProperty(key = "cohesionShareThreshold", description = "フィールド共有率（共有ペア/全ペア）がこれ以下なら低凝集", defaultValue = "0.20")
    public double cohesionShareThreshold = 0.20;

    @RuleProperty(key = "minCohesionMethods", description = "凝集度計算に使う最小メソッド数（フィールド参照あり）", defaultValue = "6")
    public int minCohesionMethods = 6;

    // -----------------------------
    // Context
    // -----------------------------
    private JavaFileScannerContext ctx;

    private final ClassMetricsCollector collector = new ClassMetricsCollector();
    private final MessageFormatter formatter = new MessageFormatter();

    @Override
    public void setContext(JavaFileScannerContext context) {
        super.setContext(context);
        this.ctx = context;
    }

    @Override
    public void leaveFile(JavaFileScannerContext context) {
        this.ctx = null;
        super.leaveFile(context);
    }

    @Override
    public List<Tree.Kind> nodesToVisit() {
        return List.of(Tree.Kind.CLASS);
    }

    @Override
    public void visitNode(Tree tree) {
        if (ctx == null) return;

        ClassTree ct = (ClassTree) tree;

        // 匿名クラスは除外
        if (ct.simpleName() == null) return;

        // テスト・生成コード除外
        if (FileClassifier.isTestOrGeneratedFile(ctx)) return;

        // 1) 収集（測定）
        ClassMetrics m = collector.collect(ctx, ct);

        // DTOっぽいクラスを除外（任意）
        if (skipDtoLike && DtoHeuristics.isDtoLike(ct, m.methodCount(), m.publicMethodCount(), m.fieldCount())) {
            return;
        }

        // 2) 判定（診断）
        List<Gate> gates = List.of(
                new OversizeGate(locThreshold, codeLocThreshold, methodThreshold, fieldThreshold, importThreshold),
                new CommentGate(enableCommentGate, commentRatioThreshold, codeLocThreshold),
                new MaxMethodGate(enableMaxMethodGate, maxMethodLocThreshold),
                new MaxMethodWmcGate(enableMaxMethodWmcGate, maxMethodWmcThreshold),
                new WmcGate(enableWmcGate, wmcThreshold),
                new CohesionGate(enableCohesionGate, cohesionShareThreshold, minCohesionMethods)
        );

        List<GateResult> hits = new ArrayList<>();
        for (Gate g : gates) {
            GateResult r = g.evaluate(m);
            if (r.hit()) hits.add(r);
        }
        if (hits.isEmpty()) return;

        // 3) 最終ゲート（誤検知抑制）
        boolean oversizedHit = hasHit(hits, "oversized");
        boolean commentHit = hasHit(hits, "commentHeavy");
        boolean maxMethodHit = hasHit(hits, "maxMethod");
        boolean maxMethodWmcHit = hasHit(hits, "maxMethodWmc");
        boolean wmcHit = hasHit(hits, "wmc");
        boolean lowCohesionHit = hasHit(hits, "lowCohesion");

        // ポリシー：
        // - oversized/commentHeavy は単独でも出す（プロジェクト方針次第で絞ってもよい）
        // - ホットスポットは「巨大 + 最大WMC」や「最大WMC + クラスWMC」など“複雑さ”と組み合わせる
        boolean shouldReport =
                oversizedHit
                || commentHit
                || (maxMethodHit && maxMethodWmcHit)              // 巨大メソッド + そのメソッドが複雑
                || (maxMethodWmcHit && wmcHit)                    // 最大ホットスポットが強く、クラス全体も複雑
                || (lowCohesionHit && (oversizedHit || wmcHit));  // 低凝集 + 大きい/複雑

        if (!shouldReport) return;

        // 4) 出力（診断書）
        String msg = formatter.format(m, hits);

        // 5) 報告
        reportIssue(ct.simpleName(), msg);
    }

    private static boolean hasHit(List<GateResult> hits, String key) {
        for (GateResult r : hits) {
            if (key.equals(r.key())) return true;
        }
        return false;
    }
}
