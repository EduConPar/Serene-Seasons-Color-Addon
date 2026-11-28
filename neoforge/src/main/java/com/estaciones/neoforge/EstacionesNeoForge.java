package com.estaciones.neoforge;

import com.estaciones.Estaciones;
import com.estaciones.client.ClientCycles;
import com.estaciones.network.SyncCyclePayload;
import com.estaciones.season.CycleTracker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Entrada de NeoForge: red y eventos. La lógica está en {@link Estaciones}; lo del cliente, en
 * {@link EstacionesNeoForgeClient}.
 */
@Mod(Estaciones.MOD_ID)
public class EstacionesNeoForge {
   public EstacionesNeoForge(IEventBus modBus) {
      Estaciones.config();

      modBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1").playToClient(
         SyncCyclePayload.TYPE,
         SyncCyclePayload.CODEC,
         (payload, context) -> context.enqueueWork(() -> ClientCycles.set(payload.dimension(), payload.completedCycles()))
      ));

      IEventBus gameBus = NeoForge.EVENT_BUS;
      gameBus.addListener(LevelTickEvent.Post.class, event -> {
         if (event.getLevel() instanceof ServerLevel level) {
            CycleTracker.onLevelTick(level);
         }
      });

      // Al entrar y al cambiar de dimensión hay que decirle en qué año está, o el calendario del
      // cliente arrancaría en cero hasta el siguiente cambio de año.
      gameBus.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
         if (event.getEntity() instanceof ServerPlayer player) {
            CycleTracker.sync(player);
         }
      });
      gameBus.addListener(PlayerEvent.PlayerChangedDimensionEvent.class, event -> {
         if (event.getEntity() instanceof ServerPlayer player) {
            CycleTracker.sync(player);
         }
      });

      Estaciones.logLoaded();
   }
}
