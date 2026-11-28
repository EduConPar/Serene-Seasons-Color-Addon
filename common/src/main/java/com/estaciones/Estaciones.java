package com.estaciones;

import com.estaciones.config.EstacionesConfig;
import com.estaciones.platform.Platform;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Lo que el fork de Serene Seasons hacía, hecho desde fuera.
 *
 * <p>Serene Seasons es All Rights Reserved, así que este mod no lleva ni una línea suya: se limita a
 * inyectarle el comportamiento del fork con mixins y a guardar aparte el contador de años, que es lo
 * único que él no sabe llevar. El jugador instala el Serene Seasons oficial.
 *
 * <p>Esta clase es común a NeoForge y Fabric; la entrada de cada loader está en su carpeta
 * ({@code EstacionesNeoForge}, {@code EstacionesFabric}) y solo engancha eventos y red.
 */
public final class Estaciones {
   public static final String MOD_ID = "estaciones";
   public static final Logger LOGGER = LoggerFactory.getLogger("Estaciones");

   private static volatile EstacionesConfig config;

   private Estaciones() {
   }

   /**
    * Se carga perezosamente porque el mixin de colores del cliente puede ejecutarse antes que la
    * entrada del loader (en Fabric depende del orden en que se llamen los entrypoints).
    */
   public static synchronized EstacionesConfig config() {
      if (config == null) {
         config = EstacionesConfig.load(configPath());
      }

      return config;
   }

   /** Vuelve a leer la config. Si el fichero está roto lanza la excepción y se queda la de antes. */
   public static synchronized EstacionesConfig reloadConfig() throws java.io.IOException {
      config = EstacionesConfig.reload(configPath());
      return config;
   }

   public static void logLoaded() {
      EstacionesConfig c = config();
      LOGGER.info("Estaciones cargado: color absoluto {}, agua {}, bioma más cercano {}, transiciones suaves {}",
         c.absoluteColors, c.changeWaterColor, c.nearestBiomeColor, c.smoothTransitions);

      if (Boolean.getBoolean("estaciones.smoke")) {
         preloadForSmokeTest();
      }
   }

   /**
    * Solo para {@code tools/smoke.sh} (la propiedad la pone el {@code runServer} de Gradle, nunca el
    * jar): carga ya los ganchos de clima de Serene Seasons, que en un servidor sin jugadores no se
    * usan nunca, para que Mixin les aplique {@code SeasonHooksMixin} y los exporte a {@code .mixin.out}.
    */
   private static void preloadForSmokeTest() {
      try {
         Class.forName("sereneseasons.season.SeasonHooks", true, Estaciones.class.getClassLoader());
         LOGGER.info("Prueba: SeasonHooks cargado");
      } catch (Throwable e) {
         LOGGER.error("Prueba: no se pudo cargar SeasonHooks", e);
      }
   }

   private static Path configPath() {
      return Platform.configDir().resolve("estaciones.json");
   }
}
