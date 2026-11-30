package net.donila.friend.fabric.okno;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.okno.МирВокругБори;
import net.minecraft.class_1703;
import net.minecraft.class_2338;
import net.minecraft.class_2394;
import net.minecraft.class_2673;
import net.minecraft.class_2675;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class ЧастицыОкну {
   static final double У_БОРИ = (double)30.0F;
   static final double ИГРА_ЧАСТИЦЫ = (double)32.0F;
   static final double ИГРА_СОБЫТИЯ = (double)64.0F;

   private ЧастицыОкну() {
   }

   public static <T extends class_2394> void частицы(class_3218 мир, T что, double x, double y, double z, int сколько, double dx, double dy, double dz, double скорость) {
      for(class_3222 игрок : мир.method_18456()) {
         if (смотрит(игрок, мир, x, y, z, (double)32.0F)) {
            игрок.field_13987.method_14364(new class_2675(что, true, x, y, z, (float)dx, (float)dy, (float)dz, (float)скорость, сколько));
         }
      }

   }

   public static void событие(class_3218 мир, int вид, class_2338 где, int данные) {
      for(class_3222 игрок : мир.method_18456()) {
         if (смотрит(игрок, мир, (double)где.method_10263() + (double)0.5F, (double)где.method_10264() + (double)0.5F, (double)где.method_10260() + (double)0.5F, (double)64.0F)) {
            игрок.field_13987.method_14364(new class_2673(вид, где, данные, false));
         }
      }

   }

   private static boolean смотрит(class_3222 игрок, class_3218 мир, double x, double y, double z, double играШлёт) {
      class_1703 боря = игрок.field_7512;
      if (боря instanceof ОкноБори окно) {
         BoryaEntity боря = окно.чей();
         if (боря instanceof BoryaEntity && боря.method_37908() == мир) {
            return боря.method_5649(x, y, z) <= (double)900.0F && игрок.method_5649(x, y, z) > играШлёт * играШлёт && МирВокругБори.видноБоре(боря, x, y, z);
         }
      }

      return false;
   }
}
