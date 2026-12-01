package net.donila.friend.task;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.tags.FluidTags;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Direction;


import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Breaking;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
public final class Замурован implements Task {
   static final int RANK = 12;
   static final int ДАЛЬ = 32;
   static final int ОТКРЫТО_КЛЕТОК = 800;
   static final long ЖДЁТ = 200L;
   static final long ВОРЧИТ_РАЗ_В = 400L;
   static final double ДОСТАЁТ = (double)4.0F;
   static final float НЕ_СЛОМАТЬ = 30.0F;
   static final int ИЩЕТ_ВЫХОД = 64;
   static final int ОТОЙТИ = 5;
   static final long ВЫХОДИТ_ТИКОВ = 400L;
   static final int КРЫША_ДО = 8;
   static final double ДОШЁЛ = 0.6;
   static final double ПОВЕРНУЛСЯ = (double)25.0F;
   static final int ОБХОД_ДО = 4096;
   static final long ДЕРЖУ_ТИКОВ = 2400L;
   private static UUID держу;
   private static long держуС;
   private boolean история;
   private final LongOpenHashSet пробил = new LongOpenHashSet();
   private LongOpenHashSet карманНачала;
   private long закладСмотрелВ;
   private long предупредилВ = -1L;
   private final LongOpenHashSet заложено = new LongOpenHashSet();
   private boolean сломалЗаложенное;
   private long уходитС;
   private Player уходитКому;
   private Lines.Фраза предупреждение;
   private long договорилВ = -1L;
   static final long ВТОРОЙ_НЕ_РАНЬШЕ = 100L;
   static final double ЗЛОЙ_БЛИЖЕ = (double)16.0F;
   static final int ЛАВА_БЛИЖЕ = 2;
   static final long ПРОЩАЙ_ДОЛЬШЕ = 400L;
   private Фаза фаза;
   private long обидаБыла;
   private long с;
   private long ворчалВ;
   private BlockPos цель;
   private double сделано;
   private int взмах;
   private int шлюВ;
   private BlockPos сказалЗа;
   private long смотрелВ;
   private int поход;
   private LongOpenHashSet карман;
   private BlockPos сломал;
   private BlockPos наружу;
   private boolean крышка;

   public Замурован() {
      this.фаза = Фаза.ЖДЁТ;
      this.обидаБыла = -1L;
      this.поход = -1;
   }

   public static void держать(BoryaEntity who) {
      держу = who.getUUID();
      держуС = who.level().getGameTime();
   }

   private static boolean держу(BoryaEntity who, ServerLevel мир) {
      if (!who.getUUID().equals(держу)) {
         return false;
      } else if (who.враги().ближний(who, (double)16.0F) == null && мир.getGameTime() - держуС <= 2400L && !Sleep.тыЛёг(мир, who) && Placed.of(мир).свежие(who.blockPosition(), 32, держуС + 1L).isEmpty()) {
         return true;
      } else {
         держу = null;
         return false;
      }
   }

   public String name() {
      return "замурован";
   }

   public int rank() {
      return 12;
   }

   public String doing() {
      String var10000;
      switch (this.фаза.ordinal()) {
         case 0 -> var10000 = "ждёт, что откроешь";
         case 1 -> var10000 = "ломает выход";
         case 2 -> var10000 = "не сломать, ворчит";
         case 3 -> var10000 = "выходит наружу";
         case 4 -> var10000 = "уходит навсегда";
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   public boolean claims(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (!who.isSleeping() && !who.вОбмороке()) {
            if (who.замуровал() == null && !держу(who, мир)) {
               List<BlockPos> свежие = Placed.of(мир).свежие(who.blockPosition(), 32, this.смотрелВ);
               this.смотрелВ = мир.getGameTime();
               if (свежие.isEmpty()) {
                  return false;
               }

               LongOpenHashSet клетки = закрыт(мир, who.blockPosition(), (BlockPos)null);
               if (клетки == null) {
                  return false;
               }

               for(int i = свежие.size() - 1; i >= 0; --i) {
                  BlockPos блок = (BlockPos)свежие.get(i);
                  if (!пусто(мир, блок, (BlockPos)null) && (закрыт(мир, who.blockPosition(), блок) == null || закрылСверху(мир, клетки, блок))) {
                     Player ты = мир.getNearestPlayer((double)блок.getX() + (double)0.5F, (double)блок.getY() + (double)0.5F, (double)блок.getZ() + (double)0.5F, (double)32.0F, false);
                     if (!внутри(клетки, ты)) {
                        who.замуровал(блок, ты == null ? null : ты.getUUID());
                        McFriendFabric.LOGGER.info("Боря: замуровал — блок {} закрыл последний выход, я в {}", блок.toShortString(), who.blockPosition().toShortString());
                        return true;
                     }

                     McFriendFabric.LOGGER.info("Боря: блок {} закрыл выход, но ты внутри со мной — укрытие", блок.toShortString());
                  }
               }

               return false;
            }

            return true;
         }
      }

      return false;
   }

   public void begin(BoryaEntity who) {
      long сейчас = who.level().getGameTime();
      if (!this.история && who.замуровал() != null) {
         Level var5 = who.level();
         if (var5 instanceof ServerLevel) {
            ServerLevel мирИстории = (ServerLevel)var5;
            this.началоИстории(who, мирИстории, сейчас);
         }
      }

      who.stop();
      this.фаза = Фаза.ЖДЁТ;
      this.с = сейчас;
      this.цель = null;
      this.сделано = (double)0.0F;
      this.поход = -1;
      this.карман = null;
      this.крышка = false;
      if (who.замуровал() != null) {
         Level var7 = who.level();
         if (var7 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var7;
            this.карман = закрыт(мир, who.blockPosition(), (BlockPos)null);
            this.крышка = this.карман != null && закрыт(мир, who.blockPosition(), who.замуровал()) != null;
         }
      }

      this.сломал = null;
      this.наружу = null;
      if (who.замуровал() != null && !who.замуровал().equals(this.сказалЗа)) {
         this.сказалЗа = who.замуровал();
         this.обидаБыла = who.обиделсяДо();
         who.обиделсяЗаСтену(сейчас + 1200L);
         this.ворчать(who, Lines.ЗАМУРОВАН_ЗАЧЕМ);
      }

   }

   public void tick(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (this.фаза == Фаза.УХОДИТ) {
            this.уходит(who, мир);
         } else if (!this.история || !this.закладЗаметил(who, мир)) {
            if (this.фаза == Фаза.ВЫХОДИТ) {
               this.выходит(who, мир);
            } else if (who.замуровал() != null) {
               long сейчас = мир.getGameTime();
               Player ты = кто(мир, who);
               if (сейчас % 10L != 0L || ты == null || !this.укрытие(who, мир, ты)) {
                  if (сейчас % 10L == 0L && закрыт(мир, who.blockPosition(), (BlockPos)null) == null) {
                     this.выходЕсть(who, мир);
                  } else if (this.крышка && this.сломал == null && пусто(мир, who.замуровал(), (BlockPos)null)) {
                     this.простил(who);
                     this.выкопаться(who, мир);
                  } else {
                     switch (this.фаза.ordinal()) {
                        case 0:
                           if (ты != null) {
                              Gaze.глазами(who, (Entity)ты);
                           }

                           if (сейчас - this.с >= 200L) {
                              who.обиделсяЗаСтену(сейчас + 1200L);
                              if (следующий(мир, who) == null && !можноВыкопать(мир, who)) {
                                 this.фаза = Фаза.ВОРЧИТ;
                                 this.ворчалВ = сейчас;
                                 McFriendFabric.LOGGER.info("Боря: замуровал — сломать нечего, ворчу");
                              } else {
                                 this.фаза = Фаза.ЛОМАЕТ;
                                 who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_ЛОМАЮ);
                                 McFriendFabric.LOGGER.info("Боря: замуровал — не открыл, ломаю сам");
                              }
                           }
                           break;
                        case 1:
                           this.ломает(who, мир);
                           break;
                        case 2:
                           if (ты != null) {
                              Gaze.глазами(who, (Entity)ты);
                           }

                           if (сейчас - this.ворчалВ >= 400L) {
                              this.ворчалВ = сейчас;
                              who.обиделсяЗаСтену(сейчас + 1200L);
                              this.ворчать(who, Lines.ЗАМУРОВАН_ЗАЧЕМ);
                           }
                     }

                  }
               }
            }
         }
      }
   }

   private void ворчать(BoryaEntity who, ResourceLocation вид) {
      Level level = who.level();
      if (level instanceof ServerLevel мир) {
         Player ты = кто(мир, who);
         if (ты instanceof Player) {
            who.ворчать(вид, Set.of(), ты);
         }
      }

   }

   private static Player кто(ServerLevel мир, BoryaEntity who) {
      return who.замуровалКто() == null ? мир.getNearestPlayer(who, (double)64.0F) : мир.getPlayerByUUID(who.замуровалКто());
   }

   private void простил(BoryaEntity who) {
      who.обиделсяДо(this.обидаБыла);
      McFriendFabric.LOGGER.info("Боря: замуровал — ты сам откопал, не злюсь");
   }

   private void выходЕсть(BoryaEntity who, ServerLevel мир) {
      if (this.сломал == null) {
         this.простил(who);
      }

      BlockPos от = this.сломал != null ? this.сломал : who.замуровал();
      BlockPos куда = от != null && this.карман != null ? наружу(мир, who.blockPosition(), от, this.карман) : null;
      McFriendFabric.LOGGER.info("Боря: замуровал — выход есть{}", куда == null ? ", всё" : ", выхожу в " + куда.toShortString());
      this.уйти(who, мир, куда);
   }

   private void выкопаться(BoryaEntity who, ServerLevel мир) {
      BlockPos куда = наверху(мир, who.blockPosition());
      McFriendFabric.LOGGER.info("Боря: замуровал — выкапываюсь{}", куда == null ? ", некуда" : " в " + куда.toShortString());
      this.уйти(who, мир, куда);
   }

   private void уйти(BoryaEntity who, ServerLevel мир, BlockPos куда) {
      who.замуровал((BlockPos)null, (UUID)null);
      this.сказалЗа = null;
      who.eyes().отпустить();
      who.hurry(false);
      if (куда != null && who.sendTo(куда)) {
         this.фаза = Фаза.ВЫХОДИТ;
         this.наружу = куда;
         this.с = мир.getGameTime();
         this.поход = who.trip();
      } else {
         this.конецИстории("выход есть, идти некуда");
      }

   }

   private void нечегоЛомать(BoryaEntity who, ServerLevel мир) {
      if (можноВыкопать(мир, who)) {
         this.выкопаться(who, мир);
      } else {
         McFriendFabric.LOGGER.info("Боря: замуровал — сломать нечего, ворчу");
         this.фаза = Фаза.ВОРЧИТ;
         this.ворчалВ = мир.getGameTime();
      }
   }

   private void выходит(BoryaEntity who, ServerLevel мир) {
      double dx = (double)this.наружу.getX() + (double)0.5F - who.getX();
      double dz = (double)this.наружу.getZ() + (double)0.5F - who.getZ();
      boolean дошёл = dx * dx + dz * dz <= 0.36;
      if (!дошёл && мир.getGameTime() % 10L == 0L) {
         List<BlockPos> свежие = Placed.of(мир).свежие(who.blockPosition(), 32, this.с - 20L);
         LongOpenHashSet клетки = свежие.isEmpty() ? null : закрыт(мир, who.blockPosition(), (BlockPos)null);
         BlockPos твой = клетки == null ? null : закрывший(мир, who, свежие);
         if (твой != null) {
            McFriendFabric.LOGGER.info("Боря: замуровал — выхожу, а ты закрыл проход блоком {}: ломаю его", твой.toShortString());
            this.снова(who, мир, клетки, твой);
            return;
         }
      }

      if (дошёл || who.trip() != this.поход || мир.getGameTime() - this.с > 400L) {
         if (who.trip() == this.поход) {
            who.stop();
         }

         this.поход = -1;
         LongOpenHashSet клетки = дошёл ? null : закрыт(мир, who.blockPosition(), (BlockPos)null);
         if (клетки != null) {
            McFriendFabric.LOGGER.info("Боря: замуровал — встал в {}, а выхода нет: не вышел, ломаю дальше", who.blockPosition().toShortString());
            this.снова(who, мир, клетки, (BlockPos)null);
            return;
         }

         McFriendFabric.LOGGER.info("Боря: замуровал — вышел, я в {}", who.blockPosition().toShortString());
         this.фаза = Фаза.ЖДЁТ;
         this.конецИстории("вышел");
      }

   }

   private void снова(BoryaEntity who, ServerLevel мир, LongOpenHashSet клетки, BlockPos твой) {
      if (who.trip() == this.поход) {
         who.stop();
      }

      this.поход = -1;
      Player ты = мир.getNearestPlayer(who, (double)64.0F);
      who.замуровал(твой != null ? твой : who.blockPosition(), ты == null ? null : ты.getUUID());
      this.карман = клетки;
      this.крышка = false;
      this.цель = null;
      this.фаза = Фаза.ЛОМАЕТ;
   }

   private static BlockPos закрывший(ServerLevel мир, BoryaEntity who, List<BlockPos> свежие) {
      BlockPos ноги = who.blockPosition();

      for(int i = свежие.size() - 1; i >= 0; --i) {
         BlockPos блок = (BlockPos)свежие.get(i);
         if (!пусто(мир, блок, (BlockPos)null) && можноСломать(мир, блок) && закрыт(мир, ноги, блок) == null) {
            return блок;
         }
      }

      for(int i = свежие.size() - 1; i >= 0; --i) {
         BlockPos блок = (BlockPos)свежие.get(i);
         if (!пусто(мир, блок, (BlockPos)null) && можноСломать(мир, блок) && блок.distSqr(ноги) <= (double)36.0F) {
            return блок;
         }
      }

      return null;
   }

   private void ломает(BoryaEntity who, ServerLevel мир) {
      if (this.цель == null || мир.getBlockState(this.цель).isAir()) {
         LongOpenHashSet клетки = закрыт(мир, who.blockPosition(), (BlockPos)null);
         if (клетки == null) {
            this.выходЕсть(who, мир);
            return;
         }

         this.карман = клетки;
         this.цель = следующий(мир, who);
         this.сделано = (double)0.0F;
         if (this.цель == null) {
            this.нечегоЛомать(who, мир);
            return;
         }

         McFriendFabric.LOGGER.info("Боря: замуровал — ломаю {}", this.цель.toShortString());
      }

      BlockPos где = this.цель;
      BlockState блок = мир.getBlockState(где);
      Vec3 середина = Vec3.atCenterOf(где);
      if (who.getEyePosition().distanceTo(середина) > (double)4.0F) {
         if (who.trip() != this.поход && who.tickCount - this.шлюВ >= 40) {
            BlockPos ближе = поближе(мир, who, где);
            if (ближе.equals(who.blockPosition())) {
               this.цель = null;
               this.нечегоЛомать(who, мир);
               return;
            }

            this.шлюВ = who.tickCount;
            who.eyes().отпустить();
            who.hurry(true);
            who.sendTo(ближе);
            this.поход = who.trip();
         }

      } else {
         if (who.trip() == this.поход) {
            who.stop();
         }

         this.поход = -1;
         Gaze.глазами(who, середина);
         double вбокX = середина.x - who.getX();
         double вбокZ = середина.z - who.getZ();
         if (!(вбокX * вбокX + вбокZ * вбокZ > (double)1.0F) || !(Gaze.вбокДо(who, середина) > (double)25.0F)) {
            if (this.взмах++ % 5 == 0) {
               who.swing(InteractionHand.MAIN_HAND);
               SoundType звук = блок.getSoundType();
               мир.playSound((Player)null, где, звук.getHitSound(), SoundSource.BLOCKS, (звук.getVolume() + 1.0F) / 8.0F, звук.getPitch() * 0.5F);
            }

            this.сделано += (double)1.0F / Math.max((double)1.0F, Breaking.ticks(мир, где, блок, (LivingEntity)who));
            мир.destroyBlockProgress(who.getId(), где, Math.min(9, (int)(this.сделано * (double)10.0F)));
            if (this.сделано >= (double)1.0F) {
               мир.destroyBlockProgress(who.getId(), где, -1);
               мир.destroyBlock(где, true, who);
               this.сломал = где;
               this.цель = null;
               this.пробил.add(где.asLong());
               if (this.заложено.contains(где.asLong())) {
                  this.сломалЗаложенное = true;
                  McFriendFabric.LOGGER.info("Боря: замуровал — снова сломал то, что ты заложил после предупреждения");
               }
            }

         }
      }
   }

   private static BlockPos следующий(ServerLevel мир, BoryaEntity who) {
      BlockPos ключ = who.замуровал();
      BlockPos ноги = who.blockPosition();
      if (ключ != null && можноСломать(мир, ключ)) {
         return ключ;
      } else {
         LongOpenHashSet клетки = закрыт(мир, ноги, (BlockPos)null);
         if (клетки == null) {
            return null;
         } else {
            Placed отметки = Placed.of(мир);
            LongOpenHashSet смотрел = new LongOpenHashSet();
            List<BlockPos> твои = new ArrayList();
            LongIterator var8 = клетки.iterator();

            while(var8.hasNext()) {
               long к = (Long)var8.next();
               BlockPos клетка = BlockPos.of(к);
               List<BlockPos> вокруг = стены(клетка);
               вокруг.add(клетка.below());

               for(BlockPos с : вокруг) {
                  if (смотрел.add(с.asLong()) && отметки.есть(с) && можноСломать(мир, с)) {
                     твои.add(с);
                  }
               }
            }

            if (твои.isEmpty()) {
               return null;
            } else {
               твои.sort(Comparator.comparingDouble((сx) -> сx.distSqr(ноги)));

               for(BlockPos с : твои.subList(0, Math.min(64, твои.size()))) {
                  if (закрыт(мир, ноги, с) == null) {
                     return с;
                  }
               }

               return (BlockPos)твои.get(0);
            }
         }
      }
   }

   private static List<BlockPos> стены(BlockPos клетка) {
      List<BlockPos> вокруг = new ArrayList(List.of(клетка.above(2)));

      for(Direction сторона : Direction.Plane.HORIZONTAL) {
         вокруг.add(клетка.relative(сторона));
         вокруг.add(клетка.above().relative(сторона));
      }

      return вокруг;
   }

   private static boolean можноВыкопать(ServerLevel мир, BoryaEntity who) {
      LongOpenHashSet клетки = закрыт(мир, who.blockPosition(), (BlockPos)null);
      if (клетки == null) {
         return false;
      } else {
         Placed отметки = Placed.of(мир);
         LongIterator var4 = клетки.iterator();

         while(var4.hasNext()) {
            long к = (Long)var4.next();

            for(BlockPos с : стены(BlockPos.of(к))) {
               if (!пусто(мир, с, (BlockPos)null) && !отметки.есть(с) && можноСломать(мир, с)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private static BlockPos наверху(ServerLevel мир, BlockPos ноги) {
      BlockPos лучшая = null;
      int лучше = 9;

      for(int dx = -1; dx <= 1; ++dx) {
         for(int dz = -1; dz <= 1; ++dz) {
            if (dx != 0 || dz != 0) {
               int x = ноги.getX() + dx * 5;
               int z = ноги.getZ() + dz * 5;
               BlockPos место = new BlockPos(x, мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
               int разница = Math.abs(место.getY() - ноги.getY());
               if (разница < лучше && мир.getFluidState(место).isEmpty() && мир.getFluidState(место.below()).isEmpty()) {
                  лучше = разница;
                  лучшая = место;
               }
            }
         }
      }

      return лучшая;
   }

   private static BlockPos поближе(ServerLevel мир, BoryaEntity who, BlockPos блок) {
      LongOpenHashSet клетки = закрыт(мир, who.blockPosition(), (BlockPos)null);
      BlockPos лучшая = who.blockPosition();
      if (клетки != null) {
         double даль = Double.MAX_VALUE;
         LongIterator var7 = клетки.iterator();

         while(var7.hasNext()) {
            long к = (Long)var7.next();
            BlockPos клетка = BlockPos.of(к);
            if (клетка.distSqr(блок) < даль) {
               даль = клетка.distSqr(блок);
               лучшая = клетка;
            }
         }
      }

      return лучшая;
   }

   private static boolean можноСломать(ServerLevel мир, BlockPos где) {
      BlockState блок = мир.getBlockState(где);
      float прочность = блок.getDestroySpeed(мир, где);
      return !блок.isAir() && прочность >= 0.0F && прочность < 30.0F;
   }

   private void началоИстории(BoryaEntity who, ServerLevel мир, long сейчас) {
      this.история = true;
      this.пробил.clear();
      this.заложено.clear();
      this.предупредилВ = -1L;
      this.предупреждение = null;
      this.договорилВ = -1L;
      this.сломалЗаложенное = false;
      this.карманНачала = закрыт(мир, who.blockPosition(), (BlockPos)null);
      this.закладСмотрелВ = сейчас;
      McFriendFabric.LOGGER.info("Боря: замуровал — история со стеной началась");
   }

   private void конецИстории(String почему) {
      if (this.история) {
         McFriendFabric.LOGGER.info("Боря: замуровал — история со стеной кончилась ({}), предупреждение забыто", почему);
      }

      this.история = false;
      this.пробил.clear();
      this.заложено.clear();
      this.предупредилВ = -1L;
      this.предупреждение = null;
      this.договорилВ = -1L;
      this.сломалЗаложенное = false;
      this.карманНачала = null;
   }

   private static boolean внутри(LongOpenHashSet клетки, Player ты) {
      return клетки != null && ты != null && !ты.isSpectator() && (клетки.contains(ты.blockPosition().asLong()) || клетки.contains(ты.blockPosition().below().asLong()));
   }

   private boolean укрытие(BoryaEntity who, ServerLevel мир, Player ты) {
      LongOpenHashSet клетки = закрыт(мир, who.blockPosition(), (BlockPos)null);
      if (!внутри(клетки, ты)) {
         return false;
      } else {
         McFriendFabric.LOGGER.info("Боря: замуровал — ты запрыгнул ко мне: укрытие, не злюсь");
         if (this.цель != null) {
            мир.destroyBlockProgress(who.getId(), this.цель, -1);
            this.цель = null;
         }

         who.обиделсяДо(this.обидаБыла);
         who.замуровал((BlockPos)null, (UUID)null);
         this.сказалЗа = null;
         this.фаза = Фаза.ЖДЁТ;
         this.конецИстории("укрытие");
         Remark.сказать(who, Lines.ЗАМУРОВАН_УКРЫТИЕ, (Object)null);
         Gaze.глазами(who, (Entity)ты);
         return true;
      }
   }

   private boolean вПроходе(BlockPos где) {
      long к = где.asLong();
      if (this.пробил.contains(к)) {
         return true;
      } else if (this.карманНачала != null && this.карманНачала.contains(к)) {
         return false;
      } else {
         for(Direction сторона : Direction.values()) {
            if (this.пробил.contains(где.relative(сторона).asLong())) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean злойРядом(BoryaEntity who, Player ты) {
      for(Mob м : who.враги().злые()) {
         if (м.isAlive() && ((double)м.distanceTo(who) <= (double)16.0F || ты != null && (double)м.distanceTo(ты) <= (double)16.0F)) {
            return true;
         }
      }

      return false;
   }

   private static boolean лаваУ(ServerLevel мир, BlockPos где) {
      for(BlockPos с : BlockPos.betweenClosed(где.offset(-2, -2, -2), где.offset(2, 2, 2))) {
         BlockState б = мир.getBlockState(с);
         if (б.getFluidState().is(FluidTags.LAVA) || б.is(BlockTags.FIRE)) {
            return true;
         }
      }

      return false;
   }

   private boolean закладЗаметил(BoryaEntity who, ServerLevel мир) {
      if (мир.getGameTime() % 5L != 0L) {
         return false;
      } else {
         long сейчас = мир.getGameTime();
         if (this.предупредилВ >= 0L && this.договорилВ < 0L && who.bubble().фразаСейчас() != this.предупреждение) {
            this.договорилВ = сейчас;
            McFriendFabric.LOGGER.info("Боря: замуровал — договорил предупреждение: дальше заклад в счёт");
         }

         List<BlockPos> свежие = Placed.of(мир).свежие(who.blockPosition(), 32, this.закладСмотрелВ);
         this.закладСмотрелВ = сейчас;

         for(BlockPos где : свежие) {
            if (!пусто(мир, где, (BlockPos)null) && this.вПроходе(где)) {
               Player ты = мир.getNearestPlayer((double)где.getX() + (double)0.5F, (double)где.getY() + (double)0.5F, (double)где.getZ() + (double)0.5F, (double)32.0F, false);
               LongOpenHashSet клетки = закрыт(мир, who.blockPosition(), (BlockPos)null);
               if (внутри(клетки, ты)) {
                  McFriendFabric.LOGGER.info("Боря: заклад {} — ты внутри со мной, укрытие, не в счёт", где.toShortString());
               } else if (злойРядом(who, ты)) {
                  McFriendFabric.LOGGER.info("Боря: заклад {} — рядом злой, ты мог закрывать от него, не в счёт", где.toShortString());
               } else if (лаваУ(мир, где)) {
                  McFriendFabric.LOGGER.info("Боря: заклад {} — у прохода лава или огонь, не в счёт", где.toShortString());
               } else if (this.предупредилВ < 0L) {
                  this.предупредилВ = сейчас;
                  this.заложено.add(где.asLong());
                  this.сломалЗаложенное = false;
                  McFriendFabric.LOGGER.info("Боря: заклад {} — ты заложил мой проход, предупреждаю", где.toShortString());
                  Уход.предупредить(who, ты);
                  this.предупреждение = who.bubble().фразаСейчас();
                  this.договорилВ = this.предупреждение == null ? сейчас : -1L;
               } else {
                  if (this.договорилВ >= 0L && сейчас - this.предупредилВ >= 100L && this.сломалЗаложенное) {
                     this.уходить(who, мир, ты);
                     return true;
                  }

                  this.заложено.add(где.asLong());
                  McFriendFabric.LOGGER.info("Боря: заклад {} — {}", где.toShortString(), this.договорилВ < 0L ? "ещё говорю предупреждение, за тот же раз" : (сейчас - this.предупредилВ < 100L ? "одним махом с прошлым, одно предупреждение" : "заложенное ещё не сломал, не в счёт"));
               }
            }
         }

         return false;
      }
   }

   private void уходить(BoryaEntity who, ServerLevel мир, Player ты) {
      McFriendFabric.LOGGER.info("Боря: ты снова заложил мой проход после предупреждения — ухожу навсегда");
      if (this.цель != null) {
         мир.destroyBlockProgress(who.getId(), this.цель, -1);
         this.цель = null;
      }

      if (who.trip() == this.поход) {
         who.stop();
      }

      who.stop();
      this.поход = -1;
      this.фаза = Фаза.УХОДИТ;
      this.уходитС = мир.getGameTime();
      this.уходитКому = ты;
      Уход.сказатьПрощай(who, ты);
   }

   private void уходит(BoryaEntity who, ServerLevel мир) {
      if (this.уходитКому != null && this.уходитКому.isAlive()) {
         Gaze.глазами(who, (Entity)this.уходитКому);
      }

      long прошло = мир.getGameTime() - this.уходитС;
      if (прошло > 10L && !who.bubble().говорит() || прошло > 400L) {
         this.конецИстории("ушёл навсегда");
         Уход.уйти(who, мир);
      }

   }

   public void end(BoryaEntity who) {
      if (this.фаза == Фаза.УХОДИТ) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мирУхода = (ServerLevel)var3;
            if (!who.isRemoved()) {
               this.конецИстории("ушёл навсегда");
               Уход.уйти(who, мирУхода);
            }
         }
      }

      Level var5 = who.level();
      if (var5 instanceof ServerLevel мир) {
         if (this.цель != null) {
            мир.destroyBlockProgress(who.getId(), this.цель, -1);
         }
      }

      this.цель = null;
      if (who.trip() == this.поход) {
         who.stop();
      }

      this.поход = -1;
      this.фаза = Фаза.ЖДЁТ;
      who.hurry(false);
      who.eyes().отпустить();
   }

   public boolean done(BoryaEntity who) {
      boolean var10000;
      label27: {
         if (who.замуровал() == null && this.фаза != Фаза.ВЫХОДИТ && this.фаза != Фаза.УХОДИТ) {
            Level var3 = who.level();
            if (!(var3 instanceof ServerLevel)) {
               break label27;
            }

            ServerLevel мир = (ServerLevel)var3;
            if (!держу(who, мир)) {
               break label27;
            }
         }

         var10000 = false;
         return var10000;
      }

      var10000 = true;
      return var10000;
   }

   public static LongOpenHashSet закрыт(ServerLevel мир, BlockPos ноги, BlockPos без) {
      LongOpenHashSet видел = new LongOpenHashSet();
      return обойти(мир, ноги, без, видел, (к) -> видел.size() > 800) != null ? null : видел;
   }

   private static boolean закрылСверху(ServerLevel мир, LongOpenHashSet клетки, BlockPos блок) {
      for(int h = 1; h <= 8; ++h) {
         if (!пусто(мир, блок.above(h), (BlockPos)null)) {
            return false;
         }
      }

      boolean над = false;

      BlockPos крыша;
      for(LongIterator var4 = клетки.iterator(); var4.hasNext(); над |= крыша.equals(блок)) {
         long к = (Long)var4.next();
         крыша = крыша(мир, BlockPos.of(к));
         if (крыша == null) {
            return false;
         }
      }

      return над;
   }

   private static BlockPos крыша(ServerLevel мир, BlockPos клетка) {
      for(int h = 1; h <= 8; ++h) {
         BlockPos над = клетка.above(h);
         if (!пусто(мир, над, (BlockPos)null)) {
            return над;
         }
      }

      return null;
   }

   private static BlockPos наружу(ServerLevel мир, BlockPos ноги, BlockPos дырка, LongOpenHashSet карман) {
      return обойти(мир, ноги, (BlockPos)null, new LongOpenHashSet(), (к) -> {
         double dx = (double)(к.getX() - дырка.getX());
         double dz = (double)(к.getZ() - дырка.getZ());
         return !карман.contains(к.asLong()) && dx * dx + dz * dz >= (double)25.0F && !пусто(мир, к.below(), (BlockPos)null) && мир.getFluidState(к).isEmpty();
      });
   }

   private static BlockPos обойти(ServerLevel мир, BlockPos ноги, BlockPos без, LongOpenHashSet видел, Predicate<BlockPos> хватит) {
      ArrayDeque<BlockPos> очередь = new ArrayDeque();
      очередь.add(ноги.immutable());
      видел.add(ноги.asLong());

      while(!очередь.isEmpty() && видел.size() < 4096) {
         BlockPos к = (BlockPos)очередь.poll();
         if (хватит.test(к)) {
            return к;
         }

         for(Direction сторона : Direction.Plane.HORIZONTAL) {
            BlockPos т = к.relative(сторона);
            if (пусто(мир, т, без) && пусто(мир, т.above(), без)) {
               добавить(т, видел, очередь);
            } else if (пусто(мир, к.above(2), без) && пусто(мир, т.above(), без) && пусто(мир, т.above(2), без)) {
               добавить(т.above(), видел, очередь);
            }
         }

         if (пусто(мир, к.below(), без)) {
            добавить(к.below(), видел, очередь);
         }

         if (мир.getFluidState(к).is(Fluids.WATER) && пусто(мир, к.above(), без)) {
            добавить(к.above(), видел, очередь);
         }
      }

      return null;
   }

   private static void добавить(BlockPos где, LongOpenHashSet видел, ArrayDeque<BlockPos> очередь) {
      if (видел.add(где.asLong())) {
         очередь.add(где);
      }

   }

   private static boolean пусто(ServerLevel мир, BlockPos где, BlockPos без) {
      if (!где.equals(без) && мир.isLoaded(где)) {
         BlockState блок = мир.getBlockState(где);
         return блок.getCollisionShape(мир, где).isEmpty() || блок.is(BlockTags.WOODEN_DOORS) || блок.is(BlockTags.FENCE_GATES) || блок.is(BlockTags.WOODEN_TRAPDOORS);
      } else {
         return true;
      }
   }

   private static enum Фаза {
      ЖДЁТ,
      ЛОМАЕТ,
      ВОРЧИТ,
      ВЫХОДИТ,
      УХОДИТ;

      // $FF: synthetic method
      private static Фаза[] $values() {
         return new Фаза[]{ЖДЁТ, ЛОМАЕТ, ВОРЧИТ, ВЫХОДИТ, УХОДИТ};
      }
   }
}
