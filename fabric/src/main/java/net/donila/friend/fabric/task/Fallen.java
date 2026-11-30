package net.donila.friend.fabric.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_243;
import net.minecraft.class_4050;

public final class Fallen implements Task {
   static final int RANK = 100;

   public String name() {
      return "без сознания";
   }

   public int rank() {
      return 100;
   }

   public String doing() {
      return "лежит, здоровье кончилось";
   }

   public boolean claims(BoryaEntity who) {
      return who.погиб();
   }

   public void begin(BoryaEntity who) {
      who.stop();
      who.bubble().спит(true);
      who.eyes().отпустить();
      who.method_18380(class_4050.field_18078);
   }

   public void tick(BoryaEntity who) {
      if (!who.method_41328(class_4050.field_18078)) {
         who.method_18380(class_4050.field_18078);
      }

      class_243 v = who.method_18798();
      who.method_18800((double)0.0F, v.field_1351, (double)0.0F);
      who.method_5646();
      who.method_5855(who.method_5748());
   }

   public void end(BoryaEntity who) {
      if (!who.погиб()) {
         who.method_18380(class_4050.field_18076);
         who.bubble().спит(false);
      }
   }

   public boolean done(BoryaEntity who) {
      return !who.погиб();
   }
}
