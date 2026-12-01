package net.donila.friend.entity;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ai.goal.Goal;


import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
public class PickUpGoal extends Goal {
   private static final double SEARCH_RANGE = (double)10.0F;
   private static final double GRAB_RANGE = 3.2;
   private static final int GIVE_UP_TICKS = 100;
   private static final int CANDIDATES = 3;
   private final FriendEntity friend;
   private ItemEntity target;
   private int walkedTicks;
   private int failedMoves;

   public PickUpGoal(FriendEntity friend) {
      this.friend = friend;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
   }

   public boolean canUse() {
      this.target = this.nearest();
      return this.target != null;
   }

   public boolean canContinueToUse() {
      return this.target != null && this.target.isAlive() && !this.target.isRemoved() && this.walkedTicks < 100;
   }

   public void start() {
      this.walkedTicks = 0;
      this.failedMoves = 0;
   }

   public void stop() {
      this.target = null;
      this.friend.getNavigation().stop();
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      if (this.target != null) {
         this.friend.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
         if (this.friend.distanceToSqr(this.target) <= 10.240000000000002) {
            this.friend.collect(this.target);
            this.target = null;
         } else {
            ++this.walkedTicks;
            if (this.friend.getNavigation().isStuck()) {
               this.target = null;
            } else if (this.friend.getNavigation().isDone()) {
               if (!this.friend.getNavigation().moveTo(this.target, 1.1) && ++this.failedMoves > 3) {
                  this.target = null;
               }

            }
         }
      }
   }

   private ItemEntity nearest() {
      AABB around = this.friend.getBoundingBox().inflate((double)10.0F, (double)4.0F, (double)10.0F);
      List<ItemEntity> items = this.friend.level().getEntitiesOfClass(ItemEntity.class, around, (itemx) -> itemx.isAlive() && !itemx.hasPickUpDelay() && !itemx.getItem().isEmpty() && this.friend.wantsToPickUp(itemx.getItem()));
      FriendEntity var10001 = this.friend;
      Objects.requireNonNull(var10001);
      items.sort(Comparator.comparingDouble(var10001::distanceToSqr));
      int checked = 0;

      for(ItemEntity item : items) {
         if (checked++ >= 3) {
            break;
         }

         if (this.friend.canWalkTo(item.blockPosition())) {
            return item;
         }
      }

      return null;
   }
}
