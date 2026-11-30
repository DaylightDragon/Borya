package net.donila.friend.fabric.task;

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
import net.minecraft.class_1297;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_1675;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_3966;
import net.minecraft.class_5712;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_239.class_240;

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
   private class_1297 глядитНа;
   private int глядеть;
   private int доВзгляда;
   private class_243 зверьБыл;
   private int догоняем;
   private Lines.Фраза реплика;
   private int left;
   private final Idle idle;
   private final Survey осмотр;
   private final Следит следит;
   private int trip;
   private class_2338 target;
   private int walked;
   private int fails;
   private boolean company;
   private int nextCheck;
   private class_1657 player;
   private Sights.Thing sight;
   private boolean велели;
   private int nextInspect;
   private int nextGlance;
   private int nextSky;
   private class_2960 небо;
   private class_2338 кудаИдти;
   private Phase зачемИдти;
   private int поворотТиков;
   private int огляделся;
   private int заметитЗа;
   private int отвёл;
   private int вОтветТиков;
   private int неОтвечатьДо;
   private int неОглядыватьсяДо;
   private class_243 тыСмотришь;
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

   private class_243 якорь(BoryaEntity who) {
      if (this.дома) {
         HomeMemory.Дом дом = who.дом().дом();
         return дом == null ? null : new class_243(дом.x(), (double)дом.низ(), дом.z());
      } else {
         return this.player == null ? null : this.player.method_19538();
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
         class_2960 велено = who.велено();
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

         if (this.phase != Phase.EYE && смотрит && this.player != null && взгляд.копилка() >= this.заметитЗа && who.field_6012 >= this.неОтвечатьДо && this.можноОтвлечься(who)) {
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
               class_2960 небо = !this.idle.stepping() && !вода && !who.враги().настороже() ? this.пораНаНебо(who) : null;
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
      class_243 якорь = this.якорь(who);
      Visit зверь = якорь == null ? null : this.зверьРядом(who, якорь);
      if (зверь != null) {
         this.nextInspect = who.field_6012 + 600;
         this.inspect(who, зверь);
      } else {
         if (якорь != null && who.method_59922().method_43057() < 0.5F) {
            Visit молча = this.зверьПоглазеть(who, якорь);
            if (молча != null) {
               this.inspect(who, молча);
               return;
            }
         }

         if (who.field_6012 >= this.nextInspect && who.method_59922().method_43057() < 0.35F) {
            this.nextInspect = who.field_6012 + 600;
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
      this.seen.put(this.sight.key(), who.field_6012 + 6000);
      if (visit.spot() == null) {
         this.lookAt(who);
      } else {
         McFriend.LOGGER.info("Боря: пойду посмотрю — {} в {}", this.sight.what(), this.sight.where().method_23854());
         if (this.sight.animal() != null) {
            who.eyes().смотреть(this.sight.animal());
            this.зверьБыл = this.sight.animal().method_19538();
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
            class_1297 зверь = this.ближайшийЗверь(who);
            if (зверь != null) {
               this.глядитНа = зверь;
               this.глядеть = this.between(who, 30, 60);
               who.eyes().смотреть(зверь);
            }
         }
      } else {
         boolean пропал = !this.глядитНа.method_5805() || (double)this.глядитНа.method_5739(who) > (double)15.0F || Threat.угроза(this.глядитНа);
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

   private class_1297 ближайшийЗверь(BoryaEntity who) {
      List<class_1297> видно = new ArrayList();

      for(class_1297 рядом : who.method_37908().method_8333(who, who.method_5829().method_1014((double)10.0F), Sights::живое)) {
         if (this.visible(who, рядом)) {
            видно.add(рядом);
         }
      }

      return видно.isEmpty() ? null : (class_1297)видно.get(who.method_59922().method_43048(видно.size()));
   }

   private Visit зверьПоглазеть(BoryaEntity who, class_243 якорь) {
      this.seen.values().removeIf((until) -> until <= who.field_6012);
      List<Sights.Thing> звери = new ArrayList();

      for(Sights.Thing вещь : this.things(who)) {
         if (вещь.animal() != null && !this.seen.containsKey(вещь.key()) && !ПодЗемлёй.первуюОставить(who, вещь.animal()) && вещь.where().method_19770(якорь) <= this.room() * this.room()) {
            звери.add(вещь);
         }
      }

      while(!звери.isEmpty()) {
         Sights.Thing вещь = (Sights.Thing)звери.remove(who.method_59922().method_43048(звери.size()));
         if (this.отсюда(who, вещь)) {
            return new Visit(вещь, (class_2338)null);
         }

         class_2338 где = this.гдеВстать(who, вещь.where(), вещь.animal());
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
            class_1297 зверь = this.sight.animal();
            if (this.догоняем > 600) {
               this.бросить(who, "догонял " + this.sight.what() + " и не догнал");
               return true;
            } else if (this.отсюда(who, this.sight)) {
               who.stop();
               this.trip = -1;
               this.lookAt(who);
               return true;
            } else if (зверь.method_19538().method_1022(this.зверьБыл) <= (double)2.5F) {
               return false;
            } else {
               class_2338 где = this.гдеВстать(who, зверь.method_24515(), зверь);
               if (где == null) {
                  this.бросить(who, this.sight.what() + " ушла туда, где не встать рядом");
                  return true;
               } else {
                  McFriend.LOGGER.info("Боря: {} ушла — перестраиваю дорогу к {}", this.sight.what(), где.method_23854());
                  this.зверьБыл = зверь.method_19538();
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
      double даль = вещь.point().method_1022(who.method_33571());
      class_1297 зверь = вещь.animal();
      if (даль <= (double)3.5F) {
         return зверь == null || this.visible(who, зверь);
      } else {
         return зверь != null && даль <= (double)6.0F && this.throughGlass(who, зверь);
      }
   }

   private class_2338 гдеВстать(BoryaEntity who, class_2338 где, class_1297 зверь) {
      Predicate<class_2338> видно = зверь == null ? (клетка) -> true : (клетка) -> this.visibleFrom(who, клетка, зверь);
      if (who.погода().вСухомУДождя()) {
         class_1937 var6 = who.method_37908();
         if (var6 instanceof class_3218) {
            class_3218 мир = (class_3218)var6;
            видно = (клетка) -> Shelter.сухо(мир, клетка) && видно.test(клетка);
         }
      }

      class_2338 вплотную = Spots.near(who.method_37908(), this.columns(who), где, 1, 2, 2, 1, who.method_24515(), (double)who.method_17682(), видно);
      return вплотную == null && зверь != null ? Spots.near(who.method_37908(), this.columns(who), где, 3, 4, 2, 3, who.method_24515(), (double)who.method_17682(), видно) : вплотную;
   }

   private boolean сталУгрозой(BoryaEntity who) {
      if (this.sight != null && this.sight.animal() != null && Threat.угроза(this.sight.animal())) {
         who.bubble().оборвать(this.хозяин);
         if (this.phase == Phase.LOOK_AT && this.удивился) {
            who.eyes().погасить(this.взгляд);
         }

         who.присесть(false);
         String кто = this.зовут(this.sight.animal());
         who.diary().write(who.method_37908().method_8510(), "бросил разговор", "", "", 1, this.name(), кто + " злится на нас", кто);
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
            this.реплика = Lines.про(this.sight.animal(), who.met(), who.method_59922());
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
      class_1297 зверь = this.sight.animal();
      return зверь != null && this.слышат(who) && Lines.знаем(зверь) && who.said().можно(Lines.имя(зверь), who.method_37908().method_8510());
   }

   private void сказатьПро(BoryaEntity who, class_1297 зверь, Lines.Фраза реплика) {
      if (реплика != null && !реплика.пусто()) {
         boolean впервые = who.met().встреч(Lines.имя(зверь)) == 0;
         who.said().сказал(Lines.имя(зверь), who.method_37908().method_8510());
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
            who.diary().мелочь(who.method_37908().method_8510(), что, про, this.name());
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

   private String зовут(class_1297 зверь) {
      return (Lines.знаем(зверь) ? Lines.зовут(Lines.имя(зверь)) : зверь.method_5864().method_5897().getString()).toLowerCase(Locale.ROOT);
   }

   private void вЖурнал(BoryaEntity who, class_1297 зверь, Lines.Фраза реплика, boolean впервые) {
      boolean ручной = Lines.ручной(зверь);
      String var10000 = this.зовут(зверь);
      String кто = var10000 + (ручной ? " игрока" : "");
      String почему = this.велели ? "велели посмотреть из окна" : (впервые ? "первая встреча: " : "рядом ") + кто;
      String что = реплика.тебе() ? "сказал игроку" : (ручной ? "сказал зверю игрока" : "сказал зверю");
      Diary var9 = who.diary();
      long var10001 = who.method_37908().method_8510();
      String var10003 = реплика.текст();
      var9.write(var10001, что, "«" + var10003 + "»", "", 1, this.name(), почему, реплика.тебе() ? "" : кто);
   }

   private void слушает(BoryaEntity who) {
      if (this.sight != null) {
         class_1297 var3 = this.sight.animal();
         if (var3 instanceof Hears) {
            Hears зверь = (Hears)var3;
            зверь.mcfriend$слушать(who, who.method_37908().method_8510() + 2L);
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
      if (who.field_6012 >= this.nextGlance && this.player != null && this.visible(who, this.player)) {
         this.nextGlance = who.field_6012 + 400;
         this.phase = Phase.GLANCE;
         this.left = this.between(who, 40, 60);
      } else {
         this.decide(who);
      }
   }

   private void glancing(BoryaEntity who) {
      if (this.player != null && !this.player.method_31481()) {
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
      long сейчас = who.method_37908().method_8510();
      Ears.Звук звук = who.уши().взять(сейчас, (з) -> послышалось(who, з));
      if (звук != null && who.field_6012 >= this.неОглядыватьсяДо && !who.eyes().оглядывается() && this.phase != Phase.EYE && this.можноОтвлечься(who)) {
         who.eyes().оглянуться(звук.где(), 30);
         this.неОглядыватьсяДо = who.field_6012 + 160;
         McFriend.LOGGER.info("Боря: послышалось — {}, оглянулся", Ears.словами(звук.что()));
      }
   }

   private static boolean послышалось(BoryaEntity who, Ears.Звук з) {
      if (з.кто() != who && !(з.где().method_1022(who.method_33571()) > (double)12.0F)) {
         return з.это(class_5712.field_28165) || з.это(class_5712.field_28164) || з.это(class_5712.field_28176) || з.это(class_5712.field_28168) || з.это(class_5712.field_28735);
      } else {
         return false;
      }
   }

   private void тудаЖе(BoryaEntity who, boolean наМеня) {
      if (who.field_6012 % 5 == 0) {
         class_243 куда = !наМеня && this.player != null ? this.кудаСмотришь(who) : null;
         if (куда == null) {
            this.тыСмотришь = null;
            this.тыСмотришьТиков = 0;
         } else if (this.тыСмотришь != null && !(this.тыСмотришь.method_1022(куда) > (double)1.5F)) {
            this.тыСмотришьТиков += 5;
            if (this.тыСмотришьТиков >= 40 && who.field_6012 >= this.неТудаЖеДо && !who.eyes().оглядывается() && this.phase != Phase.EYE && this.можноОтвлечься(who)) {
               who.eyes().оглянуться(this.тыСмотришь, 40);
               this.неТудаЖеДо = who.field_6012 + 400;
               this.тыСмотришьТиков = 0;
               McFriend.LOGGER.info("Боря: ты куда-то смотришь — глянул туда же");
            }
         } else {
            this.тыСмотришь = куда;
            this.тыСмотришьТиков = 0;
         }
      }
   }

   private class_243 кудаСмотришь(BoryaEntity who) {
      class_243 глаза = this.player.method_33571();
      class_243 туда = this.player.method_5828(1.0F).method_1021((double)24.0F);
      class_239 блок = this.player.method_5745((double)24.0F, 1.0F, false);
      double доБлока = блок.method_17783() == class_240.field_1333 ? (double)576.0F : блок.method_17784().method_1025(глаза);
      class_3966 кто = class_1675.method_18075(this.player, глаза, глаза.method_1019(туда), this.player.method_5829().method_18804(туда).method_1014((double)1.0F), (e) -> e != who && e != this.player && e.method_5863(), доБлока);
      if (кто != null) {
         return кто.method_17782().method_5829().method_1005();
      } else {
         return блок.method_17783() == class_240.field_1333 ? null : блок.method_17784();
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

      this.неОтвечатьДо = who.field_6012 + неОтвечать;
      this.rest(who);
   }

   private void сказатьНаВзгляд(BoryaEntity who) {
      long сейчас = who.method_37908().method_8510();
      if (Lines.знаем(Lines.УСТАВИЛСЯ) && who.said().можно(Lines.УСТАВИЛСЯ, сейчас)) {
         Lines.Фраза фраза = Lines.про(Lines.УСТАВИЛСЯ, who, who.met(), who.method_59922());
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
      if (this.player != null && !this.player.method_7325() && Lines.знаем(Lines.МЫСЛЬ) && !who.method_6113() && !who.злится() && !who.враги().настороже() && !who.bubble().говорит()) {
         return who.field_6012 >= this.мысльНеРаньше && who.bubble().молчит() >= 3600L && (double)who.method_5739(this.player) <= (double)16.0F && Sights.видитТебя(who, this.player);
      } else {
         return false;
      }
   }

   private void думать(BoryaEntity who) {
      this.мысльНеРаньше = who.field_6012 + 3600;
      Lines.Фраза фраза = Lines.про(Lines.МЫСЛЬ, who, who.met(), who.method_59922());
      if (фраза != null && !фраза.пусто()) {
         this.неГлядеть(who);
         if (this.walking(who)) {
            who.stop();
         }

         who.присесть(false);
         this.phase = Phase.THINK;
         this.sight = null;
         class_243 кТебе = this.player.method_19538().method_1020(who.method_19538()).method_18805((double)1.0F, (double)0.0F, (double)1.0F);
         class_243 вдаль;
         if (кТебе.method_1027() < (double)0.25F) {
            float яв = who.field_6283 * ((float)Math.PI / 180F);
            вдаль = new class_243(-Math.sin((double)яв), (double)0.0F, Math.cos((double)яв));
         } else {
            double угол = Math.toRadians((double)100.0F + who.method_59922().method_43058() * (double)40.0F) * (who.method_59922().method_43056() ? (double)1.0F : (double)-1.0F);
            вдаль = кТебе.method_1029().method_1024((float)угол);
         }

         who.eyes().смотреть(who.method_33571().method_1019(вдаль.method_1021((double)24.0F)), false);
         who.bubble().сказатьСЛицом(фраза, this.хозяин, Lines.МЫСЛЬ.method_12832());
         this.началоФразы(who, фраза);
         who.said().сказал(Lines.МЫСЛЬ, who.method_37908().method_8510());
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

   private class_2960 пораНаНебо(BoryaEntity who) {
      if (this.nextSky == 0) {
         this.nextSky = who.field_6012 + this.between(who, 1200, 6000);
      }

      if (who.field_6012 < this.nextSky) {
         return null;
      } else {
         class_2960 что = видноНебо(who);
         if (что == null) {
            this.nextSky = who.field_6012 + 100;
         }

         return что;
      }
   }

   private void наНебо(BoryaEntity who, class_2960 что) {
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
      this.nextSky = who.field_6012 + this.between(who, 1200, 6000);
      this.прицел = 0;
      this.сказал = false;
      this.кусок = -1;
      long сейчас = who.method_37908().method_8510();
      this.реплика = this.слышат(who) && Lines.знаем(что) && who.said().можно(что, сейчас) ? Lines.про(что, who, who.met(), who.method_59922()) : null;
      this.хочуСказать = this.реплика != null && !this.реплика.пусто();
      class_243 туда = луна ? кЛуне(who.method_37908()) : кСолнцу(who.method_37908());
      who.eyes().смотреть(who.method_33571().method_1019(туда.method_1021((double)100.0F)), false);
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
      who.said().сказал(this.небо, who.method_37908().method_8510());
      who.met().встретил(this.небо);
      who.bubble().сказать(this.реплика, this.хозяин);
      this.началоФразы(who, this.реплика);
      Diary var10000 = who.diary();
      long var10001 = who.method_37908().method_8510();
      String var10003 = this.реплика.текст();
      var10000.write(var10001, "сказал про небо", "«" + var10003 + "»", "", 1, this.name(), Lines.ЛУНА.equals(this.небо) ? "посмотрел на луну" : "посмотрел на солнце");
      this.сказал = true;
      this.кусок = 0;
      McFriend.LOGGER.info("Боря: про {} — «{}»", this.небо.method_12832(), this.реплика.текст());
   }

   static class_243 кСолнцу(class_1937 мир) {
      double угол = (double)мир.method_8442(1.0F);
      return new class_243(-Math.sin(угол), Math.cos(угол), (double)0.0F);
   }

   static class_243 кЛуне(class_1937 мир) {
      return кСолнцу(мир).method_1021((double)-1.0F);
   }

   private static boolean небоОткрыто(class_1937 мир) {
      return мир.method_8597().comp_642() && !мир.method_8597().comp_643() && !мир.method_8419();
   }

   static boolean солнцеВидно(BoryaEntity who) {
      class_1937 мир = who.method_37908();
      if (!небоОткрыто(мир)) {
         return false;
      } else {
         class_243 туда = кСолнцу(мир);
         return туда.field_1351 >= 0.1 && Sights.небоВидно(who, туда);
      }
   }

   static boolean лунаВидна(BoryaEntity who) {
      class_1937 мир = who.method_37908();
      if (небоОткрыто(мир) && мир.method_30273() != 4) {
         class_243 туда = кЛуне(мир);
         return туда.field_1351 >= 0.1 && Sights.небоВидно(who, туда);
      } else {
         return false;
      }
   }

   static class_2960 видноНебо(BoryaEntity who) {
      if (солнцеВидно(who)) {
         return Lines.СОЛНЦЕ;
      } else {
         return лунаВидна(who) ? Lines.ЛУНА : null;
      }
   }

   private void decide(BoryaEntity who) {
      if (who.method_59922().method_43058() < Settings.get().idleStandAgainChance()) {
         this.rest(who);
      } else {
         this.roam(who);
      }
   }

   private void roam(BoryaEntity who) {
      class_243 якорь = this.якорь(who);
      if (якорь != null && !this.следит.занят()) {
         this.кПримете = null;
         if (!(who.method_59922().method_43058() < 0.4) || !this.кПриметному(who)) {
            boolean small = Появление.первыеДни(who.method_37908()) || who.шахта().сам().тренировочнаяНочь(who) || who.method_59922().method_43058() < Settings.get().idleShortWalkChance();
            class_2338 spot = this.wanderSpot(who, якорь, small ? (double)4.0F : (double)10.0F, small ? (double)10.0F : (double)28.0F);
            if (spot == null) {
               spot = this.wanderSpot(who, якорь, (double)4.0F, (double)28.0F);
            }

            if (spot != null && !who.шахта().можноТуда(who, spot)) {
               spot = null;
            }

            if (spot == null) {
               this.pause(who, "некуда пойти");
            } else {
               McFriend.LOGGER.info("Боря: брожу — к {} ({} бл)", spot.method_23854(), String.format("%.0f", Math.sqrt(spot.method_19770(who.method_19538()))));
               this.go(who, spot, Phase.WANDER);
            }
         }
      } else {
         this.rest(who);
      }
   }

   private boolean кПриметному(BoryaEntity who) {
      List<Sights.Приметное> рядом = new ArrayList();
      class_243 уДома = this.дома ? this.якорь(who) : null;

      for(Sights.Приметное п : Sights.приметное(who.method_37908(), who, 12, 3, who.method_59922())) {
         if ((п.вид() == Sights.Примета.ЦВЕТОК || п.вид() == Sights.Примета.СВЕТ || п.вид() == Sights.Примета.РУДА) && who.шахта().можноТуда(who, п.где()) && (уДома == null || !(п.где().method_19770(уДома) > this.room() * this.room())) && (!this.тыПодЗемлёй || this.player == null || !(п.где().method_19770(this.player.method_19538()) > (double)36.0F))) {
            double даль = Math.hypot((double)п.где().method_10263() + (double)0.5F - who.method_23317(), (double)п.где().method_10260() + (double)0.5F - who.method_23321());
            Integer до = (Integer)this.seen.get(п.где());
            if (!(даль < (double)3.0F) && !(даль > (double)12.0F) && (до == null || who.field_6012 >= до) && Sights.видноКлетку(who, п.где())) {
               рядом.add(п);
            }
         }
      }

      while(!рядом.isEmpty()) {
         Sights.Приметное п = (Sights.Приметное)рядом.remove(who.method_59922().method_43048(рядом.size()));
         class_2338 встать = this.стоятьУ(who, п.где());
         if (встать != null) {
            this.кПримете = п;
            this.seen.put(п.где(), who.field_6012 + 6000);
            McFriend.LOGGER.info("Боря: брожу — к приметному, {} у {}", п.вид().словами, п.где().method_23854());
            this.go(who, встать, Phase.WANDER);
            return true;
         }
      }

      return false;
   }

   private class_2338 стоятьУ(BoryaEntity who, class_2338 где) {
      class_2338 лучшая = null;
      double ближе = Double.MAX_VALUE;

      for(class_2350 сторона : class_2353.field_11062) {
         class_2338 клетка = Spots.ground(who.method_37908(), где.method_10263() + сторона.method_10148(), где.method_10260() + сторона.method_10165(), где.method_10264(), 2, 2, (double)who.method_17682());
         if (клетка != null) {
            double даль = клетка.method_19770(who.method_19538());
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
               who.eyes().оглянуться(class_243.method_24953(this.кПримете.где()), 40);
               this.кПримете = null;
            }

            this.rest(who);
            break;
         case 2:
            this.pause(who, "не дошёл до " + this.target.method_23854());
      }

   }

   private void pause(BoryaEntity who, String why) {
      ++this.fails;
      this.phase = Phase.PAUSE;
      this.left = Math.min(600, 40 << Math.min(this.fails - 1, 10));
      this.idle.reset(who, this.columns(who));
      McFriend.LOGGER.info("Боря: {} — передышка {} с", why, this.left / 20);
   }

   private void поПросьбе(BoryaEntity who, class_2960 вид) {
      if (who.вода().занят(who)) {
         McFriend.LOGGER.info("Боря: просили посмотреть на {}, а он занят водой", вид.method_12832());
      } else if (!Lines.СОЛНЦЕ.equals(вид) && !Lines.ЛУНА.equals(вид)) {
         class_1297 ближний = null;
         double ближе = (double)576.0F;

         for(class_1297 рядом : who.method_37908().method_8335(who, who.method_5829().method_1014((double)24.0F))) {
            if (вид.equals(Lines.имя(рядом))) {
               double даль = who.method_5858(рядом);
               if (даль < ближе) {
                  ближе = даль;
                  ближний = рядом;
               }
            }
         }

         if (ближний == null) {
            McFriend.LOGGER.info("Боря: просили посмотреть на «{}», а рядом таких нет", вид);
         } else {
            Sights.Thing вещь = new Sights.Thing(ближний.method_5864().method_5897().getString(), (class_2338)null, ближний);
            if (this.отсюда(who, вещь)) {
               this.inspect(who, new Visit(вещь, (class_2338)null));
               this.велели = true;
            } else {
               class_2338 где = this.гдеВстать(who, вещь.where(), вещь.animal());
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
            McFriend.LOGGER.info("Боря: просили посмотреть на {}, а он договаривает", вид.method_12832());
         } else if (видно) {
            this.наНебо(who, вид);
         } else {
            McFriend.LOGGER.info("Боря: просили посмотреть на {}, а не видно", вид.method_12832());
         }

      }
   }

   private void go(BoryaEntity who, class_2338 spot, Phase then) {
      class_2338 кровать = who.ждётНочиУ();
      if (кровать != null && spot.method_10262(кровать) > (double)256.0F) {
         this.pause(who, "жду ночи — от кровати дальше 16 блоков не иду");
      } else if ((then == Phase.WANDER || then == Phase.LOOK_GO) && !this.walking(who)) {
         this.повернуться(who, spot, then);
      } else {
         this.пойти(who, spot, then);
      }
   }

   private void повернуться(BoryaEntity who, class_2338 spot, Phase then) {
      this.phase = Phase.TURN;
      this.кудаИдти = spot;
      this.зачемИдти = then;
      this.поворотТиков = 0;
      this.огляделся = -1;
      if (!this.идётКЗверю()) {
         who.eyes().смотреть(new class_243((double)spot.method_10263() + (double)0.5F, who.method_23320(), (double)spot.method_10260() + (double)0.5F), false);
      }

   }

   private boolean идётКЗверю() {
      return this.зачемИдти == Phase.LOOK_GO && this.sight != null && this.sight.animal() != null;
   }

   private void поворачивается(BoryaEntity who) {
      if (!this.идётКЗверю() || !this.сталУгрозой(who)) {
         ++this.поворотТиков;
         if (this.огляделся < 0) {
            double dx = (double)this.кудаИдти.method_10263() + (double)0.5F - who.method_23317();
            double dz = (double)this.кудаИдти.method_10260() + (double)0.5F - who.method_23321();
            float туда = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
            boolean повернулся = Math.abs(class_3532.method_15393(туда - who.field_6283)) <= 15.0F;
            if (повернулся || this.поворотТиков >= 40) {
               this.огляделся = 10;
               if (!this.идётКЗверю()) {
                  who.eyes().глянуть(new class_243((double)this.кудаИдти.method_10263() + (double)0.5F, (double)this.кудаИдти.method_10264() + 0.1, (double)this.кудаИдти.method_10260() + (double)0.5F));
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

   private void пойти(BoryaEntity who, class_2338 spot, Phase then) {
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
         if (!who.hurrying() && who.method_5624()) {
            McFriend.LOGGER.info("Боря: шагом до {} не дойти, а бегом незачем — бросаю", this.target.method_23854());
            return this.quit(who);
         } else if (++this.walked <= limit) {
            return Walk.GOING;
         } else {
            McFriend.LOGGER.info("Боря: шёл {} с и не дошёл до {} — бросаю", limit / 20, this.target.method_23854());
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

   private boolean reached(BoryaEntity who, class_2338 spot) {
      double dx = who.method_23317() - ((double)spot.method_10263() + (double)0.5F);
      double dz = who.method_23321() - ((double)spot.method_10260() + (double)0.5F);
      return dx * dx + dz * dz <= (double)6.25F && Math.abs(who.method_23318() - (double)spot.method_10264()) <= (double)2.0F;
   }

   private void notice(BoryaEntity who) {
      if (who.field_6012 >= this.nextCheck) {
         this.nextCheck = who.field_6012 + 20;
         this.player = this.дома ? null : this.player(who);
         this.company = this.дома || this.player != null && !who.шахта().нельзяЗаТобой();
         if (!this.дома && who.уДома()) {
            this.company = false;
         }

         this.тыПодЗемлёй = this.player != null && Теснота.подЗемлёй(who.method_37908(), this.player.method_24515());
      }
   }

   private int between(BoryaEntity who, int least, int most) {
      return least + who.method_59922().method_43048(most - least + 1);
   }

   private class_2338 wanderSpot(BoryaEntity who, class_243 якорь, double least, double most) {
      class_2338 кровать = who.ждётНочиУ();
      if (кровать == null) {
         if (who.погода().вУкрытии()) {
            class_2338 место = who.укрытие().спрятался();
            class_243 вокруг = место == null ? who.method_19538() : class_243.method_24955(место);

            for(int попытка = 0; попытка < 6; ++попытка) {
               class_2338 spot = Spots.wander(who.method_37908(), this.columns(who), who, вокруг, (double)1.0F, (double)4.0F, (double)4.0F, 16, 6);
               if (spot != null) {
                  class_1937 var13 = who.method_37908();
                  if (var13 instanceof class_3218) {
                     class_3218 мир = (class_3218)var13;
                     if (Shelter.сухо(мир, spot)) {
                        return spot;
                     }
                  }
               }
            }

            return null;
         } else {
            if (who.погода().вСухомУДождя()) {
               class_1937 попытка = who.method_37908();
               if (попытка instanceof class_3218) {
                  class_3218 мир = (class_3218)попытка;

                  for(int попытка = 0; попытка < 6; ++попытка) {
                     class_2338 spot = Spots.wander(who.method_37908(), this.columns(who), who, якорь, least, most, this.room(), 16, 6);
                     if (spot != null && Shelter.сухо(мир, spot)) {
                        return spot;
                     }
                  }

                  return null;
               }
            }

            return Spots.wander(who.method_37908(), this.columns(who), who, якорь, least, most, this.room(), 16, 6);
         }
      } else {
         boolean сухо = who.погода().вУкрытии() || who.погода().вСухомУДождя();
         int попытка = 0;

         class_2338 spot;
         while(true) {
            if (попытка >= 6) {
               return null;
            }

            spot = Spots.wander(who.method_37908(), this.columns(who), who, class_243.method_24955(кровать), (double)1.0F, Math.min(most, (double)16.0F), (double)16.0F, 16, 6);
            if (spot != null) {
               if (!сухо) {
                  break;
               }

               class_1937 var12 = who.method_37908();
               if (!(var12 instanceof class_3218)) {
                  break;
               }

               class_3218 мир = (class_3218)var12;
               if (Shelter.сухо(мир, spot)) {
                  break;
               }
            }

            ++попытка;
         }

         return spot;
      }
   }

   private Visit зверьРядом(BoryaEntity who, class_243 якорь) {
      long сейчас = who.method_37908().method_8510();
      Sights.Thing лучший = null;
      int важность = Integer.MIN_VALUE;
      double ближе = Double.MAX_VALUE;

      for(Sights.Thing вещь : this.things(who)) {
         class_1297 зверь = вещь.animal();
         if (зверь != null && Lines.знаем(зверь) && !ПодЗемлёй.первуюОставить(who, зверь) && who.said().можно(Lines.имя(зверь), сейчас) && !(вещь.where().method_19770(якорь) > this.room() * this.room())) {
            int его = Lines.приоритет(зверь);
            double даль = who.method_5858(зверь);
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
         return new Visit(лучший, (class_2338)null);
      } else {
         class_2338 где = this.гдеВстать(who, лучший.where(), лучший.animal());
         return где == null ? null : new Visit(лучший, где);
      }
   }

   private Visit visit(BoryaEntity who, class_243 якорь) {
      this.seen.values().removeIf((until) -> until <= who.field_6012);
      List<Sights.Thing> found = this.things(who);
      found.removeIf((thingx) -> this.seen.containsKey(thingx.key()) || thingx.where().method_19770(якорь) > this.room() * this.room() || ПодЗемлёй.первуюОставить(who, thingx.animal()));
      this.columns(who);

      for(int tries = 0; tries < 4 && !found.isEmpty(); ++tries) {
         Sights.Thing thing = (Sights.Thing)found.remove(who.method_59922().method_43048(found.size()));
         if (this.отсюда(who, thing)) {
            return new Visit(thing, (class_2338)null);
         }

         class_2338 spot = this.гдеВстать(who, thing.where(), thing.animal());
         if (spot != null) {
            return new Visit(thing, spot);
         }
      }

      return null;
   }

   class_1657 player(BoryaEntity who) {
      return who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), (double)64.0F, (entity) -> class_1301.field_6155.test(entity) && entity.method_5805());
   }

   boolean visible(BoryaEntity who, class_1297 what) {
      return Sights.видно(who, what);
   }

   boolean throughGlass(BoryaEntity who, class_1297 what) {
      return Sights.видно(who, what) && !who.method_6057(what);
   }

   boolean visibleFrom(BoryaEntity who, class_2338 where, class_1297 what) {
      return Sights.видноОттуда(who, where, what);
   }

   Spots.Columns columns(BoryaEntity who) {
      return Spots.of(who.method_37908());
   }

   List<Sights.Thing> things(BoryaEntity who) {
      return Sights.around(who.method_37908(), who, 12, 4);
   }

   void walkTo(BoryaEntity who, class_2338 spot) {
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

   static record Visit(Sights.Thing thing, class_2338 spot) {
   }
}
