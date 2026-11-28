package com.estaciones;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import sereneseasons.api.SSGameRules;

/** Lo que cambia de nombre entre versiones de Minecraft. Versión 1.21.3 a 1.21.10: {@code lookupOrThrow} y {@code get}. */
public final class Compat {
   /**
    * Si Serene Seasons saca de sus getters de color los valores por defecto que escribe en
    * {@code seasons.toml}. Solo la 10.1 (Minecraft 1.21.1); ver {@code SeasonsConfigMixin}.
    */
   public static final boolean SS_COLOR_DEFAULTS_FROM_GETTERS = false;

   private Compat() {
   }

   public static TagKey<Biome> biomeTag(String namespace, String path) {
      return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(namespace, path));
   }

   public static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String namespace, String path) {
      return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(namespace, path));
   }

   /** La dimensión a partir de su nombre ({@code minecraft:overworld}), o null si no es un nombre válido. */
   public static ResourceKey<Level> dimension(String name) {
      ResourceLocation id = ResourceLocation.tryParse(name);
      return id == null ? null : ResourceKey.create(Registries.DIMENSION, id);
   }

   public static String dimensionName(Level level) {
      return level.dimension().location().toString();
   }

   /** La gamerule doSeasonCycle de Serene Seasons. */
   public static boolean seasonCycleEnabled(ServerLevel level) {
      return level.getGameRules().getBoolean(SSGameRules.RULE_DOSEASONCYCLE);
   }

   /** El holder registrado de un bioma (los resolutores de color solo reciben el {@link Biome}). */
   public static Holder<Biome> holderOf(Level level, Biome biome) {
      Registry<Biome> registry = level.registryAccess().lookupOrThrow(Registries.BIOME);
      return registry.getResourceKey(biome).flatMap(registry::get).map(reference -> (Holder<Biome>)reference).orElse(null);
   }
}
