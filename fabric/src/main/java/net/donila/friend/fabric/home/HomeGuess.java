package net.donila.friend.fabric.home;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import net.donila.friend.home.Structures;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1263;
import net.minecraft.class_1530;
import net.minecraft.class_2190;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2281;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2363;
import net.minecraft.class_238;
import net.minecraft.class_2389;
import net.minecraft.class_2586;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3481;
import net.minecraft.class_3708;
import net.minecraft.class_8923;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2350.class_2353;

public final class HomeGuess {
   public static final double ОСНОВА = -2.74;
   public static final double ЗАПАС = 0.05;
   private static final int НУЖНО_КЛЕТОК = 2;
   private static final int ТЕСНО_ДО = 3;
   private static final int ОКРЕСТ = 5;
   private static final int ВЫХОД_ЗА = 3;
   private static final int ПОТОЛОК = 3;
   public static final double ПРИРОДНЫЕ = -0.33;
   public static final double ОБЖИТО_ВЕС = 1.2;
   public static final double ОБЖИТО_ЗА = (double)1200.0F;
   private static final int ОБЖИТО_ЗАПАС = 2;
   private static final int ДОРАСТИТЬ_ДО = 32768;
   private static final int МЕСТ_ДО = 16384;
   private static final int ОБХОД_ДО = 4096;
   private static final int ПРЫЖОК = 3;

   private HomeGuess() {
   }

   public static Ступень ступень(double p) {
      Ступень итог = Ступень.ПОСТРОЙКА;

      for(Ступень с : Ступень.values()) {
         if (p >= с.от) {
            итог = с;
         }
      }

      return итог;
   }

   public static Ступень ступень(double p, Ступень было) {
      if (было == null) {
         return ступень(p);
      } else {
         Ступень[] все = Ступень.values();

         int i;
         for(i = было.ordinal(); i + 1 < все.length && p >= все[i + 1].от + 0.05; ++i) {
         }

         while(i > 0 && p < все[i].от - 0.05) {
            --i;
         }

         return все[i];
      }
   }

   public static String словами(int улики) {
      StringBuilder s = new StringBuilder();

      for(Улика у : Улика.values()) {
         if ((улики & у.бит()) != 0) {
            s.append(s.isEmpty() ? "" : ", ").append(у.слово);
         }
      }

      return s.toString();
   }

   public static String материалом(float[] доли) {
      List<Материал> порядок = new ArrayList(List.of(Материал.values()));
      порядок.sort(Comparator.comparingDouble((мx) -> (double)доли[мx.ordinal()]).reversed());
      StringBuilder s = new StringBuilder();

      for(Материал м : порядок) {
         if (доли[м.ordinal()] >= 0.05F) {
            s.append(s.isEmpty() ? "" : ", ").append(String.format(Locale.ROOT, "%s %.0f%%", м.слово, доли[м.ordinal()] * 100.0F));
         }
      }

      return s.toString();
   }

   public static double вероятность(Признаки п) {
      double сумма = -2.74;

      for(Улика у : Улика.values()) {
         if (п.есть(у)) {
            сумма += у.вес;
         }
      }

      for(Материал м : Материал.values()) {
         сумма += м.вес * (double)п.доля(м);
      }

      сумма += -0.33 * (double)п.природные();
      сумма += 1.2 * (double)п.обжито();
      return (double)1.0F / ((double)1.0F + Math.exp(-сумма));
   }

   public static List<Оценка> оценить(class_3218 level, class_2338 центр, int радиус) {
      return оценить(level, центр, радиус, (class_3222)null);
   }

   public static List<Оценка> оценить(class_3218 level, class_2338 центр, int радиус, class_3222 игрок) {
      LongOpenHashSet клетки = клетки(level, центр, радиус);
      List<Оценка> все = new ArrayList();

      for(Zones.Зона зона : Zones.зоны(клетки)) {
         Признаки п = признаки(level, зона, клетки, игрок);
         все.add(new Оценка(зона, п, вероятность(п)));
      }

      все.sort(Comparator.comparingDouble(Оценка::вероятность).reversed());
      return все;
   }

   public static Optional<Оценка> дом(class_3218 level, class_2338 центр, int радиус) {
      return дом(level, центр, радиус, (class_3222)null);
   }

   public static Optional<Оценка> дом(class_3218 level, class_2338 центр, int радиус, class_3222 игрок) {
      List<Оценка> все = оценить(level, центр, радиус, игрок);
      return !все.isEmpty() && ((Оценка)все.get(0)).дом() ? Optional.of((Оценка)все.get(0)) : Optional.empty();
   }

   private static LongOpenHashSet клетки(class_3218 level, class_2338 центр, int радиус) {
      Placed отметки = Placed.of(level);
      LongOpenHashSet клетки = new LongOpenHashSet(отметки.рядом(центр, радиус));
      LongArrayList очередь = new LongArrayList();
      LongIterator var6 = клетки.iterator();

      while(var6.hasNext()) {
         long к = (Long)var6.next();
         if (Math.abs(class_2338.method_10061(к) - центр.method_10263()) == радиус || Math.abs(class_2338.method_10071(к) - центр.method_10264()) == радиус || Math.abs(class_2338.method_10083(к) - центр.method_10260()) == радиус) {
            очередь.add(к);
         }
      }

      class_2338.class_2339 сосед = new class_2338.class_2339();

      while(!очередь.isEmpty() && клетки.size() < 32768) {
         long к = очередь.removeLong(очередь.size() - 1);
         int x = class_2338.method_10061(к);
         int y = class_2338.method_10071(к);
         int z = class_2338.method_10083(к);

         for(int dx = -1; dx <= 1; ++dx) {
            for(int dy = -1; dy <= 1; ++dy) {
               for(int dz = -1; dz <= 1; ++dz) {
                  long с = class_2338.method_10064(x + dx, y + dy, z + dz);
                  if (!клетки.contains(с) && отметки.есть(сосед.method_10103(x + dx, y + dy, z + dz))) {
                     клетки.add(с);
                     очередь.add(с);
                  }
               }
            }
         }
      }

      return клетки;
   }

   public static Признаки признаки(class_3218 level, Zones.Зона зона, LongOpenHashSet клетки) {
      return признаки(level, зона, клетки, (class_3222)null);
   }

   public static Признаки признаки(class_3218 level, Zones.Зона зона, LongOpenHashSet клетки, class_3222 игрок) {
      int улики = Улика.СТЕНЫ.бит();
      int[] материал = new int[Материал.values().length];
      int x0 = (int)Math.floor(мин(зона.x()));
      int x1 = (int)Math.ceil(макс(зона.x())) - 1;
      int z0 = (int)Math.floor(мин(зона.z()));
      int z1 = (int)Math.ceil(макс(зона.z())) - 1;
      class_2338.class_2339 pos = new class_2338.class_2339();
      LongIterator var11 = клетки.iterator();

      while(var11.hasNext()) {
         long к = (Long)var11.next();
         int x = class_2338.method_10061(к);
         int y = class_2338.method_10071(к);
         int z = class_2338.method_10083(к);
         if (y >= зона.низ() && y < зона.верх() && внутри(зона, (double)x + (double)0.5F, (double)z + (double)0.5F)) {
            class_2818 кусок = level.method_14178().method_21730(x >> 4, z >> 4);
            if (кусок != null) {
               pos.method_10103(x, y, z);
               class_2680 state = кусок.method_8320(pos);
               class_2248 блок = state.method_26204();
               if (блок instanceof class_2323) {
                  улики |= Улика.ДВЕРЬ.бит();
               } else if (блок instanceof class_2244) {
                  улики |= Улика.КРОВАТЬ.бит();
               } else if (!(блок instanceof class_2281) && !(блок instanceof class_3708)) {
                  if (печь(state)) {
                     улики |= Улика.ПЕЧЬ.бит();
                  } else if (рабочий(state)) {
                     улики |= Улика.ВЕРСТАК.бит();
                  } else if (state.method_26213() > 0) {
                     улики |= Улика.СВЕТ.бит();
                  } else if (!(блок instanceof class_8923) && !(блок instanceof class_2389)) {
                     if (декор(state)) {
                        улики |= Улика.ДЕКОР.бит();
                     } else if (!state.method_26220(кусок, pos).method_1110()) {
                        ++материал[материал(state).ordinal()];
                     }
                  } else {
                     улики |= Улика.ОКНА.бит();
                  }
               } else {
                  улики |= Улика.СУНДУКИ.бит();
                  class_2586 var21 = кусок.method_8321(pos);
                  if (var21 instanceof class_1263) {
                     class_1263 ящик = (class_1263)var21;
                     if (!ящик.method_5442()) {
                        улики |= Улика.ВЕЩИ.бит();
                     }
                  }
               }
            }
         }
      }

      if ((улики & Улика.ДЕКОР.бит()) == 0 && !level.method_8390(class_1530.class, new class_238((double)x0, (double)зона.низ(), (double)z0, (double)(x1 + 1), (double)зона.верх(), (double)(z1 + 1)), (вещь) -> внутри(зона, вещь.method_23317(), вещь.method_23321())).isEmpty()) {
         улики |= Улика.ДЕКОР.бит();
      }

      int коробка = 0;
      int подКрышей = 0;
      int площадь = 0;
      int природных = 0;
      int чужих = 0;
      boolean выход = false;
      LongOpenHashSet обошли = new LongOpenHashSet();
      int ex0 = x0 - 5;
      int ex1 = x1 + 5;
      int ez0 = z0 - 5;
      int ez1 = z1 + 5;
      int ширина = ez1 - ez0 + 1;
      boolean[] колонки = new boolean[Math.max(0, (ex1 - ex0 + 1) * ширина)];
      class_2338.class_2339 ноги = new class_2338.class_2339();
      class_2338.class_2339 голова = new class_2338.class_2339();
      int верхНог = Math.max(зона.верх() - 2, зона.низ());
      LongOpenHashSet смотрели = new LongOpenHashSet();
      LongArrayFIFOQueue очередь = new LongArrayFIFOQueue();
      double середX = (double)0.0F;
      double середZ = (double)0.0F;

      for(int i = 0; i < зона.x().length; ++i) {
         середX += зона.x()[i] / (double)зона.x().length;
         середZ += зона.z()[i] / (double)зона.z().length;
      }

      boolean дырявая = Structures.естьЧасть(level, class_2338.method_49637(середX, (double)зона.низ(), середZ));

      for(int y = зона.низ(); y <= верхНог; ++y) {
         for(int x = x0; x <= x1; ++x) {
            for(int z = z0; z <= z1; ++z) {
               if (внутри(зона, (double)x + (double)0.5F, (double)z + (double)0.5F)) {
                  long к = class_2338.method_10064(x, y, z);
                  смотрели.add(к);
                  очередь.enqueue(к);
               }
            }
         }
      }

      while(!очередь.isEmpty()) {
         long к = очередь.dequeueLong();
         int x = class_2338.method_10061(к);
         int y = class_2338.method_10071(к);
         int z = class_2338.method_10083(к);
         голова.method_10103(x, y + 1, z);
         if (форма(level, голова).method_1110()) {
            boolean подСводом = свод(level, голова);
            int удары = окружена(level, зона, голова, клетки, дырявая && подСводом ? 1 : 0);
            if (удары >= 0 || подСводом) {
               for(class_2350 вбок : class_2353.field_11062) {
                  int nx = x + вбок.method_10148();
                  int nz = z + вбок.method_10165();
                  if (рядом(зона, (double)nx + (double)0.5F, (double)nz + (double)0.5F, 5)) {
                     for(int ny = Math.max(зона.низ(), y - 1); ny <= Math.min(верхНог, y + 1); ++ny) {
                        long сосед = class_2338.method_10064(nx, ny, nz);
                        if (смотрели.add(сосед)) {
                           очередь.enqueue(сосед);
                        }
                     }
                  }
               }

               if (удары >= 0) {
                  int колонка = (x - ex0) * ширина + (z - ez0);
                  if (колонка >= 0 && колонка < колонки.length && !колонки[колонка]) {
                     колонки[колонка] = true;
                     ++площадь;
                  }

                  ноги.method_10103(x, y, z);
                  boolean стоять = встать(level, ноги);
                  if (стоять || мебель(level.method_8320(ноги))) {
                     ++коробка;
                     природных += удары & 7;
                     чужих += удары >> 3;
                     if (крыша(level, зона, голова, клетки)) {
                        ++подКрышей;
                     }

                     if (!выход && стоять && !обошли.contains(ноги.method_10063()) && пройти(level, ноги, голова)) {
                        выход = выйти(level, зона, ноги, обошли);
                     }

                     if (коробка >= 2 && подКрышей >= 2 && площадь > 3 && выход) {
                        break;
                     }
                  }
               }
            }
         }
      }

      if (коробка >= 2) {
         улики |= Улика.КОРОБКА.бит();
         if (площадь <= 3) {
            улики |= Улика.ТЕСНО.бит();
         }

         if (!выход) {
            улики |= Улика.ЗАМУРОВАНО.бит();
         }
      }

      if (подКрышей >= 2) {
         улики |= Улика.КРЫША.бит();
      }

      int всего = 0;

      for(int n : материал) {
         всего += n;
      }

      float[] доли = new float[материал.length];

      for(int i = 0; i < материал.length && всего > 0; ++i) {
         доли[i] = (float)материал[i] / (float)всего;
      }

      float природные = коробка >= 2 ? (float)природных / (4.0F * (float)коробка) : 0.0F;
      float чужие = коробка >= 2 ? (float)чужих / (4.0F * (float)коробка) : 0.0F;
      float обжито = 0.0F;
      if (игрок != null) {
         class_2338 кровать = игрок.method_26280();
         if (кровать != null && игрок.method_26281() == level.method_27983() && кровать.method_10264() >= зона.низ() - 1 && кровать.method_10264() <= зона.верх() && рядом(зона, (double)кровать.method_10263() + (double)0.5F, (double)кровать.method_10260() + (double)0.5F, 1)) {
            улики |= Улика.НОЧУЕТ.бит();
         }

         double секунд = Presence.of(level).сколько(игрок.method_5667(), зона, 2, level.method_8510());
         обжито = (float)((double)1.0F - Math.exp(-секунд / (double)1200.0F));
      }

      return new Признаки(улики, доли, площадь, природные, обжито, чужие);
   }

   public static Материал материал(class_2680 state) {
      if (!state.method_26164(class_3481.field_33716) && !state.method_27852(class_2246.field_10515)) {
         if (!state.method_26164(class_3481.field_25806) && !state.method_26164(class_3481.field_25807) && !state.method_27852(class_2246.field_10445) && !state.method_27852(class_2246.field_9989) && !state.method_27852(class_2246.field_29031)) {
            return !state.method_26164(class_3481.field_15475) && !state.method_26164(class_3481.field_15471) && !state.method_26164(class_3481.field_15468) && !state.method_26164(class_3481.field_15502) && !state.method_26164(class_3481.field_17619) ? Материал.ОБРАБОТАННОЕ : Материал.ДЕРЕВО;
         } else {
            return Материал.КАМЕНЬ;
         }
      } else {
         return Материал.ПОДРУЧНОЕ;
      }
   }

   public static boolean мебель(class_2680 state) {
      class_2248 блок = state.method_26204();
      return блок instanceof class_2244 || блок instanceof class_2281 || блок instanceof class_3708 || рабочий(state) || декор(state);
   }

   private static boolean декор(class_2680 state) {
      return state.method_26164(class_3481.field_15479) || state.method_26164(class_3481.field_15470) || state.method_26164(class_3481.field_15501) || state.method_26164(class_3481.field_26983) || state.method_26164(class_3481.field_41282) || state.method_27852(class_2246.field_10504) || state.method_27852(class_2246.field_40276) || state.method_27852(class_2246.field_42752) || state.method_27852(class_2246.field_16330) || state.method_27852(class_2246.field_10223) || state.method_27852(class_2246.field_10183) || state.method_26204() instanceof class_2190;
   }

   public static List<class_2338> места(class_3218 level, Zones.Зона зона, double рост) {
      int x0 = (int)Math.floor(мин(зона.x()));
      int x1 = (int)Math.ceil(макс(зона.x())) - 1;
      int z0 = (int)Math.floor(мин(зона.z()));
      int z1 = (int)Math.ceil(макс(зона.z())) - 1;
      int верхНог = Math.max(зона.верх() - 2, зона.низ());
      double середX = (double)0.0F;
      double середZ = (double)0.0F;

      for(int i = 0; i < зона.x().length; ++i) {
         середX += зона.x()[i] / (double)зона.x().length;
         середZ += зона.z()[i] / (double)зона.z().length;
      }

      boolean дырявая = Structures.естьЧасть(level, class_2338.method_49637(середX, (double)зона.низ(), середZ));
      LongOpenHashSet ничьи = new LongOpenHashSet();
      LongOpenHashSet смотрели = new LongOpenHashSet();
      LongArrayFIFOQueue очередь = new LongArrayFIFOQueue();
      List<class_2338> места = new ArrayList();
      List<class_2338> проходы = new ArrayList();
      class_2338.class_2339 голова = new class_2338.class_2339();

      for(int y = зона.низ(); y <= верхНог; ++y) {
         for(int x = x0; x <= x1; ++x) {
            for(int z = z0; z <= z1; ++z) {
               if (внутри(зона, (double)x + (double)0.5F, (double)z + (double)0.5F)) {
                  long к = class_2338.method_10064(x, y, z);
                  смотрели.add(к);
                  очередь.enqueue(к);
               }
            }
         }
      }

      while(!очередь.isEmpty() && смотрели.size() < 16384) {
         long к = очередь.dequeueLong();
         int x = class_2338.method_10061(к);
         int y = class_2338.method_10071(к);
         int z = class_2338.method_10083(к);
         if (level.method_14178().method_21730(x >> 4, z >> 4) != null) {
            голова.method_10103(x, y + 1, z);
            if (форма(level, голова).method_1110()) {
               boolean подСводом = свод(level, голова);
               int удары = окружена(level, зона, голова, ничьи, дырявая && подСводом ? 1 : 0);
               if (удары >= 0 || подСводом) {
                  for(class_2350 вбок : class_2353.field_11062) {
                     int nx = x + вбок.method_10148();
                     int nz = z + вбок.method_10165();
                     if (рядом(зона, (double)nx + (double)0.5F, (double)nz + (double)0.5F, 5)) {
                        for(int ny = Math.max(зона.низ(), y - 1); ny <= Math.min(верхНог, y + 1); ++ny) {
                           long сосед = class_2338.method_10064(nx, ny, nz);
                           if (смотрели.add(сосед)) {
                              очередь.enqueue(сосед);
                           }
                        }
                     }
                  }

                  class_2338 ноги = new class_2338(x, y, z);
                  class_2680 state = блок(level, ноги);
                  if (встать(level, ноги) && !Terrain.wet(state) && Terrain.standable(level, ноги, рост, state)) {
                     (удары < 0 ? проходы : места).add(ноги);
                  }
               }
            }
         }
      }

      if (!места.isEmpty() && !проходы.isEmpty()) {
         int мx0 = Integer.MAX_VALUE;
         int мx1 = Integer.MIN_VALUE;
         int мy0 = Integer.MAX_VALUE;
         int мy1 = Integer.MIN_VALUE;
         int мz0 = Integer.MAX_VALUE;
         int мz1 = Integer.MIN_VALUE;

         for(class_2338 p : места) {
            мx0 = Math.min(мx0, p.method_10263());
            мx1 = Math.max(мx1, p.method_10263());
            мy0 = Math.min(мy0, p.method_10264());
            мy1 = Math.max(мy1, p.method_10264());
            мz0 = Math.min(мz0, p.method_10260());
            мz1 = Math.max(мz1, p.method_10260());
         }

         for(class_2338 p : проходы) {
            if (p.method_10263() >= мx0 && p.method_10263() <= мx1 && p.method_10264() >= мy0 && p.method_10264() <= мy1 && p.method_10260() >= мz0 && p.method_10260() <= мz1) {
               места.add(p);
            }
         }

         return места;
      } else {
         return места;
      }
   }

   private static boolean выйти(class_3218 level, Zones.Зона зона, class_2338 откуда, LongOpenHashSet обошли) {
      LongArrayList очередь = new LongArrayList();
      очередь.add(откуда.method_10063());
      обошли.add(откуда.method_10063());
      class_2338.class_2339 ноги = new class_2338.class_2339();
      class_2338.class_2339 голова = new class_2338.class_2339();
      int обойдено = 0;

      while(!очередь.isEmpty()) {
         ++обойдено;
         if (обойдено > 4096) {
            return true;
         }

         long к = очередь.removeLong(очередь.size() - 1);
         int x = class_2338.method_10061(к);
         int y = class_2338.method_10071(к);
         int z = class_2338.method_10083(к);

         for(class_2350 сторона : class_2353.field_11062) {
            int nx = x + сторона.method_10148();
            int nz = z + сторона.method_10165();
            boolean снаружи = !рядом(зона, (double)nx + (double)0.5F, (double)nz + (double)0.5F, 3);

            for(int dy = -1; dy <= 1; ++dy) {
               int ny = y + dy;
               ноги.method_10103(nx, ny, nz);
               голова.method_10103(nx, ny + 1, nz);
               if (снаружи) {
                  if (пройти(level, ноги, голова)) {
                     return true;
                  }
               } else {
                  long с = ноги.method_10063();
                  if (ny >= зона.низ() - 1 - 3 && ny <= зона.верх() && !обошли.contains(с) && пройти(level, ноги, голова)) {
                     обошли.add(с);
                     очередь.add(с);
                  }
               }
            }

            ноги.method_10103(nx, y, nz);
            голова.method_10103(nx, y + 1, nz);
            if (форма(level, ноги).method_1110() && форма(level, голова).method_1110()) {
               for(int k = 2; k <= 3; ++k) {
                  int ny = y - k;
                  ноги.method_10103(nx, ny, nz);
                  голова.method_10103(nx, ny + 1, nz);
                  if (!форма(level, голова).method_1110()) {
                     break;
                  }

                  if (пройти(level, ноги, голова)) {
                     if (снаружи) {
                        return true;
                     }

                     long с = ноги.method_10063();
                     if (ny >= зона.низ() - 1 - 3 && обошли.add(с)) {
                        очередь.add(с);
                     }
                     break;
                  }
               }
            }
         }
      }

      return false;
   }

   private static boolean пройти(class_3218 level, class_2338 ноги, class_2338 голова) {
      class_2248 н = блок(level, ноги).method_26204();
      class_2248 г = блок(level, голова).method_26204();
      boolean головаДа = г instanceof class_2323 || форма(level, голова).method_1110();
      if (!(н instanceof class_2323) && !(н instanceof class_2349)) {
         class_265 низ = форма(level, ноги);
         if (!низ.method_1110()) {
            return низ.method_1105(class_2351.field_11052) <= (double)0.5F && головаДа;
         } else {
            return !форма(level, ноги.method_10074()).method_1110() && головаДа;
         }
      } else {
         return головаДа;
      }
   }

   private static boolean встать(class_3218 level, class_2338 ноги) {
      class_265 низ = форма(level, ноги);
      return низ.method_1110() || низ.method_1105(class_2351.field_11052) <= (double)0.5F;
   }

   private static int окружена(class_3218 level, Zones.Зона зона, class_2338 клетка, LongOpenHashSet клетки, int допуск) {
      int природных = 0;
      int чужих = 0;
      int мимо = 0;

      for(class_2350 сторона : class_2353.field_11062) {
         class_2338.class_2339 луч = клетка.method_25503();
         boolean упёрся = false;

         for(int шаг = 0; шаг < 256; ++шаг) {
            луч.method_10098(сторона);
            if (!рядом(зона, (double)луч.method_10263() + (double)0.5F, (double)луч.method_10260() + (double)0.5F, 5)) {
               break;
            }

            if (твёрдое(level, луч)) {
               упёрся = true;
               if (!клетки.contains(луч.method_10063())) {
                  ++природных;
                  if (!природа(блок(level, луч))) {
                     ++чужих;
                  }
               }
               break;
            }
         }

         if (!упёрся) {
            ++мимо;
            if (мимо > допуск) {
               return -1;
            }
         }
      }

      return природных + 8 * чужих;
   }

   public static boolean природа(class_2680 state) {
      return state.method_26164(class_3481.field_25806) || state.method_26164(class_3481.field_25807) || state.method_26164(class_3481.field_33716) || state.method_26164(class_3481.field_29193) || state.method_26164(class_3481.field_28988) || state.method_26164(class_3481.field_29195) || state.method_26164(class_3481.field_23062) || state.method_26164(class_3481.field_28990) || state.method_26164(class_3481.field_28991) || state.method_26164(class_3481.field_28989) || state.method_26164(class_3481.field_29194) || state.method_27852(class_2246.field_9979) || state.method_27852(class_2246.field_10344) || state.method_27852(class_2246.field_10540) || state.method_27852(class_2246.field_9987) || state.method_27852(class_2246.field_27114) || state.method_27852(class_2246.field_28049) || state.method_27852(class_2246.field_27159) || state.method_27852(class_2246.field_28681) || state.method_27852(class_2246.field_10295) || state.method_27852(class_2246.field_10225) || state.method_27852(class_2246.field_10384);
   }

   private static boolean крыша(class_3218 level, Zones.Зона зона, class_2338 голова, LongOpenHashSet клетки) {
      class_2338.class_2339 луч = голова.method_25503();
      int доСвода = голова.method_10264() + 3;

      for(int y = голова.method_10264() + 1; y <= Math.max(зона.верх(), доСвода); ++y) {
         луч.method_33098(y);
         if (твёрдое(level, луч) && (y <= зона.верх() || !клетки.contains(луч.method_10063()) && y <= доСвода)) {
            return true;
         }
      }

      return false;
   }

   static boolean рядом(Zones.Зона зона, double px, double pz, int радиус) {
      if (внутри(зона, px, pz)) {
         return true;
      } else {
         double[] x = зона.x();
         double[] z = зона.z();
         int n = x.length;
         double ближе = Double.MAX_VALUE;

         for(int i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            double dx = x[j] - x[i];
            double dz = z[j] - z[i];
            double длина = dx * dx + dz * dz;
            double t = длина == (double)0.0F ? (double)0.0F : Math.max((double)0.0F, Math.min((double)1.0F, ((px - x[i]) * dx + (pz - z[i]) * dz) / длина));
            double qx = x[i] + t * dx - px;
            double qz = z[i] + t * dz - pz;
            ближе = Math.min(ближе, qx * qx + qz * qz);
         }

         return ближе <= (double)(радиус * радиус);
      }
   }

   private static class_2680 блок(class_3218 level, class_2338 pos) {
      class_2818 кусок = level.method_14178().method_21730(pos.method_10263() >> 4, pos.method_10260() >> 4);
      return кусок == null ? class_2246.field_10124.method_9564() : кусок.method_8320(pos);
   }

   private static class_265 форма(class_3218 level, class_2338 pos) {
      return блок(level, pos).method_26220(level, pos);
   }

   private static boolean твёрдое(class_3218 level, class_2338 pos) {
      return !форма(level, pos).method_1110();
   }

   private static boolean свод(class_3218 level, class_2338 голова) {
      class_2338.class_2339 луч = голова.method_25503();

      for(int i = 1; i <= 3; ++i) {
         луч.method_33098(голова.method_10264() + i);
         if (твёрдое(level, луч)) {
            return true;
         }
      }

      return false;
   }

   static boolean печь(class_2680 state) {
      return state.method_26204() instanceof class_2363;
   }

   static boolean рабочий(class_2680 state) {
      return state.method_27852(class_2246.field_9980) || state.method_26204() instanceof class_2363 || state.method_27852(class_2246.field_10535) || state.method_27852(class_2246.field_10105) || state.method_27852(class_2246.field_10414) || state.method_27852(class_2246.field_16329) || state.method_27852(class_2246.field_16335) || state.method_27852(class_2246.field_10083) || state.method_27852(class_2246.field_16336) || state.method_27852(class_2246.field_16331) || state.method_27852(class_2246.field_10333) || state.method_27852(class_2246.field_10485) || state.method_27852(class_2246.field_16337);
   }

   public static boolean внутри(Zones.Зона зона, double px, double pz) {
      double[] x = зона.x();
      double[] z = зона.z();
      int n = x.length;

      for(int i = 0; i < n; ++i) {
         int j = (i + 1) % n;
         if ((x[j] - x[i]) * (pz - z[i]) - (z[j] - z[i]) * (px - x[i]) < -1.0E-9) {
            return false;
         }
      }

      return true;
   }

   private static double мин(double[] a) {
      double m = Double.MAX_VALUE;

      for(double v : a) {
         m = Math.min(m, v);
      }

      return m;
   }

   private static double макс(double[] a) {
      double m = -Double.MAX_VALUE;

      for(double v : a) {
         m = Math.max(m, v);
      }

      return m;
   }

   public static enum Ступень {
      ПОСТРОЙКА("просто постройка", (double)0.0F),
      ВРЕМЯНКА("времянка", 0.2),
      ПОЧТИ_ДОМ("почти дом", (double)0.5F),
      ДОМ("дом", 0.8);

      public final String слово;
      public final double от;

      private Ступень(String слово, double от) {
         this.слово = слово;
         this.от = от;
      }

      // $FF: synthetic method
      private static Ступень[] $values() {
         return new Ступень[]{ПОСТРОЙКА, ВРЕМЯНКА, ПОЧТИ_ДОМ, ДОМ};
      }
   }

   public static enum Улика {
      СТЕНЫ("стены", (double)0.0F),
      КОРОБКА("коробка", 0.69),
      КРЫША("крыша", 0.62),
      ДВЕРЬ("дверь", 0.45),
      ОКНА("окна", 0.52),
      КРОВАТЬ("кровать", (double)1.0F),
      СУНДУКИ("сундуки", 0.79),
      ВЕЩИ("вещи в сундуках", 0.06),
      ВЕРСТАК("верстак", 0.515),
      ПЕЧЬ("печь", 0.515),
      СВЕТ("свет", 0.26),
      ДЕКОР("декор", 0.72),
      ТЕСНО("тесно", -0.31),
      ЗАМУРОВАНО("замуровано", -0.83),
      НОЧУЕТ("ночует тут", (double)1.5F);

      public final String слово;
      public final double вес;

      private Улика(String слово, double вес) {
         this.слово = слово;
         this.вес = вес;
      }

      public int бит() {
         return 1 << this.ordinal();
      }

      // $FF: synthetic method
      private static Улика[] $values() {
         return new Улика[]{СТЕНЫ, КОРОБКА, КРЫША, ДВЕРЬ, ОКНА, КРОВАТЬ, СУНДУКИ, ВЕЩИ, ВЕРСТАК, ПЕЧЬ, СВЕТ, ДЕКОР, ТЕСНО, ЗАМУРОВАНО, НОЧУЕТ};
      }
   }

   public static enum Материал {
      ПОДРУЧНОЕ("подручное", -0.74),
      КАМЕНЬ("камень", -0.08),
      ДЕРЕВО("дерево", (double)0.0F),
      ОБРАБОТАННОЕ("обработанное", 0.53);

      public final String слово;
      public final double вес;

      private Материал(String слово, double вес) {
         this.слово = слово;
         this.вес = вес;
      }

      // $FF: synthetic method
      private static Материал[] $values() {
         return new Материал[]{ПОДРУЧНОЕ, КАМЕНЬ, ДЕРЕВО, ОБРАБОТАННОЕ};
      }
   }

   public static record Признаки(int улики, float[] доли, int площадь, float природные, float обжито, float чужие) {
      public boolean есть(Улика у) {
         return (this.улики & у.бит()) != 0;
      }

      public float доля(Материал м) {
         return this.доли[м.ordinal()];
      }
   }

   public static record Оценка(Zones.Зона зона, Признаки признаки, double вероятность) {
      public int улики() {
         return this.признаки.улики();
      }

      public Ступень ступень() {
         return HomeGuess.ступень(this.вероятность);
      }

      public boolean дом() {
         return this.ступень() == Ступень.ДОМ;
      }

      public boolean есть(Улика у) {
         return this.признаки.есть(у);
      }

      public String словами() {
         return HomeGuess.словами(this.улики());
      }

      public String материалом() {
         return HomeGuess.материалом(this.признаки.доли());
      }
   }
}
