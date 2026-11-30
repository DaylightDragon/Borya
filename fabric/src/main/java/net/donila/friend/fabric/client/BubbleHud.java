package net.donila.friend.fabric.client;

import java.util.List;
import java.util.Objects;
import net.donila.friend.client.mixin.GuiTexts;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Speaks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5481;

@Environment(EnvType.CLIENT)
public final class BubbleHud {
   private static Где где;
   private static final double ДАЛЕКО = (double)24.0F;
   private static final double МИМО = (double)40.0F;
   private static final int НАД_НИЗОМ = 62;
   private static final int ШИРИНА = 220;
   private static final int БЕЛЫЙ = -1;
   private static final int ФОН = Integer.MIN_VALUE;
   private static double поднята;
   private static long поднятаВ;

   private BubbleHud() {
   }

   public static Где где() {
      return где;
   }

   public static void где(Где выбор) {
      где = выбор;
   }

   public static boolean надГоловой() {
      return где != Где.НАД_ИНВЕНТАРЁМ;
   }

   public static void draw(class_332 холст) {
      class_310 игра = class_310.method_1551();
      if (игра.field_1724 != null && игра.field_1687 != null && !игра.field_1690.field_1842) {
         class_1297 говорящий = найти(игра.field_1724);
         if (говорящий != null) {
            String текст = ((Speaks)говорящий).bubble().текст();
            class_327 шрифт = игра.field_1772;
            List<class_5481> строки = шрифт.method_1728(class_2561.method_43470(текст), 220);
            if (!строки.isEmpty()) {
               int середина = холст.method_51421() / 2;
               int var10000 = холст.method_51443() - 62;
               int var10002 = холст.method_51443();
               Objects.requireNonNull(шрифт);
               int низ = var10000 - (int)Math.round(подъём(игра, var10002, 9));

               for(int i = строки.size() - 1; i >= 0; --i) {
                  class_5481 строка = (class_5481)строки.get(i);
                  int ширина = шрифт.method_30880(строка);
                  int x = середина - ширина / 2;
                  int var10001 = строки.size() - 1 - i;
                  Objects.requireNonNull(шрифт);
                  int y = низ - var10001 * (9 + 2);
                  var10001 = x - 3;
                  var10002 = y - 2;
                  int var10003 = x + ширина + 3;
                  Objects.requireNonNull(шрифт);
                  холст.method_25294(var10001, var10002, var10003, y + 9, Integer.MIN_VALUE);
                  холст.method_51430(шрифт, строка, x, y, -1, true);
               }

            }
         }
      }
   }

   private static double подъём(class_310 игра, int высота, int строка) {
      double нужно = (double)0.0F;
      int верх = высота - 62 - 2;
      int низПлашки = высота - 62 + строка;
      GuiTexts гуи = (GuiTexts)игра.field_1705;
      if (гуи.mcfriend$таймерИмени() > 0 && !гуи.mcfriend$предметИмени().method_7960()) {
         int имя = высота - 59 + (игра.field_1761 != null && !игра.field_1761.method_2908() ? 14 : 0);
         if (низПлашки > имя - 3 && верх < имя + строка + 2) {
            нужно = Math.max(нужно, (double)(низПлашки - (имя - 3)));
         }
      }

      if (гуи.mcfriend$таймерСтроки() > 0) {
         int строкаДействия = высота - 68 - 4;
         if ((double)низПлашки - нужно > (double)(строкаДействия - 4) && (double)верх - нужно < (double)(строкаДействия + строка + 2)) {
            нужно = (double)(низПлашки - (строкаДействия - 4));
         }
      }

      long сейчас = class_156.method_658();
      double шаг = Math.min((double)1.0F, (double)(сейчас - поднятаВ) / (double)1000.0F);
      поднятаВ = сейчас;
      поднята += (нужно - поднята) * ((double)1.0F - Math.exp(-шаг / 0.08));
      if (Math.abs(нужно - поднята) < 0.3) {
         поднята = нужно;
      }

      return поднята;
   }

   private static class_1297 найти(class_1657 игрок) {
      class_1297 лучший = null;
      double ближе = (double)576.0F;

      for(class_1297 рядом : игрок.method_37908().method_8335(игрок, игрок.method_5829().method_1014((double)24.0F))) {
         if (рядом instanceof Speaks говорит) {
            if (рядом instanceof class_1309) {
               Bubble облако = говорит.bubble();
               String текст = облако.текст();
               if (текст != null && !текст.isEmpty() && (где != Где.НАД_ГОЛОВОЙ || !смотрит(игрок, рядом))) {
                  double даль = игрок.method_5858(рядом);
                  if (даль < ближе) {
                     ближе = даль;
                     лучший = рядом;
                  }
               }
            }
         }
      }

      return лучший;
   }

   private static boolean смотрит(class_1657 игрок, class_1297 кто) {
      class_243 куда = игрок.method_5828(1.0F).method_1029();
      class_243 туда = кто.method_33571().method_1020(игрок.method_33571());
      double длина = туда.method_1033();
      if (длина < 1.0E-4) {
         return true;
      } else {
         double косинус = куда.method_1026(туда.method_1021((double)1.0F / длина));
         double угол = Math.toDegrees(Math.acos(Math.max((double)-1.0F, Math.min((double)1.0F, косинус))));
         return угол > (double)40.0F ? false : игрок.method_6057(кто);
      }
   }

   static {
      где = Где.НАД_ИНВЕНТАРЁМ;
   }

   @Environment(EnvType.CLIENT)
   public static enum Где {
      НАД_ГОЛОВОЙ,
      НАД_ИНВЕНТАРЁМ,
      И_ТАМ_И_ТАМ;

      // $FF: synthetic method
      private static Где[] $values() {
         return new Где[]{НАД_ГОЛОВОЙ, НАД_ИНВЕНТАРЁМ, И_ТАМ_И_ТАМ};
      }
   }
}
