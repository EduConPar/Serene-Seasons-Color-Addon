#!/usr/bin/env bash
# Compila cada target por separado y resume qué falla. Uso: tools/compile-all.sh [target...]
cd "$(dirname "$0")/.."
mkdir -p build/logs
targets=("$@"); [ ${#targets[@]} -eq 0 ] && targets=($(ls targets))
for t in "${targets[@]}"; do
	if ./gradlew ":$t:compileJava" --console=plain > "build/logs/$t.log" 2>&1; then echo "OK    $t"
	else echo "FALLA $t ($(grep -c 'error:' build/logs/$t.log) errores)"; fi
done
