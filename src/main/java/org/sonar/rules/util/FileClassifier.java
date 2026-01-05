package org.sonar.rules.util;

import org.sonar.plugins.java.api.JavaFileScannerContext;

public final class FileClassifier {
    private FileClassifier() {}

    public static boolean isTestOrGeneratedFile(JavaFileScannerContext ctx) {
        var input = (ctx == null) ? null : ctx.getInputFile();
        if (input == null) return false;

        String path = input.uri().getPath().replace('\\', '/');
        String name = input.filename();

        if (path.contains("/src/test/")
                || path.contains("/src/integrationTest/")
                || path.contains("/src/it/")
                || path.contains("/testFixtures/")) {
            return true;
        }

        if (name.endsWith("Test.java")
                || name.endsWith("Tests.java")
                || name.endsWith("IT.java")
                || name.endsWith("Spec.java")
                || name.endsWith("TestCase.java")) {
            return true;
        }

        if (path.contains("/generated/")
                || path.contains("/generated-sources/")
                || path.contains("/build/generated/")
                || path.contains("/target/generated-sources/")
                || path.contains("/target/generated-test-sources/")) {
            return true;
        }

        return false;
    }
}
