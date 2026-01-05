package org.sonar.rules.util;

import org.sonar.plugins.java.api.tree.MethodTree;
import org.sonar.plugins.java.api.tree.SyntaxToken;

public final class LineUtil {
    private LineUtil() {}

    public static int safeLine(SyntaxToken token) {
        if (token == null || token.range() == null) return -1;
        return token.range().start().line();
    }

    // メソッド本体ブロック {〜} の行数（概算）
    public static int methodBlockLoc(MethodTree mt) {
        if (mt == null || mt.block() == null) return 0;
        SyntaxToken open = mt.block().openBraceToken();
        SyntaxToken close = mt.block().closeBraceToken();
        int s = safeLine(open);
        int e = safeLine(close);
        if (s <= 0 || e <= 0 || e < s) return 0;
        return e - s + 1;
    }
}
