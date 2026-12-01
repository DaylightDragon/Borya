package net.donila.friend.task;

import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;


import java.util.Optional;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
public final class Threat {
   private static final double ТАРАН = (double)2.0F;

   private Threat() {
   }

   public static boolean угроза(Entity кто) {
      if (кто instanceof Mob моб) {
         if (моб.isAlive()) {
            if (наНас(цель(моб))) {
               return true;
            }

            if (моб instanceof NeutralMob) {
               NeutralMob нейтральный = (NeutralMob)моб;
               if (нейтральный.isAngry()) {
                  if (нейтральный.isAngryAtAllPlayers(моб.level())) {
                     return true;
                  }

                  UUID на = нейтральный.getPersistentAngerTarget();
                  if (на != null) {
                     Level var5 = моб.level();
                     if (var5 instanceof ServerLevel) {
                        ServerLevel мир = (ServerLevel)var5;
                        if (наНас(мир.getEntity(на))) {
                           return true;
                        }
                     }
                  }
               }
            }

            Optional<Vec3> куда = память(моб.getBrain(), MemoryModuleType.RAM_TARGET);
            return куда.isPresent() && !моб.level().getEntities(моб, (new AABB((Vec3)куда.get(), (Vec3)куда.get())).inflate((double)2.0F), Threat::наНас).isEmpty();
         }
      }

      return false;
   }

   public static boolean занят(Mob кто) {
      return цель(кто) != null || память(кто.getBrain(), MemoryModuleType.RAM_TARGET).isPresent();
   }

   public static LivingEntity наКого(Mob кто) {
      return цель(кто);
   }

   private static LivingEntity цель(Mob кто) {
      LivingEntity цель = кто.getTarget();
      return цель != null && цель.isAlive() ? цель : (LivingEntity)память(кто.getBrain(), MemoryModuleType.ATTACK_TARGET).filter(LivingEntity::isAlive).orElse((Object)null);
   }

   private static <U> Optional<U> память(Brain<?> мозг, MemoryModuleType<U> какая) {
      return мозг.hasMemoryValue(какая) ? мозг.getMemory(какая) : Optional.empty();
   }

   private static boolean наНас(Entity кто) {
      return кто instanceof Player || кто instanceof BoryaEntity;
   }
}
