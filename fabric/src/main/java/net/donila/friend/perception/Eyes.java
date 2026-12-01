package net.donila.friend.perception;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;


import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.FriendEntity;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
public final class Eyes {
   private static final int RADIUS = 6;
   private static final double FIELD_OF_VIEW = (double)0.5F;
   private static final int MIN_LIGHT = 5;

   private Eyes() {
   }

   public static boolean isOre(BlockState state) {
      return state.is(ConventionalBlockTags.ORES);
   }

   public static Vec3 gaze(FriendEntity friend) {
      return friend.calculateViewVector(friend.getXRot(), friend.getYHeadRot());
   }

   public static List<Sighting> look(FriendEntity friend) {
      List<Sighting> seen = new ArrayList();

      for(Sighting sighting : inspect(friend)) {
         if (sighting.verdict() == Verdict.SEEN) {
            seen.add(sighting);
         }
      }

      return seen;
   }

   public static List<Sighting> inspect(FriendEntity friend) {
      Level level = friend.level();
      BlockPos center = friend.blockPosition();
      Vec3 eye = friend.getEyePosition();
      Vec3 look = gaze(friend);
      List<Sighting> result = new ArrayList();

      for(BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -6, -6), center.offset(6, 6, 6))) {
         BlockState state = level.getBlockState(pos);
         if (isOre(state)) {
            BlockPos here = pos.immutable();
            Block block = state.getBlock();
            Vec3 target = Vec3.atCenterOf(here);
            double distance = eye.distanceTo(target);
            BlockPos air = exposedFace(level, here);
            if (air == null) {
               result.add(new Sighting(here, block, Verdict.BURIED, distance));
            } else {
               Vec3 toTarget = target.subtract(eye).normalize();
               if (look.dot(toTarget) < (double)0.5F) {
                  result.add(new Sighting(here, block, Verdict.OUT_OF_VIEW, distance));
               } else {
                  BlockHitResult hit = level.clip(new ClipContext(eye, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, friend));
                  if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(here)) {
                     if (level.getMaxLocalRawBrightness(air) < 5) {
                        result.add(new Sighting(here, block, Verdict.TOO_DARK, distance));
                     } else {
                        result.add(new Sighting(here, block, Verdict.SEEN, distance));
                     }
                  } else {
                     result.add(new Sighting(here, block, Verdict.BLOCKED, distance));
                  }
               }
            }
         }
      }

      return result;
   }

   private static BlockPos exposedFace(Level level, BlockPos pos) {
      for(Direction dir : Direction.values()) {
         BlockPos side = pos.relative(dir);
         if (level.getBlockState(side).isAir()) {
            return side.immutable();
         }
      }

      return null;
   }

   public static enum Verdict {
      SEEN,
      BURIED,
      OUT_OF_VIEW,
      BLOCKED,
      TOO_DARK;

      // $FF: synthetic method
      private static Verdict[] $values() {
         return new Verdict[]{SEEN, BURIED, OUT_OF_VIEW, BLOCKED, TOO_DARK};
      }
   }

   public static record Sighting(BlockPos pos, Block block, Verdict verdict, double distance) {
   }
}
