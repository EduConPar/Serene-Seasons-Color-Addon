package com.estaciones.season;

import com.estaciones.client.ClientCycles;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * Lo que este mod le ofrece a los demás: en qué año va el mundo.
 *
 * <p>Es lo que warMod necesita para su calendario y lo único que Serene Seasons no sabe decir. Sirve
 * en los dos lados: en el servidor sale del fichero del mundo y en el cliente, de lo último que le
 * mandó el servidor.
 */
public final class SeasonsApi {
   private SeasonsApi() {
   }

   /** Años completos desde que empezó el mundo, o 0 si todavía no se sabe. */
   public static int completedCycles(Level level) {
      if (level instanceof ServerLevel serverLevel) {
         return CycleData.get(serverLevel).completedCycles;
      }

      return ClientCycles.completedCycles(level.dimension());
   }

   /** Si el ciclo ya se enganchó al reloj del mundo. Solo tiene sentido en el servidor. */
   public static boolean dayTimeSynced(Level level) {
      return level instanceof ServerLevel serverLevel && CycleData.get(serverLevel).dayTimeSynced;
   }
}
