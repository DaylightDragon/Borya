package net.donila.friend.debug;

import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;


import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

public final class ОтметкаМир {
   static final int КУСКОВ = 2;
   private static final DateTimeFormatter КОГДА = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

   private ОтметкаМир() {
   }

   public static Path папка() {
      return FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("отметки");
   }

   public static void сохранить(MinecraftServer сервер, int номер) {
      long начал = System.nanoTime();

      try {
         Path var10000 = папка();
         String var10001 = LocalDateTime.now().format(КОГДА);
         Path куда = var10000.resolve(var10001 + "_" + номер);
         Files.createDirectories(куда);
         Map<ServerLevel, Set<ChunkPos>> куски = new LinkedHashMap();
         StringBuilder что = new StringBuilder();
         ServerLevel верх = сервер.overworld();
         что.append(String.format(Locale.ROOT, "отметка %d; мир «%s», зерно %d; игровое время %d, день %d, время дня %d, %s%n", номер, сервер.getWorldData().getLevelName(), верх.getSeed(), верх.getGameTime(), верх.getDayTime() / 24000L, верх.getDayTime() % 24000L, верх.isThundering() ? "гроза" : (верх.isRaining() ? "дождь" : "ясно")));

         for(ServerPlayer игрок : сервер.getPlayerList().getPlayers()) {
            вокруг(куски, игрок.serverLevel(), игрок.chunkPosition());
            NbtIo.writeCompressed(игрок.saveWithoutId(new CompoundTag()), куда.resolve("ты.nbt"));
            что.append(String.format(Locale.ROOT, "ты: %.2f %.2f %.2f, %s%n", игрок.getX(), игрок.getY(), игрок.getZ(), игрок.serverLevel().dimension().location()));
         }

         int борь = 0;

         for(ServerLevel мир : сервер.getAllLevels()) {
            for(BoryaEntity боря : мир.getEntities(ModEntities.BORYA, (кто) -> true)) {
               ++борь;
               вокруг(куски, мир, боря.chunkPosition());
               CompoundTag весь = боря.saveWithoutId(new CompoundTag());
               весь.putString("id", EntityType.getKey(боря.getType()).toString());
               NbtIo.writeCompressed(весь, куда.resolve("боря-" + борь + ".nbt"));
               что.append(String.format(Locale.ROOT, "Боря %d: %.2f %.2f %.2f, %s, дело «%s»%n", борь, боря.getX(), боря.getY(), боря.getZ(), мир.dimension().location(), боря.tasks().now()));
            }
         }

         int всего = 0;

         for(Map.Entry<ServerLevel, Set<ChunkPos>> один : куски.entrySet()) {
            ServerLevel мир = (ServerLevel)один.getKey();
            ListTag список = new ListTag();

            for(ChunkPos p : (Set)один.getValue()) {
               LevelChunk кусок = мир.getChunkSource().getChunkNow(p.x, p.z);
               if (кусок != null) {
                  список.add(ChunkSerializer.write(мир, кусок));
               }
            }

            CompoundTag всё = new CompoundTag();
            всё.putString("мир", мир.dimension().location().toString());
            всё.put("куски", список);
            NbtIo.writeCompressed(всё, куда.resolve("куски-" + имяФайла(мир) + ".nbt"));
            всего += список.size();
            что.append(String.format(Locale.ROOT, "куски %s: %d из %d%n", мир.dimension().location(), список.size(), ((Set)один.getValue()).size()));
         }

         верх.getDataStorage().save();
         Path данные = сервер.getWorldPath(LevelResource.ROOT).resolve("data");
         Path данныеКуда = куда.resolve("данные");
         Files.createDirectories(данныеКуда);
         if (Files.isDirectory(данные, new LinkOption[0])) {
            Stream<Path> файлы = Files.list(данные);

            try {
               Objects.requireNonNull(файлы);

               for(Path ф : файлы::iterator) {
                  if (ф.getFileName().toString().startsWith("mcfriend_")) {
                     Files.copy(ф, данныеКуда.resolve(ф.getFileName()));
                  }
               }
            } catch (Throwable var20) {
               if (файлы != null) {
                  try {
                     файлы.close();
                  } catch (Throwable var18) {
                     var20.addSuppressed(var18);
                  }
               }

               throw var20;
            }

            if (файлы != null) {
               файлы.close();
            }
         }

         Files.writeString(куда.resolve("что.txt"), что.toString());
         Stream<Path> все = Files.walk(куда);

         long байт;
         try {
            байт = все.filter((x$0) -> Files.isRegularFile(x$0, new LinkOption[0])).mapToLong((фx) -> фx.toFile().length()).sum();
         } catch (Throwable var19) {
            if (все != null) {
               try {
                  все.close();
               } catch (Throwable var17) {
                  var19.addSuppressed(var17);
               }
            }

            throw var19;
         }

         if (все != null) {
            все.close();
         }

         McFriend.LOGGER.info("ОТМЕТКА {} | снимок мира: {} — кусков {}, Борь {}, {} КБ, {} мс", new Object[]{номер, куда.getFileName(), всего, борь, байт / 1024L, (System.nanoTime() - начал) / 1000000L});
      } catch (Exception беда) {
         McFriend.LOGGER.warn("ОТМЕТКА {} | снимок мира не сохранился: {}", номер, беда.toString());
      }

   }

   private static void вокруг(Map<ServerLevel, Set<ChunkPos>> куски, ServerLevel мир, ChunkPos середина) {
      Set<ChunkPos> свои = (Set)куски.computeIfAbsent(мир, (м) -> new LinkedHashSet());

      for(int dx = -2; dx <= 2; ++dx) {
         for(int dz = -2; dz <= 2; ++dz) {
            свои.add(new ChunkPos(середина.x + dx, середина.z + dz));
         }
      }

   }

   private static String имяФайла(ServerLevel мир) {
      return мир.dimension().location().toString().replace(':', '_').replace('/', '_');
   }
}
