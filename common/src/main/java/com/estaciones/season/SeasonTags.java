package com.estaciones.season;

import com.estaciones.Compat;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/**
 * Las etiquetas de bioma de Serene Seasons, declaradas aquí por su nombre.
 *
 * <p>Se rehacen en vez de usar su clase {@code ModTags} porque una etiqueta no es más que su
 * identificador: así este mod no depende de que esa clase siga existiendo igual. La de
 * {@code nearest_color_biomes} la aporta este mod en su datapack, que es cosa del fork.
 */
public final class SeasonTags {
   public static final TagKey<Biome> BLACKLISTED = of("blacklisted_biomes");
   public static final TagKey<Biome> LESSER_COLOR_CHANGE = of("lesser_color_change_biomes");
   public static final TagKey<Biome> NEAREST_COLOR = of("nearest_color_biomes");
   public static final TagKey<Biome> TROPICAL = of("tropical_biomes");

   private SeasonTags() {
   }

   private static TagKey<Biome> of(String name) {
      return Compat.biomeTag("sereneseasons", name);
   }
}
