package net.donila.friend.task;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.core.Direction;
import net.minecraft.tags.BiomeTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;


import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriendFabric;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Ears;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Sounds;
public final class Boom implements Task {
   static final int RANK = 50;
   static final double РЯДОМ = (double)6.0F;
   static final int МОЛНИЯ_ЗАДЕРЖКА = 3;
   static final double ПРЫЖОК_ПРОЧЬ = 0.28;
   static final double ПРЫЖОК_ВВЕРХ = 0.32;
   static final double ПРЫЖОК_ДАЛЬ = 1.6;
   static final double ФИТИЛЬ_ДАЛЬ = (double)8.0F;
   static final double ПОДАЛЬШЕ = (double)15.0F;
   static final double БЕЖАТЬ_ДО = (double)20.0F;
   static final double ХОТЬ_ПОДАЛЬШЕ = (double)9.0F;
   static final double ХОТЬ_ДО = (double)13.0F;
   static final int ЗАМЕТИЛ = 2;
   static final int ЩУРИТСЯ = 40;
   static final int ВЗДРОГНУТЬ = 12;
   static final int ПОВЕРНУТЬСЯ = 24;
   static final int ХРАБРИТСЯ_СМОТРИТ = 60;
   static final int ХРАБРИТСЯ_МОЛЧИТ = 20;
   static final int ПРЯЧЕТСЯ_СИДИТ = 600;
   static final double ПОДОШЁЛ = (double)3.5F;
   static final int ПОСМОТРЕЛ = 15;
   static final int НА_ТЕБЯ_НЕ_ПОЗЖЕ = 40;
   static final int КРОВАТЬ_ДАЛЬ = 12;
   static final int РЕКА_ДАЛЬ = 16;
   static final int ПОСЛЕ_СМОТРИТ = 30;
   static final int КРИПЕР_СМОТРИТ = 60;
   static final int ДОВЕРНУТЬСЯ = 30;
   static final int БЕЖАТЬ_ТИКОВ = 120;
   static final int ДОСТОЯТЬ = 30;
   private static final int ПОПЫТОК = 24;
   private Ход ход;
   private ResourceLocation вид;
   private Vec3 где;
   private Lines.Фраза фраза;
   private String почему;
   private int кусок;
   private int взгляд;
   private int ждать;
   private int говорит;
   private boolean наТебя;
   private int trip;
   private BlockPos кровать;
   private BlockPos укрытие;
   private PrimedTnt динамит;
   private long заметилВ;
   private Player поджёг;

   public Boom() {
      this.ход = Ход.ГОТОВО;
      this.почему = "";
      this.кусок = -1;
      this.взгляд = 0;
      this.trip = -1;
   }

   public String name() {
      return "грохот";
   }

   public int rank() {
      return 50;
   }

   public String doing() {
      return this.ход.словами;
   }

   public boolean claims(BoryaEntity who) {
      long сейчас = who.level().getGameTime();
      return who.уши().есть(сейчас, (з) -> грохнуло(з, сейчас) || нашФитиль(who, з) != null);
   }

   public void begin(BoryaEntity who) {
      this.сброс();
      long сейчас = who.level().getGameTime();
      Ears.Звук шипит = who.уши().взять(сейчас, (з) -> нашФитиль(who, з) != null);
      if (шипит != null) {
         PrimedTnt динамит = нашФитиль(who, шипит);
         if (динамит != null) {
            this.фитиль(who, динамит, (Player)шипит.кто());
            return;
         }
      }

      Ears.Звук грохот = who.уши().взять(сейчас, (з) -> грохнуло(з, сейчас));
      if (грохот == null) {
         this.ход = Ход.ГОТОВО;
      } else {
         this.грохнуло(who, грохот.это(GameEvent.EXPLODE) ? Lines.ВЗРЫВ : Lines.МОЛНИЯ, грохот.где(), грохот.кто());
      }
   }

   public void tick(BoryaEntity who) {
      long сейчас = who.level().getGameTime();
      if (this.динамит != null && this.динамит.isAlive()) {
         this.где = this.динамит.position();
      }

      switch (this.ход.ordinal()) {
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
            if (this.бах(who, сейчас)) {
               return;
            }
            break;
         default:
            this.ещёГрохнуло(who, сейчас);
      }

      switch (this.ход.ordinal()) {
         case 0:
            this.говорит(who);
            break;
         case 1:
            if (--this.ждать <= 0) {
               Player ты = игрок(who);
               if (ты != null) {
                  who.eyes().смотреть(ты);
               }

               this.ход = Ход.ХРАБРИТСЯ_К_ТЕБЕ;
               this.ждать = 50;
            }
            break;
         case 2:
            if (this.ждать > 20 && (who.eyes().наЦели() || this.ждать == 21)) {
               this.ждать = 21;
               who.eyes().выходка(10, 1.0F + this.фраза.прогон(0));
               this.взгляд = 10;
            }

            if (--this.ждать <= 0) {
               this.сказать(who, this.фраза, this.почему);
            }
            break;
         case 3:
            if (!this.идёт(who) || --this.ждать <= 0) {
               this.стать(who);
               who.крадётся(true);
               this.ход = Ход.ПРЯЧЕТСЯ_СИДИТ;
               this.ждать = 600;
            }
            break;
         case 4:
            Player ты = игрок(who);
            if (ты != null && (double)ты.distanceTo(who) <= (double)3.5F) {
               who.eyes().смотреть(ты);
               this.ход = Ход.ПРЯЧЕТСЯ_НАШЁЛ;
               this.ждать = 45;
               return;
            }

            if (--this.ждать <= 0) {
               who.крадётся(false);
               this.ход = Ход.ГОТОВО;
            }
            break;
         case 5:
            if (this.ждать > 15 && (who.eyes().наЦели() || this.ждать == 16)) {
               this.ждать = 16;
            }

            if (--this.ждать <= 0) {
               who.крадётся(false);
               this.досказать(who, Lines.СПРЯТАЛСЯ, "спрятался от молнии, а ты подошёл");
            }
            break;
         case 6:
            if (!this.идёт(who) || --this.ждать <= 0) {
               this.стать(who);
               who.eyes().смотреть(Vec3.atCenterOf(this.кровать), false);
               who.eyes().выходка(3, 3.0F);
               this.взгляд = 3;
               this.ход = Ход.У_КРОВАТИ;
               this.ждать = 30;
            }
            break;
         case 7:
            if (who.eyes().наЦели() || --this.ждать <= 0) {
               this.досказать(who, Lines.КРОВАТЬ, "хотел спрятаться под кровать от молнии");
            }
            break;
         case 8:
            if (who.eyes().наЦели() || --this.ждать <= 0) {
               if (this.видит(who)) {
                  this.заметил(who);
               } else {
                  this.ход = Ход.ФИТИЛЬ_ЗА_СТЕНОЙ;
               }
            }
            break;
         case 9:
            who.eyes().смотреть(this.где, false);
            if (who.tickCount % 40 == 0) {
               who.eyes().выходка(8, 2.5F);
            }

            if (this.видит(who)) {
               this.заметил(who);
            }
            break;
         case 10:
            who.eyes().смотреть(this.где, false);
            if (сейчас - this.заметилВ >= 2L) {
               this.увидел(who);
            }
            break;
         case 11:
            if (!this.идёт(who) || --this.ждать <= 0) {
               this.стать(who);
               this.ход = Ход.ФИТИЛЬ_ЖДЁТ;
            }
            break;
         case 12:
            who.eyes().смотреть(this.где, false);
            if (this.динамит == null || this.динамит.isRemoved()) {
               this.ход = Ход.ДОСТОЯТЬ;
               this.ждать = 30;
            }
            break;
         case 13:
            if (--this.ждать <= 0) {
               if (this.поджёг != null && this.поджёг.isAlive()) {
                  who.eyes().смотреть(this.поджёг);
               }

               this.ход = Ход.ПОСЛЕ_К_ТЕБЕ;
               this.ждать = 30;
            }
            break;
         case 14:
            if (who.eyes().наЦели() || --this.ждать <= 0) {
               this.после(who, сейчас);
            }
            break;
         case 15:
            if (--this.ждать <= 0 || опасноРядом(who)) {
               this.ход = Ход.ГОТОВО;
            }
            break;
         case 16:
            if (--this.ждать <= 0) {
               this.ход = Ход.ГОТОВО;
            }
         case 17:
      }

   }

   static boolean опасноРядом(BoryaEntity who) {
      Enemies враги = who.враги();
      Player ты = who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), (double)16.0F, (кто) -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
      return враги.нацелился(who) != null || ты != null && враги.злыеУ(ты);
   }

   public static boolean смотритНаВзрыв(BoryaEntity who) {
      Task var2 = who.tasks().current();
      if (var2 instanceof Boom дело) {
         if (дело.ход == Ход.КРИПЕР_РВАНУЛ) {
            return true;
         }
      }

      return who.уши().есть(who.level().getGameTime(), (з) -> з.это(GameEvent.EXPLODE));
   }

   public void end(BoryaEntity who) {
      if (this.идёт(who)) {
         who.stop();
      }

      who.удирает(false);
      who.безЛопаты(false);
      who.крадётся(false);
      who.eyes().отпустить();
      if (this.взгляд != 0) {
         who.eyes().погасить(this.взгляд);
      }

      this.сброс();
   }

   public boolean done(BoryaEntity who) {
      return this.ход == Ход.ГОТОВО;
   }

   private void сброс() {
      this.ход = Ход.ГОТОВО;
      this.вид = null;
      this.где = null;
      this.фраза = null;
      this.почему = "";
      this.кусок = -1;
      this.взгляд = 0;
      this.ждать = 0;
      this.говорит = 0;
      this.наТебя = false;
      this.trip = -1;
      this.кровать = null;
      this.укрытие = null;
      this.динамит = null;
      this.поджёг = null;
   }

   private static boolean грохнуло(Ears.Звук з, long сейчас) {
      return з.это(GameEvent.EXPLODE) && !Fight.ждалВзрыва(з.кто(), з.когда()) || з.это(GameEvent.LIGHTNING_STRIKE) && сейчас - з.когда() >= 3L;
   }

   private void грохнуло(BoryaEntity who, ResourceLocation вид, Vec3 где, Entity кто) {
      long сейчас = who.level().getGameTime();
      this.вид = вид;
      this.где = где;
      Set<String> есть = this.обстановка(who, вид, где);
      boolean ждал = кто instanceof Creeper && who.враги().помнит(кто.getUUID());
      String var10001 = Lines.ВЗРЫВ.equals(вид) ? "рядом взорвалось" : "рядом ударила молния";
      this.почему = var10001 + (ждал ? ", крипер, которого видел" : "") + (есть.contains("рядом") ? ", совсем близко" : "") + (есть.contains("видел") ? ", прямо перед глазами" : "");
      Lines.Фраза фраза = null;
      if (!ждал && who.said().можно(вид, сейчас)) {
         фраза = Lines.про(вид, who, who.met(), who.getRandom(), есть);
         if (фраза.пусто()) {
            фраза = null;
         }
      }

      this.вздрогнуть(who, где, фраза);
      if (Lines.МОЛНИЯ.equals(вид) && близко(who, где)) {
         this.отпрыгнуть(who, где);
      }

      if (фраза == null) {
         who.diary().write(сейчас, "вздрогнул", Lines.ВЗРЫВ.equals(вид) ? "от взрыва" : "от молнии", "", 1, this.name(), this.почему);
         who.eyes().смотреть(где, false);
         this.ход = ждал ? Ход.КРИПЕР_РВАНУЛ : Ход.ДОСТОЯТЬ;
         this.ждать = ждал ? 60 : 30;
         McFriendFabric.LOGGER.info("Боря: грохот — {} — вздрогнул молча{}", вид.getPath(), ждал ? ", смотрю, где рванул крипер" : "");
      } else {
         who.said().сказал(вид, сейчас);
         who.met().встретил(вид);
         who.eyes().смотреть(где, false);
         if (фраза.храбрится()) {
            this.фраза = фраза;
            who.eyes().выходка(5, 3.0F);
            this.взгляд = 5;
            this.ход = Ход.ХРАБРИТСЯ_СМОТРИТ;
            this.ждать = 60;
         } else {
            this.сказать(who, фраза, this.почему);
         }
      }
   }

   private void вздрогнуть(BoryaEntity who, Vec3 где, Lines.Фраза фраза) {
      who.eyes().вздрогнуть(где, 12);
      who.eyes().выходка(5, 1.0F);
      this.взгляд = 5;
      boolean айВРеплике = фраза != null && !фраза.куски().isEmpty() && ((Lines.Кусок)фраза.куски().get(0)).пауза() == 0 && "урон".equals(((Lines.Кусок)фраза.куски().get(0)).голос());
      if (!айВРеплике) {
         Sounds.ай(who);
      }

   }

   static void вздрогнутьВБою(BoryaEntity who, Vec3 где) {
      who.eyes().вздрогнуть(где, 12);
      who.eyes().выходка(5, 1.0F);
      Sounds.ай(who);
      who.diary().write(who.level().getGameTime(), "вздрогнул", "от взрыва", "", 1, "враг атакует", "рядом взорвалось, в бою");
   }

   private void отпрыгнуть(BoryaEntity who, Vec3 от) {
      if (who.onGround() && !who.isInWater() && !who.isInLava()) {
         double прочьX = who.getX() - от.x;
         double прочьZ = who.getZ() - от.z;
         double длина = Math.hypot(прочьX, прочьZ);
         if (длина < 0.01) {
            Vec3 взгляд = who.getViewVector(1.0F);
            прочьX = -взгляд.x;
            прочьZ = -взгляд.z;
            длина = Math.max(0.01, Math.hypot(прочьX, прочьZ));
         }

         прочьX /= длина;
         прочьZ /= длина;
         int x = Mth.floor(who.getX() + прочьX * 1.6);
         int z = Mth.floor(who.getZ() + прочьZ * 1.6);
         if (Spots.ground(who.level(), x, z, who.getBlockY(), 1, 1, (double)who.getBbHeight()) == null) {
            McFriendFabric.LOGGER.info("Боря: грохот — отпрыгнуть некуда");
         } else {
            who.setDeltaMovement(прочьX * 0.28, 0.32, прочьZ * 0.28);
            who.hasImpulse = true;
         }
      }
   }

   private void ещёГрохнуло(BoryaEntity who, long сейчас) {
      Ears.Звук ещё = who.уши().взять(сейчас, (з) -> грохнуло(з, сейчас));
      if (ещё != null) {
         who.eyes().вздрогнуть(ещё.где(), 12);
         Sounds.ай(who);
         if (!who.bubble().говорит()) {
            who.eyes().выходка(5, 1.0F);
            this.взгляд = 5;
         }

         if (ещё.это(GameEvent.LIGHTNING_STRIKE) && близко(who, ещё.где()) && this.стоит()) {
            this.отпрыгнуть(who, ещё.где());
         }

      }
   }

   private static boolean близко(BoryaEntity who, Vec3 где) {
      return who.position().distanceTo(где) <= (double)16.0F;
   }

   private boolean стоит() {
      boolean var10000;
      switch (this.ход.ordinal()) {
         case 0:
         case 1:
         case 2:
         case 7:
         case 13:
         case 14:
         case 15:
         case 16:
            var10000 = true;
            break;
         case 3:
         case 4:
         case 5:
         case 6:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         default:
            var10000 = false;
      }

      return var10000;
   }

   private Set<String> обстановка(BoryaEntity who, ResourceLocation вид, Vec3 где) {
      Set<String> есть = new HashSet();
      if (who.position().distanceTo(где) <= (double)16.0F) {
         есть.add("близко");
      }

      if (Lines.МОЛНИЯ.equals(вид)) {
         if (who.position().distanceTo(где) <= (double)6.0F) {
            есть.add("рядом");
         }

         if (Sights.видитТочку(who, где)) {
            есть.add("видел");
         }
      }

      if (уРеки(who)) {
         есть.add("у реки");
      }

      this.кровать = кровать(who);
      есть.add(this.кровать != null ? "есть кровать" : "нет кровати");
      Level var6 = who.level();
      if (var6 instanceof ServerLevel мир) {
         есть.add(Where.подКрышей(мир, who.blockPosition()) ? "под крышей" : "не под крышей");
      }

      if (Lines.МОЛНИЯ.equals(вид)) {
         this.укрытие = this.найтиУкрытие(who);
         if (this.укрытие != null) {
            есть.add("есть укрытие");
         }
      }

      return есть;
   }

   private static boolean уРеки(BoryaEntity who) {
      Level мир = who.level();
      BlockPos.MutableBlockPos клетка = new BlockPos.MutableBlockPos();

      for(int dx = -16; dx <= 16; dx += 2) {
         for(int dz = -16; dz <= 16; dz += 2) {
            int x = who.getBlockX() + dx;
            int z = who.getBlockZ() + dz;
            if (мир.hasChunk(x >> 4, z >> 4)) {
               клетка.set(x, мир.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
               if (мир.getFluidState(клетка).is(FluidTags.WATER) && мир.getBiome(клетка).is(BiomeTags.IS_RIVER)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static BlockPos кровать(BoryaEntity who) {
      BlockPos где = who.blockPosition();
      BlockPos ближняя = null;
      double ближе = Double.MAX_VALUE;

      for(BlockPos клетка : BlockPos.betweenClosed(где.offset(-12, -3, -12), где.offset(12, 3, 12))) {
         if (who.level().getBlockState(клетка).getBlock() instanceof BedBlock) {
            double даль = клетка.distSqr(где);
            if (даль < ближе) {
               ближе = даль;
               ближняя = клетка.immutable();
            }
         }
      }

      return ближняя;
   }

   private void сказать(BoryaEntity who, Lines.Фраза фраза, String почему) {
      long сейчас = who.level().getGameTime();
      this.фраза = фраза;
      this.кусок = -1;
      this.говорит = 0;
      this.наТебя = false;
      this.ход = Ход.ГОВОРИТ;
      who.bubble().сказать((Lines.Фраза)фраза, (Object)this);
      this.лицоНаВсю(who, фраза, 0);
      who.diary().write(сейчас, фраза.тебе() ? "сказал игроку" : "сказал про грохот", "«" + фраза.текст() + "»", "", 1, this.name(), почему);
      McFriendFabric.LOGGER.info("Боря: грохот — «{}» ({})", фраза.текст(), почему);
   }

   private void досказать(BoryaEntity who, ResourceLocation что, String почему) {
      long сейчас = who.level().getGameTime();
      Lines.Фраза фраза = Lines.про(что, who, who.met(), who.getRandom());
      if (фраза.пусто()) {
         this.ход = Ход.ДОСТОЯТЬ;
         this.ждать = 30;
      } else {
         who.said().сказал(что, сейчас);
         who.met().встретил(что);
         this.сказать(who, фраза, почему);
         this.фраза = new Lines.Фраза(фраза.куски(), фраза.взгляд(), фраза.голос());
      }
   }

   private void говорит(BoryaEntity who) {
      ++this.говорит;
      this.лицоПоКуску(who);
      if (!this.наТебя && this.фраза.тебе() && this.поджёг == null && this.говорит >= 12 && (who.eyes().наЦели() || this.говорит >= 40)) {
         Player ты = игрок(who);
         if (ты != null) {
            who.eyes().смотреть(ты);
         }

         this.наТебя = true;
      }

      if (!who.bubble().говорит()) {
         if (this.фраза.прячется()) {
            this.прятаться(who);
         } else if (this.фраза.подКровать() && this.кровать != null) {
            this.кКровати(who);
         } else {
            this.ход = Ход.ДОСТОЯТЬ;
            this.ждать = 30;
         }

      }
   }

   private void лицоПоКуску(BoryaEntity who) {
      int сейчас = who.bubble().чья() == this ? who.bubble().кусок() : -1;
      if (this.фраза != null && сейчас >= 0 && сейчас != this.кусок) {
         this.кусок = сейчас;
         if (сейчас < this.фраза.куски().size() && ((Lines.Кусок)this.фраза.куски().get(сейчас)).моргнуть()) {
            who.eyes().моргнутьСейчас();
         }

         if (this.фраза.взглядКуска(сейчас) != this.взгляд) {
            this.лицоНаВсю(who, this.фраза, сейчас);
         }
      }
   }

   private void лицоНаВсю(BoryaEntity who, Lines.Фраза фраза, int с) {
      int лицо = фраза.взглядКуска(с);
      if (лицо == 0) {
         this.взгляд = лицо;
      } else {
         if (who.eyes().выходкаСейчас() == лицо) {
            who.eyes().продлить(лицо, фраза.держать(с));
         } else {
            who.eyes().выходка(лицо, фраза.держать(с));
         }

         this.взгляд = лицо;
      }
   }

   private void прятаться(BoryaEntity who) {
      BlockPos куда = this.найтиУкрытие(who);
      if (куда == null) {
         куда = this.укрытие;
      }

      this.ход = Ход.ПРЯЧЕТСЯ_БЕЖИТ;
      this.ждать = 120;
      if (куда == null) {
         this.trip = -1;
      } else {
         who.безЛопаты(true);
         who.удирает(true);
         who.eyes().отпустить();
         who.sendTo(куда);
         this.trip = who.trip();
      }
   }

   private BlockPos найтиУкрытие(BoryaEntity who) {
      Spots.Columns колонны = Spots.of(who.level());
      Player ты = игрок(who);
      if (ты == null) {
         return null;
      } else {
         double отТебя = Math.atan2(who.getZ() - ты.getZ(), who.getX() - ты.getX());

         for(int даль = 2; даль <= 10; ++даль) {
            for(int шаг = 0; шаг < 24; ++шаг) {
               double угол = отТебя + Math.toRadians((double)15.0F * (double)((шаг + 1) / 2) * (double)(шаг % 2 == 0 ? 1 : -1));
               int x = Mth.floor(who.getX() + Math.cos(угол) * (double)даль);
               int z = Mth.floor(who.getZ() + Math.sin(угол) * (double)даль);
               if (колонны.loaded(x, z)) {
                  BlockPos клетка = Spots.ground(who.level(), x, z, who.getBlockY(), 3, 3, (double)who.getBbHeight());
                  if (клетка != null && !Sights.видноОттуда(who, клетка, ты) && !подДождём(who, клетка)) {
                     return клетка;
                  }
               }
            }
         }

         return null;
      }
   }

   private static boolean подДождём(BoryaEntity who, BlockPos клетка) {
      Level мир = who.level();
      return Weather.падает(мир, клетка) == Biome.Precipitation.RAIN || Weather.падает(мир, клетка.above()) == Biome.Precipitation.RAIN;
   }

   private void кКровати(BoryaEntity who) {
      this.ход = Ход.К_КРОВАТИ;
      this.ждать = 120;
      BlockPos рядом = null;

      for(Direction сторона : Direction.Plane.HORIZONTAL) {
         BlockPos клетка = Spots.ground(who.level(), this.кровать.getX() + сторона.getStepX(), this.кровать.getZ() + сторона.getStepZ(), this.кровать.getY(), 2, 2, (double)who.getBbHeight());
         if (клетка != null) {
            рядом = клетка;
            break;
         }
      }

      if (рядом == null) {
         this.trip = -1;
      } else {
         who.удирает(true);
         who.sendTo(рядом);
         this.trip = who.trip();
      }
   }

   private static PrimedTnt нашФитиль(BoryaEntity who, Ears.Звук з) {
      if (з.это(GameEvent.PRIME_FUSE)) {
         Entity var3 = з.кто();
         if (var3 instanceof Player) {
            Player игрок = (Player)var3;

            for(PrimedTnt динамит : who.level().getEntitiesOfClass(PrimedTnt.class, (new AABB(BlockPos.containing(з.где()))).inflate((double)1.5F), (динамитx) -> динамитx.isAlive() && динамитx.getOwner() == игрок)) {
               if ((double)динамит.distanceTo(who) <= (double)8.0F) {
                  return динамит;
               }
            }

            return null;
         }
      }

      return null;
   }

   private void фитиль(BoryaEntity who, PrimedTnt динамит, Player поджёг) {
      this.динамит = динамит;
      this.поджёг = поджёг;
      this.где = динамит.position();
      this.вид = Lines.ФИТИЛЬ;
      if (this.видит(who)) {
         this.заметил(who);
      } else {
         who.eyes().вздрогнуть(this.где, 24);
         who.eyes().смотреть(this.где, false);
         who.eyes().выходка(8, 2.5F);
         this.взгляд = 8;
         this.ход = Ход.ФИТИЛЬ_СЛЫШИТ;
         this.ждать = 24;
         McFriendFabric.LOGGER.info("Боря: грохот — шипит за спиной, поворачиваюсь");
      }
   }

   private boolean видит(BoryaEntity who) {
      return this.динамит != null && this.динамит.isAlive() && Sights.видитЧасть(who, this.динамит);
   }

   private void заметил(BoryaEntity who) {
      who.eyes().смотреть(this.где, false);
      this.ход = Ход.ФИТИЛЬ_ЗАМЕТИЛ;
      this.заметилВ = who.level().getGameTime();
   }

   private void увидел(BoryaEntity who) {
      long сейчас = who.level().getGameTime();
      this.почему = "игрок поджёг динамит рядом со мной";
      Sounds.ай(who);
      who.eyes().вздрогнуть(this.где, 6);
      who.eyes().выходка(5, 2.0F);
      this.взгляд = 5;
      who.diary().write(сейчас, "игрок поджёг динамит", "увидел горящий динамит и убежал", "", 1, this.name(), this.почему);
      if (who.said().можно(Lines.ФИТИЛЬ, сейчас)) {
         Lines.Фраза крик = Lines.про(Lines.ФИТИЛЬ, who, who.met(), who.getRandom());
         if (!крик.пусто()) {
            who.said().сказал(Lines.ФИТИЛЬ, сейчас);
            who.met().встретил(Lines.ФИТИЛЬ);
            who.bubble().сказать((Lines.Фраза)крик, (Object)this);
            this.лицоНаВсю(who, крик, 0);
            who.diary().write(сейчас, крик.тебе() ? "сказал игроку" : "сказал про грохот", "«" + крик.текст() + "»", "", 1, this.name(), this.почему);
            McFriendFabric.LOGGER.info("Боря: грохот — динамит! «{}»", крик.текст());
         }
      }

      BlockPos куда = this.прочь(who);
      this.ждать = 120;
      if (куда == null) {
         McFriendFabric.LOGGER.info("Боря: грохот — бежать от динамита некуда");
         this.ход = Ход.ФИТИЛЬ_ЖДЁТ;
      } else {
         who.безЛопаты(true);
         who.удирает(true);
         who.eyes().отпустить();
         who.sendTo(куда);
         this.trip = who.trip();
         this.ход = Ход.ФИТИЛЬ_БЕЖИТ;
      }
   }

   private BlockPos прочь(BoryaEntity who) {
      BlockPos куда = this.прочь(who, (double)15.0F, (double)20.0F);
      return куда != null ? куда : this.прочь(who, (double)9.0F, (double)13.0F);
   }

   private BlockPos прочь(BoryaEntity who, double отДинамита, double доДинамита) {
      RandomSource жребий = who.getRandom();
      Spots.Columns колонны = Spots.of(who.level());
      double прочьX = who.getX() - this.где.x;
      double прочьZ = who.getZ() - this.где.z;
      double прочь = Math.hypot(прочьX, прочьZ) < 0.01 ? жребий.nextDouble() * Math.PI * (double)2.0F : Math.atan2(прочьZ, прочьX);
      BlockPos лучшая = null;
      double лучше = (double)0.0F;

      for(int попытка = 0; попытка < 24; ++попытка) {
         double угол = прочь + (жребий.nextDouble() - (double)0.5F) * Math.PI;
         double даль = отДинамита + жребий.nextDouble() * (доДинамита - отДинамита);
         int x = Mth.floor(this.где.x + Math.cos(угол) * даль);
         int z = Mth.floor(this.где.z + Math.sin(угол) * даль);
         if (колонны.loaded(x, z)) {
            BlockPos клетка = Spots.ground(who.level(), x, z, who.getBlockY(), 3, 3, (double)who.getBbHeight());
            if (клетка != null) {
               double оттуда = Vec3.atBottomCenterOf(клетка).distanceTo(this.где);
               if (оттуда >= отДинамита) {
                  double путь = клетка.distToCenterSqr(who.position());
                  if (лучшая == null || путь < лучше) {
                     лучшая = клетка;
                     лучше = путь;
                  }
               }
            }
         }
      }

      return лучшая;
   }

   private boolean бах(BoryaEntity who, long сейчас) {
      Ears.Звук бах = who.уши().взять(сейчас, (з) -> з.это(GameEvent.EXPLODE) && з.где().distanceTo(this.где) < (double)3.0F);
      if (бах == null) {
         return false;
      } else if (this.ход != Ход.ФИТИЛЬ_СЛЫШИТ && this.ход != Ход.ФИТИЛЬ_ЗА_СТЕНОЙ && this.ход != Ход.ФИТИЛЬ_ЗАМЕТИЛ) {
         if (this.идёт(who)) {
            who.stop();
         }

         this.стать(who);
         Sounds.ай(who);
         who.eyes().вздрогнуть(бах.где(), 12);
         who.eyes().выходка(5, 1.0F);
         who.eyes().смотреть(бах.где(), false);
         this.взгляд = 5;
         this.где = бах.где();
         this.ход = Ход.ПОСЛЕ_ВЗРЫВА;
         this.ждать = 30;
         return true;
      } else {
         this.динамит = null;
         this.поджёг = null;
         this.грохнуло(who, Lines.ВЗРЫВ, бах.где(), (Entity)null);
         return true;
      }
   }

   private void после(BoryaEntity who, long сейчас) {
      if (!who.said().можно(Lines.ПОСЛЕ_ФИТИЛЯ, сейчас)) {
         this.прищуриться(who);
      } else {
         Lines.Фраза фраза = Lines.про(Lines.ПОСЛЕ_ФИТИЛЯ, who, who.met(), who.getRandom());
         if (фраза.пусто()) {
            this.прищуриться(who);
         } else {
            who.said().сказал(Lines.ПОСЛЕ_ФИТИЛЯ, сейчас);
            who.met().встретил(Lines.ПОСЛЕ_ФИТИЛЯ);
            this.сказать(who, фраза, "игрок поджёг динамит рядом со мной");
         }
      }
   }

   private void прищуриться(BoryaEntity who) {
      who.eyes().выходка(3, 2.0F);
      this.взгляд = 3;
      Sounds.голосом(who, "злой");
      this.ход = Ход.ДОСТОЯТЬ;
      this.ждать = 40;
      McFriendFabric.LOGGER.info("Боря: грохот — молча щурится на тебя");
   }

   private boolean идёт(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   private void стать(BoryaEntity who) {
      this.trip = -1;
      who.удирает(false);
      who.безЛопаты(false);
   }

   static Player игрок(BoryaEntity who) {
      return who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), (double)64.0F, (кто) -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
   }

   public String ход() {
      return this.ход.name();
   }

   public Lines.Фраза фраза() {
      return this.фраза;
   }

   public ResourceLocation вид() {
      return this.вид;
   }

   static boolean горит(Entity кто) {
      boolean var10000;
      if (кто instanceof PrimedTnt динамит) {
         if (динамит.isAlive()) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   private static enum Ход {
      ГОВОРИТ("говорит"),
      ХРАБРИТСЯ_СМОТРИТ("смотрит на место взрыва"),
      ХРАБРИТСЯ_К_ТЕБЕ("храбрится"),
      ПРЯЧЕТСЯ_БЕЖИТ("бежит прятаться"),
      ПРЯЧЕТСЯ_СИДИТ("прячется"),
      ПРЯЧЕТСЯ_НАШЁЛ("его нашли — смотрит на тебя"),
      К_КРОВАТИ("бежит к кровати"),
      У_КРОВАТИ("смотрит на кровать"),
      ФИТИЛЬ_СЛЫШИТ("слышит шипение"),
      ФИТИЛЬ_ЗА_СТЕНОЙ("смотрит, что шипит"),
      ФИТИЛЬ_ЗАМЕТИЛ("заметил динамит"),
      ФИТИЛЬ_БЕЖИТ("бежит от динамита"),
      ФИТИЛЬ_ЖДЁТ("ждёт взрыва"),
      ПОСЛЕ_ВЗРЫВА("смотрит на место взрыва"),
      ПОСЛЕ_К_ТЕБЕ("поворачивается к тебе"),
      КРИПЕР_РВАНУЛ("смотрит, где рванул крипер"),
      ДОСТОЯТЬ("стоит"),
      ГОТОВО("");

      final String словами;

      private Ход(String словами) {
         this.словами = словами;
      }

      // $FF: synthetic method
      private static Ход[] $values() {
         return new Ход[]{ГОВОРИТ, ХРАБРИТСЯ_СМОТРИТ, ХРАБРИТСЯ_К_ТЕБЕ, ПРЯЧЕТСЯ_БЕЖИТ, ПРЯЧЕТСЯ_СИДИТ, ПРЯЧЕТСЯ_НАШЁЛ, К_КРОВАТИ, У_КРОВАТИ, ФИТИЛЬ_СЛЫШИТ, ФИТИЛЬ_ЗА_СТЕНОЙ, ФИТИЛЬ_ЗАМЕТИЛ, ФИТИЛЬ_БЕЖИТ, ФИТИЛЬ_ЖДЁТ, ПОСЛЕ_ВЗРЫВА, ПОСЛЕ_К_ТЕБЕ, КРИПЕР_РВАНУЛ, ДОСТОЯТЬ, ГОТОВО};
      }
   }
}
