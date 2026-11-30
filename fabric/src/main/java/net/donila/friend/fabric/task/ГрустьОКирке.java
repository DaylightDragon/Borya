package net.donila.friend.fabric.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.УчитсяКопать;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_3218;

public final class ГрустьОКирке implements Task {
   static final int RANK = 12;
   static final long НЕ_МЕНЬШЕ = 60L;
   static final long НЕ_ДОЛЬШЕ = 120L;
   private long с;
   private boolean кончил;
   private class_243 рука;

   public String name() {
      return "грустит о кирке хозяйки";
   }

   public int rank() {
      return 12;
   }

   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         class_1937 var3 = who.method_37908();
         boolean var10000;
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            if (who.кирка().грустьДо > мир.method_8510() && !who.method_5799()) {
               var10000 = true;
               return var10000;
            }
         }

         var10000 = false;
         return var10000;
      }
   }

   public void begin(BoryaEntity who) {
      this.с = who.method_37908().method_8510();
      this.кончил = false;
      who.stop();
      this.рука = УчитсяКопать.гдеРука(who);
      who.eyes().смотреть(this.рука, false);
      McFriend.LOGGER.info("Боря: кирка хозяйки сломалась — стою, грущу");
   }

   public void tick(BoryaEntity who) {
      long сейчас = who.method_37908().method_8510();
      who.stop();
      who.eyes().смотреть(this.рука, false);
      if (сейчас >= who.кирка().грустьДо && (!who.bubble().говорит() || сейчас - this.с >= 120L)) {
         this.кончил = true;
      }

   }

   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   public void end(BoryaEntity who) {
      who.кирка().грустьДо = -1L;
      if (this.рука != null) {
         Gaze.отпустить(who, this.рука);
      }

      this.рука = null;
      McFriend.LOGGER.info("Боря: погрустил о кирке хозяйки {} с", (who.method_37908().method_8510() - this.с) / 20L);
   }
}
