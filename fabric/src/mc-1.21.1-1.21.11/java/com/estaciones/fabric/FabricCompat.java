package com.estaciones.fabric;

import com.estaciones.network.SyncCyclePayload;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Los nombres de Fabric API que cambian entre versiones. Hasta 1.21.11. */
final class FabricCompat {
   private FabricCompat() {
   }

   static void registerPayload() {
      PayloadTypeRegistry.playS2C().register(SyncCyclePayload.TYPE, SyncCyclePayload.CODEC);
   }

   static void onLevelTickEnd(Consumer<ServerLevel> listener) {
      ServerTickEvents.END_WORLD_TICK.register(listener::accept);
   }

   static void onPlayerChangedLevel(Consumer<ServerPlayer> listener) {
      ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> listener.accept(player));
   }

   static LiteralArgumentBuilder<FabricClientCommandSource> literal(String name) {
      return ClientCommandManager.literal(name);
   }
}
