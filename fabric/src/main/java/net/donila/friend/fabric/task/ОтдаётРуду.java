package net.donila.friend.fabric.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1657;
import net.minecraft.class_2338;

public final class ОтдаётРуду implements Task {
   static final int RANK = 11;
   static final double БЛИЖЕ = (double)2.5F;
   static final int ДОЛЬШЕ = 300;
   private class_1657 ты;
   private int с;
   private final Посылка посылка = new Посылка();
   private int trip = -1;
   private boolean кончил;

   public String name() {
      return "отдаёт твою руду";
   }

   public String doing() {
      return "несёт тебе руду";
   }

   public int rank() {
      return 11;
   }

   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         return who.подЗемлёй().пораОтдать(who) && ПодЗемлёй.свободен(who);
      }
   }

   public void begin(BoryaEntity who) {
      this.ты = ПодЗемлёй.тыДляРуды(who);
      this.с = who.field_6012;
      this.посылка.сброс();
      this.trip = -1;
      this.кончил = this.ты == null;
   }

   public void tick(BoryaEntity who) {
      if (!this.кончил && this.ты != null) {
         if ((double)who.method_5739(this.ты) <= (double)2.5F) {
            who.stop();
            Gaze.at(who, this.ты.method_33571());
            who.подЗемлёй().отдать(who, this.ты);
            this.кончил = true;
         } else {
            if (this.посылка.пора(who, this.ты.method_19538(), (double)2.0F)) {
               class_2338 к = Spots.near(who.method_37908(), Spots.of(who.method_37908()), this.ты.method_24515(), 1, 2, 2, 2, who.method_24515(), (double)who.method_17682());
               this.посылка.кТебе(who, к != null ? к : this.ты.method_24515(), this.ты.method_19538(), (double)2.0F);
               this.trip = who.trip();
            }

         }
      }
   }

   public boolean done(BoryaEntity who) {
      return this.кончил || this.ты == null || !this.ты.method_5805() || who.field_6012 - this.с > 300;
   }

   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      Gaze.отпустить(who, this.ты != null ? this.ты.method_33571() : null);
      this.ты = null;
      this.trip = -1;
   }
}
