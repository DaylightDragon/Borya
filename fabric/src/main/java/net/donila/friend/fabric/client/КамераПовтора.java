package net.donila.friend.fabric.client;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public final class КамераПовтора {
   private static boolean вкл;
   private static double даль = (double)6.0F;

   private КамераПовтора() {
   }

   public static void init() {
      ClientCommandRegistrationCallback.EVENT.register((ClientCommandRegistrationCallback)(команды, среда) -> команды.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("камера").executes((с) -> {
            вкл = !вкл;
            ((FabricClientCommandSource)с.getSource()).sendFeedback(class_2561.method_43470(вкл ? "Камера за Ходоком: вкл, " + (int)даль + " бл. Режим наблюдателя: /gamemode spectator" : "Камера за Ходоком: выкл"));
            return 1;
         })).then(ClientCommandManager.argument("даль", DoubleArgumentType.doubleArg((double)2.0F, (double)40.0F)).executes((с) -> {
            даль = DoubleArgumentType.getDouble(с, "даль");
            вкл = true;
            ((FabricClientCommandSource)с.getSource()).sendFeedback(class_2561.method_43470("Камера за Ходоком: вкл, " + (int)даль + " бл"));
            return 1;
         }))));
      ClientTickEvents.END_CLIENT_TICK.register(КамераПовтора::тик);
   }

   private static void тик(class_310 mc) {
      if (вкл && mc.field_1724 != null && mc.field_1687 != null) {
         class_1297 актёр = null;
         double ближе = Double.MAX_VALUE;

         for(class_1297 e : mc.field_1687.method_18112()) {
            if (e instanceof WalkerEntity && !(e instanceof BoryaEntity)) {
               double д = e.method_5858(mc.field_1724);
               if (д < ближе) {
                  ближе = д;
                  актёр = e;
               }
            }
         }

         if (актёр != null) {
            class_243 середина = актёр.method_19538().method_1031((double)0.0F, (double)актёр.method_17682() * 0.8, (double)0.0F);
            class_243 глаза = середина.method_1020(mc.field_1724.method_5720().method_1021(даль));
            mc.field_1724.method_5814(глаза.field_1352, глаза.field_1351 - (double)mc.field_1724.method_5751(), глаза.field_1350);
            mc.field_1724.method_18799(class_243.field_1353);
         }
      }
   }
}
