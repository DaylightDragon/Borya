package net.donila.friend.debug;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Direction;


import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.McFriendFabric;
import net.donila.friend.move.Moves;
public final class Slice {
   private static final int WIDE = 4;
   private static final int DOWN = 2;
   private static final int UP = 5;

   private Slice() {
   }

   public static void dump(Player player, BlockPos centre) {
      Level level = player.level();
      Direction look = player.getDirection();
      boolean alongX = look.getAxis() == Direction.Axis.X;
      Map<String, String> found = new LinkedHashMap();
      McFriendFabric.LOGGER.info("=== СРЕЗ вокруг {} · вдоль {} · смотришь на {} ===", new Object[]{centre.toShortString(), alongX ? "X" : "Z", side(look)});
      StringBuilder head = new StringBuilder("        ");

      for(int d = -4; d <= 4; ++d) {
         head.append(String.format("%4d", (alongX ? centre.getX() : centre.getZ()) + d));
      }

      McFriendFabric.LOGGER.info(head.toString());

      for(int y = centre.getY() + 5; y >= centre.getY() - 2; --y) {
         StringBuilder row = new StringBuilder(String.format("%6d  ", y));

         for(int d = -4; d <= 4; ++d) {
            BlockPos pos = alongX ? new BlockPos(centre.getX() + d, y, centre.getZ()) : new BlockPos(centre.getX(), y, centre.getZ() + d);
            BlockState state = level.getBlockState(pos);
            String mark = mark(level, pos, state);
            if (!state.isAir()) {
               found.putIfAbsent(mark + " " + state.getBlock().getName().getString(), describe(level, pos, state));
            }

            boolean hit = d == 0 && y == centre.getY();
            row.append(String.format(hit ? " [%s]" : "  %s ", mark));
         }

         McFriendFabric.LOGGER.info(row.toString());
      }

      McFriendFabric.LOGGER.info("        неподвижная ось: {} = {}", alongX ? "z" : "x", alongX ? centre.getZ() : centre.getX());
      layers(level, centre, found);
      McFriendFabric.LOGGER.info("--- что стоит ---");

      for(Map.Entry<String, String> e : found.entrySet()) {
         McFriendFabric.LOGGER.info("{}  {}", e.getKey(), e.getValue());
      }

      if (found.isEmpty()) {
         McFriendFabric.LOGGER.info("пусто, один воздух");
      }

      McFriendFabric.LOGGER.info("--- знаки ---");
      McFriendFabric.LOGGER.info(".  воздух    ~ проходимо, но не воздух    # полный блок");
      McFriendFabric.LOGGER.info("=  верх 0,5..1    _ низкий, до 0,5    ^ висит сверху    T выше своей клетки");
      player.displayClientMessage(Component.literal("[срез вокруг " + centre.toShortString() + " — в логе]"), true);
   }

   private static void layers(Level level, BlockPos centre, Map<String, String> found) {
      McFriendFabric.LOGGER.info("--- то же слоями, вид сверху ---");
      McFriendFabric.LOGGER.info("столбцы: x от {} до {} · строки: z от {} до {}", new Object[]{centre.getX() - 4, centre.getX() + 4, centre.getZ() - 4, centre.getZ() + 4});

      for(int y = centre.getY() + 5; y >= centre.getY() - 2; --y) {
         McFriendFabric.LOGGER.info("слой y={}:", y);

         for(int z = centre.getZ() - 4; z <= centre.getZ() + 4; ++z) {
            StringBuilder row = new StringBuilder("  ");

            for(int x = centre.getX() - 4; x <= centre.getX() + 4; ++x) {
               BlockPos pos = new BlockPos(x, y, z);
               BlockState state = level.getBlockState(pos);
               String sign = mark(level, pos, state);
               if (!state.isAir()) {
                  found.putIfAbsent(sign + " " + state.getBlock().getName().getString(), describe(level, pos, state));
               }

               row.append(' ').append(sign);
            }

            McFriendFabric.LOGGER.info(row.toString());
         }
      }

   }

   private static String mark(Level level, BlockPos pos, BlockState state) {
      if (state.isAir()) {
         return ".";
      } else {
         VoxelShape shape = state.getCollisionShape(level, pos);
         if (shape.isEmpty()) {
            return "~";
         } else {
            double top = shape.max(Direction.Axis.Y);
            double bottom = shape.min(Direction.Axis.Y);
            if (top > (double)1.0F) {
               return "T";
            } else if (bottom > 0.01) {
               return "^";
            } else if (top >= 0.999) {
               return "#";
            } else {
               return top > (double)0.5F ? "=" : "_";
            }
         }
      }
   }

   private static String describe(Level level, BlockPos pos, BlockState state) {
      VoxelShape shape = state.getCollisionShape(level, pos);
      return shape.isEmpty() ? String.format("прочн %.2f · не держит и не мешает", state.getDestroySpeed(level, pos)) : String.format("прочн %.2f · верх %.2f · низ %.2f%s", state.getDestroySpeed(level, pos), shape.max(Direction.Axis.Y), shape.min(Direction.Axis.Y), (double)state.getDestroySpeed(level, pos) < (double)0.0F ? " · НЕ СЛОМАТЬ" : "");
   }

   public static String overJump(Level level, BlockPos from, BlockPos to, Moves.Body body) {
      List<BlockPos> blocked = new ArrayList(4);
      Moves.corridor(level, from, to, body.height(), body.width(), blocked);
      if (blocked.isEmpty()) {
         return "   коридор чист";
      } else {
         double price = Moves.clearing(level, from, to, body);
         StringBuilder sb = new StringBuilder();

         for(BlockPos cell : blocked) {
            sb.append(sb.length() == 0 ? "" : " · ").append(level.getBlockState(cell).getBlock().getName().getString()).append(' ').append(cell.toShortString());
         }

         return String.format("   коридор: %d помех, убрать %s — %s", blocked.size(), price >= (double)1000000.0F ? "НЕЛЬЗЯ (не ломается или не дотянуться)" : String.format("%.1f тиков", price), sb);
      }
   }

   private static String side(Direction look) {
      String var10000;
      switch (look) {
         case NORTH -> var10000 = "север";
         case SOUTH -> var10000 = "юг";
         case WEST -> var10000 = "запад";
         default -> var10000 = "восток";
      }

      return var10000;
   }
}
