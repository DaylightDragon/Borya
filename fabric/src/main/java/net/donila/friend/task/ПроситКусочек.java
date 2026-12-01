package net.donila.friend.task;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;


import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
public final class ПроситКусочек implements Task {
   static final int RANK = 11;
   static final double РЯДОМ = (double)8.0F;
   static final double ПОДОЙТИ = (double)2.5F;
   static final int ПОСЛЕ = 30;
   private Player ты;
   private int неЕшьС = -1;
   private boolean идёт;
   private BlockPos куда;
   private int послалВ;

   public String name() {
      return "просит кусочек";
   }

   public int rank() {
      return 11;
   }

   public String doing() {
      return this.идёт ? "подходит к тебе" : "смотрит, как ты ешь";
   }

   public boolean claims(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (!who.isSleeping() && !who.вОбмороке() && !who.погиб() && !who.злится()) {
            if (!who.голод().ждётОтвета() && who.голод().кусочекДали() == null) {
               Task сейчас = who.tasks().current();
               if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle) && !(сейчас instanceof УВхода) && !(сейчас instanceof Follow)) {
                  return false;
               }

               return Поесть.просилБыКусочек(who, Поесть.сытость(who)) && кто(who, мир) != null;
            }

            return false;
         }
      }

      return false;
   }

   private static Player кто(BoryaEntity who, ServerLevel мир) {
      Player ты = мир.getNearestPlayer(who, (double)8.0F);
      return ты != null && !ты.isSpectator() && ты.isAlive() && Поесть.тыЕшь(ты) && who.hasLineOfSight(ты) ? ты : null;
   }

   public void begin(BoryaEntity who) {
      ServerLevel мир = (ServerLevel)who.level();
      this.ты = кто(who, мир);
      this.неЕшьС = -1;
      this.идёт = false;
      this.куда = null;
      this.послалВ = 0;
      if (this.ты != null) {
         long сейчас = мир.getGameTime();
         if (who.голод().можноКусочек(сейчас) && Remark.сказать(who, Lines.ЕДА_ТЫ_ЕШЬ, this)) {
            who.голод().кусочек(this.ты.getUUID(), сейчас);
         }

         McFriendFabric.LOGGER.info("Боря: ты ешь, а я голоден и своей еды нет — подхожу, смотрю, прошу кусочек");
      }
   }

   public void tick(BoryaEntity who) {
      if (this.ты != null) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            Gaze.глазами(who, (Entity)this.ты);
            if (Поесть.тыЕшь(this.ты)) {
               this.неЕшьС = -1;
            } else if (this.неЕшьС < 0) {
               this.неЕшьС = who.tickCount;
            }

            boolean подКрышей = who.погода().вУкрытии() && мир.isRainingAt(this.ты.blockPosition().above());
            double до = (double)who.distanceTo(this.ты);
            if (до > (double)3.0F && !подКрышей) {
               BlockPos где = this.ты.blockPosition();
               if (!this.идёт || who.tickCount - this.послалВ >= 10 && где.distSqr(this.куда) > (double)2.25F) {
                  who.sendTo(где);
                  this.идёт = true;
                  this.куда = где;
                  this.послалВ = who.tickCount;
               }
            } else if (this.идёт && (до <= (double)2.5F || подКрышей)) {
               who.stop();
               this.идёт = false;
               this.куда = null;
            }

            return;
         }
      }

   }

   public boolean done(BoryaEntity who) {
      if (this.ты != null && this.ты.isAlive() && !this.ты.isSpectator() && this.ты.level() == who.level()) {
         if (who.голод().кусочекДали() == null && !who.голод().ждётОтвета()) {
            if (!((double)who.distanceTo(this.ты) > (double)16.0F) && Поесть.просилБыКусочек(who, Поесть.сытость(who))) {
               return this.неЕшьС >= 0 && who.tickCount - this.неЕшьС > 30;
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public void end(BoryaEntity who) {
      if (this.идёт) {
         who.stop();
         this.идёт = false;
      }

      Gaze.отпустить(who, this.ты);
      this.ты = null;
      this.куда = null;
   }
}
