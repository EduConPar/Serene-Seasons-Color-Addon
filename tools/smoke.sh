#!/usr/bin/env bash
# Prueba rápida de un target en servidor: arranca con un mundo plano nuevo, deja correr unos ticks,
# cambia de estación por RCON, para y comprueba que:
#   - el mod se ha cargado (línea "Estaciones cargado"),
#   - los mixins han entrado de verdad en Serene Seasons (clases exportadas en .mixin.out),
#   - el contador de años se ha guardado en el mundo (data/estaciones_ciclos.dat).
# Uso: tools/smoke.sh neoforge-1.21.1 [comandos rcon extra...]
set -u
cd "$(dirname "$0")/.."
target=$1; shift
dir=run/$target/server
mkdir -p "$dir"
echo "eula=true" > "$dir/eula.txt"
if [ ! -f "$dir/server.properties" ]; then
	cat > "$dir/server.properties" <<PROPS
enable-rcon=true
rcon.password=test
rcon.port=25599
broadcast-rcon-to-ops=false
online-mode=false
level-type=minecraft\:flat
spawn-protection=0
generate-structures=false
PROPS
fi
cp "$dir/server.properties" "$dir/server.properties.bak"
sed -i '/^level-name=/d' "$dir/server.properties"; echo "level-name=smoke" >> "$dir/server.properties"
# Como una instalación nueva: sin config de Serene Seasons ni de este mod.
rm -rf "$dir/smoke" "$dir/.mixin.out" "$dir/config/sereneseasons" "$dir/config/estaciones.json"
trap 'mv "$dir/server.properties.bak" "$dir/server.properties"' EXIT
log=$(mktemp)
./gradlew ":$target:runServer" --console=plain > "$log" 2>&1 &
pid=$!
for _ in $(seq 900); do
	grep -qE 'Done \(|BUILD FAILED|Crash|FATAL' "$log" && break
	kill -0 $pid 2>/dev/null || break
	sleep 1
done
if ! grep -q 'Done (' "$log"; then
	echo "SERVER FAILED ($log)"; grep -E 'error|Error|FATAL|Exception|What went wrong' -A4 "$log" | head -40
	kill $pid 2>/dev/null; exit 1
fi
# Desde 1.21.9 el spawn ya no queda cargado sin jugadores. Con chunks que hacen tick y lluvia,
# vanilla pasa por los ganchos de nieve y lluvia de Serene Seasons y carga SeasonHooks.
python3 tools/rcon.py "forceload add -32 -32 32 32" > /dev/null
python3 tools/rcon.py "season set early_winter" "weather rain" "time add 100" "$@"
sleep 15
python3 tools/rcon.py "save-all flush" stop > /dev/null
wait $pid
ok=1
grep -q 'Estaciones cargado' "$log" && echo "  mod cargado" || { echo "  FALTA: Estaciones cargado"; ok=0; }
hooks=$(find "$dir/.mixin.out" -path '*sereneseasons/season/SeasonHooks.class' 2>/dev/null | head -1)
if [ -n "$hooks" ] && grep -qa 'estaciones\$snow' "$hooks" && grep -qa 'estaciones\$precipitation' "$hooks"; then echo "  mixin SeasonHooks aplicado"; else echo "  FALTA: mixin SeasonHooks"; ok=0; fi
sub=$(find "$dir/.mixin.out" -path '*sereneseasons/api/season/Season$SubSeason.class' 2>/dev/null | head -1)
if [ -n "$sub" ] && grep -qa 'estaciones\$birch' "$sub"; then echo "  mixin SeasonColorProvider aplicado"; else echo "  FALTA: mixin SeasonColorProvider"; ok=0; fi
# Hasta 1.21.11: smoke/data/estaciones_ciclos.dat. Desde 26.1: smoke/dimensions/minecraft/overworld/data/estaciones/ciclos.dat.
cycles=$(find "$dir/smoke" \( -path '*/data/estaciones_ciclos.dat' -o -path '*/data/estaciones/ciclos.dat' \) 2>/dev/null | head -1)
[ -n "$cycles" ] && echo "  contador de años guardado (${cycles#$dir/smoke/})" || { echo "  FALTA: fichero del contador de años"; ok=0; }
# Serene Seasons 10.1 escribe en seasons.toml lo que devuelven sus getters de color; si ahí acaba la
# paleta de este mod (0xC25A2E es la hierba de LATE_AUTUMN), al volver a arrancar no sabe leerlo.
if grep -q 'C25A2E' "$dir/config/sereneseasons/seasons.toml" 2>/dev/null; then echo "  FALLA: seasons.toml tiene la paleta del mod"; ok=0; else echo "  seasons.toml con los colores de Serene Seasons"; fi
grep -iE 'ERROR|Exception' "$log" | grep -v -E 'RCON' | head -10
echo "log: $log"
[ $ok = 1 ] && echo "SMOKE OK $target" || { echo "SMOKE FALLA $target"; exit 1; }
