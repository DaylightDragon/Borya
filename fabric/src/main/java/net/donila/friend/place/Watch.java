package net.donila.friend.place;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.Container;


import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriendFabric;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
public final class Watch {
   private static final List<Pending> waiting = new ArrayList();

   private Watch() {
   }

   public static void register() {
      UseBlockCallback.EVENT.register((UseBlockCallback)(player, level, hand, hit) -> {
         if (!level.isClientSide && level instanceof ServerLevel server) {
            ItemStack held = player.getItemInHand(hand);
            Item patt0$temp = held.getItem();
            if (patt0$temp instanceof BlockItem item) {
               if (item.getBlock() instanceof EntityBlock) {
                  watch(server, hit.getBlockPos(), player);
                  watch(server, hit.getBlockPos().relative(hit.getDirection()), player);
                  return InteractionResult.PASS;
               }
            }

            return InteractionResult.PASS;
         } else {
            return InteractionResult.PASS;
         }
      });
      ServerTickEvents.END_SERVER_TICK.register((ServerTickEvents.EndTick)(server) -> look());
   }

   private static void watch(ServerLevel level, BlockPos where, Player who) {
      if (box(level, where) == null) {
         waiting.add(new Pending(level, where.immutable(), who));
      }
   }

   private static void look() {
      if (!waiting.isEmpty()) {
         for(Pending one : waiting) {
            if (box(one.level(), one.where()) != null) {
               Book.of(one.level()).own(one.where(), Book.Whose.OWN);
               McFriendFabric.LOGGER.info("Места: {} поставил ящик в {} — теперь он хозяйский", one.who().getName().getString(), one.where().toShortString());
            }
         }

         waiting.clear();
      }
   }

   private static Container box(ServerLevel level, BlockPos where) {
      BlockEntity var3 = level.getBlockEntity(where);
      Container var10000;
      if (var3 instanceof Container container) {
         var10000 = container;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   private static record Pending(ServerLevel level, BlockPos where, Player who) {
   }
}
