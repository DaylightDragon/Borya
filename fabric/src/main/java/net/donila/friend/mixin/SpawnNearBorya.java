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
      method = {"spawnCategoryForPosition(Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/NaturalSpawner$SpawnPredicate;Lnet/minecraft/world/level/NaturalSpawner$AfterSpawnCallback;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/world/entity/player/Player;distanceToSqr(DDD)D"
)
   )
   private static double mcfriend$иДоБори(Player игрок, double x, double y, double z) {
      return ЗлыеВокругБори.ближе(игрок.distanceToSqr(x, y, z), игрок.level(), x, y, z);
   }
}
