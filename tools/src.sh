#!/usr/bin/env bash
# Muestra una clase del código de una versión:
#   tools/src.sh 26.3 net/minecraft/world/Container [patrón]          (Minecraft + NeoForge)
#   tools/src.sh forge-26.3 net/minecraftforge/common/util/FakePlayer (Minecraft + Forge)
cd "$(dirname "$0")/.."
if [[ $1 == forge-* ]]; then
	mc=${1#forge-}; fv=$(grep ^forge_version targets/$1/gradle.properties | cut -d= -f2)
	jars=$(ls .gradle/mavenizer/repo/net/minecraftforge/forge/$mc-$fv/forge-$mc-$fv-sources.jar 2>/dev/null)
else
	neo=$(grep ^neoforge_version targets/neoforge-$1/gradle.properties | cut -d= -f2)
	jars="$(ls targets/neoforge-$1/build/moddev/artifacts/*-sources.jar 2>/dev/null) $(find ~/.gradle/caches/modules-2 -path "*net.neoforged/neoforge/$neo/*" -name "neoforge-$neo-sources.jar" 2>/dev/null)"
fi
for jar in $jars; do
	unzip -l "$jar" "$2.java" >/dev/null 2>&1 || continue
	if [ -n "${3:-}" ]; then unzip -p "$jar" "$2.java" | grep -nE "$3"; else unzip -p "$jar" "$2.java"; fi
	exit 0
done
echo "no encontrado: $2 ($1)"; exit 1
