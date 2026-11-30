package net.donila.friend.fabric.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.ДеревянныеВещи;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;

final class НоваяКирка implements Task, Мастерит {
   static final int RANK = 12;
   static final double ЗЛЫЕ_РЯДОМ = (double)10.0F;
   private long пробовалЗа = Long.MIN_VALUE;
   private ДеревянныеВещи.Заказ какую;
   private class_2338 верстак;
   private Мастерская мастерская;
   private boolean кончил;

   public String name() {
      return "делает кирку";
   }

   public String doing() {
      String var10000 = this.какую == null ? "" : this.какую.имя();
      return var10000 + (this.верстак == null ? "" : ", верстак " + this.верстак.method_23854());
   }

   public int rank() {
      return 12;
   }

   public class_1799 мастерит() {
      return this.мастерская != null ? this.мастерская.мастерит() : (this.какую == null ? class_1799.field_8037 : new class_1799(this.какую.предмет()));
   }

   static ДеревянныеВещи.Заказ какую(BoryaEntity who) {
      ДеревянныеВещи.Дерево д = ДеревянныеВещи.вМешке(who);

      for(ДеревянныеВещи.Ступень с : new ДеревянныеВещи.Ступень[]{ДеревянныеВещи.Ступень.КАМЕНЬ, ДеревянныеВещи.Ступень.ДЕРЕВО}) {
         ДеревянныеВещи.Заказ з = new ДеревянныеВещи.Заказ(ДеревянныеВещи.Вещь.КИРКА, с);
         if (ДеревянныеВещи.умеет(з.вещь(), с) && ДеревянныеВещи.хватит(д, List.of(з), false) && ДеревянныеВещи.камняУНего(who) >= з.камня()) {
            return з;
         }
      }

      return null;
   }

   public boolean claims(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 && ДеревянныеВещи.наборНужен() && !who.естьКирка() && !who.method_6113() && !who.method_5799() && !who.вОбмороке() && !who.ordered()) {
         long когда = who.кирка().сломаласьВ;
         if (когда >= 0L && когда != this.пробовалЗа && !(who.tasks().current() instanceof Fear) && !who.враги().рядом(who, (double)10.0F)) {
            if (ДеревянныеВещи.верстакВМешке(who) && (this.какую = какую(who)) != null) {
               return true;
            } else {
               this.пробовалЗа = когда;
               McFriend.LOGGER.info("Боря: кирка сломалась — новую на месте сделать не из чего (верстак {}, палок {}, досок {}, камня {})", new Object[]{ДеревянныеВещи.верстакВМешке(who), ДеревянныеВещи.вМешке(who).палок(), ДеревянныеВещи.вМешке(who).вДосках(), ДеревянныеВещи.камняУНего(who)});
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void begin(BoryaEntity who) {
      this.кончил = false;
      this.мастерская = null;
      this.верстак = null;
      this.пробовалЗа = who.кирка().сломаласьВ;
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         if (this.какую != null) {
            who.stop();
            class_2338 где = ДеревянныеВещи.гдеПоставить(мир, who, who.method_24515());
            if (где != null && ДеревянныеВещи.поставитьВерстак(who, мир, где)) {
               this.верстак = где;
               this.мастерская = new Мастерская(где, List.of(this.какую));
               this.мастерская.безФразы = true;
               if (ДеревянныеВещи.тыРядом(who) != null) {
                  Remark.сказать(who, Lines.КАМЕНЬ_КИРКА_ТУТ, this);
               }

               McFriend.LOGGER.info("Боря: кирка сломалась — ставлю верстак {} и делаю {} на месте", где.method_23854(), this.какую.имя());
               return;
            }

            McFriend.LOGGER.info("Боря: кирка сломалась — верстак поставить негде, новую на месте не делаю");
            this.кончил = true;
            return;
         }
      }

      this.кончил = true;
   }

   public void tick(BoryaEntity who) {
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         if (!this.кончил && this.мастерская != null) {
            if (!this.мастерская.тик(who, мир, this)) {
               return;
            }

            McFriend.LOGGER.info("Боря: кирка — на месте сделал {}{}", this.мастерская.сделал, this.мастерская.почему.isEmpty() ? "" : ", " + this.мастерская.почему);
            this.мастерская = null;
            this.забрать(who, мир);
            this.кончил = true;
            return;
         }
      }

      this.кончил = true;
   }

   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   public void end(BoryaEntity who) {
      if (this.мастерская != null) {
         this.мастерская.бросить(who);
         this.мастерская = null;
      }

      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         this.забрать(who, мир);
      }

      this.какую = null;
   }

   private void забрать(BoryaEntity who, class_3218 мир) {
      if (this.верстак != null && мир.method_8320(this.верстак).method_27852(class_2246.field_9980)) {
         if (this.верстак.method_19770(who.method_19538()) <= (double)36.0F) {
            Gaze.глазами(who, class_243.method_24953(this.верстак));
            ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
         } else {
            who.запасДерева().уличныйВерстак(this.верстак);
         }

         this.верстак = null;
      } else {
         this.верстак = null;
      }
   }
}
