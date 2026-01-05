package org.sonar.rules.util;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.sonar.plugins.java.api.tree.BaseTreeVisitor;
import org.sonar.plugins.java.api.tree.IdentifierTree;
import org.sonar.plugins.java.api.tree.MemberSelectExpressionTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.Tree;

/**
 * 凝集度（LCOM 風）を "フィールド共有率" で近似するユーティリティ。
 *
 * - 「メソッドが参照するフィールド集合」を作る
 * - メソッドペアが少なくとも1つフィールド共有なら shared
 * - sharedPairs / totalPairs を shareRatio として返す（0に近いほど低凝集）
 */
public final class CohesionAnalyzer {
  private CohesionAnalyzer() {}

  public static record CohesionStat(double shareRatio, int methodsUsed) {}

  public static Set<String> accessedFields(MethodTree mt, Set<String> fieldNames) {
    if (mt == null || mt.block() == null) return Set.of();
    if (fieldNames == null || fieldNames.isEmpty()) return Set.of();

    FieldAccessVisitor v = new FieldAccessVisitor(fieldNames);

    // BaseTreeVisitor#scan は protected なので外部から呼べない。
    // Tree#accept(visitor) を使う。:contentReference[oaicite:3]{index=3}
    mt.block().accept(v);
    return v.accessed;
  }

  public static CohesionStat computeShareRatio(List<Set<String>> methodFieldAccessSets) {
    if (methodFieldAccessSets == null) return new CohesionStat(1.0, 0);

    List<Set<String>> sets = methodFieldAccessSets.stream()
        .filter(s -> s != null && !s.isEmpty())
        .toList();

    int n = sets.size();
    if (n < 2) return new CohesionStat(1.0, n);

    int totalPairs = 0;
    int sharedPairs = 0;

    for (int i = 0; i < n; i++) {
      for (int j = i + 1; j < n; j++) {
        totalPairs++;
        if (sharesAny(sets.get(i), sets.get(j))) {
          sharedPairs++;
        }
      }
    }

    double ratio = (totalPairs == 0) ? 1.0 : ((double) sharedPairs / (double) totalPairs);
    return new CohesionStat(ratio, n);
  }

  private static boolean sharesAny(Set<String> a, Set<String> b) {
    if (a.size() > b.size()) { Set<String> t = a; a = b; b = t; }
    for (String x : a) if (b.contains(x)) return true;
    return false;
  }

  private static final class FieldAccessVisitor extends BaseTreeVisitor {
    private final Set<String> fieldNames;
    private final Set<String> accessed = new HashSet<>();

    FieldAccessVisitor(Set<String> fieldNames) {
      this.fieldNames = fieldNames;
    }

    @Override
    public void visitMemberSelectExpression(MemberSelectExpressionTree tree) {
      // 古い API では Tree.Kind.THIS が無いので、Identifier "this" として扱う。:contentReference[oaicite:4]{index=4}
      if (tree.expression() != null && tree.expression().is(Tree.Kind.IDENTIFIER)) {
        IdentifierTree id = (IdentifierTree) tree.expression();
        if ("this".equals(id.name())) {
          String n = tree.identifier().name();
          if (fieldNames.contains(n)) accessed.add(n);
        }
      }
      super.visitMemberSelectExpression(tree);
    }

    @Override
    public void visitIdentifier(IdentifierTree tree) {
    	if(tree != null) {
        String n = tree.name();
        if (fieldNames.contains(n)) accessed.add(n);
      }
      super.visitIdentifier(tree);
    }
  }
}

