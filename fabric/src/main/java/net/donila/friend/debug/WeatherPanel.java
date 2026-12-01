package net.donila.friend.debug;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.LightningBolt;


import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;
import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Weather;
import net.donila.friend.task.RainTalk;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

public final class WeatherPanel {
   private static final int ДОЛГО = 72000;
   private static final int СЛЕПОК = 10;
   private static final long СТАРЫЙ = 3000L;
   private static boolean включено;
   private static String код = "";
   private static int порт;
   private static List<String> сети = List.of();
   private static final AtomicReference<String> КНОПКА = new AtomicReference();
   private static volatile String мир = "{}";
   private static final Map<Integer, Object[]> БОРИ = new ConcurrentHashMap();
   private static final int МОЛНИЯ_ДАЛЬШЕ_НЕТ = 48;

   private WeatherPanel() {
   }

   public static void register() {
      if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
         включено = true;
         код = завестиКод();
         ServerTickEvents.END_SERVER_TICK.register(WeatherPanel::тик);
      }
   }

   public static void routes(HttpServer server) {
      if (включено) {
         server.createContext("/pogoda", WeatherPanel::страница);
         server.createContext("/pogoda/data", WeatherPanel::данные);
         server.createContext("/pogoda/set", WeatherPanel::кнопка);
      }
   }

   public static void адреса(int port, List<String> сети) {
      if (включено) {
         порт = port;
         WeatherPanel.сети = List.copyOf(сети);
         StringBuilder файл = new StringBuilder("Окно погоды. Код: " + код + "\n\n");
         String здесь = "http://127.0.0.1:" + port + "/pogoda";
         McFriendFabric.LOGGER.info("Погода, окно на этом компьютере: {}", здесь);
         файл.append("На этом компьютере: ").append(здесь).append('\n');

         for(String host : сети) {
            String там = "http://" + host + ":" + port + "/pogoda?k=" + код;
            McFriendFabric.LOGGER.info("Погода, окно с телефона (тот же вайфай): {}", там);
            файл.append("С телефона (тот же вайфай): ").append(там).append('\n');
         }

         try {
            Path путь = FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("окно-погоды.txt");
            Files.createDirectories(путь.getParent());
            Files.writeString(путь, файл.toString(), StandardCharsets.UTF_8);
         } catch (IOException беда) {
            McFriendFabric.LOGGER.warn("Погода: не записал окно-погоды.txt — {}", беда.getMessage());
         }

      }
   }

   private static String завестиКод() {
      try {
         Path путь = FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("окно-погоды.txt");
         if (Files.exists(путь, new LinkOption[0])) {
            String первая = (String)Files.readAllLines(путь, StandardCharsets.UTF_8).get(0);
            String был = первая.replaceAll("\\D", "");
            if (был.length() == 4) {
               return был;
            }
         }
      } catch (Exception var3) {
      }

      return String.format(Locale.ROOT, "%04d", ThreadLocalRandom.current().nextInt(10000));
   }

   public static String кодОкна() {
      return код;
   }

   public static int порт() {
      return порт;
   }

   public static List<String> сети() {
      return сети;
   }

   private static void тик(MinecraftServer сервер) {
      ServerLevel верхний = сервер.overworld();
      String кнопка = (String)КНОПКА.getAndSet(null);
      if (кнопка != null) {
         нажать(верхний, кнопка);
      }

      if (верхний.getGameTime() % 10L == 0L) {
         мир = слепокМира(верхний, (ServerLevelData)верхний.getLevelData());
      }

   }

   private static void нажать(ServerLevel верхний, String кнопка) {
      if (кнопка.startsWith("bolt-")) {
         молния(верхний, Integer.parseInt(кнопка.substring(5)));
      } else {
         switch (кнопка) {
            case "clear":
               верхний.setWeatherParameters(72000, 0, false, false);
               Weather.навязано = null;
               break;
            case "rain":
               верхний.setWeatherParameters(0, 72000, true, false);
               Weather.навязано = Biome.Precipitation.RAIN;
               break;
            case "thunder":
               верхний.setWeatherParameters(0, 72000, true, true);
               Weather.навязано = Biome.Precipitation.RAIN;
               break;
            case "snow":
               верхний.setWeatherParameters(0, 72000, true, false);
               Weather.навязано = Biome.Precipitation.SNOW;
               break;
            case "biome":
               Weather.навязано = null;
               break;
            default:
               return;
         }

         McFriendFabric.LOGGER.info("Погода: из окна — {}", кнопка);
      }
   }

   private static void молния(ServerLevel мир, int даль) {
      даль = Mth.clamp(даль, 2, 48);
      Player ты = мир.players().isEmpty() ? null : (Player)мир.players().get(0);
      BoryaEntity боря = null;
      double лучше = Double.MAX_VALUE;

      for(Entity e : мир.getAllEntities()) {
         if (e instanceof BoryaEntity б) {
            if (б.isAlive()) {
               double д = ты == null ? (double)0.0F : б.distanceToSqr(ты);
               if (д < лучше) {
                  лучше = д;
                  боря = б;
               }
            }
         }
      }

      if (боря == null) {
         McFriendFabric.LOGGER.info("Погода: молния из окна — Бори в мире нет, не бью");
      } else {
         Vec3 он = боря.position();
         Vec3 прочь = ты == null ? Vec3.ZERO : new Vec3(он.x - ты.getX(), (double)0.0F, он.z - ты.getZ());
         Vec3 куда = он.add((прочь.lengthSqr() < (double)1.0F ? new Vec3((double)1.0F, (double)0.0F, (double)0.0F) : прочь.normalize()).scale((double)даль));
         int x = Mth.floor(куда.x);
         int z = Mth.floor(куда.z);
         int y = мир.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
         LightningBolt удар = (LightningBolt)EntityType.LIGHTNING_BOLT.create(мир);
         if (удар != null) {
            удар.moveTo((double)x + (double)0.5F, (double)y, (double)z + (double)0.5F);
            удар.setVisualOnly(true);
            мир.addFreshEntity(удар);
            McFriendFabric.LOGGER.info("Погода: молния из окна — {} блоков от Бори, в {} {} {}", new Object[]{даль, x, y, z});
         }
      }
   }

   private static String слепокМира(ServerLevel верхний, ServerLevelData данные) {
      Biome.Precipitation навязано = Weather.навязано;
      int ещё = данные.isRaining() ? данные.getRainTime() : данные.getClearWeatherTime();
      return String.format(Locale.ROOT, "{\"дождь\":%b,\"гроза\":%b,\"сила\":%.2f,\"силаГрозы\":%.2f,\"навязано\":%s,\"минут\":%d}", данные.isRaining(), данные.isThundering(), верхний.getRainLevel(1.0F), верхний.getThunderLevel(1.0F), Panel.quote(навязано == null ? "" : (навязано == Biome.Precipitation.SNOW ? "снег везде" : "дождь везде")), ещё / 1200);
   }

   public static void боря(BoryaEntity who) {
      if (включено && !who.level().isClientSide && who.level().getGameTime() % 10L == 0L) {
         Weather.Сводка с = who.погода().сейчас();
         BlockPos ноги = who.blockPosition();
         BlockPos голова = Weather.голова(who);
         boolean игра = who.level().isRainingAt(ноги) || who.level().isRainingAt(голова);
         String биом = (String)who.level().getBiome(ноги).unwrapKey().map((к) -> к.location().getPath()).orElse("?");
         String json = String.format(Locale.ROOT, "{\"кто\":%d,\"словами\":%s,\"что\":%s,\"где\":%s,\"чем\":%s,\"даль\":%.0f,\"биом\":%s,\"игра\":%b,\"мокрый\":%b,\"уровень\":%d,\"укрытие\":%s,\"x\":%d,\"y\":%d,\"z\":%d}", who.getId(), Panel.quote(с.словами()), Panel.quote(с.что().слово), Panel.quote(с.где().слово), Panel.quote(с.чем().слово), с.даль(), Panel.quote(биом), игра, who.вода().мокрый(), who.вода().уровень(), Panel.quote(who.укрытие().словами()), ноги.getX(), ноги.getY(), ноги.getZ());
         БОРИ.put(who.getId(), new Object[]{System.currentTimeMillis(), json});
      }
   }

   private static boolean свой(HttpExchange обмен) {
      InetAddress откуда = обмен.getRemoteAddress().getAddress();
      if (откуда != null && откуда.isLoopbackAddress()) {
         return true;
      } else {
         String запрос = обмен.getRequestURI().getRawQuery();
         return запрос != null && запрос.matches("(.*&)?k=" + код + "(&.*)?");
      }
   }

   private static void страница(HttpExchange обмен) throws IOException {
      if (!"/pogoda".equals(обмен.getRequestURI().getPath()) && !"/pogoda/".equals(обмен.getRequestURI().getPath())) {
         отдать(обмен, 404, "text/plain; charset=utf-8", "нет такого".getBytes(StandardCharsets.UTF_8));
      } else if (!свой(обмен)) {
         отдать(обмен, 403, "text/plain; charset=utf-8", "нужен код: ?k=…".getBytes(StandardCharsets.UTF_8));
      } else {
         InputStream in = WeatherPanel.class.getClassLoader().getResourceAsStream("assets/mcfriend/weather.html");

         label53: {
            try {
               if (in == null) {
                  отдать(обмен, 404, "text/plain; charset=utf-8", "weather.html не нашлась".getBytes(StandardCharsets.UTF_8));
                  break label53;
               }

               отдать(обмен, 200, "text/html; charset=utf-8", in.readAllBytes());
            } catch (Throwable var5) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }
               }

               throw var5;
            }

            if (in != null) {
               in.close();
            }

            return;
         }

         if (in != null) {
            in.close();
         }

      }
   }

   private static void данные(HttpExchange обмен) throws IOException {
      if (!свой(обмен)) {
         отдать(обмен, 403, "text/plain; charset=utf-8", "нужен код".getBytes(StandardCharsets.UTF_8));
      } else {
         long сейчас = System.currentTimeMillis();
         StringBuilder json = (new StringBuilder("{\"мир\":")).append(мир).append(",\"бори\":[");
         boolean первый = true;

         for(Object[] слепок : БОРИ.values()) {
            if (сейчас - (Long)слепок[0] <= 3000L) {
               json.append(первый ? "" : ",").append((String)слепок[1]);
               первый = false;
            }
         }

         json.append("]}");
         отдать(обмен, 200, "application/json; charset=utf-8", json.toString().getBytes(StandardCharsets.UTF_8));
      }
   }

   private static void кнопка(HttpExchange обмен) throws IOException {
      if (!свой(обмен)) {
         отдать(обмен, 403, "text/plain; charset=utf-8", "нужен код".getBytes(StandardCharsets.UTF_8));
      } else {
         String запрос = обмен.getRequestURI().getRawQuery();
         String как = "";

         for(String пара : запрос == null ? new String[0] : запрос.split("&")) {
            if (пара.startsWith("how=")) {
               как = пара.substring(4);
            }
         }

         if ("reset".equals(как)) {
            RainTalk.сброс();
            отдать(обмен, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
         } else if (!как.matches("bolt-\\d{1,2}") && !List.of("clear", "rain", "thunder", "snow", "biome").contains(как)) {
            отдать(обмен, 400, "text/plain; charset=utf-8", "не понял кнопку".getBytes(StandardCharsets.UTF_8));
         } else {
            КНОПКА.set(как);
            отдать(обмен, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
         }
      }
   }

   private static void отдать(HttpExchange обмен, int статус, String тип, byte[] тело) throws IOException {
      обмен.getResponseHeaders().add("Content-Type", тип);
      обмен.getResponseHeaders().add("Cache-Control", "no-store");
      обмен.sendResponseHeaders(статус, (long)тело.length);
      OutputStream out = обмен.getResponseBody();

      try {
         out.write(тело);
      } catch (Throwable var8) {
         if (out != null) {
            try {
               out.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }
         }

         throw var8;
      }

      if (out != null) {
         out.close();
      }

   }
}
