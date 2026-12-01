package net.donila.friend.move;

import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public final class Flood implements Hazard {
   public static final int CLEAR = 3;
   public static final int COLD = 4;
   private static final int RADIUS = 8;
   private static final int AHEAD_TICKS = 40;
   public static final Flood NONE = new Flood(Map.of());
   private static final double[] TOLL = new double[]{(double)10.0F, (double)5.0F, (double)2.0F};
   private final Map<Long, Byte> levels;

   private Flood(Map<Long, Byte> levels) {
      this.levels = levels;
   }

   public boolean flowing() {
      return !this.levels.isEmpty();
   }

   public static Hazard wet(final BlockGetter level) {
      return new Hazard() {
         public int body(BlockPos feet) {
            return !Terrain.wet(level, feet) && !Terrain.wet(level, feet.above()) ? 4 : 0;
         }

         public double toll(BlockPos feet, double walkCost) {
            return (double)0.0F;
         }
      };
   }

   public int body(BlockPos feet) {
      return Math.min(this.at(feet), this.at(feet.above()));
   }

   public double toll(BlockPos feet, double walkCost) {
      int level = this.body(feet);
      return level >= 3 ? (double)0.0F : TOLL[level] * walkCost;
   }

   private int at(BlockPos pos) {
      Byte level = (Byte)this.levels.get(pos.asLong());
      return level == null ? 4 : level;
   }

   public static Flood around(ServerLevel level, BlockPos centre) {
      List<BlockPos> flowing = new ArrayList();
      BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();
      int fromX = centre.getX() - 8 >> 4;
      int toX = centre.getX() + 8 >> 4;
      int fromY = centre.getY() - 8 >> 4;
      int toY = centre.getY() + 8 >> 4;
      int fromZ = centre.getZ() - 8 >> 4;
      int toZ = centre.getZ() + 8 >> 4;

      for(int sx = fromX; sx <= toX; ++sx) {
         for(int sz = fromZ; sz <= toZ; ++sz) {
            ChunkAccess chunk = level.getChunkSource().getChunk(sx, sz, false);
            if (chunk instanceof LevelChunk full) {
               for(int sy = fromY; sy <= toY; ++sy) {
                  int index = full.getSectionIndexFromSectionY(sy);
                  if (index >= 0 && index < full.getSections().length) {
                     LevelChunkSection section = full.getSections()[index];
                     if (section != null && !section.hasOnlyAir() && section.maybeHas((state) -> state.getFluidState().is(FluidTags.WATER))) {
                        int baseX = SectionPos.sectionToBlockCoord(sx);
                        int baseY = SectionPos.sectionToBlockCoord(sy);
                        int baseZ = SectionPos.sectionToBlockCoord(sz);

                        for(int y = 0; y < 16; ++y) {
                           for(int z = 0; z < 16; ++z) {
                              for(int x = 0; x < 16; ++x) {
                                 FluidState fluid = section.getBlockState(x, y, z).getFluidState();
                                 if (fluid.is(FluidTags.WATER)) {
                                    cell.set(baseX + x, baseY + y, baseZ + z);
                                    if (Math.abs(cell.getX() - centre.getX()) <= 8 && Math.abs(cell.getY() - centre.getY()) <= 8 && Math.abs(cell.getZ() - centre.getZ()) <= 8 && (level.getFluidTicks().hasScheduledTick(cell, Fluids.WATER) || level.getFluidTicks().hasScheduledTick(cell, Fluids.FLOWING_WATER)) && moves(level, cell, fluid)) {
                                       flowing.add(cell.immutable());
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (flowing.isEmpty()) {
         return NONE;
      } else {
         Map<Long, Byte> levels = new HashMap();
         List<BlockPos> wave = new ArrayList();

         for(BlockPos pos : flowing) {
            if (levels.put(pos.asLong(), (byte)0) == null) {
               wave.add(pos);
            }
         }

         spread(level, flowing, levels, wave);

         for(int step = 1; step <= 2 && !wave.isEmpty(); ++step) {
            List<BlockPos> next = new ArrayList();

            for(BlockPos from : wave) {
               for(int ox = -1; ox <= 1; ++ox) {
                  for(int oy = -1; oy <= 1; ++oy) {
                     for(int oz = -1; oz <= 1; ++oz) {
                        BlockPos to = from.offset(ox, oy, oz);
                        long key = to.asLong();
                        if (!levels.containsKey(key)) {
                           BlockState state = level.getBlockState(to);
                           if (state.getCollisionShape(level, to).isEmpty()) {
                              levels.put(key, (byte)step);
                              next.add(to);
                           }
                        }
                     }
                  }
               }
            }

            wave = next;
         }

         return new Flood(levels);
      }
   }

   private static void spread(ServerLevel level, List<BlockPos> flowing, Map<Long, Byte> levels, List<BlockPos> wave) {
      List<Flow> frontier = new ArrayList();

      for(BlockPos pos : flowing) {
         FluidState fluid = level.getFluidState(pos);
         frontier.add(new Flow(pos, fluid.isSource() ? 8 : fluid.getAmount(), fluid.isSource()));
      }

      for(int step = 0; step < 8 && !frontier.isEmpty(); ++step) {
         List<Flow> next = new ArrayList();

         for(Flow flow : frontier) {
            BlockPos below = flow.pos().below();
            boolean falls = holds(level, below);
            if (falls) {
               reach(below, 8, levels, wave, next);
            }

            if (!falls || flow.source()) {
               int left = flow.amount() - 1;
               if (left > 0) {
                  for(Direction side : Direction.Plane.HORIZONTAL) {
                     BlockPos aside = flow.pos().relative(side);
                     if (holds(level, aside)) {
                        reach(aside, left, levels, wave, next);
                     }
                  }
               }
            }
         }

         frontier = next;
      }

   }

   private static void reach(BlockPos pos, int amount, Map<Long, Byte> levels, List<BlockPos> wave, List<Flow> next) {
      if (!levels.containsKey(pos.asLong())) {
         levels.put(pos.asLong(), (byte)0);
         wave.add(pos);
         next.add(new Flow(pos, amount, false));
      }
   }

   private static boolean moves(ServerLevel level, BlockPos pos, FluidState fluid) {
      if (holds(level, pos.below())) {
         return true;
      } else if (!fluid.isSource() && fluid.getAmount() <= 1) {
         return false;
      } else {
         for(Direction side : Direction.Plane.HORIZONTAL) {
            if (holds(level, pos.relative(side))) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean holds(ServerLevel level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      return state.getFluidState().isEmpty() && state.canBeReplaced(Fluids.WATER);
   }

   private static record Flow(BlockPos pos, int amount, boolean source) {
   }
}
