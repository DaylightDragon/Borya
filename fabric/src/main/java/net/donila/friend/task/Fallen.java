package net.donila.friend.task;

import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;


import net.donila.friend.entity.BoryaEntity;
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
      who.setPose(Pose.SLEEPING);
   }

   public void tick(BoryaEntity who) {
      if (!who.hasPose(Pose.SLEEPING)) {
         who.setPose(Pose.SLEEPING);
      }

      Vec3 v = who.getDeltaMovement();
      who.setDeltaMovement((double)0.0F, v.y, (double)0.0F);
      who.clearFire();
      who.setAirSupply(who.getMaxAirSupply());
   }

   public void end(BoryaEntity who) {
      if (!who.погиб()) {
         who.setPose(Pose.STANDING);
         who.bubble().спит(false);
      }
   }

   public boolean done(BoryaEntity who) {
      return !who.погиб();
   }
}
