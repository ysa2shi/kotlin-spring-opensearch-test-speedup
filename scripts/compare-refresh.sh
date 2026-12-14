#!/bin/sh
# 事前データ投入時の refresh の方法ごとに全テストを実行し、テストクラス別の秒数を Markdown の表で出す。
set -eu
cd "$(dirname "$0")/.."

results=build/compare-refresh
mkdir -p "$results"

for refresh in wait_for immediate; do
    echo "== seedRefresh=$refresh" >&2
    ./gradlew test --rerun --console=plain -PseedRefresh="$refresh" >&2
    for xml in build/test-results/test/TEST-*.xml; do
        sed -n 's/.*<testsuite name="\([^"]*\)" tests="\([0-9]*\)".* time="\([0-9.]*\)".*/\1|\2|\3/p' "$xml"
    done | sort > "$results/$refresh.txt"
done

echo "| テストクラス | 件数 | 改善前（wait_for） | 改善後（即時反映） |"
echo "| --- | ---: | ---: | ---: |"
join -t "|" "$results/wait_for.txt" "$results/immediate.txt" | awk -F '|' '
    { printf "| %s | %d | %.1f秒 | %.1f秒 |\n", $1, $2, $3, $5 }
    { tests += $2; wait_for += $3; immediate += $5 }
    END { printf "| 合計 | %d | %.1f秒 | %.1f秒 |\n", tests, wait_for, immediate }
'
