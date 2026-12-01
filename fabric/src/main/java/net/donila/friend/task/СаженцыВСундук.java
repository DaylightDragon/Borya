package net.donila.friend.task;

import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;


import net.donila.friend.McFriendFabric;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
public final class СаженцыВСундук implements Task {
   static final int RANK = 1;
   public static final String ИМЯ = "кладёт саженцы в сундук";
   static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
   private BlockPos решено;
   private boolean кончил;
   private long смотрелВ = -4611686018427387904L;
   private final ДоСундука сундук = new ДоСундука();

   public String name() {
      return "кладёт саженцы в сундук";
   }

   public int rank() {
      return 1;
   }

   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            if (Роща.свободен(who)) {
               long сейчас = мир.getGameTime();
               Роща роща = who.роща();
               boolean следом = роща.держит(сейчас);
               if (сейчас - this.смотрелВ < 40L && !следом) {
                  return this.решено != null;
               }

               this.смотрелВ = сейчас;
               this.решено = null;
               HomeMemory.Дом дом = who.дом().дом();
               if (дом != null && Роща.вМешке(who) != 0 && (следом || who.запасБлоков().уСвоегоДома(who))) {
                  if (!роща.досадитьЕщё(мир) && !роща.пораСажать(мир, who)) {
                     this.решено = Роща.сундукСМестом(мир, who, дом);
                     return this.решено != null;
                  }

                  return false;
               }

               return false;
            }
         }

         return false;
      }
   }

   public void begin(BoryaEntity who) {
      this.кончил = this.решено == null;
      who.роща().отпустить();
      if (!this.кончил) {
         this.сундук.начать(who, this.решено);
         McFriendFabric.LOGGER.info("Боря: роща — несу {} саженцев в сундук {}", Роща.вМешке(who), this.решено.toShortString());
      }

      this.решено = null;
   }

   public void tick(BoryaEntity who) {
      if (!this.кончил) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            ДоСундука.Итог итог = this.сундук.тик(мир, who, (ящик) -> Box.move(who.bag(), ящик, Роща::саженец, Integer.MAX_VALUE));
            if (итог != ДоСундука.Итог.ИДЁТ) {
               McFriendFabric.LOGGER.info("Боря: роща — саженцы в сундук: {}, с собой осталось {}", итог == ДоСундука.Итог.ГОТОВО ? "положил" : "не дошёл", Роща.вМешке(who));
               this.кончил = true;
            }

            return;
         }
      }

   }

   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   public void end(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         this.сундук.закрыть(мир);
         this.смотрелВ = мир.getGameTime();
      }

      this.сундук.стоп(who);
      this.кончил = false;
   }

   public String doing() {
      return this.сундук.сундук() == null ? "" : "к сундуку " + this.сундук.сундук().toShortString();
   }
}
