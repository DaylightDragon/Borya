package net.donila.friend.fabric.client.skills;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.client.skills.SkillBranches;
import net.donila.friend.client.skills.SkillUpgrades;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.face.Eyes;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillTiers;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1041;
import net.minecraft.class_1109;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_276;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_3675;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_490;
import net.minecraft.class_5244;
import net.minecraft.class_6367;
import net.minecraft.class_757;
import net.minecraft.class_7833;
import net.minecraft.class_8251;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_3675.class_307;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

@Environment(EnvType.CLIENT)
public class SkillsScreen extends class_437 {
   private static final int R1 = 15;
   private static final int S = 48;
   private static final int C = 24;
   private static final int РОСТ = 33;
   private static final int СГЛАЖ = 3;
   private static final class_2960 КНОПКА = class_2960.method_60656("widget/button");
   private static final class_2960 КНОПКА_НАД = class_2960.method_60656("widget/button_highlighted");
   private static final class_2960 КНОПКА_НЕЛЬЗЯ = class_2960.method_60656("widget/button_disabled");
   private static final float РОСТ_ЗНАЧКА = 0.3F;
   private static final float ВИГЛ_СДВИГ = 1.2F;
   private static final double ВИГЛ_ПОВОРОТ = Math.toRadians((double)6.0F);
   private static final int ПОЛЕ = 8;
   private static final float[] ЗОЛОТОЙ_БЛЕСК = new float[]{1.25F, 1.05F, 0.5F};
   public static class_304 клавиша;
   private static boolean ждётОтпускания;
   private boolean клавишаОтпущена;
   public static volatile boolean шахтуСразу;
   private SkillArt арт;
   private SkillClip клип;
   private SkillUpgrades повышения;
   private SkillOpening появление;
   private final SkillGaze взгляд = new SkillGaze();
   private final Eyes.Кукла кукла = new Eyes.Кукла();
   private long открыт = Long.MIN_VALUE;
   private final Map<String, double[]> сдвиг = new HashMap();
   private final Map<String, SkillHover> наведение = new LinkedHashMap();
   private final Map<String, Boolean> над = new HashMap();
   private int W = 400;
   private int H = 260;
   private int s = 1;
   private double f = (double)1.0F;
   private static final List<List<Точка>> КОЛЬЦА = List.of(кольцо(0), кольцо(1), кольцо(2));
   private static final long МУТНЕЕТ_МС = 300L;
   private class_6367 резкий;
   private final Map<String, long[]> тряска = new HashMap();
   private final Map<String, Boolean> надЗапертой = new HashMap();
   private final Map<String, SkillArt.Картинка> мордочки = new HashMap();
   private SkillArt.Текстура живаяТ;
   private SkillArt.Текстура живаяК;
   private String живаяКлюч;
   private double значокДx;
   private double значокДy;
   private final Map<String, SkillArt.Текстура> трещины = new HashMap();
   private final Map<String, SkillArt.Текстура> трещиныКруга = new HashMap();
   private final Map<String, String> трещиныКлюч = new HashMap();
   private int[] текстураБлеска;
   private final Map<String, boolean[]> маски = new HashMap();
   private final Map<String, SkillArt.Текстура> блески = new HashMap();
   private final int[] пикселиБлеска = new int[1024];
   private int размерБлеска = 128;
   private static final class_2960 ЗАМОК = class_2960.method_60656("container/cartography_table/locked");
   private static final long ЛОМКА_МС = 900L;
   private final Map<String, SkillArt.Картинка> тусклые = new HashMap();
   private static final List<double[]> ОСКОЛКИ_ЗАМКА = new ArrayList();
   private static final List<double[]> ИСКРЫ_ЗАМКА = new ArrayList();
   private static final String[] ЗАМОК_КЛЕТКИ = new String[]{".###.", "#####", "##.##", "#####", "#####", "#####", "#####"};
   private BoryaEntity боря;
   private class_6367 слой;
   private boolean позади;

   public SkillsScreen() {
      super(class_2561.method_43471("screen.mcfriend.skills"));
      this.клавишаОтпущена = клавиша == null || !клавиша.method_1434();
   }

   private static boolean клавишаНажата(class_310 игра) {
      if (клавиша == null) {
         return false;
      } else {
         class_3675.class_306 к = class_3675.method_15981(клавиша.method_1428());
         return к.method_1442() == class_307.field_1668 && к.method_1444() >= 0 && class_3675.method_15987(игра.method_22683().method_4490(), к.method_1444());
      }
   }

   public void шахтуЕслиМожно() {
      if (шахтуСразу && this.field_22787 != null && this.field_22787.field_1755 == this && this.появление != null && this.появление.встали(class_156.method_658()) && !this.заперто()) {
         шахтуСразу = false;
         this.позади = true;
         this.field_22787.method_1507(new MineScreen(this));
      }
   }

   public static boolean можноОткрыть(class_310 игра) {
      if (ждётОтпускания && !клавишаНажата(игра)) {
         ждётОтпускания = false;
      }

      return !ждётОтпускания;
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (клавиша != null && клавиша.method_1417(keyCode, scanCode)) {
         if (this.клавишаОтпущена && !this.заперто()) {
            ждётОтпускания = true;
            this.method_25419();
         }

         return true;
      } else {
         return super.method_25404(keyCode, scanCode, modifiers);
      }
   }

   public boolean method_16803(int keyCode, int scanCode, int modifiers) {
      if (клавиша != null && клавиша.method_1417(keyCode, scanCode)) {
         this.клавишаОтпущена = true;
      }

      return super.method_16803(keyCode, scanCode, modifiers);
   }

   public boolean method_25421() {
      return this.повышения != null && this.повышения.занят();
   }

   public boolean method_25422() {
      return !this.заперто();
   }

   private boolean заперто() {
      return this.повышения != null && this.повышения.занят();
   }

   protected void method_25426() {
      if (this.арт == null) {
         this.арт = new SkillArt();
         this.клип = SkillClip.загрузить(this.field_22787.method_1478());

         for(SkillBranches.Ветка в : SkillBranches.ВСЕ) {
            this.наведение.put(в.id(), new SkillHover(в));
         }

         this.повышения = new SkillUpgrades(this.наведение.values());
         this.появление = new SkillOpening(SkillBranches.ВСЕ);
         this.заготовить();
      }

   }

   private void заготовить() {
      for(SkillBranches.Ветка в : SkillBranches.ВСЕ) {
         for(int ступень = SkillTiers.показано(в.id()); ступень <= SkillTiers.ступень(в.id()); ++ступень) {
            SkillBranches.Ступень с = (SkillBranches.Ступень)в.ступени().get(ступень - 1);
            String var10000 = в.id();
            String ключ = var10000 + ступень;
            SkillArt.Картинка к = this.картинкаЗначка(с, ступень);
            this.значокПоТочкам(ключ, к);
            this.значокКрупно(ключ, к);

            for(SkillBranches.Доля д : с.лут()) {
               if (!д.что().equals("шерсть")) {
                  this.предмет(д.что());
               }
            }

            if (в.id().equals("borya") && ступень >= 2) {
               this.ошейник(ступень);
            }
         }
      }

      if (SkillTiers.ступень("borya") > SkillTiers.показано("borya")) {
         this.значокКрупно("borya1", this.мордочка(1, false));
      }

      for(int i = 0; i < 10; ++i) {
         this.стадия(i);
      }

      this.белая();
      this.вспышка();
      this.предмет("poisonous_potato");

      for(String шерсть : new String[]{"white_wool", "light_gray_wool", "gray_wool", "black_wool", "brown_wool", "pink_wool"}) {
         this.кубик(шерсть);
      }

      if (this.клип != null) {
         for(int i = 0; i < this.клип.кадров; ++i) {
            if (this.клип.эффект[i]) {
               this.слеш(i);
            }
         }
      }

      this.частицаИгры("heart");
      this.частицаИгры("critical_hit");
   }

   private SkillArt.Текстура предмет(String имя) {
      return this.арт.текстура("пр_" + имя, this.арт.картинка(class_2960.method_60656("textures/item/" + имя + ".png")), 1, 0, false);
   }

   private SkillArt.Текстура кубик(String имя) {
      return this.арт.текстура("куб_" + имя, this.арт.картинка(McFriend.id("textures/gui/skills/cube_" + имя + ".png")), 1, 0, true);
   }

   private SkillArt.Текстура слеш(int i) {
      return this.арт.текстура("slash_" + i, this.арт.картинка(McFriend.id("textures/gui/skills/slash_" + i + ".png")), 1, 0, true);
   }

   private SkillArt.Картинка стадия(int i) {
      return this.арт.картинка(class_2960.method_60656("textures/block/destroy_stage_" + i + ".png"));
   }

   private SkillArt.Текстура белая() {
      return this.арт.текстура("белая", new SkillArt.Картинка(1, 1, new int[]{-1}), 1, 0, false);
   }

   private SkillArt.Текстура вспышка() {
      return this.арт.текстура("вспышка", SkillArt.круг(64), 1, 2, true);
   }

   private SkillArt.Текстура ошейник(int ступень) {
      return this.арт.текстура("ошейник" + ступень, this.мордочка(ступень, true), 2, 8, true);
   }

   private SkillArt.Текстура частицаИгры(String имя) {
      return this.арт.текстура("ч_" + имя, this.арт.картинка(class_2960.method_60656("textures/particle/" + имя + ".png")), 1, 0, false);
   }

   private void масштаб() {
      class_1041 окно = this.field_22787.method_22683();
      int PW = окно.method_4489();
      int PH = окно.method_4506();

      int s;
      for(s = 1; PW / (s + 1) >= 420 && PH / (s + 1) >= 300; ++s) {
      }

      this.s = s;
      this.W = PW / s;
      this.H = PH / s;
      this.f = (double)s / окно.method_4495();
   }

   private double[] мышь() {
      if (this.позади) {
         return new double[]{(double)-10000.0F, (double)-10000.0F};
      } else {
         class_1041 окно = this.field_22787.method_22683();
         double px = this.field_22787.field_1729.method_1603() * (double)окно.method_4489() / (double)Math.max(1, окно.method_4480());
         double py = this.field_22787.field_1729.method_1604() * (double)окно.method_4506() / (double)Math.max(1, окно.method_4507());
         return new double[]{Math.floor(px / (double)this.s), Math.floor(py / (double)this.s)};
      }
   }

   private float поТочкам(double v) {
      return (float)(Math.floor(v * (double)this.s + (double)0.5F) / (double)this.s);
   }

   private Раскладка раскладка() {
      double yT = (double)46.0F;
      double yB = (double)(this.H - 63);
      double cx = Math.floor((double)this.W / (double)2.0F);
      double cy = (yT + yB) / (double)2.0F;
      double ry = Math.min((yB - yT) / (double)2.0F, (Math.floor((double)this.W / (double)2.0F) - (double)58.0F) / Math.sin((Math.PI / 3D)));
      double rx = ry;
      double сверху = cy - ry + (double)15.0F + (double)16.0F;
      double снизу = cy + ry - (double)15.0F - (double)8.0F;
      double K = Math.max((double)1.5F, Math.min((снизу - сверху) / (double)33.0F, (ry * Math.sin((Math.PI / 3D)) - (double)15.0F - (double)12.0F) / (double)7.0F));
      int footY = (int)Math.round((сверху + снизу) / (double)2.0F + (double)16.0F * K);
      List<Место> места = new ArrayList();

      for(SkillBranches.Ветка в : SkillBranches.ВСЕ) {
         double a = Math.toRadians((double)в.угол());
         места.add(new Место(в, (int)Math.round(cx + rx * Math.sin(a)), (int)Math.round(cy - ry * Math.cos(a))));
      }

      return new Раскладка(K, (int)cx, footY, места);
   }

   private boolean надВеткой(Место м, SkillHover h, double мx, double мy) {
      int з = h.былНад ? 3 : 0;
      double пол = Math.max((double)this.field_22793.method_1727(м.ветка().название()) / (double)2.0F + (double)2.0F, (double)10.5F) + (double)з;
      return Math.hypot(мx - (double)м.x(), мy - (double)м.y()) <= (double)(19 + з) || Math.abs(мx - (double)м.x()) <= пол && мy >= (double)м.y() && мy <= (double)(м.y() + 15 + 16 + з);
   }

   private static List<Точка> кольцо(int рост) {
      Круг обводка = new Круг((double)15.5F + (double)рост);
      Круг край = new Круг((double)(18 + рост));
      List<Точка> список = new ArrayList();

      for(int py = 0; py < 48; ++py) {
         for(int px = 0; px < 48; ++px) {
            boolean наКраю = край.на(px, py);
            boolean шкала = край.внутри(px, py) && !обводка.на(px, py) && !обводка.внутри(px, py);
            if (наКраю || шкала) {
               double угол = Math.atan2((double)px + (double)0.5F - (double)24.0F, -((double)py + (double)0.5F - (double)24.0F));
               if (угол < (double)0.0F) {
                  угол += (Math.PI * 2D);
               }

               список.add(new Точка(px, py, (float)(угол / (Math.PI * 2D)), наКраю));
            }
         }
      }

      return список;
   }

   public void method_25420(class_332 g, int mouseX, int mouseY, float partialTick) {
      double q = this.открыт == Long.MIN_VALUE ? (double)1.0F : SkillHover.плавно(Math.max((double)0.0F, Math.min((double)1.0F, (double)(class_156.method_658() - this.открыт) / (double)300.0F)));
      if (!(q >= (double)1.0F) && this.field_22787.field_1687 != null) {
         class_276 мир = this.field_22787.method_1522();
         if (this.резкий == null || this.резкий.field_1482 != мир.field_1482 || this.резкий.field_1481 != мир.field_1481) {
            if (this.резкий != null) {
               this.резкий.method_1238();
            }

            this.резкий = new class_6367(мир.field_1482, мир.field_1481, false, class_310.field_1703);
         }

         g.method_51452();
         GlStateManager._glBindFramebuffer(36008, мир.field_1476);
         GlStateManager._glBindFramebuffer(36009, this.резкий.field_1476);
         GlStateManager._glBlitFrameBuffer(0, 0, мир.field_1482, мир.field_1481, 0, 0, мир.field_1482, мир.field_1481, 16384, 9728);
         this.резкий.method_1235(false);
         RenderSystem.colorMask(false, false, false, true);
         RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 1.0F);
         RenderSystem.clear(16384, class_310.field_1703);
         RenderSystem.colorMask(true, true, true, true);
         this.field_22787.field_1773.method_57796(partialTick);
         мир.method_1235(false);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(class_757::method_34543);
         RenderSystem.setShaderTexture(0, this.резкий.method_30277());
         Matrix4f м = g.method_51448().method_23760().method_23761();
         float a = (float)((double)1.0F - q);
         class_287 bb = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
         bb.method_22918(м, 0.0F, 0.0F, 0.0F).method_22913(0.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, a);
         bb.method_22918(м, 0.0F, (float)this.field_22790, 0.0F).method_22913(0.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, a);
         bb.method_22918(м, (float)this.field_22789, (float)this.field_22790, 0.0F).method_22913(1.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, a);
         bb.method_22918(м, (float)this.field_22789, 0.0F, 0.0F).method_22913(1.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, a);
         class_286.method_43433(bb.method_60800());
         g.method_51422(1.0F, 1.0F, 1.0F, (float)q);
         this.method_57735(g);
         g.method_51422(1.0F, 1.0F, 1.0F, 1.0F);
      } else {
         if (this.резкий != null) {
            this.резкий.method_1238();
            this.резкий = null;
         }

         super.method_25420(g, mouseX, mouseY, partialTick);
      }
   }

   public void method_25394(class_332 g, int mouseX, int mouseY, float partialTick) {
      long now = class_156.method_658();
      if (this.открыт == Long.MIN_VALUE) {
         this.открыт = now;
      }

      this.method_25420(g, mouseX, mouseY, partialTick);
      this.масштаб();
      Раскладка L = this.раскладка();
      double[] мышь = this.мышь();
      this.появление.кадр(now);
      double ростБори = this.появление.боря(now);

      for(Место м : L.места()) {
         this.сдвиг.put(м.ветка().id(), this.появление.кружок(м.ветка().id(), now, (double)м.x(), (double)м.y(), (double)L.cx(), (double)L.footY(), L.K() * ростБори, this.взгляд.тело()));
      }

      if (!this.позади) {
         this.повышения.кадр(now, this::старыйЗначок);
      }

      this.замокБоя(now);

      for(Место м : L.места()) {
         SkillHover h = (SkillHover)this.наведение.get(м.ветка().id());
         boolean над = !this.скрыт(м) && this.надВеткой(м, h, мышь[0], мышь[1]);
         if (заперта(м.ветка().id())) {
            if (над && !Boolean.TRUE.equals(this.надЗапертой.get(м.ветка().id()))) {
               h.дёрг = now;
               SkillSounds.звук(class_3417.field_14731, 0.35, (double)1.0F);
            }

            this.надЗапертой.put(м.ветка().id(), над);
            над = false;
         }

         this.над.put(м.ветка().id(), над);
         h.кадр(над, now, this.клип);
      }

      this.взгляд.кадр(now, мышь[0], мышь[1], (double)L.cx(), (double)L.footY(), L.K(), this.наведение.values(), this.кукла);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      class_4587 pose = g.method_51448();
      pose.method_22903();
      pose.method_22905((float)this.f, (float)this.f, 1.0F);
      int свет = (int)Math.round((double)46.0F * L.K());
      g.method_52706(McFriend.id("skills/glow"), L.cx() - свет, (int)Math.round((double)L.footY() - (double)14.0F * L.K()) - свет, 2 * свет, 2 * свет);
      int тw = (int)Math.round((double)20.0F * L.K() * ростБори);
      int тh = Math.max(2, (int)Math.round(4.4 * L.K() * ростБори));
      if (тw >= 2) {
         g.method_52706(McFriend.id("skills/shadow"), L.cx() - тw / 2, L.footY() - тh / 2, тw, тh);
      }

      for(Место м : L.места()) {
         this.частицы(pose, м, now);
      }

      for(Место м : L.места()) {
         this.кружок(g, м, now);
      }

      g.method_51452();

      for(Место м : L.места()) {
         this.значок(pose, м, now, мышь);
      }

      for(Место м : L.места()) {
         this.замокНаКружке(g, м, now);
      }

      for(Место м : L.места()) {
         this.сердцаИЗвёзды(pose, м, now);
      }

      pose.method_22903();
      pose.method_46416(0.0F, 0.0F, 300.0F);

      for(Место м : L.места()) {
         this.надписи(g, м, now);
      }

      g.method_27534(this.field_22793, this.field_22785, this.W / 2, 6, 16777215);
      int bx = (this.W - 200) / 2;
      int by = this.H - 27;
      boolean наКнопке = мышь[0] >= (double)bx && мышь[0] < (double)(bx + 200) && мышь[1] >= (double)by && мышь[1] < (double)(by + 20);
      boolean заперто = this.заперто();
      g.method_52706(заперто ? КНОПКА_НЕЛЬЗЯ : (наКнопке ? КНОПКА_НАД : КНОПКА), bx, by, 200, 20);
      g.method_27534(this.field_22793, class_5244.field_24334, bx + 100, by + 6, заперто ? 10526880 : 16777215);
      pose.method_22909();
      pose.method_22909();
      this.боря(g, L, ростБори);
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
   }

   public boolean method_25402(double mouseX, double mouseY, int кнопка) {
      if (кнопка == 0) {
         this.масштаб();
         double[] мышь = this.мышь();
         int bx = (this.W - 200) / 2;
         int by = this.H - 27;
         if (мышь[0] >= (double)bx && мышь[0] < (double)(bx + 200) && мышь[1] >= (double)by && мышь[1] < (double)(by + 20)) {
            if (this.заперто()) {
               return true;
            }

            this.field_22787.method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.0F));
            this.method_25419();
            return true;
         }

         if (!this.заперто()) {
            if (Boolean.TRUE.equals(this.над.get("fight")) && OpenSkills.бой() && !this.тёмный((SkillHover)this.наведение.get("fight"))) {
               this.позади = true;
               this.field_22787.method_1507(new FightScreen(this));
               return true;
            }

            if (Boolean.TRUE.equals(this.над.get("mine")) && !заперта("mine") && !this.тёмный((SkillHover)this.наведение.get("mine"))) {
               this.позади = true;
               this.field_22787.method_1507(new MineScreen(this));
               return true;
            }

            Branches.Ветка окно = Boolean.TRUE.equals(this.над.get("borya")) ? Branches.БОРЯ : null;
            if (окно != null) {
               this.field_22787.method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.0F));
               this.field_22787.method_1507(new BranchScreen(this, окно));
               return true;
            }
         }
      }

      return super.method_25402(mouseX, mouseY, кнопка);
   }

   private long[] тряска(SkillHover h, long now) {
      long[] т = (long[])this.тряска.computeIfAbsent(h.ветка.id(), (k) -> new long[3]);
      if (now >= h.тряскаДо) {
         т[0] = т[1] = 0L;
      } else if (now >= т[2] || т[2] - now > 17L) {
         т[0] = (long)Math.round(SkillSounds.случ((double)-1.0F, (double)1.0F));
         т[1] = (long)Math.round(SkillSounds.случ((double)-1.0F, (double)1.0F));
         т[2] = now + 17L;
      }

      return т;
   }

   private boolean скрыт(Место м) {
      double[] д = (double[])this.сдвиг.get(м.ветка().id());
      return д != null && д[2] != (double)0.0F;
   }

   private void кружок(class_332 g, Место м, long now) {
      if (!this.скрыт(м)) {
         double[] д = (double[])this.сдвиг.get(м.ветка().id());
         g.method_51448().method_22903();
         g.method_51448().method_46416(this.поТочкам((double)м.x() + д[0]) - (float)м.x(), this.поТочкам((double)м.y() + д[1]) - (float)м.y(), 0.0F);
         this.кружокНаМесте(g, м, now);
         g.method_51448().method_22909();
      }
   }

   private void кружокНаМесте(class_332 g, Место м, long now) {
      SkillBranches.Ветка в = м.ветка();
      SkillHover h = (SkillHover)this.наведение.get(в.id());
      boolean над = (Boolean)this.над.get(в.id());
      int рост = h.рост(над);
      long[] т = this.тряска(h, now);
      int x0 = м.x() - 24 + (int)т[0];
      int y0 = м.y() - 24 + (int)т[1];

      for(Точка т2 : (List)КОЛЬЦА.get(рост)) {
         int цвет = т2.край() ? (над ? -1 : -1728053248) : (т2.доля() < опыт(в) ? -16777216 | в.цвет() : 1795162112);
         g.method_25294(x0 + т2.x(), y0 + т2.y(), x0 + т2.x() + 1, y0 + т2.y() + 1, цвет);
      }

      boolean тёмный = this.тёмный(h);
      String var10000 = в.id();
      String медальон = var10000 + "_" + h.видимая() + "_" + рост;
      if (!тёмный && !this.ломка(h, now)) {
         g.method_52706(McFriend.id("skills/" + медальон), x0, y0, 48, 48);
      } else {
         this.медальонБоя(g, медальон, x0, y0, тёмный, поп(h, now), бел(h, now));
      }

      if (h.пов != null && !h.пов.разбит && now - h.пов.t0 < 690L) {
         SkillArt.Текстура тр = this.трещиныКруга(в.id(), h.пов.старая, рост, стадияТрещин(now - h.пов.t0));
         if (тр != null) {
            SkillArt.квадУмножить(g.method_51448().method_23760().method_23761(), тр, (float)x0, (float)y0, (float)(x0 + 48), (float)(y0 + 48));
         }
      }

      g.method_25300(this.field_22793, в.название(), м.x(), м.y() + 15 + 7, над ? 16777045 : (тёмный ? 9079434 : 16777215));
      if (заперта(в.id()) && Boolean.TRUE.equals(this.надЗапертой.get(в.id()))) {
         g.method_25300(this.field_22793, "Откроется позже", м.x(), м.y() + 15 + 18, 11184810);
      }

   }

   private void надписи(class_332 g, Место м, long now) {
      if (!this.скрыт(м)) {
         double[] д = (double[])this.сдвиг.get(м.ветка().id());
         g.method_51448().method_22903();
         g.method_51448().method_46416(this.поТочкам((double)м.x() + д[0]) - (float)м.x(), this.поТочкам((double)м.y() + д[1]) - (float)м.y(), 0.0F);
         this.надписиНаМесте(g, м, now);
         g.method_51448().method_22909();
      }
   }

   private void надписиНаМесте(class_332 g, Место м, long now) {
      SkillBranches.Ветка в = м.ветка();
      SkillHover h = (SkillHover)this.наведение.get(в.id());
      if (!заперта(в.id())) {
         String ls = String.valueOf(уровень(в));
         int bw = this.field_22793.method_1727(ls) + 5;
         int bx = м.x() + 5;
         int by = м.y() + 6;
         g.method_25294(bx - 1, by - 1, bx + bw + 1, by + 11, -16777216 | в.цвет());
         g.method_25294(bx, by, bx + bw, by + 10, -15987698);
         g.method_51433(this.field_22793, ls, bx + 3, by + 1, 8453920, true);
         if (очки(в) > 0) {
            int прыг = Math.sin((double)now / (double)260.0F) > (double)0.0F ? -1 : 0;
            g.method_52706(McFriend.id("skills/plus"), м.x() - 4, м.y() - 15 - 13 - h.рост((Boolean)this.над.get(в.id())) + прыг, 8, 8);
         }

      }
   }

   static boolean заперта(String id) {
      boolean var10000;
      switch (id) {
         case "mine":
            var10000 = !OpenSkills.шахта();
            break;
         case "herd":
         case "garden":
         case "friend":
            var10000 = true;
            break;
         default:
            var10000 = false;
      }

      return var10000;
   }

   private static int уровень(SkillBranches.Ветка в) {
      int var10000;
      switch (в.id()) {
         case "fight" -> var10000 = FightProgress.уровень();
         case "mine" -> var10000 = MineProgress.уровень();
         case "borya" -> var10000 = BoryaProgress.заработано();
         default -> var10000 = 0;
      }

      return var10000;
   }

   private static float опыт(SkillBranches.Ветка в) {
      float var10000;
      switch (в.id()) {
         case "fight" -> var10000 = FightProgress.доля();
         case "mine" -> var10000 = MineProgress.доля();
         case "borya" -> var10000 = BoryaProgress.доля();
         default -> var10000 = 0.0F;
      }

      return var10000;
   }

   private static int очки(SkillBranches.Ветка в) {
      int var10000;
      switch (в.id()) {
         case "fight" -> var10000 = FightProgress.очки();
         case "mine" -> var10000 = MineProgress.очки();
         case "borya" -> var10000 = BoryaProgress.очки();
         default -> var10000 = 0;
      }

      return var10000;
   }

   private SkillArt.Картинка картинкаЗначка(SkillBranches.Ступень с, int ступень) {
      if (!с.спрайт()) {
         return this.арт.картинка(class_2960.method_60656("textures/item/" + с.текстура() + ".png"));
      } else {
         return с.значок().startsWith("face_") ? this.мордочка(ступень, false) : this.арт.картинка(McFriend.id("textures/gui/sprites/skills/" + с.значок() + ".png"));
      }
   }

   private SkillArt.Картинка мордочка(int ступень, boolean толькоОшейник) {
      return (SkillArt.Картинка)this.мордочки.computeIfAbsent(ступень + (толькоОшейник ? "о" : ""), (k) -> {
         SkillArt.Картинка шкура = this.арт.картинка(McFriend.id("textures/entity/borya2.png"));
         return шкура == null ? null : new SkillArt.Картинка(64, 64, BoryaFace.нарисовать(шкура.p(), шкура.w(), ступень, new double[2][2], (double)0.0F, толькоОшейник));
      });
   }

   private SkillArt.Текстура значокПоТочкам(String ключ, SkillArt.Картинка к) {
      return к == null ? null : this.арт.текстура(ключ + "|т", к, 1, 0, false);
   }

   private SkillArt.Текстура значокКрупно(String ключ, SkillArt.Картинка к) {
      return к == null ? null : this.арт.текстура(ключ + "|к", к, Math.max(1, 128 / к.w()), 8, true);
   }

   private void значок(class_4587 pose, Место м, long now, double[] мышь) {
      if (!this.скрыт(м)) {
         double[] д = (double[])this.сдвиг.get(м.ветка().id());
         this.значокДx = д[0];
         this.значокДy = д[1];
         pose.method_22903();
         pose.method_46416((float)д[0], (float)д[1], 0.0F);
         double поп = поп((SkillHover)this.наведение.get(м.ветка().id()), now);
         if (поп != (double)1.0F) {
            pose.method_46416((float)м.x(), (float)м.y(), 0.0F);
            pose.method_22905((float)поп, (float)поп, 1.0F);
            pose.method_46416((float)(-м.x()), (float)(-м.y()), 0.0F);
         }

         this.значокНаМесте(pose, м, now, мышь);
         pose.method_22909();
      }
   }

   private void значокНаМесте(class_4587 pose, Место м, long now, double[] мышь) {
      SkillBranches.Ветка в = м.ветка();
      SkillHover h = (SkillHover)this.наведение.get(в.id());
      boolean над = (Boolean)this.над.get(в.id());
      int ступень = h.видимая();
      SkillBranches.Ступень с = (SkillBranches.Ступень)в.ступени().get(ступень - 1);
      double f = h.f(над);
      SkillHover.Повышение пов = h.пов;
      long tп = пов == null ? 2305843009213693951L : now - пов.t0;
      if (h.бой && this.клип != null && пов == null && this.мечКлипом(pose, м, h, с, ступень, над, now)) {
         this.осколкиИВспышка(pose, м, h, now);
      } else {
         boolean трещит = пов != null && tп < 690L;
         double появ = пов != null && !трещит ? Math.min((double)1.0F, (double)(tп - 690L) / (double)420.0F) : (double)1.0F;
         boolean мордаПов = h.мордочка && пов != null && (трещит || появ < (double)1.0F);
         double мас = мордаПов ? (трещит ? (double)1.0F : (double)1.0F - (double)0.25F * Math.pow((double)1.0F - появ, (double)3.0F) + 0.3 * Math.sin(Math.PI * появ) * ((double)1.0F - появ)) : (появ < (double)1.0F ? Math.max((double)0.0F, SkillHover.сПерелётом(появ)) : (double)1.0F);
         double дрожь = трещит ? 1.6 * (double)tп / (double)690.0F : (double)0.0F;
         double векоПов = !мордаПов ? (double)0.0F : (трещит ? 0.6 * SkillHover.плавно((double)tп / (double)690.0F) : (появ < 0.3 ? (double)1.0F : (double)0.0F));
         double sx0 = (double)с.dx();
         double sy0 = (double)с.dy();
         if (мордаПов && !трещит) {
            SkillBranches.Ступень было = (SkillBranches.Ступень)в.ступени().get(пов.старая - 1);
            double q = SkillHover.плавно(появ);
            sx0 = (double)было.dx() + (sx0 - (double)было.dx()) * q;
            sy0 = (double)было.dy() + (sy0 - (double)было.dy()) * q;
         }

         double sx = дрожь > (double)0.0F ? sx0 + (double)SkillSounds.случ(-дрожь, дрожь) : sx0;
         double sy = дрожь > (double)0.0F ? sy0 + (double)SkillSounds.случ(-дрожь, дрожь) : sy0;
         double пр = h.протяжка(над, now);
         double бт = h.биение(над, now);
         double кк = ((double)1.0F + h.н.протяжка() * пр) * ((double)1.0F + 0.16 * бт);
         double cx = (double)м.x() + sx;
         double cy = (double)м.y() + sy - (double)1.5F * f + (double)1.5F * пр;
         double z = (double)32.0F * ((double)1.0F + (double)0.3F * f) * мас * кк;
         double zт = (double)32.0F * ((double)1.0F + 0.1 * f) * мас;
         double сдв = (double)2.0F + (double)2.0F * f;
         double сек = (double)now / (double)1000.0F * h.н.скоростьВигла();
         double сила = h.н.силаВигла() * f;
         double wx = (double)1.2F * сила * SkillHover.шум(сек, 1.37);
         double wy = (double)1.2F * сила * SkillHover.шум(сек, 2.71);
         double dt = h.значокБыло == Long.MIN_VALUE ? (double)0.0F : (double)Math.min(100L, now - h.значокБыло);
         h.значокБыло = now;
         h.уголКирки = над ? h.уголУдара(now) : h.уголКирки * Math.pow(0.8, dt * (double)60.0F / (double)1000.0F);
         double wr = ВИГЛ_ПОВОРОТ * сила * SkillHover.шум(сек, 5.19) + h.уголКирки;
         double р = (double)1.0F + (double)0.3F * f;
         double ox = !h.удар && !h.бой ? (double)0.0F : (double)-10.0F * р;
         double oy = !h.удар && !h.бой ? (double)0.0F : (double)13.0F * р;
         boolean гладко = f > 0.001 || Math.abs(h.уголКирки) > 0.001 || бт > 0.001 || пов != null;
         SkillArt.Текстура т;
         SkillArt.Текстура тк;
         SkillArt.Текстура тень;
         if (трещит && !мордаПов) {
            SkillBranches.Ступень было = (SkillBranches.Ступень)в.ступени().get(пов.старая - 1);
            SkillArt.Картинка старый = this.картинкаЗначка(было, пов.старая);
            т = тк = this.трещиныЗначка(в.id(), в.id() + пов.старая, старый, стадияТрещин(tп));
            тень = this.значокКрупно(в.id() + пов.старая, старый);
         } else if (h.мордочка) {
            int лицо = мордаПов ? 1 : ступень;
            double веко = Math.max(h.живаяМордочка(над, мышь[0], мышь[1], (double)м.x() + this.значокДx + sx, (double)м.y() + this.значокДy + sy, f, now), векоПов);
            boolean живая = веко != (double)0.0F || h.мзр[0][0] != (double)0.0F || h.мзр[0][1] != (double)0.0F || h.мзр[1][0] != (double)0.0F || h.мзр[1][1] != (double)0.0F;
            if (живая && this.живаяМордочка(лицо, h.мзр, веко)) {
               т = this.живаяТ;
               тк = this.живаяК;
            } else {
               т = this.значокПоТочкам("borya" + лицо, this.мордочка(лицо, false));
               тк = this.значокКрупно("borya" + лицо, this.мордочка(лицо, false));
            }

            тень = this.значокКрупно("borya" + лицо, this.мордочка(лицо, false));
         } else {
            boolean тёмный = this.тёмный(h);
            String var10000 = в.id();
            String ключ = var10000 + ступень + (тёмный ? "|тёмный" : "");
            SkillArt.Картинка к = тёмный ? this.тёмныйЗначок(с, ступень) : this.картинкаЗначка(с, ступень);
            т = this.значокПоТочкам(ключ, к);
            тк = тень = this.значокКрупно(ключ, к);
         }

         if (т != null && тк != null && тень != null) {
            if (!гладко) {
               float X = this.поТочкам(cx);
               float Y = this.поТочкам(cy);
               float Xт = this.поТочкам((double)м.x() + sx + (double)2.0F);
               float Yт = this.поТочкам((double)м.y() + sy + (double)2.0F);
               Matrix4f база = pose.method_23760().method_23761();
               SkillArt.квад(база, т, Xт - 16.0F, Yт - 16.0F, Xт + 16.0F, Yт + 16.0F, 0.0F, 0.0F, 0.0F, 0.6F, false);
               SkillArt.квад(база, т, X - 16.0F, Y - 16.0F, X + 16.0F, Y + 16.0F, 1.0F, 1.0F, 1.0F, 1.0F, false);
               if (с.блеск() && !this.тёмный(h)) {
                  this.блеск(база, h, с, ступень, X - 16.0F, Y - 16.0F, X + 16.0F, Y + 16.0F, now);
               }

               this.осколкиИВспышка(pose, м, h, now);
            } else {
               float тн = (float)(0.6 - 0.15 * f);
               this.повёрнутый(pose, тень, (double)м.x() + sx + wx + сдв, (double)м.y() + sy + wy + сдв, zт, wr, ox * zт / Math.max(z, 1.0E-6), oy * zт / Math.max(z, 1.0E-6), 0.0F, 0.0F, 0.0F, тн);
               double X = cx + wx;
               double Y = cy + wy;
               if (z > (double)0.0F) {
                  this.повёрнутый(pose, тк, X, Y, z, wr, ox, oy, 1.0F, 1.0F, 1.0F, 1.0F);
                  if (мордаПов) {
                     this.ошейникПовышения(pose, h, tп, X, Y, z, wr);
                  } else if (с.блеск() && !трещит && !this.тёмный(h)) {
                     pose.method_22903();
                     pose.method_46416((float)(X + ox), (float)(Y + oy), 0.0F);
                     pose.method_22907(class_7833.field_40718.rotation((float)wr));
                     this.блеск(pose.method_23760().method_23761(), h, с, ступень, (float)(-z / (double)2.0F - ox), (float)(-z / (double)2.0F - oy), (float)(z / (double)2.0F - ox), (float)(z / (double)2.0F - oy), now);
                     pose.method_22909();
                  }
               }

               this.осколкиИВспышка(pose, м, h, now);
            }
         }
      }
   }

   private static int стадияТрещин(long tп) {
      return (int)Math.max((double)0.0F, Math.min((double)9.0F, Math.floor((double)10.0F * (double)tп / (double)690.0F)));
   }

   private SkillArt.Картинка старыйЗначок(SkillHover h) {
      int старая = h.пов.старая;
      return h.мордочка ? this.мордочка(старая, true) : this.картинкаЗначка((SkillBranches.Ступень)h.ветка.ступени().get(старая - 1), старая);
   }

   private SkillArt.Текстура трещиныЗначка(String id, String ключ, SkillArt.Картинка значок, int стадия) {
      SkillArt.Картинка ст = this.стадия(стадия);
      if (значок != null && ст != null) {
         String к = ключ + "|" + стадия;
         SkillArt.Текстура т = (SkillArt.Текстура)this.трещины.get(id);
         int крупно = Math.max(1, 128 / значок.w());
         if (т == null) {
            т = this.арт.новая(SkillArt.трещины(значок, ст), крупно, 8, true);
            this.трещины.put(id, т);
         } else if (!к.equals(this.трещиныКлюч.get("з" + id))) {
            this.арт.залить(т, SkillArt.трещины(значок, ст), крупно, 8, true);
         }

         this.трещиныКлюч.put("з" + id, к);
         return т;
      } else {
         return null;
      }
   }

   private SkillArt.Текстура трещиныКруга(String id, int старая, int рост, int стадия) {
      SkillArt.Картинка ст = this.стадия(стадия);
      SkillArt.Картинка медальон = this.арт.картинка(McFriend.id("textures/gui/sprites/skills/" + id + "_" + старая + "_" + рост + ".png"));
      if (ст != null && медальон != null) {
         String к = старая + "|" + рост + "|" + стадия;
         SkillArt.Текстура т = (SkillArt.Текстура)this.трещиныКруга.get(id);
         if (т == null) {
            т = this.арт.новая(SkillArt.трещиныКруга(ст, медальон), 1, 0, false);
            this.трещиныКруга.put(id, т);
         } else if (!к.equals(this.трещиныКлюч.get("к" + id))) {
            this.арт.залить(т, SkillArt.трещиныКруга(ст, медальон), 1, 0, false);
         }

         this.трещиныКлюч.put("к" + id, к);
         return т;
      } else {
         return null;
      }
   }

   private void ошейникПовышения(class_4587 pose, SkillHover h, long tп, double X, double Y, double z, double wr) {
      SkillHover.Повышение п = h.пов;
      double мас = (double)1.0F;
      SkillArt.Текстура т;
      if (tп < 690L) {
         if (п.старая < 2) {
            return;
         }

         т = this.трещиныЗначка("borya", "ошейник" + п.старая, this.мордочка(п.старая, true), стадияТрещин(tп));
      } else {
         т = this.ошейник(п.в);
         мас = Math.max((double)0.0F, SkillHover.сПерелётом(Math.min((double)1.0F, (double)(tп - 690L) / (double)420.0F)));
      }

      if (т != null) {
         double ox = (double)0.0F * z;
         double oy = (double)0.359375F * z;
         pose.method_22903();
         pose.method_46416((float)X, (float)Y, 0.0F);
         pose.method_22907(class_7833.field_40718.rotation((float)wr));
         pose.method_46416((float)ox, (float)oy, 0.0F);
         pose.method_22905((float)мас, (float)мас, 1.0F);
         SkillArt.квад(pose.method_23760().method_23761(), т, (float)(-z / (double)2.0F - ox), (float)(-z / (double)2.0F - oy), (float)(z / (double)2.0F - ox), (float)(z / (double)2.0F - oy), 1.0F, 1.0F, 1.0F, 1.0F, false);
         pose.method_22909();
      }
   }

   private void осколкиИВспышка(class_4587 pose, Место м, SkillHover h, long now) {
      Matrix4f база = pose.method_23760().method_23761();
      if (h.пов != null && h.пов.разбит) {
         double t = (double)(now - h.пов.t0 - 690L);
         SkillArt.Текстура в = this.вспышка();
         if (t >= (double)0.0F && t < (double)260.0F && в != null) {
            float a = (float)(0.8 * ((double)1.0F - t / (double)260.0F));
            float r = 18.5F;
            SkillArt.квад(база, в, (float)м.x() - r, (float)м.y() - r, (float)м.x() + r, (float)м.y() + r, a, a, a, a, false);
         }
      }

      List<double[]> осколки = h.осколкиКадр(now);
      SkillArt.Текстура белая = осколки.isEmpty() ? null : this.белая();

      for(double[] о : осколки) {
         float a = (float)о[2];
         int c = (int)((long)о[3]);
         float x = this.поТочкам((double)м.x() + о[0]);
         float y = this.поТочкам((double)м.y() + о[1]);
         SkillArt.квад(база, белая, x, y, x + 2.0F, y + 2.0F, (float)(c >> 16 & 255) / 255.0F * a, (float)(c >> 8 & 255) / 255.0F * a, (float)(c & 255) / 255.0F * a, a, false);
      }

   }

   private void повёрнутый(class_4587 pose, SkillArt.Текстура т, double x, double y, double z, double угол, double ox, double oy, float r, float g, float b, float a) {
      pose.method_22903();
      pose.method_46416((float)(x + ox), (float)(y + oy), 0.0F);
      pose.method_22907(class_7833.field_40718.rotation((float)угол));
      float h = (float)(z / (double)2.0F);
      SkillArt.квад(pose.method_23760().method_23761(), т, (float)((double)(-h) - ox), (float)((double)(-h) - oy), (float)((double)h - ox), (float)((double)h - oy), r * a, g * a, b * a, a, false);
      pose.method_22909();
   }

   private boolean живаяМордочка(int ступень, double[][] зр, double веко) {
      String ключ = BoryaFace.ключ(ступень, зр, веко);
      if (!ключ.equals(this.живаяКлюч)) {
         SkillArt.Картинка шкура = this.арт.картинка(McFriend.id("textures/entity/borya2.png"));
         if (шкура == null) {
            return false;
         }

         SkillArt.Картинка к = new SkillArt.Картинка(64, 64, BoryaFace.нарисовать(шкура.p(), шкура.w(), ступень, зр, веко, false));
         if (this.живаяТ == null) {
            this.живаяТ = this.арт.новая(к, 1, 0, false);
            this.живаяК = this.арт.новая(к, 2, 8, true);
         } else {
            this.арт.залить(this.живаяТ, к, 1, 0, false);
            this.арт.залить(this.живаяК, к, 2, 8, true);
         }

         this.живаяКлюч = ключ;
      }

      return true;
   }

   private void блеск(Matrix4f м, SkillHover h, SkillBranches.Ступень с, int ступень, float x0, float y0, float x1, float y1, long now) {
      if (this.текстураБлеска == null) {
         SkillArt.Картинка т = this.арт.картинка(class_2960.method_60656("textures/misc/enchanted_glint_item.png"));
         if (т == null || т.w() != т.h()) {
            return;
         }

         this.текстураБлеска = SkillArt.подготовитьБлеск(т);
         this.размерБлеска = т.w();
      }

      String var10000 = h.ветка.id();
      String ключ = var10000 + ступень;
      boolean[] маска = (boolean[])this.маски.computeIfAbsent(ключ, (k) -> {
         SkillArt.Картинка к = h.мордочка ? this.мордочка(ступень, true) : this.картинкаЗначка(с, ступень);
         return к == null ? null : SkillArt.маска32(к);
      });
      if (маска != null) {
         SkillArt.блеск(this.текстураБлеска, this.размерБлеска, маска, с.золото() ? ЗОЛОТОЙ_БЛЕСК : null, now, this.пикселиБлеска);
         SkillArt.Картинка кадр = new SkillArt.Картинка(32, 32, this.пикселиБлеска);
         SkillArt.Текстура т = (SkillArt.Текстура)this.блески.get(h.ветка.id());
         if (т == null) {
            т = this.арт.новая(кадр, 1, 0, false);
            this.блески.put(h.ветка.id(), т);
         } else {
            this.арт.залить(т, кадр, 1, 0, false);
         }

         SkillArt.квад(м, т, x0, y0, x1, y1, 1.0F, 1.0F, 1.0F, 1.0F, true);
      }
   }

   private static double[] покойМеча(Место м, SkillBranches.Ступень с) {
      double x = (double)((float)м.x() + с.dx());
      double y = (double)((float)м.y() + с.dy());
      return new double[]{x - (double)16.0F, y - (double)16.0F, x + (double)16.0F, y - (double)16.0F, x - (double)16.0F, y + (double)16.0F};
   }

   private static Matrix4f поУглам(Matrix4f база, double[] т, double dx, double dy) {
      return (new Matrix4f(база)).mul(new Matrix4f((float)(т[2] - т[0]), (float)(т[3] - т[1]), 0.0F, 0.0F, (float)(т[4] - т[0]), (float)(т[5] - т[1]), 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, (float)(т[0] + dx), (float)(т[1] + dy), 0.0F, 1.0F));
   }

   private boolean мечКлипом(class_4587 pose, Место м, SkillHover h, SkillBranches.Ступень с, int ступень, boolean над, long now) {
      SkillClip к = this.клип;
      SkillHover.МечКадр мк = h.мечКадр(над, now, к, (double)м.x(), (double)м.y(), покойМеча(м, с));
      if (мк == null) {
         return false;
      } else {
         double[] т = мк.т();
         boolean тёмный = this.тёмный(h);
         String var10000 = h.ветка.id();
         String ключ = var10000 + ступень + (тёмный ? "|тёмный" : "");
         SkillArt.Текстура тк = this.значокКрупно(ключ, тёмный ? this.тёмныйЗначок(с, ступень) : this.картинкаЗначка(с, ступень));
         if (тк == null) {
            return false;
         } else {
            double tн = мк.tн();
            double сд = (double)2.0F + (double)2.0F * tн;
            Matrix4f база = pose.method_23760().method_23761();
            float тень = (float)((0.6 - 0.15 * tн) * мк.прозр());
            float п = (float)мк.прозр();
            SkillArt.квад(поУглам(база, т, сд, сд), тк, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, тень, false);
            if (к.под) {
               this.эффектКлипа(база, м, h, now);
            }

            Matrix4f мм = поУглам(база, т, (double)0.0F, (double)0.0F);
            SkillArt.квад(мм, тк, 0.0F, 0.0F, 1.0F, 1.0F, п, п, п, п, false);
            if (с.блеск() && !тёмный) {
               this.блеск(мм, h, с, ступень, 0.0F, 0.0F, 1.0F, 1.0F, now);
            }

            return true;
         }
      }
   }

   private void эффектКлипа(Matrix4f база, Место м, SkillHover h, long now) {
      if (h.клипНачало != Long.MIN_VALUE && !h.клипНазад && h.слеш) {
         SkillClip к = this.клип;
         int i = h.кадрКлипа(now, к);
         if (i >= 0 && i < к.кадров && к.эффект[i]) {
            SkillArt.Текстура т = this.слеш(i);
            if (т != null) {
               SkillArt.квад(база, т, (float)м.x() + к.эx, (float)м.y() + к.эy, (float)м.x() + к.эx + к.эw, (float)м.y() + к.эy + к.эh, 1.0F, 1.0F, 1.0F, 1.0F, false);
            }

            h.эффектКадр = now;
         }
      }
   }

   private void замокБоя(long now) {
      SkillHover h = (SkillHover)this.наведение.get("fight");
      if (h != null) {
         if (!OpenSkills.бой()) {
            FightProgress.замокСломан(false);
            h.замок = SkillHover.Замок.ЗАПЕРТ;
            h.сломан = Long.MIN_VALUE;
         } else {
            if (h.сломан != Long.MIN_VALUE && !FightProgress.замокСломан()) {
               FightProgress.замокСломан(true);
            }

            if (FightProgress.замокСломан()) {
               h.замок = SkillHover.Замок.НЕТ;
            } else {
               h.замок = SkillHover.Замок.ЛОМАЕТСЯ;
               if (!h.сам && h.клипНачало == Long.MIN_VALUE && !h.клипНазад && h.пов == null && this.клип != null && !this.повышения.занят() && this.появление.встали(now)) {
                  h.клипСам(now);
               }

            }
         }
      }
   }

   private boolean тёмный(SkillHover h) {
      return h.бой && h.замок != SkillHover.Замок.НЕТ && h.сломан == Long.MIN_VALUE || заперта(h.ветка.id());
   }

   private boolean ломка(SkillHover h, long now) {
      return h.бой && h.сломан != Long.MIN_VALUE && now - h.сломан < 900L;
   }

   private static double поп(SkillHover h, long now) {
      if (h != null && h.бой && h.сломан != Long.MIN_VALUE) {
         double τ = (double)(now - h.сломан);
         double п = τ < (double)70.0F ? (double)1.0F + 0.16 * ((double)1.0F - Math.pow((double)1.0F - τ / (double)70.0F, (double)2.0F)) : (double)1.0F + FightScreen.качание((τ - (double)70.0F) / (double)1000.0F, 0.16, (double)9.0F, 24.1660973353061);
         return Math.abs(п - (double)1.0F) < 0.004 ? (double)1.0F : п;
      } else {
         return (double)1.0F;
      }
   }

   private static double бел(SkillHover h, long now) {
      if (h != null && h.бой && h.сломан != Long.MIN_VALUE) {
         double τ = (double)(now - h.сломан);
         return τ < (double)260.0F ? 0.9 * Math.pow((double)1.0F - τ / (double)260.0F, (double)2.0F) : (double)0.0F;
      } else {
         return (double)0.0F;
      }
   }

   private void медальонБоя(class_332 g, String имя, int x0, int y0, boolean тёмный, double поп, double бел) {
      SkillArt.Картинка к = this.арт.картинка(McFriend.id("textures/gui/sprites/skills/" + имя + ".png"));
      if (к != null) {
         SkillArt.Текстура т = тёмный ? this.арт.текстура(имя + "|тёмный", (SkillArt.Картинка)this.тусклые.computeIfAbsent(имя, (и) -> SkillArt.тусклее(к, 0.45, 0.35)), 1, 0, false) : this.арт.текстура(имя + "|т", к, 1, 0, false);
         class_4587 pose = g.method_51448();
         pose.method_22903();
         float cx = (float)x0 + 24.0F;
         float cy = (float)y0 + 24.0F;
         pose.method_46416(cx, cy, 0.0F);
         pose.method_22905((float)поп, (float)поп, 1.0F);
         pose.method_46416(-cx, -cy, 0.0F);
         SkillArt.квад(pose.method_23760().method_23761(), т, (float)x0, (float)y0, (float)(x0 + 48), (float)(y0 + 48), 1.0F, 1.0F, 1.0F, 1.0F, false);
         if (бел > (double)0.0F) {
            SkillArt.Текстура б = this.арт.текстура(имя + "|белый", SkillArt.белая(к), 1, 0, false);
            float a = (float)бел;
            SkillArt.квад(pose.method_23760().method_23761(), б, (float)x0, (float)y0, (float)(x0 + 48), (float)(y0 + 48), a, a, a, a, false);
         }

         pose.method_22909();
      }
   }

   private SkillArt.Картинка тёмныйЗначок(SkillBranches.Ступень с, int ступень) {
      SkillArt.Картинка к = this.картинкаЗначка(с, ступень);
      return к == null ? null : (SkillArt.Картинка)this.тусклые.computeIfAbsent("значок" + с.значок() + ступень, (и) -> SkillArt.тусклее(к, 0.45, 0.45));
   }

   private void замокНаКружке(class_332 g, Место м, long now) {
      SkillHover h = (SkillHover)this.наведение.get(м.ветка().id());
      boolean замок = this.тёмный(h);
      boolean ломка = this.ломка(h, now);
      if ((замок || ломка) && !this.скрыт(м)) {
         double[] д = (double[])this.сдвиг.get(м.ветка().id());
         class_4587 pose = g.method_51448();
         pose.method_22903();
         pose.method_46416(this.поТочкам((double)м.x() + д[0]) - (float)м.x(), this.поТочкам((double)м.y() + д[1]) - (float)м.y(), 0.0F);
         int cx = м.x();
         int cy = м.y();
         g.method_51452();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         if (замок) {
            int dx = 0;
            int dy = 0;
            if (h.дёрг != Long.MIN_VALUE && now - h.дёрг < 300L) {
               double тд = (double)(now - h.дёрг);
               double a = (double)1.5F * ((double)1.0F - тд / (double)300.0F);
               dx = (int)Math.round(a * Math.sin(тд * 0.11));
               dy = (int)Math.round(a * 0.6 * Math.cos(тд * 0.17));
            }

            RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, 0.7F);
            g.method_52706(ЗАМОК, cx - 4 + dx, cy - 6 + dy, 10, 14);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            g.method_52706(ЗАМОК, cx - 5 + dx, cy - 7 + dy, 10, 14);
         }

         if (ломка) {
            double τв = (double)(now - h.сломан);
            double τ = τв / (double)1000.0F;
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)(τв < (double)600.0F ? (double)1.0F : Math.max((double)0.0F, (double)1.0F - (τв - (double)600.0F) / (double)300.0F)));

            for(double[] о : ОСКОЛКИ_ЗАМКА) {
               pose.method_22903();
               pose.method_46416(this.поТочкам((double)cx + о[2] + о[4] * τ), this.поТочкам((double)cy + о[3] + о[5] * τ + (double)450.0F * τ * τ), 0.0F);
               g.method_52708(ЗАМОК, 10, 14, (int)о[0], (int)о[1], 0, 0, 2, 2);
               pose.method_22909();
            }

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            SkillArt.Текстура белая = this.белая();

            for(double[] и : ИСКРЫ_ЗАМКА) {
               if (!(τв > и[4])) {
                  double q = τв / и[4];
                  float a = (float)(q < 0.7 ? (double)1.0F : Math.max((double)0.0F, (double)1.0F - (q - 0.7) / 0.3));
                  float x = this.поТочкам((double)cx + и[0] + и[2] * τ);
                  float y = this.поТочкам((double)cy + и[1] + и[3] * τ + (double)450.0F * τ * τ);
                  int c = (int)и[6];
                  SkillArt.квад(pose.method_23760().method_23761(), белая, x, y, x + (float)и[5], y + (float)и[5], (float)(c >> 16 & 255) / 255.0F * a, (float)(c >> 8 & 255) / 255.0F * a, (float)(c & 255) / 255.0F * a, a, false);
               }
            }
         }

         pose.method_22909();
      }
   }

   private void частицы(class_4587 pose, Место м, long now) {
      SkillHover h = (SkillHover)this.наведение.get(м.ветка().id());
      Matrix4f база = pose.method_23760().method_23761();

      for(SkillHover.Видна в : h.частицыКадр(now)) {
         SkillHover.Частица ч = в.ч();
         float a = (float)в.a();
         SkillArt.Текстура т = ч.куб ? this.кубик(ч.имя) : this.предмет(ч.имя);
         float x = this.поТочкам((double)м.x() + в.x() - (double)8.0F);
         float y = this.поТочкам((double)м.y() + в.y() - (double)8.0F);
         if (т != null) {
            SkillArt.квад(база, т, x, y, x + 16.0F, y + 16.0F, a, a, a, a, false);
         }
      }

   }

   private void сердцаИЗвёзды(class_4587 pose, Место м, long now) {
      SkillHover h = (SkillHover)this.наведение.get(м.ветка().id());
      Matrix4f база = pose.method_23760().method_23761();
      List<double[]> сердца = h.сердцаКадр(now);
      if (!сердца.isEmpty()) {
         SkillArt.Текстура т = this.частицаИгры("heart");

         for(double[] с : сердца) {
            float a = (float)с[2];
            float x = this.поТочкам((double)м.x() + с[0] - (double)4.0F);
            float y = this.поТочкам((double)м.y() + с[1] - (double)4.0F);
            if (т != null) {
               SkillArt.квад(база, т, x, y, x + 8.0F, y + 8.0F, a, a, a, a, false);
            }
         }
      }

      if (h.бой && this.клип != null && h.клипНачало != Long.MIN_VALUE && h.эффектКадр != now) {
         this.эффектКлипа(база, м, h, now);
      }

      List<double[]> звёзды = h.звёздыКадр(now);
      if (!звёзды.isEmpty()) {
         SkillArt.Текстура т = this.частицаИгры("critical_hit");

         for(double[] з : звёзды) {
            float a = (float)з[2];
            float x = this.поТочкам((double)м.x() + з[0] - (double)4.0F);
            float y = this.поТочкам((double)м.y() + з[1] - (double)4.0F);
            if (т != null) {
               SkillArt.квад(база, т, x, y, x + 8.0F, y + 8.0F, a, a, a, a, false);
            }
         }
      }

   }

   private BoryaEntity свойБоря() {
      if (this.боря == null && this.field_22787.field_1687 != null) {
         this.боря = (BoryaEntity)ModEntities.BORYA.method_5883(this.field_22787.field_1687);
         if (this.боря != null) {
            this.боря.eyes().кукла(this.кукла);
         }
      }

      if (this.боря != null) {
         this.боря.field_6012 = (int)(class_156.method_658() / 50L);
         float тело = (float)((double)180.0F - this.взгляд.тело());
         float голова = (float)((double)180.0F - this.взгляд.голова());
         float наклон = (float)(-this.взгляд.наклон());
         this.боря.field_6283 = this.боря.field_6220 = тело;
         this.боря.method_36456(тело);
         this.боря.field_5982 = тело;
         this.боря.field_6241 = this.боря.field_6259 = голова;
         this.боря.method_36457(наклон);
         this.боря.field_6004 = наклон;
      }

      return this.боря;
   }

   private void боря(class_332 g, Раскладка L, double рост) {
      BoryaEntity боря = this.свойБоря();
      if (боря != null && !(L.K() * рост * (double)this.s < 0.05)) {
         float K = (float)L.K();
         float x0 = (float)((double)((float)L.cx() - 13.0F * K) * this.f);
         float x1 = (float)((double)((float)L.cx() + 13.0F * K) * this.f);
         float y0 = (float)((double)((float)L.footY() - 37.0F * K) * this.f);
         float y1 = (float)((double)((float)L.footY() + 3.0F * K) * this.f);
         double масштабИгры = this.field_22787.method_22683().method_4495();
         int tw = Math.max(1, (int)Math.ceil((double)(x1 - x0) * масштабИгры * (double)3.0F));
         int th = Math.max(1, (int)Math.ceil((double)(y1 - y0) * масштабИгры * (double)3.0F));
         if (this.слой == null || this.слой.field_1482 != tw || this.слой.field_1481 != th) {
            if (this.слой != null) {
               this.слой.method_1238();
            }

            this.слой = new class_6367(tw, th, true, class_310.field_1703);
         }

         g.method_51452();
         Matrix4f проекция = new Matrix4f(RenderSystem.getProjectionMatrix());
         class_8251 сортировка = RenderSystem.getVertexSorting();
         this.слой.method_1236(0.0F, 0.0F, 0.0F, 0.0F);
         this.слой.method_1230(class_310.field_1703);
         this.слой.method_1235(true);
         RenderSystem.setProjectionMatrix((new Matrix4f()).setOrtho(x0, x1, y1, y0, 1000.0F, 21000.0F), class_8251.field_43361);
         RenderSystem.defaultBlendFunc();

         try {
            g.method_51448().method_22903();
            g.method_51448().method_22905((float)this.f, (float)this.f, 1.0F);
            class_490.method_48472(g, (float)L.cx(), (float)L.footY(), (float)((double)(16.0F * K) * рост), new Vector3f(), (new Quaternionf()).rotateZ((float)Math.PI), new Quaternionf(), боря);
            g.method_51448().method_22909();
         } finally {
            this.field_22787.method_1522().method_1235(true);
            RenderSystem.setProjectionMatrix(проекция, сортировка);
         }

         RenderSystem.bindTexture(this.слой.method_30277());
         GL30.glGenerateMipmap(3553);
         GL11.glTexParameteri(3553, 10241, 9987);
         GL11.glTexParameteri(3553, 10240, 9729);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(class_4535.ONE, class_4534.ONE_MINUS_SRC_ALPHA);
         RenderSystem.setShader(class_757::method_34542);
         RenderSystem.setShaderTexture(0, this.слой.method_30277());
         g.method_51448().method_22903();
         g.method_51448().method_46416(0.0F, 0.0F, 400.0F);
         Matrix4f м = g.method_51448().method_23760().method_23761();
         class_287 bb = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1585);
         bb.method_22918(м, x0, y0, 0.0F).method_22913(0.0F, 1.0F);
         bb.method_22918(м, x0, y1, 0.0F).method_22913(0.0F, 0.0F);
         bb.method_22918(м, x1, y1, 0.0F).method_22913(1.0F, 0.0F);
         bb.method_22918(м, x1, y0, 0.0F).method_22913(1.0F, 1.0F);
         class_286.method_43433(bb.method_60800());
         g.method_51448().method_22909();
         RenderSystem.defaultBlendFunc();
      }
   }

   public void method_49589() {
      this.позади = false;
   }

   void отпустить() {
      this.позади = false;
      this.method_25432();
   }

   public void method_25432() {
      if (!this.позади) {
         if (this.слой != null) {
            this.слой.method_1238();
            this.слой = null;
         }

         if (this.резкий != null) {
            this.резкий.method_1238();
            this.резкий = null;
         }

         if (this.арт != null) {
            this.арт.close();
            this.арт = null;
         }

         this.живаяТ = this.живаяК = null;
         this.живаяКлюч = null;
         this.блески.clear();
         this.трещины.clear();
         this.трещиныКруга.clear();
         this.трещиныКлюч.clear();
         super.method_25432();
      }
   }

   static {
      FightScreen.Случай с = new FightScreen.Случай((double)12345.0F);

      for(int j = 0; j < 7; ++j) {
         for(int i = 0; i < 5; ++i) {
            if (ЗАМОК_КЛЕТКИ[j].charAt(i) == '#') {
               double xx = (double)(2 * i);
               double y = (double)(2 * j);
               double dx = xx + (double)1.0F - (double)5.0F;
               double dy = y + (double)1.0F - (double)7.0F;
               double дл = Math.hypot(dx, dy);
               double ск = (double)40.0F + (double)50.0F * с.next();
               дл = дл == (double)0.0F ? (double)1.0F : дл;
               ОСКОЛКИ_ЗАМКА.add(new double[]{xx, y, xx - (double)5.0F, y - (double)7.0F, dx / дл * ск + (double)25.0F + (с.next() - (double)0.5F) * (double)30.0F, dy / дл * ск * (double)0.5F - (double)90.0F - (double)60.0F * с.next()});
            }
         }
      }

      int[] ЦВ = new int[]{-1, -7859, -3168};

      for(int i = 0; i < 12; ++i) {
         double у = ((double)-200.0F + (double)220.0F * ((double)i + с.next()) / (double)12.0F) * Math.PI / (double)180.0F;
         double ск = (double)55.0F + (double)50.0F * с.next();
         ИСКРЫ_ЗАМКА.add(new double[]{(double)13.0F * Math.cos(у), (double)13.0F * Math.sin(у), Math.cos(у) * ск, Math.sin(у) * ск - (double)50.0F - (double)60.0F * с.next(), (double)520.0F + (double)240.0F * с.next(), с.next() < 0.7 ? (double)2.0F : (double)1.0F, (double)ЦВ[i % 3]});
      }

   }

   @Environment(EnvType.CLIENT)
   private static record Место(SkillBranches.Ветка ветка, int x, int y) {
   }

   @Environment(EnvType.CLIENT)
   private static record Раскладка(double K, int cx, int footY, List<Место> места) {
   }

   @Environment(EnvType.CLIENT)
   private static final class Круг {
      private final Set<Long> на = new HashSet();
      private final Map<Integer, int[]> ряды = new HashMap();

      Круг(double ρ) {
         int x = 0;

         while(true) {
            int y = (int)Math.round(Math.sqrt(Math.max((double)0.0F, ρ * ρ - ((double)x + (double)0.5F) * ((double)x + (double)0.5F))) - (double)0.5F);
            if (x > y) {
               return;
            }

            for(int[] ab : new int[][]{{x, y}, {y, x}}) {
               this.точка(24 + ab[0], 24 + ab[1]);
               this.точка(23 - ab[0], 24 + ab[1]);
               this.точка(24 + ab[0], 23 - ab[1]);
               this.точка(23 - ab[0], 23 - ab[1]);
            }

            ++x;
         }
      }

      private static long ключ(int x, int y) {
         return (long)x << 32 ^ (long)y & 4294967295L;
      }

      private void точка(int x, int y) {
         this.на.add(ключ(x, y));
         int[] r = (int[])this.ряды.computeIfAbsent(y, (k) -> new int[]{x, x});
         r[0] = Math.min(r[0], x);
         r[1] = Math.max(r[1], x);
      }

      boolean на(int x, int y) {
         return this.на.contains(ключ(x, y));
      }

      boolean внутри(int x, int y) {
         int[] r = (int[])this.ряды.get(y);
         return r != null && x > r[0] && x < r[1] && !this.на(x, y);
      }
   }

   @Environment(EnvType.CLIENT)
   private static record Точка(int x, int y, float доля, boolean край) {
   }
}
