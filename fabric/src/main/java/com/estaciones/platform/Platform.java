package com.estaciones.platform;

import com.estaciones.network.SyncCyclePayload;
import java.nio.file.Path;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

/** Lo que el código común le pide al loader. Versión de Fabric; la de NeoForge tiene los mismos métodos. */
public final class Platform {
   private Platform() {
   }

   public static Path configDir() {
      return FabricLoader.getInstance().getConfigDir();
   }

   public static boolean isModLoaded(String id) {
      return FabricLoader.getInstance().isModLoaded(id);
   }

   public static void sendToPlayer(ServerPlayer player, SyncCyclePayload payload) {
      // Un cliente sin este mod no tiene el canal: mandárselo le tiraría la conexión.
      if (ServerPlayNetworking.canSend(player, SyncCyclePayload.TYPE)) {
         ServerPlayNetworking.send(player, payload);
      }
   }
}
