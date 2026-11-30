package net.donila.friend.fabric.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Route;
import net.donila.friend.move.Terrain;
import net.donila.friend.move.Thinker;
import net.minecraft.class_1937;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3481;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_2902.class_2903;

public final class BedShelter {
   static final int ДАЛЬ = 50;
   static final int ЗА_ТИК = 400;
   static final int ВНИЗ = 12;
   static final int ПО_ВЫСОТЕ = 24;
   static final int ПУТЕЙ = 8;
   static final int РЯДОМ_С_НЕУДАЧЕЙ = 3;
   private Шаг шаг;
   private class_2338 откуда;
   private HomeMemory.Дом дом;
   private int кольцо;
   private int вКольце;
   private final List<Место> кандидаты;
   private final List<class_2338> неудачи;
   private Thinker дорога;
   private Место пробуем;
   private Место нашёл;
   private int путей;
   private int столбов;
   private String итог;

   public BedShelter() {
      this.шаг = Шаг.НЕ_ИЩЕТ;
      this.кандидаты = new ArrayList();
      this.неудачи = new ArrayList();
      this.итог = "";
   }

   Место место() {
      return this.шаг == Шаг.НАШЁЛ ? this.нашёл : null;
   }

   boolean нет() {
      return this.шаг == Шаг.НЕТ;
   }

   String итог() {
      return this.итог;
   }

   void искать(BoryaEntity who, class_2338 откуда, Set<class_2338> кроме) {
      this.бросить();
      this.откуда = откуда.method_10062();
      this.дом = who.дом().дом();
      this.кольцо = 0;
      this.вКольце = 0;
      this.путей = 0;
      this.столбов = 0;
      this.кандидаты.clear();
      this.неудачи.clear();
      this.неудачи.addAll(кроме);
      this.нашёл = null;
      this.итог = "";
      this.шаг = Шаг.КОЛЬЦА;
   }

   void бросить() {
      if (this.дорога != null) {
         this.дорога.drop();
         this.дорога = null;
      }

      this.шаг = Шаг.НЕ_ИЩЕТ;
   }

   void tick(BoryaEntity who) {
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218) {
         class_3218 мир = (class_3218)var3;
         switch (this.шаг.ordinal()) {
            case 1 -> this.кольца(who, мир);
            case 2 -> this.ждатьДорогу(who);
         }

      }
   }

   private void кольца(BoryaEntity who, class_3218 мир) {
      for(int осталось = 400; осталось > 0; this.вКольце = 0) {
         if (this.кольцо > 50) {
            this.кандидаты.sort(Comparator.comparing((мx) -> !мx.вДоме()).thenComparingDouble(Место::даль));
            this.следующий(who);
            return;
         }

         int r = this.кольцо;

         int длина;
         for(длина = r == 0 ? 1 : 8 * r; this.вКольце < длина && осталось > 0; --осталось) {
            int[] dxz = наКольце(r, this.вКольце);
            if (dxz[0] * dxz[0] + dxz[1] * dxz[1] <= 2500) {
               ++this.столбов;
               Место м = this.вСтолбе(мир, this.откуда.method_10263() + dxz[0], this.откуда.method_10260() + dxz[1], (double)who.method_17682());
               if (м != null) {
                  this.кандидаты.add(м);
               }
            }

            ++this.вКольце;
         }

         if (this.вКольце < длина) {
            return;
         }

         ++this.кольцо;
      }

   }

   private static int[] наКольце(int r, int i) {
      if (r == 0) {
         return new int[]{0, 0};
      } else {
         int сторона = 2 * r;
         int грань = i / сторона;
         int шаг = i % сторона;
         int[] var10000;
         switch (грань) {
            case 0 -> var10000 = new int[]{-r + шаг, -r};
            case 1 -> var10000 = new int[]{r, -r + шаг};
            case 2 -> var10000 = new int[]{r - шаг, r};
            default -> var10000 = new int[]{-r, r - шаг};
         }

         return var10000;
      }
   }

   private Место вСтолбе(class_3218 мир, int x, int z, double рост) {
      if (!мир.method_8393(x >> 4, z >> 4)) {
         return null;
      } else {
         int верх = мир.method_8624(class_2903.field_13203, x, z);
         int низ = Math.max(верх - 12, this.откуда.method_10264() - 24);
         class_2338.class_2339 где = new class_2338.class_2339();

         for(int y = Math.min(верх, this.откуда.method_10264() + 24); y >= низ; --y) {
            где.method_10103(x, y, z);
            if (!(где.method_10262(this.откуда) > (double)2500.0F)) {
               Место м = место(мир, где.method_10062(), рост, this.дом, this.откуда);
               if (м != null) {
                  return м;
               }
            }
         }

         return null;
      }
   }

   static Место место(class_3218 мир, class_2338 голова, double рост, HomeMemory.Дом дом, class_2338 откуда) {
      if (!клетка(мир, голова)) {
         return null;
      } else {
         Место наКровать = null;

         for(class_2350 смотрит : class_2353.field_11062) {
            class_2338 встать = годится(мир, голова, смотрит, рост);
            if (встать != null) {
               Место м = new Место(голова, смотрит, встать, дом != null && BoryaBed.вДоме(дом, голова), Math.sqrt(голова.method_10262(откуда)));
               if (!встать.equals(голова)) {
                  return м;
               }

               if (наКровать == null) {
                  наКровать = м;
               }
            }
         }

         return наКровать;
      }
   }

   public static class_2338 годится(class_3218 мир, class_2338 голова, class_2350 смотрит, double рост) {
      class_2338 ноги = голова.method_10093(смотрит.method_10153());
      if (клетка(мир, голова) && клетка(мир, ноги)) {
         for(class_2338 половина : new class_2338[]{голова, ноги}) {
            for(class_2350 d : class_2353.field_11062) {
               class_2338 рядом = половина.method_10093(d);
               if (!рядом.equals(голова) && !рядом.equals(ноги) && мир.method_8316(рядом).method_15769() && Terrain.standable(мир, рядом, рост)) {
                  return рядом.method_10062();
               }
            }
         }

         if (пусто(мир, голова.method_10084()) && пусто(мир, голова.method_10086(2))) {
            return голова.method_10062();
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   static boolean клетка(class_3218 мир, class_2338 к) {
      class_2680 s = мир.method_8320(к);
      if (s.method_26227().method_15769() && !s.method_26164(class_3481.field_21952) && (s.method_26215() || s.method_45474())) {
         class_2338 под = к.method_10074();
         if (!мир.method_8320(под).method_26206(мир, под, class_2350.field_11036)) {
            return false;
         } else {
            return подКрышей(мир, к) && !уДвери(мир, к);
         }
      } else {
         return false;
      }
   }

   static boolean подКрышей(class_3218 мир, class_2338 к) {
      return мир.method_8598(class_2903.field_13197, к).method_10264() > к.method_10264() + 1;
   }

   private static boolean уДвери(class_3218 мир, class_2338 к) {
      for(class_2350 d : class_2353.field_11062) {
         class_2680 s = мир.method_8320(к.method_10093(d));
         if (s.method_26204() instanceof class_2323 || s.method_26204() instanceof class_2349 || s.method_26204() instanceof class_2533) {
            return true;
         }
      }

      return false;
   }

   private static boolean пусто(class_3218 мир, class_2338 к) {
      return мир.method_8320(к).method_26220(мир, к).method_1110() && мир.method_8316(к).method_15769();
   }

   private void следующий(BoryaEntity who) {
      this.кандидаты.removeIf((м) -> this.уНеудачи(м.голова()));
      if (this.кандидаты.isEmpty()) {
         this.кончить(String.format(Locale.ROOT, "под крышей мест нет до %d бл, столбов %d, путей %d", 50, this.столбов, this.путей));
      } else if (this.путей >= 8) {
         this.кончить(String.format(Locale.ROOT, "до %d ближних не дойти, столбов %d", this.путей, this.столбов));
      } else {
         this.пробуем = (Место)this.кандидаты.remove(0);
         ++this.путей;
         this.дорога = Thinker.start(who.method_37908(), who.method_24515(), this.пробуем.встать(), who.body(), (double)0.0F, false);
         this.шаг = Шаг.ПУТЬ;
      }
   }

   private void ждатьДорогу(BoryaEntity who) {
      if (this.дорога != null && this.дорога.ready()) {
         Route ответ = this.дорога.answer();
         this.дорога = null;
         if (ответ.reached()) {
            this.нашёл = this.пробуем;
            this.шаг = Шаг.НАШЁЛ;
            McFriend.LOGGER.info("Боря: навес для кровати — {} (столбов {}, путей {})", new Object[]{this.нашёл.словами(), this.столбов, this.путей});
         } else {
            McFriend.LOGGER.info("Боря: навес для кровати {} — не дойти: {}", this.пробуем.голова().method_23854(), ответ.why());
            this.неудачи.add(this.пробуем.голова());
            this.следующий(who);
         }
      }
   }

   private boolean уНеудачи(class_2338 где) {
      for(class_2338 н : this.неудачи) {
         if (н.method_19455(где) <= 3) {
            return true;
         }
      }

      return false;
   }

   private void кончить(String почему) {
      this.шаг = Шаг.НЕТ;
      this.итог = почему;
      McFriend.LOGGER.info("Боря: навеса для кровати нет — {}", почему);
   }

   static record Место(class_2338 голова, class_2350 смотрит, class_2338 встать, boolean вДоме, double даль) {
      class_2338 ноги() {
         return this.голова.method_10093(this.смотрит.method_10153());
      }

      String словами() {
         return String.format(Locale.ROOT, "%s%s, %.0f бл от старой, встать %s", this.голова.method_23854(), this.вДоме ? " в доме" : "", this.даль, this.встать.equals(this.голова) ? "на кровать" : "рядом");
      }
   }

   private static enum Шаг {
      НЕ_ИЩЕТ,
      КОЛЬЦА,
      ПУТЬ,
      НАШЁЛ,
      НЕТ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{НЕ_ИЩЕТ, КОЛЬЦА, ПУТЬ, НАШЁЛ, НЕТ};
      }
   }
}
