package net.donila.friend.debug;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;


import net.donila.friend.McFriend;
public record ChiselMode(boolean on) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<ChiselMode> TYPE = new CustomPacketPayload.Type(McFriend.id("chisel_mode"));
   public static final StreamCodec<FriendlyByteBuf, ChiselMode> CODEC = CustomPacketPayload.codec(ChiselMode::write, ChiselMode::read);

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   private void write(FriendlyByteBuf buf) {
      buf.writeBoolean(this.on);
   }

   private static ChiselMode read(FriendlyByteBuf buf) {
      return new ChiselMode(buf.readBoolean());
   }
}
