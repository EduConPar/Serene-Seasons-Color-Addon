package com.estaciones.fabric;

import com.estaciones.network.SyncCyclePayload;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Los nombres de Fabric API que cambian entre versiones. Desde 26.1 Fabric API usa los nombres de Mojang (World pasa a Level). */
final class FabricCompat {
   private FabricCompat() {
   }

   static void registerPayload() {
      PayloadTypeRegistry.clientboundPlay().register(SyncCyclePayload.TYPE, SyncCyclePayload.CODEC);
   }

   static void onLevelTickEnd(Consumer<ServerLevel> listener) {
      ServerTickEvents.END_LEVEL_TICK.register(listener::accept);
   }

   static void onPlayerChangedLevel(Consumer<ServerPlayer> listener) {
      ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> listener.accept(player));
   }

   static LiteralArgumentBuilder<FabricClientCommandSource> literal(String name) {
      return ClientCommands.literal(name);
   }
}
