# Serene Seasons Water Color Addon

**Serene Seasons add-on: every season color editable in one config file, absolute seasonal colors, tinted water, smooth transitions between sub-seasons, coastlines that follow the land next to them, and a year counter other mods can read.**

Serene Seasons paints the world by laying a seasonal tint over each biome's own color. That works, but the color of a place ends up depending as much on the biome as on the season, on Fabric the colors can't be changed at all, every sub-season change is a sudden jump, water never changes, beaches and rivers stay summer-green in the middle of winter, and nothing keeps track of how many years the world has lived through.

This add-on fixes all of that from the outside. It adds no seasons and no items, only one client command to reload colors: install the official Serene Seasons as usual and drop this next to it.

Available for **NeoForge 1.21.1** and **Fabric 1.21.11**.

## What it changes

**Edit every season color.** Grass, foliage and birch colors, their saturation, how strongly the season covers the biome, and the water tint: all of it is set per sub-season (and per tropical season) in `config/estaciones.json`, the same way on NeoForge and on Fabric. Serene Seasons for Fabric has these colors hard-coded, so this is the only way to change them there. Birch leaves and any other mod that reads season colors through the Serene Seasons API pick up your values too. Type `/estaciones reload` to apply your changes in game, without restarting.

**Smooth transitions.** Grass, foliage and water fade gradually from one sub-season into the next over the whole sub-season, instead of switching color all at once when it ends. Tropical biomes fade between their tropical seasons the same way. If warMod or SkipNight is installed, the fade follows their calendar, so equinoxes and solstices land on their real dates.

**Absolute colors per sub-season.** Grass and foliage can be pushed all the way to the season's own color instead of being blended over the biome's. How far is set per sub-season, and the default palette uses it: pink cherry-blossom springs, deep green summers, orange autumns and ice-white winters.

**Water follows the season too.** Vanilla water never changes color; here each sub-season has its own tint and its own blend strength, from a faint winter blue to no tint at all.

**Coastlines borrow from the land.** Beaches, rivers and oceans take both their color and their precipitation from the nearest land biome, so the shore no longer cuts a hard green line across a snowed-in coast, and it rains on the beach the same way it rains one block inland.

**Snow and ice can be switched off separately.** Two independent toggles: one for snow piling up, one for ice forming. Useful when you want visible winters without half the map freezing over.

**A year counter.** Serene Seasons knows which sub-season it is, but not how many years have passed. This add-on watches the season cycle roll over, stores the count in the world's own save data and syncs it to clients on login and on dimension change. Other mods read it through `SeasonsApi.completedCycles(level)`.

## Config

One file, `config/estaciones.json`:

```json
{
  "absoluteColors": true,
  "changeWaterColor": true,
  "nearestBiomeColor": true,
  "nearestBiomePrecipitation": true,
  "snowAccumulation": true,
  "iceFormation": true,
  "smoothTransitions": true
}
```

### Season colors

The same file holds the colors, under `subSeasonColors` (the 12 sub-seasons, `EARLY_SPRING` to `LATE_WINTER`) and `tropicalSeasonColors` (the 6 tropical seasons, `EARLY_DRY` to `LATE_WET`). They come with a ready-made palette (pink springs, deep green summers, orange autumns, ice-white winters) that you can change entry by entry:

```json
"subSeasonColors": {
  "MID_AUTUMN": {
    "grassColor": "#C65F2C",
    "grassSaturation": -1.0,
    "foliageColor": "#D4521F",
    "foliageSaturation": -1.0,
    "birchColor": "#D4521F",
    "blendRatio": 0.9,
    "waterColor": "#7A6440",
    "waterBlendRatio": 0.4
  }
}
```

| Field | What it does |
|---|---|
| `grassColor`, `foliageColor`, `birchColor` | The season's color, as `#RRGGBB`. `#FFFFFF` or `"none"` means no tint. |
| `grassSaturation`, `foliageSaturation` | Saturation multiplier. `-1` leaves it unchanged. Birch uses the foliage one. |
| `blendRatio` | How much the season's color covers the biome's: `0` = not at all, `1` = completely. Used when `absoluteColors` is on. |
| `waterColor`, `waterBlendRatio` | The water tint and how strong it is. |

Tropical seasons only have the grass, foliage and birch fields; they use the blend and water settings of the current sub-season. Missing or invalid values fall back to the default and are reported in the log.

**Reloading in game:** edit the file, then type `/estaciones reload`. The colors are reloaded and the world is redrawn. It is a client command, so it needs no permissions. If the file has a syntax error, nothing changes and the chat tells you where the error is; a broken file is never overwritten.

Colors are drawn on the client, so every player needs the same `config/estaciones.json`. If your modpack syncs configs, include it. On NeoForge, the color values in Serene Seasons' own `seasons.toml` no longer have any effect while this add-on is installed; its `change_grass_color`, `change_foliage_color` and `change_birch_color` toggles still do.

Everything else — which dimensions, how long a sub-season lasts — stays in Serene Seasons' own `seasons.toml`. New options are added to your existing file automatically when you update.

## Requirements

| | NeoForge | Fabric |
|---|---|---|
| Minecraft | 1.21.1 | 1.21.11 |
| Loader | NeoForge 21.1 | Fabric Loader 0.19+ and Fabric API |
| Serene Seasons | 10.1 or newer | 21.11 or newer |

Install on both the client and the server: the colors are drawn client-side, the weather and the year counter run on the server.

Use it with the **official** Serene Seasons. A patched Serene Seasons build that already tints water would apply the effects twice.

## About

Not affiliated with the Serene Seasons team. This mod contains no code from it — it is a handful of Mixins layered on top of the official jar, which you install unmodified. Released under the MIT license.
