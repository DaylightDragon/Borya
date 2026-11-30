package net.donila.friend.fabric.debug;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2561;

public final class SkillsCommand {
   private SkillsCommand() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("навыки").requires((кто) -> кто.method_9259(2))).then(((LiteralArgumentBuilder)class_2170.method_9247("уровень").executes((c) -> уровни((class_2168)c.getSource(), 1))).then(class_2170.method_9244("сколько", IntegerArgumentType.integer(1, 100)).executes((c) -> уровни((class_2168)c.getSource(), IntegerArgumentType.getInteger(c, "сколько")))))).then(class_2170.method_9247("сброс").executes((c) -> {
            FightProgress.сброс();
            return сказать((class_2168)c.getSource());
         }))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("шахта").then(((LiteralArgumentBuilder)class_2170.method_9247("уровень").executes((c) -> уровниШахты((class_2168)c.getSource(), 1))).then(class_2170.method_9244("сколько", IntegerArgumentType.integer(1, 100)).executes((c) -> уровниШахты((class_2168)c.getSource(), IntegerArgumentType.getInteger(c, "сколько")))))).then(class_2170.method_9247("опыт").then(class_2170.method_9244("сколько", IntegerArgumentType.integer(1, 100000)).executes((c) -> {
            MineProgress.добавитьОпыт(IntegerArgumentType.getInteger(c, "сколько"));
            return сказатьШахта((class_2168)c.getSource());
         })))).then(class_2170.method_9247("сброс").executes((c) -> {
            MineProgress.сброс();
            return сказатьШахта((class_2168)c.getSource());
         })))));
   }

   private static int уровни(class_2168 откуда, int сколько) {
      for(int i = 0; i < сколько; ++i) {
         FightProgress.плюсУровень();
      }

      return сказать(откуда);
   }

   private static int сказать(class_2168 откуда) {
      откуда.method_9226(() -> {
         int var10000 = FightProgress.уровень();
         return class_2561.method_43470("Бой: уровень " + var10000 + ", очков " + FightProgress.очки());
      }, false);
      return 1;
   }

   private static int уровниШахты(class_2168 откуда, int сколько) {
      for(int i = 0; i < сколько; ++i) {
         MineProgress.плюсУровень();
      }

      return сказатьШахта(откуда);
   }

   private static int сказатьШахта(class_2168 откуда) {
      откуда.method_9226(() -> {
         int var10000 = MineProgress.уровень();
         return class_2561.method_43470("Шахта: уровень " + var10000 + ", очков " + MineProgress.очки() + ", опыт " + MineProgress.опыт() + " из " + MineProgress.нужноОпыта());
      }, false);
      return 1;
   }
}
