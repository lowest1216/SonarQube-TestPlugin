package org.sonar.rules;

import org.sonar.api.Plugin;

/*
* puginのエントリーポイントとなるクラス。
* ここでルール定義クラスとルール実装クラスの登録を行う。
 */
public class MyPlugin implements Plugin {

    @Override
    public void define(Context context) {
    	context.addExtensions(
    			MyRulesDefinition.class,
    			MyCheckRegistrar.class
    			);
    	
    }
}
