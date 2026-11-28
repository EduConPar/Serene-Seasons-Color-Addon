package com.estaciones.platform;

import com.estaciones.network.SyncCyclePayload;
import java.nio.file.Path;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Lo que el código común le pide al loader. Versión de NeoForge; la de Fabric tiene los mismos métodos. */
public final class Platform {
   private Platform() {
   }

   public static Path configDir() {
      return FMLPaths.CONFIGDIR.get();
   }

   public static boolean isModLoaded(String id) {
      return ModList.get().isLoaded(id);
   }

   public static void sendToPlayer(ServerPlayer player, SyncCyclePayload payload) {
      // Un cliente sin este mod no tiene el canal: mandárselo le tiraría la conexión.
      if (NetworkRegistry.hasChannel(player.connection, SyncCyclePayload.TYPE.id())) {
         PacketDistributor.sendToPlayer(player, payload);
      }
   }
}
