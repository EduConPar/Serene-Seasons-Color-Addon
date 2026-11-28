package com.estaciones.mixin;

import com.estaciones.Estaciones;
import com.estaciones.season.NearestBiome;
import com.estaciones.season.SeasonTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sereneseasons.init.ModConfig;
import sereneseasons.season.SeasonHooks;

/**
 * Las tres cosas que el fork cambiaba del clima: poder apagar la nieve que cuaja, poder apagar el
 * hielo, y que la costa tenga el clima del terreno que tiene pegado.
 *
 * <p>Los dos primeros se cortan de raíz antes de que Serene Seasons decida nada. El tercero se
 * resuelve sustituyendo el bioma con el que se consulta: en playas, ríos y océanos se usa el del
 * bioma de tierra más cercano, igual que con el color.
 *
 * <p>Desde 1.21.3 los ganchos de Serene Seasons llevan un {@code int} más (el nivel del mar), que se
 * pasa tal cual.
 */
@Mixin(value = SeasonHooks.class, remap = false)
public abstract class SeasonHooksMixin {
   @Inject(method = "shouldSnowHook", at = @At("HEAD"), cancellable = true, remap = false)
   private static void estaciones$snow(Biome biome, LevelReader level, BlockPos pos, int seaLevel, CallbackInfoReturnable<Boolean> cir) {
      if (!Estaciones.config().snowAccumulation) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "shouldFreezeWarmEnoughToRainHook", at = @At("HEAD"), cancellable = true, remap = false)
   private static void estaciones$ice(Biome biome, BlockPos pos, int seaLevel, LevelReader level, CallbackInfoReturnable<Boolean> cir) {
      // Devolver «hace demasiado calor para congelar» es como vanilla evita poner hielo.
      if (!Estaciones.config().iceFormation) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "getPrecipitationAtTickIceAndSnowHook", at = @At("HEAD"), cancellable = true, remap = false)
   private static void estaciones$precipitation(
      LevelReader level, Biome biome, BlockPos pos, int seaLevel, CallbackInfoReturnable<Biome.Precipitation> cir
   ) {
      if (!Estaciones.config().nearestBiomePrecipitation) {
         return;
      }

      Holder<Biome> here = level.getBiome(pos);
      if (!here.is(SeasonTags.NEAREST_COLOR)) {
         return;
      }

      Holder<Biome> nearest = NearestBiome.find(level, pos.getX(), pos.getZ());
      if (nearest == null || nearest == here) {
         return;
      }

      if (!nearest.value().hasPrecipitation()) {
         cir.setReturnValue(Biome.Precipitation.NONE);
         return;
      }

      boolean snow = ModConfig.seasons.generateSnowAndIce
         ? SeasonHooks.coldEnoughToSnowSeasonal(level, nearest, pos, seaLevel)
         : nearest.value().coldEnoughToSnow(pos, seaLevel);
      cir.setReturnValue(snow ? Biome.Precipitation.SNOW : Biome.Precipitation.RAIN);
   }
}
