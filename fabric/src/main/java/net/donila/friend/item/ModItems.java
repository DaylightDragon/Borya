package net.donila.friend.item;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Registry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.InteractionResult;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResultHolder;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.donila.friend.McFriendFabric;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.Slice;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.move.Terrain;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;

public class ModItems {
   public static final Item WAND;
   private static final ResourceKey<CreativeModeTab> TOOLS;
   public static final Item MARKER;
   public static final Item GAUGE;
   public static final Item CHISEL;
   public static final Item FRAME;
   public static final Item STAMP;
   public static final Item CALL;
   public static final Item EXIT;
   public static final Item RECORDER;

   public static void register() {
      ItemGroupEvents.modifyEntriesEvent(TOOLS).register((ItemGroupEvents.ModifyEntries)(entries) -> {
         entries.accept(WAND);
         entries.accept(MARKER);
         entries.accept(GAUGE);
         entries.accept(CHISEL);
         entries.accept(CALL);
         entries.accept(EXIT);
         entries.accept(RECORDER);
         entries.accept(STAMP);
         entries.accept(FRAME);
      });
   }

   static {
      WAND = (Item)Registry.register(BuiltInRegistries.ITEM, McFriendFabric.id("wand"), new Wand((new Item.Properties()).stacksTo(1)));
      TOOLS = ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("tools_and_utilities"));
      MARKER = (Item)Registry.register(BuiltInRegistries.ITEM, McFriendFabric.id("marker"), new Marker((new Item.Properties()).stacksTo(1)));
      GAUGE = (Item)Registry.register(BuiltInRegistries.ITEM, McFriendFabric.id("gauge"), new Gauge((new Item.Properties()).stacksTo(1)));
      CHISEL = (Item)Registry.register(BuiltInRegistries.ITEM, McFriendFabric.id("chisel"), new Chisel((new Item.Properties()).stacksTo(1)));
      FRAME = (Item)Registry.register(BuiltInRegistries.ITEM, McFriendFabric.id("frame"), new Frame((new Item.Properties()).stacksTo(1)));
      STAMP = (Item)Registry.register(BuiltInRegistries.ITEM, McFriendFabric.id("stamp"), new Stamp((new Item.Properties()).stacksTo(1)));
      CALL = (Item)Registry.register(BuiltInRegistries.ITEM, McFriendFabric.id("call"), new Call((new Item.Properties()).stacksTo(1)));
      EXIT = (Item)Registry.register(BuiltInRegistries.ITEM, McFriendFabric.id("exit"), new Exit((new Item.Properties()).stacksTo(1)));
      RECORDER = (Item)Registry.register(BuiltInRegistries.ITEM, McFriendFabric.id("recorder"), new Recorder((new Item.Properties()).stacksTo(1)));
   }

   public static class Wand extends Item {
      private static final double SEARCH = (double)256.0F;
      private static final int LOG_MOVES = 80;
      private static final Map<UUID, BlockPos> STARTS = new HashMap();
      private static final Map<UUID, Plan> PLANS = new HashMap();
      private static float millis;
      private static int cells;

      public static BlockPos[] lastPair(Player player) {
         Plan plan = (Plan)PLANS.get(player.getUUID());
         return plan == null ? null : new BlockPos[]{plan.from(), plan.to()};
      }

      public static void watchTools(MinecraftServer server) {
         for(ServerPlayer player : server.getPlayerList().getPlayers()) {
            Plan plan = (Plan)PLANS.get(player.getUUID());
            if (plan != null) {
               ItemStack now = player.getOffhandItem();
               double mining = player.getAttributeValue(Attributes.MINING_EFFICIENCY);
               if (now.getItem() != plan.tool() || !(Math.abs(mining - plan.mining()) < 1.0E-6)) {
                  replan(player, plan.from(), plan.to());
               }
            }
         }

      }

      private static void replan(ServerPlayer player, BlockPos from, BlockPos to) {
         long began = System.nanoTime();
         Found found = plan((Player)player, (BlockPos)from, to);
         double ms = (double)(System.nanoTime() - began) / (double)1000000.0F;
         Route route = found.route();
         remember(player, from, to);
         draw(player, from, to, route);
         ItemStack tool = player.getOffhandItem();
         player.displayClientMessage(Component.literal(String.format("[%s · %s] %d ходов, цена %.0f тиков", tool.isEmpty() ? "рукой" : tool.getHoverName().getString(), found.run() ? "бегом" : "шагом", route.size(), route.cost())), true);
         McFriendFabric.LOGGER.info("Указка: переложила маршрут под «{}» {} — {} ходов, цена {}, {} мс", new Object[]{tool.isEmpty() ? "рукой" : tool.getHoverName().getString(), found.run() ? "БЕГОМ" : "ШАГОМ", route.size(), String.format("%.1f", route.cost()), String.format("%.1f", ms)});
      }

      private static void remember(Player player, BlockPos from, BlockPos to) {
         PLANS.put(player.getUUID(), new Plan(from, to, player.getOffhandItem().getItem(), player.getAttributeValue(Attributes.MINING_EFFICIENCY)));
      }

      public Wand(Item.Properties properties) {
         super(properties);
      }

      public InteractionResult useOn(UseOnContext context) {
         Level level = context.getLevel();
         if (level.isClientSide) {
            return InteractionResult.SUCCESS;
         } else {
            Player player = context.getPlayer();
            BlockPos spot = Terrain.footing(level, context.getClickedPos().relative(context.getClickedFace()), 1.8);
            return player != null && player.isShiftKeyDown() ? this.plan(context, player, spot) : this.send(context, player, spot);
         }
      }

      public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
         ItemStack held = player.getItemInHand(hand);
         if (level.isClientSide) {
            return InteractionResultHolder.success(held);
         } else if (!player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(held);
         } else {
            List<WalkerEntity> walkers = level.getEntitiesOfClass(WalkerEntity.class, player.getBoundingBox().inflate((double)256.0F));
            if (walkers.isEmpty()) {
               player.displayClientMessage(Component.literal("[ходок] Ходока рядом нет"), true);
               return InteractionResultHolder.fail(held);
            } else {
               Objects.requireNonNull(player);
               walkers.sort(Comparator.comparingDouble(player::distanceToSqr));
               WalkerEntity.Mode became = ((WalkerEntity)walkers.get(0)).flipMode();
               player.displayClientMessage(Component.literal("[ходок] Поиск: " + became.label()), true);
               return InteractionResultHolder.success(held);
            }
         }
      }

      private InteractionResult plan(UseOnContext context, Player player, BlockPos spot) {
         BlockPos start = (BlockPos)STARTS.remove(player.getUUID());
         if (start == null) {
            STARTS.put(player.getUUID(), spot);
            say(context, "Начало: " + spot.toShortString() + ". Ткни с шифтом ещё раз — конец");
            clear(player);
            return InteractionResult.CONSUME;
         } else {
            long began = System.nanoTime();
            Found found = plan(player, start, spot);
            double ms = (double)(System.nanoTime() - began) / (double)1000000.0F;
            Route route = found.route();
            describe(context.getLevel(), start, spot, route, found.body(), ms);
            remember(player, start, spot);
            draw(player, start, spot, route);
            say(context, route.reached() ? String.format("Маршрут %s: %d ходов, цена %.1f", found.run() ? "бегом" : "шагом", route.size(), route.cost()) : "До конца дороги нет. Дотянулся на " + route.size() + " ходов");
            return InteractionResult.CONSUME;
         }
      }

      private static void describe(Level level, BlockPos start, BlockPos goal, Route route, Moves.Body body, double ms) {
         McFriendFabric.LOGGER.info("=== МАРШРУТ {} -> {} ===", start.toShortString(), goal.toShortString());
         Moves.Digging digs = body.digging();
         McFriendFabric.LOGGER.info("тело: шаг блока {} тиков, переступает {}, рост {}, прыжок={}, копает {}", new Object[]{String.format("%.2f", body.walkCost()), String.format("%.2f", body.stepHeight()), String.format("%.2f", body.height()), body.canJump(), !digs.allowed() ? "НЕТ" : (digs.tool().isEmpty() ? "РУКОЙ" : digs.tool().getHoverName().getString())});
         if (route.isEmpty()) {
            McFriendFabric.LOGGER.info("ходов нет вообще. {} | просмотрено {} | за {} мс", new Object[]{route.why(), route.visited(), String.format("%.1f", ms)});
         } else {
            int shown = Math.min(route.size(), 80);

            for(int i = 0; i < shown; ++i) {
               Move move = (Move)route.moves().get(i);
               McFriendFabric.LOGGER.info("{}. {} -> {}  {}  {} тиков", new Object[]{i + 1, move.from().toShortString(), move.to().toShortString(), name(move.kind()), String.format("%.2f", move.cost())});
               if (move.kind() == Move.Kind.JUMP) {
                  McFriendFabric.LOGGER.info(Slice.overJump(level, move.from(), move.to(), body));
               }
            }

            if (route.size() > shown) {
               McFriendFabric.LOGGER.info("... и ещё {} ходов", route.size() - shown);
            }

            McFriendFabric.LOGGER.info("итого: {} ходов, цена {} тиков, посчитал за {} мс", new Object[]{route.size(), String.format("%.1f", route.cost()), String.format("%.1f", ms)});
            McFriendFabric.LOGGER.info("ПОЧЕМУ ЗАКОНЧИЛ: {} | просмотрено клеток {} | за радиусом {}", new Object[]{route.why(), route.visited(), route.clipped()});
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

      private static void draw(Player player, BlockPos start, BlockPos goal, Route route) {
         if (player instanceof ServerPlayer server) {
            List<BlockPos> steps = route.isEmpty() ? List.of(start) : route.positions();
            List<Integer> kinds = new ArrayList(route.size());

            for(Move move : route.moves()) {
               kinds.add(move.kind().ordinal());
            }

            ServerPlayNetworking.send(server, new RouteReport(player.getId(), steps, kinds, -1, goal, 1, millis, cells));
         }
      }

      private static void clear(Player player) {
         if (player instanceof ServerPlayer server) {
            ServerPlayNetworking.send(server, new RouteReport(player.getId(), List.of(), List.of(), -1, (BlockPos)null, 1));
         }

      }

      private static Found plan(Player player, BlockPos from, BlockPos to) {
         double far = Math.sqrt(from.distSqr(to));
         boolean run = WalkerEntity.runsFrom(far);
         Moves.Body body = bodyOf(player, run);
         long began = System.nanoTime();
         Route route = Router.find(player.level(), from, to, body);
         if (!run && !WalkerEntity.walkFits(route, far, body)) {
            Moves.Body faster = bodyOf(player, true);
            Route again = Router.find(player.level(), from, to, faster);
            millis = (float)((double)(System.nanoTime() - began) / (double)1000000.0F);
            cells = again.visited();
            return new Found(again, faster, true);
         } else {
            millis = (float)((double)(System.nanoTime() - began) / (double)1000000.0F);
            cells = route.visited();
            return new Found(route, body, run);
         }
      }

      public static Moves.Body bodyFor(Player player, boolean run) {
         return bodyOf(player, run);
      }

      private static Moves.Body bodyOf(Player player, boolean run) {
         List<WalkerEntity> walkers = player.level().getEntitiesOfClass(WalkerEntity.class, player.getBoundingBox().inflate((double)256.0F));
         Moves.Digging digs = new Moves.Digging(true, player.getOffhandItem(), Breaking.mining(player), Breaking.haste(player));
         return (walkers.isEmpty() ? WalkerEntity.defaultBody(run) : ((WalkerEntity)walkers.get(0)).body(run)).jumping().honestly().digging(digs);
      }

      private InteractionResult send(UseOnContext context, Player player, BlockPos destination) {
         AABB around = player != null ? player.getBoundingBox().inflate((double)256.0F) : (new AABB(context.getClickedPos())).inflate((double)256.0F);
         List<WalkerEntity> walkers = context.getLevel().getEntitiesOfClass(WalkerEntity.class, around);
         if (walkers.isEmpty()) {
            say(context, "Ходока рядом нет");
            return InteractionResult.FAIL;
         } else {
            walkers.sort(Comparator.comparingDouble((walkerx) -> walkerx.distanceToSqr((double)destination.getX(), (double)destination.getY(), (double)destination.getZ())));
            WalkerEntity walker = (WalkerEntity)walkers.get(0);
            walker.sendTo(destination, context.getPlayer());
            say(context, "Думаю, как дойти до " + destination.toShortString());
            return InteractionResult.CONSUME;
         }
      }

      private static void say(UseOnContext context, String text) {
         if (context.getPlayer() != null) {
            context.getPlayer().displayClientMessage(Component.literal("[ходок] " + text), true);
         }

      }

      private static record Plan(BlockPos from, BlockPos to, Item tool, double mining) {
      }

      private static record Found(Route route, Moves.Body body, boolean run) {
      }
   }
}
