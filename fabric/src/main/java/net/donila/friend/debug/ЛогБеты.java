package net.donila.friend.debug;

import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;


import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

public final class ЛогБеты {
   static final int КАЖДЫЕ = 6000;
   static final long НОВЫЙ = 1200L;

   private ЛогБеты() {
   }

   public static void подключить() {
      ServerLifecycleEvents.SERVER_STARTED.register(ЛогБеты::вошёл);
      ServerTickEvents.END_SERVER_TICK.register(ЛогБеты::тик);
   }

   static String сборка() {
      try {
         InputStream в = ЛогБеты.class.getClassLoader().getResourceAsStream("assets/mcfriend/beta.txt");

         String var1;
         try {
            var1 = в == null ? "не записана (сборка разработки)" : (new String(в.readAllBytes(), StandardCharsets.UTF_8)).strip();
         } catch (Throwable var4) {
            if (в != null) {
               try {
                  в.close();
               } catch (Throwable var3) {
                  var4.addSuppressed(var3);
               }
            }

            throw var4;
         }

         if (в != null) {
            в.close();
         }

         return var1;
      } catch (Exception e) {
         return "не прочиталась: " + String.valueOf(e);
      }
   }

   private static void вошёл(MinecraftServer сервер) {
      String версия = (String)FabricLoader.getInstance().getModContainer("mcfriend").map((м) -> м.getMetadata().getVersion().getFriendlyString()).orElse("?");
      McFriendFabric.LOGGER.info("ВЕРСИЯ | мод {}; сборка для ребят: {}", версия, сборка());
      ServerLevel верх = сервер.overworld();
      long играли = верх.getGameTime();
      McFriendFabric.LOGGER.info("МИР | «{}», зерно {}; в нём уже играли {} мин (день {}); {}", new Object[]{сервер.getWorldData().getLevelName(), верх.getSeed(), играли / 1200L, верх.getDayTime() / 24000L + 1L, играли < 1200L ? "новый мир" : "старый мир"});
   }

   private static void тик(MinecraftServer сервер) {
      if (сервер.getTickCount() % 6000 == 0) {
         for(ServerLevel мир : сервер.getAllLevels()) {
            for(BoryaEntity боря : мир.getEntities(ModEntities.BORYA, (кто) -> true)) {
               McFriendFabric.LOGGER.info("СОСТОЯНИЕ | {}", строка(мир, боря));
            }
         }

      }
   }

   public static String строка(ServerLevel мир, BoryaEntity боря) {
      HomeMemory.Дом дом = боря.дом().дом();
      StringBuilder показатели = new StringBuilder();

      for(Meter показатель : боря.meters().all()) {
         показатели.append(String.format(Locale.ROOT, " %s %.0f", показатель.name(), показатель.value()));
      }

      Player ты = мир.getNearestPlayer(боря, (double)512.0F);
      return String.format(Locale.ROOT, "Боря %.0f %.0f %.0f, %s, дело «%s»; дом в памяти: %s; показатели:%s; молчит %d с; ты %s", боря.getX(), боря.getY(), боря.getZ(), мир.dimension().location(), боря.tasks().now(), дом == null ? "нет" : String.format(Locale.ROOT, "%s, %.0f %%, середина %.0f %.0f", дом.ступень().слово, (double)100.0F * дом.вероятность(), дом.x(), дом.z()), показатели, боря.bubble().молчит() / 20L, ты == null ? "далеко" : String.format(Locale.ROOT, "в %.0f бл", боря.distanceTo(ты)));
   }
}
