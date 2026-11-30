package net.donila.friend.fabric.client;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1802;
import net.minecraft.class_3489;
import net.minecraft.class_4050;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_572.class_573;

@Environment(EnvType.CLIENT)
final class BoryaModel extends class_591<WalkerEntity> {
   private static final float РУКА_ВПЕРЁД = -0.8F;

   BoryaModel(class_630 корень) {
      super(корень, true);
   }

   public void prepareMobModel(WalkerEntity who, float шаг, float размах, float доля) {
      this.field_3395 = who.method_6115() && who.method_6030().method_31574(class_1802.field_8102) ? class_573.field_3403 : class_573.field_3409;
      this.field_3399 = who.method_6115() && who.method_6058() == class_1268.field_5810 && who.method_6030().method_31574(class_1802.field_8255) ? class_573.field_3406 : class_573.field_3409;
      super.method_17086(who, шаг, размах, доля);
   }

   public void setupAnim(WalkerEntity who, float шаг, float размах, float время, float голова, float наклон) {
      super.method_17087(who, шаг, размах, время, голова, наклон);
      if (who.method_41328(class_4050.field_18078)) {
         for(class_630 часть : List.of(this.field_3401, this.field_27433, this.field_3392, this.field_3397)) {
            часть.field_3654 = 0.0F;
            часть.field_3675 = 0.0F;
            часть.field_3674 = 0.0F;
         }

         this.field_3486.method_17138(this.field_3401);
         this.field_3484.method_17138(this.field_27433);
         this.field_3479.method_17138(this.field_3392);
         this.field_3482.method_17138(this.field_3397);
      } else {
         boolean var10000;
         label38: {
            if (who instanceof BoryaEntity) {
               BoryaEntity боря = (BoryaEntity)who;
               if (боря.показывает()) {
                  var10000 = true;
                  break label38;
               }
            }

            var10000 = false;
         }

         boolean показывает = var10000;
         if (показывает || who.method_6079().method_31573(class_3489.field_20344) || who.method_6079().method_31573(class_3489.field_15527) || who.method_6079().method_31573(class_3489.field_42611) || who.method_6079().method_31573(class_3489.field_42612)) {
            this.field_27433.field_3654 = -0.8F;
            this.field_27433.field_3675 = 0.0F;
            this.field_27433.field_3674 = 0.0F;
            this.field_3484.method_17138(this.field_27433);
         }

      }
   }
}
