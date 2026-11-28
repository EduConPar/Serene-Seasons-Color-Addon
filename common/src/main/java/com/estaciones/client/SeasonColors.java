package com.estaciones.client;

import com.estaciones.Compat;
import com.estaciones.Estaciones;
import com.estaciones.season.NearestBiome;
import com.estaciones.season.Palette;
import com.estaciones.season.SeasonPhase;
import com.estaciones.season.SeasonTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import sereneseasons.api.season.ISeasonColorProvider;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.Season;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.init.ModConfig;

/**
 * El teñido de estación, con las tres cosas que Serene Seasons no hace: color absoluto, color del
 * agua y color tomado del bioma de tierra más cercano.
 *
 * <p>Serene Seasons sustituye los resolutores de color de Minecraft por los suyos, que mezclan por
 * superposición: el resultado siempre arrastra el color del bioma de debajo, así que la misma
 * estación se ve distinta en cada sitio. Aquí se toman los resolutores <b>originales</b> —los que
 * había antes de que Serene Seasons los cambiara, que el mixin guarda— y se tiñe encima a la manera
 * del fork.
 */
public final class SeasonColors {
   private static ColorResolver vanillaGrass;
   private static ColorResolver vanillaFoliage;
   private static ColorResolver vanillaWater;

   private SeasonColors() {
   }

   /** Lo llama el mixin antes de que Serene Seasons cambie nada: aquí los resolutores son los de vanilla. */
   public static void captureVanilla() {
      vanillaGrass = BiomeColors.GRASS_COLOR_RESOLVER;
      vanillaFoliage = BiomeColors.FOLIAGE_COLOR_RESOLVER;
      vanillaWater = BiomeColors.WATER_COLOR_RESOLVER;
   }

   /** Y esto, justo después: los de Serene Seasons se sustituyen por los nuestros. */
   public static void install() {
      if (vanillaGrass == null) {
         Estaciones.LOGGER.warn("No se capturaron los resolutores originales: se deja el color de Serene Seasons");
         return;
      }

      BiomeColors.GRASS_COLOR_RESOLVER = (biome, x, z) -> resolve(Kind.GRASS, biome, x, z);
      BiomeColors.FOLIAGE_COLOR_RESOLVER = (biome, x, z) -> resolve(Kind.FOLIAGE, biome, x, z);
      BiomeColors.WATER_COLOR_RESOLVER = (biome, x, z) -> resolve(Kind.WATER, biome, x, z);
      Estaciones.LOGGER.info("Colores de estación instalados encima de Serene Seasons");
   }

   private enum Kind {
      GRASS,
      FOLIAGE,
      WATER
   }

   private static int resolve(Kind kind, Biome biome, double x, double z) {
      int original = switch (kind) {
         case GRASS -> vanillaGrass.getColor(biome, x, z);
         case FOLIAGE -> vanillaFoliage.getColor(biome, x, z);
         case WATER -> vanillaWater.getColor(biome, x, z);
      };

      Minecraft minecraft = Minecraft.getInstance();
      Level level = minecraft.level;
      if (level == null || !ModConfig.seasons.isDimensionWhitelisted(level.dimension())) {
         return original;
      }

      Holder<Biome> holder = Compat.holderOf(level, biome);
      if (holder == null) {
         return original;
      }

      // En playas, ríos y océanos el color se toma del bioma de tierra más cercano, que es lo que
      // evita el corte brusco en la orilla. El agua se queda con el suyo.
      Holder<Biome> colorBiome = holder;
      if (kind != Kind.WATER && Estaciones.config().nearestBiomeColor && holder.is(SeasonTags.NEAREST_COLOR)) {
         Holder<Biome> nearest = NearestBiome.find(level, (int)x, (int)z);
         if (nearest != null) {
            colorBiome = nearest;
         }
      }

      ISeasonState state = SeasonHelper.getSeasonState(level);
      SeasonPhase<Season.SubSeason> phase = SeasonPhase.subSeason(state);
      if (kind == Kind.WATER) {
         return mix(water(original, phase.from()), water(original, phase.to()), phase.t());
      }

      if (colorBiome.is(SeasonTags.BLACKLISTED)) {
         return original;
      }

      // Con smoothTransitions se calcula el color de esta subestación y el de la siguiente y se funde
      // según lo que lleve de una a otra; apagado, t es 0 y queda el de siempre.
      if (colorBiome.is(SeasonTags.TROPICAL)) {
         SeasonPhase<Season.TropicalSeason> tropical = SeasonPhase.tropical(state);
         float ratio = lerp(Palette.blendRatio(phase.from()), Palette.blendRatio(phase.to()), phase.t());
         return mix(
            foliage(kind, original, colorBiome, tropical.from(), ratio),
            foliage(kind, original, colorBiome, tropical.to(), ratio),
            tropical.t()
         );
      }

      return mix(
         foliage(kind, original, colorBiome, phase.from(), Palette.blendRatio(phase.from())),
         foliage(kind, original, colorBiome, phase.to(), Palette.blendRatio(phase.to())),
         phase.t()
      );
   }

   private static float lerp(float a, float b, float t) {
      return a + (b - a) * t;
   }

   private static int foliage(Kind kind, int original, Holder<Biome> biome, ISeasonColorProvider provider, float blendRatio) {
      boolean enabled = kind == Kind.GRASS ? ModConfig.seasons.changeGrassColor : ModConfig.seasons.changeFoliageColor;
      ISeasonColorProvider source = enabled ? provider : Season.SubSeason.MID_SUMMER;
      int overlay = kind == Kind.GRASS ? source.getGrassOverlay() : source.getFoliageOverlay();
      float saturation = kind == Kind.GRASS ? source.getGrassSaturationMultiplier() : source.getFoliageSaturationMultiplier();
      if (overlay == Palette.NO_COLOR) {
         return original;
      }

      // Absoluto: el color de la subestación pesa lo que diga la paleta y el del bioma se diluye.
      // Si se apaga, se vuelve a la superposición de Serene Seasons, que respeta más el bioma.
      int blended = Estaciones.config().absoluteColors
         ? mix(original, overlay, blendRatio) & 0xFFFFFF
         : overlayBlend(original, overlay);

      if (biome.is(SeasonTags.LESSER_COLOR_CHANGE)) {
         blended = mix(blended, original, 0.75F);
      }

      return saturation != -1.0F ? saturate(blended, saturation) : blended;
   }

   private static int water(int original, Season.SubSeason subSeason) {
      if (!Estaciones.config().changeWaterColor) {
         return original;
      }

      int target = Palette.water(subSeason);
      return target == Palette.NO_COLOR ? original : mix(original, target, Palette.waterBlendRatio(subSeason)) & 0xFFFFFF;
   }

   // --- mezcla de color ------------------------------------------------------------------------

   /** Interpolación lineal por canal: 0 deja {@code from}, 1 deja {@code to}. */
   private static int mix(int from, int to, float ratio) {
      if (ratio <= 0.0F || from == to) {
         return from & 0xFFFFFF;
      }

      float amount = Math.min(1.0F, ratio);
      float rest = 1.0F - amount;
      int r = (int)(((from >> 16) & 0xFF) * rest + ((to >> 16) & 0xFF) * amount);
      int g = (int)(((from >> 8) & 0xFF) * rest + ((to >> 8) & 0xFF) * amount);
      int b = (int)((from & 0xFF) * rest + (to & 0xFF) * amount);
      return r << 16 | g << 8 | b;
   }

   /** La mezcla «overlay» de toda la vida, canal a canal. Es la que usa Serene Seasons. */
   private static int overlayBlend(int under, int over) {
      int r = overlayChannel((under >> 16) & 0xFF, (over >> 16) & 0xFF);
      int g = overlayChannel((under >> 8) & 0xFF, (over >> 8) & 0xFF);
      int b = overlayChannel(under & 0xFF, over & 0xFF);
      return r << 16 | g << 8 | b;
   }

   private static int overlayChannel(int under, int over) {
      if (under < 128) {
         return Math.min(255, (int)(2.0F * under * over / 255.0F));
      }

      return 255 - Math.min(255, (int)(2.0F * (255 - under) * (255 - over) / 255.0F));
   }

   /** Sube o baja la saturación dejando el tono y el brillo donde estaban. */
   private static int saturate(int color, float multiplier) {
      float r = ((color >> 16) & 0xFF) / 255.0F;
      float g = ((color >> 8) & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float max = Math.max(r, Math.max(g, b));
      float min = Math.min(r, Math.min(g, b));
      if (max <= 0.0F) {
         return color;
      }

      float saturation = Math.max(0.0F, Math.min(1.0F, (max - min) / max * multiplier));
      // Con el tono y el brillo intactos, la saturación es cuánto se acerca cada canal al máximo.
      float floor = max * (1.0F - saturation);
      float span = max - min;
      float nr = span <= 0.0F ? max : floor + (r - min) / span * (max - floor);
      float ng = span <= 0.0F ? max : floor + (g - min) / span * (max - floor);
      float nb = span <= 0.0F ? max : floor + (b - min) / span * (max - floor);
      return (int)(nr * 255.0F) << 16 | (int)(ng * 255.0F) << 8 | (int)(nb * 255.0F);
   }
}
