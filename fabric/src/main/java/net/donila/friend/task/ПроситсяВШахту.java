package net.donila.friend.task;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;


import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
public final class ПроситсяВШахту implements Task {
   static final int RANK = 10;
   static final double ПОДОШЁЛ = (double)4.0F;
   static final double ПОДОЙТИ = (double)5.0F;
   static final double УШЁЛ = (double)24.0F;
   static final double НЕ_ДОГНАТЬ = (double)40.0F;
   static final int НЕ_ДОЙТИ = 200;
   static final int СКАЗАТЬ_ПРОБУЕТ = 40;
   private Player ты;
   private int trip = -1;
   private BlockPos куда;
   private int послалВ;
   private double ближе;
   private int ближеВ;
   private int сказатьДо = -1;
   private String делает = "";
   private int заСпинуВ = -1073741824;

   public String name() {
      return "просится с тобой в шахту";
   }

   public int rank() {
      return 10;
   }

   public String doing() {
      return this.делает;
   }

   public boolean claims(BoryaEntity who) {
      return who.level() instanceof ServerLevel && who.шахта().просится() && !who.isSleeping() && !who.вОбмороке() && !who.погиб();
   }

   private static Player ближний(BoryaEntity who) {
      return who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), (double)-1.0F, (кто) -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
   }

   public void begin(BoryaEntity who) {
      this.ты = ближний(who);
      this.trip = -1;
      this.куда = null;
      this.послалВ = 0;
      this.ближе = Double.MAX_VALUE;
      this.ближеВ = who.tickCount;
      this.сказатьДо = -1;
      this.заСпинуВ = -1073741824;
      this.делает = who.шахта().ждётОтвета() ? "ждёт ответа" : "идёт к тебе";
      McFriendFabric.LOGGER.info("Боря: ты в шахте без кнопки — {}", who.шахта().ждётОтвета() ? "жду ответа: «Пошли» или «Нет»" : "иду к тебе, попрошусь с тобой");
   }

   public void tick(BoryaEntity who) {
      if (this.ты == null || !this.ты.isAlive() || this.ты.level() != who.level()) {
         this.ты = ближний(who);
      }

      if (this.ты == null) {
         who.шахта().неОтветил(who, "тебя нет");
      } else {
         double до = (double)who.distanceTo(this.ты);
         if (who.шахта().ждётОтвета()) {
            this.делает = "ждёт ответа";
            if (до > (double)24.0F) {
               who.шахта().неОтветил(who, "не ответил и ушёл дальше 24 блоков");
            } else if (who.шахта().ждётДолго(who.level().getGameTime())) {
               who.шахта().промолчал(who);
            } else {
               Gaze.at(who, this.ты.getEyePosition());
               this.стоять(who);
            }
         } else if (до > (double)40.0F) {
            who.шахта().неОтветил(who, "ты ушёл, пока я шёл к тебе");
         } else {
            if (до < this.ближе - (double)1.0F) {
               this.ближе = до;
               this.ближеВ = who.tickCount;
            }

            boolean недойти = who.tickCount - this.ближеВ > 200;
            if (!(до <= (double)4.0F) && !недойти && this.сказатьДо < 0) {
               if (who.tickCount - this.заСпинуВ >= 20) {
                  this.заСпинуВ = who.tickCount;
                  if (Teleport.заСпину(who, this.ты, (double)4.0F)) {
                     this.стоять(who);
                     this.ближе = (double)who.distanceTo(this.ты);
                     this.ближеВ = who.tickCount;
                     return;
                  }
               }

               this.делает = "идёт к тебе";
               this.идти(who);
            } else {
               this.стоять(who);
               Gaze.глазами(who, (Entity)this.ты);
               this.делает = "просится";
               if (this.сказатьДо < 0) {
                  this.сказатьДо = who.tickCount + 40;
               }

               boolean сказал = Remark.сказать(who, Lines.ШАХТА_ПРОСИТСЯ, this);
               if (сказал || who.tickCount >= this.сказатьДо) {
                  who.шахта().попросился();
                  McFriendFabric.LOGGER.info("Боря: {} — прошусь с тобой в шахту{}, жду ответа колесом", недойти && до > (double)4.0F ? "не дойти до тебя, прошу отсюда" : "подошёл", сказал ? "" : " (фразу сказать не вышло)");
               }

            }
         }
      }
   }

   private void идти(BoryaEntity who) {
      BlockPos где = this.ты.blockPosition();
      boolean идёт = this.trip >= 0 && who.trip() == this.trip;
      if (!идёт || who.tickCount - this.послалВ >= 20 && (this.куда == null || где.distSqr(this.куда) > (double)2.25F)) {
         this.trip = who.sendTo(где) ? who.trip() : -1;
         this.куда = где;
         this.послалВ = who.tickCount;
      }

   }

   private void стоять(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.trip = -1;
      this.куда = null;
   }

   public boolean done(BoryaEntity who) {
      return !who.шахта().просится();
   }

   public void end(BoryaEntity who) {
      this.стоять(who);
      Gaze.отпустить(who, this.ты);
      Task кто = who.tasks().вытесняет();
      if (who.шахта().просится() && (кто instanceof Foe || кто instanceof Fight || кто instanceof Fear || кто instanceof Boom || кто instanceof Faint || кто instanceof Fallen || кто instanceof Тушится || кто instanceof Ashore || кто instanceof Замурован)) {
         who.шахта().проситьСнова();
         McFriendFabric.LOGGER.info("Боря: просился с тобой — перебили ({}), потом попрошусь снова", кто.name());
      }

      this.ты = null;
   }
}
