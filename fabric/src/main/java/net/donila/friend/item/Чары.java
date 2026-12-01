package net.donila.friend.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;


import it.unimi.dsi.fastutil.objects.Object2IntMap;
public final class Чары {
   private Чары() {
   }

   public static int уровень(ItemStack вещь, ResourceKey<Enchantment> чары) {
      for(Object2IntMap.Entry<Holder<Enchantment>> ч : вещь.getEnchantments().entrySet()) {
         if (((Holder)ч.getKey()).is(чары)) {
            return ч.getIntValue();
         }
      }

      return 0;
   }

   public static double эффективность(ItemStack вещь) {
      int у = уровень(вещь, Enchantments.EFFICIENCY);
      return у > 0 ? (double)(у * у) + (double)1.0F : (double)0.0F;
   }
}
