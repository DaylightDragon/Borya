package net.donila.friend.move;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.core.BlockPos;
import net.minecraft.Util;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerChunkCache;


import java.util.concurrent.CompletableFuture;
public final class Surface {
   public static final int NEAR = 48;
   private static final int FAR = 512;
   private static final int FAR_STEP = 16;
   static final int НЕБО_РЯДОМ = 6;

   private Surface() {
   }

   public static Exit find(ServerLevel level, BlockPos from) {
      Exit near = near(level, from);
      return near != null ? near : fromMap(level, from);
   }

   public static Exit near(ServerLevel level, BlockPos from) {
      Exit небо = небоРядом(level, from);
      if (небо != null) {
         return небо;
      } else if (open(level, from.getX(), from.getZ(), from.getY())) {
         return new Exit(top(level, from.getX(), from.getZ()), "свой столб");
      } else {
         for(int d = 1; d <= 48; ++d) {
            for(int dx = -d; dx <= d; ++dx) {
               for(int dz = -d; dz <= d; ++dz) {
                  if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                     int x = from.getX() + dx;
                     int z = from.getZ() + dz;
                     if (level.getChunkSource().hasChunk(x >> 4, z >> 4) && open(level, x, z, from.getY())) {
                        return new Exit(top(level, x, z), "сухой столб в " + d + " бл");
                     }
                  }
               }
            }
         }

         return null;
      }
   }

   private static Exit небоРядом(ServerLevel level, BlockPos from) {
      for(int d = 1; d <= 6; ++d) {
         for(int dx = -d; dx <= d; ++dx) {
            for(int dz = -d; dz <= d; ++dz) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                  int x = from.getX() + dx;
                  int z = from.getZ() + dz;
                  if (level.getChunkSource().hasChunk(x >> 4, z >> 4)) {
                     for(int dy : new int[]{0, 1, -1}) {
                        BlockPos ноги = new BlockPos(x, from.getY() + dy, z);
                        if (outside(level, ноги) && Terrain.standable(level, ноги, 1.9)) {
                           return new Exit(ноги, "небо рядом в " + d + " бл");
                        }
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public static CompletableFuture<Exit> farLater(ServerLevel level, BlockPos from) {
      BlockPos at = from.immutable();
      return CompletableFuture.supplyAsync(() -> fromMap(level, at), Util.backgroundExecutor());
   }

   public static boolean outside(ServerLevel level, BlockPos feet) {
      if (level.getFluidState(feet).isEmpty() && feet.getY() >= level.getSeaLevel() - 1) {
         return feet.getY() >= level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ());
      } else {
         return false;
      }
   }

   private static BlockPos top(ServerLevel level, int x, int z) {
      return new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
   }

   private static boolean open(ServerLevel level, int x, int z, int feetY) {
      int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
      if (!level.getFluidState(new BlockPos(x, top - 1, z)).isEmpty()) {
         return false;
      } else {
         for(int y = feetY + 1; y < top; ++y) {
            BlockPos cell = new BlockPos(x, y, z);
            if (!level.getFluidState(cell).isEmpty()) {
               return false;
            }

            for(Direction side : Direction.Plane.HORIZONTAL) {
               FluidState fluid = level.getFluidState(cell.relative(side));
               if (!fluid.isEmpty() && fluid.isSource()) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   private static Exit fromMap(ServerLevel level, BlockPos from) {
      ServerChunkCache source = level.getChunkSource();
      ChunkGenerator generator = source.getGenerator();
      RandomState random = source.randomState();
      int sea = level.getSeaLevel();

      for(int d = 64; d <= 512; d += 16) {
         BlockPos best = null;
         double bestGap = Double.MAX_VALUE;

         for(int dx = -d; dx <= d; dx += 16) {
            for(int dz = -d; dz <= d; dz += 16) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                  int x = from.getX() + dx;
                  int z = from.getZ() + dz;
                  int ground = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
                  if (ground > sea) {
                     double gap = (double)dx * (double)dx + (double)dz * (double)dz;
                     if (gap < bestGap) {
                        bestGap = gap;
                        best = new BlockPos(x, ground, z);
                     }
                  }
               }
            }
         }

         if (best != null) {
            return new Exit(best, "суша по карте мира в " + d + " бл");
         }
      }

      return null;
   }

   public static record Exit(BlockPos feet, String how) {
   }
}
