package org.sonar.rules.util;

import org.sonar.plugins.java.api.tree.ClassTree;
import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.Tree;

public final class DtoHeuristics {
    private DtoHeuristics() {}

    public static boolean isDtoLike(ClassTree ct, int methodCount, int publicMethodCount, int fieldCount) {
        if (fieldCount == 0 || methodCount == 0) return false;

        int accessorLike = 0;
        for (Tree m : ct.members()) {
            if (!m.is(Tree.Kind.METHOD)) continue;

            MethodTree mt = (MethodTree) m;
            String n = mt.simpleName() == null ? "" : mt.simpleName().name();
            boolean looksAccessor = n.startsWith("get") || n.startsWith("set") || n.startsWith("is");
            if (looksAccessor) accessorLike++;
        }

        double accessorRatio = (double) accessorLike / (double) methodCount;
        double publicRatio = (double) publicMethodCount / (double) methodCount;

        return accessorRatio >= 0.80 && publicRatio >= 0.80;
    }
}
