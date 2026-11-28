package com.estaciones.client;

import com.estaciones.Compat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Lo que el servidor le ha contado al cliente sobre el año en curso. */
public final class ClientCycles {
   private static final Map<ResourceKey<Level>, Integer> CYCLES = new ConcurrentHashMap<>();

   private ClientCycles() {
   }

   public static void set(String dimension, int completedCycles) {
      ResourceKey<Level> key = Compat.dimension(dimension);
      if (key != null) {
         CYCLES.put(key, completedCycles);
      }
   }

   public static int completedCycles(ResourceKey<Level> dimension) {
      return CYCLES.getOrDefault(dimension, 0);
   }

   public static void clear() {
      CYCLES.clear();
   }
}
