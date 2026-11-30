package net.donila.friend.fabric.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_3532;

public final class ДержитРыбу implements Task {
   static final int RANK = 11;
   static final int СМОТРЕТЬ = 60;
   static final int ГЛЯДЕТЬ = 40;
   static final int ДОВЕРНУТЬСЯ = 12;
   static final int ДОЛЬШЕ = 200;
   static final int ТЫ_КАЖДЫЕ = 10;
   static final int НЕ_ВОЗВРАЩАТЬСЯ = 40;
   static final float ПРИЩУР_СЕКУНД = 12.0F;
   private static final float ВЫПАДЕТ = 0.085F;
   private Шаг шаг;
   private class_1542 рыба;
   private class_1657 ты;
   private class_243 рука;
   private class_243 тыБыл;
   private int с;
   private final Посылка посылка;
   private int взялВ;
   private int смотритС;
   private int глядитС;
   private int неИдтиДо;
   private boolean кончил;

   public ДержитРыбу() {
      this.шаг = Шаг.СМОТРИТ;
      this.посылка = new Посылка();
   }

   public String name() {
      return "рыба";
   }

   public int rank() {
      return 11;
   }

   public String doing() {
      String var10000;
      switch (this.шаг.ordinal()) {
         case 0 -> var10000 = "идёт к рыбе";
         case 1 -> var10000 = "смотрит на рыбу";
         case 2 -> var10000 = "держит рыбу, глядит на тебя";
         case 3 -> var10000 = "«я в деле»";
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   public boolean claims(BoryaEntity who) {
      long сейчас = who.method_37908().method_8510();
      if (who.рыба().естьПодарок(сейчас)) {
         return Цветы.свободен(who) && !who.bubble().говорит();
      } else {
         return who.field_6012 >= this.неИдтиДо && who.рыба().ждёт(сейчас) && Follow.стоитСТобой(who) && лежит(who) != null;
      }
   }

   private static class_1542 лежит(BoryaEntity who) {
      class_1542 e = who.брошеноМне(Рыба::рыба);
      return e != null && Рыба.рыба(e.method_6983()) && !who.цветокМусор(e) && Pickup.лежит(e) && !Pickup.достаёт(who, e) && (double)e.method_5739(who) <= (double)8.0F ? e : null;
   }

   public void begin(BoryaEntity who) {
      this.с = who.field_6012;
      this.кончил = false;
      this.ты = null;
      this.рука = null;
      this.тыБыл = null;
      if (who.рыба().естьПодарок(who.method_37908().method_8510())) {
         this.смотреть(who);
      } else {
         this.шаг = Шаг.ИДЁТ;
         this.рыба = лежит(who);
         this.посылка.сброс();
      }
   }

   public void tick(BoryaEntity who) {
      switch (this.шаг.ordinal()) {
         case 0:
            this.идёт(who);
            break;
         case 1:
            this.смотрит(who);
            break;
         case 2:
            this.глядит(who);
            break;
         case 3:
            if (this.ты != null) {
               Gaze.глазами(who, (class_1297)this.ты);
            }
      }

   }

   private void идёт(BoryaEntity who) {
      if (who.рыба().естьПодарок(who.method_37908().method_8510())) {
         this.смотреть(who);
      } else if (this.рыба != null && this.рыба.method_5805()) {
         if (this.тыПошёл(who)) {
            this.неИдтиДо = who.field_6012 + 40;
            this.кончил = true;
         } else {
            Gaze.глазами(who, (class_1297)this.рыба);
            if (Pickup.достаёт(who, this.рыба)) {
               who.stop();
            } else {
               this.посылка.к(who, this.рыба.method_24515(), this.рыба.method_19538(), (double)1.5F);
            }
         }
      }
   }

   private boolean тыПошёл(BoryaEntity who) {
      class_1297 var3 = this.рыба.method_24921();
      if (var3 instanceof class_1657 бросил) {
         if ((who.field_6012 - this.с) % 10 == 0) {
            class_243 где = бросил.method_19538();
            boolean пошёл = this.тыБыл != null && где.method_1022(this.тыБыл) > (double)0.5F;
            this.тыБыл = где;
            return пошёл;
         }
      }

      return false;
   }

   private void смотреть(BoryaEntity who) {
      who.stop();
      Рыба.Подарок подарок = who.рыба().подарок();
      this.шаг = Шаг.СМОТРИТ;
      this.ты = подарок.от();
      this.взялВ = who.field_6012;
      this.смотритС = -1;
      who.method_5673(class_1304.field_6171, подарок.что().method_46651(1));
      who.method_5946(class_1304.field_6171, 0.0F);
      who.рыба().забыть();
      this.рука = гдеРука(who);
      who.eyes().смотреть(this.рука, false);
      who.eyes().выходка(3, 12.0F);
      McFriend.LOGGER.info("Боря: держу рыбу, смотрю на неё");
   }

   private static class_243 гдеРука(BoryaEntity who) {
      float угол = who.field_6283 * ((float)Math.PI / 180F);
      double вперёд = 0.55;
      double влево = 0.3;
      return new class_243(who.method_23317() - (double)class_3532.method_15374(угол) * вперёд + (double)class_3532.method_15362(угол) * влево, who.method_23318() + (double)who.method_17682() * 0.58, who.method_23321() + (double)class_3532.method_15362(угол) * вперёд + (double)class_3532.method_15374(угол) * влево);
   }

   private void смотрит(BoryaEntity who) {
      if (this.смотритС < 0) {
         if (!who.eyes().наЦели() && who.field_6012 - this.взялВ < 12) {
            return;
         }

         this.смотритС = who.field_6012;
      }

      if (who.field_6012 - this.смотритС >= 60) {
         Gaze.отпустить(who, this.рука);
         if (this.ты != null && this.ты.method_5805() && this.ты.method_37908() == who.method_37908()) {
            this.шаг = Шаг.ГЛЯДИТ;
            this.глядитС = who.field_6012;
            who.eyes().смотреть(this.ты);
         } else {
            this.сказать(who);
         }
      }
   }

   private void глядит(BoryaEntity who) {
      Gaze.глазами(who, (class_1297)this.ты);
      if (who.field_6012 - this.глядитС >= 40) {
         this.сказать(who);
      }

   }

   private void сказать(BoryaEntity who) {
      if (!Remark.сказать(who, Lines.РЫБА_В_ДЕЛЕ, this)) {
         McFriend.LOGGER.info("Боря: рыба, «я в деле» сказать не вышло");
         this.кончил = true;
      } else {
         McFriend.LOGGER.info("Боря: рыба — «я в деле»");
         this.шаг = Шаг.ГОВОРИТ;
      }
   }

   public boolean done(BoryaEntity who) {
      if (this.кончил) {
         return true;
      } else {
         boolean var10000;
         switch (this.шаг.ordinal()) {
            case 0:
               var10000 = !who.рыба().естьПодарок(who.method_37908().method_8510()) && (this.рыба == null || !this.рыба.method_5805() || who.field_6012 - this.с > 200 || (double)this.рыба.method_5739(who) > (double)12.0F);
               break;
            case 1:
            case 2:
               var10000 = false;
               break;
            case 3:
               var10000 = !who.bubble().моя(this);
               break;
            default:
               throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      }
   }

   public void end(BoryaEntity who) {
      if (this.шаг == Шаг.ИДЁТ) {
         who.stop();
         Gaze.отпустить(who, this.рыба);
      }

      who.рыба().забыть();
      if (this.шаг != Шаг.ИДЁТ) {
         who.eyes().погасить(3);
      }

      убратьИзРуки(who);
      Gaze.отпустить(who, this.рука);
      Gaze.отпустить(who, this.ты);
      this.рыба = null;
      this.ты = null;
      this.рука = null;
   }

   public static void убратьИзРуки(BoryaEntity who) {
      class_1799 в = who.method_6079();
      if (!в.method_7960() && Рыба.рыба(в)) {
         who.method_5673(class_1304.field_6171, class_1799.field_8037);
         who.method_5946(class_1304.field_6171, 0.085F);
      }

   }

   private static enum Шаг {
      ИДЁТ,
      СМОТРИТ,
      ГЛЯДИТ,
      ГОВОРИТ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{ИДЁТ, СМОТРИТ, ГЛЯДИТ, ГОВОРИТ};
      }
   }
}
