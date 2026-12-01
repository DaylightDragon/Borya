package net.donila.friend.face;

import net.minecraft.world.entity.EntityType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;


import net.donila.friend.McFriendFabric;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
public final class Peepers {
   public static final EntityType<Peeper> PEEPER;
   public static final Item GAZE;
   private static final ResourceKey<CreativeModeTab> TOOLS;

   private Peepers() {
   }

   public static void register() {
      FabricDefaultAttributeRegistry.register(PEEPER, Peeper.createAttributes());
      ItemGroupEvents.modifyEntriesEvent(TOOLS).register((ItemGroupEvents.ModifyEntries)(entries) -> entries.accept(GAZE));
      FacePanel.start();
   }

   static {
      PEEPER = (EntityType)Registry.register(BuiltInRegistries.ENTITY_TYPE, McFriendFabric.id("lupoglazych"), EntityType.Builder.of(Peeper::new, MobCategory.CREATURE).sized(0.6F, 1.8F).build("lupoglazych"));
      GAZE = (Item)Registry.register(BuiltInRegistries.ITEM, McFriendFabric.id("gaze"), new EyeWand((new Item.Properties()).stacksTo(1)));
      TOOLS = ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("tools_and_utilities"));
   }
}
