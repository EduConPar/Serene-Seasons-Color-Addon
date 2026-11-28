package com.estaciones.mixin;

import com.estaciones.client.SeasonColors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sereneseasons.season.SeasonColorHandlers;

/**
 * Se cuela a los dos lados del momento en que Serene Seasons cambia los resolutores de color.
 *
 * <p>Antes, para quedarse con los originales de Minecraft —que es sobre los que hay que teñir si se
 * quiere color absoluto—; después, para poner los nuestros encima de los suyos.
 *
 * <p>Se hace aquí y no en un evento de arranque del cliente porque el orden importa: enganchado al
 * propio método de Serene Seasons, siempre ocurre en el sitio exacto, pase lo que pase con el orden
 * de carga de los mods.
 */
@Mixin(value = SeasonColorHandlers.class, remap = false)
public abstract class SeasonColorHandlersMixin {
   @Inject(method = "registerGrassAndFoliageColorHandlers", at = @At("HEAD"), remap = false)
   private static void estaciones$capture(CallbackInfo ci) {
      SeasonColors.captureVanilla();
   }

   @Inject(method = "registerGrassAndFoliageColorHandlers", at = @At("TAIL"), remap = false)
   private static void estaciones$install(CallbackInfo ci) {
      SeasonColors.install();
   }
}
