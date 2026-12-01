package net.donila.friend.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;


import net.donila.friend.home.Placed;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LevelChunk.class})
public abstract class ChunkBlockChange {
   @Inject(
      method = {"setBlockState"},
      at = {@At("RETURN")}
   )
   private void mcfriend$сменился(BlockPos pos, BlockState state, boolean moved, CallbackInfoReturnable<BlockState> cir) {
      BlockState было = (BlockState)cir.getReturnValue();
      if (было != null && было.getBlock() != state.getBlock()) {
         Level var7 = ((LevelChunk)(Object)this).getLevel();
         if (var7 instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)var7;
            Placed.сменился(server, pos, было, state);
         }
      }

   }
}
