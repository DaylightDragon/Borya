package net.donila.friend.entity;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;


import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.mind.Settings;
public final class ЗлыеВокругБори {
   private static final double ИГРОК_БЛИЗКО = (double)128.0F;
   private static final int КУСКОВ_НА_ПРЕДЕЛ = 289;
   private static final Map<ServerLevel, List<Vec3>> ГДЕ = new WeakHashMap();
   public static long дал;

   private ЗлыеВокругБори() {
   }

   public static double ближе(double игроку, Level мир, double x, double y, double z) {
      List var10000;
      if (мир instanceof ServerLevel с) {
         var10000 = (List)ГДЕ.get(с);
      } else {
         var10000 = null;
      }

      List<Vec3> бори = var10000;
      if (бори == null) {
         return игроку;
      } else {
         double d = игроку;

         for(Vec3 б : бори) {
            d = Math.min(d, б.distanceToSqr(x, y, z));
         }

         return d;
      }
   }

   public static void тик(ServerLevel мир) {
      List<? extends BoryaEntity> бори = мир.getEntities(ModEntities.BORYA, (бx) -> бx.isAlive());
      if (бори.isEmpty()) {
         ГДЕ.remove(мир);
      } else {
         List<Vec3> где = new ArrayList(бори.size());

         for(BoryaEntity б : бори) {
            где.add(б.position());
         }

         ГДЕ.put(мир, где);
         if (мир.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) && мир.getDifficulty() != Difficulty.PEACEFUL && мир.getServer().isSpawningMonsters()) {
            Set<Long> куски = куски(мир, бори);
            if (!куски.isEmpty()) {
               int предел = MobCategory.MONSTER.getMaxInstancesPerChunk() * куски.size() / 289;
               int[] злых = new int[]{злых(мир, куски)};
               if (злых[0] < предел) {
                  List<Long> порядок = new ArrayList(куски);
                  Collections.shuffle(порядок, new Random(мир.random.nextLong()));

                  for(long к : порядок) {
                     if (злых[0] >= предел) {
                        break;
                     }

                     LevelChunk кусок = мир.getChunkSource().getChunkNow(ChunkPos.getX(к), ChunkPos.getZ(к));
                     if (кусок != null) {
                        NaturalSpawner.spawnCategoryForChunk(MobCategory.MONSTER, мир, кусок, (тип, место, ч) -> злых[0] < предел, (моб, ч) -> {
                           int var10002 = злых[0]++;
                           ++дал;
                        });
                     }
                  }

               }
            }
         }
      }
   }

   public static Set<Long> куски(ServerLevel мир, List<? extends BoryaEntity> бори) {
      int радиус = Math.max(0, Settings.get().ownLoading() - 2);
      Set<Long> куски = new LinkedHashSet();

      for(BoryaEntity б : бори) {
         ChunkPos ц = б.chunkPosition();

         for(int dx = -радиус; dx <= радиус; ++dx) {
            for(int dz = -радиус; dz <= радиус; ++dz) {
               ChunkPos к = new ChunkPos(ц.x + dx, ц.z + dz);
               if (!игрокБлизко(мир, к) && мир.isNaturalSpawningAllowed(к) && мир.getWorldBorder().isWithinBounds(к)) {
                  куски.add(к.toLong());
               }
            }
         }
      }

      return куски;
   }

   private static boolean игрокБлизко(ServerLevel мир, ChunkPos к) {
      double x = (double)к.getMiddleBlockX();
      double z = (double)к.getMiddleBlockZ();

      for(ServerPlayer игрок : мир.players()) {
         double dx = x - игрок.getX();
         double dz = z - игрок.getZ();
         if (!игрок.isSpectator() && dx * dx + dz * dz < (double)16384.0F) {
            return true;
         }
      }

      return false;
   }

   public static int злых(ServerLevel мир, Set<Long> куски) {
      int x0 = Integer.MAX_VALUE;
      int z0 = Integer.MAX_VALUE;
      int x1 = Integer.MIN_VALUE;
      int z1 = Integer.MIN_VALUE;

      for(long к : куски) {
         x0 = Math.min(x0, ChunkPos.getX(к));
         z0 = Math.min(z0, ChunkPos.getZ(к));
         x1 = Math.max(x1, ChunkPos.getX(к));
         z1 = Math.max(z1, ChunkPos.getZ(к));
      }

      AABB рамка = new AABB((double)x0 * (double)16.0F, (double)мир.getMinBuildHeight(), (double)z0 * (double)16.0F, (double)(x1 + 1) * (double)16.0F, (double)мир.getMaxBuildHeight(), (double)(z1 + 1) * (double)16.0F);
      return мир.getEntitiesOfClass(Mob.class, рамка, (м) -> м.getType().getCategory() == MobCategory.MONSTER && !м.isPersistenceRequired() && !м.requiresCustomPersistence() && куски.contains(ChunkPos.asLong(м.blockPosition()))).size();
   }
}
