package net.donila.friend.fabric.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.ПодбираетРуду;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class Разгрузиться implements Task {
   static final int RANK = 12;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 20;
   static final double НАЗАД_ДАЛЬШЕ_НЕТ = (double)64.0F;
   static final long ПЕРЕРЫВ_ЗА_МНОЙ = 600L;
   private КСундуку поход = new КСундуку((double)64.0F);
   private Шаг шаг;
   private class_2338 решено;
   private Инвентарь.Запрос решёнЗапрос;
   private boolean кнопка;
   private boolean заМной;
   private class_1542 вещь;
   private long смотрелВ = -4611686018427387904L;
   private long закончилЗаМнойВ = -4611686018427387904L;
   private boolean кончил;

   public String name() {
      return "идёт разгрузиться";
   }

   public String doing() {
      return this.шаг == Шаг.НАЗАД ? "назад за вещью" : (this.поход.сундук() == null ? "" : "к сундуку " + this.поход.сундук().method_23854());
   }

   public int rank() {
      return 12;
   }

   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         if (!who.ordered() && !who.method_6113() && !who.method_5799() && !who.вОбмороке()) {
            class_1937 var3 = who.method_37908();
            if (var3 instanceof class_3218) {
               class_3218 мир = (class_3218)var3;
               Task var8 = who.tasks().current();
               long t = мир.method_8510();
               Инвентарь.Запрос з = who.инвентарь().запрос();
               if (з != null && t - з.когда() <= 40L && прерываю(var8)) {
                  class_2338 сундук = who.инвентарь().сундук(who, мир, з.даль());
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
                     class_2338 сундук = who.инвентарь().сундук(who, мир, (double)32.0F);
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
      long сейчас = who.method_37908().method_8510();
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
         class_1657 ты = Инвентарь.ты(who);
         if (ты != null && !who.злится()) {
            who.ответить(this.кнопка ? Lines.ИНВ_ДОГОНЮ : Lines.ИНВ_ДОМОЙ, ты);
         }

         McFriend.LOGGER.info("Боря: инвентарь — иду разгрузиться в сундук {}{}{}", new Object[]{this.решено.method_23854(), this.кнопка ? ", с «Иди за мной» — потом догоню" : "", this.вещь == null ? "" : ", потом назад за " + this.вещь.method_6983().method_7964().getString()});
         this.решено = null;
         this.решёнЗапрос = null;
      }
   }

   public void tick(BoryaEntity who) {
      if (!this.кончил) {
         class_1937 var3 = who.method_37908();
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            long var5 = мир.method_8510();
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

            if (this.вещь != null && this.вещь.method_5805()) {
               Gaze.глазами(who, (class_1297)this.вещь);
               if (Pickup.достаёт(who, this.вещь)) {
                  this.поход.стоп(who);
                  who.притянуть(this.вещь);
                  this.кончил = true;
                  return;
               }

               if (!this.поход.подойти(who, this.вещь.method_24515(), 1.2) && this.поход.неВышло(var5)) {
                  McFriend.LOGGER.info("Боря: инвентарь — назад к {} не дошёл, дело найдёт само", this.вещь.method_6983().method_7964().getString());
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
      if (this.вещь != null && this.вещь.method_5805() && !((double)this.вещь.method_5739(who) > (double)64.0F)) {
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
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         this.поход.закрыть(мир);
      }

      if (this.вещь != null) {
         Gaze.отпустить(who, this.вещь);
      }

      if (this.поход.положено > 0) {
         who.инвентарь().разгрузился();
      }

      if (this.заМной) {
         this.закончилЗаМнойВ = who.method_37908().method_8510();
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
