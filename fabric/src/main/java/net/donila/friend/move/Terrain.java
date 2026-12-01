package net.donila.friend.move;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.ButtonBlock;


public final class Terrain {
   private static final double FULL = 0.99;
   private static final double SHALLOW = 0.4;
   private static final double SIDEWAYS = 0.05;
   public static final int FALLING_STACK = 32;
   public static final double SLIPPERY = 0.61;
   private static final int CLIMB_COLUMN = 64;
   private static final int RANK_PLATE = 0;
   private static final int RANK_LEVER = 1;
   private static final int RANK_BUTTON = 2;
   private static final int RANK_NONE = 3;

   private Terrain() {
   }

   public static boolean passable(BlockGetter level, BlockPos pos) {
      return passable(level, pos, level.getBlockState(pos));
   }

   public static boolean passable(BlockGetter level, BlockPos pos, BlockState state) {
      if (state.isAir()) {
         return true;
      } else if (state.is(BlockTags.CLIMBABLE)) {
         return true;
      } else if (!burning(level, pos) && !hurts(state)) {
         if (litCampfire(state)) {
            return false;
         } else if (state.is(Blocks.STONE_PRESSURE_PLATE) && tntBelow(level, pos)) {
            return false;
         } else if (!wet(level, pos) && !state.getFluidState().isEmpty()) {
            return false;
         } else if (openableDoor(state)) {
            return true;
         } else if (openableGate(state)) {
            return true;
         } else {
            return top(level, pos, state) < 0.99;
         }
      } else {
         return false;
      }
   }

   public static boolean fits(BlockGetter level, BlockPos feet, double height) {
      return fits(level, feet, height, level.getBlockState(feet));
   }

   public static boolean fits(BlockGetter level, BlockPos feet, double height, BlockState state) {
      return litCampfire(state) ? false : enters(level, feet, footHeight(level, feet, state) + height, state);
   }

   public static boolean litCampfire(BlockState state) {
      return state.getBlock() instanceof CampfireBlock && (Boolean)state.getValue(CampfireBlock.LIT);
   }

   public static boolean enters(BlockGetter level, BlockPos feet, double head) {
      return enters(level, feet, head, level.getBlockState(feet));
   }

   public static boolean enters(BlockGetter level, BlockPos feet, double head, BlockState feetState) {
      if (!passable(level, feet, feetState)) {
         return false;
      } else {
         for(int y = feet.getY() + 1; (double)y < head; ++y) {
            BlockPos cell = new BlockPos(feet.getX(), y, feet.getZ());
            BlockState state = level.getBlockState(cell);
            if (hurts(state) || burning(level, cell)) {
               return false;
            }

            if (!wet(level, cell) && !state.getFluidState().isEmpty()) {
               return false;
            }

            if (!openableDoor(state) && !state.is(BlockTags.CLIMBABLE) && bottom(level, cell, state) < head - (double)y) {
               return false;
            }
         }

         return true;
      }
   }

   public static double footHeight(BlockGetter level, BlockPos feet) {
      return footHeight(level, feet, level.getBlockState(feet));
   }

   public static double footHeight(BlockGetter level, BlockPos feet, BlockState state) {
      double inside = top(level, feet, state);
      if (inside > (double)0.0F && inside < 0.99) {
         return (double)feet.getY() + inside;
      } else {
         double under = top(level, feet.below());
         return under > (double)1.0F ? (double)feet.getY() + (under - (double)1.0F) : (double)feet.getY();
      }
   }

   public static boolean supported(BlockGetter level, BlockPos feet) {
      return supported(level, feet, level.getBlockState(feet));
   }

   public static boolean unknown(BlockState state) {
      return state.is(Blocks.BARRIER);
   }

   public static boolean supported(BlockGetter level, BlockPos feet, BlockState state) {
      if (holds(level, feet, state) && top(level, feet, state) < 0.99) {
         return !drowned(level, feet, state);
      } else {
         return holds(level, feet.below()) && top(level, feet.below()) >= 0.99;
      }
   }

   private static boolean drowned(BlockGetter level, BlockPos feet, BlockState state) {
      BlockPos above = feet.above();
      FluidState water = level.getFluidState(above);
      if (!water.is(FluidTags.WATER)) {
         return false;
      } else {
         return (double)1.0F + (double)water.getHeight(level, above) - top(level, feet, state) > 0.4;
      }
   }

   private static boolean holds(BlockGetter level, BlockPos pos) {
      return holds(level, pos, level.getBlockState(pos));
   }

   private static boolean holds(BlockGetter level, BlockPos pos, BlockState state) {
      if (unknown(state)) {
         return false;
      } else if (!state.isAir() && !hurts(state) && !burns(state)) {
         if (!wet(level, pos) && !state.getFluidState().isEmpty()) {
            return false;
         } else if (state.is(BlockTags.CLIMBABLE)) {
            return false;
         } else {
            return top(level, pos, state) > (double)0.0F;
         }
      } else {
         return false;
      }
   }

   public static boolean clearBand(BlockGetter level, BlockPos column, double low, double high) {
      for(int y = (int)Math.floor(low); y <= (int)Math.floor(high); ++y) {
         if (intrudes(level, new BlockPos(column.getX(), y, column.getZ()), low, high)) {
            return false;
         }
      }

      return true;
   }

   public static boolean intrudes(BlockGetter level, BlockPos cell, double low, double high) {
      BlockState state = level.getBlockState(cell);
      if (state.isAir()) {
         return false;
      } else if (!hurts(state) && !burning(level, cell)) {
         if (!wet(level, cell) && !state.getFluidState().isEmpty()) {
            return true;
         } else if (state.is(BlockTags.CLIMBABLE)) {
            return false;
         } else {
            return (double)cell.getY() + bottom(level, cell, state) < high && (double)cell.getY() + top(level, cell, state) > low;
         }
      } else {
         return true;
      }
   }

   public static BlockPos footing(BlockGetter level, BlockPos pos, double height) {
      for(int drop = 0; drop <= 2; ++drop) {
         BlockPos cell = pos.below(drop);
         if (standable(level, cell, height)) {
            return cell;
         }
      }

      return pos;
   }

   public static boolean standable(BlockGetter level, BlockPos feet, double height) {
      return standable(level, feet, height, level.getBlockState(feet));
   }

   public static boolean standable(BlockGetter level, BlockPos feet, double height, BlockState state) {
      if (climbable(state) && !hanging(level, feet)) {
         return fits(level, feet, height, state);
      } else if (wet(state)) {
         if (!wet(level, feet.above())) {
            return fits(level, feet, height, state);
         } else {
            return Moves.ВОДА_ЧИНИТЬ && подСтруёй(level, feet, state) && fits(level, feet, height, state);
         }
      } else {
         return fits(level, feet, height, state) && supported(level, feet, state);
      }
   }

   public static boolean подСтруёй(BlockGetter level, BlockPos feet, BlockState state) {
      FluidState тут = state.getFluidState();
      if (тут.is(FluidTags.WATER) && !тут.isSource()) {
         FluidState над = level.getFluidState(feet.above());
         if (над.is(FluidTags.WATER) && !над.isSource()) {
            BlockPos низ = feet.below();
            BlockState пол = level.getBlockState(низ);
            return !wet(пол) && holds(level, низ, пол) && top(level, низ, пол) >= 0.99;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean wet(BlockGetter level, BlockPos pos) {
      return level.getFluidState(pos).is(FluidTags.WATER);
   }

   public static boolean wet(BlockState state) {
      return state.getFluidState().is(FluidTags.WATER);
   }

   public static boolean flowing(BlockGetter level, BlockPos pos) {
      Vec3 flow = sweep(level, pos);
      return flow.x * flow.x + flow.z * flow.z > 0.0025000000000000005;
   }

   public static Vec3 sweep(BlockGetter level, BlockPos pos) {
      FluidState fluid = level.getFluidState(pos);
      if (fluid.is(FluidTags.WATER) && !fluid.isSource()) {
         Vec3 flow = fluid.getFlow(level, pos);
         return new Vec3(flow.x, (double)0.0F, flow.z);
      } else {
         return Vec3.ZERO;
      }
   }

   public static boolean burning(BlockGetter level, BlockPos pos) {
      return level.getFluidState(pos).is(FluidTags.LAVA);
   }

   public static boolean surface(BlockGetter level, BlockPos pos) {
      return wet(level, pos) && !wet(level, pos.above());
   }

   public static boolean pocket(BlockGetter level, BlockPos feet) {
      if (!(level.getBlockState(feet).getBlock() instanceof DoorBlock)) {
         return false;
      } else if (wet(level, feet.above(2))) {
         return true;
      } else {
         int around = 0;

         for(Direction side : Direction.Plane.HORIZONTAL) {
            if (wet(level, feet.relative(side))) {
               ++around;
            }
         }

         return around >= 3;
      }
   }

   public static boolean natural(BlockState state) {
      return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.BASE_STONE_NETHER) || state.is(BlockTags.LEAVES) || state.is(BlockTags.SNOW) || state.is(Blocks.GRAVEL) || state.is(Blocks.CLAY);
   }

   public static boolean leaky(BlockGetter level, BlockPos pos, BlockState state) {
      if (!state.is(Blocks.ICE) && !(state.getBlock() instanceof InfestedBlock)) {
         if (sides(level, pos)) {
            return true;
         } else {
            BlockPos up = pos.above();

            for(int i = 0; i < 32 && level.getBlockState(up).getBlock() instanceof FallingBlock; ++i) {
               if (sides(level, up)) {
                  return true;
               }

               up = up.above();
            }

            if (!(level.getBlockState(up).getBlock() instanceof DoorBlock)) {
               return leaks(level, up, true);
            } else {
               BlockPos top = up.above();
               return sides(level, up) || sides(level, top) || leaks(level, top.above(), true);
            }
         }
      } else {
         return true;
      }
   }

   private static boolean sides(BlockGetter level, BlockPos pos) {
      return leaks(level, pos.east(), false) || leaks(level, pos.west(), false) || leaks(level, pos.south(), false) || leaks(level, pos.north(), false);
   }

   private static boolean leaks(BlockGetter level, BlockPos pos, boolean above) {
      BlockState state = level.getBlockState(pos);
      if (!above && state.getBlock() instanceof FallingBlock && FallingBlock.isFree(level.getBlockState(pos.below()))) {
         return true;
      } else {
         FluidState fluid = state.getFluidState();
         if (fluid.isEmpty()) {
            return false;
         } else {
            return !above && !fluid.isSource() ? level.getFluidState(pos.below()).isEmpty() : true;
         }
      }
   }

   public static boolean climbable(BlockGetter level, BlockPos pos) {
      return climbable(level.getBlockState(pos));
   }

   public static boolean slippery(BlockGetter level, BlockPos feet) {
      return (double)level.getBlockState(feet.below()).getBlock().getFriction() > 0.61;
   }

   public static boolean climbable(BlockState state) {
      return state.is(BlockTags.CLIMBABLE);
   }

   public static boolean climbTop(BlockGetter level, BlockPos pos) {
      return climbSafe(level, pos) && !climbable(level, pos.above());
   }

   public static boolean climbFoot(BlockGetter level, BlockPos pos) {
      return climbSafe(level, pos) && !climbable(level, pos.below());
   }

   public static boolean climbSafe(BlockGetter level, BlockPos pos) {
      return climbable(level, pos) && !hanging(level, pos);
   }

   public static boolean hanging(BlockGetter level, BlockPos pos) {
      BlockPos foot = pos;

      for(int i = 0; i < 64 && climbable(level, foot.below()); ++i) {
         foot = foot.below();
      }

      for(int depth = 0; depth <= 3; ++depth) {
         BlockPos feet = foot.below(depth);
         BlockState state = level.getBlockState(feet);
         if (wet(state) || supported(level, feet, state)) {
            return false;
         }
      }

      return true;
   }

   public static BlockPos support(BlockGetter level, BlockPos feet) {
      return holds(level, feet) ? feet : feet.below();
   }

   public static double edgeHeight(BlockGetter level, BlockPos pos, Direction from) {
      BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         return (double)0.0F;
      } else {
         VoxelShape shape = state.getCollisionShape(level, pos);
         if (shape.isEmpty()) {
            return (double)0.0F;
         } else {
            double highest = (double)0.0F;
            boolean reaches = false;

            for(AABB box : shape.toAabbs()) {
               if (touches(box, from)) {
                  reaches = true;
                  highest = Math.max(highest, box.maxY);
               }
            }

            return reaches ? highest : shape.max(Direction.Axis.Y);
         }
      }
   }

   public static double supportReach(BlockGetter level, BlockPos pos, double ux, double uz, double top) {
      BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         return (double)0.0F;
      } else {
         VoxelShape shape = state.getCollisionShape(level, pos);
         if (shape.isEmpty()) {
            return (double)0.0F;
         } else {
            double furthest = (double)0.0F;

            for(AABB box : shape.toAabbs()) {
               if (!(box.maxY < top - 1.0E-4)) {
                  double x = (ux > (double)0.0F ? box.maxX : box.minX) - (double)0.5F;
                  double z = (uz > (double)0.0F ? box.maxZ : box.minZ) - (double)0.5F;
                  furthest = Math.max(furthest, x * ux + z * uz);
               }
            }

            return furthest;
         }
      }
   }

   public static double footingReach(BlockGetter level, BlockPos feet, double ux, double uz) {
      BlockPos stands = support(level, feet);
      double top = footHeight(level, feet) - (double)stands.getY();
      return supportReach(level, stands, ux, uz, top);
   }

   public static double supportReach(BlockGetter level, BlockPos pos, double ux, double uz) {
      BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         return (double)0.0F;
      } else {
         VoxelShape shape = state.getCollisionShape(level, pos);
         return shape.isEmpty() ? (double)0.0F : supportReach(level, pos, ux, uz, shape.max(Direction.Axis.Y));
      }
   }

   private static boolean touches(AABB box, Direction side) {
      double edge = 1.0E-4;
      boolean var10000;
      switch (side) {
         case NORTH -> var10000 = box.minZ <= edge;
         case SOUTH -> var10000 = box.maxZ >= (double)1.0F - edge;
         case WEST -> var10000 = box.minX <= edge;
         case EAST -> var10000 = box.maxX >= (double)1.0F - edge;
         default -> var10000 = true;
      }

      return var10000;
   }

   static double top(BlockGetter level, BlockPos pos) {
      return top(level, pos, level.getBlockState(pos));
   }

   private static double top(BlockGetter level, BlockPos pos, BlockState state) {
      if (state.isAir()) {
         return (double)0.0F;
      } else {
         VoxelShape shape = state.getCollisionShape(level, pos);
         return shape.isEmpty() ? (double)0.0F : shape.max(Direction.Axis.Y);
      }
   }

   private static double bottom(BlockGetter level, BlockPos pos, BlockState state) {
      if (state.isAir()) {
         return Double.MAX_VALUE;
      } else {
         VoxelShape shape = state.getCollisionShape(level, pos);
         return shape.isEmpty() ? Double.MAX_VALUE : shape.min(Direction.Axis.Y);
      }
   }

   public static boolean openableDoor(BlockState state) {
      return state.getBlock() instanceof DoorBlock && DoorBlock.isWoodenDoor(state);
   }

   public static boolean door(BlockGetter level, BlockPos pos) {
      return level.getBlockState(pos).getBlock() instanceof DoorBlock;
   }

   public static boolean openableGate(BlockState state) {
      return state.getBlock() instanceof FenceGateBlock;
   }

   public static boolean shutGate(BlockGetter level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      return openableGate(state) && !(Boolean)state.getValue(FenceGateBlock.OPEN);
   }

   public static BlockPos mechPos(BlockGetter level, BlockPos door, BlockPos from) {
      if (!door(level, door)) {
         return null;
      } else {
         BlockPos found = null;
         int best = 3;

         for(int dy = 0; dy <= 1; ++dy) {
            for(int dx = -1; dx <= 1; ++dx) {
               for(int dz = -1; dz <= 1; ++dz) {
                  if (dx != 0 || dz != 0) {
                     BlockPos cell = door.offset(dx, dy, dz);
                     if (onSide(cell, from)) {
                        int rank = rank(level.getBlockState(cell));
                        if ((rank != 0 || cell.equals(from)) && rank < best) {
                           best = rank;
                           found = cell;
                        }
                     }
                  }
               }
            }
         }

         return found;
      }
   }

   private static int rank(BlockState state) {
      if (state.getBlock() instanceof BasePressurePlateBlock) {
         return 0;
      } else if (state.getBlock() instanceof LeverBlock) {
         return 1;
      } else {
         return state.getBlock() instanceof ButtonBlock ? 2 : 3;
      }
   }

   public static boolean tntBelow(BlockGetter level, BlockPos plate) {
      for(int dy = 1; dy <= 3; ++dy) {
         for(int dx = -1; dx <= 1; ++dx) {
            for(int dz = -1; dz <= 1; ++dz) {
               if (level.getBlockState(plate.offset(dx, -dy, dz)).is(Blocks.TNT)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static boolean plate(BlockState state) {
      return state.getBlock() instanceof BasePressurePlateBlock;
   }

   private static boolean onSide(BlockPos mech, BlockPos from) {
      int dy = mech.getY() - from.getY();
      return Math.abs(mech.getX() - from.getX()) <= 1 && Math.abs(mech.getZ() - from.getZ()) <= 1 && dy >= 0 && dy <= 1;
   }

   public static boolean mechNear(BlockGetter level, BlockPos door) {
      if (!door(level, door)) {
         return false;
      } else {
         for(int dy = 0; dy <= 1; ++dy) {
            for(int dx = -1; dx <= 1; ++dx) {
               for(int dz = -1; dz <= 1; ++dz) {
                  if ((dx != 0 || dz != 0) && mechanism(level.getBlockState(door.offset(dx, dy, dz)))) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public static boolean mechanism(BlockState state) {
      return state.getBlock() instanceof BasePressurePlateBlock || state.getBlock() instanceof ButtonBlock || state.getBlock() instanceof LeverBlock;
   }

   public static BlockPos doorTwin(BlockGetter level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (!(state.getBlock() instanceof DoorBlock)) {
         return null;
      } else {
         return state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
      }
   }

   public static boolean shut(BlockState state) {
      return state.getBlock() instanceof DoorBlock && !(Boolean)state.getValue(DoorBlock.OPEN);
   }

   public static boolean doorBars(BlockGetter level, BlockPos cell, Direction side, boolean entering, double width) {
      BlockState state = level.getBlockState(cell);
      if (!(state.getBlock() instanceof DoorBlock)) {
         return false;
      } else {
         VoxelShape shape = state.getCollisionShape(level, cell);
         if (shape.isEmpty()) {
            return false;
         } else {
            double half = width / (double)2.0F;
            Direction.Axis aside = side.getClockWise().getAxis();
            if (!(shape.max(aside) <= (double)0.5F - half) && !(shape.min(aside) >= (double)0.5F + half)) {
               Direction.Axis along = side.getAxis();
               boolean forward = side.getAxisDirection() == Direction.AxisDirection.POSITIVE;
               boolean low = entering == forward;
               double from = low ? (double)0.0F : (double)0.5F - half;
               double to = low ? (double)0.5F + half : (double)1.0F;
               return shape.max(along) > from && shape.min(along) < to;
            } else {
               return false;
            }
         }
      }
   }

   public static boolean narrow(BlockGetter level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         return false;
      } else {
         VoxelShape shape = state.getCollisionShape(level, pos);
         if (shape.isEmpty()) {
            return false;
         } else {
            double wide = shape.max(Direction.Axis.X) - shape.min(Direction.Axis.X);
            double deep = shape.max(Direction.Axis.Z) - shape.min(Direction.Axis.Z);
            return Math.min(wide, deep) < (double)0.5F;
         }
      }
   }

   public static boolean uneven(BlockGetter level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         return false;
      } else {
         VoxelShape shape = state.getCollisionShape(level, pos);
         if (shape.isEmpty()) {
            return false;
         } else {
            double high = shape.max(Direction.Axis.Y);

            for(AABB part : shape.toAabbs()) {
               if (part.maxY < high - 1.0E-6) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   private static boolean hurts(BlockState state) {
      return state.is(Blocks.COBWEB) || state.is(Blocks.BIG_DRIPLEAF) || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE) || state.is(Blocks.END_PORTAL) || state.is(Blocks.NETHER_PORTAL) || state.is(Blocks.BUBBLE_COLUMN) || state.is(Blocks.POINTED_DRIPSTONE);
   }

   public static boolean ранит(BlockGetter level, BlockPos cell) {
      BlockState state = level.getBlockState(cell);
      return !state.isAir() && (hurts(state) || burning(level, cell));
   }

   private static boolean burns(BlockState state) {
      return state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE) || state.is(Blocks.CACTUS) || state.is(Blocks.HONEY_BLOCK);
   }
}
