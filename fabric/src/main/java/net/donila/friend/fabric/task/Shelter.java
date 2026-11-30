package net.donila.friend.fabric.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Zones;
import net.donila.friend.move.Route;
import net.donila.friend.move.Terrain;
import net.donila.friend.move.Thinker;
import net.donila.friend.perception.Weather;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_2397;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3481;
import net.minecraft.class_1959.class_1963;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_2902.class_2903;

public final class Shelter {
   public static final double ДОМ = (double)24.0F;
   public static final int ДАЛЬ = 100;
   static final int ЗА_ТИК = 400;
   static final int ВНИЗ = 12;
   static final int ПО_ВЫСОТЕ = 24;
   static final int ПУТЕЙ = 8;
   static final int ВЫХОД = 24;
   static final int ВЫХОД_КЛЕТОК = 1500;
   static final int РЯДОМ_С_НЕУДАЧЕЙ = 3;
   static final double ОТОШЁЛ = (double)8.0F;
   static final int ЗАНОВО = 200;
   static final List<class_2248> ПЕЧКИ;
   private Шаг шаг;
   private class_2338 откуда;
   private long начат;
   private int кольцо;
   private int вКольце;
   private final List<Место> кандидаты;
   private final List<class_2338> неудачи;
   private final Set<class_2338> безВыхода;
   private final Map<class_2338, Long> плохие;
   static final int ПЛОХОЕ = 1200;
   private class_2338 спрятался;
   private Thinker дорога;
   private Место пробуем;
   private Место вДоме;
   private Место нашёл;
   private int путей;
   private int столбов;
   private String итог;
   static final int ВГЛУБЬ = 2;

   public Shelter() {
      this.шаг = Шаг.НЕ_ИЩЕТ;
      this.кандидаты = new ArrayList();
      this.неудачи = new ArrayList();
      this.безВыхода = new HashSet();
      this.плохие = new HashMap();
      this.итог = "";
   }

   public class_2338 спрятался() {
      return this.спрятался;
   }

   void спрятался(class_2338 где) {
      this.спрятался = где;
   }

   public Место место() {
      return this.шаг == Шаг.НАШЁЛ ? this.нашёл : null;
   }

   public boolean нет() {
      return this.шаг == Шаг.НЕТ;
   }

   public boolean ищет() {
      return this.шаг == Шаг.ДОМ || this.шаг == Шаг.КОЛЬЦА || this.шаг == Шаг.ПУТЬ;
   }

   public String словами() {
      String var10000;
      switch (this.шаг.ordinal()) {
         case 0 -> var10000 = "не ищет";
         case 4 -> var10000 = this.нашёл.словами();
         case 5 -> var10000 = "укрытия нет — " + this.итог;
         default -> var10000 = String.format(Locale.ROOT, "ищет: кольцо %d, путей %d", this.кольцо, this.путей);
      }

      return var10000;
   }

   public int путей() {
      return this.путей;
   }

   public int столбов() {
      return this.столбов;
   }

   public void искать(BoryaEntity who) {
      this.бросить();
      this.откуда = who.method_24515();
      this.начат = who.method_37908().method_8510();
      this.кольцо = 0;
      this.вКольце = 0;
      this.путей = 0;
      this.столбов = 0;
      this.кандидаты.clear();
      this.неудачи.clear();
      this.безВыхода.clear();
      this.нашёл = null;
      this.вДоме = null;
      long сейчас = who.method_37908().method_8510();
      this.плохие.values().removeIf((до) -> до <= сейчас);
      this.неудачи.addAll(this.плохие.keySet());
      this.вДоме = вДоме(who);
      if (this.вДоме != null && this.уНеудачи(this.вДоме.где())) {
         this.вДоме = null;
      }

      if (this.вДоме != null) {
         this.пробовать(who, this.вДоме);
         this.шаг = Шаг.ДОМ;
      } else if (сухоТут(who)) {
         this.нашёл(who, new Место(who.method_24515(), Вид.ТУТ, (double)0.0F, 0));
      } else {
         this.шаг = Шаг.КОЛЬЦА;
      }
   }

   public void неудача(BoryaEntity who, class_2338 где) {
      this.плохие.put(где, who.method_37908().method_8510() + 1200L);
      this.искать(who);
   }

   public void бросить() {
      if (this.дорога != null) {
         this.дорога.drop();
         this.дорога = null;
      }

      this.шаг = Шаг.НЕ_ИЩЕТ;
   }

   public void tick(BoryaEntity who) {
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         Weather.Сводка погода = who.погода().сейчас();
         boolean дождь = погода.что() == Weather.Осадки.ДОЖДЬ || погода.что() == Weather.Осадки.ГРОЗА;
         boolean нужно = дождь && (погода.где() == Weather.Где.НА_НЁМ || погода.где() == Weather.Где.УКРЫТ);
         if (!нужно) {
            if (this.шаг != Шаг.НЕ_ИЩЕТ) {
               this.бросить();
            }

            this.спрятался = null;
         } else {
            if (this.спрятался == null && who.погода().вУкрытии()) {
               this.спрятался = who.method_24515();
            }

            if (!(who.tasks().current() instanceof Hide)) {
               long сейчас = мир.method_8510();
               boolean вытолкнули = this.шаг == Шаг.НАШЁЛ && this.нашёл.вид() == Вид.ТУТ && погода.где() == Weather.Где.НА_НЁМ;
               boolean устарел = this.шаг == Шаг.НЕ_ИЩЕТ || вытолкнули || (this.шаг == Шаг.НАШЁЛ || this.шаг == Шаг.НЕТ) && (сейчас - this.начат >= 200L || Math.sqrt(who.method_24515().method_10262(this.откуда)) > (double)8.0F);
               if (устарел) {
                  this.искать(who);
               }

               switch (this.шаг.ordinal()) {
                  case 1:
                  case 3:
                     this.ждатьДорогу(who);
                     break;
                  case 2:
                     this.кольца(who, мир);
               }

            }
         }
      }
   }

   static Место вДоме(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null) {
         class_1937 var3 = who.method_37908();
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            double даль = Math.hypot(дом.x() - who.method_23317(), дом.z() - who.method_23321());
            if (даль > (double)24.0F) {
               return null;
            }

            Zones.Зона зона = new Zones.Зона(вДвойные(дом.углыX()), вДвойные(дом.углыZ()), дом.низ(), дом.верх(), 0);
            List<class_2338> места = new ArrayList();

            for(class_2338 м : HomeGuess.места(мир, зона, (double)who.method_17682())) {
               if (сухо(мир, м)) {
                  места.add(м);
               }
            }

            if (места.isEmpty()) {
               return null;
            }

            class_2338 печка = печка(мир, дом);
            class_2338 куда;
            if (печка != null) {
               куда = (class_2338)места.stream().min(Comparator.comparingDouble((мx) -> мx.method_10262(печка))).orElseThrow();
            } else {
               double x = места.stream().mapToDouble(class_2382::method_10263).average().orElse((double)0.0F);
               double y = места.stream().mapToDouble(class_2382::method_10264).average().orElse((double)0.0F);
               double z = места.stream().mapToDouble(class_2382::method_10260).average().orElse((double)0.0F);
               куда = (class_2338)места.stream().min(Comparator.comparingDouble((мx) -> мx.method_10268(x, y, z))).orElseThrow();
            }

            return new Место(куда, печка != null ? Вид.ДОМ_У_ПЕЧКИ : Вид.ДОМ, Math.sqrt(who.method_24515().method_10262(куда)), 0);
         }
      }

      return null;
   }

   private static double[] вДвойные(float[] из) {
      double[] в = new double[из.length];

      for(int i = 0; i < из.length; ++i) {
         в[i] = (double)из[i];
      }

      return в;
   }

   public static boolean дома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && !(who.method_23318() < (double)(дом.низ() - 1)) && !(who.method_23318() > (double)(дом.верх() + 1))) {
         Zones.Зона зона = new Zones.Зона(вДвойные(дом.углыX()), вДвойные(дом.углыZ()), дом.низ(), дом.верх(), 0);
         return HomeGuess.внутри(зона, who.method_23317(), who.method_23321());
      } else {
         return false;
      }
   }

   public static class_2338 печкаДома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      class_2338 var10000;
      if (дом != null) {
         class_1937 var3 = who.method_37908();
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            var10000 = печка(мир, дом);
            return var10000;
         }
      }

      var10000 = null;
      return var10000;
   }

   private static class_2338 печка(class_3218 мир, HomeMemory.Дом дом) {
      double минX = Double.MAX_VALUE;
      double максX = -Double.MAX_VALUE;
      double минZ = Double.MAX_VALUE;
      double максZ = -Double.MAX_VALUE;

      for(int i = 0; i < дом.углыX().length; ++i) {
         минX = Math.min(минX, (double)дом.углыX()[i]);
         максX = Math.max(максX, (double)дом.углыX()[i]);
         минZ = Math.min(минZ, (double)дом.углыZ()[i]);
         максZ = Math.max(максZ, (double)дом.углыZ()[i]);
      }

      class_2338 лучшая = null;
      double лучше = Double.MAX_VALUE;
      class_2338.class_2339 где = new class_2338.class_2339();

      for(int x = (int)Math.floor(минX); x <= (int)Math.ceil(максX); ++x) {
         for(int z = (int)Math.floor(минZ); z <= (int)Math.ceil(максZ); ++z) {
            for(int y = дом.низ(); y <= дом.верх(); ++y) {
               class_2680 блок = мир.method_8320(где.method_10103(x, y, z));
               if (ПЕЧКИ.contains(блок.method_26204())) {
                  double д = Math.hypot((double)x + (double)0.5F - дом.x(), (double)z + (double)0.5F - дом.z());
                  if (д < лучше) {
                     лучше = д;
                     лучшая = где.method_10062();
                  }
               }
            }
         }
      }

      return лучшая;
   }

   private void кольца(BoryaEntity who, class_3218 мир) {
      int осталось = 400;

      while(осталось > 0) {
         if (this.кольцо > 100) {
            if (!this.кандидаты.isEmpty()) {
               this.следующий(who);
            } else {
               this.кончить(who, String.format(Locale.ROOT, "искал до %d бл, столбов %d, путей %d", 100, this.столбов, this.путей));
            }

            return;
         }

         int r = this.кольцо;

         int длина;
         for(длина = r == 0 ? 1 : 8 * r; this.вКольце < длина && осталось > 0; --осталось) {
            int[] dxz = наКольце(r, this.вКольце);
            if (dxz[0] * dxz[0] + dxz[1] * dxz[1] <= 10000) {
               ++this.столбов;
               class_2338 сухая = вСтолбе(мир, this.откуда, this.откуда.method_10263() + dxz[0], this.откуда.method_10260() + dxz[1], (double)who.method_17682());
               if (сухая != null && !this.уНеудачи(сухая)) {
                  class_2338 глубже = вглубь(мир, сухая, (double)who.method_17682());
                  Вид вид = !подКрышей(мир, глубже) ? Вид.СУХО : (подЛиствой(мир, глубже) ? Вид.ЛИСТВА : Вид.КРЫША);
                  this.кандидаты.add(new Место(глубже, вид, Math.sqrt(this.откуда.method_10262(сухая)), 0));
               }
            }

            ++this.вКольце;
         }

         if (this.вКольце < длина) {
            return;
         }

         ++this.кольцо;
         this.вКольце = 0;
         if (this.кандидаты.stream().anyMatch((м) -> м.даль() <= (double)this.кольцо)) {
            this.следующий(who);
            return;
         }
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

   static class_2338 вСтолбе(class_3218 мир, class_2338 откуда, int x, int z, double рост) {
      if (!мир.method_8393(x >> 4, z >> 4)) {
         return null;
      } else {
         int верх = мир.method_8624(class_2903.field_13203, x, z);
         int низ = Math.max(верх - 12, откуда.method_10264() - 24);
         class_2338.class_2339 где = new class_2338.class_2339();

         for(int y = Math.min(верх, откуда.method_10264() + 24); y >= низ; --y) {
            где.method_10103(x, y, z);
            if (мир.method_8316(где).method_15769() && Terrain.standable(мир, где, рост) && сухо(мир, где)) {
               return где.method_10062();
            }
         }

         return null;
      }
   }

   static class_2338 вглубь(class_3218 мир, class_2338 клетка, double рост) {
      class_2338 лучшая = клетка;
      int больше = сухихВокруг(мир, клетка, рост);
      double ближе = (double)0.0F;

      for(int dx = -2; dx <= 2; ++dx) {
         for(int dz = -2; dz <= 2; ++dz) {
            for(int dy = -1; dy <= 1; ++dy) {
               class_2338 та = клетка.method_10069(dx, dy, dz);
               if (!та.equals(клетка) && мир.method_8316(та).method_15769() && Terrain.standable(мир, та, рост) && сухо(мир, та)) {
                  int сухих = сухихВокруг(мир, та, рост);
                  double даль = Math.sqrt(та.method_10262(клетка));
                  if (сухих > больше || сухих == больше && даль < ближе) {
                     лучшая = та;
                     больше = сухих;
                     ближе = даль;
                  }
               }
            }
         }
      }

      return лучшая;
   }

   private static int сухихВокруг(class_3218 мир, class_2338 клетка, double рост) {
      int сухих = 0;

      for(int dx = -1; dx <= 1; ++dx) {
         for(int dz = -1; dz <= 1; ++dz) {
            class_2338 сосед = клетка.method_10069(dx, 0, dz);
            if ((dx != 0 || dz != 0) && Terrain.standable(мир, сосед, рост) && сухо(мир, сосед)) {
               ++сухих;
            }
         }
      }

      return сухих;
   }

   static boolean сухо(class_3218 мир, class_2338 ноги) {
      return Weather.падает(мир, ноги) == class_1963.field_9384 && Weather.падает(мир, ноги.method_10084()) == class_1963.field_9384 && (подКрышей(мир, ноги) || мир.method_8419());
   }

   static boolean подКрышей(class_3218 мир, class_2338 ноги) {
      return мир.method_8598(class_2903.field_13197, ноги).method_10264() > ноги.method_10264() + 1;
   }

   private static boolean сухоТут(BoryaEntity who) {
      class_1937 var2 = who.method_37908();
      boolean var10000;
      if (var2 instanceof class_3218 мир) {
         if (сухо(мир, who.method_24515())) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   private static boolean подЛиствой(class_3218 мир, class_2338 ноги) {
      class_2338.class_2339 где = new class_2338.class_2339();
      int верх = мир.method_8598(class_2903.field_13197, ноги).method_10264();

      for(int y = ноги.method_10264() + 2; y < верх; ++y) {
         class_2680 блок = мир.method_8320(где.method_10103(ноги.method_10263(), y, ноги.method_10260()));
         if (блок.method_26204() instanceof class_2397) {
            return true;
         }

         if (блок.method_51366() || !блок.method_26227().method_15769()) {
            return false;
         }
      }

      return false;
   }

   private boolean уНеудачи(class_2338 где) {
      for(class_2338 н : this.неудачи) {
         if (н.method_19455(где) <= 3) {
            return true;
         }
      }

      return false;
   }

   private void следующий(BoryaEntity who) {
      while(true) {
         this.кандидаты.removeIf((мx) -> this.уНеудачи(мx.где()));
         this.кандидаты.sort(Comparator.comparingDouble(Место::даль));
         boolean кольцаЕщё = this.кольцо <= 100;
         if (this.кандидаты.isEmpty() || кольцаЕщё && ((Место)this.кандидаты.get(0)).даль() > (double)this.кольцо) {
            if (кольцаЕщё) {
               this.шаг = Шаг.КОЛЬЦА;
            } else {
               this.кончить(who, String.format(Locale.ROOT, "искал до %d бл, столбов %d, путей %d", 100, this.столбов, this.путей));
            }

            return;
         }

         Место м = (Место)this.кандидаты.get(0);
         boolean знаю = this.безВыхода.contains(м.где());
         class_1937 var6 = who.method_37908();
         if (var6 instanceof class_3218 мир) {
            if (!this.выход(мир, м.где(), (double)who.method_17682())) {
               this.кандидаты.remove(0);
               if (!знаю) {
                  McFriend.LOGGER.info("Боря: укрытие {} в {} — выхода на улицу нет", м.вид().слово, м.где().method_23854());
               }
               continue;
            }
         }

         if (this.путей >= 8) {
            this.кончить(who, String.format(Locale.ROOT, "до %d ближних не дойти, столбов %d", this.путей, this.столбов));
            return;
         }

         this.пробовать(who, (Место)this.кандидаты.remove(0));
         this.шаг = Шаг.ПУТЬ;
         return;
      }
   }

   private boolean выход(class_3218 мир, class_2338 откуда, double рост) {
      if (this.безВыхода.contains(откуда)) {
         return false;
      } else if (!подКрышей(мир, откуда)) {
         return true;
      } else {
         Map<class_2338, Integer> шагов = new HashMap();
         ArrayDeque<class_2338> очередь = new ArrayDeque();
         шагов.put(откуда, 0);
         очередь.add(откуда);
         boolean упёрся = false;
         List<class_2338> куда = new ArrayList(6);

         while(!очередь.isEmpty()) {
            class_2338 тут = (class_2338)очередь.poll();
            int ш = (Integer)шагов.get(тут);
            if (ш >= 24) {
               упёрся = true;
            } else {
               куда.clear();

               for(class_2350 к : class_2353.field_11062) {
                  for(int dy = 1; dy >= -3; --dy) {
                     куда.add(тут.method_10069(к.method_10148(), dy, к.method_10165()));
                  }
               }

               куда.add(тут.method_10084());
               куда.add(тут.method_10074());

               for(class_2338 та : куда) {
                  if (!шагов.containsKey(та)) {
                     if (!мир.method_8393(та.method_10263() >> 4, та.method_10260() >> 4)) {
                        упёрся = true;
                     } else if (шагнуть(мир, тут, та, рост)) {
                        if (!подКрышей(мир, та)) {
                           return true;
                        }

                        if (шагов.size() >= 1500) {
                           this.безВыхода.add(откуда);
                           return false;
                        }

                        шагов.put(та, ш + 1);
                        очередь.add(та);
                     }
                  }
               }
            }
         }

         if (упёрся) {
            this.безВыхода.add(откуда);
         } else {
            this.безВыхода.addAll(шагов.keySet());
         }

         return false;
      }
   }

   private static boolean шагнуть(class_3218 мир, class_2338 тут, class_2338 та, double рост) {
      if (!Terrain.standable(мир, та, рост)) {
         return false;
      } else {
         int клеток = Math.max(1, (int)Math.ceil(рост));
         int dy = та.method_10264() - тут.method_10264();
         if (та.method_10263() == тут.method_10263() && та.method_10260() == тут.method_10260()) {
            return лазалка(мир, та) || dy > 0 && лазалка(мир, тут);
         } else if (dy > 0) {
            for(int k = 1; k <= клеток; ++k) {
               if (!Terrain.passable(мир, тут.method_10086(k))) {
                  return false;
               }
            }

            return true;
         } else {
            for(int y = та.method_10264() + клеток; y <= тут.method_10264() + клеток - 1; ++y) {
               if (!Terrain.passable(мир, new class_2338(та.method_10263(), y, та.method_10260()))) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   private static boolean лазалка(class_3218 мир, class_2338 где) {
      return мир.method_8320(где).method_26164(class_3481.field_22414);
   }

   private void пробовать(BoryaEntity who, Место место) {
      this.пробуем = место;
      ++this.путей;
      this.дорога = Thinker.start(who.method_37908(), who.method_24515(), место.где(), who.body(), (double)0.0F, false);
   }

   private void ждатьДорогу(BoryaEntity who) {
      if (this.дорога != null && this.дорога.ready()) {
         Route ответ = this.дорога.answer();
         this.дорога = null;
         if (ответ.reached()) {
            this.нашёл(who, new Место(this.пробуем.где(), this.пробуем.вид(), this.пробуем.даль(), ответ.size()));
         } else {
            McFriend.LOGGER.info("Боря: укрытие {} в {} — не дойти: {}", new Object[]{this.пробуем.вид().слово, this.пробуем.где().method_23854(), ответ.why()});
            this.неудачи.add(this.пробуем.где());
            if (this.шаг == Шаг.ДОМ) {
               if (сухоТут(who)) {
                  this.нашёл(who, new Место(who.method_24515(), Вид.ТУТ, (double)0.0F, 0));
               } else {
                  this.шаг = Шаг.КОЛЬЦА;
               }

            } else {
               this.следующий(who);
            }
         }
      }
   }

   private void нашёл(BoryaEntity who, Место место) {
      this.нашёл = место;
      this.шаг = Шаг.НАШЁЛ;
      this.итог = "";
      McFriend.LOGGER.info("Боря: укрытие — {} ({}; столбов {}, путей {})", new Object[]{место.словами(), место.где().method_23854(), this.столбов, this.путей});
   }

   private void кончить(BoryaEntity who, String почему) {
      this.шаг = Шаг.НЕТ;
      this.итог = почему;
      McFriend.LOGGER.info("Боря: укрытия нет — {}", почему);
   }

   static {
      ПЕЧКИ = List.of(class_2246.field_10181, class_2246.field_16334, class_2246.field_16333, class_2246.field_17350, class_2246.field_23860);
   }

   public static enum Вид {
      ТУТ("уже в укрытии"),
      ДОМ("дом"),
      ДОМ_У_ПЕЧКИ("дом, у печки"),
      КРЫША("под крышей"),
      ЛИСТВА("под листвой"),
      СУХО("на сухом, где дождя нет");

      public final String слово;

      private Вид(String слово) {
         this.слово = слово;
      }

      // $FF: synthetic method
      private static Вид[] $values() {
         return new Вид[]{ТУТ, ДОМ, ДОМ_У_ПЕЧКИ, КРЫША, ЛИСТВА, СУХО};
      }
   }

   public static record Место(class_2338 где, Вид вид, double даль, int ходов) {
      public String словами() {
         return this.вид == Вид.ТУТ ? this.вид.слово : String.format(Locale.ROOT, "%s, %.0f бл, ходов %d", this.вид.слово, this.даль, this.ходов);
      }
   }

   private static enum Шаг {
      НЕ_ИЩЕТ,
      ДОМ,
      КОЛЬЦА,
      ПУТЬ,
      НАШЁЛ,
      НЕТ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{НЕ_ИЩЕТ, ДОМ, КОЛЬЦА, ПУТЬ, НАШЁЛ, НЕТ};
      }
   }
}
