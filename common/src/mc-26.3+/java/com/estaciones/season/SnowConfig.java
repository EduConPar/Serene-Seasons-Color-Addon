package com.estaciones.season;

import java.lang.reflect.Field;
import sereneseasons.config.SeasonsConfig;
import sereneseasons.init.ModConfig;

/**
 * La opción de nieve de Serene Seasons. La 26.1.2.0.11 parte {@code generateSnowAndIce} en
 * {@code generateSnow} y {@code generateIce}, y para Minecraft 26.3 hay versiones de antes y de
 * después del cambio, así que el campo se busca al arrancar en vez de fijarlo al compilar.
 */
public final class SnowConfig {
   private static final Field GENERATE_SNOW = find("generateSnow", "generateSnowAndIce");

   private SnowConfig() {
   }

   public static boolean generateSnow() {
      try {
         return GENERATE_SNOW.getBoolean(ModConfig.seasons);
      } catch (IllegalAccessException e) {
         throw new IllegalStateException(e);
      }
   }

   private static Field find(String... names) {
      for (String name : names) {
         try {
            return SeasonsConfig.class.getField(name);
         } catch (NoSuchFieldException e) {
            // Se prueba con el siguiente nombre.
         }
      }
      throw new IllegalStateException("Serene Seasons no tiene ninguna opción de nieve conocida");
   }
}
