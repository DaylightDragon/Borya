package net.donila.friend.fabric.item;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_1268;
import net.minecraft.class_1271;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

public class Call extends class_1792 {
   private static final double SEARCH = (double)1024.0F;
   private static final double ASIDE = (double)1.0F;

   public Call(class_1792.class_1793 properties) {
      super(properties);
   }

   public class_1271<class_1799> method_7836(class_1937 level, class_1657 player, class_1268 hand) {
      class_1799 held = player.method_5998(hand);
      if (level.field_9236) {
         return class_1271.method_22427(held);
      } else {
         List<WalkerEntity> walkers = level.method_18467(WalkerEntity.class, player.method_5829().method_1014((double)1024.0F));
         if (walkers.isEmpty()) {
            say(player, "Ходока поблизости нет — может, кусок мира не загружен");
            return class_1271.method_22431(held);
         } else {
            Objects.requireNonNull(player);
            walkers.sort(Comparator.comparingDouble(player::method_5858));
            WalkerEntity walker = (WalkerEntity)walkers.get(0);
            int away = (int)Math.round(Math.sqrt(player.method_5858(walker)));
            if (player.method_5715()) {
               this.bring(level, player, walker, away);
            } else {
               this.go(level, player, walker, away);
            }

            return class_1271.method_22427(held);
         }
      }
   }

   private void go(class_1937 level, class_1657 player, WalkerEntity walker, int away) {
      if (player instanceof class_3222 server) {
         if (level instanceof class_3218 world) {
            double x = walker.method_23317() + (double)1.0F;
            double z = walker.method_23321();
            server.method_14251(world, x, walker.method_23318(), z, server.method_36454(), server.method_36455());
            this.puff(level, walker.method_24515());
            this.puff(level, class_2338.method_49637(x, walker.method_23318(), z));
            say(player, "Ты у Ходока (было " + away + " бл)");
            return;
         }
      }

   }

   private void bring(class_1937 level, class_1657 player, WalkerEntity walker, int away) {
      class_2338 where = player.method_24515();
      walker.stop();
      walker.method_5859((double)where.method_10263() + (double)0.5F, (double)where.method_10264(), (double)where.method_10260() + (double)0.5F);
      this.puff(level, where);
      say(player, "Ходок здесь (был в " + away + " бл), приказ снят");
   }

   private void puff(class_1937 level, class_2338 where) {
      level.method_8396((class_1657)null, where, class_3417.field_14879, class_3419.field_15248, 0.6F, 1.4F);
   }

   private static void say(class_1657 player, String text) {
      player.method_7353(class_2561.method_43470("[зов] " + text), true);
   }
}
