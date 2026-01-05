package org.sonar.rules;

import org.sonar.api.rules.RuleType;
import org.sonar.api.server.rule.RulesDefinition;

/*
* SonarQubeにどんなルールが存在するかを教えるクラス。
* ルールのメタ情報（名前、説明、キーなど）を定義する。
 */
public class MyRulesDefinition implements RulesDefinition {

    // リポジトリキー
    public static final String REPO_KEY = "my-java-rules";
    // リポジトリ名
    public static final String REPO_NAME = "My Custom Java Rules";

    //ルール一覧を構築するメソッド
    @Override
    public void define(Context context) {

        //リポジトリの作成
        NewRepository repo = context
                .createRepository(REPO_KEY, "java")
                .setName(REPO_NAME);

        //ルールの定義作成
        //ルールキーはSampleClassNameCheckクラスの@Ruleアノテーションで指定したものと一致させる
        repo.createRule("god-class-candidate")
        		.setName("God class candidate (composite metrics)")
        		.setHtmlDescription(
        						"<p>This rule detects potential <strong>God Classes</strong> using a combination of metrics.</p>" +
        		                "<p>A God Class tends to centralize too much intelligence and responsibility, " +
        		                "which reduces maintainability and testability.</p>" +
        		                "<p><strong>Typical indicators:</strong></p>" +
        		                "<ul>" +
        		                "<li>High number of methods</li>" +
        		                "<li>High cyclomatic complexity</li>" +
        		                "<li>Low cohesion</li>" +
        		                "</ul>" +
        		                "<p><strong>Recommended action:</strong> Consider splitting the class into smaller, " +
        		                "more cohesive units.</p>"
        		                )
        		.setSeverity("MAJOR")
        		.setType(RuleType.CODE_SMELL);

        //リポジトリの完了を通知
        repo.done();
    }
}
