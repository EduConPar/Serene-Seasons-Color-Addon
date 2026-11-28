#!/usr/bin/env bash
# tools/smoke.sh en todos los targets (o los que se pasen). Resumen en build/logs/smoke-summary.txt.
cd "$(dirname "$0")/.."
mkdir -p build/logs
targets=("$@"); [ ${#targets[@]} -eq 0 ] && targets=($(ls targets))
for t in "${targets[@]}"; do
	if timeout 1200 tools/smoke.sh "$t" > "build/logs/smoke-$t.log" 2>&1; then echo "OK    $t"; else echo "FALLA $t"; fi
done
