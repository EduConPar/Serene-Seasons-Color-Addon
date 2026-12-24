package com.estaciones.season;

import sereneseasons.init.ModConfig;

/** La opción de nieve de Serene Seasons. En 26.3 cambia de nombre: ver la otra versión de esta clase. */
public final class SnowConfig {
   private SnowConfig() {
   }

   public static boolean generateSnow() {
      return ModConfig.seasons.generateSnowAndIce;
   }
}
