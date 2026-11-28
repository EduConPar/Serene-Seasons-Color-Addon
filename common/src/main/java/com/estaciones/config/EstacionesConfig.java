package com.estaciones.config;

import com.estaciones.season.Palette;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Los ajustes que el fork de Serene Seasons llevaba metidos en su propia config.
 *
 * <p>Van en un fichero propio y no en el de Serene Seasons a propósito: ese lo escribe él, y una
 * opción nuestra dentro del suyo desaparecería a la primera que regenerase el fichero.
 */
public final class EstacionesConfig {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   /** Colores absolutos por subestación en vez de la mezcla por superposición de Serene Seasons. */
   public boolean absoluteColors = true;
   /** Teñir también el agua. */
   public boolean changeWaterColor = true;
   /** En playas, ríos y océanos, tomar el color del bioma de tierra más cercano. */
   public boolean nearestBiomeColor = true;
   /** Lo mismo con el clima: la costa llueve como el terreno que tiene pegado. */
   public boolean nearestBiomePrecipitation = true;
   /** Dejar que la nieve cuaje. */
   public boolean snowAccumulation = true;
   /** Dejar que se forme hielo. */
   public boolean iceFormation = true;
   /**
    * Fundir cada subestación con la siguiente en vez de saltar de golpe. Con el calendario de warMod
    * usa su mismo desfase de fechas.
    */
   public boolean smoothTransitions = true;
   /**
    * Colores por subestación: hierba, hojas, abedul, sus saturaciones, cuánto pesa la estación sobre
    * el bioma y el agua. Mandan sobre los de Serene Seasons en los dos loaders. Lo que falte se
    * rellena con los de fábrica (ver {@link Palette}).
    */
   public Map<String, ColorEntry> subSeasonColors;
   /** Lo mismo para las estaciones tropicales (sin agua ni mezcla: usan las de la subestación). */
   public Map<String, ColorEntry> tropicalSeasonColors;

   /**
    * Carga de arranque. Si el fichero está roto se usan los valores de fábrica, pero el fichero
    * <b>no</b> se reescribe: así no se pierde lo que hubiera dentro por una coma mal puesta.
    */
   public static EstacionesConfig load(Path path) {
      EstacionesConfig config;
      boolean broken = false;
      try {
         config = read(path);
      } catch (IOException | RuntimeException e) {
         // Un fichero roto no puede tumbar el arranque: se avisa y se sigue con los valores de fábrica.
         com.estaciones.Estaciones.LOGGER.error("No se pudo leer {}, se usan los valores por defecto y el fichero se deja como está", path, e);
         config = new EstacionesConfig();
         broken = true;
      }

      // Completa y normaliza los colores, y deja la paleta lista para los resolutores.
      Palette.load(config);
      if (!broken) {
         // Se reescribe para que aparezcan las opciones nuevas en ficheros de versiones anteriores.
         config.save(path);
      }

      return config;
   }

   /**
    * Recarga en caliente (comando {@code /estaciones reload}). A diferencia de {@link #load}, si el
    * fichero está roto lanza la excepción y no toca nada: se siguen usando los colores que había.
    */
   public static EstacionesConfig reload(Path path) throws IOException {
      EstacionesConfig config = read(path);
      Palette.load(config);
      config.save(path);
      return config;
   }

   /** Lee el fichero; si no existe, devuelve los valores de fábrica. */
   private static EstacionesConfig read(Path path) throws IOException {
      if (!Files.exists(path)) {
         return new EstacionesConfig();
      }

      EstacionesConfig config = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), EstacionesConfig.class);
      // Un fichero vacío da null.
      return config != null ? config : new EstacionesConfig();
   }

   public void save(Path path) {
      try {
         Files.createDirectories(path.getParent());
         Files.writeString(path, GSON.toJson(this), StandardCharsets.UTF_8);
      } catch (IOException e) {
         com.estaciones.Estaciones.LOGGER.error("No se pudo escribir {}", path, e);
      }
   }
}
