package com.estaciones.client;

import com.estaciones.Estaciones;
import com.estaciones.season.Palette;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * {@code /estaciones reload}: vuelve a leer {@code config/estaciones.json} y repinta el mundo, para
 * probar colores sin reiniciar el juego.
 *
 * <p>Es un comando de cliente: no necesita permisos y funciona también en servidores que no lo
 * tengan. Solo recarga la config de este cliente; en un servidor dedicado, los ajustes de nieve,
 * hielo y clima siguen siendo los del servidor. Cada loader lo registra a su manera y llama a
 * {@link #run}.
 */
public final class ReloadCommand {
   public static final String NAME = "estaciones";
   public static final String RELOAD = "reload";

   private ReloadCommand() {
   }

   public static int run(Consumer<Component> feedback, Consumer<Component> error) {
      try {
         Estaciones.reloadConfig();
      } catch (Exception e) {
         Estaciones.LOGGER.error("No se pudo recargar config/estaciones.json; se siguen usando los colores de antes", e);
         error.accept(Component.translatable("estaciones.command.reload.failed", describe(e)));
         return 0;
      }

      refresh(Minecraft.getInstance());

      int invalid = Palette.invalidValues();
      if (invalid > 0) {
         feedback.accept(Component.translatable("estaciones.command.reload.invalid", invalid).withStyle(ChatFormatting.YELLOW));
      } else {
         feedback.accept(Component.translatable("estaciones.command.reload.success"));
      }

      return 1;
   }

   /** Lo mismo que hace Serene Seasons al cambiar de estación, más vaciar la caché de color del mundo. */
   private static void refresh(Minecraft minecraft) {
      if (minecraft.level != null) {
         minecraft.level.clearTintCaches();
      }

      ClientCompat.redrawAll(minecraft);
   }

   /** Lo que dice Gson del error, sin el nombre de la clase de la excepción delante. */
   private static String describe(Exception e) {
      Throwable cause = e.getCause() != null ? e.getCause() : e;
      String message = cause.getMessage() != null ? cause.getMessage() : cause.getClass().getSimpleName();
      int colon = message.indexOf("Exception: ");
      return colon >= 0 ? message.substring(colon + "Exception: ".length()) : message;
   }
}
