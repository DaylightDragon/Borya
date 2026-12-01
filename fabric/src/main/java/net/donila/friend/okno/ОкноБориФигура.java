package net.donila.friend.okno;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.Direction;


import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.SynchedEntityDataAccess;
public record ОкноБориФигура(int боря, double x, double y, double z, int тик, List<SynchedEntityData.DataValue<?>> числа, List<ItemStack> вещи, float замах, boolean правой, int боль, int смерть, float плавает, boolean вВоде, int тянет, int кровать, float поворот, float наклон, float тело, float голова) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<ОкноБориФигура> TYPE = new CustomPacketPayload.Type(McFriendFabric.id("borya_window_figure"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ОкноБориФигура> CODEC = StreamCodec.of(ОкноБориФигура::записать, ОкноБориФигура::прочитать);
   public static final List<EquipmentSlot> МЕСТА;
   private static final int КОНЕЦ = 255;

   public static ОкноБориФигура из(BoryaEntity б) {
      List<SynchedEntityData.DataValue<?>> числа = new ArrayList();

      for(SynchedEntityData.DataItem<?> ч : ((SynchedEntityDataAccess)б.getEntityData()).mcfriend$все()) {
         if (ч != null) {
            числа.add(ч.value());
         }
      }

      List<ItemStack> вещи = new ArrayList(МЕСТА.size());

      for(EquipmentSlot место : МЕСТА) {
         вещи.add(б.getItemBySlot(место).copy());
      }

      Direction кровать = б.getBedOrientation();
      return new ОкноБориФигура(б.getId(), б.getX(), б.getY(), б.getZ(), б.tickCount, числа, вещи, б.attackAnim, б.swingingArm != InteractionHand.OFF_HAND, б.hurtTime, б.deathTime, б.getSwimAmount(1.0F), б.isInWater(), б.getUseItemRemainingTicks(), кровать == null ? -1 : кровать.get2DDataValue(), б.getYRot(), б.getXRot(), б.yBodyRot, б.yHeadRot);
   }

   private static void записать(RegistryFriendlyByteBuf buf, ОкноБориФигура ф) {
      buf.writeVarInt(ф.боря);
      buf.writeDouble(ф.x);
      buf.writeDouble(ф.y);
      buf.writeDouble(ф.z);
      buf.writeVarInt(ф.тик);

      for(SynchedEntityData.DataValue<?> ч : ф.числа) {
         ч.write(buf);
      }

      buf.writeByte(255);

      for(ItemStack вещь : ф.вещи) {
         ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, вещь);
      }

      buf.writeFloat(ф.замах);
      buf.writeBoolean(ф.правой);
      buf.writeVarInt(ф.боль);
      buf.writeVarInt(ф.смерть);
      buf.writeFloat(ф.плавает);
      buf.writeBoolean(ф.вВоде);
      buf.writeVarInt(ф.тянет);
      buf.writeByte(ф.кровать + 1);
      buf.writeFloat(ф.поворот);
      buf.writeFloat(ф.наклон);
      buf.writeFloat(ф.тело);
      buf.writeFloat(ф.голова);
   }

   private static ОкноБориФигура прочитать(RegistryFriendlyByteBuf buf) {
      int боря = buf.readVarInt();
      double x = buf.readDouble();
      double y = buf.readDouble();
      double z = buf.readDouble();
      int тик = buf.readVarInt();
      List<SynchedEntityData.DataValue<?>> числа = new ArrayList();

      for(int номер = buf.readUnsignedByte(); номер != 255; номер = buf.readUnsignedByte()) {
         числа.add(SynchedEntityData.DataValue.read(buf, номер));
      }

      List<ItemStack> вещи = new ArrayList(МЕСТА.size());

      for(int i = 0; i < МЕСТА.size(); ++i) {
         вещи.add((ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
      }

      float замах = buf.readFloat();
      boolean правой = buf.readBoolean();
      int боль = buf.readVarInt();
      int смерть = buf.readVarInt();
      float плавает = buf.readFloat();
      boolean вВоде = buf.readBoolean();
      int тянет = buf.readVarInt();
      int кровать = buf.readByte() - 1;
      float поворот = buf.readFloat();
      float наклон = buf.readFloat();
      float тело = buf.readFloat();
      float голова = buf.readFloat();
      return new ОкноБориФигура(боря, x, y, z, тик, числа, вещи, замах, правой, боль, смерть, плавает, вВоде, тянет, кровать, поворот, наклон, тело, голова);
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   static {
      МЕСТА = List.of(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
   }
}
