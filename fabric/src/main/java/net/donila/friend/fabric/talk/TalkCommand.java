package net.donila.friend.fabric.talk;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_124;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2561;
import net.minecraft.class_3222;

public final class TalkCommand {
   private static final double NEAR = (double)32.0F;

   private TalkCommand() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("mcfriend").then(class_2170.method_9247("answer").then(class_2170.method_9244("line", LongArgumentType.longArg(1L)).then(class_2170.method_9244("index", IntegerArgumentType.integer(-1)).executes(TalkCommand::answer))))).then(class_2170.method_9247("talk").executes(TalkCommand::test))));
   }

   private static int answer(CommandContext<class_2168> context) throws CommandSyntaxException {
      class_3222 player = ((class_2168)context.getSource()).method_9207();
      Talk.Reply reply = Talk.answer(LongArgumentType.getLong(context, "line"), IntegerArgumentType.getInteger(context, "index"), player);
      player.method_43496(class_2561.method_43470(reply.taken() ? "→ " + reply.text() : "(" + reply.text() + ")").method_27692(class_124.field_1080));
      return reply.taken() ? 1 : 0;
   }

   private static int test(CommandContext<class_2168> context) throws CommandSyntaxException {
      class_3222 player = ((class_2168)context.getSource()).method_9207();
      BoryaEntity who = null;
      double best = (double)1024.0F;

      for(BoryaEntity one : player.method_51469().method_18467(BoryaEntity.class, player.method_5829().method_1014((double)32.0F))) {
         double distance = one.method_5858(player);
         if (distance < best) {
            best = distance;
            who = one;
         }
      }

      if (who == null) {
         player.method_43496(class_2561.method_43470("(Бори рядом нет)").method_27692(class_124.field_1080));
         return 0;
      } else {
         Talk.Line line = Talk.begin(who, player, "проверка", "Проверка разговора. Выбери ответ или промолчи.", List.of("да", "нет", "не знаю"), true, 20, who.switched("говорить через ЛЛМ"), (Object)null);
         line.then = (answer) -> {
            String var10001 = who.method_5477().getString();
            player.method_43496(class_2561.method_43470("<" + var10001 + "> понял: «" + answer + "»"));
         };
         return 1;
      }
   }
}
