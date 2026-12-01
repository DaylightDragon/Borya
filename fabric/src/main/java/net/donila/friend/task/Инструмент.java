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
public final class Инструмент implements Task {
   static final int RANK = 11;
   private static final float ВЫПАДЕТ = 0.085F;
   private Шаг шаг;
   private Player ты;
   private Vec3 рука;
   private ItemStack былоВЛевой;
   private boolean держит;
   private int взялВ;
   private int смотритС;
   private boolean кинул;
   private boolean кончил;
   private Инструменты.Выбор выбор;

   public Инструмент() {
      this.шаг = Шаг.СМОТРИТ;
      this.былоВЛевой = ItemStack.EMPTY;
   }

   public String name() {
      return "инструмент";
   }

   public int rank() {
      return 11;
   }

   public String doing() {
      if (this.шаг == Шаг.СМОТРИТ) {
         return "смотрит, что дали";
      } else {
         return this.выбор != null && this.выбор.держи() ? (this.кинул ? "отдал" : "говорит и отдаёт") : "говорит про инструмент";
      }
   }

   public boolean claims(BoryaEntity who) {
      Инструменты м = who.снаряжение().инструменты();
      return м.ждётРуку(who) && (м.свободен(who) || who.tasks().current() instanceof Инструмент) && !who.bubble().говорит();
   }

   public void begin(BoryaEntity who) {
      Инструменты м = who.снаряжение().инструменты();
      this.шаг = Шаг.СМОТРИТ;
      this.кончил = false;
      this.кинул = false;
      this.выбор = null;
      this.ты = null;
      this.рука = null;
      this.держит = false;
      this.былоВЛевой = ItemStack.EMPTY;
      Инструменты.Выбор пока = м.выбрать(who, Инструменты.Режим.РУКА);
      if (пока != null && пока.вид() != null && !пока.вРуке().isEmpty()) {
         who.stop();
         this.ты = пока.от();
         this.взялВ = who.tickCount;
         this.смотритС = -1;
         this.былоВЛевой = who.getOffhandItem();
         this.вРуку(who, пока.вРуке());
         who.показывать(true);
         this.рука = гдеРука(who);
         who.eyes().смотреть(this.рука, false);
      } else {
         м.безРуки(who, Инструменты.Режим.БЕЗ_РУКИ);
         this.кончил = true;
      }
   }

   private void вРуку(BoryaEntity who, ItemStack что) {
      who.setItemSlot(EquipmentSlot.OFFHAND, что.copyWithCount(1));
      who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
      this.держит = true;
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
         if (this.выбор.держи() && !this.кинул && (who.bubble().чья() == this && кусокСДержи(who) || !who.bubble().моя(this))) {
            this.кинуть(who);
         }

         if (this.ты != null && (!this.выбор.смотретьНаВещь() || this.кинул)) {
            Gaze.глазами(who, (Entity)this.ты);
         }

      }
   }

   private static boolean кусокСДержи(BoryaEntity who) {
      String текст = who.bubble().текст();
      return текст != null && текст.toLowerCase(Locale.ROOT).contains("держи");
   }

   private void сказать(BoryaEntity who) {
      Инструменты м = who.снаряжение().инструменты();
      this.выбор = м.выбрать(who, Инструменты.Режим.РУКА);
      if (this.выбор == null) {
         this.кончил = true;
      } else {
         м.принять(who, this.выбор, Инструменты.Режим.РУКА);
         if (this.выбор.вид() == null) {
            this.кинуть(who);
            this.кончил = true;
         } else {
            if (!this.выбор.вРуке().isEmpty() && !ItemStack.isSameItemSameComponents(who.getOffhandItem(), this.выбор.вРуке())) {
               this.вРуку(who, this.выбор.вРуке());
            }

            who.показывать(true);
            if (this.выбор.смотретьНаВещь()) {
               who.смотретьПокаГоворит(this.рука, this);
            } else if (this.ты != null) {
               who.eyes().смотреть(this.ты);
            }

            if (!Remark.сказать(who, this.выбор.вид(), this, this.выбор.метки())) {
               this.кинуть(who);
               this.кончил = true;
            } else {
               this.шаг = Шаг.ГОВОРИТ;
            }
         }
      }
   }

   private void кинуть(BoryaEntity who) {
      this.кинул = true;
      this.убратьИзРуки(who);
      if (this.выбор != null && !this.выбор.обратно().isEmpty()) {
         who.swing(InteractionHand.OFF_HAND);
         who.снаряжение().инструменты().кинуть(who, this.выбор);
      }

   }

   private void убратьИзРуки(BoryaEntity who) {
      if (this.держит) {
         this.держит = false;
         who.показывать(false);
         who.setItemSlot(EquipmentSlot.OFFHAND, this.былоВЛевой);
         who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
         this.былоВЛевой = ItemStack.EMPTY;
      }
   }

   public boolean done(BoryaEntity who) {
      return this.кончил || this.шаг == Шаг.ГОВОРИТ && !who.bubble().моя(this);
   }

   public void end(BoryaEntity who) {
      if (!this.кинул && this.выбор != null) {
         this.кинуть(who);
      }

      this.убратьИзРуки(who);
      Gaze.отпустить(who, this.рука);
      Gaze.отпустить(who, this.ты);
      this.ты = null;
      this.рука = null;
      this.выбор = null;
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
