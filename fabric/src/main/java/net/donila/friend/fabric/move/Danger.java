package net.donila.friend.fabric.move;

import java.util.List;

import net.donila.friend.move.Hazard;
import net.minecraft.class_2338;
import net.minecraft.class_243;

public record Danger(List<class_243> где) implements Hazard {
   public static final Danger NONE = new Danger(List.of());
   public static final double РАДИУС = (double)16.0F;
   static final double ЗА_БЛОК = (double)2.0F;

   public boolean есть() {
      return !this.где.isEmpty();
   }

   private double ближе(class_2338 feet) {
      double лучше = Double.MAX_VALUE;

      for(class_243 з : this.где) {
         double д = Math.hypot((double)feet.method_10263() + (double)0.5F - з.field_1352, (double)feet.method_10260() + (double)0.5F - з.field_1350);
         if (д < лучше) {
            лучше = д;
         }
      }

      return лучше;
   }

   public double дальность(class_2338 feet) {
      return this.ближе(feet);
   }

   public int body(class_2338 feet) {
      double д = this.ближе(feet);
      return д >= (double)Integer.MAX_VALUE ? Integer.MAX_VALUE : (int)Math.floor(д);
   }

   public double toll(class_2338 feet, double walkCost) {
      if (this.где.isEmpty()) {
         return (double)0.0F;
      } else {
         double д = this.ближе(feet);
         return д >= (double)16.0F ? (double)0.0F : ((double)16.0F - д) * (double)2.0F * walkCost;
      }
   }
}
