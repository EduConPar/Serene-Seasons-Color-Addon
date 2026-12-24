# Estaciones (Serene Seasons Water Color Addon), multi-loader

Lo que el fork privado de Serene Seasons hacía, hecho desde fuera con mixins, para NeoForge y Fabric
de Minecraft 1.21.1 a 26.4. Qué añade y por qué existe: `README-fabric-original.md` (el README del
proyecto de Fabric 1.21.11, que sigue valiendo).

Sale de juntar los dos proyectos de una sola versión, `Neoforge 1.21.1/estaciones/` y
`Fabric 1.21.11/estaciones-fabric/` (los dos en la 0.2.2), que se dejan como estaban. La estructura
es la de `Neoforge 1.21.1/hiddenspoils/` y la guía general es `Visual/PORTEO-MODS.md` (fuera de este repo).

## Versiones

Un jar por loader y versión de Minecraft (22 en total):

| Minecraft | NeoForge | Fabric (versiones que acepta el jar) | Serene Seasons contra el que se compila |
|---|---|---|---|
| 1.21.1  | 21.1   | 1.21 – 1.21.1   | 10.1.0.9 |
| 1.21.3  | 21.3   | 1.21.2 – 1.21.3 | 10.2.0.3 |
| 1.21.4  | 21.4   | 1.21.4          | 10.4.0.6 |
| 1.21.5  | 21.5   | 1.21.5          | 10.5.0.5 |
| 1.21.8  | 21.8   | 1.21.6 – 1.21.8 | 21.8.0.0 |
| 1.21.10 | 21.10  | 1.21.9 – 1.21.10 | Fabric 21.10.0.0, NeoForge 21.9.0.1 |
| 1.21.11 | 21.11  | 1.21.11         | 21.11.0.4 |
| 26.1.2  | 26.1.2 | 26.1 – 26.1.2   | 26.1.2.0.7 |
| 26.2    | 26.2   | 26.2            | 26.1.2.0.6 (el jar de 26.2) |
| 26.3    | 26.3   | 26.3            | 26.1.2.0.7 (el jar de 26.3) |
| 26.4    | 26.4 (beta) | 26.4         | 26.1.2.0.13 (el jar de 26.4) |

- NeoForge no tiene versión estable para 1.21.2, 1.21.6, 1.21.7 ni 1.21.9: esas solo las cubre Fabric.
- Serene Seasons para Fabric pide su versión exacta de Minecraft, así que cada versión de Minecraft
  tiene su propio jar de Serene Seasons. En los jars de Fabric que valen para varias versiones se
  pide la serie de Serene Seasons más antigua de su franja (`ss_min` en el `gradle.properties` del
  target): 10.0 en 1.21, 21.6 en 1.21.6 y 21.8 en 1.21.9. Se comprobó con `javap` que esos jars
  tienen los mismos métodos que usa este mod, pero solo se ha arrancado la versión con la que se compila.
- Serene Seasons y GlitchCore son All Rights Reserved: no se incluyen. Gradle los baja del maven de
  Modrinth (`maven.modrinth:serene-seasons:<id de versión>`) solo para compilar y para `runServer`.
  Los ids están en el `gradle.properties` de cada target.

## Estructura

    common/src/main/        config, paleta, contador de años, colores, mixins de Serene Seasons
    common/src/mc-A-B/      lo que cambia entre versiones (Compat, CycleData, SeasonHooksMixin)
    neoforge/src/main/      entrada de NeoForge (EstacionesNeoForge), Platform, mixin plugin,
                            neoforge.mods.toml y el access transformer
    fabric/src/main/        entrada de Fabric (EstacionesFabric/Client), Platform, mixin plugin,
                            fabric.mod.json; el access widener está en fabric/src/mc-*/
    targets/<loader>-<mc>/  un subproyecto por jar; solo tiene su gradle.properties
    gradle/                 common.gradle (elige carpetas), neoforge.gradle y fabric.gradle
    tools/                  compile-all.sh, smoke.sh (prueba de servidor), rcon.py, src.sh

- `Platform` y `EstacionesMixinPlugin` existen con el mismo nombre y los mismos métodos en
  `neoforge/` y en `fabric/`: el código común los llama sin saber qué loader hay debajo.
- `Compat` reúne lo de Minecraft que cambia de nombre: `ResourceLocation`→`Identifier` (1.21.11),
  `registryOrThrow`→`lookupOrThrow` (1.21.3), la gamerule de Serene Seasons (1.21.11)...
- `CycleData` se guarda con NBT a mano hasta 1.21.4 y con un `Codec` desde 1.21.5, con las mismas
  claves: un mundo conserva la cuenta de años al cambiar de versión o de loader.
- `SeasonHooksMixin`: desde 1.21.3 los ganchos de Serene Seasons llevan el nivel del mar.

## Compilar y probar

Gradle se ejecuta con Java 25 (lo descarga solo la primera vez).

    ./gradlew :neoforge-26.3:build     # un jar: targets/neoforge-26.3/build/libs/
    ./gradlew collectJars              # todos los jars publicables en build/release/fabric/ y neoforge/
    tools/compile-all.sh               # compila cada target y resume (logs en build/logs/)
    tools/smoke.sh fabric-1.21.5       # servidor de ese target: mod cargado, mixins, contador guardado
    ./gradlew :fabric-1.21.11:runClient

Los mundos y carpetas de ejecución están en `run/<target>/`.

### 26.4 y 26.3 (2026-12-23, versión 0.3.1)

- 26.4 y 26.3 pasan `tools/smoke.sh` en los dos loaders; 26.3, con Serene Seasons 26.1.2.0.7 y .12.
- **Cliente de 26.4 probado** en Fabric y NeoForge con el jar publicable: hierba, hojas, abedul y agua
  cambian en verano, otoño e invierno. Sin probar: `/estaciones reload` y Minecraft 26.4.1.
- Serene Seasons 26.1.2.0.13 para Fabric pide exactamente Minecraft 26.4: en 26.4.1 no carga.
- Los demás targets solo se han recompilado (Loom pasa a 1.19.7).
- `SnowConfig` (desde 26.3) busca la opción de nieve por reflexión: cambia de nombre en la 26.1.2.0.11.

### Qué está probado (2026-11-26, versión 0.3.0)

- **Los 20 targets compilan** (`tools/compile-all.sh`) y **pasan `tools/smoke.sh`** en servidor de
  desarrollo, empezando sin config (como una instalación nueva): el mod carga; `SeasonHooksMixin`,
  `SeasonColorProviderMixin` y `SeasonsConfigMixin` entran en Serene Seasons (clases exportadas en
  `.mixin.out`); el contador de años se guarda en el mundo; y `seasons.toml` queda con los colores de
  Serene Seasons y no con los de este mod (el fallo de 1.21.1, ver `CHANGELOG.md`).
- **Jars publicables** (`collectJars`): sin clases de Serene Seasons ni GlitchCore, metadatos con los
  rangos de cada target, y en Fabric 1.21.x el access widener y los mixins remapeados a intermediary.
- **Sin probar**: el cliente (los colores en pantalla, `SeasonColorHandlersMixin`, el paquete del año
  y `/estaciones reload`) en ninguna versión; los jars de Fabric en las versiones de su franja que no
  son la de compilación (1.21, 1.21.2, 1.21.6, 1.21.7, 1.21.9, 26.1, 26.1.1); y ninguno de los jars en
  un servidor o cliente real fuera de Gradle. `SeasonColorHandlersMixin` apunta a
  `registerGrassAndFoliageColorHandlers`, que se comprobó con `javap` que existe en los 20 Serene
  Seasons, pero eso no prueba que el color salga bien.
- Las comprobaciones de `smoke.sh` necesitan `-Destaciones.smoke=true`, que solo pone el `runServer`
  de Gradle: hace que el mod cargue `SeasonHooks` al arrancar, porque en un servidor sin jugadores
  Minecraft no la usa nunca.

El director de capturas del proyecto de Fabric (`src/director`) no se ha traído: sigue en
`Fabric 1.21.11/estaciones-fabric/`.
