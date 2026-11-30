package net.donila.friend.fabric.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class ПроситКусочек implements Task {
   static final int RANK = 11;
   static final double РЯДОМ = (double)8.0F;
   static final double ПОДОЙТИ = (double)2.5F;
   static final int ПОСЛЕ = 30;
   private class_1657 ты;
   private int неЕшьС = -1;
   private boolean идёт;
   private class_2338 куда;
   private int послалВ;

   public String name() {
      return "просит кусочек";
   }

   public int rank() {
      return 11;
   }

   public String doing() {
      return this.идёт ? "подходит к тебе" : "смотрит, как ты ешь";
   }

   public boolean claims(BoryaEntity who) {
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         if (!who.method_6113() && !who.вОбмороке() && !who.погиб() && !who.злится()) {
            if (!who.голод().ждётОтвета() && who.голод().кусочекДали() == null) {
               Task сейчас = who.tasks().current();
               if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle) && !(сейчас instanceof УВхода) && !(сейчас instanceof Follow)) {
                  return false;
               }

               return Поесть.просилБыКусочек(who, Поесть.сытость(who)) && кто(who, мир) != null;
            }

            return false;
         }
      }

      return false;
   }

   private static class_1657 кто(BoryaEntity who, class_3218 мир) {
      class_1657 ты = мир.method_18460(who, (double)8.0F);
      return ты != null && !ты.method_7325() && ты.method_5805() && Поесть.тыЕшь(ты) && who.method_6057(ты) ? ты : null;
   }

   public void begin(BoryaEntity who) {
      class_3218 мир = (class_3218)who.method_37908();
      this.ты = кто(who, мир);
      this.неЕшьС = -1;
      this.идёт = false;
      this.куда = null;
      this.послалВ = 0;
      if (this.ты != null) {
         long сейчас = мир.method_8510();
         if (who.голод().можноКусочек(сейчас) && Remark.сказать(who, Lines.ЕДА_ТЫ_ЕШЬ, this)) {
            who.голод().кусочек(this.ты.method_5667(), сейчас);
         }

         McFriend.LOGGER.info("Боря: ты ешь, а я голоден и своей еды нет — подхожу, смотрю, прошу кусочек");
      }
   }

   public void tick(BoryaEntity who) {
      if (this.ты != null) {
         class_1937 var3 = who.method_37908();
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            Gaze.глазами(who, (class_1297)this.ты);
            if (Поесть.тыЕшь(this.ты)) {
               this.неЕшьС = -1;
            } else if (this.неЕшьС < 0) {
               this.неЕшьС = who.field_6012;
            }

            boolean подКрышей = who.погода().вУкрытии() && мир.method_8520(this.ты.method_24515().method_10084());
            double до = (double)who.method_5739(this.ты);
            if (до > (double)3.0F && !подКрышей) {
               class_2338 где = this.ты.method_24515();
               if (!this.идёт || who.field_6012 - this.послалВ >= 10 && где.method_10262(this.куда) > (double)2.25F) {
                  who.sendTo(где);
                  this.идёт = true;
                  this.куда = где;
                  this.послалВ = who.field_6012;
               }
            } else if (this.идёт && (до <= (double)2.5F || подКрышей)) {
               who.stop();
               this.идёт = false;
               this.куда = null;
            }

            return;
         }
      }

   }

   public boolean done(BoryaEntity who) {
      if (this.ты != null && this.ты.method_5805() && !this.ты.method_7325() && this.ты.method_37908() == who.method_37908()) {
         if (who.голод().кусочекДали() == null && !who.голод().ждётОтвета()) {
            if (!((double)who.method_5739(this.ты) > (double)16.0F) && Поесть.просилБыКусочек(who, Поесть.сытость(who))) {
               return this.неЕшьС >= 0 && who.field_6012 - this.неЕшьС > 30;
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public void end(BoryaEntity who) {
      if (this.идёт) {
         who.stop();
         this.идёт = false;
      }

      Gaze.отпустить(who, this.ты);
      this.ты = null;
      this.куда = null;
   }
}
