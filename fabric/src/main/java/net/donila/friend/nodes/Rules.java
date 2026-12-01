package net.donila.friend.nodes;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.SwordItem;


import java.util.function.Predicate;
final class Rules {
   static final String ЛИШНЕЕ = "лишнее";
   static final String ЕДА = "еда";
   static final String СЪЕДОБНАЯ_ЕДА = "съедобная еда";
   static final String ОТРАВА = "отрава";
   static final String ИНСТРУМЕНТ = "инструмент";
   static final String ЧТО_НИБУДЬ = "что-нибудь";

   private Rules() {
   }

   static Predicate<ItemStack> of(String name) {
      Predicate<ItemStack> var10000;
      switch (name) {
         case "лишнее" -> var10000 = (stack) -> !mine(stack);
         case "еда" -> var10000 = (stack) -> stack.has(DataComponents.FOOD);
         case "съедобная еда" -> var10000 = (stack) -> stack.has(DataComponents.FOOD) && !poisons(stack);
         case "отрава" -> var10000 = Rules::poisons;
         case "инструмент" -> var10000 = Rules::tool;
         case "что-нибудь" -> var10000 = (stack) -> !stack.isEmpty();
         default -> throw new IllegalArgumentException("правила «" + name + "» мод не знает");
      }

      return var10000;
   }

   private static boolean poisons(ItemStack stack) {
      FoodProperties food = (FoodProperties)stack.get(DataComponents.FOOD);
      if (food == null) {
         return false;
      } else {
         for(FoodProperties.PossibleEffect chance : food.effects()) {
            if (!((MobEffect)chance.effect().getEffect().value()).isBeneficial()) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean tool(ItemStack stack) {
      return stack.getItem() instanceof DiggerItem || stack.getItem() instanceof SwordItem || stack.getItem() instanceof ShearsItem;
   }

   private static boolean mine(ItemStack stack) {
      return tool(stack) || stack.has(DataComponents.FOOD);
   }
}
