package net.donila.friend.fabric.home;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Structures;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2244;
import net.minecraft.class_2248;
import net.minecraft.class_2281;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2519;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3481;
import net.minecraft.class_3708;
import net.minecraft.class_7923;

public final class HomeEvents {
   public static final String ОБУСТРАИВАЕТ = "дом обустраивает";
   public static final String ПОЧТИ_ДОМ = "дом почти";
   public static final String СТАЛ_ДОМ = "дом стал";
   public static final int ДАЛЬ_БОРИ = 32;
   public static final long ОКНО = 2400L;
   public static final int НУЖНО_БЛОКОВ = 20;
   public static final double ПОРОГ_ВЕЩИ = 0.35;
   public static final double ПОРОГ_ПОЧТИ = 0.65;
   public static final long ПОСЛЕ_ПРЕДЫДУЩЕГО = 6000L;
   public static final long ОТЛОЖИТЬ = 1200L;
   public static final long ПЕРЕРЫВ = 12000L;
   private static final double ТОТ_ЖЕ = (double)4.0F;
   public static final int У_ПОСТРОЙКИ = 3;
   private final List<Место> места = new ArrayList();
   private final List<double[]> выше = new ArrayList();
   private final List<double[]> домом = new ArrayList();
   private long последнее = -4611686018427387904L;
   private Ждёт ждёт;
   private Пункт пункт;
   private Как было;
   private Set<String> метки = Set.of();
   private String последняя;
   private Сказано звучит;
   static final String СВОЙ_В_ДЕРЕВНЕ = "свой в деревне";
   static final int У_ДЕРЕВНИ = 16;

   public Как было() {
      return this.было;
   }

   public Пункт пункт() {
      return this.пункт;
   }

   public Set<String> метки() {
      return this.метки;
   }

   public boolean ждёт() {
      return this.ждёт != null;
   }

   public boolean тыУПостройки(class_1657 ты) {
      return this.ждёт != null && ты != null && у(this.ждёт.зона(), ты);
   }

   private static boolean у(Zones.Зона з, class_1657 ты) {
      return ты.method_23318() >= (double)(з.низ() - 3) && ты.method_23318() <= (double)(з.верх() + 3) && HomeGuess.рядом(з, ты.method_23317(), ты.method_23321(), 3);
   }

   public Zones.Зона зона() {
      return this.ждёт == null ? null : this.ждёт.зона();
   }

   public boolean тыВДоме(class_1657 ты) {
      if (this.ждёт != null && ты != null) {
         Zones.Зона з = this.ждёт.зона();
         return ты.method_23318() >= (double)(з.низ() - 1) && ты.method_23318() <= (double)(з.верх() + 1) && HomeGuess.внутри(з, ты.method_23317(), ты.method_23321());
      } else {
         return false;
      }
   }

   public boolean отложена(long сейчас) {
      return this.ждёт != null && сейчас - this.ждёт.место().отложено < 1200L;
   }

   public void отложить(long сейчас) {
      if (this.ждёт != null) {
         this.ждёт.место().отложено = сейчас;
      }

   }

   public Сказано приготовить(BoryaEntity who) {
      if (this.ждёт == null) {
         return null;
      } else {
         Ждёт ж = this.ждёт;
         Lines.Фраза фраза = фраза(who, ж);
         List<Вещь> вещи = фраза.наВещи() ? новыеВещи(who.method_37908(), ж.зона(), ж.место(), who.method_33571()) : List.of();
         return new Сказано(фраза, вещи, ж.место(), ж.пункт());
      }
   }

   public String готовая() {
      return this.ждёт != null && this.ждёт.место().готова != null && this.ждёт.место().готовПункт == this.ждёт.пункт() ? this.ждёт.место().готова.текст() : null;
   }

   public String сказаноПоследним() {
      return this.последняя;
   }

   public void говорит(Сказано сказано) {
      this.звучит = сказано;
   }

   public void договорил() {
      this.звучит = null;
   }

   public int новыхВещей(class_1937 level) {
      return this.ждёт == null ? -1 : новыеВещи(level, this.ждёт.зона(), this.ждёт.место(), class_243.field_1353).size();
   }

   private static Lines.Фраза фраза(BoryaEntity who, Ждёт ж) {
      Место м = ж.место();
      if (м.готова == null || м.готовПункт != ж.пункт()) {
         м.готова = ж.пункт() == Пункт.НАЧАЛ && ж.метки().contains("свой в деревне") ? Lines.про(ж.пункт().файл, who, who.met(), who.method_59922(), ж.метки(), Set.of("свой в деревне")) : Lines.про(ж.пункт().файл, who, who.met(), who.method_59922(), ж.метки());
         м.готовПункт = ж.пункт();
      }

      return м.готова;
   }

   public void сбросить() {
      this.последнее = -4611686018427387904L;
      this.места.clear();
      this.выше.clear();
      this.домом.clear();
      this.ждёт = null;
      this.пункт = null;
      this.было = null;
      this.метки = Set.of();
      this.последняя = null;
      this.звучит = null;
   }

   public void проверить(BoryaEntity who, class_3222 игрок, List<HomeGuess.Оценка> рядом) {
      class_3218 мир = игрок.method_51469();
      long сейчас = мир.method_8510();
      List<double[]> прошлые = new ArrayList(this.выше);
      List<double[]> былиДомом = new ArrayList(this.домом);
      this.выше.clear();
      this.домом.clear();

      for(HomeGuess.Оценка о : рядом) {
         if (о.вероятность() >= 0.65) {
            this.выше.add(середина(о));
         }

         if (this.ступень(о) == HomeGuess.Ступень.ДОМ) {
            this.домом.add(середина(о));
         }
      }

      if (!this.пунктПервый(who, мир, рядом, сейчас)) {
         this.пунктВторой(who, мир, рядом, прошлые, сейчас);
         this.пунктТретий(who, мир, рядом, былиДомом, сейчас);
      }

      this.вОчередь(игрок, рядом, сейчас);
   }

   private boolean пунктПервый(BoryaEntity who, class_3218 мир, List<HomeGuess.Оценка> рядом, long сейчас) {
      if (сейчас - this.последнее < 12000L) {
         return false;
      } else {
         List<class_2338> свежие = Placed.of(мир).свежие(who.method_24515(), 32, сейчас - 2400L);
         if (свежие.isEmpty()) {
            return false;
         } else {
            Iterator var7 = свежие.iterator();

            class_2680 state;
            HomeGuess.Оценка о;
            float чужие;
            float природа;
            Structures.Постройка постройка;
            Как как;
            Set<String> метки;
            while(true) {
               if (!var7.hasNext()) {
                  for(HomeGuess.Оценка о : рядом) {
                     if (this.место(о) == null && !другойДом(who, о)) {
                        int свежих = 0;

                        for(class_2338 p : свежие) {
                           if (внутри(о, p)) {
                              ++свежих;
                           }
                        }

                        if (свежих >= 20 && свежих * 2 >= о.зона().клеток()) {
                           this.событие(who, о, Как.СТРОИТ, своё(мир, о), сейчас, String.format(Locale.ROOT, "%d свежих из %d", свежих, о.зона().клеток()));
                           return true;
                        }
                     }
                  }

                  return false;
               }

               class_2338 p = (class_2338)var7.next();
               state = мир.method_8320(p);
               if (вещь(state)) {
                  о = зона(рядом, p);
                  if (о != null && о.есть(HomeGuess.Улика.КОРОБКА) && !(о.вероятность() < 0.35) && !(о.признаки().природные() < 0.5F) && this.место(о) == null && !другойДом(who, о)) {
                     чужие = о.признаки().чужие();
                     природа = о.признаки().природные() - чужие;
                     постройка = Structures.какая(мир, p);
                     метки = new LinkedHashSet();
                     if (постройка != null) {
                        как = Как.ЧУЖОЙ;
                        метки.addAll(постройка.метки());
                        break;
                     }

                     if (природа >= 0.5F) {
                        как = Как.ПЕЩЕРА;
                        break;
                     }

                     if (чужие >= 0.5F) {
                        как = Как.ЧУЖОЙ;
                        метки.add("чужая постройка");
                        break;
                     }
                  }
               }
            }

            this.событие(who, о, как, метки, сейчас, String.format(Locale.ROOT, "поставил %s%s; стены: природа %.0f%%, чужое %.0f%%", state.method_26204().method_9518().getString(), постройка != null && !постройка.часть().isEmpty() ? "; часть " + постройка.часть() : "", природа * 100.0F, чужие * 100.0F));
            return true;
         }
      }
   }

   private void пунктВторой(BoryaEntity who, class_3218 мир, List<HomeGuess.Оценка> рядом, List<double[]> прошлые, long сейчас) {
      for(HomeGuess.Оценка о : рядом) {
         if (!(о.вероятность() < 0.65) && держалось(прошлые, о) && !другойДом(who, о)) {
            Место м = this.место(о);
            if (м == null) {
               if (сейчас - this.последнее < 12000L) {
                  continue;
               }

               Set<String> постройка = new LinkedHashSet();
               Как как = какУстроено(мир, о, постройка);
               м = this.событие(who, о, как, постройка, сейчас, String.format(Locale.ROOT, "место уже %.0f%%, а пункт 1 про него не звучал", о.вероятность() * (double)100.0F));
            }

            if (!м.положен[Пункт.ПОЧТИ.ordinal()]) {
               м.положен[Пункт.ПОЧТИ.ordinal()] = true;
               Set<String> метки = new LinkedHashSet(м.метки);
               метки.add(о.ступень().слово);
               this.метки = Collections.unmodifiableSet(метки);
               who.diary().write(сейчас, "дом почти", String.join(", ", метки), "", 1, "", String.format(Locale.ROOT, "%.0f%%, у %.0f %.0f", о.вероятность() * (double)100.0F, м.x, м.z));
               return;
            }
         }
      }

   }

   private void пунктТретий(BoryaEntity who, class_3218 мир, List<HomeGuess.Оценка> рядом, List<double[]> былиДомом, long сейчас) {
      for(HomeGuess.Оценка о : рядом) {
         if (держалось(this.домом, о) && держалось(былиДомом, о) && !другойДом(who, о)) {
            Место м = this.место(о);
            if (м == null) {
               if (сейчас - this.последнее < 12000L) {
                  continue;
               }

               Set<String> постройка = new LinkedHashSet();
               Как как = какУстроено(мир, о, постройка);
               м = this.событие(who, о, как, постройка, сейчас, String.format(Locale.ROOT, "место уже дом, %.0f%%, а пункт 1 про него не звучал", о.вероятность() * (double)100.0F));
            }

            if (!м.положен[Пункт.ДОМ.ordinal()]) {
               Set<String> метки = new LinkedHashSet(м.метки);
               метки.add(о.ступень().слово);
               String где = String.format(Locale.ROOT, "%.0f%%, у %.0f %.0f", о.вероятность() * (double)100.0F, м.x, м.z);
               if (!м.положен[Пункт.ПОЧТИ.ordinal()]) {
                  м.положен[Пункт.ПОЧТИ.ordinal()] = true;
                  who.diary().write(сейчас, "дом почти", String.join(", ", метки), "", 1, "", где + ", вместе с пунктом 3");
               }

               м.положен[Пункт.ДОМ.ordinal()] = true;
               this.метки = Collections.unmodifiableSet(метки);
               who.diary().write(сейчас, "дом стал", String.join(", ", метки), "", 1, "", где);
               return;
            }
         }
      }

   }

   private HomeGuess.Ступень ступень(HomeGuess.Оценка о) {
      Место м = this.место(о);
      if (м == null) {
         return о.ступень();
      } else {
         м.ступень = HomeGuess.ступень(о.вероятность(), м.ступень);
         return м.ступень;
      }
   }

   private static boolean держалось(List<double[]> прошлые, HomeGuess.Оценка о) {
      double[] с = середина(о);

      for(double[] было : прошлые) {
         if (Math.hypot(было[0] - с[0], было[1] - с[1]) <= (double)4.0F || HomeGuess.внутри(о.зона(), было[0], было[1])) {
            return true;
         }
      }

      return false;
   }

   private static Set<String> своё(class_3218 мир, HomeGuess.Оценка о) {
      Set<String> метки = new LinkedHashSet();
      double[] с = середина(о);
      class_2338 где = class_2338.method_49637(с[0], (double)о.зона().низ(), с[1]);
      Structures.Постройка игры = Structures.какая(мир, где);
      if (игры != null && игры.метки().contains("деревня") || мир.method_19500(где) || Structures.уДеревни(мир, где, 16)) {
         метки.add("свой в деревне");
      }

      return метки;
   }

   private static Как какУстроено(class_3218 мир, HomeGuess.Оценка о, Set<String> постройка) {
      double[] с = середина(о);
      Structures.Постройка игры = Structures.какая(мир, class_2338.method_49637(с[0], (double)о.зона().низ(), с[1]));
      if (игры != null) {
         if (о.признаки().природные() < 0.5F) {
            постройка.addAll(своё(мир, о));
            return Как.СТРОИТ;
         } else {
            постройка.addAll(игры.метки());
            return Как.ЧУЖОЙ;
         }
      } else {
         float чужие = о.признаки().чужие();
         if (о.признаки().природные() - чужие >= 0.5F) {
            return Как.ПЕЩЕРА;
         } else if (чужие >= 0.5F) {
            постройка.add("чужая постройка");
            return Как.ЧУЖОЙ;
         } else {
            return Как.СТРОИТ;
         }
      }
   }

   private void вОчередь(class_3222 игрок, List<HomeGuess.Оценка> рядом, long сейчас) {
      HomeGuess.Оценка выбрал = null;
      Место место = null;
      Пункт какой = null;
      boolean тамТы = false;

      for(HomeGuess.Оценка о : рядом) {
         Место м = this.место(о);
         Пункт п = м == null ? null : м.следующий(сейчас);
         if (п != null) {
            boolean ты = у(о.зона(), игрок);
            if (выбрал == null || ты && !тамТы) {
               выбрал = о;
               место = м;
               какой = п;
               тамТы = ты;
            }
         }
      }

      if (выбрал != null) {
         if (this.ждёт == null || this.ждёт.место() == место || тамТы && !this.тыУПостройки(игрок)) {
            Set<String> метки = new LinkedHashSet(место.метки);
            if (место.метки.contains(Как.ЧУЖОЙ.слово) && выбрал.признаки().природные() < 0.5F) {
               метки = new LinkedHashSet();
               метки.add(Как.СТРОИТ.слово);
               метки.addAll(своё(игрок.method_51469(), выбрал));
            }

            метки.add(выбрал.ступень().слово);
            this.ждёт = new Ждёт(какой, Collections.unmodifiableSet(метки), выбрал.зона(), место);
            this.пункт = какой;
         }
      }
   }

   public Сказано сказатьТебе(BoryaEntity who, Object чья) {
      if (this.ждёт == null) {
         return null;
      } else {
         Ждёт ж = this.ждёт;
         this.ждёт = null;
         ж.место().сказан[ж.пункт().ordinal()] = who.method_37908().method_8510();
         Lines.Фраза фраза = фраза(who, ж);
         ж.место().готова = null;
         ж.место().готовПункт = null;
         List<Вещь> вещи = фраза.наВещи() ? новыеВещи(who.method_37908(), ж.зона(), ж.место(), who.method_33571()) : List.of();
         McFriend.LOGGER.info("Боря: дом — {}{} — {}{}", new Object[]{String.join(", ", ж.метки()), ж.пункт() == Пункт.ПОЧТИ ? " (почти дом)" : (ж.пункт() == Пункт.ДОМ ? " (стало домом)" : ""), фраза.куски().isEmpty() ? "реплики нет, молчит" : "«" + фраза.текст() + "»", фраза.наВещи() ? "; новых вещей " + вещи.size() : ""});
         who.bubble().сказатьСЛицом(фраза, чья);
         this.последняя = фраза.текст();
         return new Сказано(фраза, вещи, ж.место(), ж.пункт());
      }
   }

   private Место событие(BoryaEntity who, HomeGuess.Оценка о, Как как, Set<String> постройка, long сейчас, String почему) {
      Set<String> своё = new LinkedHashSet();
      своё.add(как.слово);
      своё.addAll(постройка);
      Set<String> метки = new LinkedHashSet(своё);
      метки.add(о.ступень().слово);
      double[] середина = середина(о);
      Место м = new Место(середина[0], середина[1], Collections.unmodifiableSet(своё));
      м.положен[Пункт.НАЧАЛ.ordinal()] = true;
      м.ступень = о.ступень();
      this.места.add(м);
      this.последнее = сейчас;
      this.было = как;
      this.метки = Collections.unmodifiableSet(метки);
      who.diary().write(сейчас, "дом обустраивает", String.join(", ", метки), "", 1, "", String.format(Locale.ROOT, "%s, у %.0f %.0f", почему, середина[0], середина[1]));
      return м;
   }

   private Место место(HomeGuess.Оценка о) {
      double[] с = середина(о);

      for(Место м : this.места) {
         if (Math.hypot(м.x - с[0], м.z - с[1]) <= (double)4.0F || HomeGuess.внутри(о.зона(), м.x, м.z)) {
            return м;
         }
      }

      return null;
   }

   private static boolean другойДом(BoryaEntity who, HomeGuess.Оценка о) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return false;
      } else {
         double[] с = середина(о);
         return Math.hypot(дом.x() - с[0], дом.z() - с[1]) > (double)4.0F && !HomeGuess.внутри(о.зона(), дом.x(), дом.z());
      }
   }

   private static List<Вещь> новыеВещи(class_1937 level, Zones.Зона з, Место место, class_243 глаза) {
      if (!(level instanceof class_3218 мир)) {
         return List.of();
      } else {
         Placed отметки = Placed.of(мир);
         LinkedHashMap клетки = new LinkedHashMap();
         double x0 = Double.MAX_VALUE;
         double x1 = -Double.MAX_VALUE;
         double z0 = Double.MAX_VALUE;
         double z1 = -Double.MAX_VALUE;

         for(int i = 0; i < з.x().length; ++i) {
            x0 = Math.min(x0, з.x()[i]);
            x1 = Math.max(x1, з.x()[i]);
            z0 = Math.min(z0, з.z()[i]);
            z1 = Math.max(z1, з.z()[i]);
         }

         class_2338.class_2339 p = new class_2338.class_2339();

         for(int y = з.низ(); y < з.верх(); ++y) {
            for(int x = (int)Math.floor(x0); (double)x < Math.ceil(x1); ++x) {
               for(int z = (int)Math.floor(z0); (double)z < Math.ceil(z1); ++z) {
                  if (HomeGuess.внутри(з, (double)x + (double)0.5F, (double)z + (double)0.5F)) {
                     p.method_10103(x, y, z);
                     if (отметки.есть(p)) {
                        class_2680 s = мир.method_8320(p);
                        if (дляОсмотра(s)) {
                           клетки.put(p.method_10063(), s);
                        }
                     }
                  }
               }
            }
         }

         List<Вещь> вещи = new ArrayList();
         Set<Long> взяты = new HashSet();

         for(Map.Entry<Long, class_2680> к : клетки.entrySet()) {
            if (взяты.add((Long)к.getKey())) {
               class_2248 блок = ((class_2680)к.getValue()).method_26204();
               List<Long> своя = new ArrayList();
               ArrayDeque<Long> очередь = new ArrayDeque();
               своя.add((Long)к.getKey());
               очередь.add((Long)к.getKey());

               while(!очередь.isEmpty()) {
                  class_2338 тут = class_2338.method_10092((Long)очередь.poll());

                  for(class_2350 сторона : class_2350.values()) {
                     long рядом = тут.method_10093(сторона).method_10063();
                     class_2680 там = (class_2680)клетки.get(рядом);
                     if (там != null && там.method_26204() == блок && взяты.add(рядом)) {
                        своя.add(рядом);
                        очередь.add(рядом);
                     }
                  }
               }

               int знак = знак(блок);
               long[] где = new long[своя.size()];
               double sx = (double)0.0F;
               double sy = (double)0.0F;
               double sz = (double)0.0F;
               boolean новая = false;

               for(int i = 0; i < где.length; ++i) {
                  где[i] = (Long)своя.get(i);
                  class_2338 клетка = class_2338.method_10092(где[i]);
                  sx += (double)клетка.method_10263() + (double)0.5F;
                  sy += (double)клетка.method_10264() + (double)0.5F;
                  sz += (double)клетка.method_10260() + (double)0.5F;
                  Integer был = (Integer)место.осмотрено.get(где[i]);
                  новая |= был == null || был != знак;
               }

               if (новая) {
                  вещи.add(new Вещь(new class_243(sx / (double)где.length, sy / (double)где.length, sz / (double)где.length), где, знак));
               }
            }
         }

         вещи.sort(Comparator.comparingDouble((в) -> в.где().method_1025(глаза)));
         return вещи;
      }
   }

   private static boolean дляОсмотра(class_2680 s) {
      if (s.method_26164(class_3481.field_15479)) {
         return false;
      } else {
         return HomeGuess.мебель(s) || s.method_26204() instanceof class_2323 || s.method_26213() > 0;
      }
   }

   private static int знак(class_2248 блок) {
      return class_7923.field_41175.method_10221(блок).toString().hashCode();
   }

   public void save(class_2487 tag) {
      class_2487 с = new class_2487();
      class_2499 список = new class_2499();

      for(Место м : this.места) {
         class_2487 точка = new class_2487();
         точка.method_10549("x", м.x);
         точка.method_10549("z", м.z);
         class_2499 метки = new class_2499();

         for(String метка : м.метки) {
            метки.add(class_2519.method_23256(метка));
         }

         точка.method_10566("метки", метки);
         byte[] положен = new byte[м.положен.length];

         for(int i = 0; i < положен.length; ++i) {
            положен[i] = (byte)(м.положен[i] ? 1 : 0);
         }

         точка.method_10570("положен", положен);
         long[] сказан = (long[])м.сказан.clone();
         if (this.звучит != null && this.звучит.место == м) {
            сказан[this.звучит.пункт.ordinal()] = -1L;
         }

         точка.method_10564("сказан", сказан);
         long[] клетки = new long[м.осмотрено.size()];
         int[] знаки = new int[клетки.length];
         int k = 0;

         for(Map.Entry<Long, Integer> о : м.осмотрено.entrySet()) {
            клетки[k] = (Long)о.getKey();
            знаки[k] = (Integer)о.getValue();
            ++k;
         }

         точка.method_10564("осмотрено", клетки);
         точка.method_10539("знаки", знаки);
         точка.method_10544("отложено", м.отложено);
         точка.method_10567("ступень", (byte)(м.ступень == null ? -1 : м.ступень.ordinal()));
         список.add(точка);
      }

      с.method_10566("места", список);
      с.method_10544("последнее", this.последнее);
      tag.method_10566("СобытияДома", с);
   }

   public void load(class_2487 tag, long сейчас) {
      this.места.clear();
      this.выше.clear();
      this.домом.clear();
      this.ждёт = null;
      this.звучит = null;
      this.последнее = -4611686018427387904L;
      if (tag.method_10545("СобытияДома")) {
         class_2487 с = tag.method_10562("СобытияДома");
         class_2499 прежние = с.method_10554("объявлено", 10);

         for(int i = 0; i < прежние.size(); ++i) {
            class_2487 точка = прежние.method_10602(i);
            Место м = new Место(точка.method_10574("x"), точка.method_10574("z"), Set.of());
            м.положен[Пункт.НАЧАЛ.ordinal()] = true;
            м.сказан[Пункт.НАЧАЛ.ordinal()] = сейчас;
            this.места.add(м);
         }

         class_2499 список = с.method_10554("места", 10);

         for(int i = 0; i < список.size(); ++i) {
            class_2487 точка = список.method_10602(i);
            class_2499 метки = точка.method_10554("метки", 8);
            Set<String> своё = new LinkedHashSet();

            for(int k = 0; k < метки.size(); ++k) {
               своё.add(метки.method_10608(k));
            }

            Место м = new Место(точка.method_10574("x"), точка.method_10574("z"), Collections.unmodifiableSet(своё));
            if (!точка.method_10545("положен")) {
               long когда = точка.method_10537("первыйДосказан");
               м.положен[Пункт.НАЧАЛ.ordinal()] = true;
               м.сказан[Пункт.НАЧАЛ.ordinal()] = когда < 0L ? -1L : Math.min(когда, сейчас);
               if (точка.method_10577("почти")) {
                  м.положен[Пункт.ПОЧТИ.ordinal()] = true;
                  м.сказан[Пункт.ПОЧТИ.ordinal()] = сейчас;
               }
            } else {
               byte[] положен = точка.method_10547("положен");
               long[] сказан = точка.method_10565("сказан");

               for(int k = 0; k < м.положен.length; ++k) {
                  м.положен[k] = k < положен.length && положен[k] != 0;
                  м.сказан[k] = k < сказан.length && сказан[k] >= 0L ? Math.min(сказан[k], сейчас) : -1L;
               }

               long[] клетки = точка.method_10565("осмотрено");
               int[] знаки = точка.method_10561("знаки");

               for(int k = 0; k < клетки.length && k < знаки.length; ++k) {
                  м.осмотрено.put(клетки[k], знаки[k]);
               }

               if (точка.method_10545("отложено")) {
                  м.отложено = Math.min(точка.method_10537("отложено"), сейчас);
               }

               int ступень = точка.method_10545("ступень") ? точка.method_10571("ступень") : -1;
               if (ступень >= 0 && ступень < HomeGuess.Ступень.values().length) {
                  м.ступень = HomeGuess.Ступень.values()[ступень];
               }
            }

            this.места.add(м);
         }

         if (с.method_10545("последнее")) {
            this.последнее = Math.min(с.method_10537("последнее"), сейчас);
         }

      }
   }

   private static boolean вещь(class_2680 state) {
      return state.method_26204() instanceof class_2244 || state.method_26204() instanceof class_2281 || state.method_26204() instanceof class_3708 || state.method_26204() instanceof class_2323;
   }

   private static HomeGuess.Оценка зона(List<HomeGuess.Оценка> рядом, class_2338 p) {
      for(HomeGuess.Оценка о : рядом) {
         if (внутри(о, p)) {
            return о;
         }
      }

      return null;
   }

   private static boolean внутри(HomeGuess.Оценка о, class_2338 p) {
      return p.method_10264() >= о.зона().низ() && p.method_10264() < о.зона().верх() && HomeGuess.внутри(о.зона(), (double)p.method_10263() + (double)0.5F, (double)p.method_10260() + (double)0.5F);
   }

   private static double[] середина(HomeGuess.Оценка о) {
      double cx = (double)0.0F;
      double cz = (double)0.0F;
      int n = о.зона().x().length;

      for(int i = 0; i < n; ++i) {
         cx += о.зона().x()[i] / (double)n;
         cz += о.зона().z()[i] / (double)n;
      }

      return new double[]{cx, cz};
   }

   static {
      Diary.класс("дом обустраивает", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("дом почти", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("дом стал", Diary.Класс.ВПЕЧАТЛЕНИЯ);
   }

   public static enum Как {
      СТРОИТ("строит сам"),
      ПЕЩЕРА("пещера"),
      ЧУЖОЙ("чужой дом");

      public final String слово;

      private Как(String слово) {
         this.слово = слово;
      }

      // $FF: synthetic method
      private static Как[] $values() {
         return new Как[]{СТРОИТ, ПЕЩЕРА, ЧУЖОЙ};
      }
   }

   public static enum Пункт {
      НАЧАЛ(Lines.ДОМ_НАЧАЛ),
      ПОЧТИ(Lines.ДОМ_ПОЧТИ),
      ДОМ(Lines.ДОМ_СТАЛ);

      public final class_2960 файл;

      private Пункт(class_2960 файл) {
         this.файл = файл;
      }

      // $FF: synthetic method
      private static Пункт[] $values() {
         return new Пункт[]{НАЧАЛ, ПОЧТИ, ДОМ};
      }
   }

   private static final class Место {
      final double x;
      final double z;
      final Set<String> метки;
      final boolean[] положен = new boolean[Пункт.values().length];
      final long[] сказан = new long[Пункт.values().length];
      final Map<Long, Integer> осмотрено = new HashMap();
      long отложено = -4611686018427387904L;
      HomeGuess.Ступень ступень;
      Lines.Фраза готова;
      Пункт готовПункт;

      Место(double x, double z, Set<String> метки) {
         this.x = x;
         this.z = z;
         this.метки = метки;
         Arrays.fill(this.сказан, -1L);
      }

      Пункт следующий(long сейчас) {
         for(Пункт п : Пункт.values()) {
            int i = п.ordinal();
            if (!this.положен[i]) {
               return null;
            }

            if (this.сказан[i] < 0L) {
               return i > 0 && сейчас - this.сказан[i - 1] < 6000L ? null : п;
            }
         }

         return null;
      }
   }

   private static record Ждёт(Пункт пункт, Set<String> метки, Zones.Зона зона, Место место) {
   }

   public static record Вещь(class_243 где, long[] клетки, int знак) {
   }

   public static final class Сказано {
      private final Lines.Фраза фраза;
      private final List<Вещь> вещи;
      private final Место место;
      private final Пункт пункт;

      private Сказано(Lines.Фраза фраза, List<Вещь> вещи, Место место, Пункт пункт) {
         this.фраза = фраза;
         this.вещи = вещи;
         this.место = место;
         this.пункт = пункт;
      }

      public void несказано(long сейчас) {
         this.место.сказан[this.пункт.ordinal()] = -1L;
         this.место.готова = this.фраза;
         this.место.готовПункт = this.пункт;
         this.место.отложено = сейчас;
      }

      public Lines.Фраза фраза() {
         return this.фраза;
      }

      public List<Вещь> вещи() {
         return this.вещи;
      }

      public void осмотрел(Вещь вещь) {
         for(long клетка : вещь.клетки()) {
            this.место.осмотрено.put(клетка, вещь.знак());
         }

      }
   }
}
