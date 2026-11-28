# Serene Seasons Water Color Addon: Fabric 1.21.11

Port a **Fabric · Minecraft 1.21.11 · Java 21** del addon de NeoForge 1.21.1
(`../../Neoforge 1.21.1/estaciones`). Hace lo mismo que el fork privado de Serene Seasons, pero desde fuera y
con mixins, así que se instala encima del **Serene Seasons oficial**.

## Qué añade

| | Cómo |
|---|---|
| **Color absoluto por subestación** | El color de la estación pesa lo que diga la paleta y el del bioma se diluye, en vez de mezclarse por superposición. |
| **Color del agua** | Serene Seasons oficial no tiñe el agua; aquí sí, con su propio color y proporción por subestación. |
| **Color del bioma más cercano** | En playas, ríos y océanos el color se toma del bioma de tierra más cercano. |
| **Clima del bioma más cercano** | Lo mismo con la lluvia y la nieve. |
| **Nieve y hielo desactivables** | `snowAccumulation` e `iceFormation`. |
| **Contador de años** | `SeasonsApi.completedCycles(world)`, guardado en `data/estaciones_ciclos.dat` y sincronizado con el cliente. |
| **Colores editables** | Serene Seasons para Fabric lleva fijos en el código los colores de hierba, hojas y abedul. Aquí se ajustan en `subSeasonColors` y `tropicalSeasonColors`, junto con el agua y la mezcla. |
| **Transiciones suaves** *(nuevo en el port)* | Cada subestación se funde con la siguiente. Con Skipnight instalado usa su mismo desfase de fechas. |

## Config: `config/estaciones.json`

```json
{
  "absoluteColors": true,
  "changeWaterColor": true,
  "nearestBiomeColor": true,
  "nearestBiomePrecipitation": true,
  "snowAccumulation": true,
  "iceFormation": true,
  "smoothTransitions": true,
  "subSeasonColors": {
    "EARLY_SPRING": {
      "grassColor": "#B9DE95",
      "grassSaturation": -1.0,
      "foliageColor": "#F4C2D7",
      "foliageSaturation": -1.0,
      "birchColor": "#F4C2D7",
      "blendRatio": 0.9,
      "waterColor": "#3D57D6",
      "waterBlendRatio": 0.45
    }
    // ... las 12 subestaciones
  },
  "tropicalSeasonColors": {
    "EARLY_DRY": { "grassColor": "#FFFFFF", "grassSaturation": -1.0, "foliageColor": "#FFFFFF", "foliageSaturation": -1.0, "birchColor": "#80A755" }
    // ... las 6 estaciones tropicales
  }
}
```

- Colores en `#RRGGBB`. `#FFFFFF` (o `"none"`) es «no teñir».
- `grassSaturation` / `foliageSaturation`: multiplicador de saturación; `-1` la deja como esté. El abedul
  usa la de las hojas.
- `blendRatio`: cuánto pesa la estación sobre el color del bioma (0 = nada, 1 = todo). Solo con `absoluteColors`.
- `waterColor` / `waterBlendRatio`: el tinte del agua y su fuerza.
- Las estaciones tropicales usan la mezcla y el agua de la subestación en curso.
- Lo que falte o no se entienda se rellena con el valor de fábrica y el fichero se reescribe completo.
- **`/estaciones reload`** (comando de cliente, sin permisos): vuelve a leer el fichero y repinta el
  mundo sin reiniciar. Si el JSON está roto no cambia nada y avisa en el chat. Un fichero roto nunca
  se sobrescribe, tampoco al arrancar.
- El color lo pinta el cliente: el fichero tiene que estar en el `config/` de cada jugador.
- Si `change_grass_color`, `change_foliage_color` o `change_birch_color` están a `false` en el
  `seasons.toml` de Serene Seasons, esa parte no se tiñe, ponga lo que ponga aquí.

## Diferencias con la versión NeoForge

- Access widener (`estaciones.accesswidener`) en vez de access transformer.
- Los ganchos de clima de Serene Seasons 21.11 llevan un `int` más (nivel del mar).
- `CycleData` usa `PersistentStateType` + `Codec` (formato de guardado de 1.21.5+).
- Red con `PayloadTypeRegistry`/`ServerPlayNetworking` de Fabric API.
- Colores editables: Serene Seasons 21.11 para Fabric no tiene `grass_colour` y compañía en su
  `seasons.toml` (la 10.1 de NeoForge sí). En los dos loaders `SeasonColorProviderMixin` hace que
  los getters de `Season.SubSeason` y `Season.TropicalSeason` devuelvan los de `estaciones.json`.
- `smoothTransitions`: los resolutores de este mod no pasan por `SeasonColorUtil`, así que el
  fundido de Skipnight ya no se vería; el port lo hace él mismo.

## Instalación

Cliente **y** servidor: Fabric API, Serene Seasons **oficial** 21.11.x, GlitchCore y este jar.
**No** uses a la vez el jar parcheado (fork) de Serene Seasons: haría todo esto dos veces.

## Compilar

```sh
./gradlew build      # jar en build/libs
./gradlew runServer  # servidor de pruebas con Serene Seasons oficial
```

Licencia MIT. No está afiliado al equipo de Serene Seasons.
