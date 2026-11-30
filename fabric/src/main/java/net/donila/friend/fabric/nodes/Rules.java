package net.donila.friend.fabric.nodes;

import java.util.function.Predicate;
import net.minecraft.class_1291;
import net.minecraft.class_1766;
import net.minecraft.class_1799;
import net.minecraft.class_1820;
import net.minecraft.class_1829;
import net.minecraft.class_4174;
import net.minecraft.class_9334;

final class Rules {
   static final String ЛИШНЕЕ = "лишнее";
   static final String ЕДА = "еда";
   static final String СЪЕДОБНАЯ_ЕДА = "съедобная еда";
   static final String ОТРАВА = "отрава";
   static final String ИНСТРУМЕНТ = "инструмент";
   static final String ЧТО_НИБУДЬ = "что-нибудь";

   private Rules() {
   }

   static Predicate<class_1799> of(String name) {
      Predicate var10000;
      switch (name) {
         case "лишнее" -> var10000 = (stack) -> !mine(stack);
         case "еда" -> var10000 = (stack) -> stack.method_57826(class_9334.field_50075);
         case "съедобная еда" -> var10000 = (stack) -> stack.method_57826(class_9334.field_50075) && !poisons(stack);
         case "отрава" -> var10000 = Rules::poisons;
         case "инструмент" -> var10000 = Rules::tool;
         case "что-нибудь" -> var10000 = (stack) -> !stack.method_7960();
         default -> throw new IllegalArgumentException("правила «" + name + "» мод не знает");
      }

      return var10000;
   }

   private static boolean poisons(class_1799 stack) {
      class_4174 food = (class_4174)stack.method_57824(class_9334.field_50075);
      if (food == null) {
         return false;
      } else {
         for(class_4174.class_9423 chance : food.comp_2495()) {
            if (!((class_1291)chance.comp_2496().method_5579().comp_349()).method_5573()) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean tool(class_1799 stack) {
      return stack.method_7909() instanceof class_1766 || stack.method_7909() instanceof class_1829 || stack.method_7909() instanceof class_1820;
   }

   private static boolean mine(class_1799 stack) {
      return tool(stack) || stack.method_57826(class_9334.field_50075);
   }
}
