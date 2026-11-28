package com.estaciones.fabric;

import com.estaciones.client.ClientCycles;
import com.estaciones.client.ReloadCommand;
import com.estaciones.network.SyncCyclePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class EstacionesFabricClient implements ClientModInitializer {
   @Override
   public void onInitializeClient() {
      ClientPlayNetworking.registerGlobalReceiver(SyncCyclePayload.TYPE,
         (payload, context) -> context.client().execute(() -> ClientCycles.set(payload.dimension(), payload.completedCycles())));
      // Al cambiar de servidor no se puede arrastrar el año del anterior.
      ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientCycles.clear());
      // /estaciones reload: recargar los colores sin reiniciar.
      ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
         FabricCompat.literal(ReloadCommand.NAME).then(FabricCompat.literal(ReloadCommand.RELOAD).executes(context -> ReloadCommand.run(
            context.getSource()::sendFeedback,
            context.getSource()::sendError
         )))
      ));
   }
}
