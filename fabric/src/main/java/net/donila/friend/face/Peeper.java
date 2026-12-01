package net.donila.friend.face;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.goal.FloatGoal;


import java.util.List;
public class Peeper extends PathfinderMob implements Faced {
   private static final EntityDataAccessor<CompoundTag> FACE;
   private final Eyes eyes;

   public Peeper(EntityType<? extends PathfinderMob> type, Level level) {
      super(type, level);
      this.eyes = new Eyes(this, FACE);
      this.setCustomName(Component.literal("Лупоглазыч"));
      this.setCustomNameVisible(true);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, (double)20.0F).add(Attributes.MOVEMENT_SPEED, (double)0.0F);
   }

   public Eyes eyes() {
      return this.eyes;
   }

   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FACE, Eyes.начало());
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
   }

   public void tick() {
      super.tick();
      this.eyes.tick();
   }

   public boolean hurt(DamageSource откуда, float сколько) {
      boolean больно = super.hurt(откуда, сколько);
      if (больно && !this.level().isClientSide) {
         this.eyes.ударили(откуда);
      }

      return больно;
   }

   public int getHeadRotSpeed() {
      return this.eyes.getHeadRotSpeed();
   }

   public int getMaxHeadYRot() {
      return this.eyes.getMaxHeadYRot();
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> ключ) {
      super.onSyncedDataUpdated(ключ);
      if (this.eyes != null) {
         this.eyes.число(ключ);
      }
   }

   public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> список) {
      super.onSyncedDataUpdated(список);
      if (this.eyes != null) {
         this.eyes.числа(список);
      }
   }

   public boolean isPushable() {
      return false;
   }

   static {
      FACE = SynchedEntityData.defineId(Peeper.class, EntityDataSerializers.COMPOUND_TAG);
   }
}
