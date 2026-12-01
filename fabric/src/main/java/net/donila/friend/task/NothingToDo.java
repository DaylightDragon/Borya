package net.donila.friend.task;

import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Direction;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Появление;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.mind.Settings;
import net.donila.friend.perception.Ears;
import net.donila.friend.talk.Hears;
import net.donila.friend.talk.Lines;
public class NothingToDo implements Task {
   private final boolean дома;
   private Object хозяин;
   static final double LEASH = (double)32.0F;
   static final double WANDER_MIN = (double)4.0F;
   static final double WANDER_MAX = (double)28.0F;
   static final double FAR = (double)64.0F;
   static final double SHORT_MAX = (double)10.0F;
   static final int CHECK_EVERY = 20;
   static final int ВОДА_ЖДАТЬ = 20;
   static final double ROOM = (double)24.0F;
   static final double ROOM_ПОД_ЗЕМЛЁЙ = (double)6.0F;
   private boolean тыПодЗемлёй;
   static final int WANDER_TRIES = 16;
   static final int WANDER_SPAN = 6;
   static final double NEAR = (double)2.5F;
   static final int PAUSE_FIRST = 40;
   static final int PAUSE_MOST = 600;
   static final int WANDER_LIMIT = 900;
   static final int LOOK_LIMIT = 600;
   static final float INSPECT_CHANCE = 0.35F;
   static final int INSPECT_GAP = 600;
   static final int SEEN_FOR = 6000;
   static final int SIGHT_RADIUS = 12;
   static final int SIGHT_HEIGHT = 4;
   static final int SIGHT_TRIES = 4;
   static final double LOOK_REACH = (double)3.5F;
   static final double СКВОЗЬ_СТЕКЛО = (double)6.0F;
   static final int LOOK_MIN = 30;
   static final int LOOK_MAX = 50;
   static final int GLANCE_MIN = 40;
   static final int GLANCE_MAX = 60;
   static final int GLANCE_GAP = 400;
   static final float ПОГЛАЗЕТЬ = 0.5F;
   static final double ПОГЛЯДЫВАТЬ = (double)10.0F;
   static final int ВЗГЛЯД_ОТ = 40;
   static final int ВЗГЛЯД_ДО = 80;
   static final int СМОТРИТ_ОТ = 30;
   static final int СМОТРИТ_ДО = 60;
   static final double ПЕРЕСТРОИТЬ = (double)2.5F;
   static final int ПРОВЕРЯТЬ = 10;
   static final int ПОСМОТРЕЛ = 10;
   static final int ЖДАТЬ_ПРИЦЕЛ = 100;
   static final double ПРОСЬБА = (double)24.0F;
   static final int НЕБО_ОТ = 1200;
   static final int НЕБО_ДО = 6000;
   static final int НА_НЕБО_ОТ = 60;
   static final int НА_НЕБО_ДО = 100;
   static final int НЕБО_СНОВА = 100;
   static final double НЕБО_НИЖЕ = 0.1;
   static final double ДО_НЕБА = (double)100.0F;
   static final int НОВОЛУНИЕ = 4;
   static final float ПОВЕРНУЛСЯ = 15.0F;
   static final int ПОВОРОТ_ДОЛЬШЕ = 40;
   static final int ОГЛЯДЕТЬСЯ = 10;
   static final int УСТАВИЛСЯ_ОТ = 40;
   static final int УСТАВИЛСЯ_ДО = 60;
   static final int УСТАВИЛСЯ_ГОВОРИТ = 120;
   static final int ГЛЯНУЛ_И_ГОВОРИТ = 20;
   static final int ОТВЁЛ_ВЗГЛЯД = 20;
   static final int ГЛЯДЕТЬ_ДОЛЬШЕ = 200;
   static final int НЕ_ОТВЕЧАТЬ = 400;
   static final int НЕ_ОТВЕЧАТЬ_СРАЗУ = 40;
   static final int LOOK_INNER = 1;
   static final int LOOK_OUTER = 2;
   static final int LOOK_DOWN = 2;
   static final int LOOK_UP = 1;
   public static final long МЫСЛЬ_МОЛЧАТЬ = 3600L;
   static final double МЫСЛЬ_ТЫ_БЛИЖЕ = (double)16.0F;
   static final double МЫСЛЬ_ВДАЛЬ = (double)24.0F;
   private int мысльНеРаньше;
   private Phase phase;
   private boolean хочуСказать;
   private boolean сказал;
   private int прицел;
   private int ждёмПрицел;
   private boolean удивился;
   private int взгляд;
   private int кусок;
   private Entity глядитНа;
   private int глядеть;
   private int доВзгляда;
   private Vec3 зверьБыл;
   private int догоняем;
   private Lines.Фраза реплика;
   private int left;
   private final Idle idle;
   private final Survey осмотр;
   private final Следит следит;
   private int trip;
   private BlockPos target;
   private int walked;
   private int fails;
   private boolean company;
   private int nextCheck;
   private Player player;
   private Sights.Thing sight;
   private boolean велели;
   private int nextInspect;
   private int nextGlance;
   private int nextSky;
   private ResourceLocation небо;
   private BlockPos кудаИдти;
   private Phase зачемИдти;
   private int поворотТиков;
   private int огляделся;
   private int заметитЗа;
   private int отвёл;
   private int вОтветТиков;
   private int неОтвечатьДо;
   private int неОглядыватьсяДо;
   private Vec3 тыСмотришь;
   private int тыСмотришьТиков;
   private int неТудаЖеДо;
   static final double СЛЫШИТ = (double)12.0F;
   static final int ОГЛЯНУТЬСЯ = 30;
   static final int НЕ_ОГЛЯДЫВАТЬСЯ = 160;
   static final int ТЫ_УСТАВИЛСЯ = 40;
   static final int ТУДА_ЖЕ = 40;
   static final int НЕ_ТУДА_ЖЕ = 400;
   static final double ТА_ЖЕ = (double)1.5F;
   static final int ТУДА_ЖЕ_КАЖДЫЕ = 5;
   static final double ТЫ_ДАЛЬ = (double)24.0F;
   static final double ПРИМЕТНОЕ_ОТ = (double)3.0F;
   static final double ПРИМЕТНОЕ_ДО = (double)12.0F;
   static final double К_ПРИМЕТНОМУ = 0.4;
   static final int РАЗГЛЯДЫВАТЬ = 40;
   private Sights.Приметное кПримете;
   private final Map<Object, Integer> seen;
   private boolean ждётНочи;
   static final int ПОДАЛЬШЕ_ОТ = 3;
   static final int ПОДАЛЬШЕ_ДО = 4;
   static final int ПОДАЛЬШЕ_ВВЕРХ = 3;
   static final double ПОД_ДОЖДЁМ_ДАЛЬ = (double)4.0F;
   static final int ПОД_ДОЖДЁМ_ПОПЫТОК = 6;

   public NothingToDo() {
      this(false);
   }

   NothingToDo(boolean дома) {
      this.хозяин = this;
      this.phase = Phase.REST;
      this.взгляд = 0;
      this.кусок = -1;
      this.idle = new Idle(false);
      this.осмотр = new Survey();
      this.следит = new Следит();
      this.trip = -1;
      this.заметитЗа = 60;
      this.seen = new HashMap();
      this.дома = дома;
   }

   void хозяин(Object чей) {
      this.хозяин = чей;
   }

   private Vec3 якорь(BoryaEntity who) {
      if (this.дома) {
         HomeMemory.Дом дом = who.дом().дом();
         return дом == null ? null : new Vec3(дом.x(), (double)дом.низ(), дом.z());
      } else {
         return this.player == null ? null : this.player.position();
      }
   }

   boolean слышат(BoryaEntity who) {
      return !this.дома || !who.молчитБезТебя();
   }

   private double room() {
      return this.тыПодЗемлёй ? (double)6.0F : (double)24.0F;
   }

   public String name() {
      return "nothing to do";
   }

   public int rank() {
      return 0;
   }

   public boolean claims(BoryaEntity who) {
      this.notice(who);
      return this.company;
   }

   public void begin(BoryaEntity who) {
      this.trip = -1;
      this.target = null;
      this.sight = null;
      this.fails = 0;
      who.hurry(false);
      this.rest(who);
   }

   public void tick(BoryaEntity who) {
      this.ждётНочи = who.ждётНочиУ() != null;
      this.notice(who);
      if (this.company) {
         ResourceLocation велено = who.велено();
         if (велено != null) {
            this.поПросьбе(who, велено);
         }

         boolean глазаМои = this.phase == Phase.REST && this.глядитНа == null || this.phase == Phase.PAUSE || this.phase == Phase.GLANCE || this.phase == Phase.WANDER || this.phase == Phase.TURN || this.phase == Phase.LOOK_GO;
         this.следит.tick(who, this.player, глазаМои && this.phase != Phase.TURN && this.можноОтвлечься(who), глазаМои);
         if (this.следит.сел()) {
            if (this.walking(who)) {
               who.stop();
            }

            this.idle.halt();
            this.rest(who);
         }

         Watched взгляд = who.watched();
         boolean смотрит = взгляд.смотрит();
         if (взгляд.началось()) {
            this.заметитЗа = this.between(who, 40, 60);
         }

         if (this.phase != Phase.EYE && смотрит && this.player != null && взгляд.копилка() >= this.заметитЗа && who.tickCount >= this.неОтвечатьДо && this.можноОтвлечься(who)) {
            this.вОтвет(who);
         }

         this.уши(who);
         this.тудаЖе(who, смотрит);
         this.мелочь(who);
         switch (this.phase.ordinal()) {
            case 0:
               if (!this.следит.присел()) {
                  this.idle.tick(who, true);
               }

               boolean взглядЗанят = who.оДожде().держитВзгляд();
               if (!взглядЗанят) {
                  this.поглядывать(who);
               }

               if (this.глядитНа == null && !взглядЗанят && !this.следит.занят()) {
                  this.осмотр.tick(who);
               }

               boolean вода = who.вода().занят(who);
               ResourceLocation небо = !this.idle.stepping() && !вода && !who.враги().настороже() ? this.пораНаНебо(who) : null;
               if (!this.idle.stepping() && !вода && !взглядЗанят && this.пораДумать(who)) {
                  this.думать(who);
               } else if (небо != null) {
                  this.наНебо(who, небо);
               } else if (--this.left <= 0 && !this.idle.stepping()) {
                  if (вода) {
                     this.left = 20;
                  } else {
                     this.afterRest(who);
                  }
               }
               break;
            case 1:
               if (this.сталУгрозой(who)) {
                  return;
               }

               if (this.догнать(who)) {
                  return;
               }

               Walk walk = this.walk(who, 600);
               if (walk == Walk.ARRIVED) {
                  this.lookAt(who);
               } else if (walk == Walk.FAILED) {
                  this.pause(who, "не подошёл к " + this.sight.what());
                  this.sight = null;
                  who.eyes().отпустить();
               }
               break;
            case 2:
               this.inspecting(who);
               break;
            case 3:
               this.glancing(who);
               break;
            case 4:
            case 5:
               this.смотритНаНебо(who);
               break;
            case 6:
               this.думает(who);
               break;
            case 7:
               this.поворачивается(who);
               break;
            case 8:
               this.глядитВОтвет(who);
               break;
            case 9:
               if (!who.вода().занят(who) && !who.оДожде().держитВзгляд() && this.пораДумать(who)) {
                  this.думать(who);
               } else {
                  this.arrive(who, this.walk(who, 900));
               }
               break;
            case 10:
               this.idle.tick(who, false);
               if (!who.оДожде().держитВзгляд() && !this.следит.занят()) {
                  this.осмотр.tick(who);
               }

               if (!who.вода().занят(who) && !who.оДожде().держитВзгляд() && this.пораДумать(who)) {
                  this.думать(who);
               } else if (--this.left <= 0) {
                  this.roam(who);
               }
         }

         if (this.phase != Phase.REST && this.phase != Phase.PAUSE) {
            this.idle.halt();
            this.осмотр.сброс(who);
         }

      }
   }

   public void end(BoryaEntity who) {
      who.diary().сводка();
      if (this.walking(who)) {
         who.stop();
      }

      who.hurry(false);
      who.безЛопаты(false);
      if (!this.company) {
         McFriend.LOGGER.info("Боря: игрока нет ближе {} блоков — стою, жду", String.format("%.0f", (double)64.0F));
      }

      this.idle.halt();
      this.осмотр.сброс(who);
      this.следит.кончил();
      who.eyes().отпустить();
      who.присесть(false);
      if (this.phase == Phase.LOOK_AT && this.удивился) {
         who.eyes().погасить(this.взгляд);
      }

      if (this.phase == Phase.SKY || this.phase == Phase.MOON || this.phase == Phase.EYE) {
         who.eyes().погасить(this.взгляд);
      }

      this.trip = -1;
      this.target = null;
      this.sight = null;
   }

   public boolean done(BoryaEntity who) {
      return !this.company;
   }

   public String doing() {
      String занят = this.занят();
      return this.ждётНочи ? "ждёт ночи у кровати · " + занят : занят;
   }

   private String занят() {
      if (this.следит.занят()) {
         return this.следит.присел() ? "смотрит, как ты строишь" : "следит за тобой";
      } else {
         String что = this.осмотр.что();
         if (this.phase == Phase.REST && this.idle.stepping()) {
            return что.isEmpty() ? "переступает" : "переступает · " + что;
         } else {
            return (this.phase == Phase.REST || this.phase == Phase.PAUSE) && !что.isEmpty() ? this.phase.label + " · " + что : this.phase.label;
         }
      }
   }

   private void rest(BoryaEntity who) {
      Settings settings = Settings.get();
      this.phase = Phase.REST;
      this.left = this.between(who, settings.idleStandMinTicks(), settings.idleStandMaxTicks());
      this.глядитНа = null;
      this.глядеть = 0;
      this.доВзгляда = this.between(who, 20, 40);
      this.idle.reset(who, this.columns(who));
   }

   private void afterRest(BoryaEntity who) {
      this.неГлядеть(who);
      Vec3 якорь = this.якорь(who);
      Visit зверь = якорь == null ? null : this.зверьРядом(who, якорь);
      if (зверь != null) {
         this.nextInspect = who.tickCount + 600;
         this.inspect(who, зверь);
      } else {
         if (якорь != null && who.getRandom().nextFloat() < 0.5F) {
            Visit молча = this.зверьПоглазеть(who, якорь);
            if (молча != null) {
               this.inspect(who, молча);
               return;
            }
         }

         if (who.tickCount >= this.nextInspect && who.getRandom().nextFloat() < 0.35F) {
            this.nextInspect = who.tickCount + 600;
            Visit visit = якорь == null ? null : this.visit(who, якорь);
            if (visit != null) {
               this.inspect(who, visit);
               return;
            }
         }

         this.afterLook(who);
      }
   }

   private void inspect(BoryaEntity who, Visit visit) {
      this.неГлядеть(who);
      this.sight = visit.thing();
      this.велели = false;
      this.seen.put(this.sight.key(), who.tickCount + 6000);
      if (visit.spot() == null) {
         this.lookAt(who);
      } else {
         McFriend.LOGGER.info("Боря: пойду посмотрю — {} в {}", this.sight.what(), this.sight.where().toShortString());
         if (this.sight.animal() != null) {
            who.eyes().смотреть(this.sight.animal());
            this.зверьБыл = this.sight.animal().position();
            this.догоняем = 0;
         }

         this.go(who, visit.spot(), Phase.LOOK_GO);
      }
   }

   private void lookAt(BoryaEntity who) {
      if (this.sight != null && this.sight.animal() != null && !this.visible(who, this.sight.animal())) {
         this.бросить(who, this.sight.what() + " — отсюда не видно");
      } else {
         this.phase = Phase.LOOK_AT;
         this.left = this.between(who, 30, 50);
         this.прицел = 0;
         this.ждёмПрицел = 0;
         this.сказал = false;
         this.удивился = false;
         this.кусок = -1;
         this.хочуСказать = this.сказатьМожно(who);
         if (this.sight.animal() != null) {
            who.eyes().смотреть(this.sight.animal());
            who.присесть(true);
         }

      }
   }

   private void inspecting(BoryaEntity who) {
      if (!this.сталУгрозой(who)) {
         if (this.sight != null && this.sight.still(who, (double)24.0F)) {
            if (this.хочуСказать && !this.сказал) {
               this.выждатьИСказать(who);
            } else if (who.bubble().говорит()) {
               this.лицоПоКуску(who);
               this.слушает(who);
            } else {
               if (--this.left <= 0) {
                  this.sight = null;
                  who.eyes().отпустить();
                  who.присесть(false);
                  this.afterLook(who);
               }

            }
         } else {
            this.sight = null;
            who.eyes().отпустить();
            who.присесть(false);
            this.afterLook(who);
         }
      }
   }

   private void поглядывать(BoryaEntity who) {
      if (this.глядитНа == null) {
         if (--this.доВзгляда <= 0) {
            this.доВзгляда = this.between(who, 40, 80);
            Entity зверь = this.ближайшийЗверь(who);
            if (зверь != null) {
               this.глядитНа = зверь;
               this.глядеть = this.between(who, 30, 60);
               who.eyes().смотреть(зверь);
            }
         }
      } else {
         boolean пропал = !this.глядитНа.isAlive() || (double)this.глядитНа.distanceTo(who) > (double)15.0F || Threat.угроза(this.глядитНа);
         if (--this.глядеть <= 0 || пропал) {
            this.неГлядеть(who);
         }

      }
   }

   private void неГлядеть(BoryaEntity who) {
      if (this.глядитНа != null) {
         who.eyes().отпустить();
      }

      this.глядитНа = null;
      this.глядеть = 0;
   }

   private Entity ближайшийЗверь(BoryaEntity who) {
      List<Entity> видно = new ArrayList();

      for(Entity рядом : who.level().getEntities(who, who.getBoundingBox().inflate((double)10.0F), Sights::живое)) {
         if (this.visible(who, рядом)) {
            видно.add(рядом);
         }
      }

      return видно.isEmpty() ? null : (Entity)видно.get(who.getRandom().nextInt(видно.size()));
   }

   private Visit зверьПоглазеть(BoryaEntity who, Vec3 якорь) {
      this.seen.values().removeIf((until) -> until <= who.tickCount);
      List<Sights.Thing> звери = new ArrayList();

      for(Sights.Thing вещь : this.things(who)) {
         if (вещь.animal() != null && !this.seen.containsKey(вещь.key()) && !ПодЗемлёй.первуюОставить(who, вещь.animal()) && вещь.where().distToCenterSqr(якорь) <= this.room() * this.room()) {
            звери.add(вещь);
         }
      }

      while(!звери.isEmpty()) {
         Sights.Thing вещь = (Sights.Thing)звери.remove(who.getRandom().nextInt(звери.size()));
         if (this.отсюда(who, вещь)) {
            return new Visit(вещь, (BlockPos)null);
         }

         BlockPos где = this.гдеВстать(who, вещь.where(), вещь.animal());
         if (где != null) {
            return new Visit(вещь, где);
         }
      }

      return null;
   }

   private boolean догнать(BoryaEntity who) {
      if (this.sight != null && this.sight.animal() != null && this.зверьБыл != null) {
         if (++this.догоняем % 10 != 0) {
            return false;
         } else {
            Entity зверь = this.sight.animal();
            if (this.догоняем > 600) {
               this.бросить(who, "догонял " + this.sight.what() + " и не догнал");
               return true;
            } else if (this.отсюда(who, this.sight)) {
               who.stop();
               this.trip = -1;
               this.lookAt(who);
               return true;
            } else if (зверь.position().distanceTo(this.зверьБыл) <= (double)2.5F) {
               return false;
            } else {
               BlockPos где = this.гдеВстать(who, зверь.blockPosition(), зверь);
               if (где == null) {
                  this.бросить(who, this.sight.what() + " ушла туда, где не встать рядом");
                  return true;
               } else {
                  McFriend.LOGGER.info("Боря: {} ушла — перестраиваю дорогу к {}", this.sight.what(), где.toShortString());
                  this.зверьБыл = зверь.position();
                  int сколько = this.догоняем;
                  this.go(who, где, Phase.LOOK_GO);
                  this.догоняем = сколько;
                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   private boolean отсюда(BoryaEntity who, Sights.Thing вещь) {
      double даль = вещь.point().distanceTo(who.getEyePosition());
      Entity зверь = вещь.animal();
      if (даль <= (double)3.5F) {
         return зверь == null || this.visible(who, зверь);
      } else {
         return зверь != null && даль <= (double)6.0F && this.throughGlass(who, зверь);
      }
   }

   private BlockPos гдеВстать(BoryaEntity who, BlockPos где, Entity зверь) {
      Predicate<BlockPos> видно = зверь == null ? (клетка) -> true : (клетка) -> this.visibleFrom(who, клетка, зверь);
      if (who.погода().вСухомУДождя()) {
         Level var6 = who.level();
         if (var6 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var6;
            видно = (клетка) -> Shelter.сухо(мир, клетка) && видно.test(клетка);
         }
      }

      BlockPos вплотную = Spots.near(who.level(), this.columns(who), где, 1, 2, 2, 1, who.blockPosition(), (double)who.getBbHeight(), видно);
      return вплотную == null && зверь != null ? Spots.near(who.level(), this.columns(who), где, 3, 4, 2, 3, who.blockPosition(), (double)who.getBbHeight(), видно) : вплотную;
   }

   private boolean сталУгрозой(BoryaEntity who) {
      if (this.sight != null && this.sight.animal() != null && Threat.угроза(this.sight.animal())) {
         who.bubble().оборвать(this.хозяин);
         if (this.phase == Phase.LOOK_AT && this.удивился) {
            who.eyes().погасить(this.взгляд);
         }

         who.присесть(false);
         String кто = this.зовут(this.sight.animal());
         who.diary().write(who.level().getGameTime(), "бросил разговор", "", "", 1, this.name(), кто + " злится на нас", кто);
         this.бросить(who, this.sight.what() + " злится на нас — разговор кончен");
         return true;
      } else {
         return false;
      }
   }

   private void бросить(BoryaEntity who, String почему) {
      if (this.walking(who)) {
         who.stop();
      }

      this.trip = -1;
      this.pause(who, почему);
      this.sight = null;
      this.зверьБыл = null;
      who.eyes().отпустить();
   }

   private void выждатьИСказать(BoryaEntity who) {
      if (who.eyes().наЦели()) {
         if (!this.удивился) {
            this.реплика = Lines.про(this.sight.animal(), who.met(), who.getRandom());
            this.взгляд = this.реплика.взглядНачала();
            float держать = 0.5F + this.реплика.прогон(0);
            who.eyes().выходка(this.взгляд, держать);
            this.удивился = true;
         }

         if (++this.прицел >= 10) {
            this.сказатьПро(who, this.sight.animal(), this.реплика);
            this.сказал = true;
         }

      } else {
         this.прицел = 0;
         if (++this.ждёмПрицел > 100) {
            this.хочуСказать = false;
         }

      }
   }

   private boolean сказатьМожно(BoryaEntity who) {
      Entity зверь = this.sight.animal();
      return зверь != null && this.слышат(who) && Lines.знаем(зверь) && who.said().можно(Lines.имя(зверь), who.level().getGameTime());
   }

   private void сказатьПро(BoryaEntity who, Entity зверь, Lines.Фраза реплика) {
      if (реплика != null && !реплика.пусто()) {
         boolean впервые = who.met().встреч(Lines.имя(зверь)) == 0;
         who.said().сказал(Lines.имя(зверь), who.level().getGameTime());
         who.met().встретил(Lines.имя(зверь));
         who.bubble().сказать(реплика, this.хозяин);
         this.началоФразы(who, реплика);
         this.вЖурнал(who, зверь, реплика, впервые);
         this.кусок = 0;
         this.слушает(who);
         McFriend.LOGGER.info("Боря: заметил {} — «{}»", Lines.имя(зверь), реплика.текст());
      }
   }

   private void мелочь(BoryaEntity who) {
      if (!who.bubble().говорит()) {
         String про = "";
         String что;
         switch (this.phase.ordinal()) {
            case 0:
            case 10:
               if (this.глядитНа != null) {
                  что = "поглядывал на зверей";
                  про = this.зовут(this.глядитНа);
               } else {
                  что = "осматривался";
                  String куда = this.осмотр.что();
                  if (куда.startsWith("через плечо ")) {
                     куда = куда.substring("через плечо ".length());
                  }

                  про = куда.startsWith("на ") ? куда : "";
               }
               break;
            case 1:
               что = this.sight != null && this.sight.animal() != null ? "подошёл к зверю" : "подошёл к вещи";
               про = this.чтоЭто();
               break;
            case 2:
               что = this.sight != null && this.sight.animal() != null ? "разглядывал зверя" : "разглядывал вещь";
               про = this.чтоЭто();
               break;
            case 3:
               что = "поглядывал на тебя";
               break;
            case 4:
               что = "смотрел на солнце";
               break;
            case 5:
               что = "смотрел на луну";
               break;
            case 6:
            default:
               что = null;
               break;
            case 7:
               if (this.зачемИдти == Phase.LOOK_GO && this.sight != null) {
                  что = this.sight.animal() != null ? "подошёл к зверю" : "подошёл к вещи";
                  про = this.чтоЭто();
               } else {
                  что = "гулял";
               }
               break;
            case 8:
               что = "смотрел на тебя";
               break;
            case 9:
               что = "гулял";
         }

         if (что != null) {
            who.diary().мелочь(who.level().getGameTime(), что, про, this.name());
         }

      }
   }

   private String чтоЭто() {
      if (this.sight == null) {
         return "";
      } else {
         return this.sight.animal() != null ? this.зовут(this.sight.animal()) : this.sight.what().toLowerCase(Locale.ROOT);
      }
   }

   private String зовут(Entity зверь) {
      return (Lines.знаем(зверь) ? Lines.зовут(Lines.имя(зверь)) : зверь.getType().getDescription().getString()).toLowerCase(Locale.ROOT);
   }

   private void вЖурнал(BoryaEntity who, Entity зверь, Lines.Фраза реплика, boolean впервые) {
      boolean ручной = Lines.ручной(зверь);
      String var10000 = this.зовут(зверь);
      String кто = var10000 + (ручной ? " игрока" : "");
      String почему = this.велели ? "велели посмотреть из окна" : (впервые ? "первая встреча: " : "рядом ") + кто;
      String что = реплика.тебе() ? "сказал игроку" : (ручной ? "сказал зверю игрока" : "сказал зверю");
      Diary var9 = who.diary();
      long var10001 = who.level().getGameTime();
      String var10003 = реплика.текст();
      var9.write(var10001, что, "«" + var10003 + "»", "", 1, this.name(), почему, реплика.тебе() ? "" : кто);
   }

   private void слушает(BoryaEntity who) {
      if (this.sight != null) {
         Entity var3 = this.sight.animal();
         if (var3 instanceof Hears) {
            Hears зверь = (Hears)var3;
            зверь.mcfriend$слушать(who, who.level().getGameTime() + 2L);
         }
      }

   }

   private void лицоПоКуску(BoryaEntity who) {
      int сейчас = who.bubble().чья() == this.хозяин ? who.bubble().кусок() : -1;
      if (this.реплика != null && сейчас >= 0 && сейчас != this.кусок) {
         this.кусок = сейчас;
         if (сейчас < this.реплика.куски().size() && ((Lines.Кусок)this.реплика.куски().get(сейчас)).моргнуть()) {
            who.eyes().моргнутьСейчас();
         }

         int надо = this.реплика.взглядКуска(сейчас);
         if (надо != this.взгляд) {
            this.взгляд = надо;
            who.eyes().выходка(надо, this.реплика.прогон(сейчас));
         }
      }
   }

   private void afterLook(BoryaEntity who) {
      if (who.tickCount >= this.nextGlance && this.player != null && this.visible(who, this.player)) {
         this.nextGlance = who.tickCount + 400;
         this.phase = Phase.GLANCE;
         this.left = this.between(who, 40, 60);
      } else {
         this.decide(who);
      }
   }

   private void glancing(BoryaEntity who) {
      if (this.player != null && !this.player.isRemoved()) {
         if (--this.left <= 0) {
            this.decide(who);
         }

      } else {
         this.decide(who);
      }
   }

   private boolean можноОтвлечься(BoryaEntity who) {
      if (who.bubble().говорит()) {
         return false;
      } else if (who.вода().занят(who)) {
         return false;
      } else if (who.оДожде().держитВзгляд()) {
         return false;
      } else {
         boolean var10000;
         switch (this.phase.ordinal()) {
            case 0:
               var10000 = this.глядитНа == null;
               break;
            case 1:
            case 2:
            case 4:
            case 5:
            case 6:
            case 8:
            default:
               var10000 = false;
               break;
            case 3:
            case 9:
            case 10:
               var10000 = true;
               break;
            case 7:
               var10000 = this.зачемИдти == Phase.WANDER;
         }

         return var10000;
      }
   }

   private void уши(BoryaEntity who) {
      long сейчас = who.level().getGameTime();
      Ears.Звук звук = who.уши().взять(сейчас, (з) -> послышалось(who, з));
      if (звук != null && who.tickCount >= this.неОглядыватьсяДо && !who.eyes().оглядывается() && this.phase != Phase.EYE && this.можноОтвлечься(who)) {
         who.eyes().оглянуться(звук.где(), 30);
         this.неОглядыватьсяДо = who.tickCount + 160;
         McFriend.LOGGER.info("Боря: послышалось — {}, оглянулся", Ears.словами(звук.что()));
      }
   }

   private static boolean послышалось(BoryaEntity who, Ears.Звук з) {
      if (з.кто() != who && !(з.где().distanceTo(who.getEyePosition()) > (double)12.0F)) {
         return з.это(GameEvent.BLOCK_DESTROY) || з.это(GameEvent.BLOCK_PLACE) || з.это(GameEvent.CONTAINER_OPEN) || з.это(GameEvent.BLOCK_OPEN) || з.это(GameEvent.EAT);
      } else {
         return false;
      }
   }

   private void тудаЖе(BoryaEntity who, boolean наМеня) {
      if (who.tickCount % 5 == 0) {
         Vec3 куда = !наМеня && this.player != null ? this.кудаСмотришь(who) : null;
         if (куда == null) {
            this.тыСмотришь = null;
            this.тыСмотришьТиков = 0;
         } else if (this.тыСмотришь != null && !(this.тыСмотришь.distanceTo(куда) > (double)1.5F)) {
            this.тыСмотришьТиков += 5;
            if (this.тыСмотришьТиков >= 40 && who.tickCount >= this.неТудаЖеДо && !who.eyes().оглядывается() && this.phase != Phase.EYE && this.можноОтвлечься(who)) {
               who.eyes().оглянуться(this.тыСмотришь, 40);
               this.неТудаЖеДо = who.tickCount + 400;
               this.тыСмотришьТиков = 0;
               McFriend.LOGGER.info("Боря: ты куда-то смотришь — глянул туда же");
            }
         } else {
            this.тыСмотришь = куда;
            this.тыСмотришьТиков = 0;
         }
      }
   }

   private Vec3 кудаСмотришь(BoryaEntity who) {
      Vec3 глаза = this.player.getEyePosition();
      Vec3 туда = this.player.getViewVector(1.0F).scale((double)24.0F);
      HitResult блок = this.player.pick((double)24.0F, 1.0F, false);
      double доБлока = блок.getType() == HitResult.Type.MISS ? (double)576.0F : блок.getLocation().distanceToSqr(глаза);
      EntityHitResult кто = ProjectileUtil.getEntityHitResult(this.player, глаза, глаза.add(туда), this.player.getBoundingBox().expandTowards(туда).inflate((double)1.0F), (e) -> e != who && e != this.player && e.isPickable(), доБлока);
      if (кто != null) {
         return кто.getEntity().getBoundingBox().getCenter();
      } else {
         return блок.getType() == HitResult.Type.MISS ? null : блок.getLocation();
      }
   }

   private void вОтвет(BoryaEntity who) {
      this.неГлядеть(who);
      if (this.walking(who)) {
         who.stop();
      }

      this.trip = -1;
      who.hurry(false);
      who.присесть(false);
      this.phase = Phase.EYE;
      this.отвёл = 0;
      this.вОтветТиков = 0;
      this.сказал = false;
      this.кусок = -1;
      this.реплика = null;
      this.взгляд = 0;
      who.eyes().смотреть(this.player);
      McFriend.LOGGER.info("Боря: на меня смотрят — смотрю в ответ");
   }

   private void глядитВОтвет(BoryaEntity who) {
      ++this.вОтветТиков;
      if (who.bubble().говорит()) {
         this.лицоПоКуску(who);
      } else if (who.watched().смотрит()) {
         this.отвёл = 0;
         if (this.вОтветТиков >= 200) {
            this.отвестиГлаза(who, 400);
         } else {
            if (!this.сказал && who.watched().копилка() >= 120 && this.вОтветТиков >= 20) {
               this.сказал = true;
               this.сказатьНаВзгляд(who);
            }

         }
      } else {
         if (++this.отвёл >= 20) {
            this.отвестиГлаза(who, 40);
         }

      }
   }

   private void отвестиГлаза(BoryaEntity who, int неОтвечать) {
      who.eyes().отпустить();
      if (this.взгляд != 0) {
         who.eyes().погасить(this.взгляд);
      }

      this.неОтвечатьДо = who.tickCount + неОтвечать;
      this.rest(who);
   }

   private void сказатьНаВзгляд(BoryaEntity who) {
      long сейчас = who.level().getGameTime();
      if (Lines.знаем(Lines.УСТАВИЛСЯ) && who.said().можно(Lines.УСТАВИЛСЯ, сейчас)) {
         Lines.Фраза фраза = Lines.про(Lines.УСТАВИЛСЯ, who, who.met(), who.getRandom());
         if (!фраза.пусто()) {
            this.реплика = фраза;
            this.взгляд = фраза.взглядНачала();
            who.said().сказал(Lines.УСТАВИЛСЯ, сейчас);
            who.met().встретил(Lines.УСТАВИЛСЯ);
            who.eyes().выходка(this.взгляд, фраза.прогон(0));
            who.bubble().сказать(фраза, this.хозяин);
            who.рыба().сказал(who, фраза);
            who.diary().write(сейчас, "сказал игроку", "«" + фраза.текст() + "»", "", 1, this.name(), "игрок смотрел на меня долго не отрываясь");
            this.началоФразы(who, фраза);
            this.кусок = 0;
            McFriend.LOGGER.info("Боря: на меня уставились — «{}»", фраза.текст());
         }
      }
   }

   private void началоФразы(BoryaEntity who, Lines.Фраза фраза) {
      if (фраза.неМоргает()) {
         who.eyes().неМоргать(Math.round(фраза.длится() * 20.0F) + 10);
      }

      if (!фраза.куски().isEmpty() && ((Lines.Кусок)фраза.куски().get(0)).моргнуть()) {
         who.eyes().моргнутьСейчас();
      }

   }

   private boolean пораДумать(BoryaEntity who) {
      if (this.player != null && !this.player.isSpectator() && Lines.знаем(Lines.МЫСЛЬ) && !who.isSleeping() && !who.злится() && !who.враги().настороже() && !who.bubble().говорит()) {
         return who.tickCount >= this.мысльНеРаньше && who.bubble().молчит() >= 3600L && (double)who.distanceTo(this.player) <= (double)16.0F && Sights.видитТебя(who, this.player);
      } else {
         return false;
      }
   }

   private void думать(BoryaEntity who) {
      this.мысльНеРаньше = who.tickCount + 3600;
      Lines.Фраза фраза = Lines.про(Lines.МЫСЛЬ, who, who.met(), who.getRandom());
      if (фраза != null && !фраза.пусто()) {
         this.неГлядеть(who);
         if (this.walking(who)) {
            who.stop();
         }

         who.присесть(false);
         this.phase = Phase.THINK;
         this.sight = null;
         Vec3 кТебе = this.player.position().subtract(who.position()).multiply((double)1.0F, (double)0.0F, (double)1.0F);
         Vec3 вдаль;
         if (кТебе.lengthSqr() < (double)0.25F) {
            float яв = who.yBodyRot * ((float)Math.PI / 180F);
            вдаль = new Vec3(-Math.sin((double)яв), (double)0.0F, Math.cos((double)яв));
         } else {
            double угол = Math.toRadians((double)100.0F + who.getRandom().nextDouble() * (double)40.0F) * (who.getRandom().nextBoolean() ? (double)1.0F : (double)-1.0F);
            вдаль = кТебе.normalize().yRot((float)угол);
         }

         who.eyes().смотреть(who.getEyePosition().add(вдаль.scale((double)24.0F)), false);
         who.bubble().сказатьСЛицом(фраза, this.хозяин, Lines.МЫСЛЬ.getPath());
         this.началоФразы(who, фраза);
         who.said().сказал(Lines.МЫСЛЬ, who.level().getGameTime());
         who.met().встретил(Lines.МЫСЛЬ);
         this.left = Math.round(фраза.длится() * 20.0F) + 60;
         McFriend.LOGGER.info("Боря: мысль вслух — «{}»", фраза.текст());
      }
   }

   private void думает(BoryaEntity who) {
      if (!who.bubble().моя(this.хозяин) || --this.left <= 0) {
         who.eyes().отпустить();
         this.afterLook(who);
      }
   }

   private ResourceLocation пораНаНебо(BoryaEntity who) {
      if (this.nextSky == 0) {
         this.nextSky = who.tickCount + this.between(who, 1200, 6000);
      }

      if (who.tickCount < this.nextSky) {
         return null;
      } else {
         ResourceLocation что = видноНебо(who);
         if (что == null) {
            this.nextSky = who.tickCount + 100;
         }

         return что;
      }
   }

   private void наНебо(BoryaEntity who, ResourceLocation что) {
      this.неГлядеть(who);
      if (this.walking(who)) {
         who.stop();
      }

      who.присесть(false);
      boolean луна = Lines.ЛУНА.equals(что);
      this.phase = луна ? Phase.MOON : Phase.SKY;
      this.небо = что;
      this.sight = null;
      this.left = this.between(who, 60, 100);
      this.nextSky = who.tickCount + this.between(who, 1200, 6000);
      this.прицел = 0;
      this.сказал = false;
      this.кусок = -1;
      long сейчас = who.level().getGameTime();
      this.реплика = this.слышат(who) && Lines.знаем(что) && who.said().можно(что, сейчас) ? Lines.про(что, who, who.met(), who.getRandom()) : null;
      this.хочуСказать = this.реплика != null && !this.реплика.пусто();
      Vec3 туда = луна ? кЛуне(who.level()) : кСолнцу(who.level());
      who.eyes().смотреть(who.getEyePosition().add(туда.scale((double)100.0F)), false);
      float держать = (float)this.left / 20.0F;
      if (this.хочуСказать) {
         держать = Math.max(держать, 0.5F + this.реплика.длится());
      }

      this.взгляд = Lines.взгляд(что);
      if (this.хочуСказать) {
         who.eyes().выходка(this.взгляд, держать);
      } else {
         who.eyes().мимоходом(this.взгляд, держать);
      }

      McFriend.LOGGER.info("Боря: смотрит на {}{}", луна ? "луну" : "солнце", this.хочуСказать ? " и скажет" : "");
   }

   private void смотритНаНебо(BoryaEntity who) {
      --this.left;
      if (this.хочуСказать && !this.сказал) {
         if (++this.прицел >= 10 && who.eyes().стережёт() == null && !who.eyes().оглядывается()) {
            this.сказатьПроНебо(who);
         } else if (this.прицел >= 10 && this.left <= 0) {
            this.хочуСказать = false;
         }

      } else if (who.bubble().говорит()) {
         this.лицоПоКуску(who);
      } else {
         if (this.left <= 0) {
            who.eyes().отпустить();
            who.eyes().погасить(this.взгляд);
            this.afterLook(who);
         }

      }
   }

   private void сказатьПроНебо(BoryaEntity who) {
      who.said().сказал(this.небо, who.level().getGameTime());
      who.met().встретил(this.небо);
      who.bubble().сказать(this.реплика, this.хозяин);
      this.началоФразы(who, this.реплика);
      Diary var10000 = who.diary();
      long var10001 = who.level().getGameTime();
      String var10003 = this.реплика.текст();
      var10000.write(var10001, "сказал про небо", "«" + var10003 + "»", "", 1, this.name(), Lines.ЛУНА.equals(this.небо) ? "посмотрел на луну" : "посмотрел на солнце");
      this.сказал = true;
      this.кусок = 0;
      McFriend.LOGGER.info("Боря: про {} — «{}»", this.небо.getPath(), this.реплика.текст());
   }

   static Vec3 кСолнцу(Level мир) {
      double угол = (double)мир.getSunAngle(1.0F);
      return new Vec3(-Math.sin(угол), Math.cos(угол), (double)0.0F);
   }

   static Vec3 кЛуне(Level мир) {
      return кСолнцу(мир).scale((double)-1.0F);
   }

   private static boolean небоОткрыто(Level мир) {
      return мир.dimensionType().hasSkyLight() && !мир.dimensionType().hasCeiling() && !мир.isRaining();
   }

   static boolean солнцеВидно(BoryaEntity who) {
      Level мир = who.level();
      if (!небоОткрыто(мир)) {
         return false;
      } else {
         Vec3 туда = кСолнцу(мир);
         return туда.y >= 0.1 && Sights.небоВидно(who, туда);
      }
   }

   static boolean лунаВидна(BoryaEntity who) {
      Level мир = who.level();
      if (небоОткрыто(мир) && мир.getMoonPhase() != 4) {
         Vec3 туда = кЛуне(мир);
         return туда.y >= 0.1 && Sights.небоВидно(who, туда);
      } else {
         return false;
      }
   }

   static ResourceLocation видноНебо(BoryaEntity who) {
      if (солнцеВидно(who)) {
         return Lines.СОЛНЦЕ;
      } else {
         return лунаВидна(who) ? Lines.ЛУНА : null;
      }
   }

   private void decide(BoryaEntity who) {
      if (who.getRandom().nextDouble() < Settings.get().idleStandAgainChance()) {
         this.rest(who);
      } else {
         this.roam(who);
      }
   }

   private void roam(BoryaEntity who) {
      Vec3 якорь = this.якорь(who);
      if (якорь != null && !this.следит.занят()) {
         this.кПримете = null;
         if (!(who.getRandom().nextDouble() < 0.4) || !this.кПриметному(who)) {
            boolean small = Появление.первыеДни(who.level()) || who.шахта().сам().тренировочнаяНочь(who) || who.getRandom().nextDouble() < Settings.get().idleShortWalkChance();
            BlockPos spot = this.wanderSpot(who, якорь, small ? (double)4.0F : (double)10.0F, small ? (double)10.0F : (double)28.0F);
            if (spot == null) {
               spot = this.wanderSpot(who, якорь, (double)4.0F, (double)28.0F);
            }

            if (spot != null && !who.шахта().можноТуда(who, spot)) {
               spot = null;
            }

            if (spot == null) {
               this.pause(who, "некуда пойти");
            } else {
               McFriend.LOGGER.info("Боря: брожу — к {} ({} бл)", spot.toShortString(), String.format("%.0f", Math.sqrt(spot.distToCenterSqr(who.position()))));
               this.go(who, spot, Phase.WANDER);
            }
         }
      } else {
         this.rest(who);
      }
   }

   private boolean кПриметному(BoryaEntity who) {
      List<Sights.Приметное> рядом = new ArrayList();
      Vec3 уДома = this.дома ? this.якорь(who) : null;

      for(Sights.Приметное п : Sights.приметное(who.level(), who, 12, 3, who.getRandom())) {
         if ((п.вид() == Sights.Примета.ЦВЕТОК || п.вид() == Sights.Примета.СВЕТ || п.вид() == Sights.Примета.РУДА) && who.шахта().можноТуда(who, п.где()) && (уДома == null || !(п.где().distToCenterSqr(уДома) > this.room() * this.room())) && (!this.тыПодЗемлёй || this.player == null || !(п.где().distToCenterSqr(this.player.position()) > (double)36.0F))) {
            double даль = Math.hypot((double)п.где().getX() + (double)0.5F - who.getX(), (double)п.где().getZ() + (double)0.5F - who.getZ());
            Integer до = (Integer)this.seen.get(п.где());
            if (!(даль < (double)3.0F) && !(даль > (double)12.0F) && (до == null || who.tickCount >= до) && Sights.видноКлетку(who, п.где())) {
               рядом.add(п);
            }
         }
      }

      while(!рядом.isEmpty()) {
         Sights.Приметное п = (Sights.Приметное)рядом.remove(who.getRandom().nextInt(рядом.size()));
         BlockPos встать = this.стоятьУ(who, п.где());
         if (встать != null) {
            this.кПримете = п;
            this.seen.put(п.где(), who.tickCount + 6000);
            McFriend.LOGGER.info("Боря: брожу — к приметному, {} у {}", п.вид().словами, п.где().toShortString());
            this.go(who, встать, Phase.WANDER);
            return true;
         }
      }

      return false;
   }

   private BlockPos стоятьУ(BoryaEntity who, BlockPos где) {
      BlockPos лучшая = null;
      double ближе = Double.MAX_VALUE;

      for(Direction сторона : Direction.Plane.HORIZONTAL) {
         BlockPos клетка = Spots.ground(who.level(), где.getX() + сторона.getStepX(), где.getZ() + сторона.getStepZ(), где.getY(), 2, 2, (double)who.getBbHeight());
         if (клетка != null) {
            double даль = клетка.distToCenterSqr(who.position());
            if (даль < ближе) {
               ближе = даль;
               лучшая = клетка;
            }
         }
      }

      return лучшая;
   }

   private void arrive(BoryaEntity who, Walk walk) {
      switch (walk.ordinal()) {
         case 0:
         default:
            break;
         case 1:
            this.fails = 0;
            if (this.кПримете != null) {
               who.eyes().оглянуться(Vec3.atCenterOf(this.кПримете.где()), 40);
               this.кПримете = null;
            }

            this.rest(who);
            break;
         case 2:
            this.pause(who, "не дошёл до " + this.target.toShortString());
      }

   }

   private void pause(BoryaEntity who, String why) {
      ++this.fails;
      this.phase = Phase.PAUSE;
      this.left = Math.min(600, 40 << Math.min(this.fails - 1, 10));
      this.idle.reset(who, this.columns(who));
      McFriend.LOGGER.info("Боря: {} — передышка {} с", why, this.left / 20);
   }

   private void поПросьбе(BoryaEntity who, ResourceLocation вид) {
      if (who.вода().занят(who)) {
         McFriend.LOGGER.info("Боря: просили посмотреть на {}, а он занят водой", вид.getPath());
      } else if (!Lines.СОЛНЦЕ.equals(вид) && !Lines.ЛУНА.equals(вид)) {
         Entity ближний = null;
         double ближе = (double)576.0F;

         for(Entity рядом : who.level().getEntities(who, who.getBoundingBox().inflate((double)24.0F))) {
            if (вид.equals(Lines.имя(рядом))) {
               double даль = who.distanceToSqr(рядом);
               if (даль < ближе) {
                  ближе = даль;
                  ближний = рядом;
               }
            }
         }

         if (ближний == null) {
            McFriend.LOGGER.info("Боря: просили посмотреть на «{}», а рядом таких нет", вид);
         } else {
            Sights.Thing вещь = new Sights.Thing(ближний.getType().getDescription().getString(), (BlockPos)null, ближний);
            if (this.отсюда(who, вещь)) {
               this.inspect(who, new Visit(вещь, (BlockPos)null));
               this.велели = true;
            } else {
               BlockPos где = this.гдеВстать(who, вещь.where(), вещь.animal());
               if (где == null) {
                  McFriend.LOGGER.info("Боря: к «{}» не подойти — встать негде", вид);
               } else {
                  this.inspect(who, new Visit(вещь, где));
                  this.велели = true;
               }
            }
         }
      } else {
         boolean видно = Lines.ЛУНА.equals(вид) ? лунаВидна(who) : солнцеВидно(who);
         if (who.bubble().говорит()) {
            McFriend.LOGGER.info("Боря: просили посмотреть на {}, а он договаривает", вид.getPath());
         } else if (видно) {
            this.наНебо(who, вид);
         } else {
            McFriend.LOGGER.info("Боря: просили посмотреть на {}, а не видно", вид.getPath());
         }

      }
   }

   private void go(BoryaEntity who, BlockPos spot, Phase then) {
      BlockPos кровать = who.ждётНочиУ();
      if (кровать != null && spot.distSqr(кровать) > (double)256.0F) {
         this.pause(who, "жду ночи — от кровати дальше 16 блоков не иду");
      } else if ((then == Phase.WANDER || then == Phase.LOOK_GO) && !this.walking(who)) {
         this.повернуться(who, spot, then);
      } else {
         this.пойти(who, spot, then);
      }
   }

   private void повернуться(BoryaEntity who, BlockPos spot, Phase then) {
      this.phase = Phase.TURN;
      this.кудаИдти = spot;
      this.зачемИдти = then;
      this.поворотТиков = 0;
      this.огляделся = -1;
      if (!this.идётКЗверю()) {
         who.eyes().смотреть(new Vec3((double)spot.getX() + (double)0.5F, who.getEyeY(), (double)spot.getZ() + (double)0.5F), false);
      }

   }

   private boolean идётКЗверю() {
      return this.зачемИдти == Phase.LOOK_GO && this.sight != null && this.sight.animal() != null;
   }

   private void поворачивается(BoryaEntity who) {
      if (!this.идётКЗверю() || !this.сталУгрозой(who)) {
         ++this.поворотТиков;
         if (this.огляделся < 0) {
            double dx = (double)this.кудаИдти.getX() + (double)0.5F - who.getX();
            double dz = (double)this.кудаИдти.getZ() + (double)0.5F - who.getZ();
            float туда = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
            boolean повернулся = Math.abs(Mth.wrapDegrees(туда - who.yBodyRot)) <= 15.0F;
            if (повернулся || this.поворотТиков >= 40) {
               this.огляделся = 10;
               if (!this.идётКЗверю()) {
                  who.eyes().глянуть(new Vec3((double)this.кудаИдти.getX() + (double)0.5F, (double)this.кудаИдти.getY() + 0.1, (double)this.кудаИдти.getZ() + (double)0.5F));
               }

            }
         } else if (--this.огляделся <= 0) {
            if (!this.идётКЗверю()) {
               who.eyes().отпустить();
            }

            this.пойти(who, this.кудаИдти, this.зачемИдти);
         }
      }
   }

   private void пойти(BoryaEntity who, BlockPos spot, Phase then) {
      this.phase = then;
      this.target = spot;
      this.walked = 0;
      who.hurry(false);
      who.безЛопаты(then == Phase.LOOK_GO);
      this.walkTo(who, spot);
      this.trip = who.trip();
   }

   private boolean walking(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   private Walk walk(BoryaEntity who, int limit) {
      if (this.walking(who)) {
         if (!who.hurrying() && who.isSprinting()) {
            McFriend.LOGGER.info("Боря: шагом до {} не дойти, а бегом незачем — бросаю", this.target.toShortString());
            return this.quit(who);
         } else if (++this.walked <= limit) {
            return Walk.GOING;
         } else {
            McFriend.LOGGER.info("Боря: шёл {} с и не дошёл до {} — бросаю", limit / 20, this.target.toShortString());
            return this.quit(who);
         }
      } else {
         this.trip = -1;
         who.hurry(false);
         return this.reached(who, this.target) ? Walk.ARRIVED : Walk.FAILED;
      }
   }

   private Walk quit(BoryaEntity who) {
      who.stop();
      who.hurry(false);
      this.trip = -1;
      return Walk.FAILED;
   }

   private boolean reached(BoryaEntity who, BlockPos spot) {
      double dx = who.getX() - ((double)spot.getX() + (double)0.5F);
      double dz = who.getZ() - ((double)spot.getZ() + (double)0.5F);
      return dx * dx + dz * dz <= (double)6.25F && Math.abs(who.getY() - (double)spot.getY()) <= (double)2.0F;
   }

   private void notice(BoryaEntity who) {
      if (who.tickCount >= this.nextCheck) {
         this.nextCheck = who.tickCount + 20;
         this.player = this.дома ? null : this.player(who);
         this.company = this.дома || this.player != null && !who.шахта().нельзяЗаТобой();
         if (!this.дома && who.уДома()) {
            this.company = false;
         }

         this.тыПодЗемлёй = this.player != null && Теснота.подЗемлёй(who.level(), this.player.blockPosition());
      }
   }

   private int between(BoryaEntity who, int least, int most) {
      return least + who.getRandom().nextInt(most - least + 1);
   }

   private BlockPos wanderSpot(BoryaEntity who, Vec3 якорь, double least, double most) {
      BlockPos кровать = who.ждётНочиУ();
      if (кровать == null) {
         if (who.погода().вУкрытии()) {
            BlockPos место = who.укрытие().спрятался();
            Vec3 вокруг = место == null ? who.position() : Vec3.atBottomCenterOf(место);

            for(int попытка = 0; попытка < 6; ++попытка) {
               BlockPos spot = Spots.wander(who.level(), this.columns(who), who, вокруг, (double)1.0F, (double)4.0F, (double)4.0F, 16, 6);
               if (spot != null) {
                  Level var13 = who.level();
                  if (var13 instanceof ServerLevel) {
                     ServerLevel мир = (ServerLevel)var13;
                     if (Shelter.сухо(мир, spot)) {
                        return spot;
                     }
                  }
               }
            }

            return null;
         } else {
            if (who.погода().вСухомУДождя()) {
               Level попытка = who.level();
               if (попытка instanceof ServerLevel) {
                  ServerLevel мир = (ServerLevel)попытка;

                  for(int попытка = 0; попытка < 6; ++попытка) {
                     BlockPos spot = Spots.wander(who.level(), this.columns(who), who, якорь, least, most, this.room(), 16, 6);
                     if (spot != null && Shelter.сухо(мир, spot)) {
                        return spot;
                     }
                  }

                  return null;
               }
            }

            return Spots.wander(who.level(), this.columns(who), who, якорь, least, most, this.room(), 16, 6);
         }
      } else {
         boolean сухо = who.погода().вУкрытии() || who.погода().вСухомУДождя();
         int попытка = 0;

         BlockPos spot;
         while(true) {
            if (попытка >= 6) {
               return null;
            }

            spot = Spots.wander(who.level(), this.columns(who), who, Vec3.atBottomCenterOf(кровать), (double)1.0F, Math.min(most, (double)16.0F), (double)16.0F, 16, 6);
            if (spot != null) {
               if (!сухо) {
                  break;
               }

               Level var12 = who.level();
               if (!(var12 instanceof ServerLevel)) {
                  break;
               }

               ServerLevel мир = (ServerLevel)var12;
               if (Shelter.сухо(мир, spot)) {
                  break;
               }
            }

            ++попытка;
         }

         return spot;
      }
   }

   private Visit зверьРядом(BoryaEntity who, Vec3 якорь) {
      long сейчас = who.level().getGameTime();
      Sights.Thing лучший = null;
      int важность = Integer.MIN_VALUE;
      double ближе = Double.MAX_VALUE;

      for(Sights.Thing вещь : this.things(who)) {
         Entity зверь = вещь.animal();
         if (зверь != null && Lines.знаем(зверь) && !ПодЗемлёй.первуюОставить(who, зверь) && who.said().можно(Lines.имя(зверь), сейчас) && !(вещь.where().distToCenterSqr(якорь) > this.room() * this.room())) {
            int его = Lines.приоритет(зверь);
            double даль = who.distanceToSqr(зверь);
            if (его > важность || его == важность && даль < ближе) {
               лучший = вещь;
               важность = его;
               ближе = даль;
            }
         }
      }

      if (лучший == null) {
         return null;
      } else if (this.отсюда(who, лучший)) {
         return new Visit(лучший, (BlockPos)null);
      } else {
         BlockPos где = this.гдеВстать(who, лучший.where(), лучший.animal());
         return где == null ? null : new Visit(лучший, где);
      }
   }

   private Visit visit(BoryaEntity who, Vec3 якорь) {
      this.seen.values().removeIf((until) -> until <= who.tickCount);
      List<Sights.Thing> found = this.things(who);
      found.removeIf((thingx) -> this.seen.containsKey(thingx.key()) || thingx.where().distToCenterSqr(якорь) > this.room() * this.room() || ПодЗемлёй.первуюОставить(who, thingx.animal()));
      this.columns(who);

      for(int tries = 0; tries < 4 && !found.isEmpty(); ++tries) {
         Sights.Thing thing = (Sights.Thing)found.remove(who.getRandom().nextInt(found.size()));
         if (this.отсюда(who, thing)) {
            return new Visit(thing, (BlockPos)null);
         }

         BlockPos spot = this.гдеВстать(who, thing.where(), thing.animal());
         if (spot != null) {
            return new Visit(thing, spot);
         }
      }

      return null;
   }

   Player player(BoryaEntity who) {
      return who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), (double)64.0F, (entity) -> EntitySelector.NO_SPECTATORS.test(entity) && entity.isAlive());
   }

   boolean visible(BoryaEntity who, Entity what) {
      return Sights.видно(who, what);
   }

   boolean throughGlass(BoryaEntity who, Entity what) {
      return Sights.видно(who, what) && !who.hasLineOfSight(what);
   }

   boolean visibleFrom(BoryaEntity who, BlockPos where, Entity what) {
      return Sights.видноОттуда(who, where, what);
   }

   Spots.Columns columns(BoryaEntity who) {
      return Spots.of(who.level());
   }

   List<Sights.Thing> things(BoryaEntity who) {
      return Sights.around(who.level(), who, 12, 4);
   }

   void walkTo(BoryaEntity who, BlockPos spot) {
      who.sendTo(spot);
   }

   static enum Phase {
      REST("осматривается"),
      LOOK_GO("идёт осмотреть"),
      LOOK_AT("осматривает"),
      GLANCE("смотрит на игрока"),
      SKY("смотрит на солнце"),
      MOON("смотрит на луну"),
      THINK("думает вслух"),
      TURN("поворачивается"),
      EYE("смотрит в ответ"),
      WANDER("бродит"),
      PAUSE("передышка");

      final String label;

      private Phase(String label) {
         this.label = label;
      }

      // $FF: synthetic method
      private static Phase[] $values() {
         return new Phase[]{REST, LOOK_GO, LOOK_AT, GLANCE, SKY, MOON, THINK, TURN, EYE, WANDER, PAUSE};
      }
   }

   private static enum Walk {
      GOING,
      ARRIVED,
      FAILED;

      // $FF: synthetic method
      private static Walk[] $values() {
         return new Walk[]{GOING, ARRIVED, FAILED};
      }
   }

   static record Visit(Sights.Thing thing, BlockPos spot) {
   }
}
