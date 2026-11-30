package net.donila.friend.fabric.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Sounds;
import net.donila.friend.task.*;
import net.minecraft.class_1297;
import net.minecraft.class_1301;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_5819;

public final class Fear implements Task {
   static final int RANK = 3;
   static final double БЛИЗКО = (double)3.0F;
   static final long ИСПУГ_НЕ_ЧАЩЕ = 600L;
   static final double ОТЛЕТЕЛА = (double)6.0F;
   private class_1297 испугалсяКого;
   private long испугалсяВ = -1000L;
   static final double БЕЖАТЬ_ОТ = (double)6.0F;
   static final double БЕЖАТЬ_ДО = (double)9.0F;
   static final double ПОДАЛЬШЕ = (double)6.0F;
   static final int ПОПЫТОК = 24;
   static final int БЕЖАТЬ_ТИКОВ = 200;
   static final int СМОТРЕТЬ_ОТ = 100;
   static final int СМОТРЕТЬ_ДО = 200;
   static final double ПЯТИТЬСЯ_ДО = (double)5.0F;
   static final int ПЯТИТЬСЯ_ТИКОВ = 100;
   static final double ДАЛЕКО = (double)24.0F;
   private Phase phase;
   private class_1297 страшный;
   private int left;
   private int trip;
   private int прошло;
   static final double ЛИЦОМ_ХОД = 0.35;
   static final float ПЯТИТЬСЯ_ХОД = 0.3F;
   private static final double НАЗАД_В_ПРЫЖКЕ = 0.1;

   public Fear() {
      this.phase = Phase.DONE;
      this.trip = -1;
   }

   public String name() {
      return "страх";
   }

   public int rank() {
      return 3;
   }

   public String doing() {
      return this.phase.label;
   }

   public boolean claims(BoryaEntity who) {
      if (this.испугалсяКого != null && (!this.испугалсяКого.method_5805() || (double)this.испугалсяКого.method_5739(who) > (double)6.0F)) {
         this.испугалсяКого = null;
      }

      Task сейчас = who.tasks().current();
      if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof Afar) && !(сейчас instanceof Tell) && !(сейчас instanceof Wood) && !(сейчас instanceof HomeIdle)) {
         return false;
      } else {
         return страшный(who, (double)3.0F) != null;
      }
   }

   public void begin(BoryaEntity who) {
      this.страшный = страшный(who, (double)3.0F);
      this.trip = -1;
      if (this.страшный == null) {
         this.phase = Phase.DONE;
      } else {
         this.испугаться(who);
      }
   }

   public void tick(BoryaEntity who) {
      if (this.phase != Phase.DONE) {
         class_1297 он = this.страшный;
         if (он != null && он.method_5805() && !он.method_31481() && !((double)он.method_5739(who) > (double)24.0F) && !Threat.угроза(он)) {
            ++this.прошло;
            switch (this.phase.ordinal()) {
               case 0:
                  boolean дошёл = !this.идёт(who);
                  if (дошёл || this.прошло > 200) {
                     if (!дошёл) {
                        who.stop();
                     }

                     who.удирает(false);
                     this.смотреть(who);
                  }
                  break;
               case 1:
                  if ((double)он.method_5739(who) >= (double)5.0F || this.прошло > 100 || !шагНазад(who, он)) {
                     who.крадётся(false);
                     this.смотреть(who);
                  }
                  break;
               case 2:
                  who.eyes().смотреть(он);
                  class_1297 рядом = страшный(who, (double)3.0F);
                  if (рядом != null) {
                     this.страшный = рядом;
                     this.испугаться(who);
                     return;
                  }

                  if (--this.left <= 0) {
                     this.кончить(who);
                  }
            }

         } else {
            this.кончить(who);
         }
      }
   }

   public void end(BoryaEntity who) {
      if (this.идёт(who)) {
         who.stop();
      }

      who.hurry(false);
      who.удирает(false);
      who.безЛопаты(false);
      who.крадётся(false);
      who.eyes().отпустить();
      this.phase = Phase.DONE;
      this.страшный = null;
      this.trip = -1;
   }

   public boolean done(BoryaEntity who) {
      return this.phase == Phase.DONE;
   }

   private void испугаться(BoryaEntity who) {
      class_1297 он = this.страшный;
      class_2960 вид = Lines.имя(он);
      long сейчас = who.method_37908().method_8510();
      boolean тотЖеИспуг = он == this.испугалсяКого && сейчас - this.испугалсяВ < 600L;
      if (!тотЖеИспуг) {
         this.испугалсяКого = он;
         this.испугалсяВ = сейчас;
      }

      Lines.Фраза фраза = null;
      if (!тотЖеИспуг && !who.молчитБезТебя() && who.said().можно(вид, сейчас)) {
         фраза = Lines.про(он, who.met(), who.method_59922());
      }

      if (фраза != null && !фраза.пусто()) {
         who.said().сказал(вид, сейчас);
         who.met().встретил(вид);
         who.bubble().сказать((Lines.Фраза)фраза, (Object)this);
         who.eyes().выходка(фраза.взглядНачала(), фраза.прогон(0));
         McFriend.LOGGER.info("Боря: испугался {} — «{}»", вид, фраза.текст());
      } else if (!тотЖеИспуг) {
         Sounds.ай(who);
         who.eyes().выходка(5, 1.5F);
         McFriend.LOGGER.info("Боря: испугался {} — молча, кричал меньше минуты назад", вид);
      }

      this.прошло = 0;
      if (фраза != null && фраза.пятится()) {
         this.phase = Phase.BACK;
         who.stop();
         who.крадётся(true);
         who.eyes().смотреть(он);
      } else {
         class_2338 куда = this.куда(who, он);
         if (куда == null) {
            McFriend.LOGGER.info("Боря: бежать от {} некуда — смотрю отсюда", вид);
            this.смотреть(who);
         } else {
            this.phase = Phase.RUN;
            who.безЛопаты(true);
            who.удирает(true);
            who.eyes().отпустить();
            who.sendTo(куда);
            this.trip = who.trip();
         }
      }
   }

   private void смотреть(BoryaEntity who) {
      this.phase = Phase.WATCH;
      this.left = 100 + who.method_59922().method_43048(101);
      this.trip = -1;
      who.безЛопаты(false);
      who.удирает(false);
      if (this.страшный != null) {
         who.eyes().смотреть(this.страшный);
      }

   }

   private void кончить(BoryaEntity who) {
      if (this.идёт(who)) {
         who.stop();
      }

      who.hurry(false);
      who.удирает(false);
      who.безЛопаты(false);
      who.крадётся(false);
      who.eyes().отпустить();
      this.phase = Phase.DONE;
      this.страшный = null;
   }

   private boolean идёт(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   private class_2338 куда(BoryaEntity who, class_1297 он) {
      class_2338 рядомСТобой = this.куда(who, он, true);
      return рядомСТобой != null ? рядомСТобой : this.куда(who, он, false);
   }

   private class_2338 куда(BoryaEntity who, class_1297 он, boolean поводок) {
      class_5819 жребий = who.method_59922();
      Spots.Columns колонны = Spots.of(who.method_37908());
      class_1657 игрок = игрок(who);
      double прочьX = who.method_23317() - он.method_23317();
      double прочьZ = who.method_23321() - он.method_23321();
      double прочь = Math.hypot(прочьX, прочьZ) < 0.01 ? жребий.method_43058() * Math.PI * (double)2.0F : Math.atan2(прочьZ, прочьX);

      for(int попытка = 0; попытка < 24; ++попытка) {
         double угол = прочь + (жребий.method_43058() - (double)0.5F) * Math.PI;
         double даль = (double)6.0F + жребий.method_43058() * (double)3.0F;
         int x = class_3532.method_15357(who.method_23317() + Math.cos(угол) * даль);
         int z = class_3532.method_15357(who.method_23321() + Math.sin(угол) * даль);
         if (колонны.loaded(x, z) && (!поводок || игрок == null || !(Math.hypot((double)x + (double)0.5F - игрок.method_23317(), (double)z + (double)0.5F - игрок.method_23321()) > (double)24.0F))) {
            class_2338 клетка = Spots.ground(who.method_37908(), x, z, who.method_31478(), 3, 3, (double)who.method_17682());
            if (клетка != null && !(class_243.method_24955(клетка).method_1022(он.method_19538()) < (double)6.0F)) {
               return клетка;
            }
         }
      }

      return null;
   }

   private static class_1657 игрок(BoryaEntity who) {
      return who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), (double)64.0F, (entity) -> class_1301.field_6155.test(entity) && entity.method_5805());
   }

   static boolean шагНазад(BoryaEntity who, class_1297 он) {
      if (!шагНазад(who, он.method_23317(), он.method_23321())) {
         return false;
      } else {
         who.eyes().смотреть(он);
         return true;
      }
   }

   static boolean лицомК(BoryaEntity who, class_1297 он, class_2338 куда) {
      double кX = он.method_23317() - who.method_23317();
      double кZ = он.method_23321() - who.method_23321();
      double идтиX = (double)куда.method_10263() + (double)0.5F - who.method_23317();
      double идтиZ = (double)куда.method_10260() + (double)0.5F - who.method_23321();
      double идти = Math.hypot(идтиX, идтиZ);
      if (!(Math.hypot(кX, кZ) < 0.01) && !(идти < 0.01) && ровно(who, class_2338.method_49637(who.method_23317() + идтиX / идти * 0.8, who.method_23318(), who.method_23321() + идтиZ / идти * 0.8))) {
         float лицом = (float)(class_3532.method_15349(кZ, кX) * (double)(180F / (float)Math.PI)) - 90.0F;
         who.method_36456(лицом);
         who.method_5636(лицом);
         double sin = (double)class_3532.method_15374(лицом * ((float)Math.PI / 180F));
         double cos = (double)class_3532.method_15362(лицом * ((float)Math.PI / 180F));
         who.ходом((float)((идтиZ * cos - идтиX * sin) / идти), (float)((идтиX * cos + идтиZ * sin) / идти), 0.35);
         who.eyes().смотреть(он);
         return true;
      } else {
         return false;
      }
   }

   static void телом(BoryaEntity who, class_1297 он) {
      double кX = он.method_23317() - who.method_23317();
      double кZ = он.method_23321() - who.method_23321();
      if (!(Math.hypot(кX, кZ) < 0.01)) {
         float лицом = (float)(class_3532.method_15349(кZ, кX) * (double)(180F / (float)Math.PI)) - 90.0F;
         who.method_36456(лицом);
         who.method_5636(лицом);
      }
   }

   static boolean шагНазад(BoryaEntity who, class_243 точка) {
      if (!шагНазад(who, точка.field_1352, точка.field_1350)) {
         return false;
      } else {
         who.eyes().смотреть(точка, false);
         return true;
      }
   }

   private static boolean шагНазад(BoryaEntity who, double отX, double отZ) {
      double кX = отX - who.method_23317();
      double кZ = отZ - who.method_23321();
      double длина = Math.hypot(кX, кZ);
      if (длина < 0.01) {
         return false;
      } else {
         class_2338 сзади = class_2338.method_49637(who.method_23317() - кX / длина * 0.8, who.method_23318(), who.method_23321() - кZ / длина * 0.8);
         if (!ровно(who, сзади)) {
            return false;
         } else {
            float лицом = (float)(class_3532.method_15349(кZ, кX) * (double)(180F / (float)Math.PI)) - 90.0F;
            who.method_36456(лицом);
            who.method_5636(лицом);
            who.method_5962().method_6243(-0.3F, 0.0F);
            return true;
         }
      }
   }

   static void назадВПрыжке(BoryaEntity who, class_1297 он, class_2338 ноги) {
      double кX = он.method_23317() - who.method_23317();
      double кZ = он.method_23321() - who.method_23321();
      double длина = Math.hypot(кX, кZ);
      if (!(длина < 0.01)) {
         for(double шаг : new double[]{0.8, 1.4}) {
            if (!ровно(who, ноги, class_2338.method_49637(who.method_23317() - кX / длина * шаг, (double)ноги.method_10264(), who.method_23321() - кZ / длина * шаг))) {
               return;
            }
         }

         who.method_18800(-кX / длина * 0.1, who.method_18798().field_1351, -кZ / длина * 0.1);
      }
   }

   private static boolean ровно(BoryaEntity who, class_2338 клетка) {
      return ровно(who, who.method_24515(), клетка);
   }

   private static boolean ровно(BoryaEntity who, class_2338 ноги, class_2338 клетка) {
      class_2680 здесь = who.method_37908().method_8320(ноги);
      class_2680 там = who.method_37908().method_8320(клетка);
      if (!Terrain.wet(там) && !Terrain.climbable(там)) {
         if (!Terrain.standable(who.method_37908(), клетка, (double)who.method_17682(), там)) {
            return false;
         } else {
            return клетка.method_10264() == ноги.method_10264() && Math.abs(Terrain.footHeight(who.method_37908(), клетка, там) - Terrain.footHeight(who.method_37908(), ноги, здесь)) < 0.6;
         }
      } else {
         return false;
      }
   }

   static class_1297 страшный(BoryaEntity who, double радиус) {
      List<class_1308> рядом = who.method_37908().method_8390(class_1308.class, who.method_5829().method_1014(радиус), (ктоx) -> ктоx.method_5805() && Lines.боится((class_1297)ктоx) && !Threat.угроза(ктоx));
      class_1297 ближний = null;
      double ближе = радиус * радиус;

      for(class_1308 кто : рядом) {
         double даль = кто.method_5858(who);
         if (даль <= ближе) {
            ближе = даль;
            ближний = кто;
         }
      }

      return ближний;
   }

   private static enum Phase {
      RUN("убегает от пчелы"),
      BACK("пятится от пчелы"),
      WATCH("смотрит издалека"),
      DONE("отбоялся");

      final String label;

      private Phase(String label) {
         this.label = label;
      }

      // $FF: synthetic method
      private static Phase[] $values() {
         return new Phase[]{RUN, BACK, WATCH, DONE};
      }
   }
}
