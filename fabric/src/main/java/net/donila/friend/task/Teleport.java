package net.donila.friend.task;

import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Появление;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.skills.OpenSkills;
public final class Teleport {
   public static final double ДАЛЬ = (double)60.0F;
   public static final double ДАЛЬ_НА_БЕГУ = (double)20.0F;
   public static volatile boolean НА_БЕГУ_ТОЛЬКО_РЯДОМ = true;
   static final double БЕЖИШЬ_ОТ = (double)4.0F;
   static final double БЕЖИШЬ_ДО = (double)12.0F;
   static final double БЕЖИШЬ_ЗА_3С = (double)15.0F;
   static final long НА_БЕГУ_НЕ_ЧАЩЕ = 60L;
   public static final double ДОМОЙ_ДАЛЬ = (double)120.0F;
   private static final int ДОМОЙ_ВОКРУГ = 6;
   static final double БЛИЖЕ = (double)10.0F;
   static final double ДАЛЬШЕ = (double)16.0F;
   static final int ПЕРЕПАД = 4;
   static final double ОБЗОР = (double)80.0F;
   static final int ПРОВЕРЯТЬ = 20;
   private static final int ПОПЫТОК = 32;
   private static final Map<UUID, String> ОТКАЗ = new ConcurrentHashMap();
   private static final Map<UUID, Long> ОТКАЗ_В = new ConcurrentHashMap();
   static final long ОТКАЗ_РАЗ_В = 200L;
   private static final Map<UUID, ArrayDeque<Был>> ТЫ_БЫЛ = new ConcurrentHashMap();
   private static final Map<UUID, Long> НА_БЕГУ_В = new ConcurrentHashMap();
   static final double ЗА_СПИНУ_НЕ_БЛИЖЕ = (double)1.5F;
   private static final int ЗА_СПИНУ_ОБХОД = 300;
   static final int ВЫБРАТЬСЯ_ОТ = 16;
   static final int ВЫБРАТЬСЯ_ДО = 64;
   static final double ЭКРАН = (double)40.0F;
   public static volatile boolean НЕ_НА_ГЛАЗАХ = true;
   private static final int ОБХОД = 2000;
   private static final int[] ТУДА_И_ОБРАТНО = new int[]{0, 1, -1};
   static final double ВНИЗУ_БЛИЖЕ = (double)3.0F;
   static final double ВНИЗУ_ДАЛЬШЕ = (double)7.5F;

   static boolean держитсяРядом(BoryaEntity who) {
      return !НА_БЕГУ_ТОЛЬКО_РЯДОМ || who.switched("ходить за мной") || Появление.первыеДни(who.level()) || who.шахта().сам().тренировочнаяНочь(who);
   }

   private Teleport() {
   }

   public static void tick(BoryaEntity who) {
      if (who.tickCount % 20 == 0) {
         Level var2 = who.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var2;
            if (!who.ordered() && !who.isSleeping() && !who.кровать().несёт() && !окноОткрыто(who)) {
               if (Sleep.ночь(мир)) {
                  who.кровать().проверить(who);
               }

               if (Sleep.пораСпать(who)) {
                  return;
               }

               Player ты;
               boolean var10000;
               label149: {
                  дело = who.tasks().current();
                  ты = мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), (double)-1.0F, (кто) -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
                  if (дело instanceof Follow) {
                     Follow следом = (Follow)дело;
                     if (следом.неДойти(who)) {
                        var10000 = true;
                        break label149;
                     }
                  }

                  var10000 = false;
               }

               boolean неДойти = var10000;
               boolean бежишь = ты != null && тыБежишь(who, мир, ты);
               boolean наБегу = бежишь && !неДойти && держитсяРядом(who) && (double)who.distanceTo(ты) > (double)20.0F && (double)who.distanceTo(ты) <= (double)60.0F && наБегуМожно(who, мир, ты, дело instanceof Follow);
               if (ты != null && (!((double)who.distanceTo(ты) <= (double)60.0F) || неДойти || наБегу)) {
                  if (дело != null && !(дело instanceof NothingToDo) && !(дело instanceof Follow)) {
                     отказ(who, мир, "занят делом «" + дело.name() + "»");
                     return;
                  }

                  if (who.уДома()) {
                     отказ(who, мир, "живёт у дома без тебя");
                     return;
                  }

                  if (who.свояШахта().вПоходе()) {
                     отказ(who, мир, "в походе в свою шахту");
                     return;
                  }

                  if (who.шахта().нельзяЗаТобой()) {
                     отказ(who, мир, "ты в шахте, ему туда нельзя — ждёт, пока выйдешь");
                     return;
                  }

                  if (who.пешкомПослеСмерти()) {
                     if (неДойти && !who.естьКирка() && Where.подЗемлёй(мир, who.blockPosition())) {
                        int x = who.getBlockX();
                        int z = who.getBlockZ();
                        мир.getChunk(x >> 4, z >> 4);
                        BlockPos над = new BlockPos(x, мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                        if (наверх(who, над)) {
                           who.tasks().прервать(who, "наверх после твоей смерти");
                           McFriend.LOGGER.info("Боря: после твоей смерти под землёй дороги нет, кирки нет — наверх над собой, дальше пешком");
                           return;
                        }

                        отказ(who, мир, "после смерти под землёй без кирки — наверху над ним места не нашлось");
                        return;
                     }

                     отказ(who, мир, "после твоей смерти — пешком, пока не ближе 60");
                     return;
                  }

                  if (who.погода().вУкрытии()) {
                     отказ(who, мир, "в укрытии от дождя");
                     return;
                  }

                  if (!who.былРядом() && !who.шахта().можноПрыгнуть(who)) {
                     отказ(who, мир, "рядом с тобой не был — сперва дойдёт сам");
                     return;
                  }

                  if (видишь(ты, who.position(), (double)who.getBbHeight())) {
                     отказ(who, мир, "ты смотришь в его сторону");
                     return;
                  }

                  boolean тыПодЗемлёй = Теснота.подЗемлёй(мир, ты.blockPosition());
                  if (тыПодЗемлёй && !OpenSkills.шахта()) {
                     отказ(who, мир, "ты под землёй, а навыка «Шахта» нет");
                     return;
                  }

                  BlockPos куда = неДойти ? кТебе(мир, who, ты) : куда(мир, who, ты);
                  if (куда == null && !неДойти && тыПодЗемлёй) {
                     куда = кТебе(мир, who, ты);
                  }

                  if (куда == null) {
                     отказ(who, мир, "места рядом с тобой, где ты не видишь, не нашлось");
                     return;
                  }

                  double было = (double)who.distanceTo(ты);
                  who.tasks().прервать(who, "телепорт к тебе");
                  who.stop();
                  who.teleportTo((double)куда.getX() + (double)0.5F, Terrain.footHeight(мир, куда), (double)куда.getZ() + (double)0.5F);
                  who.setDeltaMovement(Vec3.ZERO);
                  who.resetFallDistance();
                  if (наБегу) {
                     НА_БЕГУ_В.put(who.getUUID(), мир.getGameTime());
                  }

                  McFriend.LOGGER.info("Боря: {} — был в {} бл, стал в {} бл, {}", new Object[]{неДойти ? "дороги нет, телепорт к тебе" : (наБегу ? "ты бежишь, телепорт к тебе" : "телепорт к тебе"), String.format("%.0f", было), String.format("%.1f", who.distanceTo(ты)), куда.toShortString()});
                  return;
               }

               return;
            }
         }
      }

   }

   public static boolean поближе(BoryaEntity who, Player ты) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (ты != null && ты.level() == мир && !видишь(ты, who.position(), (double)who.getBbHeight()) && !who.шахта().нельзяЗаТобой() && !who.пешкомПослеСмерти() && !окноОткрыто(who)) {
            BlockPos куда = куда(мир, who, ты);
            if (куда == null && Теснота.подЗемлёй(мир, ты.blockPosition())) {
               if (!OpenSkills.шахта()) {
                  отказ(who, мир, "поближе: ты под землёй, а навыка «Шахта» нет");
                  return false;
               }

               куда = кТебе(мир, who, ты);
            }

            if (куда == null) {
               отказ(who, мир, "поближе: места рядом с тобой, где ты не видишь, не нашлось");
               return false;
            }

            double было = (double)who.distanceTo(ты);
            who.stop();
            who.teleportTo((double)куда.getX() + (double)0.5F, Terrain.footHeight(мир, куда), (double)куда.getZ() + (double)0.5F);
            who.setDeltaMovement(Vec3.ZERO);
            who.resetFallDistance();
            McFriend.LOGGER.info("Боря: поближе к тебе по делу — был в {} бл, стал в {} бл, {}", new Object[]{String.format("%.0f", было), String.format("%.1f", who.distanceTo(ты)), куда.toShortString()});
            return true;
         }
      }

      return false;
   }

   public static boolean заСпину(BoryaEntity who, Player ты, double радиус) {
      Level var5 = who.level();
      if (var5 instanceof ServerLevel мир) {
         if (ты != null && !видишь(ты, who.position(), (double)who.getBbHeight()) && !who.пешкомПослеСмерти() && !окноОткрыто(who)) {
            double рост = (double)who.getBbHeight();
            BlockPos от = Terrain.footing(мир, ты.blockPosition(), рост);
            if (!Terrain.standable(мир, от, рост)) {
               return false;
            }

            Vec3 взгляд = ты.getViewVector(1.0F);
            double вперёдX = взгляд.x;
            double вперёдZ = взгляд.z;
            double длина = Math.hypot(вперёдX, вперёдZ);
            RandomSource жребий = who.getRandom();
            List<Место> места = new ArrayList();
            Heat жар = Heat.of(мир);
            Дорога.обойти(мир, от, рост, ТУДА_И_ОБРАТНО, 300, false, (клетка) -> Math.hypot((double)клетка.getX() + (double)0.5F - ты.getX(), (double)клетка.getZ() + (double)0.5F - ты.getZ()) <= радиус, (туда) -> {
               double dx = (double)туда.getX() + (double)0.5F - ты.getX();
               double dz = (double)туда.getZ() + (double)0.5F - ты.getZ();
               double даль = Math.hypot(dx, dz);
               if (даль >= (double)1.5F && !Terrain.climbable(мир, туда) && !Terrain.door(мир, туда) && безопасно(мир, туда, жар)) {
                  double сзади = длина < 0.01 ? (double)0.0F : -(вперёдX * dx + вперёдZ * dz) / (длина * даль);
                  места.add(new Место(туда, сзади + жребий.nextDouble() * 0.1));
               }

               return false;
            });
            места.sort(Comparator.comparingDouble(Место::цена).reversed());

            for(Место место : места) {
               BlockPos где = место.где();
               if (!видишь(ты, new Vec3((double)где.getX() + (double)0.5F, Terrain.footHeight(мир, где), (double)где.getZ() + (double)0.5F), рост)) {
                  double было = (double)who.distanceTo(ты);
                  who.stop();
                  who.teleportTo((double)где.getX() + (double)0.5F, Terrain.footHeight(мир, где), (double)где.getZ() + (double)0.5F);
                  who.setDeltaMovement(Vec3.ZERO);
                  who.resetFallDistance();
                  McFriend.LOGGER.info("Боря: к тебе за спину — был в {} бл, стал в {} бл, {}", new Object[]{String.format("%.0f", было), String.format("%.1f", who.distanceTo(ты)), где.toShortString()});
                  return true;
               }
            }

            return false;
         }
      }

      return false;
   }

   public static boolean кТебеНетДороги(BoryaEntity who, Player ты, String почему) {
      Level var4 = who.level();
      if (var4 instanceof ServerLevel мир) {
         if (ты != null && ты.level() == мир && !окноОткрыто(who)) {
            if (who.пешкомПослеСмерти()) {
               отказ(who, мир, почему + ": после твоей смерти — пешком");
               return false;
            }

            if (видишь(ты, who.position(), (double)who.getBbHeight())) {
               отказ(who, мир, почему + ": ты смотришь в его сторону");
               return false;
            }

            if (Теснота.подЗемлёй(мир, ты.blockPosition()) && !OpenSkills.шахта()) {
               отказ(who, мир, почему + ": ты под землёй, а навыка «Шахта» нет");
               return false;
            }

            BlockPos куда = кТебе(мир, who, ты);
            if (куда == null) {
               отказ(who, мир, почему + ": места рядом с тобой, где ты не видишь, не нашлось");
               return false;
            }

            double было = (double)who.distanceTo(ты);
            who.stop();
            who.teleportTo((double)куда.getX() + (double)0.5F, Terrain.footHeight(мир, куда), (double)куда.getZ() + (double)0.5F);
            who.setDeltaMovement(Vec3.ZERO);
            who.resetFallDistance();
            McFriend.LOGGER.info("Боря: {} — дороги нет, перенёсся к тебе: был в {} бл, стал в {} бл, {}", new Object[]{почему, String.format("%.0f", было), String.format("%.1f", who.distanceTo(ты)), куда.toShortString()});
            return true;
         }
      }

      return false;
   }

   private static boolean тыБежишь(BoryaEntity who, ServerLevel мир, Player ты) {
      long сейчас = мир.getGameTime();
      ArrayDeque<Был> было = (ArrayDeque)ТЫ_БЫЛ.computeIfAbsent(who.getUUID(), (кто) -> new ArrayDeque());
      if (!было.isEmpty() && (!((Был)было.peekLast()).кто().equals(ты.getUUID()) || сейчас - ((Был)было.peekLast()).когда() > 25L)) {
         было.clear();
      }

      было.addLast(new Был(сейчас, ты.getUUID(), ты.position()));

      while(было.size() > 4) {
         было.removeFirst();
      }

      if (было.size() < 4) {
         return false;
      } else {
         Vec3 прошлая = null;

         for(Был точка : было) {
            if (прошлая != null) {
               double шаг = Math.hypot(точка.где().x - прошлая.x, точка.где().z - прошлая.z);
               if (шаг < (double)4.0F || шаг > (double)12.0F) {
                  return false;
               }
            }

            прошлая = точка.где();
         }

         Vec3 первая = ((Был)было.peekFirst()).где();
         Vec3 последняя = ((Был)было.peekLast()).где();
         return Math.hypot(последняя.x - первая.x, последняя.z - первая.z) >= (double)15.0F;
      }
   }

   private static boolean наБегуМожно(BoryaEntity who, ServerLevel мир, Player ты, boolean бежитСам) {
      Long был = (Long)НА_БЕГУ_В.get(who.getUUID());
      if (бежитСам && был != null && мир.getGameTime() - был < 60L) {
         return false;
      } else {
         return !Where.подЗемлёй(мир, ты.blockPosition()) && !Where.подЗемлёй(мир, who.blockPosition());
      }
   }

   static void отказ(BoryaEntity who, ServerLevel мир, String почему) {
      long сейчас = мир.getGameTime();
      String было = (String)ОТКАЗ.get(who.getUUID());
      Long когда = (Long)ОТКАЗ_В.get(who.getUUID());
      if (!почему.equals(было) || когда == null || сейчас - когда >= 200L) {
         ОТКАЗ.put(who.getUUID(), почему);
         ОТКАЗ_В.put(who.getUUID(), сейчас);
         McFriend.LOGGER.info("Боря: перенос к тебе не вышел — {}", почему);
      }
   }

   public static boolean домой(BoryaEntity who, HomeMemory.Дом дом) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (!who.пешкомПослеСмерти()) {
            Player ты = ближний(мир, who);
            if (ты != null && !((double)who.distanceTo(ты) <= (double)120.0F)) {
               return перенести(мир, who, ты, BlockPos.containing(дом.x(), (double)дом.низ(), дом.z()), "ты далеко, сразу домой");
            }

            return false;
         }
      }

      return false;
   }

   public static boolean вМир(BoryaEntity who, BlockPos около, String почему) {
      Level var4 = who.level();
      if (!(var4 instanceof ServerLevel мир)) {
         return false;
      } else if (перенести(мир, who, (Player)null, около, почему)) {
         return true;
      } else {
         Heat жар = Heat.of(мир);

         for(int r = 8; r <= 48; r += 8) {
            for(int шаг = 0; шаг < 16; ++шаг) {
               double угол = (double)шаг * Math.PI / (double)8.0F;
               int x = около.getX() + (int)Math.round(Math.cos(угол) * (double)r);
               int z = около.getZ() + (int)Math.round(Math.sin(угол) * (double)r);
               мир.getChunk(x >> 4, z >> 4);
               BlockPos ноги = new BlockPos(x, мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
               if (Terrain.standable(мир, ноги, (double)who.getBbHeight()) && мир.getFluidState(ноги).isEmpty() && мир.getFluidState(ноги.below()).isEmpty() && безопасно(мир, ноги, жар)) {
                  who.stop();
                  who.teleportTo((double)ноги.getX() + (double)0.5F, Terrain.footHeight(мир, ноги), (double)ноги.getZ() + (double)0.5F);
                  who.setDeltaMovement(Vec3.ZERO);
                  who.resetFallDistance();
                  McFriend.LOGGER.info("Боря: {}, {} (в {} бл от места: ближе встать негде)", new Object[]{почему, ноги.toShortString(), r});
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static boolean наверх(BoryaEntity who, BlockPos куда) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (!окноОткрыто(who)) {
            return перенести(мир, who, ближний(мир, who), куда, "застрял внизу, сам наверх");
         }
      }

      return false;
   }

   public static boolean окноОткрыто(BoryaEntity who) {
      if (who.getServer() == null) {
         return false;
      } else {
         for(ServerPlayer п : who.getServer().getPlayerList().getPlayers()) {
            AbstractContainerMenu var4 = п.containerMenu;
            if (var4 instanceof ОкноБори) {
               ОкноБори окно = (ОкноБори)var4;
               if (окно.чей() == who) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static boolean выбраться(BoryaEntity who, HomeMemory.Дом дом) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (дом != null && !окноОткрыто(who)) {
            Player ты = ближний(мир, who);
            if (ты != null && видишь(ты, who.position(), (double)who.getBbHeight())) {
               return false;
            }

            int x = who.getBlockX();
            int z = who.getBlockZ();
            if (Where.подЗемлёй(мир, who.blockPosition())) {
               мир.getChunk(x >> 4, z >> 4);
               return перенести(мир, who, ты, new BlockPos(x, мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z), "застрял под землёй по дороге домой, сам наверх");
            }

            double dx = дом.x() - who.getX();
            double dz = дом.z() - who.getZ();
            double до = Math.hypot(dx, dz);
            Heat жар = Heat.of(мир);
            if (до < (double)1.0F) {
               return false;
            }

            for(int r = 16; (double)r <= Math.min((double)64.0F, до); r += 8) {
               for(double угол : new double[]{(double)0.0F, 0.35, -0.35, 0.7, -0.7}) {
                  double c = Math.cos(угол);
                  double s = Math.sin(угол);
                  int tx = Mth.floor(who.getX() + (dx * c - dz * s) / до * (double)r);
                  int tz = Mth.floor(who.getZ() + (dx * s + dz * c) / до * (double)r);
                  мир.getChunk(tx >> 4, tz >> 4);
                  BlockPos ноги = new BlockPos(tx, мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz), tz);
                  if (Terrain.standable(мир, ноги, (double)who.getBbHeight()) && мир.getFluidState(ноги).isEmpty() && мир.getFluidState(ноги.below()).isEmpty() && безопасно(мир, ноги, жар) && (ты == null || !видишь(ты, Vec3.atBottomCenterOf(ноги), (double)who.getBbHeight()))) {
                     who.stop();
                     who.teleportTo((double)ноги.getX() + (double)0.5F, Terrain.footHeight(мир, ноги), (double)ноги.getZ() + (double)0.5F);
                     who.setDeltaMovement(Vec3.ZERO);
                     who.resetFallDistance();
                     McFriend.LOGGER.info("Боря: застрял по дороге домой — выбрался в сторону дома на {} бл, {}", r, ноги.toShortString());
                     return true;
                  }
               }
            }

            return false;
         }
      }

      return false;
   }

   public static boolean наЭкране(Player ты, BoryaEntity who) {
      Vec3 ноги = who.position();
      double рост = (double)who.getBbHeight();
      return вКонусе(ты, ноги.add((double)0.0F, 0.2, (double)0.0F)) || вКонусе(ты, ноги.add((double)0.0F, рост / (double)2.0F, (double)0.0F)) || вКонусе(ты, ноги.add((double)0.0F, рост - 0.1, (double)0.0F));
   }

   private static boolean вКонусе(Player ты, Vec3 точка) {
      Vec3 глаза = ты.getEyePosition();
      Vec3 до = точка.subtract(глаза);
      double длина = до.length();
      if (длина < 0.01) {
         return true;
      } else {
         return ты.getViewVector(1.0F).dot(до) / длина < Math.cos(Math.toRadians((double)40.0F)) ? false : Sights.видноТочку(ты, глаза, точка);
      }
   }

   private static Player ближний(ServerLevel мир, BoryaEntity who) {
      return мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), (double)-1.0F, (кто) -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
   }

   private static boolean перенести(ServerLevel мир, BoryaEntity who, Player ты, BlockPos около, String почему) {
      if (ты != null && видишь(ты, who.position(), (double)who.getBbHeight())) {
         return false;
      } else {
         for(int dx = -6; dx <= 6; dx += 6) {
            for(int dz = -6; dz <= 6; dz += 6) {
               мир.getChunk(около.offset(dx, 0, dz));
            }
         }

         Heat жар = Heat.of(мир);
         double рост = (double)who.getBbHeight();
         BlockPos куда = Spots.near(мир, Spots.of(мир), около, 0, 6, 3, 3, около, рост, (место) -> безопасно(мир, место, жар) && (ты == null || !НЕ_НА_ГЛАЗАХ || !видишь(ты, new Vec3((double)место.getX() + (double)0.5F, Terrain.footHeight(мир, место), (double)место.getZ() + (double)0.5F), рост)));
         if (куда == null) {
            return false;
         } else {
            who.stop();
            who.teleportTo((double)куда.getX() + (double)0.5F, Terrain.footHeight(мир, куда), (double)куда.getZ() + (double)0.5F);
            who.setDeltaMovement(Vec3.ZERO);
            who.resetFallDistance();
            McFriend.LOGGER.info("Боря: {}, {}", почему, куда.toShortString());
            return true;
         }
      }
   }

   private static BlockPos куда(ServerLevel мир, BoryaEntity who, Player ты) {
      RandomSource жребий = who.getRandom();
      Heat жар = Heat.of(мир);
      double кБоре = Math.atan2(who.getZ() - ты.getZ(), who.getX() - ты.getX());

      for(int попытка = 0; попытка < 32; ++попытка) {
         double угол = кБоре + (жребий.nextDouble() - (double)0.5F) * Math.PI;
         double даль = (double)10.0F + жребий.nextDouble() * (double)6.0F;
         int x = Mth.floor(ты.getX() + Math.cos(угол) * даль);
         int z = Mth.floor(ты.getZ() + Math.sin(угол) * даль);
         if (мир.hasChunkAt(new BlockPos(x, ты.getBlockY(), z))) {
            int поверх = мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(поверх - ты.getBlockY()) <= 4) {
               BlockPos ноги = Spots.ground(мир, x, z, поверх, 0, 0, (double)who.getBbHeight());
               if (ноги != null && безопасно(мир, ноги, жар) && !видишь(ты, new Vec3((double)x + (double)0.5F, Terrain.footHeight(мир, ноги), (double)z + (double)0.5F), (double)who.getBbHeight())) {
                  return ноги;
               }
            }
         }
      }

      return null;
   }

   private static BlockPos кТебе(ServerLevel мир, BoryaEntity who, Player ты) {
      double рост = (double)who.getBbHeight();
      boolean низ = Теснота.подЗемлёй(мир, ты.blockPosition());
      BlockPos от = Terrain.footing(мир, ты.blockPosition(), рост);
      if (!Terrain.standable(мир, от, рост)) {
         return null;
      } else {
         RandomSource жребий = who.getRandom();
         List<Место> места = new ArrayList();
         Heat жар = Heat.of(мир);
         Дорога.обойти(мир, от, рост, ТУДА_И_ОБРАТНО, 2000, false, (клетка) -> Math.hypot((double)клетка.getX() + (double)0.5F - ты.getX(), (double)клетка.getZ() + (double)0.5F - ты.getZ()) <= (double)16.0F, (туда) -> {
            if (!Terrain.climbable(мир, туда) && !Terrain.door(мир, туда) && безопасно(мир, туда, жар)) {
               места.add(new Место(туда, низ ? ценаВнизу(who, ты, туда, жребий) : цена(who, ты, туда, жребий)));
            }

            return false;
         });
         места.sort(Comparator.comparingDouble(Место::цена).reversed());

         for(Место место : места) {
            BlockPos где = место.где();
            if (!видишь(ты, new Vec3((double)где.getX() + (double)0.5F, Terrain.footHeight(мир, где), (double)где.getZ() + (double)0.5F), рост)) {
               return где;
            }
         }

         return null;
      }
   }

   private static double цена(BoryaEntity who, Player ты, BlockPos где, RandomSource жребий) {
      double dx = (double)где.getX() + (double)0.5F - ты.getX();
      double dz = (double)где.getZ() + (double)0.5F - ты.getZ();
      double даль = Math.hypot(dx, dz);
      if (даль < (double)10.0F) {
         return даль;
      } else {
         boolean своя = dx * (who.getX() - ты.getX()) + dz * (who.getZ() - ты.getZ()) > (double)0.0F;
         return (своя ? (double)200.0F : (double)100.0F) + жребий.nextDouble();
      }
   }

   private static double ценаВнизу(BoryaEntity who, Player ты, BlockPos где, RandomSource жребий) {
      double dx = (double)где.getX() + (double)0.5F - ты.getX();
      double dz = (double)где.getZ() + (double)0.5F - ты.getZ();
      double даль = Math.hypot(dx, dz);
      if (даль < (double)3.0F) {
         return даль;
      } else if (даль > (double)7.5F) {
         return (double)50.0F - даль;
      } else {
         boolean своя = dx * (who.getX() - ты.getX()) + dz * (who.getZ() - ты.getZ()) > (double)0.0F;
         return (своя ? (double)200.0F : (double)100.0F) + жребий.nextDouble();
      }
   }

   private static boolean безопасно(ServerLevel мир, BlockPos ноги, Heat жар) {
      BlockState под = мир.getBlockState(ноги.below());
      BlockState тут = мир.getBlockState(ноги);
      return !Terrain.burning(мир, ноги) && !Terrain.burning(мир, ноги.below()) && !под.is(Blocks.MAGMA_BLOCK) && !под.is(Blocks.CAMPFIRE) && !под.is(Blocks.SOUL_CAMPFIRE) && !под.is(Blocks.CACTUS) && !тут.is(Blocks.FIRE) && !тут.is(Blocks.SOUL_FIRE) && !тут.is(Blocks.POWDER_SNOW) && !тут.is(Blocks.SWEET_BERRY_BUSH) && !тут.is(Blocks.COBWEB) && жар.body(ноги) >= 3;
   }

   private static boolean видишь(Player ты, Vec3 ноги, double рост) {
      return видишь(ты, ноги.add((double)0.0F, 0.2, (double)0.0F)) || видишь(ты, ноги.add((double)0.0F, рост / (double)2.0F, (double)0.0F)) || видишь(ты, ноги.add((double)0.0F, рост - 0.1, (double)0.0F));
   }

   private static boolean видишь(Player ты, Vec3 точка) {
      Vec3 глаза = ты.getEyePosition();
      Vec3 до = точка.subtract(глаза);
      double длина = до.length();
      if (длина < 0.01) {
         return true;
      } else {
         return ты.getViewVector(1.0F).dot(до) / длина < Math.cos(Math.toRadians((double)80.0F)) ? false : Sights.видноТочку(ты, глаза, точка);
      }
   }

   private static record Был(long когда, UUID кто, Vec3 где) {
   }

   private static record Место(BlockPos где, double цена) {
   }
}
