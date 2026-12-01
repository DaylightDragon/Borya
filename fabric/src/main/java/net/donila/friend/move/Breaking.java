package net.donila.friend.move;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;


import net.donila.friend.item.Чары;
public final class Breaking {
   private static final double WITH_TOOL = (double)30.0F;
   private static final double WITHOUT_TOOL = (double)100.0F;

   private Breaking() {
   }

   public static double ticks(BlockGetter level, BlockPos pos, BlockState state, ItemStack tool) {
      return ticks(level, pos, state, tool, (double)0.0F, (double)1.0F, true);
   }

   public static double ticks(BlockGetter level, BlockPos pos, BlockState state, LivingEntity holder) {
      return ticks(level, pos, state, holder.getMainHandItem(), mining(holder), haste(holder), holder.onGround());
   }

   public static double ticksКакНаЗемле(BlockGetter level, BlockPos pos, BlockState state, LivingEntity holder) {
      return ticks(level, pos, state, holder.getMainHandItem(), mining(holder), haste(holder), true);
   }

   public static double mining(LivingEntity holder) {
      return value(holder, Attributes.MINING_EFFICIENCY, (double)0.0F);
   }

   public static double haste(LivingEntity holder) {
      return value(holder, Attributes.BLOCK_BREAK_SPEED, (double)1.0F);
   }

   private static double value(LivingEntity holder, Holder<Attribute> what, double fallback) {
      AttributeInstance instance = holder.getAttribute(what);
      return instance == null ? fallback : instance.getValue();
   }

   public static double ticks(BlockGetter level, BlockPos pos, BlockState state, ItemStack tool, double efficiency, double haste, boolean onGround) {
      if (state.isAir()) {
         return (double)0.0F;
      } else if (state.getBlock() instanceof LiquidBlock) {
         return (double)1000000.0F;
      } else {
         double hardness = (double)state.getDestroySpeed(level, pos);
         if (hardness < (double)0.0F) {
            return (double)1000000.0F;
         } else if (hardness == (double)0.0F) {
            return (double)0.0F;
         } else {
            double per = perHardness(state, tool, efficiency, haste, onGround);
            return per >= (double)1000000.0F ? (double)1000000.0F : hardness * per;
         }
      }
   }

   public static double perHardness(BlockState state, ItemStack tool, double efficiency, double haste, boolean onGround) {
      double speed = tool.isEmpty() ? (double)1.0F : (double)tool.getDestroySpeed(state);
      if (speed > (double)1.0F) {
         speed += Чары.эффективность(tool);
      }

      speed *= haste;
      if (!onGround) {
         speed /= (double)5.0F;
      }

      return speed <= (double)0.0F ? (double)1000000.0F : divisor(state, tool) / speed;
   }

   private static double divisor(BlockState state, ItemStack tool) {
      if (!state.requiresCorrectToolForDrops()) {
         return (double)30.0F;
      } else {
         return !tool.isEmpty() && tool.isCorrectToolForDrops(state) ? (double)30.0F : (double)100.0F;
      }
   }

   public static boolean сДобычей(BlockState state, ItemStack tool) {
      return !state.requiresCorrectToolForDrops() || !tool.isEmpty() && tool.isCorrectToolForDrops(state);
   }

   public static boolean лучшеДляДобычи(boolean сДобычейНовой, double ценаНовой, boolean сДобычейВыбранной, double цена) {
      return сДобычейНовой != сДобычейВыбранной ? сДобычейНовой : ценаНовой < цена;
   }

   public static boolean breakable(BlockGetter level, BlockPos pos, BlockState state) {
      return !state.isAir() && !(state.getBlock() instanceof LiquidBlock) && (double)state.getDestroySpeed(level, pos) >= (double)0.0F;
   }
}
