package net.donila.friend.debug;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.world.item.Items;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.commands.SummonCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.world.phys.Vec3;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.util.Mth;
import net.minecraft.commands.Commands;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.registries.Registries;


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
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("боря").requires((кто) -> ДЛЯ_РЕБЯТ || кто.hasPermission(2))).then(Commands.literal("очнись").executes((c) -> очнись((CommandSourceStack)c.getSource())))).then(((LiteralArgumentBuilder)Commands.literal("моб").requires((кто) -> кто.hasPermission(2))).then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)места(Commands.argument("кто", ResourceArgument.resource(registry, Registries.ENTITY_TYPE)).suggests(SuggestionProviders.SUMMONABLE_ENTITIES), false)).then(слово("дома", false, Где.ДОМА))).then(места(Commands.argument("блоков", IntegerArgumentType.integer(1, 64)), true))))));
   }

   private static <T extends ArgumentBuilder<CommandSourceStack, T>> T места(T узел, boolean сЧислом) {
      return (T)узел.executes((c) -> моб(c, сЧислом, Где.ПЕРЕД, false)).then(Commands.literal("шлем").executes((c) -> моб(c, сЧислом, Где.ПЕРЕД, true))).then(слово("сзади", сЧислом, Где.СЗАДИ)).then(Commands.literal("от").then(слово("тебя", сЧислом, Где.ОТ_ТЕБЯ))).then(Commands.literal("за").then(слово("тобой", сЧислом, Где.ЗА_ТОБОЙ))).then(Commands.literal("у").then(слово("тебя", сЧислом, Где.У_ТЕБЯ)));
   }

   private static LiteralArgumentBuilder<CommandSourceStack> слово(String слово, boolean сЧислом, Где где) {
      return (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(слово).executes((c) -> моб(c, сЧислом, где, false))).then(Commands.literal("шлем").executes((c) -> моб(c, сЧислом, где, true)));
   }

   private static int очнись(CommandSourceStack откуда) {
      int сколько = 0;

      for (ServerLevel мир : откуда.getServer().getAllLevels()) {
         for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, BoryaEntity::погиб)) {
            боря.очнуться();
            ++сколько;
         }
      }

      boolean разбудили = сколько > 0;
      откуда.sendSuccess(() -> Component.literal(разбудили ? "Боря очнулся" : "Боря и так в сознании"), false);
      return сколько;
   }

   private static int моб(CommandContext<CommandSourceStack> c, boolean сЧислом, Где где, boolean шлем) throws CommandSyntaxException {
      CommandSourceStack откуда = (CommandSourceStack)c.getSource();
      Holder.Reference<EntityType<?>> кто = ResourceArgument.getSummonableEntityType(c, "кто");
      int блоков = сЧислом ? IntegerArgumentType.getInteger(c, "блоков") : где.даль;
      ServerLevel мир = откуда.getLevel();
      Vec3 я = откуда.getPosition();
      BoryaEntity боря = null;

      for(BoryaEntity любой : мир.getEntities(ModEntities.BORYA, (всякий) -> true)) {
         if (боря == null || любой.distanceToSqr(я) < боря.distanceToSqr(я)) {
            боря = любой;
         }
      }

      if (боря == null) {
         откуда.sendFailure(Component.literal("Бори в этом мире нет"));
         return 0;
      } else if (где == Где.ДОМА && боря.дом().дом() == null) {
         откуда.sendFailure(Component.literal("У Бори нет дома"));
         return 0;
      } else {
         double рост = (double)((EntityType)кто.value()).getDimensions().height();
         RandomSource жребий = мир.getRandom();
         BlockPos ноги = где == Где.ДОМА ? вДоме(мир, боря, рост, жребий) : снаружи(откуда, боря, где, блоков, рост, жребий);
         if (ноги == null) {
            откуда.sendFailure(Component.literal(где == Где.ДОМА ? "В доме Бори негде встать" : "Там негде встать: поверни Борю или поставь ближе"));
            return 0;
         } else {
            Entity моб = SummonCommand.createEntity(откуда, кто, Vec3.atBottomCenterOf(ноги), new CompoundTag(), true);
            boolean вШлеме = шлем && моб instanceof Mob;
            if (вШлеме) {
               ItemStack каска = new ItemStack(Items.LEATHER_HELMET);
               каска.set(DataComponents.UNBREAKABLE, new Unbreakable(false));
               ((Mob)моб).setItemSlot(EquipmentSlot.HEAD, каска);
               ((Mob)моб).setDropChance(EquipmentSlot.HEAD, 0.0F);
            }

            Vec3 от = где.отТебя() ? я : боря.position();
            long вышло = Math.round(Math.hypot(моб.getX() - от.x, моб.getZ() - от.z));
            String сказать = (где == Где.ДОМА ? ", " : ", " + вышло + " бл. ") + где.словами + (вШлеме ? ", в шлеме" : "");
            откуда.sendSuccess(() -> Component.literal("Поставил: ").append(моб.getDisplayName()).append(сказать), false);
            return 1;
         }
      }
   }

   private static BlockPos снаружи(CommandSourceStack откуда, BoryaEntity боря, Где где, int блоков, double рост, RandomSource жребий) {
      ServerLevel мир = откуда.getLevel();
      Vec3 я = откуда.getPosition();
      Vec3 середина = где.отТебя() ? я : боря.position();
      float var10000;
      switch (где.ordinal()) {
         case 1 -> var10000 = боря.yBodyRot + 180.0F;
         case 2 -> var10000 = Math.hypot(боря.getX() - я.x, боря.getZ() - я.z) < (double)0.5F ? боря.yBodyRot : (float)Math.toDegrees(Math.atan2(-(боря.getX() - я.x), боря.getZ() - я.z));
         case 3 -> var10000 = откуда.getRotation().y + 180.0F;
         case 4 -> var10000 = жребий.nextFloat() * 360.0F;
         default -> var10000 = боря.yBodyRot;
      }

      float курс = var10000;
      int разброс = Math.min(3, блоков / 3);

      for(int раз = 0; раз < 24; ++раз) {
         float угол = где == Где.У_ТЕБЯ ? жребий.nextFloat() * 360.0F : курс + (жребий.nextFloat() * 2.0F - 1.0F) * 30.0F;
         int даль = Math.max(1, блоков + жребий.nextInt(2 * разброс + 1) - разброс);
         BlockPos ноги = встать(мир, середина, угол, даль, рост);
         if (ноги != null && неВплотную(ноги, боря, я)) {
            return ноги;
         }
      }

      for(int даль = блоков - 1; даль >= Math.max(1, (блоков + 1) / 2); --даль) {
         BlockPos ноги = встать(мир, середина, курс, даль, рост);
         if (ноги != null && неВплотную(ноги, боря, я)) {
            return ноги;
         }
      }

      return null;
   }

   private static BlockPos встать(ServerLevel мир, Vec3 середина, float курс, int даль, double рост) {
      float угол = курс * ((float)Math.PI / 180F);
      return Spots.ground(мир, Mth.floor(середина.x - (double)(Mth.sin(угол) * (float)даль)), Mth.floor(середина.z + (double)(Mth.cos(угол) * (float)даль)), Mth.floor(середина.y), 12, 12, рост);
   }

   private static boolean неВплотную(BlockPos ноги, BoryaEntity боря, Vec3 я) {
      Vec3 тут = Vec3.atBottomCenterOf(ноги);
      return Math.hypot(тут.x - боря.getX(), тут.z - боря.getZ()) >= (double)1.5F && Math.hypot(тут.x - я.x, тут.z - я.z) >= (double)1.5F;
   }

   private static BlockPos вДоме(ServerLevel мир, BoryaEntity боря, double рост, RandomSource жребий) {
      List<BlockPos> места = new ArrayList(Burrow.местаДома(боря, мир, Double.MAX_VALUE));
      места.removeIf((p) -> Math.hypot((double)p.getX() + (double)0.5F - боря.getX(), (double)p.getZ() + (double)0.5F - боря.getZ()) < (double)1.5F || Spots.ground(мир, p.getX(), p.getZ(), p.getY(), 0, 0, рост) == null);
      return места.isEmpty() ? null : (BlockPos)места.get(жребий.nextInt(места.size()));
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
