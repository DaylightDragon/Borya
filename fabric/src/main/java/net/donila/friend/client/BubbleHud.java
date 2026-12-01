package net.donila.friend.client;

import net.minecraft.world.entity.Entity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;
import net.minecraft.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;


import java.util.List;
import java.util.Objects;
import net.donila.friend.client.mixin.GuiTexts;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Speaks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

   public static void draw(GuiGraphics холст) {
      Minecraft игра = Minecraft.getInstance();
      if (игра.player != null && игра.level != null && !игра.options.hideGui) {
         Entity говорящий = найти(игра.player);
         if (говорящий != null) {
            String текст = ((Speaks)говорящий).bubble().текст();
            Font шрифт = игра.font;
            List<FormattedCharSequence> строки = шрифт.split(Component.literal(текст), 220);
            if (!строки.isEmpty()) {
               int середина = холст.guiWidth() / 2;
               int var10000 = холст.guiHeight() - 62;
               int var10002 = холст.guiHeight();
               Objects.requireNonNull(шрифт);
               int низ = var10000 - (int)Math.round(подъём(игра, var10002, 9));

               for(int i = строки.size() - 1; i >= 0; --i) {
                  FormattedCharSequence строка = (FormattedCharSequence)строки.get(i);
                  int ширина = шрифт.width(строка);
                  int x = середина - ширина / 2;
                  int var10001 = строки.size() - 1 - i;
                  Objects.requireNonNull(шрифт);
                  int y = низ - var10001 * (9 + 2);
                  var10001 = x - 3;
                  var10002 = y - 2;
                  int var10003 = x + ширина + 3;
                  Objects.requireNonNull(шрифт);
                  холст.fill(var10001, var10002, var10003, y + 9, Integer.MIN_VALUE);
                  холст.drawString(шрифт, строка, x, y, -1, true);
               }

            }
         }
      }
   }

   private static double подъём(Minecraft игра, int высота, int строка) {
      double нужно = (double)0.0F;
      int верх = высота - 62 - 2;
      int низПлашки = высота - 62 + строка;
      GuiTexts гуи = (GuiTexts)игра.gui;
      if (гуи.mcfriend$таймерИмени() > 0 && !гуи.mcfriend$предметИмени().isEmpty()) {
         int имя = высота - 59 + (игра.gameMode != null && !игра.gameMode.canHurtPlayer() ? 14 : 0);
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

      long сейчас = Util.getMillis();
      double шаг = Math.min((double)1.0F, (double)(сейчас - поднятаВ) / (double)1000.0F);
      поднятаВ = сейчас;
      поднята += (нужно - поднята) * ((double)1.0F - Math.exp(-шаг / 0.08));
      if (Math.abs(нужно - поднята) < 0.3) {
         поднята = нужно;
      }

      return поднята;
   }

   private static Entity найти(Player игрок) {
      Entity лучший = null;
      double ближе = (double)576.0F;

      for(Entity рядом : игрок.level().getEntities(игрок, игрок.getBoundingBox().inflate((double)24.0F))) {
         if (рядом instanceof Speaks говорит) {
            if (рядом instanceof LivingEntity) {
               Bubble облако = говорит.bubble();
               String текст = облако.текст();
               if (текст != null && !текст.isEmpty() && (где != Где.НАД_ГОЛОВОЙ || !смотрит(игрок, рядом))) {
                  double даль = игрок.distanceToSqr(рядом);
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

   private static boolean смотрит(Player игрок, Entity кто) {
      Vec3 куда = игрок.getViewVector(1.0F).normalize();
      Vec3 туда = кто.getEyePosition().subtract(игрок.getEyePosition());
      double длина = туда.length();
      if (длина < 1.0E-4) {
         return true;
      } else {
         double косинус = куда.dot(туда.scale((double)1.0F / длина));
         double угол = Math.toDegrees(Math.acos(Math.max((double)-1.0F, Math.min((double)1.0F, косинус))));
         return угол > (double)40.0F ? false : игрок.hasLineOfSight(кто);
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
