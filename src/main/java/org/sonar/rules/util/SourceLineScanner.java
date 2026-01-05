package org.sonar.rules.util;

import java.util.List;

import org.sonar.plugins.java.api.JavaFileScannerContext;

public final class SourceLineScanner {
    private SourceLineScanner() {}

    public static record LinesStat(int codeLines, int commentLines) { }
    private static record ScanResult(boolean hasCode, boolean hasComment, boolean inBlockComment) { }

    public static LinesStat compute(JavaFileScannerContext ctx, int startLine, int endLine) {
        if (ctx == null) return new LinesStat(0, 0);

        List<String> lines = ctx.getFileLines();
        if (lines == null || lines.isEmpty()) return new LinesStat(0, 0);

        // トークンから範囲が取れない場合は安全側に倒す（誤検知を避ける）
        if (startLine <= 0 || endLine <= 0 || endLine < startLine) {
            return new LinesStat(0, 0);
        }

        int s = Math.max(1, startLine);
        int e = Math.min(endLine, lines.size());

        boolean inBlockComment = false;
        int code = 0;
        int comment = 0;

        for (int i = s; i <= e; i++) {
            String raw = lines.get(i - 1);
            String t = (raw == null) ? "" : raw.trim();
            if (t.isEmpty()) continue;

            ScanResult r = scanLine(t, inBlockComment);
            inBlockComment = r.inBlockComment();

            if (r.hasCode()) code++;
            if (r.hasComment()) comment++;
        }
        return new LinesStat(code, comment);
    }

    private static ScanResult scanLine(String t, boolean inBlock) {
        boolean hasCode = false;
        boolean hasComment = false;
        boolean inBlockComment = inBlock;

        String s = t;

        if (inBlockComment) {
            hasComment = true;
            int end = s.indexOf("*/");
            if (end >= 0) {
                inBlockComment = false;
                s = s.substring(end + 2).trim();
            } else {
                return new ScanResult(false, true, true);
            }
        }

        while (!s.isEmpty()) {
            int idxLine = s.indexOf("//");
            int idxBlockStart = s.indexOf("/*");

            if (idxLine >= 0 && (idxBlockStart < 0 || idxLine < idxBlockStart)) {
                String before = s.substring(0, idxLine).trim();
                if (!before.isEmpty()) hasCode = true;
                hasComment = true;
                break;
            }

            if (idxBlockStart >= 0) {
                String before = s.substring(0, idxBlockStart).trim();
                if (!before.isEmpty()) hasCode = true;
                hasComment = true;

                int idxBlockEnd = s.indexOf("*/", idxBlockStart + 2);
                if (idxBlockEnd >= 0) {
                    s = (s.substring(0, idxBlockStart) + " " + s.substring(idxBlockEnd + 2)).trim();
                    continue;
                } else {
                    inBlockComment = true;
                    break;
                }
            }

            hasCode = true;
            break;
        }

        return new ScanResult(hasCode, hasComment, inBlockComment);
    }
}
