package com.estaciones.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.estaciones.Compat;

/** Cuántos años lleva el mundo, para que el cliente pueda enseñar la fecha. */
public record SyncCyclePayload(String dimension, int completedCycles) implements CustomPacketPayload {
   public static final Type<SyncCyclePayload> TYPE =
      Compat.payloadType("estaciones", "ciclos");

   public static final StreamCodec<RegistryFriendlyByteBuf, SyncCyclePayload> CODEC = StreamCodec.composite(
      ByteBufCodecs.stringUtf8(256), SyncCyclePayload::dimension,
      ByteBufCodecs.VAR_INT, SyncCyclePayload::completedCycles,
      SyncCyclePayload::new
   );

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
