package net.donila.friend.fabric.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.class_1299;
import net.minecraft.class_1308;
import net.minecraft.class_1548;
import net.minecraft.class_1551;
import net.minecraft.class_1589;
import net.minecraft.class_1621;
import net.minecraft.class_1642;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_3218;

final class Уверенность {
   static final double ЗАПАС = (double)10.0F;
   static final double СЧИТАЕТ = (double)16.0F;
   static final double НА_ТЕБЕ = (double)5.0F;
   static final double НА_ТЕБЕ_НЕ_ИЗ_ТАБЛИЦЫ = (double)2.0F;
   static final double НЕ_ИЗ_ТАБЛИЦЫ = (double)50.0F;
   static final double НИКОГДА = (double)1000.0F;
   private static final float ВЕСЬ_ЗАПАС_ОТ = 0.75F;
   private static final double СЛЕДУЮЩИЙ_ПРИ_РАЗМАХЕ = 0.6666666666666666;
   private static final double КРИПЕР_У_ДОМА = (double)12.0F;
   static final double НЕЙТРАЛЬНЫЙ_ОТ = (double)5.0F;
   static final double УВЕРЕННЫЙ_ОТ = (double)10.0F;

   static double вес(class_1308 м, boolean незеритВесь) {
      class_1299<?> т = м.method_5864();
      if (т != class_1299.field_20346 && т != class_1299.field_38095 && т != class_1299.field_6119 && т != class_1299.field_6116 && т != class_1299.field_6086 && т != class_1299.field_6078) {
         if (м instanceof class_1621) {
            class_1621 слизень = (class_1621)м;
            if (!(м instanceof class_1589)) {
               return слизень.method_7152() >= 4 ? (double)8.0F : (double)2.0F;
            }
         }

         if (т != class_1299.field_6125 && т != class_1299.field_6128 && т != class_1299.field_30052) {
            if (т != class_1299.field_6079 && т != class_1299.field_6055) {
               if (т != class_1299.field_6137 && т != class_1299.field_6098 && т != class_1299.field_49148 && т != class_1299.field_6105) {
                  if (т == class_1299.field_6123 && м.method_6047().method_31574(class_1802.field_8547)) {
                     return незеритВесь ? (double)15.0F : (double)1000.0F;
                  } else if (т == class_1299.field_6046) {
                     return Снаряжение.навыкКрипера() ? (double)12.0F : (double)1000.0F;
                  } else if (т != class_1299.field_6051 && т != class_1299.field_6071 && т != class_1299.field_6054 && т != class_1299.field_6123) {
                     if (т == class_1299.field_6084) {
                        return (double)8.0F;
                     } else if (т != class_1299.field_6145 && т != class_1299.field_6042 && т != class_1299.field_6118 && т != class_1299.field_6050 && т != class_1299.field_6059) {
                        return т != class_1299.field_6117 && т != class_1299.field_6091 && т != class_1299.field_6090 ? (double)50.0F : (double)30.0F;
                     } else {
                        return (double)16.0F;
                     }
                  } else {
                     double var10000;
                     if (м instanceof class_1642) {
                        class_1642 зомби = (class_1642)м;
                        if (зомби.method_6109()) {
                           var10000 = (double)8.0F;
                           return var10000;
                        }
                     }

                     var10000 = (double)6.0F;
                     return var10000;
                  }
               } else {
                  return Снаряжение.навыкСкелетов() ? (double)15.0F : (double)1000.0F;
               }
            } else {
               return (double)4.0F;
            }
         } else {
            return (double)2.0F;
         }
      } else {
         return (double)1000.0F;
      }
   }

   static boolean вплотную(class_1308 м) {
      class_1299<?> т = м.method_5864();
      return !Enemies.стрелок(м) && т != class_1299.field_6145 && т != class_1299.field_6046 && т != class_1299.field_6118 && т != class_1299.field_6090 && (т != class_1299.field_6123 || !м.method_6047().method_31574(class_1802.field_8547));
   }

   static double запас(BoryaEntity who) {
      return запас(who, false, (class_1308)null);
   }

   static double запас(BoryaEntity who, boolean стрелки, class_1308 цель) {
      float доля = who.method_6032() / who.method_6063();
      return ((double)10.0F + Снаряжение.бонус(who, стрелки, цель)) * (double)(доля > 0.75F ? 1.0F : доля);
   }

   static boolean стрелкиВСчёте(BoryaEntity who, class_1308 цель) {
      if (цель != null && Enemies.стрелок(цель)) {
         return true;
      } else {
         Enemies враги = who.враги();

         for(class_1308 м : враги.злые()) {
            if (м.method_5805() && (double)м.method_5739(who) <= (double)16.0F && враги.знает(м) && Enemies.стрелок(м)) {
               return true;
            }
         }

         return false;
      }
   }

   static double сумма(BoryaEntity who, class_1308 цель) {
      double сумма = (double)0.0F;
      double самый = цель == null ? (double)0.0F : сколько(who, цель);
      Enemies враги = who.враги();

      for(class_1308 м : враги.злые()) {
         if (м.method_5805() && м != цель && !((double)м.method_5739(who) > (double)16.0F) && враги.знает(м)) {
            сумма += сколько(who, м);
            самый = Math.max(самый, сколько(who, м));
         }
      }

      сумма = цель == null ? сумма : сумма + сколько(who, цель);
      return Снаряжение.умеетРазмах(who) ? самый + (сумма - самый) * 0.6666666666666666 : сумма;
   }

   private static double сколько(BoryaEntity who, class_1308 м) {
      double вес = вес(м, Снаряжение.незеритВесь(who));
      return Threat.наКого(м) instanceof class_1657 && вплотную(м) ? вес / (вес == (double)50.0F ? (double)2.0F : (double)5.0F) : вес;
   }

   static boolean осилит(BoryaEntity who, class_1308 цель) {
      return сумма(who, цель) <= запас(who, стрелкиВСчёте(who, цель), цель);
   }

   static Set<String> метки(BoryaEntity who, class_1308 цель) {
      Set<String> метки = new HashSet(Enemies.про(цель));
      Enemies враги = who.враги();
      int ещё = 0;
      boolean разные = false;

      for(class_1308 м : враги.злые()) {
         if (м.method_5805() && м != цель && (double)м.method_5739(who) <= (double)16.0F && враги.знает(м)) {
            ++ещё;
            разные |= м.method_5864() != цель.method_5864();
         }
      }

      if (ещё > 0) {
         метки.add("много");
      }

      if (разные) {
         метки.add("разные");
      }

      if (цель instanceof class_1551) {
         метки.add(цель.method_5799() ? "в воде" : "на суше");
      }

      class_1937 var10 = who.method_37908();
      if (var10 instanceof class_3218 мир) {
         if (мир.method_19500(who.method_24515())) {
            метки.add("в деревне");
         }
      }

      HomeMemory.Дом дом = who.дом().дом();
      if (цель instanceof class_1548 && дом != null && Math.hypot(цель.method_23317() - дом.x(), цель.method_23321() - дом.z()) <= (double)12.0F) {
         метки.add("у дома");
      }

      метки.add(тон(сильнее(who, цель)));
      if (who.method_6047().method_7960()) {
         метки.add("кулаки");
      }

      return метки;
   }

   static double сильнее(BoryaEntity who, class_1308 цель) {
      return запас(who, стрелкиВСчёте(who, цель), цель) - сумма(who, цель);
   }

   static String тон(double сильнее) {
      return сильнее >= (double)10.0F ? "уверенный" : (сильнее >= (double)5.0F ? "нейтральный" : "неуверенный");
   }

   static String тонДоДраки(BoryaEntity who, class_1308 цель) {
      boolean дерётся = (Fight.всегда || OpenSkills.бой()) && !who.method_5752().contains("mcfriend.без_драки");
      return дерётся ? тон(сильнее(who, цель)) : "неуверенный";
   }

   private Уверенность() {
   }
}
