package net.donila.friend.fabric.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1297;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class ПроситсяДнём implements Task {
   static final int RANK = 11;
   static final double ПОДОШЁЛ = (double)4.0F;
   static final double УШЁЛ = (double)24.0F;
   static final double НЕ_ДОГНАТЬ = (double)40.0F;
   static final int НЕ_ДОЙТИ = 200;
   static final int СКАЗАТЬ_ПРОБУЕТ = 40;
   private class_1657 ты;
   private int trip = -1;
   private class_2338 куда;
   private int послалВ;
   private double ближе;
   private int ближеВ;
   private int сказатьДо = -1;
   private String делает = "";

   public String name() {
      return "просится в шахту";
   }

   public int rank() {
      return 11;
   }

   public String doing() {
      return this.делает;
   }

   public boolean claims(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 && !who.method_6113() && !who.вОбмороке() && !who.погиб()) {
         СамПросится сам = who.шахта().сам();
         return сам.проситсяВШахту() || сам.пораВШахту(who);
      } else {
         return false;
      }
   }

   private static class_1657 ближний(BoryaEntity who) {
      return who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), (double)-1.0F, (кто) -> class_1301.field_6155.test(кто) && кто.method_5805());
   }

   public void begin(BoryaEntity who) {
      this.ты = ближний(who);
      this.trip = -1;
      this.куда = null;
      this.послалВ = 0;
      this.ближе = Double.MAX_VALUE;
      this.ближеВ = who.field_6012;
      this.сказатьДо = -1;
      this.делает = "идёт к тебе";
      who.шахта().сам().начал();
      McFriend.LOGGER.info("Боря: день, мы наверху, я без дела — иду к тебе проситься в шахту");
   }

   public void tick(BoryaEntity who) {
      СамПросится сам = who.шахта().сам();
      if (this.ты == null || !this.ты.method_5805() || this.ты.method_37908() != who.method_37908()) {
         this.ты = ближний(who);
      }

      if (this.ты == null) {
         сам.неОтветил(who, "тебя нет");
      } else {
         double до = (double)who.method_5739(this.ты);
         if (сам.ждётОтветаВШахту()) {
            this.делает = "ждёт ответа";
            if (до > (double)24.0F) {
               сам.неОтветил(who, "не ответил и ушёл дальше 24 блоков");
            } else if (сам.ждётДолго(who.method_37908().method_8510())) {
               сам.промолчал(who);
            } else {
               Gaze.at(who, this.ты.method_33571());
               this.стоять(who);
            }
         } else if (до > (double)40.0F) {
            сам.неОтветил(who, "ты ушёл, пока я шёл к тебе");
         } else {
            if (до < this.ближе - (double)1.0F) {
               this.ближе = до;
               this.ближеВ = who.field_6012;
            }

            boolean недойти = who.field_6012 - this.ближеВ > 200;
            if (!(до <= (double)4.0F) && !недойти && this.сказатьДо < 0) {
               this.делает = "идёт к тебе";
               this.идти(who);
            } else {
               this.стоять(who);
               Gaze.глазами(who, (class_1297)this.ты);
               this.делает = "просится";
               if (this.сказатьДо < 0) {
                  this.сказатьДо = who.field_6012 + 40;
               }

               boolean сказал = Remark.сказать(who, Lines.ШАХТА_ДНЁМ_ПРОСИТСЯ, this);
               if (сказал || who.field_6012 >= this.сказатьДо) {
                  сам.попросился();
                  сам.оповестить(who, this.ты, "mine");
                  McFriend.LOGGER.info("Боря: {} — прошусь в шахту{}, жду ответа колесом", недойти && до > (double)4.0F ? "не дойти до тебя, прошусь отсюда" : "подошёл", сказал ? "" : " (фразу сказать не вышло)");
               }

            }
         }
      }
   }

   private void идти(BoryaEntity who) {
      class_2338 где = this.ты.method_24515();
      boolean идёт = this.trip >= 0 && who.trip() == this.trip;
      if (!идёт || who.field_6012 - this.послалВ >= 20 && (this.куда == null || где.method_10262(this.куда) > (double)2.25F)) {
         this.trip = who.sendTo(где) ? who.trip() : -1;
         this.куда = где;
         this.послалВ = who.field_6012;
      }

   }

   private void стоять(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.trip = -1;
      this.куда = null;
   }

   public boolean done(BoryaEntity who) {
      return !who.шахта().сам().проситсяВШахту();
   }

   public void end(BoryaEntity who) {
      this.стоять(who);
      Gaze.отпустить(who, this.ты);
      if (who.шахта().сам().проситсяВШахту() && who.tasks().вытесняет() != null) {
         who.шахта().сам().проситьСнова();
         McFriend.LOGGER.info("Боря: просился в шахту — перебили ({}), потом попрошусь снова", who.tasks().вытесняет().name());
      }

      this.ты = null;
   }
}
