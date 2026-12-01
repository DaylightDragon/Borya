package net.donila.friend.task;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;


import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
final class Сажалка {
   static final double РУКА = (double)4.0F;
   static final int ПАУЗА = 12;
   static final int К_ЛУНКЕ = 400;
   private final List<Роща.Лунка> план = new ArrayList();
   private Роща.Лунка сейчас;
   private int пауза;
   private int начал;
   private int посадил;
   private final Посылка посылка = new Посылка();

   void начать(ServerLevel мир, BoryaEntity who, Роща роща) {
      this.сброс();
      this.план.addAll(роща.план(мир, who, who.getRandom()));
      McFriendFabric.LOGGER.info("Боря: роща — сажать {} лунок, саженцев с собой {}", this.план.size(), Роща.вМешке(who));
   }

   boolean пусто() {
      return this.план.isEmpty() && this.сейчас == null;
   }

   int посадил() {
      return this.посадил;
   }

   void сброс() {
      this.план.clear();
      this.сейчас = null;
      this.пауза = 0;
      this.посадил = 0;
      this.посылка.сброс();
   }

   void стоп(BoryaEntity who) {
      if (this.посылка.идёт(who)) {
         who.stop();
      }

   }

   boolean тик(ServerLevel мир, BoryaEntity who, Роща роща) {
      if (this.пауза > 0) {
         --this.пауза;
         return false;
      } else {
         if (this.сейчас == null) {
            if (this.план.isEmpty()) {
               return true;
            }

            this.сейчас = (Роща.Лунка)this.план.remove(0);
            this.начал = who.tickCount;
            this.посылка.сброс();
         }

         BlockPos ц = (BlockPos)this.сейчас.где().get(0);
         Vec3 куда = this.сейчас.где().size() > 1 ? Vec3.atLowerCornerOf(ц).add((double)1.0F, (double)0.5F, (double)1.0F) : Vec3.atCenterOf(ц);
         if (who.getEyePosition().distanceTo(куда) > (double)4.0F) {
            if (who.tickCount - this.начал > 400) {
               McFriendFabric.LOGGER.info("Боря: роща — до лунки {} не дошёл, следующая", ц.toShortString());
               this.сейчас = null;
               return false;
            } else {
               this.посылка.к(who, ц, куда, (double)1.5F);
               return false;
            }
         } else {
            this.стоп(who);
            if (роща.посадить(мир, who, this.сейчас)) {
               ++this.посадил;
            }

            this.сейчас = null;
            this.пауза = 12;
            return false;
         }
      }
   }
}
