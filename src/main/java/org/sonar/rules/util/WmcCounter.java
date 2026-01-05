package org.sonar.rules.util;

import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.BinaryExpressionTree;
import org.sonar.plugins.java.api.tree.BreakStatementTree;
import org.sonar.plugins.java.api.tree.CaseLabelTree;
import org.sonar.plugins.java.api.tree.CatchTree;
import org.sonar.plugins.java.api.tree.ConditionalExpressionTree;
import org.sonar.plugins.java.api.tree.ContinueStatementTree;
import org.sonar.plugins.java.api.tree.DoWhileStatementTree;
import org.sonar.plugins.java.api.tree.ForEachStatement;
import org.sonar.plugins.java.api.tree.ForStatementTree;
import org.sonar.plugins.java.api.tree.IfStatementTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.ReturnStatementTree;
import org.sonar.plugins.java.api.tree.ThrowStatementTree;
import org.sonar.plugins.java.api.tree.Tree;
import org.sonar.plugins.java.api.tree.WhileStatementTree;

/**
 * WMC (Weighted Methods per Class) を「メソッドの分岐・複雑さの近似値」として数えるユーティリティ。
 *
 * 注意:
 * - SonarJava の内部メトリクスと完全一致させる目的ではなく、God Class 検出用のヒューリスティックです。
 */
public final class WmcCounter {
  private WmcCounter() {}

  /** @return (cyclomatic, branchPoints, booleanOps, flowPoints) */
  public static record WmcStat(int cyclomatic, int branchPoints, int booleanOps, int flowPoints) {}

  /**
   * 近似 Cyclomatic Complexity:
   * - ベース 1（メソッドの経路が最低 1）
   * - 分岐点（if/loop/case/catch/?:） +1
   * - 条件式の &&/|| は booleanOps としてカウントし cyclomatic に合算（強めに効かせる）
   * - return/throw/break/continue は flowPoints として別カウント（cyclomatic には合算しない）
   */
  public static WmcStat count(MethodTree mt) {
    if (mt == null || mt.block() == null) return new WmcStat(0, 0, 0, 0);

    Visitor v = new Visitor();
    mt.block().accept(v);

    int base = 1;
    int cyclomatic = base + v.branchPoints + v.booleanOps;

    return new WmcStat(cyclomatic, v.branchPoints, v.booleanOps, v.flowPoints);
  }

  private static final class Visitor extends BaseTreeVisitor {
    int branchPoints = 0;
    int booleanOps = 0;
    int flowPoints = 0;

    @Override public void visitIfStatement(IfStatementTree tree) { branchPoints++; super.visitIfStatement(tree); }
    @Override public void visitForStatement(ForStatementTree tree) { branchPoints++; super.visitForStatement(tree); }
    @Override public void visitForEachStatement(ForEachStatement tree) { branchPoints++; super.visitForEachStatement(tree); }
    @Override public void visitWhileStatement(WhileStatementTree tree) { branchPoints++; super.visitWhileStatement(tree); }
    @Override public void visitDoWhileStatement(DoWhileStatementTree tree) { branchPoints++; super.visitDoWhileStatement(tree); }
    @Override public void visitConditionalExpression(ConditionalExpressionTree tree) { branchPoints++; super.visitConditionalExpression(tree); }
    @Override public void visitCatch(CatchTree tree) { branchPoints++; super.visitCatch(tree); }

    // switch-case：case / default を経路として +1
    @Override public void visitCaseLabel(CaseLabelTree tree) { branchPoints++; super.visitCaseLabel(tree); }

    // 条件式内の && / ||
    @Override
    public void visitBinaryExpression(BinaryExpressionTree tree) {
      if (tree.is(Tree.Kind.CONDITIONAL_AND) || tree.is(Tree.Kind.CONDITIONAL_OR)) {
        booleanOps++;
      }
      super.visitBinaryExpression(tree);
    }

    // 制御フローは別指標（説明用）
    @Override public void visitReturnStatement(ReturnStatementTree tree) { flowPoints++; super.visitReturnStatement(tree); }
    @Override public void visitThrowStatement(ThrowStatementTree tree) { flowPoints++; super.visitThrowStatement(tree); }
    @Override public void visitBreakStatement(BreakStatementTree tree) { flowPoints++; super.visitBreakStatement(tree); }
    @Override public void visitContinueStatement(ContinueStatementTree tree) { flowPoints++; super.visitContinueStatement(tree); }
  }
}
