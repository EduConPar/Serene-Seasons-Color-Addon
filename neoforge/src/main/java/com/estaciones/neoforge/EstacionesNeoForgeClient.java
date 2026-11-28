package com.estaciones.neoforge;

import com.estaciones.Estaciones;
import com.estaciones.client.ClientCycles;
import com.estaciones.client.ReloadCommand;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Lo que solo existe en el cliente. Con {@code dist = CLIENT} NeoForge ni carga esta clase en un
 * servidor dedicado (así no hace falta mirar el lado, que cambió de API en NeoForge 21.10).
 */
@Mod(value = Estaciones.MOD_ID, dist = Dist.CLIENT)
public final class EstacionesNeoForgeClient {
   public EstacionesNeoForgeClient() {
      // /estaciones reload: recargar los colores sin reiniciar.
      NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class, event -> event.getDispatcher().register(
         Commands.literal(ReloadCommand.NAME).then(Commands.literal(ReloadCommand.RELOAD).executes(context -> ReloadCommand.run(
            message -> context.getSource().sendSuccess(() -> message, false),
            message -> context.getSource().sendFailure(message)
         )))
      ));
      // Al cambiar de servidor no se puede arrastrar el año del anterior.
      NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> ClientCycles.clear());
   }
}
