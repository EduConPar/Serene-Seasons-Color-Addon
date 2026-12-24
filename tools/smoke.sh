#!/usr/bin/env bash
# Prueba rápida de un target en servidor: arranca con un mundo plano nuevo, deja correr unos ticks,
# cambia de estación por RCON, para y comprueba que:
#   - el mod se ha cargado (línea "Estaciones cargado"),
#   - los mixins han entrado de verdad en Serene Seasons (clases exportadas en .mixin.out),
#   - el contador de años se ha guardado en el mundo (data/estaciones_ciclos.dat).
# Uso: tools/smoke.sh neoforge-1.21.1 [comandos rcon extra...]
# Para probar varios targets a la vez, un puerto a cada uno: SMOKE_PORT=25610 tools/smoke.sh fabric-26.4
# (usa ese puerto para RCON y el siguiente para el juego).
set -u
export RCON_PORT=${SMOKE_PORT:-25599}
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
sed -i -E '/^(level-name|rcon\.port|server-port)=/d' "$dir/server.properties"
printf 'level-name=smoke\nrcon.port=%s\nserver-port=%s\n' "$RCON_PORT" "$((RCON_PORT + 1))" >> "$dir/server.properties"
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
# El tipo de precipitación de la playa sale del bioma de tierra más cercano, que se busca a nivel del
# mar (y=-63 en un mundo plano). Dos franjas de playa, una dentro de un desierto y otra de llanura. Se ve
# en los calderos: junto al desierto (oeste) siguen vacíos y junto a la llanura nevada (este) se llenan de
# nieve en polvo, nunca de agua. Se mide el interior: hasta 26.3 el borde entre biomas es difuso. La gamerule cambia de nombre en 1.21.11.
python3 tools/rcon.py "season set mid_winter" "fillbiome -32 -64 -32 -1 -56 31 minecraft:desert" \
	"fillbiome -20 -64 -32 -13 -56 31 minecraft:beach" "fillbiome 12 -64 -32 19 -56 31 minecraft:beach" \
	"fill -32 -60 -32 31 -60 31 cauldron" "gamerule random_tick_speed 300" "gamerule randomTickSpeed 300"
sleep 15
count() { python3 tools/rcon.py "fill $1 -60 -16 $2 -60 15 stone replace $3" | grep -oE '[0-9]+ block' | cut -d' ' -f1; }
drysnow=$(count -18 -15 powder_snow_cauldron); drywater=$(count -18 -15 water_cauldron)
wetsnow=$(count 14 17 powder_snow_cauldron); wetwater=$(count 14 17 water_cauldron)
python3 tools/rcon.py "save-all flush" stop > /dev/null
wait $pid
ok=1
calderos="junto al desierto nieve=${drysnow:-0} agua=${drywater:-0}; junto a la llanura nieve=${wetsnow:-0} agua=${wetwater:-0}"
if [ -n "$drysnow$drywater$wetwater" ]; then echo "  FALLA: precipitación en la playa ($calderos)"; ok=0
elif [ -z "$wetsnow" ]; then echo "  sin comprobar: precipitación en la playa (esta versión no la hace sin jugadores)"
else echo "  precipitación en la playa ($calderos)"; fi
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
