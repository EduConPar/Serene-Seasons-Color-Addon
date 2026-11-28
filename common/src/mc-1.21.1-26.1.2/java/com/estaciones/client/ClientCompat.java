package com.estaciones.client;

import net.minecraft.client.Minecraft;

/** Repintar todo el mundo, lo mismo que hace Serene Seasons al cambiar de estación. Hasta 26.1.2 está en LevelRenderer. */
final class ClientCompat {
   private ClientCompat() {
   }

   static void redrawAll(Minecraft minecraft) {
      if (minecraft.levelRenderer != null) {
         minecraft.levelRenderer.allChanged();
      }
   }
}
