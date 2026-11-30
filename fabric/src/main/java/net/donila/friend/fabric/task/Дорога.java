package net.donila.friend.fabric.task;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2680;

final class Дорога {
   private static final int[] К_ТЕБЕ = new int[]{0, -1, 1, 2, 3};
   private static final int[] ОТ_НЕГО = new int[]{0, 1, -1, -2, -3};
   private static final int ПРОСТОР = 512;
   private static final int[][] СТОРОНЫ = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

   private Дорога() {
   }

   static Ответ спросить(BoryaEntity who, class_1657 ты) {
      class_1937 мир = who.method_37908();
      double рост = (double)who.method_17682();
      class_2338 твои = Terrain.footing(мир, ты.method_24515(), рост);
      class_2338 его = Terrain.footing(мир, who.method_24515(), рост);
      if (Terrain.standable(мир, твои, рост) && Terrain.standable(мир, его, рост)) {
         Итог оттуда = обойти(мир, твои, рост, К_ТЕБЕ, 512, true, (клетка) -> true, (клетка) -> рядом(клетка, его));
         if (оттуда == Итог.ЗАКРЫТО) {
            return Ответ.НЕТ;
         } else if (оттуда == Итог.ДОШЁЛ) {
            return Ответ.ЕСТЬ;
         } else {
            return обойти(мир, его, рост, ОТ_НЕГО, 512, true, (клетка) -> true, (клетка) -> рядом(клетка, твои)) == Итог.ЗАКРЫТО ? Ответ.НЕТ : Ответ.ЕСТЬ;
         }
      } else {
         return Ответ.НЕ_ПОНЯТЬ;
      }
   }

   private static boolean рядом(class_2338 клетка, class_2338 цель) {
      return клетка.method_10263() == цель.method_10263() && клетка.method_10260() == цель.method_10260() && Math.abs(клетка.method_10264() - цель.method_10264()) <= 1;
   }

   static Итог обойти(class_1937 мир, class_2338 от, double рост, int[] шаги, int предел, boolean вода, Predicate<class_2338> можно, Predicate<class_2338> цель) {
      Spots.Columns колонны = Spots.of(мир);
      ArrayDeque<class_2338> очередь = new ArrayDeque(List.of(от));
      Set<class_2338> были = new HashSet(List.of(от));

      while(!очередь.isEmpty()) {
         class_2338 здесь = (class_2338)очередь.poll();

         for(int[] с : СТОРОНЫ) {
            int x = здесь.method_10263() + с[0];
            int z = здесь.method_10260() + с[1];
            if (можно.test(new class_2338(x, здесь.method_10264(), z))) {
               if (!колонны.loaded(x, z)) {
                  return Итог.ОТКРЫТО;
               }

               for(int dy : шаги) {
                  class_2338 туда = new class_2338(x, здесь.method_10264() + dy, z);
                  if (годится(мир, туда, рост, вода) && были.add(туда)) {
                     if (цель.test(туда)) {
                        return Итог.ДОШЁЛ;
                     }

                     очередь.add(туда);
                  }
               }
            }
         }

         for(class_2338 туда : List.of(здесь.method_10084(), здесь.method_10074())) {
            if ((Terrain.climbable(мир, здесь) || Terrain.climbable(мир, туда)) && годится(мир, туда, рост, вода) && были.add(туда)) {
               if (цель.test(туда)) {
                  return Итог.ДОШЁЛ;
               }

               очередь.add(туда);
            }
         }

         if (были.size() >= предел) {
            return Итог.ОТКРЫТО;
         }
      }

      return Итог.ЗАКРЫТО;
   }

   private static boolean годится(class_1937 мир, class_2338 где, double рост, boolean вода) {
      class_2680 там = мир.method_8320(где);
      if (!вода && Terrain.wet(там)) {
         return false;
      } else {
         return Terrain.standable(мир, где, рост, там) || Terrain.shutGate(мир, где);
      }
   }

   static enum Ответ {
      НЕТ,
      ЕСТЬ,
      НЕ_ПОНЯТЬ;

      // $FF: synthetic method
      private static Ответ[] $values() {
         return new Ответ[]{НЕТ, ЕСТЬ, НЕ_ПОНЯТЬ};
      }
   }

   static enum Итог {
      ДОШЁЛ,
      ЗАКРЫТО,
      ОТКРЫТО;

      // $FF: synthetic method
      private static Итог[] $values() {
         return new Итог[]{ДОШЁЛ, ЗАКРЫТО, ОТКРЫТО};
      }
   }
}
