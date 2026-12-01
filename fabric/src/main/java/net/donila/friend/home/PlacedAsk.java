package net.donila.friend.home;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;


import net.donila.friend.McFriendFabric;
public record PlacedAsk(int radius) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<PlacedAsk> TYPE = new CustomPacketPayload.Type(McFriendFabric.id("placed_ask"));
   public static final StreamCodec<FriendlyByteBuf, PlacedAsk> CODEC = CustomPacketPayload.codec(PlacedAsk::write, PlacedAsk::read);

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   private void write(FriendlyByteBuf buf) {
      buf.writeVarInt(this.radius);
   }

   private static PlacedAsk read(FriendlyByteBuf buf) {
      return new PlacedAsk(buf.readVarInt());
   }
}
