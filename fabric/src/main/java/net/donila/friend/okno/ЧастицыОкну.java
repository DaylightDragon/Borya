package net.donila.friend.okno;

import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;


import net.donila.friend.entity.BoryaEntity;
public final class ЧастицыОкну {
   static final double У_БОРИ = (double)30.0F;
   static final double ИГРА_ЧАСТИЦЫ = (double)32.0F;
   static final double ИГРА_СОБЫТИЯ = (double)64.0F;

   private ЧастицыОкну() {
   }

   public static <T extends ParticleOptions> void частицы(ServerLevel мир, T что, double x, double y, double z, int сколько, double dx, double dy, double dz, double скорость) {
      for(ServerPlayer игрок : мир.players()) {
         if (смотрит(игрок, мир, x, y, z, (double)32.0F)) {
            игрок.connection.send(new ClientboundLevelParticlesPacket(что, true, x, y, z, (float)dx, (float)dy, (float)dz, (float)скорость, сколько));
         }
      }

   }

   public static void событие(ServerLevel мир, int вид, BlockPos где, int данные) {
      for(ServerPlayer игрок : мир.players()) {
         if (смотрит(игрок, мир, (double)где.getX() + (double)0.5F, (double)где.getY() + (double)0.5F, (double)где.getZ() + (double)0.5F, (double)64.0F)) {
            игрок.connection.send(new ClientboundLevelEventPacket(вид, где, данные, false));
         }
      }

   }

   private static boolean смотрит(ServerPlayer игрок, ServerLevel мир, double x, double y, double z, double играШлёт) {
      AbstractContainerMenu меню = игрок.containerMenu;
      if (меню instanceof ОкноБори окно) {
         BoryaEntity боря = окно.чей();
         if (боря != null && боря.level() == мир) {
            return боря.distanceToSqr(x, y, z) <= 900.0D
                    && игрок.distanceToSqr(x, y, z) > играШлёт * играШлёт
                    && МирВокругБори.видноБоре(боря, x, y, z);
         }
      }

      return false;
   }
}
