package net.donila.friend.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResultHolder;


import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.donila.friend.entity.WalkerEntity;
public class Call extends Item {
   private static final double SEARCH = (double)1024.0F;
   private static final double ASIDE = (double)1.0F;

   public Call(Item.Properties properties) {
      super(properties);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack held = player.getItemInHand(hand);
      if (level.isClientSide) {
         return InteractionResultHolder.success(held);
      } else {
         List<WalkerEntity> walkers = level.getEntitiesOfClass(WalkerEntity.class, player.getBoundingBox().inflate((double)1024.0F));
         if (walkers.isEmpty()) {
            say(player, "Ходока поблизости нет — может, кусок мира не загружен");
            return InteractionResultHolder.fail(held);
         } else {
            Objects.requireNonNull(player);
            walkers.sort(Comparator.comparingDouble(player::distanceToSqr));
            WalkerEntity walker = (WalkerEntity)walkers.get(0);
            int away = (int)Math.round(Math.sqrt(player.distanceToSqr(walker)));
            if (player.isShiftKeyDown()) {
               this.bring(level, player, walker, away);
            } else {
               this.go(level, player, walker, away);
            }

            return InteractionResultHolder.success(held);
         }
      }
   }

   private void go(Level level, Player player, WalkerEntity walker, int away) {
      if (player instanceof ServerPlayer server) {
         if (level instanceof ServerLevel world) {
            double x = walker.getX() + (double)1.0F;
            double z = walker.getZ();
            server.teleportTo(world, x, walker.getY(), z, server.getYRot(), server.getXRot());
            this.puff(level, walker.blockPosition());
            this.puff(level, BlockPos.containing(x, walker.getY(), z));
            say(player, "Ты у Ходока (было " + away + " бл)");
            return;
         }
      }

   }

   private void bring(Level level, Player player, WalkerEntity walker, int away) {
      BlockPos where = player.blockPosition();
      walker.stop();
      walker.teleportTo((double)where.getX() + (double)0.5F, (double)where.getY(), (double)where.getZ() + (double)0.5F);
      this.puff(level, where);
      say(player, "Ходок здесь (был в " + away + " бл), приказ снят");
   }

   private void puff(Level level, BlockPos where) {
      level.playSound((Player)null, where, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6F, 1.4F);
   }

   private static void say(Player player, String text) {
      player.displayClientMessage(Component.literal("[зов] " + text), true);
   }
}
