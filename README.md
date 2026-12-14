# kotlin-spring-opensearch-test-speedup

OpenSearch に事前データを投入するたびに発生していた3秒の待ちをなくして、テストを速くするサンプルです。

| API | データ取得先 | 用途 |
| --- | --- | --- |
| `GET /api/products?keyword=コーヒー&maxPrice=1200` | OpenSearch | 商品検索 |
| `GET /api/users/{userId}/orders` | MySQL | ユーザーの注文履歴 |

Kotlin 2.4 / Spring Boot 4.2 / Java 25 / OpenSearch 3.7 / opensearch-java / MySQL 8.4 / MyBatis / Testcontainers

## 何が遅かったのか

OpenSearch に書き込んだデータは、refresh されるまで検索にヒットしません。インデックスの定義（[opensearch/index.json](opensearch/index.json)）では、refresh の間隔を3秒にしています。

```json
"refresh_interval": "3s"
```

テストも同じ定義でインデックスを作り、1件ごとに事前データを入れ直します。投入は `refresh=wait_for` なので、次の refresh が来るまで毎回約3秒待っていました。待ち時間は **OpenSearch のテスト件数 × 約3秒** で増えていきます。

| | 投入時の指定 | 動き | 1件あたりの待ち |
| --- | --- | --- | --- |
| 改善前 | `Refresh.WaitFor`（`refresh=wait_for`） | 次の定期 refresh を待つ | 約3秒 |
| 改善後 | `Refresh.True`（`refresh=true`） | 投入と同時に refresh する | なし |

`refresh_interval` は変えていません。変えたのは、テストの事前データ投入の指定だけです（[SeedRefresh.kt](src/test/kotlin/com/example/sample/support/SeedRefresh.kt)、[OpenSearchSeeder.kt](src/test/kotlin/com/example/sample/support/OpenSearchSeeder.kt)）。

MySQL は比較用です。コミットした時点で読めるので、もともと待つ必要がありません。

## 計測結果

Apple Silicon の Mac、Docker に 2 CPU / 約6GB を割り当てて、各1回計測した値です。

| テストクラス | 件数 | 改善前（wait_for） | 改善後（即時反映） |
| --- | ---: | ---: | ---: |
| OrderRepository（MySQL） | 3 | 0.1秒 | 0.1秒 |
| ProductRepository（OpenSearch） | 4 | 12.4秒 | 0.3秒 |
| コンテナの起動 | 1 | 18.7秒 | 16.7秒 |
| 商品検索API | 3 | 9.4秒 | 0.5秒 |
| 注文履歴API | 2 | 0.2秒 | 0.2秒 |
| 合計 | 13 | 40.7秒 | 17.8秒 |

refresh を待たずに実行すると（`-PseedRefresh=none`）、OpenSearch のテストは検索にヒットせず4件落ちます。

## テストを動かす

Docker と JDK 25 が必要です。DB のコンテナはテストが自動で立てます。

```bash
./gradlew test
```

refresh の方法は `-PseedRefresh` で切り替えます（`immediate` がデフォルト、ほかに `wait_for` と `none`）。

```bash
./gradlew test --rerun -PseedRefresh=wait_for
```

両方を実行して、上の表を出します。

```bash
./scripts/compare-refresh.sh
```

## アプリを動かす

MySQL と OpenSearch を、事前データ入りで立てます。

```bash
docker compose up -d
```

```bash
./gradlew bootRun
```

```bash
curl -G localhost:8080/api/products --data-urlencode keyword=コーヒー -d maxPrice=1200
```

```bash
curl localhost:8080/api/users/1/orders
```

## 構成

```text
src/main/kotlin/com/example/sample
├── domain            Product, Order
├── infrastructure
│   ├── opensearch    ProductRepository (opensearch-java)
│   └── mysql         OrderRepository (MyBatis)
└── presentation      Controller

src/test/kotlin/com/example/sample
├── infrastructure    Repository のメソッド単位のテスト
├── api               API のリグレッションテスト
└── support           コンテナの起動と事前データの投入
```

注文履歴の SQL は [OrderRepository.xml](src/main/resources/mapper/OrderRepository.xml) にあります。

## 本番で `refresh=true` を使うときの注意

`refresh=true` は、書き込みのたびに小さなセグメントを作るので、書き込みの多い本番には向きません。ここではテストの事前データ投入だけに使っています。

参考: [Refresh index API (OpenSearch)](https://docs.opensearch.org/3.7/api-reference/index-apis/refresh/)
