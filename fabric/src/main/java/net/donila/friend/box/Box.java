package net.donila.friend.box;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.Container;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;


import java.util.function.Predicate;
public final class Box {
   private Box() {
   }

   public static Container at(Level level, BlockPos where) {
      if (trapped(level, where)) {
         return null;
      } else {
         BlockState state = level.getBlockState(where);
         Block var4 = state.getBlock();
         if (var4 instanceof ChestBlock) {
            ChestBlock chest = (ChestBlock)var4;
            return ChestBlock.getContainer(chest, state, level, where, true);
         } else {
            BlockEntity var6 = level.getBlockEntity(where);
            Container var10000;
            if (var6 instanceof Container) {
               Container box = (Container)var6;
               var10000 = box;
            } else {
               var10000 = null;
            }

            return var10000;
         }
      }
   }

   public static boolean trapped(Level level, BlockPos where) {
      return level.getBlockState(where).getBlock() instanceof TrappedChestBlock;
   }

   public static boolean visible(Level level, Vec3 eyes, BlockPos where) {
      BlockHitResult hit = level.clip(new ClipContext(eyes, Vec3.atCenterOf(where), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
      return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(where);
   }

   public static int moveOne(Container from, Container into, Predicate<ItemStack> fits) {
      if (from != null && into != null) {
         for(int slot = 0; slot < from.getContainerSize(); ++slot) {
            ItemStack stack = from.getItem(slot);
            if (!stack.isEmpty() && fits.test(stack)) {
               int was = stack.getCount();
               int left = fit(into, stack.copyWithCount(was));
               int went = was - left;
               if (went != 0) {
                  stack.shrink(went);
                  from.setItem(slot, stack.isEmpty() ? ItemStack.EMPTY : stack);
                  from.setChanged();
                  into.setChanged();
                  return went;
               }
            }
         }

         return 0;
      } else {
         return 0;
      }
   }

   public static void open(Level level, BlockPos where) {
      lid(level, where, true);
   }

   public static void close(Level level, BlockPos where) {
      lid(level, where, false);
   }

   private static void lid(Level level, BlockPos where, boolean open) {
      BlockState state = level.getBlockState(where);
      if (state.getBlock() instanceof ChestBlock) {
         level.blockEvent(where, state.getBlock(), 1, open ? 1 : 0);
         Direction other = ChestBlock.getConnectedDirection(state);
         if (state.getValue(BlockStateProperties.CHEST_TYPE) != ChestType.SINGLE) {
            BlockPos half = where.relative(other);
            level.blockEvent(half, level.getBlockState(half).getBlock(), 1, open ? 1 : 0);
         }

         sound(level, where, open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE);
      } else {
         if (state.getBlock() instanceof BarrelBlock) {
            sound(level, where, open ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE);
         }

      }
   }

   private static void sound(Level level, BlockPos where, SoundEvent what) {
      level.playSound((Player)null, (double)where.getX() + (double)0.5F, (double)where.getY() + (double)0.5F, (double)where.getZ() + (double)0.5F, what, SoundSource.BLOCKS, 0.5F, level.getRandom().nextFloat() * 0.1F + 0.9F);
   }

   public static int count(Container box, Predicate<ItemStack> fits) {
      if (box == null) {
         return 0;
      } else {
         int total = 0;

         for(int slot = 0; slot < box.getContainerSize(); ++slot) {
            ItemStack stack = box.getItem(slot);
            if (!stack.isEmpty() && fits.test(stack)) {
               total += stack.getCount();
            }
         }

         return total;
      }
   }

   public static boolean has(Container box, Predicate<ItemStack> fits) {
      if (box == null) {
         return false;
      } else {
         for(int slot = 0; slot < box.getContainerSize(); ++slot) {
            ItemStack stack = box.getItem(slot);
            if (!stack.isEmpty() && fits.test(stack)) {
               return true;
            }
         }

         return false;
      }
   }

   public static int move(Container from, Container into, Predicate<ItemStack> fits, int howMany) {
      if (from != null && into != null && howMany > 0) {
         int moved = 0;

         for(int slot = 0; slot < from.getContainerSize() && moved < howMany; ++slot) {
            ItemStack stack = from.getItem(slot);
            if (!stack.isEmpty() && fits.test(stack)) {
               int want = Math.min(stack.getCount(), howMany - moved);
               ItemStack part = stack.copyWithCount(want);
               int left = fit(into, part);
               int went = want - left;
               if (went == 0) {
                  break;
               }

               stack.shrink(went);
               if (stack.isEmpty()) {
                  from.setItem(slot, ItemStack.EMPTY);
               } else {
                  from.setItem(slot, stack);
               }

               moved += went;
            }
         }

         if (moved > 0) {
            from.setChanged();
            into.setChanged();
         }

         return moved;
      } else {
         return 0;
      }
   }

   private static int fit(Container into, ItemStack stack) {
      int left = stack.getCount();

      for(int slot = 0; slot < into.getContainerSize() && left > 0; ++slot) {
         ItemStack there = into.getItem(slot);
         if (!there.isEmpty() && ItemStack.isSameItemSameComponents(there, stack)) {
            int room = Math.min(there.getMaxStackSize(), into.getMaxStackSize()) - there.getCount();
            if (room > 0) {
               int put = Math.min(room, left);
               there.grow(put);
               into.setItem(slot, there);
               left -= put;
            }
         }
      }

      for(int slot = 0; slot < into.getContainerSize() && left > 0; ++slot) {
         if (into.getItem(slot).isEmpty()) {
            ItemStack part = stack.copyWithCount(1);
            if (into.canPlaceItem(slot, part)) {
               int put = Math.min(Math.min(stack.getMaxStackSize(), into.getMaxStackSize()), left);
               into.setItem(slot, stack.copyWithCount(put));
               left -= put;
            }
         }
      }

      return left;
   }
}
