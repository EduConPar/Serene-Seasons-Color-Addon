package com.estaciones.client;

import net.minecraft.client.Minecraft;

/** Repintar todo el mundo, lo mismo que hace Serene Seasons al cambiar de estación. Desde 26.2 está en LevelExtractor. */
final class ClientCompat {
   private ClientCompat() {
   }

   static void redrawAll(Minecraft minecraft) {
      if (minecraft.levelExtractor != null) {
         minecraft.levelExtractor.allChanged();
      }
   }
}
