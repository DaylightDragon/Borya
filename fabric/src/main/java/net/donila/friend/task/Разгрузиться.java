package net.donila.friend.task;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;


import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
public final class Разгрузиться implements Task {
   static final int RANK = 12;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 20;
   static final double НАЗАД_ДАЛЬШЕ_НЕТ = (double)64.0F;
   static final long ПЕРЕРЫВ_ЗА_МНОЙ = 600L;
   private КСундуку поход = new КСундуку((double)64.0F);
   private Шаг шаг;
   private BlockPos решено;
   private Инвентарь.Запрос решёнЗапрос;
   private boolean кнопка;
   private boolean заМной;
   private ItemEntity вещь;
   private long смотрелВ = -4611686018427387904L;
   private long закончилЗаМнойВ = -4611686018427387904L;
   private boolean кончил;

   public String name() {
      return "идёт разгрузиться";
   }

   public String doing() {
      return this.шаг == Шаг.НАЗАД ? "назад за вещью" : (this.поход.сундук() == null ? "" : "к сундуку " + this.поход.сундук().toShortString());
   }

   public int rank() {
      return 12;
   }

   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         if (!who.ordered() && !who.isSleeping() && !who.isInWater() && !who.вОбмороке()) {
            Level var3 = who.level();
            if (var3 instanceof ServerLevel) {
               ServerLevel мир = (ServerLevel)var3;
               Task var8 = who.tasks().current();
               long t = мир.getGameTime();
               Инвентарь.Запрос з = who.инвентарь().запрос();
               if (з != null && t - з.когда() <= 40L && прерываю(var8)) {
                  BlockPos сундук = who.инвентарь().сундук(who, мир, з.даль());
                  if (сундук != null) {
                     this.решено = сундук;
                     this.решёнЗапрос = з;
                     return true;
                  }
               }

               if (who.switched("ходить за мной") && var8 instanceof Follow && t - this.закончилЗаМнойВ >= 600L) {
                  if (t - this.смотрелВ < 20L) {
                     return false;
                  }

                  this.смотрелВ = t;
                  if (Лишнее.забит(who) && Лишнее.мест(who) != 0) {
                     BlockPos сундук = who.инвентарь().сундук(who, мир, (double)32.0F);
                     if (сундук == null) {
                        this.смотрелВ = t + 80L;
                        return false;
                     }

                     this.решено = сундук;
                     this.решёнЗапрос = null;
                     return true;
                  }

                  return false;
               }

               return false;
            }
         }

         return false;
      }
   }

   private static boolean прерываю(Task сейчас) {
      return сейчас == null || сейчас instanceof Wood || сейчас instanceof Поесть || сейчас instanceof ПодбираетРуду || сейчас instanceof Follow || сейчас instanceof NothingToDo || сейчас instanceof HomeIdle || сейчас instanceof УВхода;
   }

   public void begin(BoryaEntity who) {
      this.кончил = false;
      this.шаг = Шаг.К_СУНДУКУ;
      long сейчас = who.level().getGameTime();
      if (this.решено == null) {
         this.кончил = true;
      } else {
         Инвентарь.Запрос з = this.решёнЗапрос;
         this.заМной = з == null;
         this.кнопка = з == null || з.кнопка();
         this.вещь = з == null ? null : з.вещь();
         this.поход = new КСундуку(з == null ? (double)32.0F : з.даль());
         this.поход.начать(who, this.решено, сейчас);
         who.инвентарь().снятьЗапрос();
         who.hurry(this.кнопка);
         Player ты = Инвентарь.ты(who);
         if (ты != null && !who.злится()) {
            who.ответить(this.кнопка ? Lines.ИНВ_ДОГОНЮ : Lines.ИНВ_ДОМОЙ, ты);
         }

         McFriendFabric.LOGGER.info("Боря: инвентарь — иду разгрузиться в сундук {}{}{}", new Object[]{this.решено.toShortString(), this.кнопка ? ", с «Иди за мной» — потом догоню" : "", this.вещь == null ? "" : ", потом назад за " + this.вещь.getItem().getHoverName().getString()});
         this.решено = null;
         this.решёнЗапрос = null;
      }
   }

   public void tick(BoryaEntity who) {
      if (!this.кончил) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            long var5 = мир.getGameTime();
            if (this.шаг == Шаг.К_СУНДУКУ) {
               switch (this.поход.тик(who, мир, var5)) {
                  case ИДЁТ:
                  default:
                     break;
                  case ГОТОВО:
                     this.назад(who, var5);
                     break;
                  case НЕ_ДОШЁЛ:
                     who.инвентарь().неДошёл(var5);
                     this.кончил = true;
               }

               return;
            }

            if (this.вещь != null && this.вещь.isAlive()) {
               Gaze.глазами(who, (Entity)this.вещь);
               if (Pickup.достаёт(who, this.вещь)) {
                  this.поход.стоп(who);
                  who.притянуть(this.вещь);
                  this.кончил = true;
                  return;
               }

               if (!this.поход.подойти(who, this.вещь.blockPosition(), 1.2) && this.поход.неВышло(var5)) {
                  McFriendFabric.LOGGER.info("Боря: инвентарь — назад к {} не дошёл, дело найдёт само", this.вещь.getItem().getHoverName().getString());
                  this.кончил = true;
               }

               return;
            }

            this.кончил = true;
            return;
         }
      }

   }

   private void назад(BoryaEntity who, long сейчас) {
      if (this.вещь != null && this.вещь.isAlive() && !((double)this.вещь.distanceTo(who) > (double)64.0F)) {
         this.шаг = Шаг.НАЗАД;
         this.поход.заново(сейчас);
      } else {
         this.кончил = true;
      }
   }

   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   public void end(BoryaEntity who) {
      this.поход.стоп(who);
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         this.поход.закрыть(мир);
      }

      if (this.вещь != null) {
         Gaze.отпустить(who, this.вещь);
      }

      if (this.поход.положено > 0) {
         who.инвентарь().разгрузился();
      }

      if (this.заМной) {
         this.закончилЗаМнойВ = who.level().getGameTime();
      }

      who.hurry(false);
      this.поход.положено = 0;
      this.вещь = null;
      this.шаг = null;
   }

   private static enum Шаг {
      К_СУНДУКУ,
      НАЗАД;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{К_СУНДУКУ, НАЗАД};
      }
   }
}
