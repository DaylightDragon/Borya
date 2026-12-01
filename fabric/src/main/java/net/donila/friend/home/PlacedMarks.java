package net.donila.friend.home;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;


import net.donila.friend.McFriendFabric;
public record PlacedMarks(long[] cells) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<PlacedMarks> TYPE = new CustomPacketPayload.Type(McFriendFabric.id("placed_marks"));
   public static final StreamCodec<FriendlyByteBuf, PlacedMarks> CODEC = CustomPacketPayload.codec(PlacedMarks::write, PlacedMarks::read);

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   private void write(FriendlyByteBuf buf) {
      buf.writeLongArray(this.cells);
   }

   private static PlacedMarks read(FriendlyByteBuf buf) {
      return new PlacedMarks(buf.readLongArray());
   }
}
