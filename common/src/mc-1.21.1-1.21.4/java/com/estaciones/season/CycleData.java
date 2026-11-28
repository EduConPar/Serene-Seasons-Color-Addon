package com.estaciones.season;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Los dos datos que Serene Seasons no guarda: cuántos años completos lleva el mundo y si el ciclo ya
 * se enganchó una vez al reloj del mundo.
 *
 * <p>Van en un fichero propio dentro del mundo, no dentro del de Serene Seasons. Así no hace falta
 * añadirle campos a su {@code SavedData} —que es ajeno y podría cambiar de forma en cualquier
 * actualización— y el dato sobrevive aunque se desinstale este mod y se vuelva a poner.
 */
public class CycleData extends SavedData {
   private static final String FILE = "estaciones_ciclos";

   public int completedCycles;
   public boolean dayTimeSynced;
   /** Lo último que se le vio a Serene Seasons, para saber cuándo da la vuelta el año. */
   public int lastSeenTicks = -1;

   public static CycleData get(ServerLevel level) {
      return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(CycleData::new, CycleData::load, null), FILE);
   }

   private static CycleData load(CompoundTag nbt, HolderLookup.Provider provider) {
      CycleData data = new CycleData();
      data.completedCycles = nbt.getInt("CompletedCycles");
      data.dayTimeSynced = nbt.getBoolean("DayTimeSynced");
      data.lastSeenTicks = nbt.contains("LastSeenTicks") ? nbt.getInt("LastSeenTicks") : -1;
      return data;
   }

   @Override
   public CompoundTag save(CompoundTag nbt, HolderLookup.Provider provider) {
      nbt.putInt("CompletedCycles", this.completedCycles);
      nbt.putBoolean("DayTimeSynced", this.dayTimeSynced);
      nbt.putInt("LastSeenTicks", this.lastSeenTicks);
      return nbt;
   }
}
