package net.donila.friend.client;

import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;


import net.donila.friend.move.Breaking;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
@Environment(EnvType.CLIENT)
public final class ChiselRenderer {
   private static boolean showing;

   private ChiselRenderer() {
   }

   public static void showing(boolean on) {
      showing = on;
   }

   public static void render(WorldRenderContext context) {
      if (showing) {
         Minecraft client = Minecraft.getInstance();
         if (client.level != null && client.player != null) {
            HitResult var3 = client.hitResult;
            if (var3 instanceof BlockHitResult) {
               BlockHitResult hit = (BlockHitResult)var3;
               if (client.hitResult.getType() == HitResult.Type.BLOCK) {
                  BlockPos pos = hit.getBlockPos();
                  BlockState state = client.level.getBlockState(pos);
                  if (state.isAir()) {
                     return;
                  }

                  double ticks = Breaking.ticks(client.level, pos, state, (LivingEntity)client.player);
                  String line = ticks >= (double)1000000.0F ? "не сломать" : String.format("%.1f тика · %.2f сек", ticks, ticks / (double)20.0F);
                  double top = state.getShape(client.level, pos).isEmpty() ? (double)1.0F : state.getShape(client.level, pos).max(Direction.Axis.Y);
                  DebugRenderer.renderFloatingText(context.matrixStack(), context.consumers(), line, (double)pos.getX() + (double)0.5F, (double)pos.getY() + top + 0.55, (double)pos.getZ() + (double)0.5F, -1, 0.012F);
                  return;
               }
            }
         }

      }
   }
}
