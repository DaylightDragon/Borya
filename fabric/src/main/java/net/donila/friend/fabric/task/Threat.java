package net.donila.friend.fabric.task;

import java.util.Optional;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_4095;
import net.minecraft.class_4140;
import net.minecraft.class_5354;

public final class Threat {
   private static final double ТАРАН = (double)2.0F;

   private Threat() {
   }

   public static boolean угроза(class_1297 кто) {
      if (кто instanceof class_1308 моб) {
         if (моб.method_5805()) {
            if (наНас(цель(моб))) {
               return true;
            }

            if (моб instanceof class_5354) {
               class_5354 нейтральный = (class_5354)моб;
               if (нейтральный.method_29511()) {
                  if (нейтральный.method_29923(моб.method_37908())) {
                     return true;
                  }

                  UUID на = нейтральный.method_29508();
                  if (на != null) {
                     class_1937 var5 = моб.method_37908();
                     if (var5 instanceof class_3218) {
                        class_3218 мир = (class_3218)var5;
                        if (наНас(мир.method_14190(на))) {
                           return true;
                        }
                     }
                  }
               }
            }

            Optional<class_243> куда = память(моб.method_18868(), class_4140.field_33484);
            return куда.isPresent() && !моб.method_37908().method_8333(моб, (new class_238((class_243)куда.get(), (class_243)куда.get())).method_1014((double)2.0F), Threat::наНас).isEmpty();
         }
      }

      return false;
   }

   public static boolean занят(class_1308 кто) {
      return цель(кто) != null || память(кто.method_18868(), class_4140.field_33484).isPresent();
   }

   public static class_1309 наКого(class_1308 кто) {
      return цель(кто);
   }

   private static class_1309 цель(class_1308 кто) {
      class_1309 цель = кто.method_5968();
      return цель != null && цель.method_5805() ? цель : (class_1309)память(кто.method_18868(), class_4140.field_22355).filter(class_1309::method_5805).orElse((Object)null);
   }

   private static <U> Optional<U> память(class_4095<?> мозг, class_4140<U> какая) {
      return мозг.method_18896(какая) ? мозг.method_18904(какая) : Optional.empty();
   }

   private static boolean наНас(class_1297 кто) {
      return кто instanceof class_1657 || кто instanceof BoryaEntity;
   }
}
