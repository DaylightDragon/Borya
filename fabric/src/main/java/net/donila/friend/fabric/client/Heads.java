package net.donila.friend.fabric.client;

import java.util.Iterator;
import net.donila.friend.client.mixin.ModelHeads;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3882;
import net.minecraft.class_4587;
import net.minecraft.class_4592;
import net.minecraft.class_5597;
import net.minecraft.class_583;
import net.minecraft.class_630;
import net.minecraft.class_7833;
import net.minecraft.class_897;
import net.minecraft.class_922;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class Heads {
   private static final float СТЕРЖЕНЬ = 1.501F;

   private Heads() {
   }

   public static class_243 где(class_1297 кто, float доля) {
      if (кто instanceof class_1309 живой) {
         if (!живой.method_6109()) {
            class_897<?> рисует = class_310.method_1551().method_1561().method_3953(кто);
            if (!(рисует instanceof class_922)) {
               return null;
            }

            class_922<?, ?> живойРисует = (class_922)рисует;
            class_583 модель = живойРисует.method_4038();
            float тело = class_3532.method_17821(доля, живой.field_6220, живой.field_6283);
            float голова = class_3532.method_17821(доля, живой.field_6259, живой.field_6241);
            float наклон = class_3532.method_16439(доля, живой.field_6004, живой.method_36455());
            поставить(модель, живой, доля, class_3532.method_15393(голова - тело), наклон);
            class_4587 стек = new class_4587();
            стек.method_22904(class_3532.method_16436((double)доля, живой.field_6014, живой.method_23317()), class_3532.method_16436((double)доля, живой.field_6036, живой.method_23318()), class_3532.method_16436((double)доля, живой.field_5969, живой.method_23321()));
            стек.method_22907(class_7833.field_40716.rotationDegrees(180.0F - тело));
            стек.method_22905(-1.0F, -1.0F, 1.0F);
            стек.method_22905(живой.method_55693(), живой.method_55693(), живой.method_55693());
            стек.method_46416(0.0F, -1.501F, 0.0F);
            Лучший лучший = new Лучший();
            if (модель instanceof class_3882) {
               class_3882 сГоловой = (class_3882)модель;
               обойти(сГоловой.method_2838(), стек, лучший, false);
            } else if (модель instanceof class_5597) {
               class_5597<?> дерево = (class_5597)модель;
               обойти(дерево.method_32008(), стек, лучший, true);
            } else if (модель instanceof class_4592) {
               class_4592<?> список = (class_4592)модель;
               Iterator<class_630> головы = ((ModelHeads)список).mcfriend$headParts().iterator();

               while(головы.hasNext()) {
                  обойти((class_630)головы.next(), стек, лучший, false);
               }
            }

            if (лучший.объём < 0.0F) {
               return null;
            }

            return new class_243((double)лучший.середина.x(), (double)лучший.середина.y(), (double)лучший.середина.z());
         }
      }

      return null;
   }

   private static void обойти(class_630 деталь, class_4587 стек, Лучший лучший, boolean толькоГолова) {
      деталь.method_35745(стек, (поза, путь, номер, кубик) -> {
         if (!толькоГолова || путь.contains("head")) {
            float объём = (кубик.field_3648 - кубик.field_3645) * (кубик.field_3647 - кубик.field_3644) * (кубик.field_3646 - кубик.field_3643);
            if (!(объём <= лучший.объём)) {
               лучший.объём = объём;
               лучший.середина.set((кубик.field_3645 + кубик.field_3648) / 32.0F, (кубик.field_3644 + кубик.field_3647) / 32.0F, (кубик.field_3643 + кубик.field_3646) / 32.0F);
               поза.method_23761().transformPosition(лучший.середина);
            }
         }
      });
   }

   private static void поставить(class_583 модель, class_1309 живой, float доля, float головаВбок, float наклон) {
      float шаг = живой.field_42108.method_48572(доля);
      float размах = Math.min(1.0F, живой.field_42108.method_48570(доля));
      float возраст = (float)живой.field_6012 + доля;
      модель.method_2816(живой, шаг, размах, доля);
      модель.method_2819(живой, шаг, размах, возраст, головаВбок, наклон);
   }

   @Environment(EnvType.CLIENT)
   private static final class Лучший {
      float объём = -1.0F;
      final Vector3f середина = new Vector3f();
   }
}
