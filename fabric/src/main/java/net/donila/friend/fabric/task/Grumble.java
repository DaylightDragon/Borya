package net.donila.friend.fabric.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2338;

public final class Grumble implements Task {
   static final int RANK = 1;
   private class_1657 кто;
   private boolean догоняет;
   private class_2338 куда;
   private int послалВ;

   public String name() {
      return "ворчит на тебя";
   }

   public int rank() {
      return 1;
   }

   public boolean claims(BoryaEntity who) {
      return (who.ворчитНа() != null || who.сдачиЖдут()) && !who.method_6113();
   }

   public void begin(BoryaEntity who) {
      this.кто = who.ворчитНа();
      who.stop();
   }

   public void tick(BoryaEntity who) {
      class_1657 ты = who.ворчитНа() != null ? who.ворчитНа() : who.сдачиКому();
      if (ты != null) {
         this.кто = ты;
         Gaze.глазами(who, (class_1297)ты);
      }

      if (who.сдачиДогоняет() && ты != null && !who.шахта().нельзяЗаТобой()) {
         class_2338 где = ты.method_24515();
         if (!this.догоняет || who.field_6012 - this.послалВ >= 10 && где.method_10262(this.куда) > (double)2.25F) {
            who.hurry(true);
            who.sendTo(где);
            this.догоняет = true;
            this.куда = где;
            this.послалВ = who.field_6012;
         }
      } else if (this.догоняет) {
         this.стоп(who);
      }

   }

   private void стоп(BoryaEntity who) {
      who.hurry(false);
      who.stop();
      this.догоняет = false;
      this.куда = null;
   }

   public void end(BoryaEntity who) {
      if (this.догоняет) {
         this.стоп(who);
      }

      Gaze.отпустить(who, this.кто);
      this.кто = null;
   }

   public boolean done(BoryaEntity who) {
      return who.ворчитНа() == null && !who.сдачиЖдут();
   }
}
