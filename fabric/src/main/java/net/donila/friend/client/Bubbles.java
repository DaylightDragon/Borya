package net.donila.friend.client;

import net.minecraft.world.entity.Entity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Sounds;
import net.donila.friend.talk.Speaks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
@Environment(EnvType.CLIENT)
public final class Bubbles {
   private static final float ВЫШЕ = 0.5F;
   private static final double ДАЛЕКО = (double)24.0F;
   private static final double СЛЫШНО = (double)32.0F;
   private static final int ШИРИНА = 140;
   private static final int СТРОК = 3;
   private static final int ФОН = Integer.MIN_VALUE;
   private static final int БЕЛЫЙ = -1;
   private static final int ПУСТО = 0;
   private static final int ЯРКО = 15728880;
   private static final Map<Integer, Integer> СКАЗАННОЕ = new HashMap();

   private Bubbles() {
   }

   public static void draw(Entity who, PoseStack pose, MultiBufferSource buffers, int light) {
      if (who instanceof Speaks говорящий) {
         if (!who.isInvisible()) {
            Bubble облако = говорящий.bubble();
            String текст = облако.текст();
            if (текст != null && !текст.isEmpty()) {
               Minecraft игра = Minecraft.getInstance();
               EntityRenderDispatcher рисует = игра.getEntityRenderDispatcher();
               if (рисует.distanceToSqr(who) > (double)576.0F) {
                  return;
               }

               Font шрифт = игра.font;
               List<FormattedCharSequence> строки = шрифт.split(Component.literal(текст), 140);
               if (строки.isEmpty()) {
                  return;
               }

               int всего = Math.min(3, строки.size());
               pose.pushPose();
               pose.translate(0.0F, who.getBbHeight() + 0.5F, 0.0F);
               pose.mulPose(рисует.cameraOrientation());
               pose.scale(0.025F, -0.025F, 0.025F);
               Objects.requireNonNull(шрифт);
               int высота = всего * 9;

               for(int i = 0; i < всего; ++i) {
                  FormattedCharSequence строка = (FormattedCharSequence)строки.get(i);
                  float слева = (float)(-шрифт.width(строка)) / 2.0F;
                  Objects.requireNonNull(шрифт);
                  float сверху = (float)(i * 9 - высота);
                  шрифт.drawInBatch(строка, слева, сверху, 0, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, Integer.MIN_VALUE, 15728880);
                  шрифт.drawInBatch(строка, слева, сверху, -1, true, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, 15728880);
               }

               pose.popPose();
               return;
            }

            return;
         }
      }

   }

   public static void слушать(Minecraft игра) {
      if (игра.player != null && игра.level != null) {
         for(Entity рядом : игра.level.entitiesForRendering()) {
            if (рядом instanceof Speaks) {
               Speaks говорит = (Speaks)рядом;
               if (!(рядом.distanceToSqr(игра.player) > (double)1024.0F)) {
                  Bubble облако = говорит.bubble();
                  int номер = облако.номер();
                  Integer было = (Integer)СКАЗАННОЕ.put(рядом.getId(), номер);
                  if (было != null && было != номер && (!облако.текст().isEmpty() || "мурчит".equals(облако.настроение()))) {
                     Sounds.мяу(рядом, облако.настроение());
                  }
               }
            }
         }

      }
   }
}
