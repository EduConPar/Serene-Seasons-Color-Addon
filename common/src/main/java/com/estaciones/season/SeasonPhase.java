package com.estaciones.season;

import com.estaciones.Estaciones;
import com.estaciones.platform.Platform;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.Season;

/**
 * Entre qué dos subestaciones (o estaciones tropicales) está el mundo y por dónde va del paso de una a
 * otra. Con {@code smoothTransitions} apagado, {@code t} es siempre 0 y {@code from} es la que
 * Serene Seasons dice que toca.
 *
 * <p>El fundido va centrado: el color de cada subestación es el que se ve justo a la mitad de ella,
 * que es su pico. En la primera mitad viene fundiéndose desde la anterior y en la segunda se va
 * hacia la siguiente. Si empezara en su color el primer día, a mitad de mes ya estaría a medio camino
 * de la siguiente (pleno invierno se vería de final de invierno, febrero ya rosa de primavera…).
 *
 * <p>Con el calendario de warMod instalado se aplica su mismo desfase (un tercio de subestación hacia
 * atrás, para que los equinoccios caigan en su fecha real), así el color va a la par que la fecha.
 * Mismo código en NeoForge y en Fabric.
 */
public record SeasonPhase<T>(T from, T to, float t) {
   private static Boolean calendar;

   public static SeasonPhase<Season.SubSeason> subSeason(ISeasonState state) {
      if (!Estaciones.config().smoothTransitions) {
         Season.SubSeason now = state.getSubSeason();
         return new SeasonPhase<>(now, now, 0.0F);
      }

      Season.SubSeason[] values = Season.SubSeason.values();
      int subSeasonDuration = state.getSubSeasonDuration();
      // Media subestación hacia atrás: así t = 0 cae a mitad de cada subestación, en su pico.
      int shifted = Math.floorMod(shiftedTicks(state) - subSeasonDuration / 2, state.getCycleDuration());
      int index = shifted / subSeasonDuration % values.length;
      float t = shifted % subSeasonDuration / (float)subSeasonDuration;
      return new SeasonPhase<>(values[index], values[(index + 1) % values.length], t);
   }

   public static SeasonPhase<Season.TropicalSeason> tropical(ISeasonState state) {
      if (!Estaciones.config().smoothTransitions) {
         Season.TropicalSeason now = state.getTropicalSeason();
         return new SeasonPhase<>(now, now, 0.0F);
      }

      Season.TropicalSeason[] values = Season.TropicalSeason.values();
      // Igual que ISeasonState#getTropicalSeason(): ((time/subSeasonDuration + 11) / 2 + 5) % 6, pero
      // en forma continua para sacar también el avance fraccionario.
      // Cada estación tropical dura dos subestaciones: se centra restando una (la mitad de su tramo).
      double x = Math.floorMod(shiftedTicks(state) - state.getSubSeasonDuration(), state.getCycleDuration()) / (double)state.getSubSeasonDuration();
      double raw = (x + 11.0) / 2.0 + 5.0;
      double mod = raw - Math.floor(raw / values.length) * values.length;
      int index = (int)Math.floor(mod) % values.length;
      return new SeasonPhase<>(values[index], values[(index + 1) % values.length], (float)(mod - Math.floor(mod)));
   }

   private static int shiftedTicks(ISeasonState state) {
      if (calendar == null) {
         // Se pregunta tarde (al pintar), cuando la lista de mods ya existe.
         calendar = Platform.isModLoaded("warmod") || Platform.isModLoaded("skipnight");
      }

      int shift = calendar ? Math.round(state.getSubSeasonDuration() / 3.0F) : 0;
      return Math.floorMod(state.getSeasonCycleTicks() - shift, state.getCycleDuration());
   }
}
