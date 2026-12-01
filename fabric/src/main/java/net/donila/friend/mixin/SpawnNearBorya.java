package net.donila.friend.mixin;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;


import net.donila.friend.entity.ЗлыеВокругБори;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({NaturalSpawner.class})
public abstract class SpawnNearBorya {
   @Redirect(
      method = {"spawnCategoryForPosition(Lnet/minecraft/MobCategory;Lnet/minecraft/ServerLevel;Lnet/minecraft/ChunkAccess;Lnet/minecraft/BlockPos;Lnet/minecraft/NaturalSpawner.SpawnPredicate;Lnet/minecraft/NaturalSpawner.AfterSpawnCallback;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/Player;distanceToSqr(DDD)D"
)
   )
   private static double mcfriend$иДоБори(Player игрок, double x, double y, double z) {
      return ЗлыеВокругБори.ближе(игрок.distanceToSqr(x, y, z), игрок.level(), x, y, z);
   }
}
