package net.donila.friend.debug;

import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.commands.Commands;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;


import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
public final class VillagerInBed {
   private static final double БОРЯ_БЛИЖЕ = (double)64.0F;
   private static final double ПРИЦЕЛ = (double)6.0F;

   private VillagerInBed() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("житель").requires((кто) -> кто.hasPermission(2))).executes((c) -> положить((CommandSourceStack)c.getSource()))));
   }

   private static int положить(CommandSourceStack откуда) throws CommandSyntaxException {
      ServerPlayer ты = откуда.getPlayerOrException();
      ServerLevel мир = ты.serverLevel();
      BlockPos кровать = подПрицелом(мир, ты);
      boolean смотришь = кровать != null;
      if (кровать == null) {
         Stream var10000 = мир.getEntitiesOfClass(BoryaEntity.class, ты.getBoundingBox().inflate((double)64.0F), LivingEntity::isAlive).stream();
         Objects.requireNonNull(ты);
         BoryaEntity боря = (BoryaEntity)var10000.min(Comparator.comparingDouble(ты::distanceToSqr)).orElse((Object)null);
         if (боря == null) {
            откуда.sendFailure(Component.literal("Бори рядом нет (или посмотри на кровать)"));
            return 0;
         }

         кровать = боря.кровать().где();
         if (кровать == null) {
            откуда.sendFailure(Component.literal("У Бори нет своей кровати — назначь колесом «Это твоя кровать» или посмотри на кровать"));
            return 0;
         }
      }

      BlockState s = мир.getBlockState(кровать);
      if (s.getBlock() instanceof BedBlock && !(Boolean)s.getValue(BedBlock.OCCUPIED)) {
         Villager житель = (Villager)EntityType.VILLAGER.create(мир);
         if (житель == null) {
            return 0;
         } else {
            житель.moveTo((double)кровать.getX() + (double)0.5F, (double)кровать.getY(), (double)кровать.getZ() + (double)0.5F, 0.0F, 0.0F);
            мир.addFreshEntity(житель);
            мир.getPoiManager().take((тип) -> тип.is(PoiTypes.HOME), (тип, где) -> где.equals(кровать), кровать, 1);
            житель.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(мир.dimension(), кровать));
            житель.startSleeping(кровать);
            McFriend.LOGGER.info("Боря: /житель — житель лёг в {} {}", смотришь ? "кровать под прицелом" : "кровать Бори", кровать.toShortString());
            откуда.sendSuccess(() -> Component.literal(смотришь ? "Житель лёг в эту кровать." : "Житель лёг в кровать Бори. Ночью Боря придёт и прогонит его."), false);
            return 1;
         }
      } else {
         откуда.sendFailure(Component.literal(смотришь ? "Эта кровать занята" : "Кровать Бори занята или её нет"));
         return 0;
      }
   }

   private static BlockPos подПрицелом(ServerLevel мир, ServerPlayer ты) {
      HitResult var3 = ты.pick((double)6.0F, 1.0F, false);
      if (var3 instanceof BlockHitResult попал) {
         if (попал.getType() == HitResult.Type.BLOCK) {
            BlockPos где = попал.getBlockPos();
            BlockState s = мир.getBlockState(где);
            if (!(s.getBlock() instanceof BedBlock)) {
               return null;
            }

            return s.getValue(BedBlock.PART) == BedPart.HEAD ? где : где.relative((Direction)s.getValue(BedBlock.FACING));
         }
      }

      return null;
   }
}
