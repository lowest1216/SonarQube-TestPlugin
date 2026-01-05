package org.sonar.rules;

import java.util.List;

import org.sonar.plugins.java.api.CheckRegistrar;

/*
* SampleClassNameCheck.class(ルールの実装)と
*　MyRulesDefinition.class(ルールの定義)を関連付けるためのクラス
 */
public class MyCheckRegistrar implements CheckRegistrar {

    //ルールを登録するメソッド
    @Override
    public void register(RegistrarContext context) {
        context.registerClassesForRepository(
        		
                //ルール定義のリポジトリキーを指定
                MyRulesDefinition.REPO_KEY,
                
                //ルールの実装クラスの登録
                List.of(GodClassCandidateCheck.class),
                
                //テスト用
                List.of()
        );
    }
}
