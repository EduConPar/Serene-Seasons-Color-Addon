package com.estaciones.season;

import com.estaciones.Compat;
import com.estaciones.Estaciones;
import com.estaciones.LevelCompat;
import com.estaciones.network.SyncCyclePayload;
import com.estaciones.platform.Platform;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import sereneseasons.init.ModConfig;
import sereneseasons.season.SeasonHandler;
import sereneseasons.season.SeasonSavedData;
import sereneseasons.season.SeasonTime;

/**
 * Cuenta los años completos mirando el contador de Serene Seasons.
 *
 * <p>Serene Seasons guarda en qué punto del ciclo va ({@code seasonCycleTicks}) pero no cuántas
 * vueltas lleva dadas, así que sin esto no hay forma de saber en qué año estamos. Se cuenta desde
 * fuera: cuando el contador suyo baja en vez de subir, es que ha dado la vuelta.
 *
 * <p>La primera vez se engancha el ciclo al reloj del mundo, para que el año y el día del calendario
 * cuadren con el {@code dayTime} en lugar de empezar en un punto arbitrario.
 */
public final class CycleTracker {
   private CycleTracker() {
   }

   public static void onLevelTick(ServerLevel level) {
      if (!ModConfig.seasons.isDimensionWhitelisted(level.dimension()) || !Compat.seasonCycleEnabled(level)) {
         return;
      }

      SeasonSavedData seasons = SeasonHandler.getSeasonSavedData(level);
      CycleData data = CycleData.get(level);
      int cycleDuration = SeasonTime.ZERO.getCycleDuration();
      if (seasons == null || cycleDuration <= 0) {
         return;
      }

      if (!data.dayTimeSynced) {
         long dayTime = LevelCompat.dayTime(level);
         seasons.seasonCycleTicks = (int)Math.floorMod(dayTime, (long)cycleDuration);
         seasons.setDirty();
         data.completedCycles = (int)(dayTime / cycleDuration);
         data.dayTimeSynced = true;
         data.lastSeenTicks = seasons.seasonCycleTicks;
         data.setDirty();
         SeasonHandler.sendSeasonUpdate(level);
         sync(level);
         return;
      }

      int now = seasons.seasonCycleTicks;
      // Solo cuenta como vuelta un salto hacia atrás de más de medio ciclo (de casi el final a casi
      // cero). warMod recoloca el ciclo cada tick según la fecha y eso lo hace retroceder un tick o
      // dos continuamente; contar cualquier bajada sumaba un año en cada uno de esos retrocesos.
      if (data.lastSeenTicks >= 0 && data.lastSeenTicks - now > cycleDuration / 2) {
         data.completedCycles++;
         data.setDirty();
         sync(level);
         Estaciones.LOGGER.info("Año completado en {}: van {}", Compat.dimensionName(level), data.completedCycles);
      }

      if (now != data.lastSeenTicks) {
         data.lastSeenTicks = now;
         data.setDirty();
      }
   }

   /** Les manda a los jugadores de esa dimensión en qué año va. */
   public static void sync(ServerLevel level) {
      SyncCyclePayload payload = new SyncCyclePayload(Compat.dimensionName(level), CycleData.get(level).completedCycles);
      for (ServerPlayer player : level.players()) {
         Platform.sendToPlayer(player, payload);
      }
   }

   public static void sync(ServerPlayer player) {
      ServerLevel level = LevelCompat.serverLevel(player);
      Platform.sendToPlayer(player, new SyncCyclePayload(Compat.dimensionName(level), CycleData.get(level).completedCycles));
   }
}
