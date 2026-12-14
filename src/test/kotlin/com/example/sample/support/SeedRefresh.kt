package com.example.sample.support

import org.opensearch.client.opensearch._types.Refresh

/** OpenSearch に事前データを投入するときの refresh の方法。`-PseedRefresh=wait_for` のように切り替える。 */
enum class SeedRefresh(val refresh: Refresh) {
    /** refresh を待たない。待ちが必要なことを確認するためのもの。 */
    NONE(Refresh.False),

    /** 改善前: 次の定期 refresh が終わるまで、投入のレスポンスを待つ。 */
    WAIT_FOR(Refresh.WaitFor),

    /** 改善後: 投入と同時に refresh する。 */
    IMMEDIATE(Refresh.True),
    ;

    companion object {
        val current: SeedRefresh = valueOf(System.getProperty("seed.refresh", "immediate").uppercase())
    }
}
