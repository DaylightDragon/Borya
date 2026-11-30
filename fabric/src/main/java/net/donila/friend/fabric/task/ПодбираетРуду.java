package net.donila.friend.fabric.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1542;

public final class ПодбираетРуду implements Task {
   static final int RANK = 11;
   static final int ДОЛЬШЕ = 300;
   private class_1542 что;
   private int с;
   private final Посылка посылка = new Посылка();

   public String name() {
      return "подбирает твою руду";
   }

   public String doing() {
      return "идёт за рудой";
   }

   public int rank() {
      return 11;
   }

   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return this.что != null && this.что.method_5805();
      } else {
         return who.подЗемлёй().обронил() != null && ПодЗемлёй.свободен(who);
      }
   }

   public void begin(BoryaEntity who) {
      this.что = who.подЗемлёй().обронил();
      this.с = who.field_6012;
      this.посылка.сброс();
      if (this.что != null) {
         class_1542 вещь = this.что;
         who.хочу("твоя руда", (лежит) -> лежит == вещь, who.method_37908().method_8510() + 300L + 40L);
         McFriend.LOGGER.info("Боря: под землёй — ты обронил руду ({}), подберу: {}", вещь.method_6983().method_7964().getString(), вещь.method_24515().method_23854());
      }
   }

   public void tick(BoryaEntity who) {
      if (this.что != null && this.что.method_5805()) {
         Gaze.глазами(who, (class_1297)this.что);
         if (Pickup.достаёт(who, this.что)) {
            who.stop();
         } else {
            this.посылка.к(who, this.что.method_24515(), this.что.method_19538(), (double)1.5F);
         }
      }
   }

   public boolean done(BoryaEntity who) {
      return this.что == null || !this.что.method_5805() || who.field_6012 - this.с > 300;
   }

   public void end(BoryaEntity who) {
      who.stop();
      who.неХочу("твоя руда");
      if (this.что != null) {
         Gaze.отпустить(who, this.что);
         if (this.что.method_5805() && who.field_6012 - this.с > 300) {
            who.подЗемлёй().недостал(this.что);
            McFriend.LOGGER.info("Боря: под землёй — твою руду не достать, оставляю: {}", this.что.method_24515().method_23854());
         }
      }

      this.что = null;
   }
}
