package net.donila.friend.task;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;


import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
final class ИзРощиДомой {
   static final int ДОЛЬШЕ = 2400;
   static final double ДОШЁЛ = (double)1.0F;
   private int начал;
   private final Посылка посылка = new Посылка();

   void начать(BoryaEntity who) {
      this.начал = who.tickCount;
      this.посылка.сброс();
      McFriendFabric.LOGGER.info("Боря: роща — посадил всё, иду домой");
   }

   boolean тик(ServerLevel мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return true;
      } else if (!(ЗапасБлоков.отКраяДома(дом, who.getX(), who.getZ()) <= (double)1.0F) && who.tickCount - this.начал <= 2400) {
         BlockPos ц = BlockPos.containing(дом.x(), (double)дом.низ(), дом.z());
         this.посылка.к(who, ц, Vec3.atBottomCenterOf(ц), (double)2.0F);
         return false;
      } else {
         McFriendFabric.LOGGER.info("Боря: роща — {}", who.tickCount - this.начал > 2400 ? "домой не дошёл за 2 минуты" : "дома");
         this.стоп(who);
         return true;
      }
   }

   void стоп(BoryaEntity who) {
      if (this.посылка.идёт(who)) {
         who.stop();
      }

   }
}
