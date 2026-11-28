package com.estaciones.config;

/**
 * Los colores de una subestación (o estación tropical) tal como se escriben en
 * {@code config/estaciones.json}.
 *
 * <p>Todo es opcional: lo que falte o no se entienda se rellena con el valor de fábrica al cargar, y
 * el fichero se reescribe ya completo. Los colores van como texto {@code "#RRGGBB"}; {@code "#FFFFFF"}
 * significa «no teñir». Una saturación de {@code -1} la deja como esté.
 *
 * <p>Las estaciones tropicales no tienen agua ni proporción de mezcla propias: usan las de la
 * subestación en curso, así que en ellas esos campos se quedan a {@code null} y no se escriben.
 */
public final class ColorEntry {
   public String grassColor;
   public Float grassSaturation;
   public String foliageColor;
   public Float foliageSaturation;
   public String birchColor;
   public Float blendRatio;
   public String waterColor;
   public Float waterBlendRatio;
}
