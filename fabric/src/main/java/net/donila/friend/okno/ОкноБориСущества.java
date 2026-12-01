package net.donila.friend.okno;

import com.mojang.authlib.GameProfile;
import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public record ОкноБориСущества(List<Существо> кто) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<ОкноБориСущества> TYPE = new CustomPacketPayload.Type<>(McFriendFabric.id("borya_window_beings"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ОкноБориСущества> CODEC = StreamCodec.of(ОкноБориСущества::записать, ОкноБориСущества::прочитать);
   public static final double ВОКРУГ = 30.0D;
   public static final int НЕ_БОЛЬШЕ = 48;
   private static final int КОНЕЦ = 255;

   public static ОкноБориСущества из(BoryaEntity боря) {
      AABB где = боря.getBoundingBox().inflate(ВОКРУГ);
      List<Entity> рядом = боря.level().getEntities(
              боря,
              где,
              (ex) -> !ex.isRemoved()
                      && !ex.isSpectator()
                      && ex.getType() != EntityType.MARKER
                      && ex.getType() != EntityType.INTERACTION
                      && ex.getType() != EntityType.AREA_EFFECT_CLOUD
                      && МирВокругБори.видноБоре(боря, ex.getX(), ex.getY() + 0.1, ex.getZ())
      );
      Comparator<Entity> порядок = Comparator.<Entity>comparingInt((ex) -> ex instanceof LivingEntity ? 0 : 1)
              .thenComparingDouble(боря::distanceToSqr);
      рядом.sort(порядок);

      List<Существо> кто = new ArrayList<>();
      for (Entity e : рядом.subList(0, Math.min(НЕ_БОЛЬШЕ, рядом.size()))) {
         кто.add(снять(e));
      }

      return new ОкноБориСущества(кто);
   }

   static Существо снять(Entity e) {
      if (e instanceof LivingEntity живое) {
         return снятьЖивое(живое);
      } else {
         List<SynchedEntityData.DataValue<?>> числа = new ArrayList<>();
         for (SynchedEntityData.DataItem<?> ч : ((SynchedEntityDataAccess) e.getEntityData()).mcfriend$все()) {
            if (ч != null) {
               числа.add(ч.value());
            }
         }

         List<ItemStack> пусто = new ArrayList<>(ОкноБориФигура.МЕСТА.size());
         for (int i = 0; i < ОкноБориФигура.МЕСТА.size(); ++i) {
            пусто.add(ItemStack.EMPTY);
         }

         return new Существо(
                 e.getId(),
                 BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()),
                 e.getX(),
                 e.getY(),
                 e.getZ(),
                 e.getYRot(),
                 e.getXRot(),
                 e.getYRot(),
                 e.getYRot(),
                 e.tickCount,
                 числа,
                 пусто,
                 0.0F,
                 true,
                 0,
                 0,
                 null,
                 особое(e)
         );
      }
   }

   static int особое(Entity e) {
      if (e instanceof FallingBlockEntity падает) {
         return Block.getId(падает.getBlockState());
      } else if (e instanceof HangingEntity висит) {
         return висит.getDirection().get3DDataValue();
      } else if (e instanceof ExperienceOrb шарик) {
         return шарик.getValue();
      } else {
         return 0;
      }
   }

   static Существо снятьЖивое(LivingEntity e) {
      List<SynchedEntityData.DataValue<?>> числа = new ArrayList<>();
      for (SynchedEntityData.DataItem<?> ч : ((SynchedEntityDataAccess) e.getEntityData()).mcfriend$все()) {
         if (ч != null) {
            числа.add(ч.value());
         }
      }

      List<ItemStack> вещи = new ArrayList<>(ОкноБориФигура.МЕСТА.size());
      for (EquipmentSlot место : ОкноБориФигура.МЕСТА) {
         вещи.add(e.getItemBySlot(место).copy());
      }

      GameProfile профиль = e instanceof Player игрок ? игрок.getGameProfile() : null;
      boolean правой = e.swingingArm != InteractionHand.OFF_HAND;

      return new Существо(
              e.getId(),
              BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()),
              e.getX(),
              e.getY(),
              e.getZ(),
              e.getYRot(),
              e.getXRot(),
              e.yBodyRot,
              e.yHeadRot,
              e.tickCount,
              числа,
              вещи,
              e.attackAnim,
              правой,
              e.hurtTime,
              e.deathTime,
              профиль,
              0
      );
   }

   private static void записать(RegistryFriendlyByteBuf buf, ОкноБориСущества с) {
      buf.writeVarInt(с.кто.size());

      for (Существо к : с.кто) {
         buf.writeVarInt(к.номер);
         buf.writeResourceLocation(к.вид);
         buf.writeDouble(к.x);
         buf.writeDouble(к.y);
         buf.writeDouble(к.z);
         buf.writeFloat(к.поворот);
         buf.writeFloat(к.наклон);
         buf.writeFloat(к.тело);
         buf.writeFloat(к.голова);
         buf.writeVarInt(к.тик);

         for (SynchedEntityData.DataValue<?> ч : к.числа) {
            ч.write(buf);
         }

         buf.writeByte(КОНЕЦ);

         for (ItemStack вещь : к.вещи) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, вещь);
         }

         buf.writeFloat(к.замах);
         buf.writeBoolean(к.правой);
         buf.writeVarInt(к.боль);
         buf.writeVarInt(к.смерть);
         buf.writeBoolean(к.профиль != null);
         if (к.профиль != null) {
            ByteBufCodecs.GAME_PROFILE.encode(buf, к.профиль);
         }

         buf.writeVarInt(к.особое);
      }
   }

   private static ОкноБориСущества прочитать(RegistryFriendlyByteBuf buf) {
      int сколько = buf.readVarInt();
      List<Существо> кто = new ArrayList<>(сколько);

      for (int n = 0; n < сколько; ++n) {
         int номер = buf.readVarInt();
         ResourceLocation вид = buf.readResourceLocation();
         double x = buf.readDouble();
         double y = buf.readDouble();
         double z = buf.readDouble();
         float поворот = buf.readFloat();
         float наклон = buf.readFloat();
         float тело = buf.readFloat();
         float голова = buf.readFloat();
         int тик = buf.readVarInt();

         List<SynchedEntityData.DataValue<?>> числа = new ArrayList<>();
         for (int номерЧисла = buf.readUnsignedByte(); номерЧисла != КОНЕЦ; номерЧисла = buf.readUnsignedByte()) {
            числа.add(SynchedEntityData.DataValue.read(buf, номерЧисла));
         }

         List<ItemStack> вещи = new ArrayList<>(ОкноБориФигура.МЕСТА.size());
         for (int i = 0; i < ОкноБориФигура.МЕСТА.size(); ++i) {
            вещи.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
         }

         float замах = buf.readFloat();
         boolean правой = buf.readBoolean();
         int боль = buf.readVarInt();
         int смерть = buf.readVarInt();
         GameProfile профиль = buf.readBoolean() ? ByteBufCodecs.GAME_PROFILE.decode(buf) : null;
         int особое = buf.readVarInt();

         кто.add(new Существо(номер, вид, x, y, z, поворот, наклон, тело, голова, тик, числа, вещи, замах, правой, боль, смерть, профиль, особое));
      }

      return new ОкноБориСущества(кто);
   }

   @Override
   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public record Существо(
           int номер,
           ResourceLocation вид,
           double x,
           double y,
           double z,
           float поворот,
           float наклон,
           float тело,
           float голова,
           int тик,
           List<SynchedEntityData.DataValue<?>> числа,
           List<ItemStack> вещи,
           float замах,
           boolean правой,
           int боль,
           int смерть,
           GameProfile профиль,
           int особое
   ) {
   }
}
