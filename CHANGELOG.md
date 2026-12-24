# Changelog

## 0.3.1

### Added
- **Minecraft 26.4**, for NeoForge and Fabric. Use it with Serene Seasons 26.1.2.0.13 and GlitchCore 26.3.0.0.6, or newer.

### Fixed
- **Minecraft 26.3: works with Serene Seasons 26.1.2.0.11 and newer.** Serene Seasons split its `generateSnowAndIce` option into `generateSnow` and `generateIce`, and 0.3.0 still looked for the old one, which could crash the game when it rained or snowed on a beach, river or ocean. Older Serene Seasons versions for 26.3 still work.

### Notes
- No config changes: your `estaciones.json` is kept as it is. If you play on 26.2 or older, nothing changes for you.

## 0.3.0

### Added
- **More Minecraft versions and both loaders.** The add-on now comes as one jar per loader and Minecraft version, for NeoForge and Fabric:
  - NeoForge: 1.21.1, 1.21.3, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2 and 26.3.
  - Fabric: 1.21–1.21.1, 1.21.2–1.21.3, 1.21.4, 1.21.5, 1.21.6–1.21.8, 1.21.9–1.21.10, 1.21.11, 26.1–26.1.2, 26.2 and 26.3.
  - Install the jar that matches your loader and Minecraft version, together with the official Serene Seasons and GlitchCore for that version.

### Fixed
- **NeoForge and Fabric 1.21.1: the game no longer fails to start the second time on a fresh install.** Serene Seasons 10.1 wrote this add-on's colours into its `seasons.toml` as the defaults, and then could not read some of them back (`Invalid trailing '69' in number: C25A2E`). It now writes its own colours, as it does without the add-on. The add-on's colours still come from `config/estaciones.json`.
  - **If your game already fails to start with that error**, delete `config/sereneseasons/seasons.toml` and start again. Serene Seasons creates a new one.
- NeoForge: the year shown by the calendar is cleared when you leave a server, as it already was on Fabric, so it is not carried over to the next server.

### Notes
- **Upgrading a world from 1.21.x to 26.x:** from 26.1 Minecraft stores mod data in a different place, so the add-on does not find its year counter in the old world. It picks the year up again from the world's clock, as it does in a new world. Seasons are not affected.
- No config changes: your `estaciones.json` is kept as it is.

## 0.2.2

### Fixed
- **Season colours now peak in the middle of each sub-season.** With smooth transitions on, a sub-season used to show its own colour only on its first day and then spend the rest of it fading into the next one. Halfway through, the world already looked like the following sub-season: late winter trees turned pink, and mid spring trees turned green. Now each sub-season's colour is reached halfway through it: it fades in from the previous one during the first half and out towards the next one during the second.
  - With warMod's calendar, each month shows its own sub-season's colour around the 15th: ice white in mid January, full pink in mid April.
  - Tropical seasons are centred the same way.

### Notes
- **Pink or red grass in winter?** Your `config/estaciones.json` was probably created before 0.2.1 and still holds the old Serene Seasons colours, which turn pinkish with this add-on's blending. The add-on never overwrites colours already in the file. Delete the `subSeasonColors` section (or the whole file) and type `/estaciones reload` to get the current default palette.
- **Using warMod lite?** After `/fecha set`, the world is recoloured gradually over a few minutes, because warMod replaces Serene Seasons' full redraw with a slow background refresh. Type `/estaciones reload` to redraw everything at once.
- No config changes: your `estaciones.json` is kept as it is.

## 0.2.1

### Added
- **Editable season colours, on both loaders.** Grass, foliage and birch colours, their saturation, how strongly the season covers the biome, and the water tint can now be set in `config/estaciones.json`, the same way on Fabric 1.21.11 and NeoForge 1.21.1:
  - `subSeasonColors`: one entry for each of the 12 sub-seasons, with `grassColor`, `grassSaturation`, `foliageColor`, `foliageSaturation`, `birchColor`, `blendRatio`, `waterColor` and `waterBlendRatio`.
  - `tropicalSeasonColors`: one entry for each of the 6 tropical seasons, with the grass, foliage and birch colours and their saturation. Tropical biomes use the blend and water settings of the current sub-season.
  - On Fabric this is the first way to change these colours at all: Serene Seasons for Fabric has them hard-coded.
  - Colours are written as `#RRGGBB` (`0xRRGGBB`, `RRGGBB` and `"none"` are also accepted). `#FFFFFF` or `"none"` means no tint, and a saturation of `-1` leaves saturation unchanged.
  - The colours also reach birch leaves, which Serene Seasons tints on its own, and any other mod that reads season colours through the Serene Seasons API.
- **New default palette.** Out of the box, the seasons now look like this:
  - **Spring:** cherry-blossom trees (light pink, then pink, then turning light green) over light grass that gets greener towards summer. Normal water.
  - **Summer:** common green, then deep forest green, then yellowish green trees; deep green grass. Light blue water, like a warm ocean.
  - **Autumn:** orange-yellow, then reddish orange, then lighter orange trees; yellowish grass turning reddish orange. Slightly muddy water.
  - **Winter:** orange-tinted white, then ice white, then a bluish-green white, for both trees and grass. Cold-ocean water.
  - Early and late sub-seasons without a colour of their own sit halfway between the neighbouring mid sub-seasons. Tropical seasons keep the Serene Seasons colours.
- **`/estaciones reload` command.** Reloads `config/estaciones.json` in game and redraws the world, so you can try out colours without restarting. It is a client command: it needs no permissions and also works on servers that don't have the add-on. The chat confirms the reload, tells you how many values were invalid, or, if the file has a syntax error, says where it is and changes nothing.
- English and Spanish translations for the command messages.

### Changed
- The water colours and blend strengths, which used to be fixed in the code, are now part of the colour entries in the config.
- **NeoForge:** the `grass_colour`, `grass_saturation`, `foliage_colour`, `foliage_saturation` and `birch_color` values in Serene Seasons' `seasons.toml` no longer have any effect while this add-on is installed. Set them in `config/estaciones.json` instead. If you had changed them, copy your values over (`0xAF4F4F` in `seasons.toml` becomes `"#AF4F4F"`).

### Fixed
- A `config/estaciones.json` with a syntax error is no longer overwritten with the defaults on startup. The defaults are used for that session, an error is logged, and the file is left as it is so you can fix it.

### Notes
- When you update from 0.2.0, the colour sections are added to your existing `estaciones.json` with the new palette, and your other settings are kept.
- Missing or invalid values fall back to the default; invalid ones are reported in the log.
- Colours are applied on the client: every player needs the same `config/estaciones.json`. If your modpack syncs configs, include it.
- `/estaciones reload` only reloads the config of your own client. On a dedicated server, the snow, ice and precipitation settings stay the ones in the server's file until it restarts.
- Birch leaves are tinted by Serene Seasons itself, so they switch colour when the sub-season changes instead of fading smoothly.
- Serene Seasons' own `change_grass_color`, `change_foliage_color` and `change_birch_color` toggles still apply: if one is `false`, that part is not tinted.

## 0.2.0

### Added
- **Fabric 1.21.11 version.** Same features as the NeoForge 1.21.1 version, built on top of the official Serene Seasons for Fabric.
- **Smooth season transitions.** Grass, foliage and water now fade gradually from one sub-season into the next over the whole sub-season, instead of switching colour all at once when it ends. Tropical biomes fade between their tropical seasons the same way. Controlled by the new `smoothTransitions` option (on by default); turn it off to get the previous behaviour.
- **Calendar-aware colours.** When warMod or SkipNight is installed, the fade uses the same date offset as their calendar, so the colours line up with the in-game date (equinoxes and solstices land on their real dates).

### Changed
- `config/estaciones.json` is now rewritten on load, so new options show up in existing config files. Your current values are kept.

### Notes
- Install on both client and server, together with the **official** Serene Seasons. Do not use it with a patched Serene Seasons build that already tints water: the effects would apply twice.
- Requirements: Minecraft 1.21.1 + NeoForge 21.1 + Serene Seasons 10.1 or newer, or Minecraft 1.21.11 + Fabric API + Serene Seasons 21.11 or newer.

## 0.1.0

- First release (NeoForge 1.21.1): absolute colours per sub-season, seasonal water colour, coast colours and precipitation taken from the nearest land biome, separate toggles for snow and ice, and a year counter other mods can read (`SeasonsApi.completedCycles`).
