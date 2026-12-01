package net.donila.friend.wood;

import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;


import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
public final class Axes {
   private Axes() {
   }

   public static int ступень(ItemStack чем) {
      if (!чем.isEmpty() && чем.getItem() instanceof AxeItem) {
         Item var2 = чем.getItem();
         if (var2 instanceof TieredItem) {
            TieredItem t = (TieredItem)var2;
            if (t.getTier() == Tiers.WOOD) {
               return 1;
            }

            if (t.getTier() != Tiers.STONE && t.getTier() != Tiers.GOLD) {
               if (t.getTier() == Tiers.IRON) {
                  return 3;
               }

               if (t.getTier() == Tiers.DIAMOND) {
                  return 4;
               }

               return 5;
            }

            return 2;
         }
      }

      return 0;
   }

   public static int умеет() {
      return OpenSkills.инструменты();
   }

   public static boolean годится(ItemStack чем) {
      int с = ступень(чем);
      return с > 0 && с <= умеет();
   }

   public static double скорость(ItemStack топор) {
      double с = (double)топор.getDestroySpeed(Blocks.OAK_LOG.defaultBlockState());
      return с > (double)1.0F ? с + Чары.эффективность(топор) : с;
   }

   public static int ранг(ItemStack топор) {
      if (ступень(топор) == 0) {
         return 0;
      } else {
         int быстрота = (int)Math.min(499L, Math.round(скорость(топор) * (double)10.0F));
         return (золотой(топор) ? 1 : 500) + быстрота;
      }
   }

   private static boolean золотой(ItemStack топор) {
      Item var2 = топор.getItem();
      boolean var10000;
      if (var2 instanceof TieredItem t) {
         if (t.getTier() == Tiers.GOLD) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public static ItemStack лучший(WalkerEntity who) {
      ItemStack лучший = годится(who.getMainHandItem()) ? who.getMainHandItem() : ItemStack.EMPTY;

      for(int i = 0; i < who.bag().getContainerSize(); ++i) {
         ItemStack s = who.bag().getItem(i);
         if (годится(s) && ранг(s) > ранг(лучший)) {
            лучший = s;
         }
      }

      return лучший;
   }

   public static int ступеньУ(WalkerEntity who) {
      int с = годится(who.getMainHandItem()) ? ступень(who.getMainHandItem()) : 0;

      for(int i = 0; i < who.bag().getContainerSize(); ++i) {
         ItemStack s = who.bag().getItem(i);
         if (годится(s)) {
            с = Math.max(с, ступень(s));
         }
      }

      return с;
   }

   public static int сколько(int ступень, int выбрано) {
      if (ступень < 4) {
         return ступень >= 2 ? 32 : 16;
      } else {
         boolean можно = выбрано == 16 || выбрано == 32 || выбрано == 64 || ступень >= 5 && выбрано == 128;
         return можно ? выбрано : 32;
      }
   }
}
