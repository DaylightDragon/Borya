package net.donila.friend.task;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;


import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
public final class Получил implements Task {
   static final int RANK = 11;
   static final int СМОТРЕТЬ = 10;
   static final int ДОВЕРНУТЬСЯ = 12;
   static final int ЖДЁТ = 60;
   private static final float ВЫПАДЕТ = 0.085F;
   private Шаг шаг;
   private Player ты;
   private Vec3 рука;
   private int взялВ;
   private int смотритС;
   private boolean кончил;

   public Получил() {
      this.шаг = Шаг.СМОТРИТ;
   }

   static boolean можно(BoryaEntity who) {
      return Цветы.свободен(who) || Follow.самСтоит(who) || who.tasks().current() instanceof Wood || who.tasks().current() instanceof Получил;
   }

   public String name() {
      return "получил";
   }

   public int rank() {
      return 11;
   }

   public String doing() {
      return this.шаг == Шаг.СМОТРИТ ? "смотрит, что дали" : "говорит спасибо";
   }

   public boolean claims(BoryaEntity who) {
      Снаряжение.Получено дали = who.снаряжение().получено();
      if (дали == null) {
         return false;
      } else if (who.level().getGameTime() - дали.когда() > 60L) {
         who.снаряжение().забытьПолученное();
         who.ответить(дали.вид(), дали.от(), дали.метки());
         return false;
      } else {
         return можно(who) && !who.bubble().говорит();
      }
   }

   public void begin(BoryaEntity who) {
      Снаряжение.Получено дали = who.снаряжение().получено();
      this.шаг = Шаг.СМОТРИТ;
      this.кончил = дали == null;
      this.ты = null;
      this.рука = null;
      if (дали != null) {
         who.stop();
         this.ты = дали.от();
         this.взялВ = who.tickCount;
         this.смотритС = -1;
         who.setItemSlot(EquipmentSlot.OFFHAND, дали.что().copyWithCount(1));
         who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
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
      if (this.шаг == Шаг.ГОВОРИТ) {
         if (this.ты != null) {
            Gaze.глазами(who, (Entity)this.ты);
         }

      } else {
         if (this.смотритС < 0) {
            if (!who.eyes().наЦели() && who.tickCount - this.взялВ < 12) {
               return;
            }

            this.смотритС = who.tickCount;
         }

         if (who.tickCount - this.смотритС >= 10) {
            this.сказать(who);
         }

      }
   }

   private void сказать(BoryaEntity who) {
      Снаряжение.Получено дали = who.снаряжение().получено();
      who.снаряжение().забытьПолученное();
      if (дали == null) {
         this.кончил = true;
      } else {
         if (this.ты != null) {
            who.eyes().смотреть(this.ты);
         }

         if (!Remark.сказать(who, дали.вид(), this, дали.метки())) {
            this.кончил = true;
         } else {
            this.шаг = Шаг.ГОВОРИТ;
         }
      }
   }

   public boolean done(BoryaEntity who) {
      return this.кончил || this.шаг == Шаг.ГОВОРИТ && !who.bubble().моя(this);
   }

   public void end(BoryaEntity who) {
      убратьИзРуки(who);
      Gaze.отпустить(who, this.рука);
      Gaze.отпустить(who, this.ты);
      this.ты = null;
      this.рука = null;
   }

   public static void убратьИзРуки(BoryaEntity who) {
      ItemStack в = who.getOffhandItem();
      if (в.is(ItemTags.SWORDS) || в.is(ItemTags.AXES) || Инструменты.род(в) != null) {
         who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
         who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
      }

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
