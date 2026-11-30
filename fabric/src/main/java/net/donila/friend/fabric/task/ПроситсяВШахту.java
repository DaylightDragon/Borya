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

public final class ПроситсяВШахту implements Task {
   static final int RANK = 10;
   static final double ПОДОШЁЛ = (double)4.0F;
   static final double ПОДОЙТИ = (double)5.0F;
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
   private int заСпинуВ = -1073741824;

   public String name() {
      return "просится с тобой в шахту";
   }

   public int rank() {
      return 10;
   }

   public String doing() {
      return this.делает;
   }

   public boolean claims(BoryaEntity who) {
      return who.method_37908() instanceof class_3218 && who.шахта().просится() && !who.method_6113() && !who.вОбмороке() && !who.погиб();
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
      this.заСпинуВ = -1073741824;
      this.делает = who.шахта().ждётОтвета() ? "ждёт ответа" : "идёт к тебе";
      McFriend.LOGGER.info("Боря: ты в шахте без кнопки — {}", who.шахта().ждётОтвета() ? "жду ответа: «Пошли» или «Нет»" : "иду к тебе, попрошусь с тобой");
   }

   public void tick(BoryaEntity who) {
      if (this.ты == null || !this.ты.method_5805() || this.ты.method_37908() != who.method_37908()) {
         this.ты = ближний(who);
      }

      if (this.ты == null) {
         who.шахта().неОтветил(who, "тебя нет");
      } else {
         double до = (double)who.method_5739(this.ты);
         if (who.шахта().ждётОтвета()) {
            this.делает = "ждёт ответа";
            if (до > (double)24.0F) {
               who.шахта().неОтветил(who, "не ответил и ушёл дальше 24 блоков");
            } else if (who.шахта().ждётДолго(who.method_37908().method_8510())) {
               who.шахта().промолчал(who);
            } else {
               Gaze.at(who, this.ты.method_33571());
               this.стоять(who);
            }
         } else if (до > (double)40.0F) {
            who.шахта().неОтветил(who, "ты ушёл, пока я шёл к тебе");
         } else {
            if (до < this.ближе - (double)1.0F) {
               this.ближе = до;
               this.ближеВ = who.field_6012;
            }

            boolean недойти = who.field_6012 - this.ближеВ > 200;
            if (!(до <= (double)4.0F) && !недойти && this.сказатьДо < 0) {
               if (who.field_6012 - this.заСпинуВ >= 20) {
                  this.заСпинуВ = who.field_6012;
                  if (Teleport.заСпину(who, this.ты, (double)4.0F)) {
                     this.стоять(who);
                     this.ближе = (double)who.method_5739(this.ты);
                     this.ближеВ = who.field_6012;
                     return;
                  }
               }

               this.делает = "идёт к тебе";
               this.идти(who);
            } else {
               this.стоять(who);
               Gaze.глазами(who, (class_1297)this.ты);
               this.делает = "просится";
               if (this.сказатьДо < 0) {
                  this.сказатьДо = who.field_6012 + 40;
               }

               boolean сказал = Remark.сказать(who, Lines.ШАХТА_ПРОСИТСЯ, this);
               if (сказал || who.field_6012 >= this.сказатьДо) {
                  who.шахта().попросился();
                  McFriend.LOGGER.info("Боря: {} — прошусь с тобой в шахту{}, жду ответа колесом", недойти && до > (double)4.0F ? "не дойти до тебя, прошу отсюда" : "подошёл", сказал ? "" : " (фразу сказать не вышло)");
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
      return !who.шахта().просится();
   }

   public void end(BoryaEntity who) {
      this.стоять(who);
      Gaze.отпустить(who, this.ты);
      Task кто = who.tasks().вытесняет();
      if (who.шахта().просится() && (кто instanceof Foe || кто instanceof Fight || кто instanceof Fear || кто instanceof Boom || кто instanceof Faint || кто instanceof Fallen || кто instanceof Тушится || кто instanceof Ashore || кто instanceof Замурован)) {
         who.шахта().проситьСнова();
         McFriend.LOGGER.info("Боря: просился с тобой — перебили ({}), потом попрошусь снова", кто.name());
      }

      this.ты = null;
   }
}
