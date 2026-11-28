package com.estaciones;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

/** Mundo y reloj: lo que cambia entre versiones. Desde 26.1: relojes de mundo ({@code getOverworldClockTime}) y {@code ChunkPos.pack}. */
public final class LevelCompat {
   private LevelCompat() {
   }

   /** La hora del mundo, la misma que usa Serene Seasons para su ciclo. */
   public static long dayTime(ServerLevel level) {
      return level.getOverworldClockTime();
   }

   public static ServerLevel serverLevel(ServerPlayer player) {
      return player.level();
   }

   public static long chunkKey(int x, int z) {
      return ChunkPos.pack(x, z);
   }
}
