package com.estaciones;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

/** Mundo y reloj: lo que cambia entre versiones. Hasta 1.21.5. */
public final class LevelCompat {
   private LevelCompat() {
   }

   /** La hora del mundo, la misma que usa Serene Seasons para su ciclo. */
   public static long dayTime(ServerLevel level) {
      return level.getDayTime();
   }

   public static ServerLevel serverLevel(ServerPlayer player) {
      return player.serverLevel();
   }

   public static long chunkKey(int x, int z) {
      return ChunkPos.asLong(x, z);
   }
}
