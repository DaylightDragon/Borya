package net.donila.friend.okno;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;


import net.donila.friend.McFriendFabric;
public record ОкноБориОткрыть() implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<ОкноБориОткрыть> TYPE = new CustomPacketPayload.Type(McFriendFabric.id("borya_window_open"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ОкноБориОткрыть> CODEC = StreamCodec.unit(new ОкноБориОткрыть());

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
