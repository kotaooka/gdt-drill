# Claude 向けの作業規則

## 作業の規則
- 作業の進め方・確かめ方・Issue・コミットの規則は app-dev-workflow スキルに従う。ここにはこのリポジトリ固有のことだけを書く。
- コミットの作者・コミッタは `kotaooka <115392256+kotaooka@users.noreply.github.com>`。コミット前にこのリポジトリで次を実行する。
  ```
  git config user.name "kotaooka"
  git config user.email "115392256+kotaooka@users.noreply.github.com"
  ```

## 消してはいけないファイル
- `docs/googlede6a9549483e5636.html` は Google Search Console の所有権確認ファイル。消すと所有権が外れる。

## 作業の前に
- `docs/development.md` を読む（ファイル構成・単位・実装のメモ・公開の手順がある）。
- 画面・README の色・字体・文言・配置は kotaooka/qc-workbench の `DESIGN.md` に従う。

## push する前に（CI と同じ確認。すべて通るまで push しない）
```
python tools/build.py && git diff --exit-code docs/index.html
node tests/test.js
python tests/verify.py
```
- push の前に、qc-workbench-new-tool スキルの「push の前の確認」（`references/verify.md`）を行う（上の検査に加え、docs/sw.js の更新漏れ、README の記載、計算・規格の表・期待値を変えたときの規格の照合をまとめて確かめる）。
- `git diff --exit-code` は埋め込みが最新かの確認。`python tools/build.py` で差分が出たら、その結果をコミットに含める。

## 検算の原則
- 期待値は規格の表・公表資料・独立した実装（別の言語・ライブラリで計算した値）の値にする。Claude 自身が計算した値を期待値にしない。

## 公開ファイルを更新したとき
- `src/` を変えたら `python tools/build.py` で `docs/index.html` を作り直す。
- `docs/sw.js` はページ本体を通信優先で取るので、`docs/index.html` を変えただけなら `docs/sw.js` は書き換えない。
- 保存するファイルを増やしたら `docs/sw.js` の `CORE` に足し、`CACHE` の末尾の番号を上げる。アイコンなど保存済みのファイルを差し替えたときも番号を上げる（上げないと古いものが残る）。
