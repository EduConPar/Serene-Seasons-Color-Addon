package com.estaciones.mixin;

import com.estaciones.season.Palette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sereneseasons.api.season.Season;

/**
 * Los getters de color de las estaciones de Serene Seasons pasan a devolver los de
 * {@code config/estaciones.json}. En Fabric los lleva fijos en el código; en NeoForge salen de su
 * {@code seasons.toml}, que con esto deja de mandar en los colores.
 *
 * <p>Se hace en los getters y no en nuestros resolutores porque así lo nota todo el que los lea: el
 * color del abedul lo pinta Serene Seasons por su cuenta, y otros mods pueden preguntar por la API.
 *
 * <p>No se tocan mientras Serene Seasons 10.1 construye sus valores por defecto: ver
 * {@link Palette#overrideGetters()}.
 */
@Mixin(value = {Season.SubSeason.class, Season.TropicalSeason.class}, remap = false)
public abstract class SeasonColorProviderMixin {
   @Inject(method = "getGrassOverlay", at = @At("HEAD"), cancellable = true, remap = false)
   private void estaciones$grass(CallbackInfoReturnable<Integer> cir) {
      if (Palette.overrideGetters()) {
         cir.setReturnValue(Palette.grass(this));
      }
   }

   @Inject(method = "getGrassSaturationMultiplier", at = @At("HEAD"), cancellable = true, remap = false)
   private void estaciones$grassSaturation(CallbackInfoReturnable<Float> cir) {
      if (Palette.overrideGetters()) {
         cir.setReturnValue(Palette.grassSaturation(this));
      }
   }

   @Inject(method = "getFoliageOverlay", at = @At("HEAD"), cancellable = true, remap = false)
   private void estaciones$foliage(CallbackInfoReturnable<Integer> cir) {
      if (Palette.overrideGetters()) {
         cir.setReturnValue(Palette.foliage(this));
      }
   }

   @Inject(method = "getFoliageSaturationMultiplier", at = @At("HEAD"), cancellable = true, remap = false)
   private void estaciones$foliageSaturation(CallbackInfoReturnable<Float> cir) {
      if (Palette.overrideGetters()) {
         cir.setReturnValue(Palette.foliageSaturation(this));
      }
   }

   @Inject(method = "getBirchColor", at = @At("HEAD"), cancellable = true, remap = false)
   private void estaciones$birch(CallbackInfoReturnable<Integer> cir) {
      if (Palette.overrideGetters()) {
         cir.setReturnValue(Palette.birch(this));
      }
   }
}
