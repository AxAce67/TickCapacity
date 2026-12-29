<div align="center">

<img src=".github/icon.png" width="96" height="96" alt="">

# TickCapacity

サーバーの性能を測り、快適に遊べる人数を見積もる（Minecraft プラグイン、Paper / Purpur）

[![build](https://img.shields.io/github/actions/workflow/status/AxAce67/TickCapacity/ci.yml?branch=main&label=build)](https://github.com/AxAce67/TickCapacity/actions/workflows/ci.yml) [![release](https://img.shields.io/github/v/release/AxAce67/TickCapacity?include_prereleases&label=release)](https://github.com/AxAce67/TickCapacity/releases) [![license](https://img.shields.io/github/license/AxAce67/TickCapacity)](LICENSE)<br>
![Minecraft](https://img.shields.io/badge/Minecraft-1.20.6%E2%80%9326.3-62B47A) ![server](https://img.shields.io/badge/server-Paper%20%7C%20Purpur-1E88E5) ![Java](https://img.shields.io/badge/Java-21%2B-E76F00)

[English](README.md) | **日本語**

</div>

ダウンロード: [CraftShelf](https://shelf.aki.sh/p/tickcapacity) · [GitHub Releases](https://github.com/AxAce67/TickCapacity/releases)

サーバーの定員を決めるときに、普段のプレイ記録から同時に遊べる人数を見積もります。`/tc` で、快適に遊べる「推奨」と、20 TPS を維持できなくなる「限界」を確認できます。

<img src=".github/images/ja/dashboard.jpg" width="100%" alt="/tc の画面">

## できること

- 普段どおりに遊んでいる間の記録から、入れる人数を見積もります。見積もりがどれくらい確かかも表示します
- 公開前のサーバーでは、仮想プレイヤーを増やして試すベンチマークが使えます。専用のワールドで動き、いつものワールドには触れません
- 重い原因と、直し方の案を出します
- TPS と人数を、ボスバー、アクションバー、タブリストに出しておけます
- 重い状態が続いたときや、人数が推奨を超えたときに、管理者と Discord へ知らせます
- グラフ付きのレポートをファイルに書き出せます

## はじめ方

1. jar を `plugins/` に入れてサーバーを起動します。3 分後から、10 秒ごとに記録が始まります。
2. ゲームで `/tc` と打ちます。最後の行に、次にやることが出ます。使えるのは OP だけです。
3. あとは普段どおりに遊びます。数日たつと、見積もりが正確になります。

急ぐときは、誰もいない時間に `/tc bench start` と打つと、3〜6 分でおおよその人数が出ます。仮想プレイヤーは本物より軽いので、数日分の記録から出した人数のほうが確かです。

### 定員を増やす前に

`/tc capacity details` で時間帯や遊び方による違いを確認します。混雑時だけ重い場合は、その時間に `/tc perf` を開き、処理時間やワールドごとの負荷を見比べてください。

### 公開前と公開後の数字を比べる

| 時期 | 確認すること |
|---|---|
| 公開前 | 誰もいないときに `/tc bench start` を実行し、最初の目安を取る |
| 公開後 | 人数の違う時間帯で記録が集まったら、`/tc capacity details` で遊び方ごとの違いを見る |
| 定員を変える前 | `/tc report` でグラフ付きの HTML と Markdown を保存する |

![測定用の地形を段階的に準備する様子](docs/images/bench-ja.gif)

### 測定結果の「信頼度」を読む

撮影では仮想プレイヤーを 3 人ずつ 9 人まで増やしました。最後まで処理時間の上限に届かず、結果の信頼度は「低」です。表示された推奨 89 人まで実際に遊べたわけではありません。

撮影では 1 段階 9 秒に短縮し、最後の表示は撮影者を含めて 10 人です。通常は誰もいないときに `/tc bench start` を使い、公開後は混雑時の `/tc` の記録と比べてください。

<details>
<summary>実演を見る　測定結果の「信頼度」を読む</summary>

![仮想プレイヤーが9人まで増え、信頼度が低い結果が出る](docs/images/benchmark-ja.gif)

</details>

## コマンドと権限

`/tc` は `/tickcapacity` の省略形です。`/tc` の画面のボタンから、どの画面へも移れます。数字にカーソルを合わせると、説明が出ます。

| コマンド | 権限 | 内容 |
|---|---|---|
| `/tc` | `tickcapacity.use` | 今の状態、人数、注意点、次にやること |
| `/tc capacity [details]` | `tickcapacity.use` | 何人入れるか。遊び方や時間帯による違いも見られる |
| `/tc perf` | `tickcapacity.use` | TPS、処理時間、CPU、メモリ、ワールドの負荷。重い原因と直し方の案も出す |
| `/tc monitor [bossbar\|actionbar\|tab\|off]` | `tickcapacity.use` | 画面に出しておく。選んだ場所はプレイヤーごとに覚える |
| `/tc bench` | `tickcapacity.use` | ベンチマークの説明と前回の結果 |
| `/tc bench start [回数] [force]`、`stop` | `tickcapacity.admin` | ベンチマークを始める、止める |
| `/tc bench list`、`compare <ID> <ID>` | `tickcapacity.use` | 保存した結果の一覧、2 つの比較 |
| `/tc report` | `tickcapacity.admin` | グラフ付きのレポートを作る（Markdown と HTML） |
| `/tc admin reload\|alerts\|alert-test\|calibration-reset\|profile [秒]` | `tickcapacity.admin` | 管理用 |

どちらの権限も、初期設定では OP だけが使えます。

## 設定

`plugins/TickCapacity/config.yml` にあり、すべての項目に英語の説明が付いています。よく変えるものは次のとおりです。

| 項目 | 初期設定 | 内容 |
|---|---|---|
| `language` | `auto` | メッセージの言語。`auto`、`en`、`ja` |
| `update-check` | `true` | 新しい版が出たことを、管理者とコンソールに知らせる |
| `estimation.comfortable-mspt` | `30.0` | 快適とみなす処理時間の平均（ミリ秒） |
| `estimation.limit-mspt` | `50.0` | 20 TPS を保てなくなる処理時間の平均（ミリ秒） |
| `benchmark.max-virtual-players` | `40` | ベンチマークの最大人数 |
| `benchmark.movement-blocks-per-second` | `0` | 仮想プレイヤーを歩かせて地形を生成させる（例: `4.3`） |
| `benchmark.progress-display` | `[bossbar]` | 進み具合を出す場所。`bossbar`、`actionbar`、`tab` から選ぶ（いくつでも可） |
| `monitor.default-display` | `[bossbar]` | `/tc monitor` とだけ打ったときに出す場所 |
| `alerts.mspt-threshold` | `45.0` | 処理時間の 30 秒間の平均がこれを超え続けたら知らせる |
| `alerts.discord-webhook` | 空 | Discord の Webhook URL |

## 画面の表示とお知らせ

`/tc monitor` で、ボスバー、アクションバー、タブリストに `TPS 20.0 | MSPT 12.3 ms | 14/28` のように出しておけます。最後の数字は、
今の人数と推奨の人数です。ベンチマークの進み具合も、同じ場所に出せます。

次のときに、オンラインの管理者とコンソールに知らせます。設定すれば Discord にも送ります。

- 重い状態が続いたときと、それが直ったとき
- 人数が推奨や限界を超えたとき（見積もりの確かさが「中」以上のときだけ）

`/tc admin alert-test` で、試しに送れます。

## 見積もりの仕組み

Minecraft のサーバーは、1 秒に 20 回の処理をします。1 回が 50 ミリ秒以内に終われば、重くなりません。TickCapacity は、人数が増えると
この時間がどれだけ延びるかを調べて、何人まで入れるかを計算します。

### 普段の記録から

10 秒ごとに、人数と処理時間などを記録します。人数と処理時間の関係から、次の 2 つを出します。

- **推奨**: 処理時間が平均 30 ミリ秒以内で、一時的に重くなってもほぼ 50 ミリ秒に収まる人数
- **限界**: 処理時間が平均 50 ミリ秒になる人数

見積もりの確かさは、低、中、高で示します。多くの人数で遊んだ記録や、何日分もの記録があるほど確かになります。3 日分たまるまでは、
高くても「中」です。

### ベンチマーク

`/tc bench start` と打つと、専用のワールド `tickcapacity_benchmark` に仮想プレイヤーを少しずつ増やし、どこで重くなるかを調べます。
いつものワールドには触れません。

- 限界に達する、メモリに入りきらなくなる、設定した最大の人数（40 人）になる、のどれかで終わります。どれで終わったかは結果に出ます。
- 途中で誰かが入ってきたら、すぐに止まります。止めたくないときは `force` を付けて始めます。
- `/tc bench start 3` のように回数を付けると、まとめて測るので、結果のばらつきが減ります。

仮想プレイヤーは本物より軽いので、結果は目安です。正確な人数は、普段の記録のほうが確かです。

計算の方法と、ベンチマークを本物に近づける設定は、[docs/estimate.ja.md](docs/estimate.ja.md) にあります。

## ファイル

```
plugins/TickCapacity/
├── config.yml
├── samples/YYYY-MM-DD.csv      サンプル（1日1ファイル、30日で削除）
├── results/<id>.json           ベンチマーク結果
├── calibration.json            ベンチマークの補正値
└── reports/report-<日時>.md / .html
```

## 動作環境

- Paper 1.20.6〜26.3、または Purpur などの派生版。Spigot と Folia では動きません
- Java 21 以降
- メッセージは日本語と英語。それぞれの人のゲームの言語に合わせます。`config.yml` の `language` で決めることもできます
- サーバーのバージョンや人数などの統計を、匿名で [bStats](https://bstats.org) に送ります。止めるには `plugins/bStats/config.yml` で `enabled: false` にします
- 新しい版があるかを、1 日 2 回 [CraftShelf](https://shelf.aki.sh) に問い合わせます。送るのは、このプラグインと Minecraft のバージョンだけです。止めるには `config.yml` で `update-check: false` にします

## 対応バージョン

Paper 1.20.6 の API でビルドしています。新しい機能は起動時に検出して、あれば使います
（ログの `Server features: ...` で確認できます）。

| 機能 | 使うバージョン | それより古い場合 |
|---|---|---|
| 無人時の一時停止への対応 | 1.21.2+ | 一時停止しないので不要 |
| `GameRules` の定数 | 26.x | 従来の `GameRule` の定数 |
| `Mob#setPersistenceRequired` | 26.3+ | `setRemoveWhenFarAway(false)` |
| 権限がない人にコマンドを隠す | 1.21+ | 権限の確認はするが、Tab 補完には出る |

1.20.6、1.21.1、1.21.4、1.21.8、1.21.11、26.1.2、26.2、26.3 で動作を確認しています。

## ビルドとテスト

```bash
./gradlew build                                   # コンパイル・単体テスト・build/libs/TickCapacity-<version>.jar
./gradlew runServer                               # プラグイン入りのテスト用 Paper サーバー
scripts/smoke-test.sh 1.20.6 1.21.4 26.3          # 実サーバーで全コマンドと短いベンチマークを試す
```

起動テストは Paper を `run/smoke/<version>/` にダウンロードします（チェックサムを確認）。GitHub Actions
では、単体テストと、対応する全バージョンでの起動テストを実行します（26 より前は Java 21 で動かします）。

| パッケージ | |
|---|---|
| `core` | 統計と推定。Bukkit に依存せず、単体テストあり |
| `bench` | ベンチマーク（進行、仮想プレイヤー、地形の読み込み、ワールド管理） |
| `monitor`、`sampling` | tick の計測、JVM の指標、CSV への記録 |
| `capacity` | 推定結果のキャッシュと補正 |
| `display`、`alert` | ボスバー・アクションバー・タブリスト、アラート |
| `report`、`command` | チャット画面、レポート、`/tc` コマンド |
| `compat` | サーバーのバージョンごとの違いの吸収 |

## ライセンス

[MIT](LICENSE)
