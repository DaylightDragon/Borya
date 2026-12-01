package net.donila.friend.nodes;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;


import java.util.Set;
import java.util.function.Predicate;
import net.donila.friend.McFriendFabric;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.place.Book;
import net.donila.friend.task.Gaze;
final class ChestWords {
   static final String FULL = "полон";
   static final String UNREACHABLE = "не подойти";
   static final double REACH = (double)3.5F;
   static final int INNER = 1;
   static final int OUTER = 2;
   static final int DOWN = 3;
   static final int UP = 3;
   static final int GIVE_UP = 1200;
   static final int BEFORE = 12;
   static final int AFTER = 8;
   static final int SLOT_PAUSE = 6;

   private ChestWords() {
   }

   private static Vec3 centre(BlockPos chest) {
      return Vec3.atCenterOf(chest);
   }

   static BlockPos where(BoryaEntity who, ServerLevel level, BlockPos chest) {
      BlockPos best = null;
      double closest = Double.MAX_VALUE;

      for(int dx = -2; dx <= 2; ++dx) {
         for(int dz = -2; dz <= 2; ++dz) {
            int flat = dx * dx + dz * dz;
            if (flat >= 1 && flat <= 4) {
               for(int dy = -3; dy <= 3; ++dy) {
                  BlockPos spot = chest.offset(dx, dy, dz);
                  if (Terrain.standable(level, spot, (double)who.getBbHeight())) {
                     Vec3 eyes = new Vec3((double)spot.getX() + (double)0.5F, (double)((float)spot.getY() + who.getEyeHeight()), (double)spot.getZ() + (double)0.5F);
                     if (Box.visible(level, eyes, chest)) {
                        double away = spot.distSqr(who.blockPosition());
                        if (away < closest) {
                           closest = away;
                           best = spot;
                        }
                     }
                  }
               }
            }
         }
      }

      return best;
   }

   static final class Near implements Question {
      private final double within;

      Near(double within) {
         this.within = within;
      }

      public String ask(Run run) {
         if (run.chest != null) {
            return "да";
         } else {
            ServerLevel level = run.level;
            Book book = Book.of(level);
            long now = level.getGameTime();
            run.chest = book.nearestOwn(run.who.blockPosition(), this.within, (where) -> !book.found(where, "полон", now) && !book.found(where, "не подойти", now) && Box.at(level, where) != null);
            return run.chest != null ? "да" : "нет";
         }
      }
   }

   static final class Walk implements Action {
      private int trip = -1;
      private int walked;
      private boolean failed;
      private Vec3 взгляд;

      public Step start(Run run) {
         this.trip = -1;
         this.walked = 0;
         this.failed = false;
         return this.go(run);
      }

      public Step tick(Run run) {
         return this.go(run);
      }

      public void stop(Run run) {
         if (this.mine(run.who)) {
            run.who.stop();
         }

         Gaze.отпустить(run.who, this.взгляд);
      }

      public String doing() {
         return "идёт к сундуку";
      }

      public boolean gazes() {
         return true;
      }

      private boolean mine(BoryaEntity who) {
         return this.trip >= 0 && who.trip() == this.trip;
      }

      private Step go(Run run) {
         if (this.failed) {
            this.failed = false;
            Gaze.отпустить(run.who, this.взгляд);
            return Step.done("не дошёл");
         } else {
            BlockPos chest = run.chest;
            BoryaEntity who = run.who;
            ServerLevel level = run.level;
            if (chest == null) {
               Gaze.отпустить(who, this.взгляд);
               return Step.done("не дошёл");
            } else {
               Gaze.глазами(who, ChestWords.centre(chest));
               this.взгляд = who.eyes().точка();
               boolean close = who.distanceToSqr(ChestWords.centre(chest)) <= (double)12.25F;
               if (close && Box.visible(level, who.getEyePosition(), chest)) {
                  if (this.mine(who)) {
                     who.stop();
                  }

                  return Step.done("дошёл");
               } else if (this.mine(who)) {
                  if (++this.walked <= 1200) {
                     return Step.RUNNING;
                  } else {
                     McFriendFabric.LOGGER.info("Боря: до сундука в {} не дойти", chest.toShortString());
                     this.skip(run, chest);
                     return Step.RUNNING;
                  }
               } else {
                  BlockPos spot = ChestWords.where(who, level, chest);
                  if (spot == null) {
                     McFriendFabric.LOGGER.info("Боря: к сундуку в {} не подойти так, чтобы достать", chest.toShortString());
                     this.skip(run, chest);
                     return Step.RUNNING;
                  } else {
                     who.sendTo(spot);
                     this.trip = who.trip();
                     this.walked = 0;
                     return Step.RUNNING;
                  }
               }
            }
         }
      }

      private void skip(Run run, BlockPos chest) {
         Book.of(run.level).looked(chest, Set.of("не подойти"), run.level.getGameTime());
         run.chest = null;
         this.failed = true;
      }
   }

   static final class Put implements Action {
      private final Predicate<ItemStack> rule;
      private Phase phase;
      private BlockPos chest;
      private int waited;
      private boolean lifted;
      private boolean over;

      Put(Predicate<ItemStack> rule) {
         this.phase = Phase.OPEN;
         this.rule = rule;
      }

      public Step start(Run run) {
         this.chest = run.chest;
         this.waited = 0;
         this.over = false;
         this.phase = Phase.OPEN;
         if (this.chest == null) {
            return Step.DONE;
         } else {
            Box.open(run.level, this.chest);
            this.lifted = true;
            return Step.RUNNING;
         }
      }

      public Step tick(Run run) {
         if (this.over) {
            this.over = false;
            return Step.DONE;
         } else {
            BoryaEntity who = run.who;
            ServerLevel level = run.level;
            switch (this.phase.ordinal()) {
               case 0:
                  Gaze.глазами(who, ChestWords.centre(this.chest));
                  if (++this.waited >= 12) {
                     this.phase = Phase.PUT;
                  }
                  break;
               case 1:
                  Gaze.глазами(who, ChestWords.centre(this.chest));
                  Container box = Box.at(level, this.chest);
                  if (box == null) {
                     this.shut(level);
                     this.finish(run);
                  } else if (++this.waited >= 6) {
                     this.waited = 0;
                     int put = Box.moveOne(who.bag(), box, this.rule);
                     if (put > 0) {
                        who.swing(InteractionHand.MAIN_HAND);
                        McFriendFabric.LOGGER.info("Боря: убрал {} в сундук {}", put, this.chest.toShortString());
                        if (Box.has(who.bag(), this.rule)) {
                           break;
                        }
                     } else {
                        McFriendFabric.LOGGER.info("Боря: сундук {} полон", this.chest.toShortString());
                        Book.of(level).looked(this.chest, Set.of("полон"), level.getGameTime());
                     }

                     this.waited = 0;
                     this.phase = Phase.CLOSE;
                  }
                  break;
               case 2:
                  Gaze.глазами(who, ChestWords.centre(this.chest));
                  if (++this.waited >= 8) {
                     this.shut(level);
                     this.finish(run);
                  }
            }

            return Step.RUNNING;
         }
      }

      public void stop(Run run) {
         if (run.level != null) {
            this.shut(run.level);
         }

         if (this.chest != null) {
            Gaze.отпустить(run.who, ChestWords.centre(this.chest));
         }

      }

      public String doing() {
         return this.phase.said;
      }

      public boolean gazes() {
         return true;
      }

      private void finish(Run run) {
         if (this.chest != null) {
            Gaze.отпустить(run.who, ChestWords.centre(this.chest));
         }

         run.chest = null;
         this.over = true;
      }

      private void shut(ServerLevel level) {
         if (this.lifted && this.chest != null) {
            Box.close(level, this.chest);
            this.lifted = false;
         }
      }

      private static enum Phase {
         OPEN("открывает"),
         PUT("складывает"),
         CLOSE("закрывает");

         final String said;

         private Phase(String said) {
            this.said = said;
         }

         // $FF: synthetic method
         private static Phase[] $values() {
            return new Phase[]{OPEN, PUT, CLOSE};
         }
      }
   }
}
