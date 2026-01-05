1.structuralLoc
クラスの { から } までの行数(空行を含む概算)

2.codeLoc
クラス範囲の内、コメントや空行を除いたコードと思われる行数

3.commentLines / commentRatio
コメントが含まれる行数や割合

4.methodCount / publicMethodCount
メソッドの総数や公開APIの数

5.fieldCount
フィールドの数

6.importCount
ファイル単位のimportの数

7.maxMethodLoc + maxMethodName
クラス内で最も長いメソッドの行数とそのメソッド名

8.WMC相当 (分岐数合計)
複雑度の近似(if / for / foreach / while / do / ? : / catch / && / || などを数える)

9.低凝集 (フィールド共有率)
メソッド同士が同じフィールドを触る割合