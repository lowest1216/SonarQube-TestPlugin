package org.sonar.rules.metrics;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.sonar.plugins.java.api.JavaFileScannerContext;
import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.CompilationUnitTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.VariableTree;
import org.sonar.rules.util.CohesionAnalyzer;
import org.sonar.rules.util.LineUtil;
import org.sonar.rules.util.PublicMethodDetector;
import org.sonar.rules.util.SourceLineScanner;
import org.sonar.rules.util.WmcCounter;

public class ClassMetricsCollector {

  public ClassMetrics collect(JavaFileScannerContext ctx, ClassTree ct) {
    String className = (ct.simpleName() == null) ? "<anonymous>" : ct.simpleName().name();

    // フィールド名一覧（凝集度計算に使用）
    Set<String> fieldNames = new HashSet<>();
    int fieldCount = 0;
    for (Tree m : ct.members()) {
      if (m.is(Tree.Kind.VARIABLE)) {
        fieldCount++;
        VariableTree vt = (VariableTree) m;
        if (vt.simpleName() != null) {
          fieldNames.add(vt.simpleName().name());
        }
      }
    }

    // 構造LOC（クラス {〜}）
    int startLine = LineUtil.safeLine(ct.openBraceToken());
    int endLine = LineUtil.safeLine(ct.closeBraceToken());
    int structuralLoc = (startLine > 0 && endLine > 0 && endLine >= startLine)
        ? (endLine - startLine + 1)
        : 0;

    // メソッド系 + ホットスポット + WMC + 凝集度
    int methodCount = 0;
    int publicMethodCount = 0;

    String maxMethodName = "-";
    int maxMethodLoc = 0;

    int wmc = 0;

    // ★追加：引数（params）
    int sumParams = 0;
    int maxParams = 0;

    // 最大WMCメソッド
    String maxMethodWmcName = "-";
    int maxMethodWmc = 0;
    int maxMethodWmcBooleanOps = 0;
    int maxMethodWmcFlowPoints = 0;

    List<Set<String>> methodFieldAccessSets = new ArrayList<>();

    for (Tree m : ct.members()) {
      if (!m.is(Tree.Kind.METHOD)) continue;

      MethodTree mt = (MethodTree) m;
      methodCount++;

      if (PublicMethodDetector.isPublic(mt)) {
        publicMethodCount++;
      }

      // 最大メソッド（LOC）
      int loc = LineUtil.methodBlockLoc(mt);
      if (loc > maxMethodLoc) {
        maxMethodLoc = loc;
        maxMethodName = (mt.simpleName() == null) ? "<method>" : mt.simpleName().name();
      }

      // WMC（cyclomatic）
      WmcCounter.WmcStat ws = WmcCounter.count(mt);
      wmc += ws.cyclomatic();

      // 最大WMCメソッド（名前と内訳）
      if (ws.cyclomatic() > maxMethodWmc) {
        maxMethodWmc = ws.cyclomatic();
        maxMethodWmcBooleanOps = ws.booleanOps();
        maxMethodWmcFlowPoints = ws.flowPoints();
        maxMethodWmcName = (mt.simpleName() == null) ? "<method>" : mt.simpleName().name();
      }

      // ★追加：params 集計
      int params = (mt.parameters() == null) ? 0 : mt.parameters().size();
      sumParams += params;
      if (params > maxParams) {
        maxParams = params;
      }

      // 凝集度（メソッドが参照したフィールド集合）
      Set<String> accessed = CohesionAnalyzer.accessedFields(mt, fieldNames);
      if (accessed != null && !accessed.isEmpty()) {
        methodFieldAccessSets.add(accessed);
      }
    }

    int importCount = importCount(ctx);

    // ELOC / コメント行（クラス範囲）
    SourceLineScanner.LinesStat ls = SourceLineScanner.compute(ctx, startLine, endLine);
    int codeLoc = ls.codeLines();
    int commentLines = ls.commentLines();
    double commentRatio = (codeLoc + commentLines) == 0 ? 0.0
        : (double) commentLines / (double) (codeLoc + commentLines);

    // 低凝集（LCOM風：共有率）
    CohesionAnalyzer.CohesionStat cs = CohesionAnalyzer.computeShareRatio(methodFieldAccessSets);

    // ★追加：比率/平均（未定義変数だった部分）
    double publicMethodRatio = (methodCount == 0) ? 0.0 : (double) publicMethodCount / (double) methodCount;
    double avgMethodWmc = (methodCount == 0) ? 0.0 : (double) wmc / (double) methodCount;
    double avgParams = (methodCount == 0) ? 0.0 : (double) sumParams / (double) methodCount;

    return new ClassMetrics(
        className,
        structuralLoc,
        codeLoc,
        commentLines,
        commentRatio,
        methodCount,
        publicMethodCount,
        publicMethodRatio,
        fieldCount,
        importCount,
        maxMethodName,
        maxMethodLoc,
        wmc,
        avgMethodWmc,
        cs.shareRatio(),
        cs.methodsUsed(),
        maxParams,
        avgParams,
        maxMethodWmcName,
        maxMethodWmc,
        maxMethodWmcBooleanOps,
        maxMethodWmcFlowPoints
    );
  }

  private static int importCount(JavaFileScannerContext ctx) {
    if (ctx == null) return 0;
    CompilationUnitTree cu = ctx.getTree();
    return (cu == null || cu.imports() == null) ? 0 : cu.imports().size();
  }
}