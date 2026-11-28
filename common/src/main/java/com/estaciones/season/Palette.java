package com.estaciones.season;

import com.estaciones.Compat;
import com.estaciones.Estaciones;
import com.estaciones.config.ColorEntry;
import com.estaciones.config.EstacionesConfig;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import sereneseasons.api.season.Season;

/**
 * Todos los colores de estación: hierba, hojas, abedul, cuánto pesa la estación sobre el bioma y el
 * agua. Se ajustan en {@code config/estaciones.json}, uno por subestación y uno por estación tropical.
 *
 * <p>Serene Seasons para Fabric lleva la hierba, las hojas y el abedul fijos en el código, sin config;
 * el de NeoForge los tiene en su {@code seasons.toml}. Para que los dos se ajusten igual y en un solo
 * sitio, {@code SeasonColorProviderMixin} hace que sus getters devuelvan lo que hay aquí, en los dos
 * loaders. El cambio llega así también a lo que pinta él (el abedul) y no solo a nuestros resolutores.
 */
public final class Palette {
   /** El «sin color» de Serene Seasons: blanco significa no teñir. */
   public static final int NO_COLOR = 0xFFFFFF;

   private record Row(int grass, float grassSaturation, int foliage, float foliageSaturation, int birch, float blend, int water, float waterBlend) {
   }

   /**
    * De fábrica, una paleta propia: primavera de cerezo (árboles rosas), verano verde intenso, otoño
    * amarillo y naranja, e invierno blanco hielo (azulado, para que sobre la textura gris se lea como
    * escarcha y no como piedra). El abedul lleva el mismo color que los árboles: lo
    * pinta Serene Seasons tal cual, sin mezclarlo con el bioma. El agua es la normal en primavera,
    * de océano cálido en verano, algo marrón en otoño y de océano frío en invierno. Lo que no tiene
    * color propio (los early y late de la hierba y el agua) es el punto medio entre los mid de al lado.
    */
   private static final Row[] SUB_DEFAULTS = {
      sub(0xB9DE95, -1F, 0xF4C2D7, -1F, 0xF4C2D7, 0.9F, 0x3D57D6, 0.45F),    // EARLY_SPRING
      sub(0xA3D477, -1F, 0xE68AB4, -1F, 0xE68AB4, 0.9F, NO_COLOR, 0F),       // MID_SPRING
      sub(0x82C456, -1F, 0xA9D98B, -1F, 0xA9D98B, 0.85F, 0x43D5EE, 0.425F),  // LATE_SPRING
      sub(0x74BC50, -1F, 0x6FB33E, -1F, 0x6FB33E, 0.85F, 0x43D5EE, 0.425F),  // EARLY_SUMMER
      sub(0x46A32A, -1F, 0x2E7D24, -1F, 0x2E7D24, 0.85F, 0x43D5EE, 0.85F),   // MID_SUMMER
      sub(0x86812B, -1F, 0xA2B83C, -1F, 0xA2B83C, 0.85F, 0x55B1B6, 0.625F),  // LATE_SUMMER
      sub(0xC8BE4A, -1F, 0xE9A62B, -1F, 0xE9A62B, 0.9F, 0x55B1B6, 0.625F),   // EARLY_AUTUMN
      sub(0xC65F2C, -1F, 0xD4521F, -1F, 0xD4521F, 0.9F, 0x7A6440, 0.4F),     // MID_AUTUMN
      sub(0xC25A2E, -1F, 0xE8873A, -1F, 0xE8873A, 0.9F, 0x505BA8, 0.65F),    // LATE_AUTUMN
      sub(0xCAA496, -1F, 0xF1DCC8, -1F, 0xF1DCC8, 0.95F, 0x505BA8, 0.65F),   // EARLY_WINTER
      sub(0xCFE8FF, -1F, 0xCFE8FF, -1F, 0xCFE8FF, 1F,    0x3D57D6, 0.9F),    // MID_WINTER
      sub(0xCBEDE3, -1F, 0xCBEDE3, -1F, 0xCBEDE3, 0.95F, 0x3D57D6, 0.45F),   // LATE_WINTER
   };

   private static final Row[] TROPICAL_DEFAULTS = {
      tropical(NO_COLOR, -1F, NO_COLOR, -1F, 0x80A755),       // EARLY_DRY
      tropical(0xA58668, 0.8F, 0xB7867C, 0.95F, 0x98A54B),    // MID_DRY
      tropical(0x8E7B6D, 0.9F, 0xA08B86, 0.975F, 0x80A755),   // LATE_DRY
      tropical(0x758C8A, -1F, 0x728C91, -1F, 0x80A755),       // EARLY_WET
      tropical(0x548384, -1F, 0x2498AE, -1F, 0x76AC6C),       // MID_WET
      tropical(0x658989, -1F, 0x4E8893, -1F, 0x80A755),       // LATE_WET
   };

   private static volatile Row[] subSeasons = SUB_DEFAULTS;
   private static volatile Row[] tropicalSeasons = TROPICAL_DEFAULTS;
   private static volatile boolean loaded;
   /**
    * Si los getters de color de Serene Seasons ya devuelven esta paleta. Serene Seasons 10.1 los usa
    * para escribir su {@code seasons.toml} por defecto, y algunos colores de esta paleta (como
    * {@code 0xC25A2E}) los escribe de forma que luego no sabe leer: el juego no volvía a arrancar.
    * Mientras construye esos valores se le dejan los suyos.
    */
   private static volatile boolean overrideGetters = !Compat.SS_COLOR_DEFAULTS_FROM_GETTERS;
   /** Cuántos valores no se entendieron en la última carga (para avisar al recargar). */
   private static int invalidValues;

   private Palette() {
   }

   private static Row sub(int grass, float grassSat, int foliage, float foliageSat, int birch, float blend, int water, float waterBlend) {
      return new Row(grass, grassSat, foliage, foliageSat, birch, blend, water, waterBlend);
   }

   private static Row tropical(int grass, float grassSat, int foliage, float foliageSat, int birch) {
      return new Row(grass, grassSat, foliage, foliageSat, birch, 0F, NO_COLOR, 0F);
   }

   // --- carga desde la config -----------------------------------------------------------------

   /**
    * Lee los colores de la config, rellena con los de fábrica lo que falte o esté mal y deja en la
    * config la versión ya completa y normalizada, para que se guarde así.
    */
   public static void load(EstacionesConfig config) {
      invalidValues = 0;
      Season.SubSeason[] subs = Season.SubSeason.values();
      Season.TropicalSeason[] tropicals = Season.TropicalSeason.values();

      Map<String, ColorEntry> subMap = new LinkedHashMap<>();
      Row[] newSubs = new Row[subs.length];
      for (int i = 0; i < subs.length; i++) {
         Row fallback = i < SUB_DEFAULTS.length ? SUB_DEFAULTS[i] : SUB_DEFAULTS[4];
         ColorEntry entry = find(config.subSeasonColors, subs[i].name());
         newSubs[i] = merge(subs[i].name(), entry, fallback, true);
         subMap.put(subs[i].name(), write(newSubs[i], true));
      }

      Map<String, ColorEntry> tropicalMap = new LinkedHashMap<>();
      Row[] newTropicals = new Row[tropicals.length];
      for (int i = 0; i < tropicals.length; i++) {
         Row fallback = i < TROPICAL_DEFAULTS.length ? TROPICAL_DEFAULTS[i] : TROPICAL_DEFAULTS[0];
         ColorEntry entry = find(config.tropicalSeasonColors, tropicals[i].name());
         newTropicals[i] = merge(tropicals[i].name(), entry, fallback, false);
         tropicalMap.put(tropicals[i].name(), write(newTropicals[i], false));
      }

      config.subSeasonColors = subMap;
      config.tropicalSeasonColors = tropicalMap;
      subSeasons = newSubs;
      tropicalSeasons = newTropicals;
      loaded = true;
   }

   /** Busca la entrada sin distinguir mayúsculas, que a mano es fácil escribir «early_spring». */
   private static ColorEntry find(Map<String, ColorEntry> map, String name) {
      if (map == null) {
         return null;
      }

      for (Map.Entry<String, ColorEntry> e : map.entrySet()) {
         if (e.getKey() != null && e.getKey().equalsIgnoreCase(name)) {
            return e.getValue();
         }
      }

      return null;
   }

   private static Row merge(String name, ColorEntry entry, Row fallback, boolean withWater) {
      if (entry == null) {
         return fallback;
      }

      return new Row(
         color(name, "grassColor", entry.grassColor, fallback.grass()),
         saturation(entry.grassSaturation, fallback.grassSaturation()),
         color(name, "foliageColor", entry.foliageColor, fallback.foliage()),
         saturation(entry.foliageSaturation, fallback.foliageSaturation()),
         color(name, "birchColor", entry.birchColor, fallback.birch()),
         withWater ? ratio(entry.blendRatio, fallback.blend()) : 0F,
         withWater ? color(name, "waterColor", entry.waterColor, fallback.water()) : NO_COLOR,
         withWater ? ratio(entry.waterBlendRatio, fallback.waterBlend()) : 0F
      );
   }

   private static ColorEntry write(Row row, boolean withWater) {
      ColorEntry entry = new ColorEntry();
      entry.grassColor = hex(row.grass());
      entry.grassSaturation = row.grassSaturation();
      entry.foliageColor = hex(row.foliage());
      entry.foliageSaturation = row.foliageSaturation();
      entry.birchColor = hex(row.birch());
      if (withWater) {
         entry.blendRatio = row.blend();
         entry.waterColor = hex(row.water());
         entry.waterBlendRatio = row.waterBlend();
      }

      return entry;
   }

   /** Acepta {@code #RRGGBB}, {@code 0xRRGGBB}, {@code RRGGBB} y {@code none} (= no teñir). */
   private static int color(String season, String field, String text, int fallback) {
      if (text == null) {
         return fallback;
      }

      String value = text.trim().toLowerCase(Locale.ROOT);
      if (value.equals("none")) {
         return NO_COLOR;
      }

      if (value.startsWith("#")) {
         value = value.substring(1);
      } else if (value.startsWith("0x")) {
         value = value.substring(2);
      }

      if (value.length() == 6) {
         try {
            return Integer.parseInt(value, 16);
         } catch (NumberFormatException ignored) {
            // Cae al aviso de abajo.
         }
      }

      invalidValues++;
      Estaciones.LOGGER.warn("Color no válido en {}.{}: «{}». Se usa {}", season, field, text, hex(fallback));
      return fallback;
   }

   private static float saturation(Float value, float fallback) {
      if (value == null || value.isNaN()) {
         return fallback;
      }

      // -1 (o cualquier negativo) es «no tocar la saturación».
      return value < 0F ? -1F : value;
   }

   private static float ratio(Float value, float fallback) {
      if (value == null || value.isNaN()) {
         return fallback;
      }

      return Math.max(0F, Math.min(1F, value));
   }

   /** Cuántos valores no válidos hubo en la última carga; ya se han avisado uno a uno en el log. */
   public static int invalidValues() {
      return invalidValues;
   }

   private static String hex(int color) {
      return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
   }

   // --- consulta ------------------------------------------------------------------------------

   /** Si {@code SeasonColorProviderMixin} debe cambiar lo que devuelven los getters de Serene Seasons. */
   public static boolean overrideGetters() {
      return overrideGetters;
   }

   /** Lo llama {@code SeasonsConfigMixin} cuando Serene Seasons ya tiene sus valores por defecto. */
   public static void seasonsConfigReady() {
      overrideGetters = true;
   }

   private static Row row(Object provider) {
      if (!loaded) {
         // Carga la config (y con ella la paleta) si alguien pregunta antes de tiempo.
         Estaciones.config();
      }

      if (provider instanceof Season.SubSeason subSeason) {
         Row[] rows = subSeasons;
         int index = subSeason.ordinal();
         return index < rows.length ? rows[index] : SUB_DEFAULTS[4];
      }

      if (provider instanceof Season.TropicalSeason tropical) {
         Row[] rows = tropicalSeasons;
         int index = tropical.ordinal();
         return index < rows.length ? rows[index] : TROPICAL_DEFAULTS[0];
      }

      return SUB_DEFAULTS[4];
   }

   public static int grass(Object provider) {
      return row(provider).grass();
   }

   public static float grassSaturation(Object provider) {
      return row(provider).grassSaturation();
   }

   public static int foliage(Object provider) {
      return row(provider).foliage();
   }

   public static float foliageSaturation(Object provider) {
      return row(provider).foliageSaturation();
   }

   public static int birch(Object provider) {
      return row(provider).birch();
   }

   /** Cuánto pesa el color de la subestación frente al del bioma: 0 lo deja intacto, 1 lo sustituye. */
   public static float blendRatio(Season.SubSeason subSeason) {
      return row(subSeason).blend();
   }

   public static int water(Season.SubSeason subSeason) {
      return row(subSeason).water();
   }

   public static float waterBlendRatio(Season.SubSeason subSeason) {
      return row(subSeason).waterBlend();
   }
}
