package net.donila.friend.fabric.client.okno;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import net.donila.friend.McFriend;
import net.donila.friend.client.okno.ОкноБориКлиент;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.okno.КуклаБори;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориФигура;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.ЖелезныеВещи;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1041;
import net.minecraft.class_1058;
import net.minecraft.class_1109;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_1661;
import net.minecraft.class_1723;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_276;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3936;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_490;
import net.minecraft.class_5481;
import net.minecraft.class_6367;
import net.minecraft.class_757;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public final class ОкноБориScreen extends class_437 implements class_3936<ОкноБори> {
   static volatile ОкноБориСостояние состояние;
   private static КуклаБори кукла;
   private static int куклаЧья;
   private static final ArrayDeque<ОкноБориФигура> ждутКукле = new ArrayDeque();
   static final int КУКЛЕ_ЗАПАС = 3;
   private static final int ШИР = 370;
   private static final int ВЫС = 244;
   private static final int КАРТ_Ш = 374;
   private static final int КАРТ_В = 253;
   private static final class_2960 РАМКА = McFriend.id("textures/gui/okno/borya_window_frame.png");
   private static final class_2960 ТАБЛИЧКА = McFriend.id("textures/gui/okno/borya_window_plaque.png");
   private static final int ТАБЛ_Ш = 84;
   private static final int ТАБЛ_В = 26;
   private static final int ТАБЛ_X = 143;
   private static final int РАМКА_Ш = 374;
   private static final int РАМКА_В = 248;
   private static final int ПОЛОСА = 12;
   private static final int ПОЛОСА_НИЗ = 13;
   private static final int УГОЛОК = 26;
   private static final int ШАГ_РИСУНКА = 16;
   private static final int ЦX = 185;
   private static final int ЦY = 122;
   private static final int СЖАТО = 14;
   private static final double ФОН_МС = (double)150.0F;
   private static final double УГОЛКИ_МС = (double)160.0F;
   private static final double ПЕРЕЛЁТ = 1.4;
   private static final double ТАБЛ_С = (double)125.0F;
   private static final double ТАБЛ_МС = (double)210.0F;
   private static final double ВНУТРИ_С = (double)165.0F;
   private static final double ВНУТРИ_МС = (double)150.0F;
   private static final double УПРУГОСТЬ = (double)1.25F;
   private static final double ПЕРИОД = 0.8;
   private static final double КОНЕЦ = Math.max((double)335.0F, (double)315.0F);
   private static final int ТЁМНЫЙ = -15527149;
   private static final long НАЧАТЬ = Long.MIN_VALUE;
   private long откр = Long.MIN_VALUE;
   private long закр = -1L;
   private double закрОт;
   private boolean звукТаблички;
   private class_6367 резкий;
   private static final class_2960 СЕРДЦЕ = class_2960.method_60656("hud/heart/full");
   private static final class_2960 ЕДА = class_2960.method_60656("hud/food_full");
   private static final class_2960 МОЛНИЯ = McFriend.id("okno/energy");
   private static final int БРОНЯ_X = 17;
   private static final int БРОНЯ_Y = 30;
   private static final int БРОНЯ_Я = 32;
   private static final int БРОНЯ_ШАГ = 38;
   private static final int БОРЯ_X1 = 53;
   private static final int БОРЯ_Y1 = 30;
   private static final int БОРЯ_X2 = 197;
   private static final int БОРЯ_Y2 = 176;
   private static final int ИНСТР_X = 17;
   private static final int ИНСТР_Y = 184;
   private static final int ИНСТР_Я = 22;
   private static final int ЩИТ_X = 175;
   private static final int П_X1 = 203;
   private static final int П_X2 = 353;
   private static final int ГДЕ_Y1 = 30;
   private static final int ГДЕ_Y2 = 58;
   private static final int ДЕЛО_Y1 = 62;
   private static final int ДЕЛО_Y2 = 104;
   private static final int ПОЛОСЫ_Y1 = 108;
   private static final int ПОЛОСЫ_Y2 = 170;
   private static final int НУЖНО_Y1 = 174;
   private static final int НУЖНО_Y2 = 206;
   private static final int ЧАСТЕЙ = 10;
   private static final int ЧАСТЬ = 12;
   private static final int ПОДПИСЬ = -4934476;
   private static final int БЕЛЫЙ = -1;
   private static final int РУКА = -1522361;
   private static final class_2960[] СИЛУЭТ;
   private final ОкноБори menu;
   private float k = 1.0F;
   private float x0;
   private float y0;
   private boolean тянем;

   static void фигура(ОкноБориФигура ф) {
      class_310 игра = class_310.method_1551();
      if (игра.field_1687 != null && игра.field_1755 instanceof ОкноБориScreen) {
         if (кукла == null || кукла.method_37908() != игра.field_1687 || куклаЧья != ф.боря()) {
            кукла = new КуклаБори(игра.field_1687);
            куклаЧья = ф.боря();
         }

         ждутКукле.add(ф);

         while(ждутКукле.size() > 3) {
            ждутКукле.poll();
         }

      }
   }

   static void забытьКуклу() {
      ждутКукле.clear();
   }

   public ОкноБориScreen(ОкноБори menu, class_1661 твой, class_2561 title) {
      super(title);
      this.menu = menu;
      МирКопия.ОН.очистить();
      СуществаВОкне.очистить();
   }

   public ОкноБори getMenu() {
      return this.menu;
   }

   public boolean method_25421() {
      return false;
   }

   private void раскладка() {
      class_1041 окно = this.field_22787.method_22683();
      int p = (int)Math.max((double)1.0F, Math.floor(Math.min(0.6 * (double)окно.method_4489() / (double)370.0F, (double)0.75F * (double)окно.method_4506() / (double)244.0F)));
      double gs = окно.method_4495();
      this.k = (float)((double)p / gs);
      this.x0 = (float)(Math.floor((double)(окно.method_4489() - 370 * p) / (double)2.0F) / gs);
      this.y0 = (float)(Math.floor((double)(окно.method_4506() - 244 * p) / (double)2.0F + (double)(3 * p)) / gs);
   }

   public void method_25394(class_332 g, int mouseX, int mouseY, float partialTick) {
      double t = this.миг();
      if (this.закр < 0L || !(t <= (double)0.0F)) {
         this.фон(g, mouseX, mouseY, partialTick, плавно(зажать(t / (double)150.0F, (double)0.0F, (double)1.0F)));
         this.раскладка();
         ОкноБориСостояние с = состояние;
         boolean раскрыта = t >= (double)160.0F;
         class_4587 pose = g.method_51448();
         pose.method_22903();
         pose.method_46416(this.x0, this.y0, 0.0F);
         pose.method_22905(this.k, this.k, 1.0F);
         RenderSystem.enableBlend();
         if (раскрыта) {
            g.method_25290(РАМКА, -2, -7, 0.0F, 0.0F, 374, 253, 374, 253);
            this.ящик(g, 53, 30, 197, 176);
            this.броня(g);
            this.инструменты(g, с);
            this.справа(g, с);
         } else {
            this.рамка(g, t);
         }

         pose.method_22909();
         if (раскрыта) {
            this.боря(g, с, mouseX, mouseY);
            double а = (double)1.0F - плавно(зажать((t - (double)165.0F) / (double)150.0F, (double)0.0F, (double)1.0F));
            if (а > 0.002) {
               pose.method_22903();
               pose.method_46416(this.x0, this.y0, 400.0F);
               pose.method_22905(this.k, this.k, 1.0F);
               g.method_25294(10, 10, 360, 233, (int)Math.round(а * (double)255.0F) << 24 | 1250067);
               pose.method_22909();
            }
         }

         this.табличка(g, t);
         if (t >= КОНЕЦ && this.закр < 0L) {
            this.подсказка(g, mouseX, mouseY);
         }

      }
   }

   private double миг() {
      long сейчас = class_156.method_658();
      if (this.откр == Long.MIN_VALUE) {
         this.откр = сейчас;
         звук(class_3417.field_48793, (double)0.25F, (double)1.0F);
      }

      double t = Math.min((double)(сейчас - this.откр), КОНЕЦ);
      if (this.закр >= 0L) {
         return Math.max((double)0.0F, this.закрОт - (double)(сейчас - this.закр));
      } else {
         if (!this.звукТаблички && t >= (double)125.0F) {
            this.звукТаблички = true;
            звук(class_3417.field_15197, 0.15, 0.8);
         }

         return t;
      }
   }

   private static void звук(class_3414 з, double громкость, double высота) {
      class_310.method_1551().method_1483().method_4873(class_1109.method_4757(з, (float)высота, (float)громкость));
   }

   static double зажать(double x, double a, double b) {
      return Math.max(a, Math.min(b, x));
   }

   private static double плавно(double t) {
      return t * t * ((double)3.0F - (double)2.0F * t);
   }

   private static double сПерелётом(double t, double c1) {
      double c3 = c1 + (double)1.0F;
      return (double)1.0F + c3 * Math.pow(t - (double)1.0F, (double)3.0F) + c1 * Math.pow(t - (double)1.0F, (double)2.0F);
   }

   private static double упруго(double t, double a, double п) {
      if (t <= (double)0.0F) {
         return (double)0.0F;
      } else if (t >= (double)1.0F) {
         return (double)1.0F;
      } else {
         a = Math.max((double)1.0F, a);
         double s = п / (Math.PI * 2D) * Math.asin((double)1.0F / a);
         return a * Math.pow((double)2.0F, (double)-10.0F * t) * Math.sin((t - s) * (double)2.0F * Math.PI / п) + (double)1.0F;
      }
   }

   private static double ход(double t, double t0, double t1) {
      double p = зажать((t - t0) / Math.max((double)1.0F, t1 - t0), (double)0.0F, (double)1.0F);
      return p >= (double)1.0F ? (double)1.0F : сПерелётом(p, 1.4);
   }

   private static int[] размер(double t) {
      double ex = ход(t, (double)0.0F, (double)96.0F);
      double ey = ход(t, (double)64.0F, (double)160.0F);
      return new int[]{(int)Math.round((double)14.0F + (double)173.0F * ex), (int)Math.round((double)14.0F + (double)110.0F * ey)};
   }

   private void рамка(class_332 g, double t) {
      int[] пол = размер(t);
      int x = 185 - пол[0];
      int y = 122 - пол[1];
      int w = 2 * пол[0];
      int h = 2 * пол[1];
      if (w > 24 && h > 25) {
         g.method_25294(x + 12, y + 12, x + w - 12, y + h - 13, -15527149);
      }

      this.вдоль(g, x, y, w, 5, 12);
      this.вдоль(g, x, y + h - 13, w, 240, 13);
      this.поперёк(g, x, y, h, 0, 12);
      this.поперёк(g, x + w - 12, y, h, 362, 12);
      g.method_25290(РАМКА, x, y, 0.0F, 5.0F, 26, 26, 374, 253);
      g.method_25290(РАМКА, x + w - 26, y, 348.0F, 5.0F, 26, 26, 374, 253);
      g.method_25290(РАМКА, x, y + h - 26, 0.0F, 227.0F, 26, 26, 374, 253);
      g.method_25290(РАМКА, x + w - 26, y + h - 26, 348.0F, 227.0F, 26, 26, 374, 253);
   }

   private void вдоль(class_332 g, int x, int y, int w, int v, int tt) {
      int n;
      for(int d = x; d < x + w; d += n) {
         int s;
         for(s = d + 2; s < 26; s += 16) {
         }

         while(s >= 348) {
            s -= 16;
         }

         n = Math.min(x + w - d, 348 - s);
         g.method_25290(РАМКА, d, y, (float)s, (float)v, n, tt, 374, 253);
      }

   }

   private void поперёк(class_332 g, int x, int y, int h, int u, int tt) {
      int n;
      for(int d = y; d < y + h; d += n) {
         int s;
         for(s = d + 7; s < 31; s += 16) {
         }

         while(s >= 227) {
            s -= 16;
         }

         n = Math.min(y + h - d, 227 - s);
         g.method_25290(РАМКА, x, d, (float)u, (float)s, tt, n, 374, 253);
      }

   }

   private void табличка(class_332 g, double t) {
      double pt = (t - (double)125.0F) / (double)210.0F;
      if (!(pt <= (double)0.0F)) {
         double м = pt >= (double)1.0F ? (double)1.0F : упруго(pt, (double)1.25F, 0.8);
         if (Math.abs(м - (double)1.0F) < 0.005) {
            м = (double)1.0F;
         }

         if (!(м <= 0.001)) {
            int верх = t >= (double)160.0F ? -2 : 122 - размер(t)[1];
            int тy = верх - 5;
            class_4587 pose = g.method_51448();
            pose.method_22903();
            pose.method_46416(this.x0, this.y0, 500.0F);
            pose.method_22905(this.k, this.k, 1.0F);
            RenderSystem.enableBlend();
            if (м == (double)1.0F) {
               g.method_25290(ТАБЛИЧКА, 143, тy, 0.0F, 0.0F, 84, 26, 84, 26);
            } else {
               pose.method_22904((double)185.0F, (double)тy + (double)13.0F, (double)0.0F);
               pose.method_22905((float)м, (float)м, 1.0F);
               g.method_25290(ТАБЛИЧКА, -42, -13, 0.0F, 0.0F, 84, 26, 84, 26);
            }

            pose.method_22909();
         }
      }
   }

   private void фон(class_332 g, int mouseX, int mouseY, float доля, double аф) {
      class_276 мир = this.field_22787.method_1522();
      boolean таять = аф < (double)1.0F;
      if (таять) {
         if (this.резкий == null || this.резкий.field_1482 != мир.field_1482 || this.резкий.field_1481 != мир.field_1481) {
            if (this.резкий != null) {
               this.резкий.method_1238();
            }

            this.резкий = new class_6367(мир.field_1482, мир.field_1481, false, class_310.field_1703);
         }

         GlStateManager._glBindFramebuffer(36008, мир.field_1476);
         GlStateManager._glBindFramebuffer(36009, this.резкий.field_1476);
         GlStateManager._glBlitFrameBuffer(0, 0, мир.field_1482, мир.field_1481, 0, 0, мир.field_1482, мир.field_1481, 16384, 9728);
         this.резкий.method_1235(false);
         RenderSystem.colorMask(false, false, false, true);
         RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 1.0F);
         RenderSystem.clear(16384, class_310.field_1703);
         RenderSystem.colorMask(true, true, true, true);
         мир.method_1235(false);
      } else if (this.резкий != null) {
         this.резкий.method_1238();
         this.резкий = null;
      }

      this.method_25420(g, mouseX, mouseY, доля);
      g.method_51452();
      if (таять) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(class_757::method_34543);
         RenderSystem.setShaderTexture(0, this.резкий.method_30277());
         Matrix4f м = g.method_51448().method_23760().method_23761();
         float a = (float)((double)1.0F - аф);
         class_287 bb = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
         bb.method_22918(м, 0.0F, 0.0F, 0.0F).method_22913(0.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, a);
         bb.method_22918(м, 0.0F, (float)this.field_22790, 0.0F).method_22913(0.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, a);
         bb.method_22918(м, (float)this.field_22789, (float)this.field_22790, 0.0F).method_22913(1.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, a);
         bb.method_22918(м, (float)this.field_22789, 0.0F, 0.0F).method_22913(1.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, a);
         class_286.method_43433(bb.method_60800());
      }

   }

   public void method_25393() {
      super.method_25393();
      СуществаВОкне.тик();
      ОкноБориФигура ф = (ОкноБориФигура)ждутКукле.poll();
      if (ф != null && кукла != null && кукла.method_37908() == this.field_22787.field_1687) {
         кукла.принять(ф);
      }

      if (this.закр >= 0L && this.миг() <= (double)0.0F && this.field_22787.field_1724 != null) {
         this.field_22787.field_1724.method_7346();
      }

   }

   private void даль(class_332 g, ОкноБориСостояние с, int x, int y) {
      if (this.field_22787.field_1724 != null) {
         double dx = (double)с.x() + (double)0.5F - this.field_22787.field_1724.method_23317();
         double dy = (double)с.y() - this.field_22787.field_1724.method_23318();
         double dz = (double)с.z() + (double)0.5F - this.field_22787.field_1724.method_23321();
         String слова = далью(Math.sqrt(dx * dx + dy * dy + dz * dz));
         int влезет = 348 - x;
         int ширина = this.field_22793.method_1727(слова);
         if (ширина <= влезет) {
            g.method_51433(this.field_22793, слова, x, y, -1, true);
         } else {
            float мельче = (float)влезет / (float)ширина;
            g.method_51448().method_22903();
            class_4587 var10000 = g.method_51448();
            float var10001 = (float)x;
            float var10002 = (float)y;
            float var10003 = 1.0F - мельче;
            Objects.requireNonNull(this.field_22793);
            var10000.method_46416(var10001, var10002 + var10003 * 9.0F / 2.0F, 0.0F);
            g.method_51448().method_22905(мельче, мельче, 1.0F);
            g.method_51433(this.field_22793, слова, 0, 0, -1, true);
            g.method_51448().method_22909();
         }
      }
   }

   private boolean вКрае() {
      return this.field_22787.field_1687 != null && ДругойМир.Мир.какой(this.field_22787.field_1687) == ДругойМир.Мир.КРАЙ;
   }

   private boolean вДругомМире() {
      return this.field_22787.field_1687 != null && !ДругойМир.верхний(this.field_22787.field_1687);
   }

   private void шум(class_332 g, int x1, int y1, int x2, int y2) {
      g.method_25294(x1, y1, x2, y2, -15198184);
      int шаг = Math.max(2, Math.round(this.k));
      Random жребий = new Random(class_156.method_658() / 50L);

      for(int y = y1; y < y2; y += шаг) {
         for(int x = x1; x < x2; x += шаг) {
            int v = 40 + жребий.nextInt(200);
            g.method_25294(x, y, Math.min(x + шаг, x2), Math.min(y + шаг, y2), -16777216 | v << 16 | v << 8 | v);
         }
      }

   }

   static String далью(double блоков) {
      long n = Math.round(блоков);
      if (блоков < (double)1.0F) {
         return "рядом с тобой";
      } else {
         boolean одном = n % 10L == 1L && n % 100L != 11L;
         return "в " + n + (одном ? " блоке" : " блоках") + " от тебя";
      }
   }

   private void ящик(class_332 g, int x1, int y1, int x2, int y2) {
      g.method_25294(x1, y1, x2, y2, -10855846);
      g.method_25294(x1, y1, x2 - 1, y2 - 1, -16053493);
      g.method_25294(x1 + 1, y1 + 1, x2 - 1, y2 - 1, -1072557550);
   }

   private void ячейка(class_332 g, int x, int y, int я) {
      g.method_25294(x, y, x + я, y + я, -9539986);
      g.method_25294(x, y, x + я - 1, y + я - 1, -15066598);
      g.method_25294(x + 1, y + 1, x + я - 1, y + я - 1, -13750738);
   }

   private void вещь(class_332 g, class_1799 что, int x, int y, float мас) {
      if (!что.method_7960()) {
         class_4587 pose = g.method_51448();
         pose.method_22903();
         pose.method_46416((float)x, (float)y, 0.0F);
         pose.method_22905(мас, мас, 1.0F);
         g.method_51427(что, 0, 0);
         g.method_51431(this.field_22793, что, 0, 0);
         pose.method_22909();
      }
   }

   private void броня(class_332 g) {
      for(int i = 0; i < 4; ++i) {
         int x = 17;
         int y = 30 + i * 38;
         class_1799 что = this.menu.method_7611(8 + i).method_7677();
         this.ячейка(g, x, y, 32);
         if (что.method_7960()) {
            RenderSystem.enableBlend();
            g.method_25298(x + 4, y + 4, 0, 24, 24, (class_1058)this.field_22787.method_1549(class_1723.field_21668).apply(СИЛУЭТ[i]));
         } else {
            this.вещь(g, что, x + 4, y + 4, 1.5F);
         }
      }

   }

   private static int инструментX(int i) {
      return i < 7 ? 17 + i * 22 : 175;
   }

   private void инструменты(class_332 g, ОкноБориСостояние с) {
      for(int i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
         int x = инструментX(i);
         int y = 184;
         class_1799 что = this.menu.method_7611(i).method_7677();
         this.ячейка(g, x, y, 22);
         if (!что.method_7960()) {
            this.вещь(g, что, x + 3, y + 3, 1.0F);
         } else {
            class_1799 вРуке = с == null ? class_1799.field_8037 : вРукеДля(с, МешокБори.В_ОКНЕ[i]);
            if (!вРуке.method_7960()) {
               g.method_49601(x + 1, y + 1, 20, 20, -1522361);
               this.вещь(g, вРуке, x + 3, y + 3, 1.0F);
            } else {
               RenderSystem.enableBlend();
               g.method_25298(x + 3, y + 3, 0, 16, 16, (class_1058)this.field_22787.method_1549(class_1723.field_21668).apply(МешокБори.контур(МешокБори.В_ОКНЕ[i])));
            }
         }
      }

   }

   private static class_1799 вРукеДля(ОкноБориСостояние с, int ячейка) {
      for(class_1799 что : new class_1799[]{с.вРуке(), с.вЛевой()}) {
         int своя = МешокБори.своя(что);
         if (своя == ячейка && своя != 35) {
            return что;
         }
      }

      return class_1799.field_8037;
   }

   private void справа(class_332 g, ОкноБориСостояние с) {
      int x = 208;
      this.ящик(g, 203, 30, 353, 58);
      g.method_51433(this.field_22793, "Где он:", x, 35, -4934476, true);
      this.ящик(g, 203, 62, 353, 104);
      g.method_51433(this.field_22793, "Что делает:", x, 67, -4934476, true);
      this.ящик(g, 203, 108, 353, 170);
      this.ящик(g, 203, 174, 353, 206);
      g.method_51433(this.field_22793, "Ему нужно:", x, 179, -4934476, true);
      if (с != null) {
         if (this.вКрае()) {
            g.method_51433(this.field_22793, "X: ?   Y: ?   Z: ?", x, 47, -1, true);
         } else {
            class_327 var10001 = this.field_22793;
            int var10002 = с.x();
            g.method_51433(var10001, "X: " + var10002 + "   Y: " + с.y() + "   Z: " + с.z(), x, 47, -1, true);
         }

         if (!this.вДругомМире()) {
            this.даль(g, с, x + this.field_22793.method_1727("Где он: "), 35);
         }

         int ty = 80;
         int тx = x + 20;
         this.значокДела(g, с, x, ty);
         List<class_5481> строки = this.field_22793.method_1728(class_2561.method_43470(с.дело()), 348 - тx);
         if (строки.size() == 1) {
            g.method_51430(this.field_22793, (class_5481)строки.get(0), тx, ty + 4, -1, true);
         } else {
            for(int i = 0; i < Math.min(2, строки.size()); ++i) {
               g.method_51430(this.field_22793, (class_5481)строки.get(i), тx, ty + i * 10, -1, true);
            }
         }

         this.полоса(g, СЕРДЦЕ, 112, доля(с.здоровье(), с.здоровьеИз()), -2086872, -38310, -7466992);
         this.полоса(g, ЕДА, 131, доля(с.сытость(), с.сытостьИз()), -1010146, -15254, -6663672);
         this.полоса(g, МОЛНИЯ, 150, доля(с.силы(), с.силыИз()), -13719312, -7415553, -15442278);
         if (с.блоки() >= 0.0F) {
            int ny = 188;
            this.вещь(g, new class_1799(class_1802.field_8831), x, ny, 1.0F);
            g.method_51433(this.field_22793, "Блоки", x + 20, ny + 4, -1, true);
            int полных = с.блоки() <= 0.0F ? 0 : Math.max(1, Math.round(с.блоки() * 10.0F));
            int px = x + 22 + this.field_22793.method_1727("Блоки") + 6;
            int py = ny + 3;
            int часть = Math.max(4, Math.min(12, (348 - px) / 10));

            for(int i = 0; i < 10; ++i) {
               int x1 = px + i * часть;
               int x2 = x1 + часть - 1;
               g.method_25294(x1, py, x2, py + 10, -16119286);
               if (i < полных) {
                  g.method_25294(x1 + 1, py + 1, x2 - 1, py + 9, -7644629);
                  g.method_25294(x1 + 1, py + 1, x2 - 1, py + 3, -4617643);
                  g.method_25294(x1 + 1, py + 7, x2 - 1, py + 9, -10864616);
               } else {
                  g.method_25294(x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
               }
            }
         }

         if (с.вещи() != 0) {
            boolean мелко = с.блоки() >= 0.0F;
            float мас = мелко ? 0.75F : 1.0F;
            int шаг = мелко ? 13 : 18;
            int vx = мелко ? x + this.field_22793.method_1727("Ему нужно:") + 6 : x;
            int vy = мелко ? 176 : 188;

            for(ДеревянныеВещи.Вещь в : ДеревянныеВещи.Вещь.values()) {
               for(ДеревянныеВещи.Ступень ст : ДеревянныеВещи.Ступень.values()) {
                  ДеревянныеВещи.Заказ з = new ДеревянныеВещи.Заказ(в, ст);
                  if ((с.вещи() & з.бит()) != 0 && vx + шаг <= 351) {
                     this.вещь(g, new class_1799(з.предмет()), vx, vy, мас);
                     vx += шаг;
                  }
               }
            }

            for(ЖелезныеВещи.Доспех д : ЖелезныеВещи.Доспех.values()) {
               if ((с.вещи() & д.бит()) != 0 && vx + шаг <= 351) {
                  this.вещь(g, new class_1799(д.предмет()), vx, vy, мас);
                  vx += шаг;
               }
            }
         }

      }
   }

   private void значокДела(class_332 g, ОкноБориСостояние с, int x, int y) {
      if (с.значокОсобый() != 1 && с.значокОсобый() != 2) {
         this.вещь(g, с.значок(), x, y, 1.0F);
      } else {
         RenderSystem.enableBlend();
         g.method_52706(с.значокОсобый() == 1 ? СЕРДЦЕ : МОЛНИЯ, x - 1, y - 1, 18, 18);
      }

   }

   private static float доля(float сколько, float из) {
      return из <= 0.0F ? 0.0F : Math.max(0.0F, Math.min(1.0F, сколько / из));
   }

   private void полоса(class_332 g, class_2960 значок, int y, float доля, int цвет, int свет, int тень) {
      int x = 208;
      RenderSystem.enableBlend();
      g.method_52706(значок, x, y, 18, 18);
      int полных = доля <= 0.0F ? 0 : Math.max(1, Math.round(доля * 10.0F));
      int px = x + 24;
      int py = y + 4;

      for(int i = 0; i < 10; ++i) {
         int x1 = px + i * 12;
         int x2 = x1 + 12 - 1;
         g.method_25294(x1, py, x2, py + 10, -16119286);
         if (i < полных) {
            g.method_25294(x1 + 1, py + 1, x2 - 1, py + 9, цвет);
            g.method_25294(x1 + 1, py + 1, x2 - 1, py + 3, свет);
            g.method_25294(x1 + 1, py + 7, x2 - 1, py + 9, тень);
         } else {
            g.method_25294(x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
         }
      }

   }

   private void боря(class_332 g, ОкноБориСостояние с, int mouseX, int mouseY) {
      КуклаБори копия = кукла;
      int чей = с != null ? с.боря() : (копия != null ? куклаЧья : -1);
      class_1297 найден = чей >= 0 && this.field_22787.field_1687 != null ? this.field_22787.field_1687.method_8469(чей) : null;
      Object var10000;
      if (найден instanceof class_1309 живой) {
         var10000 = живой;
      } else {
         var10000 = копия;
      }

      class_1309 кого = (class_1309)var10000;
      if (this.вКрае()) {
         this.шум(g, Math.round(this.x0 + 54.0F * this.k), Math.round(this.y0 + 31.0F * this.k), Math.round(this.x0 + 196.0F * this.k), Math.round(this.y0 + 175.0F * this.k));
      } else if (кого != null) {
         if (КамераБори.можно()) {
            double gs = this.field_22787.method_22683().method_4495();
            КамераБори.рисовать(g, кого, (int)Math.round((double)(this.x0 + 54.0F * this.k) * gs), (int)Math.round((double)(this.y0 + 31.0F * this.k) * gs), (int)Math.round((double)(this.x0 + 196.0F * this.k) * gs), (int)Math.round((double)(this.y0 + 175.0F * this.k) * gs), this.field_22787.method_60646().method_60637(false));
         } else {
            int x1 = Math.round(this.x0 + 55.0F * this.k);
            int y1 = Math.round(this.y0 + 32.0F * this.k);
            int x2 = Math.round(this.x0 + 195.0F * this.k);
            int y2 = Math.round(this.y0 + 174.0F * this.k);
            int мас = Math.round((float)(y2 - y1) * 0.42F);
            class_490.method_2486(g, x1, y1, x2, y2, мас, 0.0625F, (float)mouseX, (float)mouseY, кого);
         }
      }
   }

   private void подсказка(class_332 g, int mouseX, int mouseY) {
      float mx = ((float)mouseX - this.x0) / this.k;
      float my = ((float)mouseY - this.y0) / this.k;
      class_1799 над = class_1799.field_8037;

      for(int i = 0; i < 4; ++i) {
         int x = 17;
         int y = 30 + i * 38;
         if (mx >= (float)x && mx < (float)(x + 32) && my >= (float)y && my < (float)(y + 32)) {
            над = this.menu.method_7611(8 + i).method_7677();
         }
      }

      for(int i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
         int x = инструментX(i);
         if (mx >= (float)x && mx < (float)(x + 22) && my >= 184.0F && my < 206.0F) {
            над = this.menu.method_7611(i).method_7677();
            ОкноБориСостояние с = состояние;
            if (над.method_7960() && с != null) {
               над = вРукеДля(с, МешокБори.В_ОКНЕ[i]);
            }
         }
      }

      if (!над.method_7960()) {
         g.method_51446(this.field_22793, над, mouseX, mouseY);
      }

   }

   private boolean вКамере(double mouseX, double mouseY) {
      double mx = (mouseX - (double)this.x0) / (double)this.k;
      double my = (mouseY - (double)this.y0) / (double)this.k;
      return mx >= (double)54.0F && mx < (double)196.0F && my >= (double)31.0F && my < (double)175.0F;
   }

   public boolean method_25402(double mouseX, double mouseY, int кнопка) {
      if (this.закр >= 0L) {
         return true;
      } else if (кнопка == 0 && КамераБори.можно() && this.вКамере(mouseX, mouseY)) {
         this.тянем = true;
         КамераБори.взять();
         return true;
      } else {
         return super.method_25402(mouseX, mouseY, кнопка);
      }
   }

   public boolean method_25403(double mouseX, double mouseY, int кнопка, double dx, double dy) {
      if (this.тянем) {
         КамераБори.тянуть(dx / (double)(144.0F * this.k), dy / (double)(146.0F * this.k));
         return true;
      } else {
         return super.method_25403(mouseX, mouseY, кнопка, dx, dy);
      }
   }

   public boolean method_25406(double mouseX, double mouseY, int кнопка) {
      if (кнопка == 0 && this.тянем) {
         this.тянем = false;
         КамераБори.отпустить();
         return true;
      } else {
         return super.method_25406(mouseX, mouseY, кнопка);
      }
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (this.закр >= 0L) {
         return true;
      } else if (ОкноБориКлиент.клавиша != null && ОкноБориКлиент.клавиша.method_1417(keyCode, scanCode)) {
         if (!ОкноБориКлиент.зажатаБыла) {
            this.method_25419();
         }

         return true;
      } else if (this.field_22787.field_1690.field_1822.method_1417(keyCode, scanCode)) {
         this.method_25419();
         return true;
      } else {
         return super.method_25404(keyCode, scanCode, modifiers);
      }
   }

   public void method_25419() {
      if (this.закр < 0L) {
         if (this.откр == Long.MIN_VALUE) {
            this.field_22787.field_1724.method_7346();
         } else {
            this.закр = class_156.method_658();
            this.закрОт = Math.min((double)(this.закр - this.откр), КОНЕЦ);
            this.тянем = false;
            КамераБори.отпустить();
            звук(class_3417.field_48799, (double)0.25F, (double)1.0F);
         }
      }
   }

   public void method_25432() {
      if (this.field_22787.field_1724 != null) {
         this.menu.method_7595(this.field_22787.field_1724);
      }

      кукла = null;
      МирКопия.ОН.очистить();
      СуществаВОкне.очистить();
      КамераБори.закрыть();
      if (this.резкий != null) {
         this.резкий.method_1238();
         this.резкий = null;
      }

   }

   static {
      СИЛУЭТ = new class_2960[]{class_1723.field_21669, class_1723.field_21670, class_1723.field_21671, class_1723.field_21672};
   }
}
