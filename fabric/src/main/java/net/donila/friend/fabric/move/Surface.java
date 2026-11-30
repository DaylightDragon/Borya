package net.donila.friend.fabric.move;

import java.util.concurrent.CompletableFuture;

import net.donila.friend.move.Terrain;
import net.minecraft.class_156;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2794;
import net.minecraft.class_3215;
import net.minecraft.class_3218;
import net.minecraft.class_3610;
import net.minecraft.class_7138;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_2902.class_2903;

public final class Surface {
   public static final int NEAR = 48;
   private static final int FAR = 512;
   private static final int FAR_STEP = 16;
   static final int НЕБО_РЯДОМ = 6;

   private Surface() {
   }

   public static Exit find(class_3218 level, class_2338 from) {
      Exit near = near(level, from);
      return near != null ? near : fromMap(level, from);
   }

   public static Exit near(class_3218 level, class_2338 from) {
      Exit небо = небоРядом(level, from);
      if (небо != null) {
         return небо;
      } else if (open(level, from.method_10263(), from.method_10260(), from.method_10264())) {
         return new Exit(top(level, from.method_10263(), from.method_10260()), "свой столб");
      } else {
         for(int d = 1; d <= 48; ++d) {
            for(int dx = -d; dx <= d; ++dx) {
               for(int dz = -d; dz <= d; ++dz) {
                  if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                     int x = from.method_10263() + dx;
                     int z = from.method_10260() + dz;
                     if (level.method_14178().method_12123(x >> 4, z >> 4) && open(level, x, z, from.method_10264())) {
                        return new Exit(top(level, x, z), "сухой столб в " + d + " бл");
                     }
                  }
               }
            }
         }

         return null;
      }
   }

   private static Exit небоРядом(class_3218 level, class_2338 from) {
      for(int d = 1; d <= 6; ++d) {
         for(int dx = -d; dx <= d; ++dx) {
            for(int dz = -d; dz <= d; ++dz) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                  int x = from.method_10263() + dx;
                  int z = from.method_10260() + dz;
                  if (level.method_14178().method_12123(x >> 4, z >> 4)) {
                     for(int dy : new int[]{0, 1, -1}) {
                        class_2338 ноги = new class_2338(x, from.method_10264() + dy, z);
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

   public static CompletableFuture<Exit> farLater(class_3218 level, class_2338 from) {
      class_2338 at = from.method_10062();
      return CompletableFuture.supplyAsync(() -> fromMap(level, at), class_156.method_18349());
   }

   public static boolean outside(class_3218 level, class_2338 feet) {
      if (level.method_8316(feet).method_15769() && feet.method_10264() >= level.method_8615() - 1) {
         return feet.method_10264() >= level.method_8624(class_2903.field_13203, feet.method_10263(), feet.method_10260());
      } else {
         return false;
      }
   }

   private static class_2338 top(class_3218 level, int x, int z) {
      return new class_2338(x, level.method_8624(class_2903.field_13203, x, z), z);
   }

   private static boolean open(class_3218 level, int x, int z, int feetY) {
      int top = level.method_8624(class_2903.field_13203, x, z);
      if (!level.method_8316(new class_2338(x, top - 1, z)).method_15769()) {
         return false;
      } else {
         for(int y = feetY + 1; y < top; ++y) {
            class_2338 cell = new class_2338(x, y, z);
            if (!level.method_8316(cell).method_15769()) {
               return false;
            }

            for(class_2350 side : class_2353.field_11062) {
               class_3610 fluid = level.method_8316(cell.method_10093(side));
               if (!fluid.method_15769() && fluid.method_15771()) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   private static Exit fromMap(class_3218 level, class_2338 from) {
      class_3215 source = level.method_14178();
      class_2794 generator = source.method_12129();
      class_7138 random = source.method_41248();
      int sea = level.method_8615();

      for(int d = 64; d <= 512; d += 16) {
         class_2338 best = null;
         double bestGap = Double.MAX_VALUE;

         for(int dx = -d; dx <= d; dx += 16) {
            for(int dz = -d; dz <= d; dz += 16) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                  int x = from.method_10263() + dx;
                  int z = from.method_10260() + dz;
                  int ground = generator.method_16397(x, z, class_2903.field_13195, level, random);
                  if (ground > sea) {
                     double gap = (double)dx * (double)dx + (double)dz * (double)dz;
                     if (gap < bestGap) {
                        bestGap = gap;
                        best = new class_2338(x, ground, z);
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

   public static record Exit(class_2338 feet, String how) {
   }
}
