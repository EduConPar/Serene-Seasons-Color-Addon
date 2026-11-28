package com.estaciones.mixin;

import com.estaciones.season.Palette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sereneseasons.config.SeasonsConfig;

/**
 * Serene Seasons 10.1 (Minecraft 1.21.1) saca los colores por defecto de su {@code seasons.toml} de
 * los getters de {@code Season.SubSeason}, en la inicialización estática de esta clase. Hasta que
 * termina, {@code SeasonColorProviderMixin} le deja los suyos: si escribiera los de esta paleta, al
 * volver a arrancar no sabría leer algunos (por ejemplo {@code 0xC25A2E}) y el juego no arrancaría.
 *
 * <p>Las demás versiones de Serene Seasons no lo hacen así; ahí el aviso llega igual pero no cambia
 * nada, porque la paleta ya está activa desde el principio.
 */
@Mixin(value = SeasonsConfig.class, remap = false)
public abstract class SeasonsConfigMixin {
   @Inject(method = "<clinit>", at = @At("RETURN"), remap = false)
   private static void estaciones$defaultsBuilt(CallbackInfo ci) {
      Palette.seasonsConfigReady();
   }
}
