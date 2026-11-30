package net.donila.friend.fabric.entity;

import net.donila.friend.McFriend;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.class_1299;
import net.minecraft.class_1311;
import net.minecraft.class_2378;
import net.minecraft.class_7923;
import net.minecraft.class_1299.class_1300;

public class ModEntities {
   public static final class_1299<FriendEntity> FRIEND;
   public static final class_1299<WalkerEntity> WALKER;
   public static final class_1299<BoryaEntity> BORYA;

   public static void register() {
      FabricDefaultAttributeRegistry.register(FRIEND, FriendEntity.createAttributes());
      FabricDefaultAttributeRegistry.register(WALKER, WalkerEntity.createAttributes());
      FabricDefaultAttributeRegistry.register(BORYA, WalkerEntity.createAttributes());
   }

   static {
      FRIEND = (class_1299)class_2378.method_10230(class_7923.field_41177, McFriend.id("friend"), class_1300.method_5903(FriendEntity::new, class_1311.field_6294).method_17687(0.6F, 1.8F).method_5905("friend"));
      WALKER = (class_1299)class_2378.method_10230(class_7923.field_41177, McFriend.id("walker"), class_1300.method_5903(WalkerEntity::new, class_1311.field_6294).method_17687(0.6F, 1.8F).method_5905("walker"));
      BORYA = (class_1299)class_2378.method_10230(class_7923.field_41177, McFriend.id("borya"), class_1300.method_5903(BoryaEntity::new, class_1311.field_6294).method_17687(0.6F, 1.8F).method_27299(10).method_5905("borya"));
   }
}
