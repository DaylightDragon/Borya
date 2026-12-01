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
public final class ПроситсяДнём implements Task {
   static final int RANK = 11;
   static final double ПОДОШЁЛ = (double)4.0F;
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

   public String name() {
      return "просится в шахту";
   }

   public int rank() {
      return 11;
   }

   public String doing() {
      return this.делает;
   }

   public boolean claims(BoryaEntity who) {
      if (who.level() instanceof ServerLevel && !who.isSleeping() && !who.вОбмороке() && !who.погиб()) {
         СамПросится сам = who.шахта().сам();
         return сам.проситсяВШахту() || сам.пораВШахту(who);
      } else {
         return false;
      }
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
      this.делает = "идёт к тебе";
      who.шахта().сам().начал();
      McFriendFabric.LOGGER.info("Боря: день, мы наверху, я без дела — иду к тебе проситься в шахту");
   }

   public void tick(BoryaEntity who) {
      СамПросится сам = who.шахта().сам();
      if (this.ты == null || !this.ты.isAlive() || this.ты.level() != who.level()) {
         this.ты = ближний(who);
      }

      if (this.ты == null) {
         сам.неОтветил(who, "тебя нет");
      } else {
         double до = (double)who.distanceTo(this.ты);
         if (сам.ждётОтветаВШахту()) {
            this.делает = "ждёт ответа";
            if (до > (double)24.0F) {
               сам.неОтветил(who, "не ответил и ушёл дальше 24 блоков");
            } else if (сам.ждётДолго(who.level().getGameTime())) {
               сам.промолчал(who);
            } else {
               Gaze.at(who, this.ты.getEyePosition());
               this.стоять(who);
            }
         } else if (до > (double)40.0F) {
            сам.неОтветил(who, "ты ушёл, пока я шёл к тебе");
         } else {
            if (до < this.ближе - (double)1.0F) {
               this.ближе = до;
               this.ближеВ = who.tickCount;
            }

            boolean недойти = who.tickCount - this.ближеВ > 200;
            if (!(до <= (double)4.0F) && !недойти && this.сказатьДо < 0) {
               this.делает = "идёт к тебе";
               this.идти(who);
            } else {
               this.стоять(who);
               Gaze.глазами(who, (Entity)this.ты);
               this.делает = "просится";
               if (this.сказатьДо < 0) {
                  this.сказатьДо = who.tickCount + 40;
               }

               boolean сказал = Remark.сказать(who, Lines.ШАХТА_ДНЁМ_ПРОСИТСЯ, this);
               if (сказал || who.tickCount >= this.сказатьДо) {
                  сам.попросился();
                  сам.оповестить(who, this.ты, "mine");
                  McFriendFabric.LOGGER.info("Боря: {} — прошусь в шахту{}, жду ответа колесом", недойти && до > (double)4.0F ? "не дойти до тебя, прошусь отсюда" : "подошёл", сказал ? "" : " (фразу сказать не вышло)");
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
      return !who.шахта().сам().проситсяВШахту();
   }

   public void end(BoryaEntity who) {
      this.стоять(who);
      Gaze.отпустить(who, this.ты);
      if (who.шахта().сам().проситсяВШахту() && who.tasks().вытесняет() != null) {
         who.шахта().сам().проситьСнова();
         McFriendFabric.LOGGER.info("Боря: просился в шахту — перебили ({}), потом попрошусь снова", who.tasks().вытесняет().name());
      }

      this.ты = null;
   }
}
