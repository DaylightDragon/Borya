package net.donila.friend.task;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;


import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
public final class Вернуть implements Task {
   static final int RANK = 11;
   static final int ЖДЁТ = 60;
   private Шаг шаг;
   private Player ты;
   private Vec3 рука;
   private ItemStack былоВЛевой;
   private int взялВ;
   private int смотритС;
   private boolean кинул;
   private boolean кончил;

   public Вернуть() {
      this.шаг = Шаг.СМОТРИТ;
      this.былоВЛевой = ItemStack.EMPTY;
   }

   static boolean можно(BoryaEntity who) {
      return Получил.можно(who) || who.tasks().current() instanceof Вернуть;
   }

   public String name() {
      return "отдаёт обратно";
   }

   public int rank() {
      return 11;
   }

   public String doing() {
      return this.шаг == Шаг.СМОТРИТ ? "смотрит, что дали" : (this.кинул ? "отдал" : "говорит, что не умеет");
   }

   public boolean claims(BoryaEntity who) {
      Снаряжение.Обратно о = who.снаряжение().обратно();
      if (о == null) {
         return false;
      } else if (who.level().getGameTime() - о.когда() > 60L) {
         who.снаряжение().вернутьПоСтарому(who);
         return false;
      } else {
         return можно(who) && !who.bubble().говорит();
      }
   }

   public void begin(BoryaEntity who) {
      Снаряжение.Обратно о = who.снаряжение().обратно();
      this.шаг = Шаг.СМОТРИТ;
      this.кончил = о == null;
      this.кинул = false;
      this.ты = null;
      this.рука = null;
      this.былоВЛевой = ItemStack.EMPTY;
      if (о != null) {
         who.stop();
         this.ты = о.от();
         this.взялВ = who.tickCount;
         this.смотритС = -1;
         this.былоВЛевой = who.getOffhandItem();
         who.setItemSlot(EquipmentSlot.OFFHAND, о.что().copyWithCount(1));
         who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
         who.показывать(true);
         this.рука = гдеРука(who);
         who.eyes().смотреть(this.рука, false);
      }
   }

   private static Vec3 гдеРука(BoryaEntity who) {
      float угол = who.yBodyRot * ((float)Math.PI / 180F);
      double вперёд = 0.55;
      double влево = 0.3;
      return new Vec3(who.getX() - (double)Mth.sin(угол) * вперёд + (double)Mth.cos(угол) * влево, who.getY() + (double)who.getBbHeight() * 0.58, who.getZ() + (double)Mth.cos(угол) * вперёд + (double)Mth.sin(угол) * влево);
   }

   public void tick(BoryaEntity who) {
      if (this.шаг != Шаг.ГОВОРИТ) {
         if (this.смотритС < 0) {
            if (!who.eyes().наЦели() && who.tickCount - this.взялВ < 12) {
               return;
            }

            this.смотритС = who.tickCount;
         }

         if (who.tickCount - this.смотритС >= 10) {
            this.сказать(who);
         }

      } else {
         if (!this.кинул && (who.bubble().чья() == this && кусокСДержи(who) || !who.bubble().моя(this))) {
            this.кинуть(who);
         }

         if (this.кинул && this.ты != null) {
            Gaze.глазами(who, (Entity)this.ты);
         }

      }
   }

   private static boolean кусокСДержи(BoryaEntity who) {
      String текст = who.bubble().текст();
      return текст != null && текст.toLowerCase(Locale.ROOT).contains("держи");
   }

   private void сказать(BoryaEntity who) {
      Снаряжение.Обратно о = who.снаряжение().обратно();
      if (о == null) {
         this.кончил = true;
      } else {
         who.смотретьПокаГоворит(this.рука, this);
         if (!Remark.сказать(who, Снаряжение.неУмею(о.что()), this, о.метки())) {
            this.кинуть(who);
            this.кончил = true;
         } else {
            this.шаг = Шаг.ГОВОРИТ;
         }
      }
   }

   private void кинуть(BoryaEntity who) {
      this.кинул = true;
      this.убратьИзРуки(who);
      who.swing(InteractionHand.OFF_HAND);
      who.снаряжение().вернутьСейчас(who);
   }

   private void убратьИзРуки(BoryaEntity who) {
      who.показывать(false);
      who.setItemSlot(EquipmentSlot.OFFHAND, this.былоВЛевой);
      who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
      this.былоВЛевой = ItemStack.EMPTY;
   }

   public boolean done(BoryaEntity who) {
      return this.кончил || this.шаг == Шаг.ГОВОРИТ && this.кинул && !who.bubble().моя(this);
   }

   public void end(BoryaEntity who) {
      if (!this.кинул && who.снаряжение().обратно() != null) {
         this.кинуть(who);
      }

      Gaze.отпустить(who, this.рука);
      Gaze.отпустить(who, this.ты);
      this.ты = null;
      this.рука = null;
   }

   private static enum Шаг {
      СМОТРИТ,
      ГОВОРИТ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{СМОТРИТ, ГОВОРИТ};
      }
   }
}
