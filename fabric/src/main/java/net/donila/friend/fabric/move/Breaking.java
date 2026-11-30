package net.donila.friend.fabric.move;

import net.donila.friend.item.Чары;
import net.minecraft.class_1309;
import net.minecraft.class_1320;
import net.minecraft.class_1324;
import net.minecraft.class_1799;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2404;
import net.minecraft.class_2680;
import net.minecraft.class_5134;
import net.minecraft.class_6880;

public final class Breaking {
   private static final double WITH_TOOL = (double)30.0F;
   private static final double WITHOUT_TOOL = (double)100.0F;

   private Breaking() {
   }

   public static double ticks(class_1922 level, class_2338 pos, class_2680 state, class_1799 tool) {
      return ticks(level, pos, state, tool, (double)0.0F, (double)1.0F, true);
   }

   public static double ticks(class_1922 level, class_2338 pos, class_2680 state, class_1309 holder) {
      return ticks(level, pos, state, holder.method_6047(), mining(holder), haste(holder), holder.method_24828());
   }

   public static double ticksКакНаЗемле(class_1922 level, class_2338 pos, class_2680 state, class_1309 holder) {
      return ticks(level, pos, state, holder.method_6047(), mining(holder), haste(holder), true);
   }

   public static double mining(class_1309 holder) {
      return value(holder, class_5134.field_51581, (double)0.0F);
   }

   public static double haste(class_1309 holder) {
      return value(holder, class_5134.field_49076, (double)1.0F);
   }

   private static double value(class_1309 holder, class_6880<class_1320> what, double fallback) {
      class_1324 instance = holder.method_5996(what);
      return instance == null ? fallback : instance.method_6194();
   }

   public static double ticks(class_1922 level, class_2338 pos, class_2680 state, class_1799 tool, double efficiency, double haste, boolean onGround) {
      if (state.method_26215()) {
         return (double)0.0F;
      } else if (state.method_26204() instanceof class_2404) {
         return (double)1000000.0F;
      } else {
         double hardness = (double)state.method_26214(level, pos);
         if (hardness < (double)0.0F) {
            return (double)1000000.0F;
         } else if (hardness == (double)0.0F) {
            return (double)0.0F;
         } else {
            double per = perHardness(state, tool, efficiency, haste, onGround);
            return per >= (double)1000000.0F ? (double)1000000.0F : hardness * per;
         }
      }
   }

   public static double perHardness(class_2680 state, class_1799 tool, double efficiency, double haste, boolean onGround) {
      double speed = tool.method_7960() ? (double)1.0F : (double)tool.method_7924(state);
      if (speed > (double)1.0F) {
         speed += Чары.эффективность(tool);
      }

      speed *= haste;
      if (!onGround) {
         speed /= (double)5.0F;
      }

      return speed <= (double)0.0F ? (double)1000000.0F : divisor(state, tool) / speed;
   }

   private static double divisor(class_2680 state, class_1799 tool) {
      if (!state.method_29291()) {
         return (double)30.0F;
      } else {
         return !tool.method_7960() && tool.method_7951(state) ? (double)30.0F : (double)100.0F;
      }
   }

   public static boolean сДобычей(class_2680 state, class_1799 tool) {
      return !state.method_29291() || !tool.method_7960() && tool.method_7951(state);
   }

   public static boolean лучшеДляДобычи(boolean сДобычейНовой, double ценаНовой, boolean сДобычейВыбранной, double цена) {
      return сДобычейНовой != сДобычейВыбранной ? сДобычейНовой : ценаНовой < цена;
   }

   public static boolean breakable(class_1922 level, class_2338 pos, class_2680 state) {
      return !state.method_26215() && !(state.method_26204() instanceof class_2404) && (double)state.method_26214(level, pos) >= (double)0.0F;
   }
}
