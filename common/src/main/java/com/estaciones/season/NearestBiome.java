package com.estaciones.season;


import com.estaciones.LevelCompat;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;

/**
 * El bioma con color propio más cercano a un punto.
 *
 * <p>Playas, ríos y océanos no tienen color de estación propio, y si se les deja el suyo la costa
 * corta de golpe contra el terreno. Aquí se busca en anillos cada vez más anchos el primer bioma que
 * sí tiña, y ese es el que manda.
 *
 * <p>La búsqueda se cachea por cuadrícula de cuatro bloques y por mundo: se llama una vez por bloque
 * visible y sin caché se notaría en los fotogramas. El mapa por mundo es débil para que al salir de
 * la partida se suelte solo.
 */
public final class NearestBiome {
   private static final int[] RADII = {4, 8, 12, 16, 24, 32, 48};
   private static final int[][] DIRECTIONS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
   private static final Object NONE = new Object();
   private static final int MAX_CACHE = 262144;
   private static final Map<LevelReader, ConcurrentHashMap<Long, Object>> CACHES = Collections.synchronizedMap(new WeakHashMap<>());

   private NearestBiome() {
   }

   public static Holder<Biome> find(LevelReader level, int blockX, int blockZ) {
      ConcurrentHashMap<Long, Object> cache = CACHES.computeIfAbsent(level, key -> new ConcurrentHashMap<>());
      long key = LevelCompat.chunkKey(blockX >> 2, blockZ >> 2);
      Object cached = cache.get(key);
      if (cached == null) {
         Holder<Biome> found = search(level, blockX, blockZ);
         if (cache.size() >= MAX_CACHE) {
            cache.clear();
         }

         cached = found == null ? NONE : found;
         cache.put(key, cached);
      }

      return cached == NONE ? null : (Holder<Biome>)cached;
   }

   private static Holder<Biome> search(LevelReader level, int blockX, int blockZ) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      int y = level.getSeaLevel();

      for (int radius : RADII) {
         for (int[] direction : DIRECTIONS) {
            pos.set(blockX + direction[0] * radius, y, blockZ + direction[1] * radius);
            Holder<Biome> biome = level.getBiome(pos);
            if (!biome.is(SeasonTags.NEAREST_COLOR) && !biome.is(SeasonTags.BLACKLISTED)) {
               return biome;
            }
         }
      }

      return null;
   }
}
