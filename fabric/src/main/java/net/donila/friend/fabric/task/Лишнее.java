package net.donila.friend.fabric.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.*;
import net.minecraft.class_1263;
import net.minecraft.class_1542;
import net.minecraft.class_1738;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_9334;

public final class Лишнее {
   public static final int РЯД = 9;
   static final double ЕДЫ_СЕБЕ = (double)10.0F;
   static final int ПРОСТОЕ = 0;
   static final int С_ЗВЕРЯ = 1;
   static final int ЗАПАСНОЕ = 2;
   static final int ПРОЧЕЕ = 3;
   static final int НИКОГДА = -1;

   private Лишнее() {
   }

   public static int[] своё(BoryaEntity who) {
      class_1263 мешок = who.bag();
      int[] своё = new int[27];
      List<Integer> еда = new ArrayList();

      for(int i = 0; i < 27; ++i) {
         class_1799 s = мешок.method_5438(i);
         if (!s.method_7960()) {
            if (твоёИлиНужное(who, s)) {
               своё[i] = s.method_7947();
            } else if (Поесть.можноСамому(s)) {
               еда.add(i);
            }
         }
      }

      еда.sort((a, b) -> Double.compare(Food.restores(мешок.method_5438(a)), Food.restores(мешок.method_5438(b))));
      double набрано = (double)0.0F;

      for(int i : еда) {
         if (набрано >= (double)10.0F) {
            break;
         }

         class_1799 s = мешок.method_5438(i);
         double даёт = Math.max(0.1, Food.restores(s));
         int надо = Math.min(s.method_7947(), (int)Math.ceil(((double)10.0F - набрано) / даёт));
         своё[i] = надо;
         набрано += (double)надо * даёт;
      }

      return своё;
   }

   static boolean твоёИлиНужное(BoryaEntity who, class_1799 s) {
      if (s.method_31573(class_3489.field_16444)) {
         return true;
      } else if (who.дрова() != null && s.method_31573(class_3489.field_15539)) {
         return true;
      } else if (!ДеревянныеВещи.добыча() || !ДеревянныеВещи.своёДерево(s) && !ЖелезныеВещи.своё(who, s)) {
         return who.подЗемлёй().естьТвоя() && ПодЗемлёй.рудное(s);
      } else {
         return true;
      }
   }

   public static int мест(BoryaEntity who) {
      int[] своё = своё(who);
      int n = 0;

      for(int i = 0; i < 27; ++i) {
         if (who.bag().method_5438(i).method_7947() > своё[i]) {
            ++n;
         }
      }

      return n;
   }

   public static boolean забит(BoryaEntity who) {
      for(int i = 0; i < 27; ++i) {
         if (who.bag().method_5438(i).method_7960()) {
            return false;
         }
      }

      return true;
   }

   static int ступень(class_1799 s) {
      if (!s.method_57826(class_9334.field_50075) && Ценности.метка(s) == null && !s.method_31573(class_3489.field_16444)) {
         if (!s.method_31574(class_1802.field_8110) && !s.method_31574(class_1802.field_8858) && !s.method_31574(class_1802.field_8200) && !s.method_31574(class_1802.field_8145) && !s.method_31573(class_3489.field_15528) && !s.method_31574(class_1802.field_8600) && !s.method_31573(class_3489.field_44591) && !s.method_31574(class_1802.field_8317) && !МешокБори.блок(s) && !s.method_31574(class_1802.field_29025) && !s.method_31574(class_1802.field_20407) && !s.method_31574(class_1802.field_20401) && !s.method_31574(class_1802.field_20394) && !s.method_31574(class_1802.field_27021) && !s.method_31574(class_1802.field_8328) && !s.method_31574(class_1802.field_8689) && !s.method_31574(class_1802.field_8602) && !s.method_31574(class_1802.field_8471) && !s.method_31574(class_1802.field_8696) && !s.method_31574(class_1802.field_20391)) {
            if (!s.method_31574(class_1802.field_8745) && !s.method_31574(class_1802.field_8153) && !s.method_31573(class_3489.field_15544)) {
               return !(s.method_7909() instanceof class_1738) && МешокБори.своя(s) < 0 && !s.method_31573(class_3489.field_42615) ? 3 : 2;
            } else {
               return 1;
            }
         } else {
            return 0;
         }
      } else {
         return -1;
      }
   }

   public static class_1799 выкинуть(BoryaEntity who) {
      class_1263 мешок = who.bag();
      int[] своё = своё(who);
      int лучшее = -1;
      int ступеньЛучшего = Integer.MAX_VALUE;

      for(int i = 0; i < 27; ++i) {
         class_1799 s = мешок.method_5438(i);
         if (!s.method_7960() && своё[i] <= 0) {
            int с = ступень(s);
            if (с != -1 && (с < ступеньЛучшего || с == ступеньЛучшего && s.method_7947() < мешок.method_5438(лучшее).method_7947())) {
               лучшее = i;
               ступеньЛучшего = с;
            }
         }
      }

      if (лучшее < 0) {
         return class_1799.field_8037;
      } else {
         class_1799 что = мешок.method_5438(лучшее).method_7972();
         мешок.method_5447(лучшее, class_1799.field_8037);
         мешок.method_5431();
         class_243 взгляд = who.method_5720();
         class_243 вбок = new class_243(-взгляд.field_1350, (double)0.0F, взгляд.field_1352);
         class_243 куда = вбок.method_1027() < 1.0E-4 ? who.method_19538().method_1031(1.3, (double)0.0F, (double)0.0F) : who.method_19538().method_1019(вбок.method_1029().method_1021(1.3));
         Toss.подНоги(who, что, куда);
         return что;
      }
   }

   public static class_2338 сундук(BoryaEntity who, class_3218 мир, double даль) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && !(Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z()) > даль + (double)24.0F)) {
         List<class_1799> лишнее = лишнее(who);
         if (лишнее.isEmpty()) {
            return null;
         } else {
            int cx = class_3532.method_15357(дом.x());
            int cz = class_3532.method_15357(дом.z());
            class_2338 лучший = null;
            double ближе = даль * даль;

            for(class_2338 p : class_2338.method_10094(cx - 24, дом.низ() - 1, cz - 24, cx + 24, дом.верх() + 1, cz + 24)) {
               if (мир.method_8477(p) && мир.method_8320(p).method_26204() instanceof class_2281 && !Box.trapped(мир, p) && BoryaBed.вДоме(дом, p)) {
                  double d = who.method_5707(class_243.method_24953(p));
                  if (!(d > ближе)) {
                     class_1263 ящик = Box.at(мир, p);
                     if (ящик != null && местоЕсть(ящик, лишнее)) {
                        лучший = p.method_10062();
                        ближе = d;
                     }
                  }
               }
            }

            return лучший;
         }
      } else {
         return null;
      }
   }

   static List<class_1799> лишнее(BoryaEntity who) {
      class_1263 мешок = who.bag();
      int[] своё = своё(who);
      List<class_1799> всё = new ArrayList();

      for(int i = 0; i < 27; ++i) {
         class_1799 s = мешок.method_5438(i);
         if (s.method_7947() > своё[i]) {
            всё.add(s.method_46651(s.method_7947() - своё[i]));
         }
      }

      return всё;
   }

   static boolean местоЕсть(class_1263 ящик, List<class_1799> что) {
      for(int i = 0; i < ящик.method_5439(); ++i) {
         class_1799 там = ящик.method_5438(i);

         for(class_1799 s : что) {
            if (там.method_7960()) {
               if (ящик.method_5437(i, s)) {
                  return true;
               }
            } else if (class_1799.method_31577(там, s) && там.method_7947() < там.method_7914() && ящик.method_5437(i, s)) {
               return true;
            }
         }
      }

      return false;
   }

   public static int положить(BoryaEntity who, class_1263 ящик) {
      class_1263 мешок = who.bag();
      int[] своё = своё(who);
      int положил = 0;

      for(int i = 0; i < 27; ++i) {
         class_1799 s = мешок.method_5438(i);
         int лишнего = s.method_7947() - своё[i];
         if (лишнего > 0) {
            class_1799 часть = s.method_46651(лишнего);
            int легло = лишнего - вЯщик(ящик, часть).method_7947();
            if (легло > 0) {
               s.method_7934(легло);
               положил += легло;
               if (s.method_7960()) {
                  мешок.method_5447(i, class_1799.field_8037);
               }
            }
         }
      }

      мешок.method_5431();
      ящик.method_5431();
      return положил;
   }

   static class_1799 вЯщик(class_1263 ящик, class_1799 s) {
      for(int i = 0; i < ящик.method_5439() && !s.method_7960(); ++i) {
         class_1799 там = ящик.method_5438(i);
         if (!там.method_7960() && class_1799.method_31577(там, s) && там.method_7947() < там.method_7914() && ящик.method_5437(i, s)) {
            int n = Math.min(там.method_7914() - там.method_7947(), s.method_7947());
            там.method_7933(n);
            s.method_7934(n);
         }
      }

      for(int i = 0; i < ящик.method_5439() && !s.method_7960(); ++i) {
         if (ящик.method_5438(i).method_7960() && ящик.method_5437(i, s)) {
            int n = Math.min(s.method_7947(), Math.min(s.method_7914(), ящик.method_5444()));
            ящик.method_5447(i, s.method_46651(n));
            s.method_7934(n);
         }
      }

      return s;
   }

   static boolean цел(class_3218 мир, class_2338 p) {
      return p != null && мир.method_8477(p) && мир.method_8320(p).method_26204() instanceof class_2281;
   }

   static boolean нужнаДелу(BoryaEntity who, class_1542 e) {
      class_1799 s = e.method_6983();
      return s.method_57826(class_9334.field_50075) || s.method_31573(class_3489.field_15539) || ПодЗемлёй.рудное(s) || e.method_24921() == who;
   }
}
