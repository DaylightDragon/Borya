package net.donila.friend.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.core.registries.BuiltInRegistries;


import net.donila.friend.McFriendFabric;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
public class ModEntities {
   public static final EntityType<FriendEntity> FRIEND;
   public static final EntityType<WalkerEntity> WALKER;
   public static final EntityType<BoryaEntity> BORYA;

   public static void register() {
      FabricDefaultAttributeRegistry.register(FRIEND, FriendEntity.createAttributes());
      FabricDefaultAttributeRegistry.register(WALKER, WalkerEntity.createAttributes());
      FabricDefaultAttributeRegistry.register(BORYA, WalkerEntity.createAttributes());
   }

   static {
      FRIEND = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, McFriendFabric.id("friend"), EntityType.Builder.of(FriendEntity::new, MobCategory.CREATURE).sized(0.6F, 1.8F).build("friend"));
      WALKER = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, McFriendFabric.id("walker"), EntityType.Builder.of(WalkerEntity::new, MobCategory.CREATURE).sized(0.6F, 1.8F).build("walker"));
      BORYA = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, McFriendFabric.id("borya"), EntityType.Builder.of(BoryaEntity::new, MobCategory.CREATURE).sized(0.6F, 1.8F).clientTrackingRange(10).build("borya"));
   }
}
