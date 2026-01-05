package org.sonar.rules.util;

import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.Modifier;

public final class PublicMethodDetector {
    private PublicMethodDetector() {}

    public static boolean isPublic(MethodTree mt) {
        // 環境によっては Modifier が ModifierTree.Modifier の場合があります。
        // その場合は import と比較対象を差し替えてください。
        return mt.modifiers().modifiers().stream()
                .anyMatch(mod -> mod.modifier() == Modifier.PUBLIC);
    }
}
