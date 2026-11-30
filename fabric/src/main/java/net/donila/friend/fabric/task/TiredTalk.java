package net.donila.friend.fabric.task;

import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1937;
import net.minecraft.class_2960;
import net.minecraft.class_3218;

public final class TiredTalk {
   public static final double ЗЕВАЕТ = (double)5.0F;
   static final double РЯДОМ = (double)16.0F;
   static final int УТРОМ_ЧЕРЕЗ = 100;
   static final int УТРОМ_РАЗБРОС = 100;
   private class_2960 утроВид;
   private long утроВ;

   public void утром(BoryaEntity who, class_2960 вид) {
      long сейчас = who.method_37908().method_8510();
      this.утроВид = вид;
      this.утроВ = сейчас + 100L + (long)who.method_59922().method_43048(101);
      if (Lines.НЕ_ВЫСПАЛСЯ.equals(вид)) {
         who.said().сказал(Lines.УСТАЛ, сейчас);
      }

   }

   private void утроСказать(BoryaEntity who) {
      class_2960 вид = this.утроВид;
      this.утроВид = null;
      Task дело = who.tasks().current();
      if (!who.method_6113() && !who.вОбмороке() && !(дело instanceof Boom) && !(дело instanceof Fear) && !(дело instanceof Foe) && !(дело instanceof Fight) && !(дело instanceof Fallen)) {
         Remark.сказать(who, вид, (Object)null);
      }

   }

   public void tick(BoryaEntity who) {
      if (this.утроВид != null && who.method_37908().method_8510() >= this.утроВ) {
         this.утроСказать(who);
      }

      if (who.field_6012 % 20 == 0 && !who.method_6113() && !who.вОбмороке() && !(who.meters().value("энергия") >= (double)5.0F) && !who.bubble().говорит()) {
         Task дело = who.tasks().current();
         if (!(дело instanceof Boom) && !(дело instanceof Fear) && !(дело instanceof Tell) && !(дело instanceof Ashore) && !(дело instanceof Faint) && !(дело instanceof Foe) && !(дело instanceof Fallen)) {
            double сил = who.meters().value("энергия");
            if (!who.method_5799() || !(сил <= (double)1.0F) || !this.вместо(who, Lines.В_ВОДЕ_БЕЗ_СИЛ)) {
               if (!(дело instanceof Sleep)) {
                  if (!who.switched("ходить за мной")) {
                     class_1937 var6 = who.method_37908();
                     if (var6 instanceof class_3218) {
                        class_3218 мир0 = (class_3218)var6;
                        if (Sleep.ночь(мир0) && Sleep.кудаЛечь(мир0, who) != null) {
                           return;
                        }
                     }
                  }

                  if (Tiredness.безСил(who) && who.шахта().заперта()) {
                     class_1937 var11 = who.method_37908();
                     if (var11 instanceof class_3218) {
                        class_3218 мирШ = (class_3218)var11;
                        if (мирШ.method_18460(who, (double)16.0F) != null && Sleep.кроватьВШахте(мирШ, who) == null && this.вместо(who, Lines.ШАХТА_БЕЗ_СИЛ)) {
                           return;
                        }
                     }
                  }

                  if (Tiredness.устал(who) && !who.шахта().заперта()) {
                     class_1937 var12 = who.method_37908();
                     if (var12 instanceof class_3218) {
                        class_3218 мир = (class_3218)var12;
                        if (мир.method_18460(who, (double)16.0F) != null && Sleep.кудаЛечь(мир, who) == null && this.вместо(who, who.дом().дом() == null ? Lines.НЕТ_ДОМА : Lines.НЕТ_КРОВАТИ, Sleep.домОченьДалеко(who) ? Set.of("дом далеко") : Set.of("кровати нет"))) {
                           return;
                        }
                     }
                  }

                  if (Tiredness.устал(who) && who.switched("ходить за мной")) {
                     class_1937 var14 = who.method_37908();
                     if (var14 instanceof class_3218) {
                        class_3218 мир3 = (class_3218)var14;
                        if (мир3.method_18460(who, (double)16.0F) != null) {
                           this.вместо(who, Lines.УСТАЛ_ЗА_ТОБОЙ);
                        }
                     }

                  } else {
                     if (who.ждётНочиУ() != null) {
                        class_1937 var13 = who.method_37908();
                        if (var13 instanceof class_3218) {
                           class_3218 мир2 = (class_3218)var13;
                           if (мир2.method_18460(who, (double)16.0F) != null && this.вместо(who, Lines.ЖДУ_НОЧИ)) {
                              return;
                           }
                        }
                     }

                     Remark.сказать(who, Lines.УСТАЛ, this);
                  }
               }
            }
         }
      }
   }

   private boolean вместо(BoryaEntity who, class_2960 вид) {
      return this.вместо(who, вид, Set.of());
   }

   private boolean вместо(BoryaEntity who, class_2960 вид, Set<String> есть) {
      if (!Remark.сказать(who, вид, this, есть)) {
         return false;
      } else {
         who.said().сказал(Lines.УСТАЛ, who.method_37908().method_8510());
         return true;
      }
   }
}
