package net.donila.friend.fabric.move;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import net.donila.friend.move.Hazard;
import net.donila.friend.move.Router;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_3486;
import net.minecraft.class_3610;

public final class Escape {
   private static final int NODES = 800;
   private static final int RADIUS = 10;

   private Escape() {
   }

   public static Route find(class_1922 level, class_2338 start, Moves.Body body, Heat heat) {
      return find(level, start, body, heat, 5);
   }

   public static Route find(class_1922 level, class_2338 start, Moves.Body body, Hazard heat, int enough) {
      return find(level, start, body, heat, enough, 10, 800);
   }

   public static Route find(class_1922 level, class_2338 start, Moves.Body body, Hazard heat, int enough, int радиус, int клеток) {
      return find(level, start, body, heat, enough, радиус, клеток, Set.of());
   }

   public static Route find(class_1922 level, class_2338 start, Moves.Body body, Hazard heat, int enough, int радиус, int клеток, Set<Router.Leap> нельзя) {
      Moves.Body light = new Moves.Body(body.walkCost(), body.stepHeight(), body.height(), false, body.width(), body.honest(), body.airKeep(), Moves.Digging.NO, Moves.Laying.NO, false);
      Set<class_2338> burning = new HashSet();

      for(class_2338 cell : List.of(start, start.method_10084())) {
         if (Terrain.burning(level, cell) || level.method_8320(cell).method_27852(class_2246.field_10036) || level.method_8320(cell).method_27852(class_2246.field_22089) || Terrain.litCampfire(level.method_8320(cell))) {
            burning.add(cell.method_10062());
         }
      }

      if (!burning.isEmpty()) {
         for(class_2338 cell : class_2338.method_10097(start.method_10069(-3, -1, -3), start.method_10069(3, 2, 3))) {
            class_3610 fluid = level.method_8316(cell);
            boolean flowing = fluid.method_15767(class_3486.field_15518) && !fluid.method_15771();
            if (flowing || level.method_8320(cell).method_27852(class_2246.field_10036) || level.method_8320(cell).method_27852(class_2246.field_22089)) {
               burning.add(cell.method_10062());
            }
         }

         level = new Carved(level, burning);
      }

      PriorityQueue<Node> open = new PriorityQueue(Comparator.comparingDouble(Node::cost));
      Map<class_2338, Double> best = new HashMap();
      List<Move> moves = new ArrayList(16);
      Node first = new Node(start, (double)0.0F, (Node)null, (Move)null);
      open.add(first);
      best.put(start, (double)0.0F);
      int startHeat = heat.body(start);
      Node warmer = null;
      int warmerHeat = startHeat;
      int visited = 0;

      while(!open.isEmpty() && visited < клеток) {
         Node node = (Node)open.poll();
         if (!(node.cost() > (Double)best.get(node.pos()))) {
            ++visited;
            int here = heat.body(node.pos());
            if (node != first && here >= enough) {
               return route(node, visited);
            }

            if (node != first && here > warmerHeat) {
               warmer = node;
               warmerHeat = here;
            }

            moves.clear();
            Moves.from(level, node.pos(), light, moves);

            for(Move move : moves) {
               if (move.kind() != Move.Kind.JUMP && move.kind() != Move.Kind.DROP && (нельзя.isEmpty() || !нельзя.contains(new Router.Leap(move.from(), move.to()))) && start.method_19771(move.to(), (double)радиус)) {
                  double cost = node.cost() + move.cost() + heat.toll(move.to(), light.walkCost());
                  Double known = (Double)best.get(move.to());
                  if (known == null || !(known <= cost)) {
                     best.put(move.to(), cost);
                     open.add(new Node(move.to(), cost, node, move));
                  }
               }
            }
         }
      }

      return warmer == null ? Route.NONE : route(warmer, visited);
   }

   private static Route route(Node end, int visited) {
      List<Move> moves = new ArrayList();

      for(Node node = end; node.move() != null; node = node.parent()) {
         moves.add(node.move());
      }

      Collections.reverse(moves);
      return new Route(moves, true, visited, false, 0);
   }

   private static record Node(class_2338 pos, double cost, Node parent, Move move) {
   }
}
