package net.donila.friend.fabric.task;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ПробаПодарка;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Инструменты;
import net.donila.friend.task.Поесть;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1738;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_9334;

public final class Броски {
   public static final double ПОРОГ = 0.65;
   static final double ОСНОВА = (double)-3.0F;
   static final double ВЗГЛЯД = (double)2.5F;
   static final double БЛИЗКО = (double)1.5F;
   static final double УПАЛА = (double)1.5F;
   static final double СТОЯЛ = (double)1.0F;
   static final double УГОЛ_ДА = (double)15.0F;
   static final double УГОЛ_НЕТ = (double)60.0F;
   static final double ДАЛЬ_ДА = (double)3.0F;
   static final double ДАЛЬ_НЕТ = (double)8.0F;
   static final double УПАЛА_ДА = (double)1.5F;
   static final double УПАЛА_НЕТ = (double)3.5F;
   static final double СКОРОСТЬ_ДА = (double)1.0F;
   static final double СКОРОСТЬ_НЕТ = (double)5.0F;
   static final double ЗАМЕЧАЕТ = (double)16.0F;
   static final int ЛЕЧЬ_ДОЛЬШЕ = 30;
   static final int ГЛЯНУТЬ = 20;
   static final double ЗАБЫТЬ_ДАЛЬ = (double)24.0F;
   static final int ЗАБЫТЬ_ПОСЛЕ = 6000;
   static final int СЛЕД = 6;
   private final Map<UUID, Бросок> все = new LinkedHashMap();
   private final Map<UUID, ArrayDeque<class_243>> следы = new HashMap();

   public void тик(BoryaEntity who) {
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         long var12 = мир.method_8510();

         for(class_1657 ты : мир.method_18456()) {
            ArrayDeque<class_243> след = (ArrayDeque)this.следы.computeIfAbsent(ты.method_5667(), (u) -> new ArrayDeque());
            if ((double)ты.method_5739(who) > (double)32.0F) {
               след.clear();
            } else {
               след.addLast(ты.method_19538());

               while(след.size() > 6) {
                  след.removeFirst();
               }
            }
         }

         for(class_1542 e : мир.method_8390(class_1542.class, who.method_5829().method_1014((double)16.0F), (в) -> в.method_5805() && в.method_6985() <= 2 && в.method_24921() instanceof class_1657)) {
            if (!this.все.containsKey(e.method_5667())) {
               class_1297 var8 = e.method_24921();
               if (var8 instanceof class_1657) {
                  class_1657 ты = (class_1657)var8;
                  if (!ты.method_7325()) {
                     Суд суд = просьба(who, e.method_6983(), var12) ? Суд.ПРОСЬБА : Суд.ЛЕТИТ;
                     this.все.put(e.method_5667(), new Бросок(e, ты, угол(ты, who), (double)ты.method_5739(who), this.скорость(ты), суд, var12));
                     if (суд == Суд.ПРОСЬБА) {
                        boolean var10000;
                        label91: {
                           Task var11 = who.tasks().current();
                           if (var11 instanceof Поесть) {
                              Поесть поесть = (Поесть)var11;
                              if (!поесть.просит() && поесть.ищетСебе(who)) {
                                 var10000 = true;
                                 break label91;
                              }
                           }

                           var10000 = false;
                        }

                        boolean ищет = var10000;
                        McFriend.LOGGER.info("Боря: {} от тебя — {}, беру без суда", e.method_6983().method_7964().getString(), ищет ? "голоден, ищу еду" : "это я сам просил");
                     }
                  }
               }
            }
         }

         Iterator<Map.Entry<UUID, Бросок>> it = this.все.entrySet().iterator();

         while(it.hasNext()) {
            Бросок б = (Бросок)((Map.Entry)it.next()).getValue();
            class_1542 e = б.вещь;
            if (e.method_5805() && e.method_37908() == мир && !((double)e.method_5739(who) > (double)24.0F) && e.method_6985() <= 6000) {
               if (б.суд == Суд.ЛЕТИТ) {
                  boolean легла = e.method_24828() || e.method_5799() || e.method_6985() > 5 && e.method_18798().method_1027() < 4.0E-4 || e.method_6985() >= 30 || !e.method_6977();
                  if (легла) {
                     this.судить(who, б, var12);
                  }
               }
            } else {
               it.remove();
            }
         }

      }
   }

   private void судить(BoryaEntity who, Бросок б, long сейчас) {
      double dx = б.вещь.method_23317() - who.method_23317();
      double dz = б.вещь.method_23321() - who.method_23321();
      б.упала = Math.sqrt(dx * dx + dz * dz);
      double взгляд = (double)2.5F * доля(б.угол, (double)15.0F, (double)60.0F);
      double близко = (double)1.5F * доля(б.даль, (double)3.0F, (double)8.0F);
      double рядом = (double)1.5F * доля(б.упала, (double)1.5F, (double)3.5F);
      double стоял = (double)1.0F * доля(б.скорость, (double)1.0F, (double)5.0F);
      б.процент = (double)1.0F / ((double)1.0F + Math.exp(-((double)-3.0F + взгляд + близко + рядом + стоял)));
      б.суд = б.процент >= 0.65 ? Суд.ПОДАРОК : Суд.МУСОР;
      б.судилВ = сейчас;
      String что = б.вещь.method_6983().method_7964().getString();
      McFriend.LOGGER.info("Боря: {} — {} {}% (повёрнут {}°, ты в {} бл, легла в {} бл, шёл {} бл/с)", new Object[]{что, б.суд == Суд.ПОДАРОК ? "подарок" : "мусор, не беру", Math.round(б.процент * (double)100.0F), String.format(Locale.ROOT, "%.0f", б.угол), String.format(Locale.ROOT, "%.1f", б.даль), String.format(Locale.ROOT, "%.1f", б.упала), String.format(Locale.ROOT, "%.1f", б.скорость)});
      if (who.method_5752().contains("mcfriend.proba_podarka")) {
         ПробаПодарка.сказать(б.кто, что, б.процент, б.суд == Суд.ПОДАРОК, б.угол, взгляд, б.даль, близко, б.упала, рядом, б.скорость, стоял);
      }

   }

   static boolean просьба(BoryaEntity who, class_1799 s, long сейчас) {
      if (s.method_57826(class_9334.field_50075)) {
         Task var5 = who.tasks().current();
         if (var5 instanceof Поесть) {
            Поесть поесть = (Поесть)var5;
            if (поесть.просит() || поесть.ищетСебе(who) && Поесть.можноИзРук(s)) {
               return true;
            }
         }

         if (who.голод().кусочекЖдёт(сейчас)) {
            return true;
         }
      }

      if (s.method_31573(class_3489.field_42612) && Инструменты.ждётТопор(who)) {
         return true;
      } else if (!who.запасДерева().просит(who, s) && !who.запасЖелеза().просит(who, s)) {
         if (who.снаряжение().ждёт()) {
            if (who.снаряжение().ждётБроню()) {
               if (s.method_7909() instanceof class_1738) {
                  return true;
               }
            } else if (s.method_31573(class_3489.field_42611)) {
               return true;
            }
         }

         return Рыба.рыба(s) && who.рыба().ждёт(сейчас);
      } else {
         return true;
      }
   }

   static double угол(class_1657 ты, class_1297 к) {
      double dx = к.method_23317() - ты.method_23317();
      double dz = к.method_23321() - ты.method_23321();
      if (dx * dx + dz * dz < 1.0E-4) {
         return (double)0.0F;
      } else {
         double надо = Math.toDegrees(Math.atan2(-dx, dz));
         return Math.abs(class_3532.method_15338((double)ты.method_36454() - надо));
      }
   }

   double скорость(class_1657 ты) {
      ArrayDeque<class_243> след = (ArrayDeque)this.следы.get(ты.method_5667());
      if (след != null && след.size() >= 2) {
         class_243 было = (class_243)след.peekFirst();
         class_243 стало = (class_243)след.peekLast();
         double dx = стало.field_1352 - было.field_1352;
         double dz = стало.field_1350 - было.field_1350;
         return Math.sqrt(dx * dx + dz * dz) * (double)20.0F / (double)(след.size() - 1);
      } else {
         return (double)0.0F;
      }
   }

   static double доля(double x, double да, double нет) {
      return class_3532.method_15350((нет - x) / (нет - да), (double)0.0F, (double)1.0F);
   }

   public boolean мусор(class_1542 e) {
      Бросок б = (Бросок)this.все.get(e.method_5667());
      return б != null && б.суд == Суд.МУСОР;
   }

   public boolean ждётСуда(class_1542 e) {
      Бросок б = (Бросок)this.все.get(e.method_5667());
      return б != null && б.суд == Суд.ЛЕТИТ;
   }

   public Boolean судил(class_1542 e) {
      Бросок б = (Бросок)this.все.get(e.method_5667());
      return б != null && б.суд != Суд.ЛЕТИТ ? б.взять() : null;
   }

   public class_1542 ближнийПодарок(BoryaEntity who, Predicate<class_1799> какой) {
      class_1542 ближний = null;

      for(Бросок б : this.все.values()) {
         class_1542 e = б.вещь;
         if (б.взять() && !б.недойти && e.method_5805() && какой.test(e.method_6983()) && Pickup.лежит(e) && !Pickup.достаёт(who, e) && !((double)e.method_5739(who) > (double)8.0F) && (ближний == null || e.method_5858(who) < ближний.method_5858(who))) {
            ближний = e;
         }
      }

      return ближний;
   }

   public void недойти(class_1542 e) {
      Бросок б = (Бросок)this.все.get(e.method_5667());
      if (б != null) {
         б.недойти = true;
      }

   }

   public class_1542 глядеть(long сейчас) {
      Бросок последний = null;

      for(Бросок б : this.все.values()) {
         boolean глядит = б.суд == Суд.ЛЕТИТ || б.суд == Суд.ПРОСЬБА && сейчас - б.бросилВ <= 50L || б.судилВ >= 0L && сейчас - б.судилВ <= 20L;
         if (глядит && б.вещь.method_5805() && (последний == null || б.бросилВ >= последний.бросилВ)) {
            последний = б;
         }
      }

      return последний != null ? последний.вещь : null;
   }

   public boolean мусорРядом(class_1657 ты, BoryaEntity who) {
      for(Бросок б : this.все.values()) {
         if (б.суд == Суд.МУСОР && б.кто == ты && б.вещь.method_5805() && (double)б.вещь.method_5739(who) <= (double)8.0F) {
            return true;
         }
      }

      return false;
   }

   public int этоТебе(class_1657 ты, BoryaEntity who) {
      int стало = 0;

      for(Бросок б : this.все.values()) {
         if (б.суд == Суд.МУСОР && б.кто == ты && б.вещь.method_5805() && (double)б.вещь.method_5739(who) <= (double)8.0F) {
            б.суд = Суд.ПОДАРОК;
            б.недойти = false;
            ++стало;
         }
      }

      McFriend.LOGGER.info("Боря: «Это тебе» — {} мусорных стали подарками", стало);
      return стало;
   }

   public static enum Суд {
      ЛЕТИТ,
      ПОДАРОК,
      МУСОР,
      ПРОСЬБА;

      // $FF: synthetic method
      private static Суд[] $values() {
         return new Суд[]{ЛЕТИТ, ПОДАРОК, МУСОР, ПРОСЬБА};
      }
   }

   public static final class Бросок {
      final class_1542 вещь;
      final class_1657 кто;
      final double угол;
      final double даль;
      final double скорость;
      Суд суд;
      double процент = (double)-1.0F;
      double упала = (double)-1.0F;
      long судилВ = -1L;
      long бросилВ;
      boolean недойти;

      Бросок(class_1542 вещь, class_1657 кто, double угол, double даль, double скорость, Суд суд, long бросилВ) {
         this.вещь = вещь;
         this.кто = кто;
         this.угол = угол;
         this.даль = даль;
         this.скорость = скорость;
         this.суд = суд;
         this.бросилВ = бросилВ;
      }

      boolean взять() {
         return this.суд == Суд.ПОДАРОК || this.суд == Суд.ПРОСЬБА;
      }
   }
}
