package net.donila.friend.fabric.move;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.donila.friend.move.*;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3612;
import net.minecraft.class_2350.class_2353;

public final class Moves {
   public static final double NO_WAY = (double)1000000.0F;
   public static final double MAX_FALL = (double)3.0F;
   public static final int WATER_FALL = 16;
   public static final double JUMP_HEIGHT = (double)1.25F;
   private static final double SHAFT_DOOR = (double)40.0F;
   private static final int SHAFT_DEPTH = 4;
   public static final double PLACE_COST = (double)20.0F;
   public static final double STEP_OUT_COST = (double)3.0F;
   public static volatile boolean ТЕЧЕНИЕ_ВДОЛЬ_ХОДА = true;
   public static volatile double ДОЛЯ_ТЕЧЕНИЯ = 0.3333333333333333;
   public static volatile boolean ВОДА_ЧИНИТЬ = true;
   private static final double SWEEP_SPEED = 0.07;
   private static final double HALF_CELL = (double)0.5F;
   private static final double CLIMB_UP = 8.5034;
   private static final double CLIMB_DOWN = 6.6667;
   private static final double CLIMB_STEP = (double)6.0F;
   private static final int СТОЛБ_ВВЕРХ = 32;
   private static final int СТОЛБ_ВНИЗ = 48;
   private static final int MAX_JUMP = 4;
   private static final double LONGEST_JUMP = 4.8;
   public static final double AIR_WALK = 0.818;
   public static final double AIR_RUN = 1.1385;
   private static final double TAKEOFF_EDGE = 0.7;
   private static final double LAND_EDGE = 0.7;
   private static final int LOOK_DOWN = 3;
   private static final double JUMP_APEX = 1.2521;
   public static final double REACH = 3.2;
   private static final double HEAD_SLACK = (double)0.0F;
   private static final double SHAKY_COST = (double)20.0F;
   private static final double NARROW_LAND = (double)20.0F;
   private static final double NARROW_STEP = (double)8.0F;
   private static final double RISK_LENGTH = (double)3.0F;
   private static final double RISK_DEPTH = (double)5.0F;
   private static final double DEADLY_DEPTH = (double)15.0F;
   private static final double RISK_COST = (double)40.0F;
   private static final double DEADLY_COST = (double)120.0F;
   private static final double FOOTHOLD = 0.1;
   private static final double REACH_SLACK = (double)0.25F;
   private static final double OPEN_COST = (double)6.0F;
   private static final double SWIM_COST = (double)5.0F;
   private static final double WADE_COST = 8.77;
   private static final double CURRENT = 2.23;
   private static final double ACROSS = 2.94;
   private static final double ALONG_ENOUGH = (double)0.5F;
   private static final double FEAR = (double)40.0F;
   public static final double DETOUR = (double)30.0F;
   public static final double ПОД_СЕБЯ_БЫСТРО = (double)30.0F;
   private static volatile double fear = (double)40.0F;
   private static volatile boolean fearOnEntry = true;
   private static volatile double detour = (double)30.0F;
   private static final double SWIM_UP = 8.43;
   private static final double SWIM_DOWN = (double)5.5F;
   private static final double BANK_COST = (double)5.0F;
   private static final double BANK_LIP = 0.2;
   private static final double BANK_TOP = 1.2;
   private static final double ПОД_СТРУЁЙ = (double)10.0F;
   private static final double WILD_TAX = (double)2.0F;
   private static final double MADE_TAX = (double)30.0F;

   private Moves() {
   }

   public static void from(class_1922 level, class_2338 at, Body body, List<Move> out) {
      int was = out.size();

      for(class_2350 side : class_2353.field_11062) {
         straight(level, at, side, body, out);
      }

      diagonals(level, at, body, out);
      parkour(level, at, body, out);

      for(class_2350 side : class_2353.field_11062) {
         climb(level, at, side, body, out);
      }

      ladder(level, at, body, out);
      swim(level, at, body, out);
      laying(level, at, body, out);
      stepOut(level, at, body, out);
      underfoot(level, at, body, out);
      dryShaft(level, at, body, out);
      swept(level, at, out, was);
      подСтруёйБезРаботы(level, at, body, out, was);
      if (body.fearsWater()) {
         dry(level, at, out, was);
      }

   }

   private static void подСтруёйБезРаботы(class_1922 level, class_2338 at, Body body, List<Move> out, int was) {
      if (ВОДА_ЧИНИТЬ && out.size() != was && Terrain.wet(level, at) && Terrain.wet(level, at.method_10084()) && Terrain.подСтруёй(level, at, level.method_8320(at))) {
         List<class_2338> ломает = new ArrayList();

         for(int i = out.size() - 1; i >= was; --i) {
            Move move = (Move)out.get(i);
            Move.Kind вид = move.kind();
            boolean работа = вид == Move.Kind.DIG || вид == Move.Kind.DRY_SHAFT || placed(move) != null || !move.breaks().isEmpty();
            if (!работа && вид != Move.Kind.JUMP && вид != Move.Kind.DROP) {
               ломает.clear();
               broken(level, move.from(), move.to(), body.height(), body.width(), вид, ломает);
               работа = !ломает.isEmpty();
            }

            if (работа) {
               out.remove(i);
            }
         }

      }
   }

   private static void dryShaft(class_1922 level, class_2338 at, Body body, List<Move> out) {
      Digging digs = body.digging();
      if (digs.allowed() && digs.shaft() && wet(level, at)) {
         class_2338 below = at.method_10074();
         if (level.method_8320(below).method_26206(level, below, class_2350.field_11036)) {
            Set<class_2338> walls = Set.copyOf(shaftWalls(level, at));
            class_2680 dirt = class_2246.field_10566.method_9564();
            Set<class_2338> осушено = Set.of(at.method_10062(), at.method_10084().method_10062());
            List<class_2338> вскопано = new ArrayList(4);
            double cost = (double)walls.size() * (double)20.0F + (double)40.0F;

            for(int depth = 1; depth <= 4; ++depth) {
               class_2338 cell = at.method_10087(depth).method_10062();
               double dig = price(new Carved(level, Set.copyOf(вскопано), walls, dirt, осушено), cell, digs);
               if (dig >= (double)1000000.0F) {
                  return;
               }

               вскопано.add(cell);
               class_1922 dug = new Carved(level, Set.copyOf(вскопано), walls, dirt, осушено);
               if (!Terrain.standable(dug, cell, body.height()) || wet(dug, cell) || lavaBelow(level, cell)) {
                  return;
               }

               cost += dig + (depth > 1 ? body.walkCost() : (double)0.0F);
               if (onward(dug, cell, body)) {
                  out.add((new Move(at, cell, cost, Move.Kind.DRY_SHAFT)).breaking(List.copyOf(вскопано)));
                  return;
               }
            }

         }
      }
   }

   private static boolean lavaBelow(class_1922 level, class_2338 cell) {
      for(int down = 1; down <= 2; ++down) {
         for(int dx = -1; dx <= 1; ++dx) {
            for(int dz = -1; dz <= 1; ++dz) {
               if (level.method_8316(cell.method_10069(dx, -down, dz)).method_15767(class_3486.field_15518)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean onward(class_1922 level, class_2338 at, Body body) {
      List<Move> next = new ArrayList();
      from(level, at, body, next);

      for(Move move : next) {
         if (move.to().method_10264() <= at.method_10264()) {
            List<class_2338> cells;
            if (move.kind() != Move.Kind.JUMP && move.kind() != Move.Kind.DROP && move.kind() != Move.Kind.DRY_SHAFT) {
               cells = new ArrayList(3);
               broken(level, move.from(), move.to(), body.height(), body.width(), move.kind(), cells);
            } else {
               cells = move.breaks();
            }

            if (cells.isEmpty() || Terrain.standable(new Carved(level, Set.copyOf(cells)), move.to(), body.height())) {
               return true;
            }
         }
      }

      return false;
   }

   public static List<class_2338> shaftWalls(class_1922 level, class_2338 at) {
      List<class_2338> walls = new ArrayList(13);

      for(int up = -1; up <= 1; ++up) {
         for(class_2350 side : class_2353.field_11062) {
            class_2338 cell = at.method_10086(up).method_10093(side);
            if (!level.method_8316(cell).method_15769()) {
               walls.add(cell.method_10062());
            }
         }
      }

      class_2338 roof = at.method_10086(2);
      if (!level.method_8316(roof).method_15769()) {
         walls.add(roof.method_10062());
      }

      return walls;
   }

   private static void dry(class_1922 level, class_2338 at, List<Move> out, int was) {
      if (!wet(level, at)) {
         for(int i = out.size() - 1; i >= was; --i) {
            Move move = (Move)out.get(i);
            if (move.kind() == Move.Kind.SWIM || wet(level, move.to())) {
               if (Terrain.pocket(level, at)) {
                  return;
               }

               out.remove(i);
            }
         }

      }
   }

   private static boolean wet(class_1922 level, class_2338 feet) {
      return level.method_8316(feet).method_15772().method_15780(class_3612.field_15910) || level.method_8316(feet.method_10084()).method_15772().method_15780(class_3612.field_15910);
   }

   private static void laying(class_1922 level, class_2338 at, Body body, List<Move> out) {
      Laying laying = body.laying();
      if (laying.allowed() && laying.state() != null) {
         if (!canReplace(level, at.method_10074())) {
            for(class_2350 side : class_2353.field_11062) {
               class_2338 ahead = at.method_10093(side);
               class_2338 under = ahead.method_10074();
               if (canReplace(level, under) && canReplace(level, ahead)) {
                  class_1922 after = new Carved(level, Set.of(), Set.of(under.method_10062()), laying.state());
                  if (Terrain.standable(after, ahead, body.height()) && headroom(after, at, ahead, body)) {
                     double wet = intoWater(level, at, ahead, body);
                     if (!(wet >= (double)1000000.0F)) {
                        offer(out, new Move(at, ahead, body.walkCost() + (double)20.0F + wet, Move.Kind.BRIDGE));
                     }
                  }
               }
            }

            if (body.canJump() && !Terrain.wet(level, at)) {
               class_2338 up = at.method_10084();
               class_2338 over = up.method_10084();
               if (canReplace(level, at) && canReplace(level, up) && canReplace(level, over)) {
                  class_1922 after = new Carved(level, Set.of(), Set.of(at.method_10062()), laying.state());
                  double wet = intoWater(level, at, up, body);
                  if (Terrain.standable(after, up, body.height()) && wet < (double)1000000.0F) {
                     offer(out, new Move(at, up, body.jumpCost() + (double)20.0F + wet, Move.Kind.PILLAR));
                  }
               }

            }
         }
      }
   }

   private static double intoWater(class_1922 level, class_2338 from, class_2338 to, Body body) {
      double wet = wetExtra(level, from, to, body);
      return wet >= (double)1000000.0F ? (double)1000000.0F : wet + entryToll(level, from, to, body);
   }

   private static void stepOut(class_1922 level, class_2338 at, Body body, List<Move> out) {
      Laying laying = body.laying();
      if (laying.allowed() && laying.state() != null) {
         if (Terrain.wet(level, at) && !Terrain.wet(level, at.method_10084())) {
            for(class_2350 side : class_2353.field_11062) {
               class_2338 cell = at.method_10093(side);
               class_2338 up = cell.method_10084();
               if (Terrain.wet(level, cell) && canReplace(level, cell) && !Terrain.wet(level, up) && leanOn(level, cell, at) != null) {
                  class_1922 after = new Carved(level, Set.of(), Set.of(cell.method_10062()), laying.state());
                  if (Terrain.standable(after, up, body.height()) && Terrain.fits(after, at.method_10084(), body.height()) && headroom(after, at, up, body)) {
                     Move exit = classify(after, at, up, side, body, body.walkCost(), Move.Kind.WALK);
                     if (exit != null) {
                        out.add(new Move(at, up, exit.cost() + (double)3.0F, Move.Kind.STEP_OUT));
                     }
                  }
               }
            }

         }
      }
   }

   public static class_2338 leanOn(class_1922 level, class_2338 cell, class_2338 from) {
      class_2338 below = cell.method_10074();
      if (leanable(level, below)) {
         return below;
      } else {
         for(class_2350 side : class_2353.field_11062) {
            class_2338 wall = cell.method_10093(side);
            if (!wall.equals(from) && leanable(level, wall)) {
               return wall;
            }
         }

         return null;
      }
   }

   private static boolean leanable(class_1922 level, class_2338 cell) {
      class_2680 state = level.method_8320(cell);
      return !state.method_45474() && !Terrain.unknown(state);
   }

   private static boolean canReplace(class_1922 level, class_2338 cell) {
      return level.method_8320(cell).method_45474();
   }

   public static boolean canLayWith(class_1799 stack) {
      if (!stack.method_7960()) {
         class_1792 var2 = stack.method_7909();
         if (var2 instanceof class_1747) {
            class_1747 item = (class_1747)var2;
            class_2248 block = item.method_7711();
            if (block instanceof class_2346) {
               return false;
            }

            return class_2248.method_9614(block.method_9564().method_26220(class_2682.field_12294, class_2338.field_10980));
         }
      }

      return false;
   }

   public static class_2338 placed(Move move) {
      class_2338 var10000;
      switch (move.kind()) {
         case BRIDGE:
         case STEP_OUT:
            var10000 = move.to().method_10074();
            break;
         case PILLAR:
            var10000 = move.from();
            break;
         default:
            var10000 = null;
      }

      return var10000;
   }

   private static double слабее(double множитель) {
      return ДОЛЯ_ТЕЧЕНИЯ >= (double)1.0F ? множитель : (double)1.0F + (множитель - (double)1.0F) * ДОЛЯ_ТЕЧЕНИЯ;
   }

   private static void swept(class_1922 level, class_2338 at, List<Move> out, int was) {
      if (!ТЕЧЕНИЕ_ВДОЛЬ_ХОДА) {
         class_243 flow = Terrain.sweep(level, at);
         if (!(flow.method_1027() < 1.0E-6)) {
            double length = flow.method_1033();

            for(int i = out.size() - 1; i >= was; --i) {
               Move move = (Move)out.get(i);
               if (move.kind() != Move.Kind.SWIM) {
                  double dx = (double)(move.to().method_10263() - move.from().method_10263());
                  double dz = (double)(move.to().method_10260() - move.from().method_10260());
                  double way = Math.sqrt(dx * dx + dz * dz);
                  if (!(way < 1.0E-6)) {
                     double across = Math.abs(dx * flow.field_1350 - dz * flow.field_1352) / (way * length);
                     double ticks = swimCost(level, at, move.to()) * way;
                     double aside = 0.07 * Math.min((double)1.0F, ДОЛЯ_ТЕЧЕНИЯ) * ticks * across;
                     if (aside > (double)0.5F) {
                        out.remove(i);
                     }
                  }
               }
            }

         }
      }
   }

   private static void swim(class_1922 level, class_2338 at, Body body, List<Move> out) {
      if (!Terrain.wet(level, at)) {
         for(class_2350 side : class_2353.field_11062) {
            class_2338 ahead = at.method_10093(side);
            if (Terrain.wet(level, ahead) && !Terrain.surface(level, ahead) && Terrain.fits(level, ahead, body.height()) && headroom(level, at, ahead, body)) {
               out.add(new Move(at, ahead, swimCost(level, at, ahead) + (fearOnEntry ? entryToll(level, at, ahead, body) : fear), Move.Kind.SWIM));
            }
         }

      } else {
         class_2338 up = at.method_10084();
         double scared = fearOnEntry ? (double)0.0F : fear;
         if (Terrain.wet(level, up) && Terrain.fits(level, up, body.height()) && !высоко(level, at, 1, 32)) {
            out.add(new Move(at, up, 8.43 + scared, Move.Kind.SWIM));
         }

         class_2338 down = at.method_10074();
         if (Terrain.wet(level, down) && Terrain.fits(level, down, body.height()) && !высоко(level, at, -1, 48)) {
            out.add(new Move(at, down, (double)5.5F + scared, Move.Kind.SWIM));
         }

      }
   }

   private static boolean высоко(class_1922 level, class_2338 at, int шаг, int предел) {
      if (ВОДА_ЧИНИТЬ && !level.method_8316(at).method_15771()) {
         class_2338.class_2339 к = at.method_25503();

         for(int i = 0; i <= предел; ++i) {
            к.method_10100(0, шаг, 0);
            if (!Terrain.wet(level, к)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static void ladder(class_1922 level, class_2338 at, Body body, List<Move> out) {
      if (!Terrain.climbSafe(level, at)) {
         class_2338 below = at.method_10074();
         if (Terrain.climbSafe(level, below) && Terrain.fits(level, below, body.height())) {
            out.add(new Move(at, below, 6.6667, Move.Kind.LADDER));
         }

         for(class_2350 side : class_2353.field_11062) {
            class_2338 rung = at.method_10093(side).method_10074();
            if (Terrain.climbTop(level, rung) && Terrain.fits(level, rung, body.height()) && Terrain.fits(level, at.method_10093(side), body.height())) {
               out.add(new Move(at, rung, 12.666699999999999, Move.Kind.LADDER));
            }
         }

      } else {
         class_2338 up = at.method_10084();
         if (Terrain.climbSafe(level, up) && Terrain.fits(level, up, body.height())) {
            out.add(new Move(at, up, 8.5034, Move.Kind.LADDER));
         } else if (Terrain.climbSafe(level, up) && body.digging().allowed()) {
            double price = rungClearing(level, at, up, body);
            if (price < (double)1000000.0F) {
               out.add(new Move(at, up, 8.5034 + price, Move.Kind.LADDER));
            }
         }

         if (Terrain.climbTop(level, at) && body.digging().allowed()) {
            clearedExits(level, at, body, out);
         }

         class_2338 down = at.method_10074();
         if ((Terrain.climbSafe(level, down) || Terrain.standable(level, down, body.height())) && Terrain.fits(level, down, body.height())) {
            out.add(new Move(at, down, 6.6667, Move.Kind.LADDER));
         } else if (!Terrain.climbable(level, down)) {
            class_2338 floor = letGo(level, at, body);
            if (floor != null) {
               double wet = Terrain.wet(level, floor) ? intoWater(level, at, floor, body) : (double)0.0F;
               if (wet < (double)1000000.0F) {
                  out.add(new Move(at, floor, 6.6667 * (double)(at.method_10264() - floor.method_10264()) + wet, Move.Kind.LADDER));
               }
            }
         }

         if (Terrain.climbTop(level, at)) {
            for(class_2350 side : class_2353.field_11062) {
               class_2338 onto = up.method_10093(side);
               if (Terrain.standable(level, onto, body.height()) && !Terrain.climbable(level, onto) && !(Terrain.footHeight(level, onto) > (double)up.method_10264() + 0.01) && Terrain.fits(level, up, body.height())) {
                  out.add(new Move(at, onto, 14.5034, Move.Kind.LADDER));
               }
            }

         }
      }
   }

   private static void clearedExits(class_1922 level, class_2338 at, Body body, List<Move> out) {
      class_2338 up = at.method_10084();

      for(class_2350 side : class_2353.field_11062) {
         class_2338 onto = up.method_10093(side);
         if (!Terrain.climbable(level, onto)) {
            List<class_2338> blocked = new ArrayList(4);
            rungBlocked(level, at, up, onto, body.height(), blocked);
            if (!blocked.isEmpty()) {
               double price = (double)0.0F;

               for(class_2338 cell : blocked) {
                  price += price(level, cell, body.digging());
                  if (price >= (double)1000000.0F) {
                     break;
                  }
               }

               price += fallen(level, blocked, body.digging());
               if (!(price >= (double)1000000.0F)) {
                  class_1922 after = new Carved(level, Set.copyOf(blocked), Set.of(), (class_2680)null);
                  if (Terrain.standable(after, onto, body.height()) && !(Terrain.footHeight(after, onto) > (double)up.method_10264() + 0.01) && Terrain.fits(after, up, body.height())) {
                     out.add(new Move(at, onto, 14.5034 + price, Move.Kind.LADDER));
                  }
               }
            }
         }
      }

   }

   private static double rungClearing(class_1922 level, class_2338 at, class_2338 to, Body body) {
      List<class_2338> blocked = new ArrayList(3);
      rungBlocked(level, at, to, to, body.height(), blocked);
      double price = (double)0.0F;

      for(class_2338 cell : blocked) {
         price += price(level, cell, body.digging());
         if (price >= (double)1000000.0F) {
            return (double)1000000.0F;
         }
      }

      return price + fallen(level, blocked, body.digging());
   }

   static void rungBlocked(class_1922 level, class_2338 from, class_2338 through, class_2338 to, double height, List<class_2338> out) {
      if (to.method_10264() >= from.method_10264()) {
         List<class_2338> found = new ArrayList(4);
         double top = (double)to.method_10264() + height;
         column(level, to, (double)to.method_10264(), top, found);
         if (to.method_10264() > from.method_10264()) {
            column(level, from, (double)from.method_10264(), top, found);
            if (!through.equals(to) && !through.equals(from)) {
               column(level, through, (double)through.method_10264(), top, found);
            }
         }

         for(class_2338 cell : found) {
            if (!Terrain.climbable(level, cell) && !out.contains(cell)) {
               out.add(cell);
            }
         }

      }
   }

   public static double rungFloor(class_1922 level, class_2338 to) {
      return !Terrain.climbable(level, to) && !Terrain.wet(level, to) ? Math.max((double)to.method_10264(), Terrain.footHeight(level, to)) : (double)to.method_10264();
   }

   private static class_2338 letGo(class_1922 level, class_2338 at, Body body) {
      for(int depth = 1; depth <= 3; ++depth) {
         class_2338 feet = at.method_10087(depth);
         if (!Terrain.fits(level, feet, body.height())) {
            return null;
         }

         if (Terrain.standable(level, feet, body.height()) || Terrain.wet(level, feet)) {
            return feet;
         }
      }

      return null;
   }

   public static double jumpTicks(double rise) {
      return riseTicks(1.2521) + fallTicks(1.2521 - rise);
   }

   private static double airSteps(double ticks, double rise) {
      return rise > (double)0.0F ? ticks : Math.ceil(ticks);
   }

   public static double riseTicks(double blocks) {
      if (blocks <= (double)0.0F) {
         return (double)0.0F;
      } else {
         double left = blocks;

         for(int ticks = 1; ticks <= 20; ++ticks) {
            double perTick = -3.92 + 4.34 * Math.pow(0.98, (double)(ticks - 1));
            if (perTick <= (double)0.0F) {
               return (double)(ticks - 1);
            }

            if (left <= perTick) {
               return (double)(ticks - 1) + left / perTick;
            }

            left -= perTick;
         }

         return (double)20.0F;
      }
   }

   private static void parkour(class_1922 level, class_2338 at, Body body, List<Move> out) {
      if (body.canJump()) {
         boolean открыто = openAllAround(level, at, body);
         if (!открыто || body.hops()) {
            if (!Terrain.climbable(level, at)) {
               if (!Terrain.wet(level, at)) {
                  if (!Terrain.slippery(level, at)) {
                     double takeoff = Terrain.footHeight(level, at);
                     List<class_2338> blocked = new ArrayList(4);

                     for(int dx = -4; dx <= 4; ++dx) {
                        for(int dz = -4; dz <= 4; ++dz) {
                           if (Math.max(Math.abs(dx), Math.abs(dz)) >= 2 && !(Math.sqrt((double)(dx * dx + dz * dz)) > 4.8)) {
                              class_2338 column = at.method_10069(dx, 0, dz);
                              int было = out.size();
                              land(level, at, column, takeoff, body, blocked, out);
                              if (открыто) {
                                 for(int i = out.size() - 1; i >= было; --i) {
                                    Move скачок = (Move)out.get(i);
                                    if (скачок.kind() != Move.Kind.JUMP || Math.abs(Terrain.footHeight(level, скачок.to()) - takeoff) > 0.001) {
                                       out.remove(i);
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
   }

   private static boolean openAllAround(class_1922 level, class_2338 at, Body body) {
      for(class_2350 side : class_2353.field_11062) {
         if (!Terrain.standable(level, at.method_10093(side), body.height())) {
            return false;
         }
      }

      return true;
   }

   private static boolean reachable(class_2338 at, class_2338 cell, Body body) {
      double dx = (double)(cell.method_10263() - at.method_10263());
      double dz = (double)(cell.method_10260() - at.method_10260());
      double dy = (double)cell.method_10264() + (double)0.5F - ((double)at.method_10264() + body.height() * 0.9);
      return dx * dx + dy * dy + dz * dz <= 10.240000000000002;
   }

   public static void corridor(class_1922 level, class_2338 at, class_2338 landing, double height, double width, List<class_2338> out) {
      sweep(level, at, landing, height, width, true, out);
   }

   public static void slide(class_1922 level, class_2338 at, class_2338 landing, double height, double width, List<class_2338> out) {
      sweep(level, at, landing, height, width, false, out);
   }

   private static void sweep(class_1922 level, class_2338 at, class_2338 landing, double height, double width, boolean rising, List<class_2338> out) {
      double low = Terrain.footHeight(level, at);
      double halfWidth = width / (double)2.0F;
      double fromX = (double)at.method_10263() + (double)0.5F;
      double fromZ = (double)at.method_10260() + (double)0.5F;
      double dx = (double)landing.method_10263() + (double)0.5F - fromX;
      double dz = (double)landing.method_10260() + (double)0.5F - fromZ;
      double length = Math.sqrt(dx * dx + dz * dz);
      int steps = Math.max(1, (int)Math.ceil(length / (double)0.25F));
      double landFloor = Terrain.footHeight(level, landing);
      double totalDrop = Math.max((double)0.0F, low - landFloor);
      double totalTicks = rising ? (double)0.0F : fallTicks(totalDrop);
      long[] seen = new long[64];
      double[] lows = new double[64];
      double[] firsts = new double[64];
      double[] highs = new double[64];
      int seenCount = 0;
      double[] arcs = new double[64];
      boolean hazards = rising && landFloor < low - 0.01;
      double jumpTotal = hazards ? Math.ceil(jumpTicks(landFloor - low)) : (double)0.0F;
      double jumpUp = hazards ? riseTicks(1.2521) : (double)0.0F;
      class_2338.class_2339 probe = new class_2338.class_2339();

      for(int i = 0; i <= steps; ++i) {
         double part = (double)i / (double)steps;
         double cx = fromX + dx * part;
         double cz = fromZ + dz * part;
         double hereFloor = totalTicks <= (double)0.0F ? low : low - fallAfter(part * totalTicks);
         double top = hereFloor + height + (rising ? 1.2521 : (double)0.0F);
         int fromCellX = (int)Math.floor(cx - halfWidth);
         int toCellX = (int)Math.floor(cx + halfWidth);
         int fromCellZ = (int)Math.floor(cz - halfWidth);
         int toCellZ = (int)Math.floor(cz + halfWidth);

         for(int x = fromCellX; x <= toCellX; ++x) {
            for(int z = fromCellZ; z <= toCellZ; ++z) {
               long key = (long)x << 32 ^ (long)z & 4294967295L;
               int known = -1;

               for(int k = 0; k < seenCount; ++k) {
                  if (seen[k] == key) {
                     known = k;
                     break;
                  }
               }

               boolean overLanding = x == landing.method_10263() && z == landing.method_10260();
               double bottom = overLanding ? landFloor : hereFloor;
               double ceiling = overLanding && !rising ? low + height : top;
               double arc = bottom;
               if (hazards && !overLanding) {
                  double ticks = Math.min((double)1.0F, part + (double)1.0F / (double)steps) * jumpTotal;
                  if (ticks > jumpUp) {
                     arc = Math.min(bottom, Math.max(landFloor, low + 1.2521 - fallAfter(ticks - jumpUp)));
                  }
               }

               if (known >= 0) {
                  lows[known] = Math.min(lows[known], bottom);
                  arcs[known] = Math.min(arcs[known], arc);
               } else if (seenCount < seen.length) {
                  seen[seenCount] = key;
                  lows[seenCount] = bottom;
                  firsts[seenCount] = bottom;
                  highs[seenCount] = ceiling;
                  arcs[seenCount] = arc;
                  ++seenCount;
               } else {
                  intruders(level, x, z, bottom, bottom, ceiling, low, probe, out);
               }
            }
         }
      }

      for(int k = 0; k < seenCount; ++k) {
         intruders(level, (int)(seen[k] >> 32), (int)(seen[k] & 4294967295L), lows[k], firsts[k], highs[k], low, probe, out);
         if (hazards && arcs[k] < lows[k] - 0.01) {
            int x = (int)(seen[k] >> 32);
            int z = (int)(seen[k] & 4294967295L);

            for(int y = (int)Math.floor(arcs[k]); y < (int)Math.floor(lows[k]); ++y) {
               probe.method_10103(x, y, z);
               if (Terrain.ранит(level, probe) && (Terrain.top(level, probe) <= (double)0.0F || (double)y + Terrain.top(level, probe) > arcs[k] + 0.01)) {
                  out.add(probe.method_10062());
               }
            }
         }
      }

   }

   private static void intruders(class_1922 level, int x, int z, double bottom, double first, double ceiling, double low, class_2338.class_2339 probe, List<class_2338> out) {
      for(int y = (int)Math.floor(bottom); y <= (int)Math.floor(ceiling); ++y) {
         probe.method_10103(x, y, z);
         if (Terrain.intrudes(level, probe, first, ceiling)) {
            out.add(probe.method_10062());
         } else if (bottom < first && Terrain.intrudes(level, probe, bottom, ceiling) && (double)y + Terrain.top(level, probe) < low - 0.01) {
            out.add(probe.method_10062());
         }
      }

   }

   public static double clearing(class_1922 level, class_2338 at, class_2338 landing, Body body) {
      return clearing(level, at, landing, body, true);
   }

   public static double clearing(class_1922 level, class_2338 at, class_2338 landing, Body body, boolean rising) {
      return clearing(level, at, landing, body, rising, new ArrayList(4));
   }

   public static double clearing(class_1922 level, class_2338 at, class_2338 landing, Body body, boolean rising, List<class_2338> blocked) {
      blocked.clear();
      if (rising) {
         corridor(level, at, landing, body.height(), body.width(), blocked);
      } else {
         slide(level, at, landing, body.height(), body.width(), blocked);
      }

      if (blocked.isEmpty()) {
         return (double)0.0F;
      } else {
         Digging digs = body.digging();
         if (!digs.allowed()) {
            return (double)1000000.0F;
         } else {
            double price = (double)0.0F;

            for(class_2338 cell : blocked) {
               if (!reachable(at, cell, body)) {
                  return (double)1000000.0F;
               }

               double ticks = price(level, cell, digs);
               if (ticks >= (double)1000000.0F) {
                  return (double)1000000.0F;
               }

               price += ticks;
            }

            return price + fallen(level, blocked, digs);
         }
      }
   }

   private static void land(class_1922 level, class_2338 at, class_2338 column, double takeoff, Body body, List<class_2338> blocked, List<Move> out) {
      Move leap = null;
      boolean needLeap = true;
      boolean needSlip = true;
      int known = 0;

      for(int dy = 1; dy >= -3 && (needLeap || needSlip); --dy) {
         class_2338 cell = new class_2338(column.method_10263(), column.method_10264() + dy, column.method_10260());
         if (Terrain.standable(level, cell, body.height())) {
            known |= 1 << 1 - dy;
            if (!Terrain.door(level, cell) && !Terrain.shutGate(level, cell) && !Terrain.climbable(level, cell)) {
               double rise = Terrain.footHeight(level, cell) - takeoff;
               if (needLeap) {
                  leap = flight(level, at, cell, takeoff, rise, body, true, blocked);
                  if (leap != null) {
                     out.add(leap);
                     needLeap = false;
                  }
               }

               if (needSlip && -rise > body.stepHeight()) {
                  Move slip = flight(level, at, cell, takeoff, rise, body, false, blocked);
                  if (slip != null) {
                     if (leap == null || !slip.to().equals(leap.to()) || slip.cost() < leap.cost()) {
                        out.add(slip);
                     }

                     needSlip = false;
                  }
               }
            }
         }
      }

      if ((needLeap || needSlip) && body.digging().allowed()) {
         carved(level, at, column, takeoff, body, needLeap, needSlip, known, out);
      }

   }

   private static void carved(class_1922 level, class_2338 at, class_2338 column, double takeoff, Body body, boolean needLeap, boolean needSlip, int known, List<Move> out) {
      for(int dy = 1; dy >= -3; --dy) {
         class_2338 cell = new class_2338(column.method_10263(), column.method_10264() + dy, column.method_10260());
         if ((known & 1 << 1 - dy) != 0) {
            return;
         }

         if (Terrain.supported(level, cell)) {
            if (!Terrain.door(level, cell) && !Terrain.shutGate(level, cell) && !Terrain.climbable(level, cell)) {
               List<class_2338> lift = new ArrayList(3);
               column(level, cell, (double)cell.method_10264(), (double)cell.method_10264() + body.height(), lift);
               if (lift.isEmpty()) {
                  return;
               }

               double toll = (double)0.0F;

               for(class_2338 each : lift) {
                  if (!reachable(at, each, body)) {
                     return;
                  }

                  double ticks = price(level, each, body.digging());
                  if (ticks >= (double)1000000.0F) {
                     return;
                  }

                  toll += ticks;
               }

               toll += fallen(level, lift, body.digging());
               if (toll >= (double)1000000.0F) {
                  return;
               }

               class_1922 after = new Carved(level, Set.copyOf(lift));
               if (!Terrain.standable(after, cell, body.height())) {
                  return;
               }

               double rise = Terrain.footHeight(after, cell) - takeoff;
               if (needLeap) {
                  dug(out, flight(after, at, cell, takeoff, rise, body, true, new ArrayList(4)), toll, lift);
               }

               if (needSlip && -rise > body.stepHeight()) {
                  dug(out, flight(after, at, cell, takeoff, rise, body, false, new ArrayList(4)), toll, lift);
               }

               return;
            }

            return;
         }
      }

   }

   private static void dug(List<Move> out, Move move, double toll, List<class_2338> lift) {
      if (move != null) {
         List<class_2338> all = new ArrayList(move.breaks());
         all.addAll(lift);
         out.add((new Move(move.from(), move.to(), move.cost() + toll, move.kind())).breaking(all));
      }
   }

   private static Move flight(class_1922 level, class_2338 at, class_2338 cell, double takeoff, double rise, Body body, boolean rising, List<class_2338> blocked) {
      if (rising && Terrain.slippery(level, cell)) {
         return null;
      } else {
         double aside = (double)(cell.method_10263() - at.method_10263());
         double ahead = (double)(cell.method_10260() - at.method_10260());
         double travel = Math.sqrt(aside * aside + ahead * ahead);
         double air = rising ? jumpTicks(rise) : fallTicks(-rise);
         double speed = rising ? airSpeed(body) : (double)1.0F / body.walkCost();
         double reach = rising ? (body.honest() ? honestReach(level, at, cell, rise, travel, body) : maxReach(rise, body)) : speed * air + 0.7 + 0.7;
         if (travel > reach) {
            return null;
         } else if (Terrain.wet(level, cell) && travel > (double)1.5F) {
            return null;
         } else if (!Terrain.wet(level, cell) && -rise + (rising ? (double)1.25F : (double)0.0F) > (double)3.0F) {
            return null;
         } else {
            double overhead = clearing(level, at, cell, body, rising, blocked);
            if (overhead >= (double)1000000.0F) {
               return null;
            } else {
               double ground = Math.max((double)0.0F, travel - speed * air);
               double entry = entryToll(level, at, cell, body);
               return (new Move(at, cell, air + ground * body.walkCost() + overhead + risky(level, at, cell, travel, takeoff) + shaky(level, cell) + entry, rising ? Move.Kind.JUMP : Move.Kind.DROP)).breaking(blocked);
            }
         }
      }
   }

   private static double shaky(class_1922 level, class_2338 landing) {
      class_2338 under = Terrain.support(level, landing);
      if (!Terrain.uneven(level, under) && !Terrain.uneven(level, landing)) {
         return !Terrain.narrow(level, under) && !Terrain.narrow(level, landing) ? (double)0.0F : (double)20.0F;
      } else {
         return (double)20.0F;
      }
   }

   private static double perch(class_1922 level, class_2338 to) {
      class_2338 under = Terrain.support(level, to);
      return !Terrain.narrow(level, under) && !Terrain.narrow(level, to) ? (double)0.0F : (double)8.0F;
   }

   private static double risky(class_1922 level, class_2338 at, class_2338 landing, double travel, double takeoff) {
      if (travel < (double)3.0F) {
         return (double)0.0F;
      } else {
         double fromX = (double)at.method_10263() + (double)0.5F;
         double fromZ = (double)at.method_10260() + (double)0.5F;
         double dx = (double)landing.method_10263() + (double)0.5F - fromX;
         double dz = (double)landing.method_10260() + (double)0.5F - fromZ;
         double worst = (double)0.0F;
         int steps = Math.max(2, (int)Math.ceil(travel * (double)2.0F));
         int wasX = Integer.MIN_VALUE;
         int wasZ = Integer.MIN_VALUE;

         for(int i = 1; i < steps; ++i) {
            double part = (double)i / (double)steps;
            class_2338 column = new class_2338((int)Math.floor(fromX + dx * part), at.method_10264(), (int)Math.floor(fromZ + dz * part));
            if (column.method_10263() != wasX || column.method_10260() != wasZ) {
               wasX = column.method_10263();
               wasZ = column.method_10260();
               if ((column.method_10263() != at.method_10263() || column.method_10260() != at.method_10260()) && (column.method_10263() != landing.method_10263() || column.method_10260() != landing.method_10260())) {
                  worst = Math.max(worst, depth(level, column, takeoff));
               }
            }
         }

         if (worst >= (double)15.0F) {
            return (double)120.0F;
         } else {
            return worst >= (double)5.0F ? (double)40.0F : (double)0.0F;
         }
      }
   }

   private static double depth(class_1922 level, class_2338 column, double from) {
      for(int drop = 0; drop <= 16; ++drop) {
         class_2338 cell = new class_2338(column.method_10263(), (int)Math.floor(from) - drop, column.method_10260());
         if (!Terrain.passable(level, cell)) {
            return Math.max((double)0.0F, from - ((double)cell.method_10264() + (double)1.0F));
         }
      }

      return (double)15.0F;
   }

   private static double maxReach(double rise, Body body) {
      return rise > (double)1.25F ? (double)0.0F : airSpeed(body) * airSteps(jumpTicks(rise), rise) + 0.7 + 0.7 - (double)0.25F;
   }

   public static double airSpeed(Body body) {
      return body.airKeep() / body.walkCost();
   }

   private static double honestReach(class_1922 level, class_2338 at, class_2338 cell, double rise, double travel, Body body) {
      if (rise > (double)1.25F) {
         return (double)0.0F;
      } else {
         double half = body.width() / (double)2.0F;
         double ux = (double)(cell.method_10263() - at.method_10263()) / travel;
         double uz = (double)(cell.method_10260() - at.method_10260()) / travel;
         double takeoff = Terrain.footingReach(level, at, ux, uz);
         double landing = Terrain.footingReach(level, cell, -ux, -uz);
         return airSpeed(body) * airSteps(jumpTicks(rise), rise) + Math.max((double)0.0F, takeoff + half - 0.1) + Math.max((double)0.0F, landing + half - 0.1) - (double)0.25F;
      }
   }

   private static void straight(class_1922 level, class_2338 at, class_2350 side, Body body, List<Move> out) {
      class_2338 ahead = at.method_10093(side);
      if (!Terrain.climbSafe(level, at) && !Terrain.climbSafe(level, ahead)) {
         if (!Terrain.door(level, ahead) && !Terrain.door(level, at) && !Terrain.shutGate(level, ahead) && !Terrain.shutGate(level, at)) {
            if (Terrain.standable(level, ahead, body.height()) && headroom(level, at, ahead, body)) {
               offer(out, classify(level, at, ahead, side, body, body.walkCost(), Move.Kind.WALK));
               stair(level, at, ahead, side, body, out);
            } else {
               class_2338 up = ahead.method_10084();
               if (Terrain.standable(level, up, body.height()) && Terrain.fits(level, at.method_10084(), body.height())) {
                  if (Terrain.door(level, up) || Terrain.shutGate(level, up)) {
                     door(level, at, up, side, body, out);
                     return;
                  }

                  Move step = headroom(level, at, up, body) ? classify(level, at, up, side, body, body.walkCost(), Move.Kind.WALK) : null;
                  if (step != null) {
                     out.add(step);
                  }
               }

               if (Terrain.fits(level, ahead, body.height())) {
                  descend(level, at, ahead, side, body, out);
               } else {
                  dig(level, at, ahead, side, body, out);
                  stair(level, at, ahead, side, body, out);
               }
            }
         } else {
            if (!door(level, at, ahead, side, body, out)) {
               descend(level, at, ahead, side, body, out);
               dig(level, at, ahead, side, body, out);
               stair(level, at, ahead, side, body, out);
            }

         }
      } else {
         rungStep(level, at, ahead, side, body, out);
      }
   }

   private static boolean door(class_1922 level, class_2338 at, class_2338 ahead, class_2350 side, Body body, List<Move> out) {
      boolean mechAhead = Terrain.mechNear(level, ahead);
      boolean mechAt = Terrain.mechNear(level, at);
      double toll = doorToll(level, at, at.method_10093(side.method_10153()), side, false, body.width()) + doorToll(level, ahead, at, side, true, body.width());
      if (toll >= (double)1000000.0F) {
         return false;
      } else {
         class_1922 room = level;
         if (mechAhead || mechAt) {
            Set<class_2338> off = new HashSet(4);
            if (mechAhead) {
               off.add(ahead);
               off.add(ahead.method_10084());
            }

            if (mechAt) {
               off.add(at);
               off.add(at.method_10084());
            }

            room = new Carved(level, off);
         }

         if (Terrain.standable(room, ahead, body.height()) && headroom(room, at, ahead, body)) {
            double bank = bankToll(level, at, ahead);
            if (bank >= (double)1000000.0F) {
               return false;
            } else if (bank == (double)0.0F && Math.abs(rise(level, at, ahead)) > body.stepHeight()) {
               return false;
            } else {
               out.add(new Move(at, ahead, body.walkCost() + toll + bank, Move.Kind.DOOR));
               return true;
            }
         } else {
            return false;
         }
      }
   }

   private static double doorToll(class_1922 level, class_2338 cell, class_2338 from, class_2350 side, boolean entering, double width) {
      if (Terrain.shutGate(level, cell)) {
         return entering ? (double)6.0F : (double)0.0F;
      } else if (!Terrain.door(level, cell)) {
         return (double)0.0F;
      } else if (!Terrain.doorBars(level, cell, side, entering, width)) {
         return (double)0.0F;
      } else {
         class_2338 mech = Terrain.mechPos(level, cell, from);
         if (mech != null) {
            return Terrain.plate(level.method_8320(mech)) ? (double)0.0F : (double)6.0F;
         } else {
            class_2680 state = level.method_8320(cell);
            return Terrain.openableDoor(state) && Terrain.shut(state) ? (double)6.0F : (double)1000000.0F;
         }
      }
   }

   public static void setFear(double ticks) {
      fear = ticks;
   }

   public static void setFearOnEntry(boolean once) {
      fearOnEntry = once;
   }

   public static void setDetour(double blocks) {
      detour = blocks;
   }

   public static void resetFear() {
      fear = (double)40.0F;
      fearOnEntry = true;
      detour = (double)30.0F;
   }

   private static double entryToll(class_1922 level, class_2338 from, class_2338 to, Body body) {
      return fearOnEntry && !Terrain.wet(level, from) && Terrain.wet(level, to) ? detour * body.walkCost() : (double)0.0F;
   }

   private static double swimCost(class_1922 level, class_2338 from, class_2338 to) {
      if (ТЕЧЕНИЕ_ВДОЛЬ_ХОДА) {
         boolean глубоко = Terrain.wet(level, to.method_10074());
         double своя = глубоко ? (double)5.0F : 8.77;
         class_243 ток = Terrain.sweep(level, from).method_1019(Terrain.sweep(level, to));
         double ddx = (double)(to.method_10263() - from.method_10263());
         double ddz = (double)(to.method_10260() - from.method_10260());
         double путь = Math.sqrt(ddx * ddx + ddz * ddz);
         if (!(ток.method_1027() < 1.0E-6) && !(путь < 1.0E-6)) {
            double вдоль = (ddx * ток.field_1352 + ddz * ток.field_1350) / (путь * ток.method_1033());
            double k = ДОЛЯ_ТЕЧЕНИЯ * 0.014 / (глубоко ? 0.02 : 0.0114);
            return своя / Math.max(0.2, (double)1.0F + k * вдоль);
         } else {
            return своя;
         }
      } else {
         class_243 flow = Terrain.sweep(level, to);
         if (flow.method_1027() < 1.0E-6) {
            return Terrain.wet(level, to.method_10074()) ? (double)5.0F : 8.77;
         } else {
            double dx = (double)(to.method_10263() - from.method_10263());
            double dz = (double)(to.method_10260() - from.method_10260());
            double way = Math.sqrt(dx * dx + dz * dz);
            if (way < 1.0E-6) {
               return (double)5.0F * слабее(2.23);
            } else {
               double cos = (dx * flow.field_1352 + dz * flow.field_1350) / (way * flow.method_1033());
               return (double)5.0F * слабее(Math.abs(cos) >= (double)0.5F ? 2.23 : 2.94);
            }
         }
      }
   }

   private static double wetExtra(class_1922 level, class_2338 from, class_2338 to, Body body) {
      boolean here = Terrain.wet(level, from);
      boolean there = Terrain.wet(level, to);
      if (!here && !there) {
         return (double)0.0F;
      } else if (fearOnEntry) {
         double honest = swimCost(level, from, to) - body.walkCost();
         return honest >= (double)1000000.0F ? (double)1000000.0F : (here && there ? honest : honest / (double)2.0F) + подСтрую(level, to);
      } else {
         double dearer = swimCost(level, from, to) + fear - body.walkCost();
         if (dearer >= (double)1000000.0F) {
            return (double)1000000.0F;
         } else {
            return here && there ? dearer + подСтрую(level, to) : dearer / (double)2.0F + подСтрую(level, to);
         }
      }
   }

   private static double подСтрую(class_1922 level, class_2338 to) {
      return ВОДА_ЧИНИТЬ && Terrain.wet(level, to) && Terrain.wet(level, to.method_10084()) && !Terrain.wet(level, to.method_10074()) ? (double)10.0F : (double)0.0F;
   }

   private static double bankToll(class_1922 level, class_2338 from, class_2338 to) {
      if (Terrain.wet(level, from) && !Terrain.wet(level, to)) {
         double rise = Terrain.footHeight(level, to) - Terrain.footHeight(level, from);
         if (rise <= 0.2) {
            return (double)5.0F;
         } else {
            return rise <= 1.2 ? (double)5.0F : (double)1000000.0F;
         }
      } else {
         return (double)0.0F;
      }
   }

   private static boolean trapped(class_1922 level, class_2338 from, class_2338 to) {
      return bankToll(level, from, to) >= (double)1000000.0F;
   }

   private static void rungStep(class_1922 level, class_2338 at, class_2338 ahead, class_2350 side, Body body, List<Move> out) {
      if (!Terrain.climbSafe(level, at) || Terrain.climbTop(level, at) || Terrain.climbFoot(level, at)) {
         if (Terrain.standable(level, ahead, body.height()) && headroom(level, at, ahead, body)) {
            if (!(Math.abs(rise(level, at, ahead)) > body.stepHeight())) {
               out.add(new Move(at, ahead, body.walkCost() + (double)6.0F + perch(level, ahead), Move.Kind.LADDER));
            }
         }
      }
   }

   private static void descend(class_1922 level, class_2338 at, class_2338 ahead, class_2350 side, Body body, List<Move> out) {
      for(int depth = 1; depth <= 16; ++depth) {
         class_2338 below = ahead.method_10087(depth);
         class_2680 state = level.method_8320(below);
         if (Terrain.standable(level, below, body.height(), state)) {
            if ((double)depth > (double)3.0F && !Terrain.wet(state)) {
               return;
            }

            if (headroom(level, at, below, body)) {
               offer(out, classify(level, at, below, side, body, body.walkCost(), Move.Kind.WALK));
            }

            return;
         }

         if (!Terrain.passable(level, below, state)) {
            return;
         }
      }

   }

   private static void column(class_1922 level, class_2338 at, double low, double high, List<class_2338> out) {
      for(int y = (int)Math.floor(low); y <= (int)Math.floor(high); ++y) {
         class_2338 cell = new class_2338(at.method_10263(), y, at.method_10260());
         if (Terrain.intrudes(level, cell, low, high)) {
            out.add(cell);
         }
      }

      twins(level, out);
   }

   private static void twins(class_1922 level, List<class_2338> out) {
      for(int i = out.size() - 1; i >= 0; --i) {
         class_2338 twin = Terrain.doorTwin(level, (class_2338)out.get(i));
         if (twin != null && !out.contains(twin)) {
            out.add(twin);
         }
      }

   }

   private static double clearing(class_1922 level, class_2338 at, double low, double high, Digging digs) {
      List<class_2338> blocked = new ArrayList(3);
      column(level, at, low, high, blocked);
      double price = (double)0.0F;

      for(class_2338 cell : blocked) {
         class_2338 twin = Terrain.doorTwin(level, cell);
         if (twin == null || blocked.indexOf(twin) >= blocked.indexOf(cell)) {
            double ticks = price(level, cell, digs);
            if (ticks >= (double)1000000.0F) {
               return (double)1000000.0F;
            }

            price += ticks;
         }
      }

      return price + fallen(level, blocked, digs);
   }

   private static double price(class_1922 level, class_2338 cell, Digging digs) {
      class_2680 state = level.method_8320(cell);
      if (Terrain.leaky(level, cell, state)) {
         return (double)1000000.0F;
      } else if (!digs.lets(cell, state)) {
         return (double)1000000.0F;
      } else {
         double ticks = Breaking.ticks(level, cell, state, digs.kit().best(state), digs.mining(), digs.haste(), true);
         return ticks >= (double)1000000.0F ? ticks : ticks + tax(state);
      }
   }

   private static double fallen(class_1922 level, List<class_2338> cells, Digging digs) {
      double price = (double)0.0F;

      for(class_2338 cell : cells) {
         class_2338 up = cell.method_10084();
         if (!cells.contains(up)) {
            for(int i = 0; i < 32; ++i) {
               class_2680 state = level.method_8320(up);
               if (!(state.method_26204() instanceof class_2346)) {
                  break;
               }

               if (!digs.lets(up, state)) {
                  return (double)1000000.0F;
               }

               double ticks = Breaking.ticks(level, up, state, digs.kit().best(state), digs.mining(), digs.haste(), true);
               if (ticks >= (double)1000000.0F) {
                  return (double)1000000.0F;
               }

               price += ticks + tax(state);
               up = up.method_10084();
            }
         }
      }

      return price;
   }

   private static double tax(class_2680 state) {
      if (!state.method_26164(class_3481.field_25806) && !state.method_26164(class_3481.field_25807) && !state.method_26164(class_3481.field_28992) && !state.method_26164(class_3481.field_28993) && !state.method_26164(class_3481.field_29822) && !state.method_26164(class_3481.field_15466) && !state.method_26164(class_3481.field_29823) && !state.method_26164(class_3481.field_36265) && !state.method_26164(class_3481.field_15503) && !state.method_27852(class_2246.field_10255)) {
         return !state.method_26164(class_3481.field_29193) && !state.method_26164(class_3481.field_28988) && !state.method_26164(class_3481.field_29195) && !state.method_26164(class_3481.field_23062) && !state.method_26164(class_3481.field_28990) && !state.method_26164(class_3481.field_28991) && !state.method_26164(class_3481.field_28989) && !state.method_26164(class_3481.field_29194) ? (double)30.0F : (double)2.0F;
      } else {
         return (double)2.0F;
      }
   }

   public static void broken(class_1922 level, class_2338 from, class_2338 to, double height, List<class_2338> out) {
      broken(level, from, to, height, 0.6, Move.Kind.WALK, out);
   }

   public static void broken(class_1922 level, class_2338 from, class_2338 to, double height, double width, Move.Kind kind, List<class_2338> out) {
      if (kind != Move.Kind.DRY_SHAFT) {
         if (kind != Move.Kind.DOOR) {
            if (kind == Move.Kind.LADDER) {
               rungBlocked(level, from, from, to, height, out);
            } else if (kind != Move.Kind.JUMP && kind != Move.Kind.DROP) {
               if (to.method_10264() < from.method_10264()) {
                  column(level, to, Terrain.footHeight(level, to), Terrain.footHeight(level, from) + height, out);
               } else {
                  double floor = Terrain.footHeight(level, to);
                  column(level, to, floor, floor + height, out);
                  if (to.method_10264() > from.method_10264()) {
                     column(level, from, floor, floor + height, out);
                  }

               }
            } else {
               if (kind == Move.Kind.JUMP) {
                  corridor(level, from, to, height, width, out);
               } else {
                  slide(level, from, to, height, width, out);
               }

               landing(level, to, height, out);
            }
         }
      } else {
         if (level.method_8320(from).method_26215() && level.method_8320(from.method_10084()).method_26215()) {
            for(class_2338 cell = from.method_10074(); cell.method_10264() >= to.method_10264(); cell = cell.method_10074()) {
               if (!level.method_8320(cell).method_26220(level, cell).method_1110()) {
                  out.add(cell);
                  break;
               }
            }
         }

      }
   }

   private static void landing(class_1922 level, class_2338 to, double height, List<class_2338> out) {
      if (!Terrain.door(level, to) && !Terrain.shutGate(level, to) && !Terrain.climbable(level, to)) {
         class_1922 after = (class_1922)(out.isEmpty() ? level : new Carved(level, Set.copyOf(out)));
         if (!Terrain.standable(after, to, height)) {
            List<class_2338> lift = new ArrayList(3);
            column(after, to, (double)to.method_10264(), (double)to.method_10264() + height, lift);

            for(class_2338 each : lift) {
               if (!out.contains(each)) {
                  out.add(each);
               }
            }

         }
      }
   }

   private static void climb(class_1922 level, class_2338 at, class_2350 side, Body body, List<Move> out) {
      Digging digs = body.digging();
      if (digs.allowed()) {
         if (!Terrain.climbable(level, at)) {
            class_2338 ahead = at.method_10093(side);
            class_2338 up = ahead.method_10084();
            if (Terrain.supported(level, up)) {
               double floor = Terrain.footHeight(level, up);
               double head = floor + body.height();
               double price = clearing(level, at, floor, head, digs);
               if (!(price >= (double)1000000.0F)) {
                  double there = clearing(level, up, floor, head, digs);
                  if (!(there >= (double)1000000.0F)) {
                     price += there;
                     if (!(price <= (double)0.0F)) {
                        double rise = floor - Terrain.footHeight(level, at);
                        if (!(rise > (double)1.25F)) {
                           double cost = body.walkCost() + price + (rise > body.stepHeight() ? body.jumpCost() : (double)0.0F);
                           out.add(new Move(at, up, cost, Move.Kind.ASCEND));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void dig(class_1922 level, class_2338 at, class_2338 ahead, class_2350 side, Body body, List<Move> out) {
      Digging digs = body.digging();
      if (digs.allowed()) {
         if (Terrain.supported(level, ahead)) {
            double floor = Terrain.footHeight(level, ahead);
            double price = clearing(level, ahead, floor, floor + body.height(), digs);
            if (!(price >= (double)1000000.0F) && !(price <= (double)0.0F)) {
               double rise = floor - Terrain.footHeight(level, at);
               if (!(rise > (double)1.25F)) {
                  double wet = intoWater(level, at, ahead, body);
                  if (!(wet >= (double)1000000.0F)) {
                     double cost = body.walkCost() + price + wet + (rise > body.stepHeight() ? body.jumpCost() : (double)0.0F);
                     out.add(new Move(at, ahead, cost, Move.Kind.DIG));
                  }
               }
            }
         } else {
            for(int depth = 1; depth <= 3; ++depth) {
               class_2338 below = ahead.method_10087(depth);
               if (!Terrain.passable(level, below)) {
                  return;
               }

               if (Terrain.supported(level, below)) {
                  double price = clearing(level, below, Terrain.footHeight(level, below), Terrain.footHeight(level, at) + body.height(), digs);
                  if (!(price >= (double)1000000.0F) && !(price <= (double)0.0F)) {
                     offer(out, digging(classify(level, at, below, side, body, body.walkCost() + price, Move.Kind.WALK)));
                     return;
                  }

                  return;
               }
            }

         }
      }
   }

   private static void stair(class_1922 level, class_2338 at, class_2338 ahead, class_2350 side, Body body, List<Move> out) {
      Digging digs = body.digging();
      if (digs.allowed()) {
         class_2338 step = ahead.method_10074();
         if (!Terrain.passable(level, step)) {
            if (Terrain.supported(level, step)) {
               List<class_2338> lift = new ArrayList(3);
               column(level, step, (double)step.method_10264(), Terrain.footHeight(level, at) + body.height(), lift);
               if (!lift.isEmpty()) {
                  double price = (double)0.0F;

                  for(class_2338 cell : lift) {
                     if (!reachable(at, cell, body)) {
                        return;
                     }

                     double ticks = price(level, cell, digs);
                     if (ticks >= (double)1000000.0F) {
                        return;
                     }

                     price += ticks;
                  }

                  price += fallen(level, lift, digs);
                  if (!(price >= (double)1000000.0F)) {
                     class_1922 after = new Carved(level, Set.copyOf(lift));
                     if (Terrain.standable(after, step, body.height())) {
                        Move made = classify(after, at, step, side, body, body.walkCost() + price, Move.Kind.WALK);
                        if (made != null) {
                           out.add(digging(made).breaking(lift));
                        }

                     }
                  }
               }
            }
         }
      }
   }

   private static void underfoot(class_1922 level, class_2338 at, Body body, List<Move> out) {
      Digging digs = body.digging();
      if (digs.underfoot()) {
         class_2338 floor = at.method_10074();
         if (!Terrain.passable(level, floor)) {
            double ticks = price(level, floor, digs);
            if (!(ticks >= (double)1000000.0F)) {
               if (digs.allowed() || !(ticks > (double)30.0F) || digs.own().contains(floor)) {
                  if (digs.allowed() || digs.own().contains(floor) || простор(level, floor)) {
                     if (Terrain.standable(new Carved(level, Set.of(floor)), floor, body.height())) {
                        out.add((new Move(at, floor, body.walkCost() + ticks + (double)30.0F * body.walkCost(), Move.Kind.DIG)).breaking(List.of(floor)));
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean простор(class_1922 level, class_2338 cell) {
      for(class_2350 side : class_2353.field_11062) {
         class_2338 рядом = cell.method_10093(side);
         if (Terrain.passable(level, рядом) || level.method_8320(рядом).method_26164(class_3481.field_15503)) {
            return true;
         }
      }

      return false;
   }

   private static Move digging(Move move) {
      return move == null ? null : new Move(move.from(), move.to(), move.cost(), Move.Kind.DIG);
   }

   private static void diagonals(class_1922 level, class_2338 at, Body body, List<Move> out) {
      for(class_2350 first : class_2353.field_11062) {
         class_2350 second = first.method_10170();
         class_2338 corner = at.method_10093(first).method_10093(second);
         if (!Terrain.door(level, corner) && !Terrain.door(level, at) && !Terrain.door(level, at.method_10093(first)) && !Terrain.door(level, at.method_10093(second)) && !Terrain.shutGate(level, corner) && !Terrain.shutGate(level, at.method_10093(first)) && !Terrain.shutGate(level, at.method_10093(second)) && !Terrain.climbable(level, corner) && !Terrain.climbable(level, at) && !trapped(level, at, corner) && Terrain.standable(level, corner, body.height()) && Terrain.fits(level, at.method_10093(first), body.height()) && Terrain.fits(level, at.method_10093(second), body.height()) && !(Math.abs(rise(level, at, corner)) > body.stepHeight()) && headroom(level, at, corner, body)) {
            out.add(new Move(at, corner, body.diagonalCost() + wetExtra(level, at, corner, body) * 1.4142 + entryToll(level, at, corner, body), Move.Kind.DIAGONAL));
         }
      }

   }

   private static void offer(List<Move> out, Move move) {
      if (move != null) {
         out.add(move);
      }

   }

   private static double rise(class_1922 level, class_2338 from, class_2338 to) {
      return Terrain.footHeight(level, to) - Terrain.footHeight(level, from);
   }

   private static boolean headroom(class_1922 level, class_2338 from, class_2338 to, Body body) {
      return Terrain.enters(level, to, Terrain.footHeight(level, from) + body.height()) && Terrain.enters(level, from, Terrain.footHeight(level, to) + body.height());
   }

   private static Move classify(class_1922 level, class_2338 from, class_2338 to, class_2350 side, Body body, double base, Move.Kind flat) {
      if (trapped(level, from, to)) {
         return null;
      } else {
         double narrow = perch(level, to) + wetExtra(level, from, to, body) + entryToll(level, from, to, body);
         double rise = rise(level, from, to);
         double bank = bankToll(level, from, to);
         if (bank > (double)0.0F) {
            return new Move(from, to, base + narrow + bank, flat);
         } else if (rise > body.stepHeight()) {
            class_2338 support = Terrain.support(level, to);
            double lip = (double)support.method_10264() + Terrain.edgeHeight(level, support, side.method_10153());
            double climb = lip - Terrain.footHeight(level, from);
            if (climb <= body.stepHeight()) {
               return new Move(from, to, base + narrow, flat);
            } else {
               return climb > (double)1.25F ? null : new Move(from, to, base + body.jumpCost() + narrow, Move.Kind.ASCEND);
            }
         } else if (rise < -body.stepHeight()) {
            return -rise > (double)3.0F && !Terrain.wet(level, to) ? null : new Move(from, to, Math.max(base, fallTicks(-rise)) + narrow, Move.Kind.DESCEND);
         } else {
            return new Move(from, to, base + narrow, flat);
         }
      }
   }

   public static double fallAfter(double ticks) {
      double sum = (double)0.0F;
      int whole = (int)Math.floor(ticks);

      for(int t = 1; t <= whole && t < 200; ++t) {
         sum += (Math.pow(0.98, (double)t) - (double)1.0F) * -3.92;
      }

      double rest = ticks - (double)whole;
      if (rest > (double)0.0F && whole < 200) {
         sum += rest * (Math.pow(0.98, (double)(whole + 1)) - (double)1.0F) * -3.92;
      }

      return sum;
   }

   public static double fallTicks(double blocks) {
      if (blocks <= (double)0.0F) {
         return (double)0.0F;
      } else {
         double left = blocks;

         int ticks;
         double perTick;
         for(ticks = 0; ticks < 200; left -= perTick) {
            ++ticks;
            perTick = (Math.pow(0.98, (double)ticks) - (double)1.0F) * -3.92;
            if (left <= perTick) {
               return (double)(ticks - 1) + left / perTick;
            }
         }

         return (double)ticks;
      }
   }

   public static record Digging(boolean allowed, class_1799 tool, double mining, double haste, Tools kit, Only only, boolean underfoot, boolean shaft, Set<class_2338> own, Set<class_2338> чужое) {
      public static final Digging NO;

      public Digging(boolean allowed, class_1799 tool, double mining, double haste, Tools kit, Only only, boolean underfoot, boolean shaft, Set<class_2338> own) {
         this(allowed, tool, mining, haste, kit, only, underfoot, shaft, own, Set.of());
      }

      public Digging(boolean allowed, class_1799 tool, double mining, double haste, Tools kit, Only only, boolean underfoot, boolean shaft) {
         this(allowed, tool, mining, haste, kit, only, underfoot, shaft, Set.of());
      }

      public Digging(boolean allowed, class_1799 tool, double mining, double haste, Tools kit, Only only, boolean underfoot) {
         this(allowed, tool, mining, haste, kit, only, underfoot, false);
      }

      public Digging(boolean allowed, class_1799 tool, double mining, double haste, Tools kit, Only only) {
         this(allowed, tool, mining, haste, kit, only, false);
      }

      public Digging(boolean allowed, class_1799 tool, double mining, double haste, Tools kit) {
         this(allowed, tool, mining, haste, kit, Only.ANY);
      }

      public Digging(boolean allowed, class_1799 tool, double mining, double haste) {
         this(allowed, tool, mining, haste, tool.method_7960() ? Tools.BARE : Tools.of(List.of(tool), mining));
      }

      public Digging withShaft() {
         return new Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, this.underfoot, true, this.own, this.чужое);
      }

      public Digging underfootOnly() {
         return new Digging(false, this.tool, this.mining, this.haste, this.kit, this.only, true, this.shaft, this.own, this.чужое);
      }

      public Digging lastResort() {
         return new Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, true, this.shaft, this.own, this.чужое);
      }

      public Digging only(Only what) {
         return new Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, what, this.underfoot, this.shaft, this.own, this.чужое);
      }

      public Digging own(Collection<class_2338> cells) {
         return new Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, this.underfoot, this.shaft, Set.copyOf(cells), this.чужое);
      }

      public Digging чужое(Collection<class_2338> cells) {
         return new Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, this.underfoot, this.shaft, this.own, Set.copyOf(cells));
      }

      public boolean lets(class_2338 cell, class_2680 state) {
         return !this.чужое.contains(cell) && (this.only.lets(state) || this.own.contains(cell));
      }

      static {
         NO = new Digging(false, class_1799.field_8037, (double)0.0F, (double)1.0F);
      }
   }

   public static enum Only {
      ANY,
      NATURE,
      МЯГКОЕ;

      public boolean lets(class_2680 state) {
         boolean var10000;
         switch (this.ordinal()) {
            case 0 -> var10000 = true;
            case 1 -> var10000 = Terrain.natural(state);
            case 2 -> var10000 = state.method_26164(class_3481.field_29822) || state.method_26164(class_3481.field_15466) || state.method_27852(class_2246.field_10255) || state.method_27852(class_2246.field_43227) || state.method_27852(class_2246.field_10460);
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      }

      // $FF: synthetic method
      private static Only[] $values() {
         return new Only[]{ANY, NATURE, МЯГКОЕ};
      }
   }

   public static record Laying(boolean allowed, class_1799 brick, class_2680 state, int stock, boolean careful) {
      public static final Laying NO;

      public Laying(boolean allowed, class_1799 brick, class_2680 state, int stock) {
         this(allowed, brick, state, stock, false);
      }

      public Laying(boolean allowed, class_1799 brick, class_2680 state) {
         this(allowed, brick, state, Integer.MAX_VALUE);
      }

      public Laying cautious() {
         return new Laying(this.allowed, this.brick, this.state, this.stock, true);
      }

      static {
         NO = new Laying(false, class_1799.field_8037, (class_2680)null, 0);
      }
   }

   public static record Body(double walkCost, double stepHeight, double height, boolean canJump, double width, boolean honest, double airKeep, Digging digging, Laying laying, boolean fearsWater, boolean hops, Danger danger) {
      public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, boolean honest, double airKeep, Digging digging, Laying laying, boolean fearsWater, boolean hops) {
         this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, laying, fearsWater, hops, Danger.NONE);
      }

      public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, boolean honest, double airKeep, Digging digging, Laying laying) {
         this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, laying, false);
      }

      public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, boolean honest, double airKeep, Digging digging, Laying laying, boolean fearsWater) {
         this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, laying, fearsWater, false);
      }

      public Body(double walkCost, double stepHeight, double height, boolean canJump, double width) {
         this(walkCost, stepHeight, height, canJump, width, false, 0.818, Digging.NO, Laying.NO);
      }

      public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, double airKeep) {
         this(walkCost, stepHeight, height, canJump, width, false, airKeep, Digging.NO, Laying.NO);
      }

      public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, boolean honest, double airKeep, Digging digging) {
         this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, Laying.NO);
      }

      public Body danger(Danger with) {
         return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, this.honest, this.airKeep, this.digging, this.laying, this.fearsWater, this.hops, with);
      }

      public Body digging(Digging with) {
         return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, this.honest, this.airKeep, with, this.laying, this.fearsWater, this.hops, this.danger);
      }

      public Body laying(Laying with) {
         return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, this.honest, this.airKeep, this.digging, with, this.fearsWater, this.hops, this.danger);
      }

      public Body jumping() {
         return new Body(this.walkCost, this.stepHeight, this.height, true, this.width, this.honest, this.airKeep, this.digging, this.laying, this.fearsWater, this.hops, this.danger);
      }

      public Body afraidOfWater() {
         return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, this.honest, this.airKeep, this.digging, this.laying, true, this.hops, this.danger);
      }

      public Body hopping() {
         return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, this.honest, this.airKeep, this.digging, this.laying, this.fearsWater, true, this.danger);
      }

      public Body honestly() {
         return new Body(this.walkCost, this.stepHeight, this.height, this.canJump, this.width, true, this.airKeep, this.digging, this.laying, this.fearsWater, this.hops, this.danger);
      }

      public double jumpCost() {
         return (double)3.0F;
      }

      public double diagonalCost() {
         return this.walkCost * 1.4142;
      }
   }
}
