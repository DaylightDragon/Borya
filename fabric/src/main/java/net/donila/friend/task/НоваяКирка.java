package net.donila.friend.task;

import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;


import java.util.List;
import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
final class НоваяКирка implements Task, Мастерит {
   static final int RANK = 12;
   static final double ЗЛЫЕ_РЯДОМ = (double)10.0F;
   private long пробовалЗа = Long.MIN_VALUE;
   private ДеревянныеВещи.Заказ какую;
   private BlockPos верстак;
   private Мастерская мастерская;
   private boolean кончил;

   public String name() {
      return "делает кирку";
   }

   public String doing() {
      String var10000 = this.какую == null ? "" : this.какую.имя();
      return var10000 + (this.верстак == null ? "" : ", верстак " + this.верстак.toShortString());
   }

   public int rank() {
      return 12;
   }

   public ItemStack мастерит() {
      return this.мастерская != null ? this.мастерская.мастерит() : (this.какую == null ? ItemStack.EMPTY : new ItemStack(this.какую.предмет()));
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
      if (who.level() instanceof ServerLevel && ДеревянныеВещи.наборНужен() && !who.естьКирка() && !who.isSleeping() && !who.isInWater() && !who.вОбмороке() && !who.ordered()) {
         long когда = who.кирка().сломаласьВ;
         if (когда >= 0L && когда != this.пробовалЗа && !(who.tasks().current() instanceof Fear) && !who.враги().рядом(who, (double)10.0F)) {
            if (ДеревянныеВещи.верстакВМешке(who) && (this.какую = какую(who)) != null) {
               return true;
            } else {
               this.пробовалЗа = когда;
               McFriendFabric.LOGGER.info("Боря: кирка сломалась — новую на месте сделать не из чего (верстак {}, палок {}, досок {}, камня {})", new Object[]{ДеревянныеВещи.верстакВМешке(who), ДеревянныеВещи.вМешке(who).палок(), ДеревянныеВещи.вМешке(who).вДосках(), ДеревянныеВещи.камняУНего(who)});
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
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (this.какую != null) {
            who.stop();
            BlockPos где = ДеревянныеВещи.гдеПоставить(мир, who, who.blockPosition());
            if (где != null && ДеревянныеВещи.поставитьВерстак(who, мир, где)) {
               this.верстак = где;
               this.мастерская = new Мастерская(где, List.of(this.какую));
               this.мастерская.безФразы = true;
               if (ДеревянныеВещи.тыРядом(who) != null) {
                  Remark.сказать(who, Lines.КАМЕНЬ_КИРКА_ТУТ, this);
               }

               McFriendFabric.LOGGER.info("Боря: кирка сломалась — ставлю верстак {} и делаю {} на месте", где.toShortString(), this.какую.имя());
               return;
            }

            McFriendFabric.LOGGER.info("Боря: кирка сломалась — верстак поставить негде, новую на месте не делаю");
            this.кончил = true;
            return;
         }
      }

      this.кончил = true;
   }

   public void tick(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (!this.кончил && this.мастерская != null) {
            if (!this.мастерская.тик(who, мир, this)) {
               return;
            }

            McFriendFabric.LOGGER.info("Боря: кирка — на месте сделал {}{}", this.мастерская.сделал, this.мастерская.почему.isEmpty() ? "" : ", " + this.мастерская.почему);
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

      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         this.забрать(who, мир);
      }

      this.какую = null;
   }

   private void забрать(BoryaEntity who, ServerLevel мир) {
      if (this.верстак != null && мир.getBlockState(this.верстак).is(Blocks.CRAFTING_TABLE)) {
         if (this.верстак.distToCenterSqr(who.position()) <= (double)36.0F) {
            Gaze.глазами(who, Vec3.atCenterOf(this.верстак));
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
