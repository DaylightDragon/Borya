package net.donila.friend.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriendFabric;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.move.Terrain;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
public class Marker extends Item {
   private static final int MAX_POINTS = 16;
   public static final int CHANNEL = 2;
   private static final Map<UUID, List<BlockPos>> POINTS = new HashMap();

   public Marker(Item.Properties properties) {
      super(properties);
   }

   public InteractionResult useOn(UseOnContext context) {
      if (context.getLevel().isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         Player player = context.getPlayer();
         if (player == null) {
            return InteractionResult.PASS;
         } else {
            BlockPos spot = Terrain.footing(context.getLevel(), context.getClickedPos().relative(context.getClickedFace()), 1.8);
            return player.isShiftKeyDown() ? this.finish(player) : this.add(player, spot);
         }
      }
   }

   private InteractionResult add(Player player, BlockPos spot) {
      List<BlockPos> points = (List)POINTS.computeIfAbsent(player.getUUID(), (id) -> new ArrayList());
      if (points.size() >= 16) {
         say(player, "Точек уже 16. Заверши шифтом");
         return InteractionResult.FAIL;
      } else {
         points.add(spot);
         draw(player, points);
         int var10001 = points.size();
         say(player, "Точка " + var10001 + ": " + spot.toShortString() + " (шифт — закончить)");
         return InteractionResult.CONSUME;
      }
   }

   private InteractionResult finish(Player player) {
      List<BlockPos> points = (List)POINTS.remove(player.getUUID());
      if (points != null && !points.isEmpty()) {
         if (points.size() < 2) {
            say(player, "Нужно хотя бы две точки");
            draw(player, List.of());
            return InteractionResult.FAIL;
         } else {
            report(player, points);
            say(player, "Разметка из " + points.size() + " точек — разбор в логе");
            return InteractionResult.CONSUME;
         }
      } else {
         say(player, "Разметка пуста");
         return InteractionResult.FAIL;
      }
   }

   private static void report(Player player, List<BlockPos> points) {
      Moves.Body body = WalkerEntity.defaultBody().jumping();
      McFriendFabric.LOGGER.info("=== РАЗМЕТКА ЧЕЛОВЕКА: {} точек ===", points.size());

      for(int i = 0; i < points.size(); ++i) {
         McFriendFabric.LOGGER.info("точка {}: {}", i + 1, ((BlockPos)points.get(i)).toShortString());
      }

      McFriendFabric.LOGGER.info("--- проверка по отрезкам ---");
      int passed = 0;
      double total = (double)0.0F;

      for(int i = 0; i + 1 < points.size(); ++i) {
         BlockPos from = (BlockPos)points.get(i);
         BlockPos to = (BlockPos)points.get(i + 1);
         Route leg = Router.find(player.level(), from, to, body);
         if (leg.reached()) {
            ++passed;
            total += leg.cost();
         }

         McFriendFabric.LOGGER.info("отрезок {} ({} -> {}): {} | {} ходов, цена {}, клеток {}", new Object[]{i + 1, from.toShortString(), to.toShortString(), leg.why(), leg.size(), String.format("%.1f", leg.cost()), leg.visited()});
      }

      int legs = points.size() - 1;
      McFriendFabric.LOGGER.info("ИТОГ РАЗМЕТКИ: прошло {} отрезков из {}, суммарная цена {} тиков", new Object[]{passed, legs, String.format("%.1f", total)});
      if (passed == legs) {
         McFriendFabric.LOGGER.info("ВЫВОД: по частям дорога есть вся. Значит целиком её не находит сам ПОИСК, а не мир.");
      } else {
         McFriendFabric.LOGGER.info("ВЫВОД: {} отрезков не проходятся и по отдельности. Значит дело в каталоге ходов, а не в поиске.", legs - passed);
      }

   }

   private static void draw(Player player, List<BlockPos> points) {
      if (player instanceof ServerPlayer server) {
         ServerPlayNetworking.send(server, new RouteReport(player.getId(), List.copyOf(points), List.of(), -1, (BlockPos)null, 2));
      }
   }

   private static void say(Player player, String text) {
      player.displayClientMessage(Component.literal("[разметка] " + text), true);
   }
}
