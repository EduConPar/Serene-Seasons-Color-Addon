package com.estaciones.fabric;

import com.estaciones.Estaciones;
import com.estaciones.season.CycleTracker;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

/** Entrada de Fabric: red y eventos. La lógica está en {@link Estaciones}. */
public class EstacionesFabric implements ModInitializer {
   @Override
   public void onInitialize() {
      Estaciones.config();

      FabricCompat.registerPayload();

      FabricCompat.onLevelTickEnd(CycleTracker::onLevelTick);

      // Al entrar y al cambiar de dimensión hay que decirle en qué año está, o el calendario del
      // cliente arrancaría en cero hasta el siguiente cambio de año.
      ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> CycleTracker.sync(handler.player));
      FabricCompat.onPlayerChangedLevel(CycleTracker::sync);

      Estaciones.logLoaded();
   }
}
