package net.donila.friend.fabric.debug;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Spots;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2321;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3138;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_5819;
import net.minecraft.class_6880;
import net.minecraft.class_7733;
import net.minecraft.class_7924;
import net.minecraft.class_9300;
import net.minecraft.class_9334;

public final class BoryaCommand {
   private static final int ДАЛЬ_НЕ_БОЛЬШЕ = 64;
   private static final int ПО_ВЫСОТЕ = 12;
   private static final float РАЗБРОС_ГРАДУСОВ = 30.0F;
   private static final int РАЗБРОС_БЛОКОВ = 3;
   private static final int ЖРЕБИЕВ = 24;
   private static final double НЕ_ВПЛОТНУЮ = (double)1.5F;
   private static final boolean ДЛЯ_РЕБЯТ = BoryaCommand.class.getClassLoader().getResource("mcfriend-dlya-rebyat.txt") != null;

   private BoryaCommand() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("боря").requires((кто) -> ДЛЯ_РЕБЯТ || кто.method_9259(2))).then(class_2170.method_9247("очнись").executes((c) -> очнись((class_2168)c.getSource())))).then(((LiteralArgumentBuilder)class_2170.method_9247("моб").requires((кто) -> кто.method_9259(2))).then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)места(class_2170.method_9244("кто", class_7733.method_45603(registry, class_7924.field_41266)).suggests(class_2321.field_10935), false)).then(слово("дома", false, Где.ДОМА))).then(места(class_2170.method_9244("блоков", IntegerArgumentType.integer(1, 64)), true))))));
   }

   private static <T extends ArgumentBuilder<class_2168, T>> T места(T узел, boolean сЧислом) {
      return (T)узел.executes((c) -> моб(c, сЧислом, Где.ПЕРЕД, false)).then(class_2170.method_9247("шлем").executes((c) -> моб(c, сЧислом, Где.ПЕРЕД, true))).then(слово("сзади", сЧислом, Где.СЗАДИ)).then(class_2170.method_9247("от").then(слово("тебя", сЧислом, Где.ОТ_ТЕБЯ))).then(class_2170.method_9247("за").then(слово("тобой", сЧислом, Где.ЗА_ТОБОЙ))).then(class_2170.method_9247("у").then(слово("тебя", сЧислом, Где.У_ТЕБЯ)));
   }

   private static LiteralArgumentBuilder<class_2168> слово(String слово, boolean сЧислом, Где где) {
      return (LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(слово).executes((c) -> моб(c, сЧислом, где, false))).then(class_2170.method_9247("шлем").executes((c) -> моб(c, сЧислом, где, true)));
   }

   private static int очнись(class_2168 откуда) {
      int сколько = 0;

      for(class_3218 мир : откуда.method_9211().method_3738()) {
         for(BoryaEntity боря : мир.method_18198(ModEntities.BORYA, BoryaEntity::погиб)) {
            боря.очнуться();
            ++сколько;
         }
      }

      откуда.method_9226(() -> class_2561.method_43470(сколько == 0 ? "Боря и так в сознании" : "Боря очнулся"), false);
      return сколько;
   }

   private static int моб(CommandContext<class_2168> c, boolean сЧислом, Где где, boolean шлем) throws CommandSyntaxException {
      class_2168 откуда = (class_2168)c.getSource();
      class_6880.class_6883<class_1299<?>> кто = class_7733.method_45610(c, "кто");
      int блоков = сЧислом ? IntegerArgumentType.getInteger(c, "блоков") : где.даль;
      class_3218 мир = откуда.method_9225();
      class_243 я = откуда.method_9222();
      BoryaEntity боря = null;

      for(BoryaEntity любой : мир.method_18198(ModEntities.BORYA, (всякий) -> true)) {
         if (боря == null || любой.method_5707(я) < боря.method_5707(я)) {
            боря = любой;
         }
      }

      if (боря == null) {
         откуда.method_9213(class_2561.method_43470("Бори в этом мире нет"));
         return 0;
      } else if (где == Где.ДОМА && боря.дом().дом() == null) {
         откуда.method_9213(class_2561.method_43470("У Бори нет дома"));
         return 0;
      } else {
         double рост = (double)((class_1299)кто.comp_349()).method_18386().comp_2186();
         class_5819 жребий = мир.method_8409();
         class_2338 ноги = где == Где.ДОМА ? вДоме(мир, боря, рост, жребий) : снаружи(откуда, боря, где, блоков, рост, жребий);
         if (ноги == null) {
            откуда.method_9213(class_2561.method_43470(где == Где.ДОМА ? "В доме Бори негде встать" : "Там негде встать: поверни Борю или поставь ближе"));
            return 0;
         } else {
            class_1297 моб = class_3138.method_48758(откуда, кто, class_243.method_24955(ноги), new class_2487(), true);
            boolean вШлеме = шлем && моб instanceof class_1308;
            if (вШлеме) {
               class_1799 каска = new class_1799(class_1802.field_8267);
               каска.method_57379(class_9334.field_49630, new class_9300(false));
               ((class_1308)моб).method_5673(class_1304.field_6169, каска);
               ((class_1308)моб).method_5946(class_1304.field_6169, 0.0F);
            }

            class_243 от = где.отТебя() ? я : боря.method_19538();
            long вышло = Math.round(Math.hypot(моб.method_23317() - от.field_1352, моб.method_23321() - от.field_1350));
            String сказать = (где == Где.ДОМА ? ", " : ", " + вышло + " бл. ") + где.словами + (вШлеме ? ", в шлеме" : "");
            откуда.method_9226(() -> class_2561.method_43470("Поставил: ").method_10852(моб.method_5476()).method_27693(сказать), false);
            return 1;
         }
      }
   }

   private static class_2338 снаружи(class_2168 откуда, BoryaEntity боря, Где где, int блоков, double рост, class_5819 жребий) {
      class_3218 мир = откуда.method_9225();
      class_243 я = откуда.method_9222();
      class_243 середина = где.отТебя() ? я : боря.method_19538();
      float var10000;
      switch (где.ordinal()) {
         case 1 -> var10000 = боря.field_6283 + 180.0F;
         case 2 -> var10000 = Math.hypot(боря.method_23317() - я.field_1352, боря.method_23321() - я.field_1350) < (double)0.5F ? боря.field_6283 : (float)Math.toDegrees(Math.atan2(-(боря.method_23317() - я.field_1352), боря.method_23321() - я.field_1350));
         case 3 -> var10000 = откуда.method_9210().field_1342 + 180.0F;
         case 4 -> var10000 = жребий.method_43057() * 360.0F;
         default -> var10000 = боря.field_6283;
      }

      float курс = var10000;
      int разброс = Math.min(3, блоков / 3);

      for(int раз = 0; раз < 24; ++раз) {
         float угол = где == Где.У_ТЕБЯ ? жребий.method_43057() * 360.0F : курс + (жребий.method_43057() * 2.0F - 1.0F) * 30.0F;
         int даль = Math.max(1, блоков + жребий.method_43048(2 * разброс + 1) - разброс);
         class_2338 ноги = встать(мир, середина, угол, даль, рост);
         if (ноги != null && неВплотную(ноги, боря, я)) {
            return ноги;
         }
      }

      for(int даль = блоков - 1; даль >= Math.max(1, (блоков + 1) / 2); --даль) {
         class_2338 ноги = встать(мир, середина, курс, даль, рост);
         if (ноги != null && неВплотную(ноги, боря, я)) {
            return ноги;
         }
      }

      return null;
   }

   private static class_2338 встать(class_3218 мир, class_243 середина, float курс, int даль, double рост) {
      float угол = курс * ((float)Math.PI / 180F);
      return Spots.ground(мир, class_3532.method_15357(середина.field_1352 - (double)(class_3532.method_15374(угол) * (float)даль)), class_3532.method_15357(середина.field_1350 + (double)(class_3532.method_15362(угол) * (float)даль)), class_3532.method_15357(середина.field_1351), 12, 12, рост);
   }

   private static boolean неВплотную(class_2338 ноги, BoryaEntity боря, class_243 я) {
      class_243 тут = class_243.method_24955(ноги);
      return Math.hypot(тут.field_1352 - боря.method_23317(), тут.field_1350 - боря.method_23321()) >= (double)1.5F && Math.hypot(тут.field_1352 - я.field_1352, тут.field_1350 - я.field_1350) >= (double)1.5F;
   }

   private static class_2338 вДоме(class_3218 мир, BoryaEntity боря, double рост, class_5819 жребий) {
      List<class_2338> места = new ArrayList(Burrow.местаДома(боря, мир, Double.MAX_VALUE));
      места.removeIf((p) -> Math.hypot((double)p.method_10263() + (double)0.5F - боря.method_23317(), (double)p.method_10260() + (double)0.5F - боря.method_23321()) < (double)1.5F || Spots.ground(мир, p.method_10263(), p.method_10260(), p.method_10264(), 0, 0, рост) == null);
      return места.isEmpty() ? null : (class_2338)места.get(жребий.method_43048(места.size()));
   }

   private static enum Где {
      ПЕРЕД("перед Борей", 20),
      СЗАДИ("за спиной у Бори", 20),
      ОТ_ТЕБЯ("за Борей, с дальней от тебя стороны", 10),
      ЗА_ТОБОЙ("у тебя за спиной", 10),
      У_ТЕБЯ("рядом с тобой", 3),
      ДОМА("в доме Бори", 0);

      final String словами;
      final int даль;

      private Где(String словами, int даль) {
         this.словами = словами;
         this.даль = даль;
      }

      boolean отТебя() {
         return this == ЗА_ТОБОЙ || this == У_ТЕБЯ;
      }

      // $FF: synthetic method
      private static Где[] $values() {
         return new Где[]{ПЕРЕД, СЗАДИ, ОТ_ТЕБЯ, ЗА_ТОБОЙ, У_ТЕБЯ, ДОМА};
      }
   }
}
