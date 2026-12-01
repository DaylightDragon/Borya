package net.donila.friend.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResultHolder;


import net.donila.friend.McFriendFabric;
import net.donila.friend.debug.TraceMode;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
public class Recorder extends Item {
   private static boolean writing;

   public Recorder(Item.Properties properties) {
      super(properties);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack held = player.getItemInHand(hand);
      if (!level.isClientSide) {
         toggle(player);
      }

      return InteractionResultHolder.success(held);
   }

   public InteractionResult useOn(UseOnContext context) {
      Player player = context.getPlayer();
      if (!context.getLevel().isClientSide && player != null) {
         toggle(player);
      }

      return InteractionResult.SUCCESS;
   }

   private static void toggle(Player player) {
      writing = !writing;
      String line = writing ? "самописец: пишу каждый тик — иди и прыгай" : "самописец: остановлен, итог в логе";
      McFriendFabric.LOGGER.info(line);
      player.displayClientMessage(Component.literal(line), true);
      if (player instanceof ServerPlayer server) {
         ServerPlayNetworking.send(server, new TraceMode(writing));
      }

   }
}
