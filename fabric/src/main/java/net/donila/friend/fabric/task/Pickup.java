package net.donila.friend.fabric.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_2338;

public final class Pickup implements Task {
   static final int RANK = 3;
   static final double ДАЛЬ = (double)8.0F;
   static final int ДОЛЬШЕ = 200;
   static final int ПЕРЕПОСЛАТЬ = 20;
   private class_1542 что;
   private int с;
   private int послалВ;
   private boolean дотянулся;
   private class_2338 куда;

   public String name() {
      return "поднимает, что ты бросил";
   }

   public int rank() {
      return 3;
   }

   public boolean claims(BoryaEntity who) {
      class_1542 e = who.брошеноМне();
      return e != null && лежит(e) && !достаёт(who, e) && (double)e.method_5739(who) <= (double)8.0F && !who.method_6113() && !who.цветокМусор(e);
   }

   public void begin(BoryaEntity who) {
      this.что = who.брошеноМне();
      this.с = who.field_6012;
      this.послалВ = -1073741824;
      this.дотянулся = false;
      this.куда = null;
   }

   public void tick(BoryaEntity who) {
      if (this.что != null && this.что.method_5805()) {
         Gaze.глазами(who, (class_1297)this.что);
         if (достаёт(who, this.что)) {
            if (!this.дотянулся) {
               this.дотянулся = true;
               McFriend.LOGGER.info("Боря: дотянулся до {} — жду, когда можно поднять", this.что.method_6983().method_7964().getString());
            }

            who.stop();
         } else {
            if (who.field_6012 - this.послалВ >= 20 && (who.цельХода() == null || this.куда == null || this.что.method_24515().method_10262(this.куда) > (double)2.25F)) {
               this.куда = this.что.method_24515();
               boolean пошёл = who.sendTo(this.куда);
               this.послалВ = who.field_6012;
               McFriend.LOGGER.info("Боря: иду за {}, до неё {} бл{}", new Object[]{this.что.method_6983().method_7964().getString(), String.format(Locale.ROOT, "%.1f", this.что.method_5739(who)), пошёл ? "" : " — ноги не пошли"});
            }

         }
      }
   }

   public void end(BoryaEntity who) {
      who.stop();
      Gaze.отпустить(who, this.что);
      if (this.что != null && this.что.method_5805() && who.field_6012 - this.с > 200) {
         McFriend.LOGGER.info("Боря: за {} не дошёл за 10 с (до неё {} бл{}), бросаю", new Object[]{this.что.method_6983().method_7964().getString(), String.format(Locale.ROOT, "%.1f", this.что.method_5739(who)), this.дотянулся ? ", дотягивался" : ""});
         who.броски().недойти(this.что);
      }

      this.что = null;
   }

   public boolean done(BoryaEntity who) {
      return this.что == null || !this.что.method_5805() || who.field_6012 - this.с > 200 || (double)this.что.method_5739(who) > (double)12.0F;
   }

   public String doing() {
      return "идёт за вещью";
   }

   static boolean лежит(class_1542 e) {
      return e.method_24828() || e.method_18798().method_1027() < 0.01;
   }

   static boolean достаёт(BoryaEntity who, class_1542 e) {
      double рука = Settings.get().pickupReach();
      return who.method_5829().method_1009(рука, (double)0.5F, рука).method_994(e.method_5829());
   }
}
