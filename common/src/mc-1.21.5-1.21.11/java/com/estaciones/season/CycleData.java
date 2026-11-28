package com.estaciones.season;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Los dos datos que Serene Seasons no guarda: cuántos años completos lleva el mundo y si el ciclo ya
 * se enganchó una vez al reloj del mundo.
 *
 * <p>Van en un fichero propio dentro del mundo ({@code data/estaciones_ciclos.dat}), no dentro del de
 * Serene Seasons. Así no hace falta añadirle campos a su {@code SeasonSavedData} —que es ajeno y
 * podría cambiar de forma en cualquier actualización— y el dato sobrevive aunque se desinstale este
 * mod y se vuelva a poner.
 *
 * <p>Desde 1.21.5 se guarda con un {@link Codec}; las claves son las mismas que en 1.21.1-1.21.4,
 * así que un mundo pasa de una versión a otra sin perder la cuenta.
 */
public class CycleData extends SavedData {
   public static final Codec<CycleData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
         Codec.INT.optionalFieldOf("CompletedCycles", 0).forGetter(data -> data.completedCycles),
         Codec.BOOL.optionalFieldOf("DayTimeSynced", false).forGetter(data -> data.dayTimeSynced),
         Codec.INT.optionalFieldOf("LastSeenTicks", -1).forGetter(data -> data.lastSeenTicks)
      ).apply(instance, CycleData::new));

   // Mismo tipo de datafix que usa Serene Seasons para su propio fichero.
   public static final SavedDataType<CycleData> TYPE =
      new SavedDataType<>("estaciones_ciclos", CycleData::new, CODEC, DataFixTypes.LEVEL);

   public int completedCycles;
   public boolean dayTimeSynced;
   /** Lo último que se le vio a Serene Seasons, para saber cuándo da la vuelta el año. */
   public int lastSeenTicks = -1;

   public CycleData() {
   }

   private CycleData(int completedCycles, boolean dayTimeSynced, int lastSeenTicks) {
      this.completedCycles = completedCycles;
      this.dayTimeSynced = dayTimeSynced;
      this.lastSeenTicks = lastSeenTicks;
   }

   public static CycleData get(ServerLevel level) {
      return level.getDataStorage().computeIfAbsent(TYPE);
   }
}
