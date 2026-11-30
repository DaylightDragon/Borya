package net.donila.friend.fabric.item;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.Slice;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.item.Recorder;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.move.Terrain;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1271;
import net.minecraft.class_1657;
import net.minecraft.class_1761;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1838;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2378;
import net.minecraft.class_238;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.class_5134;
import net.minecraft.class_5321;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.server.MinecraftServer;

public class ModItems {
   public static final class_1792 WAND;
   private static final class_5321<class_1761> TOOLS;
   public static final class_1792 MARKER;
   public static final class_1792 GAUGE;
   public static final class_1792 CHISEL;
   public static final class_1792 FRAME;
   public static final class_1792 STAMP;
   public static final class_1792 CALL;
   public static final class_1792 EXIT;
   public static final class_1792 RECORDER;

   public static void register() {
      ItemGroupEvents.modifyEntriesEvent(TOOLS).register((ItemGroupEvents.ModifyEntries)(entries) -> {
         entries.method_45421(WAND);
         entries.method_45421(MARKER);
         entries.method_45421(GAUGE);
         entries.method_45421(CHISEL);
         entries.method_45421(CALL);
         entries.method_45421(EXIT);
         entries.method_45421(RECORDER);
         entries.method_45421(STAMP);
         entries.method_45421(FRAME);
      });
   }

   static {
      WAND = (class_1792)class_2378.method_10230(class_7923.field_41178, McFriend.id("wand"), new Wand((new class_1792.class_1793()).method_7889(1)));
      TOOLS = class_5321.method_29179(class_7924.field_44688, class_2960.method_60656("tools_and_utilities"));
      MARKER = (class_1792)class_2378.method_10230(class_7923.field_41178, McFriend.id("marker"), new Marker((new class_1792.class_1793()).method_7889(1)));
      GAUGE = (class_1792)class_2378.method_10230(class_7923.field_41178, McFriend.id("gauge"), new Gauge((new class_1792.class_1793()).method_7889(1)));
      CHISEL = (class_1792)class_2378.method_10230(class_7923.field_41178, McFriend.id("chisel"), new Chisel((new class_1792.class_1793()).method_7889(1)));
      FRAME = (class_1792)class_2378.method_10230(class_7923.field_41178, McFriend.id("frame"), new Frame((new class_1792.class_1793()).method_7889(1)));
      STAMP = (class_1792)class_2378.method_10230(class_7923.field_41178, McFriend.id("stamp"), new Stamp((new class_1792.class_1793()).method_7889(1)));
      CALL = (class_1792)class_2378.method_10230(class_7923.field_41178, McFriend.id("call"), new Call((new class_1792.class_1793()).method_7889(1)));
      EXIT = (class_1792)class_2378.method_10230(class_7923.field_41178, McFriend.id("exit"), new Exit((new class_1792.class_1793()).method_7889(1)));
      RECORDER = (class_1792)class_2378.method_10230(class_7923.field_41178, McFriend.id("recorder"), new Recorder((new class_1792.class_1793()).method_7889(1)));
   }

   public static class Wand extends class_1792 {
      private static final double SEARCH = (double)256.0F;
      private static final int LOG_MOVES = 80;
      private static final Map<UUID, class_2338> STARTS = new HashMap();
      private static final Map<UUID, Plan> PLANS = new HashMap();
      private static float millis;
      private static int cells;

      public static class_2338[] lastPair(class_1657 player) {
         Plan plan = (Plan)PLANS.get(player.method_5667());
         return plan == null ? null : new class_2338[]{plan.from(), plan.to()};
      }

      public static void watchTools(MinecraftServer server) {
         for(class_3222 player : server.method_3760().method_14571()) {
            Plan plan = (Plan)PLANS.get(player.method_5667());
            if (plan != null) {
               class_1799 now = player.method_6079();
               double mining = player.method_45325(class_5134.field_51581);
               if (now.method_7909() != plan.tool() || !(Math.abs(mining - plan.mining()) < 1.0E-6)) {
                  replan(player, plan.from(), plan.to());
               }
            }
         }

      }

      private static void replan(class_3222 player, class_2338 from, class_2338 to) {
         long began = System.nanoTime();
         Found found = plan((class_1657)player, (class_2338)from, to);
         double ms = (double)(System.nanoTime() - began) / (double)1000000.0F;
         Route route = found.route();
         remember(player, from, to);
         draw(player, from, to, route);
         class_1799 tool = player.method_6079();
         player.method_7353(class_2561.method_43470(String.format("[%s · %s] %d ходов, цена %.0f тиков", tool.method_7960() ? "рукой" : tool.method_7964().getString(), found.run() ? "бегом" : "шагом", route.size(), route.cost())), true);
         McFriend.LOGGER.info("Указка: переложила маршрут под «{}» {} — {} ходов, цена {}, {} мс", new Object[]{tool.method_7960() ? "рукой" : tool.method_7964().getString(), found.run() ? "БЕГОМ" : "ШАГОМ", route.size(), String.format("%.1f", route.cost()), String.format("%.1f", ms)});
      }

      private static void remember(class_1657 player, class_2338 from, class_2338 to) {
         PLANS.put(player.method_5667(), new Plan(from, to, player.method_6079().method_7909(), player.method_45325(class_5134.field_51581)));
      }

      public Wand(class_1792.class_1793 properties) {
         super(properties);
      }

      public class_1269 method_7884(class_1838 context) {
         class_1937 level = context.method_8045();
         if (level.field_9236) {
            return class_1269.field_5812;
         } else {
            class_1657 player = context.method_8036();
            class_2338 spot = Terrain.footing(level, context.method_8037().method_10093(context.method_8038()), 1.8);
            return player != null && player.method_5715() ? this.plan(context, player, spot) : this.send(context, player, spot);
         }
      }

      public class_1271<class_1799> method_7836(class_1937 level, class_1657 player, class_1268 hand) {
         class_1799 held = player.method_5998(hand);
         if (level.field_9236) {
            return class_1271.method_22427(held);
         } else if (!player.method_5715()) {
            return class_1271.method_22430(held);
         } else {
            List<WalkerEntity> walkers = level.method_18467(WalkerEntity.class, player.method_5829().method_1014((double)256.0F));
            if (walkers.isEmpty()) {
               player.method_7353(class_2561.method_43470("[ходок] Ходока рядом нет"), true);
               return class_1271.method_22431(held);
            } else {
               Objects.requireNonNull(player);
               walkers.sort(Comparator.comparingDouble(player::method_5858));
               WalkerEntity.Mode became = ((WalkerEntity)walkers.get(0)).flipMode();
               player.method_7353(class_2561.method_43470("[ходок] Поиск: " + became.label()), true);
               return class_1271.method_22427(held);
            }
         }
      }

      private class_1269 plan(class_1838 context, class_1657 player, class_2338 spot) {
         class_2338 start = (class_2338)STARTS.remove(player.method_5667());
         if (start == null) {
            STARTS.put(player.method_5667(), spot);
            say(context, "Начало: " + spot.method_23854() + ". Ткни с шифтом ещё раз — конец");
            clear(player);
            return class_1269.field_21466;
         } else {
            long began = System.nanoTime();
            Found found = plan(player, start, spot);
            double ms = (double)(System.nanoTime() - began) / (double)1000000.0F;
            Route route = found.route();
            describe(context.method_8045(), start, spot, route, found.body(), ms);
            remember(player, start, spot);
            draw(player, start, spot, route);
            say(context, route.reached() ? String.format("Маршрут %s: %d ходов, цена %.1f", found.run() ? "бегом" : "шагом", route.size(), route.cost()) : "До конца дороги нет. Дотянулся на " + route.size() + " ходов");
            return class_1269.field_21466;
         }
      }

      private static void describe(class_1937 level, class_2338 start, class_2338 goal, Route route, Moves.Body body, double ms) {
         McFriend.LOGGER.info("=== МАРШРУТ {} -> {} ===", start.method_23854(), goal.method_23854());
         Moves.Digging digs = body.digging();
         McFriend.LOGGER.info("тело: шаг блока {} тиков, переступает {}, рост {}, прыжок={}, копает {}", new Object[]{String.format("%.2f", body.walkCost()), String.format("%.2f", body.stepHeight()), String.format("%.2f", body.height()), body.canJump(), !digs.allowed() ? "НЕТ" : (digs.tool().method_7960() ? "РУКОЙ" : digs.tool().method_7964().getString())});
         if (route.isEmpty()) {
            McFriend.LOGGER.info("ходов нет вообще. {} | просмотрено {} | за {} мс", new Object[]{route.why(), route.visited(), String.format("%.1f", ms)});
         } else {
            int shown = Math.min(route.size(), 80);

            for(int i = 0; i < shown; ++i) {
               Move move = (Move)route.moves().get(i);
               McFriend.LOGGER.info("{}. {} -> {}  {}  {} тиков", new Object[]{i + 1, move.from().method_23854(), move.to().method_23854(), name(move.kind()), String.format("%.2f", move.cost())});
               if (move.kind() == Move.Kind.JUMP) {
                  McFriend.LOGGER.info(Slice.overJump(level, move.from(), move.to(), body));
               }
            }

            if (route.size() > shown) {
               McFriend.LOGGER.info("... и ещё {} ходов", route.size() - shown);
            }

            McFriend.LOGGER.info("итого: {} ходов, цена {} тиков, посчитал за {} мс", new Object[]{route.size(), String.format("%.1f", route.cost()), String.format("%.1f", ms)});
            McFriend.LOGGER.info("ПОЧЕМУ ЗАКОНЧИЛ: {} | просмотрено клеток {} | за радиусом {}", new Object[]{route.why(), route.visited(), route.clipped()});
         }
      }

      private static String name(Move.Kind kind) {
         String var10000;
         switch (kind) {
            case WALK -> var10000 = "шаг     ";
            case DIAGONAL -> var10000 = "наискось";
            case ASCEND -> var10000 = "подъём  ";
            case DESCEND -> var10000 = "спуск   ";
            case JUMP -> var10000 = "ПРЫЖОК  ";
            case DROP -> var10000 = "СХОД    ";
            case DIG -> var10000 = "ПРОКОПАТЬ";
            case DOOR -> var10000 = "ДВЕРЬ";
            case LADDER -> var10000 = "ЛЕСТНИЦА";
            case SWIM -> var10000 = "ЛИФТ    ";
            case BRIDGE -> var10000 = "МОСТ    ";
            case PILLAR -> var10000 = "СТОЛБ   ";
            case STEP_OUT -> var10000 = "ИЗ ВОДЫ ";
            case DRY_SHAFT -> var10000 = "СУХАЯ ШАХТА";
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      }

      private static void draw(class_1657 player, class_2338 start, class_2338 goal, Route route) {
         if (player instanceof class_3222 server) {
            List<class_2338> steps = route.isEmpty() ? List.of(start) : route.positions();
            List<Integer> kinds = new ArrayList(route.size());

            for(Move move : route.moves()) {
               kinds.add(move.kind().ordinal());
            }

            ServerPlayNetworking.send(server, new RouteReport(player.method_5628(), steps, kinds, -1, goal, 1, millis, cells));
         }
      }

      private static void clear(class_1657 player) {
         if (player instanceof class_3222 server) {
            ServerPlayNetworking.send(server, new RouteReport(player.method_5628(), List.of(), List.of(), -1, (class_2338)null, 1));
         }

      }

      private static Found plan(class_1657 player, class_2338 from, class_2338 to) {
         double far = Math.sqrt(from.method_10262(to));
         boolean run = WalkerEntity.runsFrom(far);
         Moves.Body body = bodyOf(player, run);
         long began = System.nanoTime();
         Route route = Router.find(player.method_37908(), from, to, body);
         if (!run && !WalkerEntity.walkFits(route, far, body)) {
            Moves.Body faster = bodyOf(player, true);
            Route again = Router.find(player.method_37908(), from, to, faster);
            millis = (float)((double)(System.nanoTime() - began) / (double)1000000.0F);
            cells = again.visited();
            return new Found(again, faster, true);
         } else {
            millis = (float)((double)(System.nanoTime() - began) / (double)1000000.0F);
            cells = route.visited();
            return new Found(route, body, run);
         }
      }

      public static Moves.Body bodyFor(class_1657 player, boolean run) {
         return bodyOf(player, run);
      }

      private static Moves.Body bodyOf(class_1657 player, boolean run) {
         List<WalkerEntity> walkers = player.method_37908().method_18467(WalkerEntity.class, player.method_5829().method_1014((double)256.0F));
         Moves.Digging digs = new Moves.Digging(true, player.method_6079(), Breaking.mining(player), Breaking.haste(player));
         return (walkers.isEmpty() ? WalkerEntity.defaultBody(run) : ((WalkerEntity)walkers.get(0)).body(run)).jumping().honestly().digging(digs);
      }

      private class_1269 send(class_1838 context, class_1657 player, class_2338 destination) {
         class_238 around = player != null ? player.method_5829().method_1014((double)256.0F) : (new class_238(context.method_8037())).method_1014((double)256.0F);
         List<WalkerEntity> walkers = context.method_8045().method_18467(WalkerEntity.class, around);
         if (walkers.isEmpty()) {
            say(context, "Ходока рядом нет");
            return class_1269.field_5814;
         } else {
            walkers.sort(Comparator.comparingDouble((walkerx) -> walkerx.method_5649((double)destination.method_10263(), (double)destination.method_10264(), (double)destination.method_10260())));
            WalkerEntity walker = (WalkerEntity)walkers.get(0);
            walker.sendTo(destination, context.method_8036());
            say(context, "Думаю, как дойти до " + destination.method_23854());
            return class_1269.field_21466;
         }
      }

      private static void say(class_1838 context, String text) {
         if (context.method_8036() != null) {
            context.method_8036().method_7353(class_2561.method_43470("[ходок] " + text), true);
         }

      }

      private static record Plan(class_2338 from, class_2338 to, class_1792 tool, double mining) {
      }

      private static record Found(Route route, Moves.Body body, boolean run) {
      }
   }
}
