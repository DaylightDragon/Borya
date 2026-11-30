package net.donila.friend.fabric.move;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import net.donila.friend.move.Snapshot;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3486;

public final class Router {
   private static final int MAX_NODES = 10000;
   private static final int MAX_RADIUS = 512;
   private static final double[] GREED = new double[]{(double)1.5F, (double)2.0F, (double)2.5F, (double)3.0F, (double)4.0F, (double)5.0F, (double)10.0F};
   private static final double MIN_STEP = (double)5.0F;
   public static final int ДАЛЕКО = 200;
   static final double ПО_ЗЕМЛЕ_ДАЛЬШЕ = (double)32.0F;
   public static final int БЛИЗКО = 30;

   private Router() {
   }

   public static Route find(class_1922 level, class_2338 start, class_2338 goal, Moves.Body body) {
      return find(level, start, goal, body, (Watcher)null);
   }

   public static Route find(class_1922 level, class_2338 start, class_2338 goal, Moves.Body body, Watcher watcher) {
      Search search = begin(level, start, goal, body, watcher);
      search.grind();
      return search.route();
   }

   public static Search begin(class_1922 level, class_2338 start, class_2338 goal, Moves.Body body) {
      return begin(level, start, goal, body, (Watcher)null);
   }

   public static Search begin(class_1922 level, class_2338 start, class_2338 goal, Moves.Body body, Watcher watcher) {
      return new Search(level, start, goal, body, watcher);
   }

   private static Route build(Map<class_2338, Move> cameFrom, class_2338 start, class_2338 end, boolean reached, int visited, boolean exhausted, int clipped) {
      if (end.equals(start)) {
         return new Route(List.of(), reached, visited, exhausted, clipped);
      } else {
         List<Move> moves = new ArrayList();

         Move move;
         for(class_2338 at = end; !at.equals(start); at = move.from()) {
            move = (Move)cameFrom.get(at);
            if (move == null) {
               return new Route(List.of(), false, visited, exhausted, clipped);
            }

            moves.add(move);
         }

         Collections.reverse(moves);
         return new Route(moves, reached, visited, exhausted, clipped);
      }
   }

   private static boolean underwater(class_1922 level, class_2338 feet) {
      return level.method_8316(feet.method_10084()).method_15767(class_3486.field_15517);
   }

   private static Boolean открыто(Snapshot снимок, class_1922 here, class_2338 pos) {
      int верх = снимок.top(pos.method_10263(), pos.method_10260());
      return верх == Integer.MIN_VALUE ? null : pos.method_10264() + (here.method_8316(pos).method_15769() ? 0 : 1) >= верх;
   }

   private static double heuristic(class_2338 from, class_2338 to, Moves.Body body) {
      return Math.sqrt(from.method_10262(to)) * body.walkCost();
   }

   public static record Leap(class_2338 from, class_2338 to) {
   }

   public static final class Search {
      private final class_1922 level;
      private final class_2338 start;
      private final class_2338 goal;
      private final Moves.Body body;
      private final Watcher watcher;
      private final Map<class_2338, Double> best = new HashMap();
      private final Map<class_2338, Move> cameFrom = new HashMap();
      private final Set<class_2338> done = new HashSet();
      private final Map<class_2338, Set<class_2338>> carved = new HashMap();
      private final Map<class_2338, Set<class_2338>> laid = new HashMap();
      private final Map<class_2338, Set<class_2338>> drained = new HashMap();
      private final PriorityQueue<Step> queue = new PriorityQueue(Comparator.comparingDouble(Step::estimate));
      private final List<Move> moves = new ArrayList(12);
      private final List<class_2338> cells = new ArrayList(4);
      private class_2338 closest;
      private double closestDistance = Double.MAX_VALUE;
      private final class_2338[] aim;
      private final double[] aimScore;
      private final class_2338[] aimAny;
      private final double[] aimAnyScore;
      private class_2338 closestAny;
      private double closestAnyDistance;
      private final boolean поЗемле;
      private int радиусПоверху;
      private int visited;
      private int clipped;
      private int nodes;
      private Set<class_2338> sticky;
      private double stickyOff;
      private Set<Leap> avoid;
      private final Heat heat;
      private static final double LONG_LEAP = (double)2.5F;
      private boolean reached;
      private boolean over;
      private double pull;
      private Moves.Body spent;

      private boolean deepGap(class_1922 here, Move move) {
         class_2338 from = move.from();
         class_2338 to = move.to();
         double dx = (double)(to.method_10263() - from.method_10263());
         double dz = (double)(to.method_10260() - from.method_10260());
         if (Math.sqrt(dx * dx + dz * dz) < (double)2.5F) {
            return false;
         } else {
            int steps = (int)Math.ceil(Math.sqrt(dx * dx + dz * dz) * (double)2.0F);
            int y = Math.max(from.method_10264(), to.method_10264());

            for(int i = 1; i < steps; ++i) {
               double t = (double)i / (double)steps;
               class_2338 cell = class_2338.method_49637((double)from.method_10263() + (double)0.5F + dx * t, (double)y, (double)from.method_10260() + (double)0.5F + dz * t);
               if ((cell.method_10263() != from.method_10263() || cell.method_10260() != from.method_10260()) && (cell.method_10263() != to.method_10263() || cell.method_10260() != to.method_10260())) {
                  boolean дно = false;

                  for(int d = 1; d <= 4 && !дно; ++d) {
                     class_2338 под = cell.method_10087(d);
                     дно = !here.method_8320(под).method_26220(here, под).method_1110() || Terrain.wet(here, под);
                  }

                  if (!дно) {
                     return true;
                  }
               }
            }

            return false;
         }
      }

      private double overHeat(Move move) {
         if (move.kind() != Move.Kind.JUMP && move.kind() != Move.Kind.DROP) {
            return (double)0.0F;
         } else {
            class_2338 from = move.from();
            class_2338 to = move.to();
            double dx = (double)(to.method_10263() - from.method_10263());
            double dz = (double)(to.method_10260() - from.method_10260());
            int steps = (int)Math.ceil(Math.sqrt(dx * dx + dz * dz) * (double)2.0F);
            int y = Math.max(from.method_10264(), to.method_10264());
            class_2338 last = from;
            double sum = (double)0.0F;

            for(int i = 1; i < steps; ++i) {
               double t = (double)i / (double)steps;
               class_2338 cell = class_2338.method_49637((double)from.method_10263() + (double)0.5F + dx * t, (double)y, (double)from.method_10260() + (double)0.5F + dz * t);
               if (!cell.equals(last) && !cell.equals(to) && (cell.method_10263() != from.method_10263() || cell.method_10260() != from.method_10260())) {
                  last = cell;
                  sum += this.heat.toll(cell, this.body.walkCost());
               }
            }

            return sum;
         }
      }

      Search(class_1922 level, class_2338 start, class_2338 goal, Moves.Body body, Watcher watcher) {
         this.aim = new class_2338[Router.GREED.length];
         this.aimScore = new double[Router.GREED.length];
         this.aimAny = new class_2338[Router.GREED.length];
         this.aimAnyScore = new double[Router.GREED.length];
         this.closestAnyDistance = Double.MAX_VALUE;
         this.радиусПоверху = -2;
         this.nodes = 10000;
         this.sticky = Set.of();
         this.stickyOff = (double)1.0F;
         this.avoid = Set.of();
         this.pull = (double)1.0F;
         this.level = level;
         this.start = start;
         this.goal = goal;
         this.body = body;
         this.watcher = watcher;
         this.closest = start;
         this.closestAny = start;
         this.поЗемле = Math.hypot((double)(goal.method_10263() - start.method_10263()), (double)(goal.method_10260() - start.method_10260())) > (double)32.0F;
         this.heat = Heat.of(level);
         if (start.equals(goal)) {
            this.over = true;
         } else {
            this.best.put(start, (double)0.0F);
            this.carved.put(start, Set.of());
            this.laid.put(start, Set.of());
            this.drained.put(start, Set.of());
            this.queue.add(new Step(start, Router.heuristic(start, goal, body)));
            Arrays.fill(this.aimScore, Double.MAX_VALUE);
            Arrays.fill(this.aimAnyScore, Double.MAX_VALUE);
         }
      }

      public Search avoid(Set<Leap> banned) {
         this.avoid = banned;
         return this;
      }

      public Search sticky(Set<class_2338> cells, double off) {
         this.sticky = cells;
         this.stickyOff = off;
         return this;
      }

      public Search cap(int limit) {
         this.nodes = limit;
         return this;
      }

      public Search pull(double weight) {
         this.pull = weight;
         return this;
      }

      public boolean done() {
         return this.over;
      }

      public boolean reached() {
         return this.reached;
      }

      public int visited() {
         return this.visited;
      }

      public boolean grind() {
         return this.run(false, 0L);
      }

      public boolean think(double millis) {
         return this.run(true, System.nanoTime() + (long)(millis * (double)1000000.0F));
      }

      public boolean thinkUpTo(int cells) {
         if (this.over) {
            return true;
         } else {
            while(!this.queue.isEmpty() && this.visited < this.nodes && this.visited < cells) {
               if (this.open()) {
                  this.over = true;
                  this.reached = true;
                  return true;
               }
            }

            if (!this.queue.isEmpty() && this.visited < this.nodes) {
               return false;
            } else {
               this.over = true;
               return true;
            }
         }
      }

      private boolean run(boolean timed, long until) {
         if (this.over) {
            return true;
         } else {
            while(!this.queue.isEmpty() && this.visited < this.nodes) {
               if (timed && System.nanoTime() >= until) {
                  return false;
               }

               if (this.open()) {
                  this.over = true;
                  this.reached = true;
                  return true;
               }
            }

            this.over = true;
            return true;
         }
      }

      private boolean open() {
         Step step = (Step)this.queue.poll();
         if (!this.done.add(step.pos())) {
            return false;
         } else {
            ++this.visited;
            if (this.watcher != null) {
               Double paidHere = (Double)this.best.get(step.pos());
               this.watcher.opened(step.pos(), paidHere == null ? (double)0.0F : paidHere);
            }

            if (step.pos().equals(this.goal)) {
               return true;
            } else {
               double distance = Math.sqrt(step.pos().method_10262(this.goal));
               Set<class_2338> gone = (Set)this.carved.get(step.pos());
               Set<class_2338> put = (Set)this.laid.get(step.pos());
               Set<class_2338> dry = (Set)this.drained.get(step.pos());
               class_1922 here = this.view(gone, put, dry);
               if (!Terrain.climbable(this.level, step.pos()) && !Router.underwater(here, step.pos())) {
                  Double стоит = this.поЗемле ? (Double)this.best.get(step.pos()) : null;
                  double ближе = this.поЗемле ? Math.hypot((double)(step.pos().method_10263() - this.goal.method_10263()), (double)(step.pos().method_10260() - this.goal.method_10260())) + 1.0E-6 * (стоит == null ? (double)0.0F : стоит) : distance;
                  if (this.поверху(here, step.pos())) {
                     if (ближе < this.closestDistance) {
                        this.closestDistance = ближе;
                        this.closest = step.pos();
                     }

                     this.aimAt(step.pos(), distance, this.aim, this.aimScore);
                  }

                  if (ближе < this.closestAnyDistance) {
                     this.closestAnyDistance = ближе;
                     this.closestAny = step.pos();
                  }

                  this.aimAt(step.pos(), distance, this.aimAny, this.aimAnyScore);
               }

               if (!this.start.method_19771(step.pos(), (double)512.0F)) {
                  ++this.clipped;
                  return false;
               } else {
                  Moves.Body body = put.size() >= this.body.laying().stock() ? this.spent() : this.body;
                  this.moves.clear();
                  Moves.from(here, step.pos(), body, this.moves);
                  double paid = (Double)this.best.get(step.pos());

                  for(Move move : this.moves) {
                     this.relax(here, gone, put, dry, move, paid);
                  }

                  return false;
               }
            }
         }
      }

      private Moves.Body spent() {
         if (this.spent == null) {
            this.spent = this.body.laying(Moves.Laying.NO);
         }

         return this.spent;
      }

      public void pending(Set<class_2338> gone, Set<class_2338> put) {
         this.pending(gone, put, Set.of());
      }

      public void pending(Set<class_2338> gone, Set<class_2338> put, Set<class_2338> dry) {
         this.carved.put(this.start, Set.copyOf(gone));
         this.laid.put(this.start, Set.copyOf(put));
         this.drained.put(this.start, Set.copyOf(dry));
      }

      private class_1922 view(Set<class_2338> gone, Set<class_2338> put, Set<class_2338> dry) {
         if (gone.isEmpty() && put.isEmpty() && dry.isEmpty()) {
            return this.level;
         } else {
            class_2680 brick = this.body.laying().state();
            return new Carved(this.level, gone, put, brick != null ? brick : class_2246.field_10566.method_9564(), dry);
         }
      }

      private void relax(class_1922 here, Set<class_2338> gone, Set<class_2338> put, Set<class_2338> dry, Move move, double paid) {
         if (!this.done.contains(move.to())) {
            if (!this.body.laying().careful() || Moves.placed(move) == null || this.heat.body(move.to()) > 3) {
               if (!this.body.laying().careful() || move.kind() != Move.Kind.JUMP && move.kind() != Move.Kind.DROP || put == null || !put.contains(move.from().method_10074())) {
                  if (!this.body.laying().careful() || move.kind() != Move.Kind.JUMP || !this.deepGap(here, move)) {
                     if (this.avoid.isEmpty() || !this.avoid.contains(new Leap(move.from(), move.to()))) {
                        double cost = paid + move.cost() * (this.sticky.contains(move.to()) ? this.stickyOff : (double)1.0F) + this.heat.toll(move.to(), this.body.walkCost()) + this.body.danger().toll(move.to(), this.body.walkCost()) + this.overHeat(move);
                        Double known = (Double)this.best.get(move.to());
                        if (known == null || !(known <= cost)) {
                           Set<class_2338> after = gone;
                           List<class_2338> broken;
                           if (move.kind() != Move.Kind.JUMP && move.kind() != Move.Kind.DROP && move.kind() != Move.Kind.DRY_SHAFT) {
                              this.cells.clear();
                              Moves.broken(here, move.from(), move.to(), this.body.height(), this.body.width(), move.kind(), this.cells);
                              broken = this.cells;
                           } else {
                              broken = move.breaks();
                           }

                           if (!broken.isEmpty()) {
                              Set<class_2338> bigger = new HashSet(gone);

                              for(class_2338 cell : broken) {
                                 bigger.add(cell.method_10062());
                              }

                              after = bigger;
                           }

                           Set<class_2338> afterLaid = put;
                           class_2338 brick = Moves.placed(move);
                           if (brick != null) {
                              Set<class_2338> bigger = new HashSet(put);
                              bigger.add(brick.method_10062());
                              afterLaid = bigger;
                           }

                           Set<class_2338> afterDry = dry;
                           if (move.kind() == Move.Kind.DRY_SHAFT) {
                              Set<class_2338> bigger = new HashSet(afterLaid);
                              bigger.addAll(Moves.shaftWalls(here, move.from()));
                              afterLaid = bigger;
                              Set<class_2338> drier = new HashSet(dry);
                              drier.add(move.from().method_10062());
                              drier.add(move.from().method_10084().method_10062());
                              afterDry = drier;
                           }

                           if (after.isEmpty() && afterLaid.isEmpty() && afterDry.isEmpty() || Terrain.standable(this.view(after, afterLaid, afterDry), move.to(), this.body.height())) {
                              this.best.put(move.to(), cost);
                              this.cameFrom.put(move.to(), move);
                              this.carved.put(move.to(), after);
                              this.laid.put(move.to(), afterLaid);
                              this.drained.put(move.to(), afterDry);
                              this.queue.add(new Step(move.to(), cost + Router.heuristic(move.to(), this.goal, this.body) * this.pull));
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      public String candidates() {
         StringBuilder said = new StringBuilder();

         for(int i = 0; i < Router.GREED.length; ++i) {
            if (this.aim[i] != null) {
               if (said.length() > 0) {
                  said.append(" · ");
               }

               said.append(String.format(Locale.ROOT, "%.1f→%s %.0f", Router.GREED[i], this.aim[i].method_23854(), this.aimScore[i]));
            }
         }

         return said.length() == 0 ? "нет" : said.toString();
      }

      private void aimAt(class_2338 pos, double distance, class_2338[] aim, double[] aimScore) {
         double paid = (Double)this.best.get(pos);
         double left = distance * this.body.walkCost();

         for(int i = 0; i < Router.GREED.length; ++i) {
            double score = paid + Router.GREED[i] * left;
            if (score < aimScore[i]) {
               aimScore[i] = score;
               aim[i] = pos;
            }
         }

      }

      private boolean поверху(class_1922 here, class_2338 pos) {
         class_1922 var4 = this.level;
         if (!(var4 instanceof Snapshot снимок)) {
            return true;
         } else {
            if (this.радиусПоверху == -2) {
               this.радиусПоверху = Router.открыто(снимок, this.level, this.goal) == Boolean.FALSE ? 30 : 200;
            }

            long dx = (long)(pos.method_10263() - this.goal.method_10263());
            long dz = (long)(pos.method_10260() - this.goal.method_10260());
            if (dx * dx + dz * dz <= (long)this.радиусПоверху * (long)this.радиусПоверху) {
               return true;
            } else {
               Boolean открыто = Router.открыто(снимок, here, pos);
               return открыто == null || открыто;
            }
         }
      }

      public Route aiming() {
         if (this.reached) {
            return this.route();
         } else {
            for(class_2338[] концы : new class_2338[][]{this.aim, this.aimAny}) {
               for(int i = 0; i < Router.GREED.length; ++i) {
                  if (концы[i] != null && !(Math.sqrt(концы[i].method_10262(this.start)) <= (double)5.0F)) {
                     return Router.build(this.cameFrom, this.start, концы[i], false, this.visited, this.queue.isEmpty(), this.clipped);
                  }
               }
            }

            return new Route(List.of(), false, this.visited, this.queue.isEmpty(), this.clipped);
         }
      }

      public Route route() {
         if (this.start.equals(this.goal)) {
            return Route.NONE;
         } else {
            class_2338 end = this.reached ? this.goal : (this.closest.equals(this.start) ? this.closestAny : this.closest);
            return Router.build(this.cameFrom, this.start, end, this.reached, this.visited, this.queue.isEmpty(), this.clipped);
         }
      }
   }

   private static record Step(class_2338 pos, double estimate) {
   }

   public interface Watcher {
      void opened(class_2338 var1, double var2);
   }
}
