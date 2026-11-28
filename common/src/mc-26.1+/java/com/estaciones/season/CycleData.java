package com.estaciones.season;

import com.estaciones.Compat;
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
 * <p>Van en un fichero propio dentro del mundo , no dentro del de
 * Serene Seasons. Así no hace falta añadirle campos a su {@code SeasonSavedData} —que es ajeno y
 * podría cambiar de forma en cualquier actualización— y el dato sobrevive aunque se desinstale este
 * mod y se vuelva a poner.
 *
 * <p>Desde 26.1 el nombre del fichero es un identificador y va en {@code data/estaciones/ciclos.dat}.
 * Un mundo que venga de 1.21.x no encuentra el {@code estaciones_ciclos.dat} de antes y vuelve a
 * engancharse al reloj del mundo, como uno nuevo: el año se recalcula a partir de la hora del mundo.
 */
public class CycleData extends SavedData {
   public static final Codec<CycleData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
         Codec.INT.optionalFieldOf("CompletedCycles", 0).forGetter(data -> data.completedCycles),
         Codec.BOOL.optionalFieldOf("DayTimeSynced", false).forGetter(data -> data.dayTimeSynced),
         Codec.INT.optionalFieldOf("LastSeenTicks", -1).forGetter(data -> data.lastSeenTicks)
      ).apply(instance, CycleData::new));

   // Mismo tipo de datafix que usa Serene Seasons para su propio fichero.
   public static final SavedDataType<CycleData> TYPE =
      new SavedDataType<>(Compat.id("estaciones", "ciclos"), CycleData::new, CODEC, DataFixTypes.LEVEL);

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
