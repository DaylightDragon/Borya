package net.donila.friend.fabric.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3959;
import net.minecraft.class_239.class_240;
import net.minecraft.class_2902.class_2903;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class RainTalk {
   static final int МЕЖДУ = 80;
   static final double БЕЖАТЬ_ЕЩЁ = (double)5.0F;
   static final int ПЕРЕЖДАТЬ_ОТ = 2400;
   static final int ПЕРЕЖДАТЬ_ДО = 3600;
   static final int ЖДАТЬ_СКАЗАТЬ = 160;
   static final int ЖДАТЬ_ВЫСОХ = 400;
   static final int ЖДАТЬ_НАЧАЛО = 100;
   static final int НОВЫЙ_ДОЖДЬ = 600;
   static final int ГЛЯДЕТЬ = 20;
   static final int ДОВЕСТИ = 20;
   static final int ИСКАТЬ_УЛИЦУ = 8;
   static final double ТЫ_РЯДОМ = (double)16.0F;
   public static final String ПРО_ПОГОДУ = "сказал про погоду";
   private static final AtomicInteger СБРОС;
   private int сброшено;
   private boolean дождь;
   private long дождьБыл;
   private boolean началоГотово;
   private long началоЖдётС;
   private boolean бегСказан;
   private boolean прятался;
   private Shelter.Вид добежалДо;
   private long добежалКогда;
   private long пережидатьС;
   private boolean негдеСказано;
   private long негдеС;
   private boolean высохСказано;
   private long высохЖдётС;
   private boolean мокВЭтотДождь;
   private long конецЖдётС;
   private long снегБыл;
   private boolean снегЖдёт;
   private Сценка сценка;
   private class_243 смотрелНаТочку;
   private class_1657 смотрелНаТебя;
   private long последняя;
   private Lines.Фраза говорит;
   private int кусок;
   private int взгляд;
   private final List<class_2960> история;
   private Lines.Фраза последняяФраза;

   public RainTalk() {
      this.сброшено = СБРОС.get();
      this.дождьБыл = -1L;
      this.началоЖдётС = -1L;
      this.добежалКогда = -1L;
      this.пережидатьС = -1L;
      this.негдеС = -1L;
      this.высохЖдётС = -1L;
      this.конецЖдётС = -1L;
      this.снегБыл = -1L;
      this.последняя = -1L;
      this.кусок = -1;
      this.взгляд = Integer.MIN_VALUE;
      this.история = new ArrayList();
   }

   public static void сброс() {
      СБРОС.incrementAndGet();
   }

   public void tick(BoryaEntity who) {
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         long var9 = мир.method_8510();
         if (this.сброшено != СБРОС.get()) {
            this.сброшено = СБРОС.get();
            this.сбросить(who, var9);
         }

         this.лицоПоКуску(who);
         if (who.bubble().моя(this)) {
            this.последняя = var9;
         }

         Weather погода = who.погода();
         boolean снаружи = погода.снаружиДождь();
         boolean наНём = снаружи && погода.сейчас().где() == Weather.Где.НА_НЁМ;
         boolean прячется = who.tasks().current() instanceof Hide;
         if (снаружи) {
            if (!this.дождь || var9 - this.дождьБыл > 600L) {
               this.новыйДождь();
            }

            this.дождь = true;
            this.дождьБыл = var9;
         } else if (this.дождь && !мир.method_8419()) {
            this.дождь = false;
            this.кончился(who, var9);
         }

         this.сценка(who, var9, прячется);
         if (this.дождь) {
            this.началоИБег(who, var9, наНём, прячется);
            this.добежал(who, var9);
            this.высох(who, var9, прячется);
            this.пережидает(who, var9, прячется);
            this.негде(who, var9, наНём, прячется);
         } else {
            this.конец(who, var9);
         }

         this.снег(who, var9);
         this.прятался = прячется;
      }
   }

   private void новыйДождь() {
      this.началоГотово = false;
      this.началоЖдётС = -1L;
      this.пережидатьС = -1L;
      this.негдеСказано = false;
      this.негдеС = -1L;
      this.высохСказано = false;
      this.высохЖдётС = -1L;
      this.мокВЭтотДождь = false;
      this.конецЖдётС = -1L;
   }

   private void началоИБег(BoryaEntity who, long сейчас, boolean наНём, boolean прячется) {
      if (!this.началоГотово && наНём) {
         if (this.началоЖдётС < 0L) {
            this.началоЖдётС = сейчас;
         }

         if (who.said().можно(Lines.ДОЖДЬ_НАЧАЛСЯ, сейчас) && сейчас - this.началоЖдётС <= 100L) {
            if (this.можно(who, сейчас) && this.сразу(who, Lines.ДОЖДЬ_НАЧАЛСЯ, "первые капли", сейчас)) {
               this.началоГотово = true;
            }
         } else {
            this.началоГотово = true;
         }
      }

      if (прячется && !this.прятался) {
         this.бегСказан = false;
      }

      if (прячется && !this.бегСказан && who.said().можно(Lines.ДОЖДЬ_БЕЖИТ, сейчас)) {
         Shelter.Место м = who.укрытие().место();
         if (м != null && Math.sqrt(who.method_24515().method_10262(м.где())) > (double)5.0F && this.можно(who, сейчас)) {
            this.бегСказан = this.сразу(who, Lines.ДОЖДЬ_БЕЖИТ, "бежит в укрытие: " + м.словами(), сейчас);
         }

      }
   }

   void спрятался(BoryaEntity who, Shelter.Вид вид) {
      this.добежалДо = вид;
      this.добежалКогда = who.method_37908().method_8510();
   }

   private void добежал(BoryaEntity who, long сейчас) {
      if (this.добежалДо != null) {
         if (сейчас - this.добежалКогда > 160L) {
            this.добежалДо = null;
         } else if (this.можно(who, сейчас)) {
            boolean дом = this.добежалДо == Shelter.Вид.ДОМ || this.добежалДо == Shelter.Вид.ДОМ_У_ПЕЧКИ;
            class_2960 вид = дом ? Lines.ДОЖДЬ_ДОМА : Lines.ДОЖДЬ_УКРЫЛСЯ;
            if (who.said().можно(вид, сейчас)) {
               this.глядя(who, вид, Set.of(), "спрятался: " + this.добежалДо.слово, false, сейчас);
            }

            this.добежалДо = null;
            this.пережидатьС = сейчас + (long)this.через(who);
         }
      }
   }

   private void высох(BoryaEntity who, long сейчас, boolean прячется) {
      int уровень = who.вода().уровень();
      if (уровень > 0) {
         this.мокВЭтотДождь = true;
      }

      if (!this.высохСказано && this.высохЖдётС < 0L && this.мокВЭтотДождь && уровень == 0 && who.погода().вСухомУДождя() && !прячется) {
         this.высохЖдётС = сейчас;
         this.мокВЭтотДождь = false;
         this.добежалДо = null;
      }

      if (this.высохЖдётС >= 0L) {
         if (сейчас - this.высохЖдётС <= 400L && who.погода().вСухомУДождя()) {
            if (this.можно(who, сейчас)) {
               class_2960 вид = Shelter.дома(who) ? Lines.ДОЖДЬ_ДОМА : Lines.ДОЖДЬ_УКРЫЛСЯ;
               this.глядя(who, вид, Set.of("сухой"), "высох в укрытии", false, сейчас);
               this.высохСказано = true;
               this.высохЖдётС = -1L;
            }

         } else {
            this.высохЖдётС = -1L;
         }
      }
   }

   private void пережидает(BoryaEntity who, long сейчас, boolean прячется) {
      if (who.погода().вСухомУДождя() && !прячется) {
         if (this.пережидатьС < 0L) {
            this.пережидатьС = сейчас + (long)this.через(who);
         } else {
            if (сейчас >= this.пережидатьС && this.можно(who, сейчас) && who.said().можно(Lines.ДОЖДЬ_ЖДЁТ, сейчас)) {
               this.глядя(who, Lines.ДОЖДЬ_ЖДЁТ, Set.of(), "пережидает дождь", false, сейчас);
               this.пережидатьС = сейчас + (long)this.через(who);
            }

         }
      }
   }

   private void негде(BoryaEntity who, long сейчас, boolean наНём, boolean прячется) {
      if (наНём && !прячется && who.укрытие().нет()) {
         boolean пора = !this.негдеСказано || сейчас >= this.негдеС;
         if (пора && this.можно(who, сейчас) && who.said().можно(Lines.ДОЖДЬ_НЕГДЕ, сейчас)) {
            this.сразу(who, Lines.ДОЖДЬ_НЕГДЕ, "укрытия нет", сейчас);
            this.негдеСказано = true;
            this.негдеС = сейчас + (long)this.через(who);
         }

      }
   }

   private void кончился(BoryaEntity who, long сейчас) {
      this.добежалДо = null;
      this.высохЖдётС = -1L;
      if (this.сценка != null && this.сценка.шаг != Шаг.ГОВОРИТ) {
         this.бросить(who);
      }

      if (who.said().можно(Lines.ДОЖДЬ_КОНЧИЛСЯ, сейчас)) {
         this.конецЖдётС = сейчас;
      }

   }

   private void конец(BoryaEntity who, long сейчас) {
      if (this.конецЖдётС >= 0L) {
         if (сейчас - this.конецЖдётС > 160L) {
            this.конецЖдётС = -1L;
         } else {
            if (this.можно(who, сейчас)) {
               this.конецЖдётС = -1L;
               this.глядя(who, Lines.ДОЖДЬ_КОНЧИЛСЯ, Set.of(), "дождь кончился", true, сейчас);
            }

         }
      }
   }

   private void снег(BoryaEntity who, long сейчас) {
      Weather.Сводка с = who.погода().сейчас();
      boolean наНём = с.что() == Weather.Осадки.СНЕГ && с.где() == Weather.Где.НА_НЁМ;
      if (наНём) {
         if (this.снегБыл < 0L || сейчас - this.снегБыл > 600L) {
            this.снегЖдёт = true;
         }

         this.снегБыл = сейчас;
      }

      if (this.снегЖдёт) {
         if (наНём && who.said().можно(Lines.СНЕГ, сейчас)) {
            if (this.можно(who, сейчас)) {
               this.сразу(who, Lines.СНЕГ, "пошёл снег", сейчас);
               this.снегЖдёт = false;
            }

         } else {
            this.снегЖдёт = false;
         }
      }
   }

   private boolean сразу(BoryaEntity who, class_2960 вид, String почему, long сейчас) {
      Lines.Фраза ф = Lines.про(вид, who, who.met(), who.method_59922(), this.есть(who));
      if (ф.пусто()) {
         return false;
      } else {
         Сценка с = new Сценка(вид, ф, почему);
         с.ты = ф.тебе() ? this.ты(who) : null;
         this.говорить(who, с, сейчас);
         return true;
      }
   }

   private void глядя(BoryaEntity who, class_2960 вид, Set<String> нужно, String почему, boolean поглядеть, long сейчас) {
      Lines.Фраза ф = Lines.про(вид, who, who.met(), who.method_59922(), this.есть(who), нужно);
      if (!ф.пусто()) {
         Сценка с = new Сценка(вид, ф, почему);
         class_1657 ты = this.ты(who);
         class_243 улица = улица(who);
         if (поглядеть && улица != null) {
            с.шаг = Шаг.УЛИЦА;
            с.точка = улица;
            с.ты = ф.тебе() ? ты : null;
         } else {
            с.шаг = Шаг.ПОВОРОТ;
            if (ф.тебе() && ты != null) {
               с.ты = ты;
            } else if (улица != null) {
               с.точка = улица;
            } else {
               с.ты = ты;
            }
         }

         if (!с.естьКуда()) {
            this.говорить(who, с, сейчас);
         } else {
            с.с = сейчас;
            this.сценка = с;
            this.смотреть(who, с);
         }
      }
   }

   private void сценка(BoryaEntity who, long сейчас, boolean прячется) {
      Сценка с = this.сценка;
      if (с != null) {
         Task дело = who.tasks().current();
         if (!(дело instanceof Boom) && !(дело instanceof Fear) && !(дело instanceof Foe) && !(дело instanceof Fallen) && !who.ordered() && !прячется && !занятКроватью(дело) && who.ворчитНа() == null) {
            long прошло = сейчас - с.с;
            switch (с.шаг.ordinal()) {
               case 0:
                  this.смотреть(who, с);
                  if ((!who.eyes().наЦели() || прошло < 20L) && прошло < 40L) {
                     return;
                  }

                  if (с.ты != null) {
                     с.точка = null;
                     с.шаг = Шаг.ПОВОРОТ;
                     с.с = сейчас;
                     this.смотреть(who, с);
                     return;
                  }

                  this.говоритьВСценке(who, с, сейчас);
                  break;
               case 1:
                  this.смотреть(who, с);
                  if (who.eyes().наЦели() || прошло >= 20L) {
                     this.говоритьВСценке(who, с, сейчас);
                  }
                  break;
               case 2:
                  if (who.bubble().моя(this)) {
                     this.смотреть(who, с);
                     return;
                  }

                  this.бросить(who);
            }

         } else {
            this.бросить(who);
         }
      }
   }

   private void говоритьВСценке(BoryaEntity who, Сценка с, long сейчас) {
      if (who.bubble().говорит()) {
         if (сейчас - с.с > 160L) {
            this.бросить(who);
         }

      } else {
         this.говорить(who, с, сейчас);
      }
   }

   private void смотреть(BoryaEntity who, Сценка с) {
      if (с.шаг == Шаг.УЛИЦА && с.точка != null) {
         who.eyes().смотреть(с.точка, false);
      } else if (с.ты != null) {
         who.eyes().смотреть(с.ты);
      } else if (с.точка != null) {
         who.eyes().смотреть(с.точка, false);
      }

   }

   private void бросить(BoryaEntity who) {
      Сценка с = this.сценка;
      this.сценка = null;
      if (с != null) {
         boolean наш = с.ты != null && who.eyes().кто() == с.ты || с.точка != null && who.eyes().точка() == с.точка;
         if (наш) {
            who.eyes().отпустить();
         }

      }
   }

   public boolean держитВзгляд() {
      return this.сценка != null && this.сценка.естьКуда();
   }

   private boolean можно(BoryaEntity who, long сейчас) {
      if (this.сценка == null && !who.bubble().говорит() && (this.последняя < 0L || сейчас - this.последняя >= 80L)) {
         Water вода = who.вода();
         if (!вода.вВоде() && !вода.мнётся() && "НЕТ".equals(вода.наБерегу())) {
            Task дело = who.tasks().current();
            return !(дело instanceof Boom) && !(дело instanceof Fear) && !(дело instanceof Foe) && !(дело instanceof Fallen) && !(дело instanceof Tell) && !(дело instanceof Ashore) && !занятКроватью(дело) && who.ворчитНа() == null;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean занятКроватью(Task дело) {
      boolean var10000;
      if (!(дело instanceof BedCarry)) {
         label26: {
            if (дело instanceof Sleep) {
               Sleep сон = (Sleep)дело;
               if (сон.занятКроватью()) {
                  break label26;
               }
            }

            var10000 = false;
            return var10000;
         }
      }

      var10000 = true;
      return var10000;
   }

   private void говорить(BoryaEntity who, Сценка с, long сейчас) {
      Lines.Фраза ф = с.ф;
      who.bubble().сказать((Lines.Фраза)ф, (Object)this);
      who.said().сказал(с.вид, сейчас);
      who.met().встретил(с.вид);
      this.говорит = ф;
      this.кусок = -1;
      this.взгляд = Integer.MIN_VALUE;
      this.последняя = сейчас;
      this.история.add(с.вид);
      this.последняяФраза = ф;
      this.смотрелНаТочку = с.ты == null ? с.точка : null;
      this.смотрелНаТебя = с.ты;
      if (с.естьКуда()) {
         с.шаг = Шаг.ГОВОРИТ;
         с.с = сейчас;
         this.сценка = с;
         this.смотреть(who, с);
      }

      who.diary().write(сейчас, ф.тебе() ? "сказал игроку" : "сказал про погоду", "«" + ф.текст() + "»", "", 1, who.ordered() ? "приказ человека" : who.tasks().now(), с.почему);
      McFriend.LOGGER.info("Боря: погода — «{}» ({}, {}; глядя {})", new Object[]{ф.текст(), с.вид.method_12832(), с.почему, с.ты != null ? "на тебя" : (с.точка != null ? "на улицу" : "как есть")});
   }

   private Set<String> есть(BoryaEntity who) {
      Set<String> есть = new HashSet();
      class_3218 мир = (class_3218)who.method_37908();
      if (who.вода().уровень() == 0 && !who.вода().вВоде()) {
         есть.add("сухой");
      } else {
         есть.add("мокрый");
      }

      class_1657 ты = this.ты(who);
      if (ты != null && (мир.method_8520(ты.method_24515()) || мир.method_8520(class_2338.method_49637(ты.method_23317(), ты.method_5829().field_1325, ты.method_23321())))) {
         есть.add("ты под дождём");
      }

      if (!Shelter.дома(who)) {
         есть.add("не дома");
      }

      class_2338 печка = Shelter.печкаДома(who);
      if (печка != null) {
         есть.add("есть печка");
         class_2680 блок = мир.method_8320(печка);
         if (блок.method_28498(class_2741.field_12548) && (Boolean)блок.method_11654(class_2741.field_12548)) {
            есть.add("печка горит");
         }
      }

      Weather.Крыша чем = who.погода().сейчас().чем();
      if (чем == Weather.Крыша.ЛИСТВА) {
         есть.add("под деревом");
      } else if (чем == Weather.Крыша.КРЫША || чем == Weather.Крыша.ВОДА) {
         есть.add("не под деревом");
      }

      return есть;
   }

   private class_1657 ты(BoryaEntity who) {
      return who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), (double)16.0F, (кто) -> class_1301.field_6155.test(кто) && кто.method_5805());
   }

   private int через(BoryaEntity who) {
      return 2400 + who.method_59922().method_43048(1201);
   }

   static class_243 улица(BoryaEntity who) {
      class_3218 мир = (class_3218)who.method_37908();
      class_243 глаза = who.method_33571();
      class_2338 ноги = who.method_24515();
      if (!Shelter.подКрышей(мир, ноги)) {
         return глаза.method_1019(class_243.method_1030(-45.0F, who.method_5791()).method_1021((double)6.0F));
      } else {
         List<class_2338> открытые = new ArrayList();

         for(int dx = -8; dx <= 8; ++dx) {
            for(int dz = -8; dz <= 8; ++dz) {
               if (dx != 0 || dz != 0) {
                  int x = ноги.method_10263() + dx;
                  int z = ноги.method_10260() + dz;
                  if (мир.method_8624(class_2903.field_13197, x, z) <= ноги.method_10264() + 1) {
                     открытые.add(new class_2338(x, ноги.method_10264(), z));
                  }
               }
            }
         }

         открытые.sort(Comparator.comparingDouble((к) -> к.method_10262(ноги)));

         for(class_2338 к : открытые) {
            class_243 цель = new class_243((double)к.method_10263() + (double)0.5F, глаза.field_1351, (double)к.method_10260() + (double)0.5F);
            class_239 удар = мир.method_17742(new class_3959(глаза, цель, class_3960.field_23142, class_242.field_1348, who));
            if (удар.method_17783() == class_240.field_1333) {
               return цель.method_1019(цель.method_1020(глаза).method_1029().method_1021((double)2.0F));
            }
         }

         return null;
      }
   }

   private void сбросить(BoryaEntity who, long сейчас) {
      who.said().забыть();
      this.последняя = -1L;
      this.началоГотово = false;
      this.началоЖдётС = -1L;
      this.высохСказано = false;
      this.негдеСказано = false;
      this.снегЖдёт = this.снегБыл >= 0L;
      this.пережидатьС = сейчас + 100L;
      this.негдеС = сейчас + 100L;
      McFriend.LOGGER.info("Боря: молчание сброшено — из окна");
   }

   private void лицоПоКуску(BoryaEntity who) {
      if (this.говорит != null) {
         if (who.bubble().чья() != this) {
            this.говорит = null;
         } else {
            int сейчас = who.bubble().кусок();
            if (сейчас >= 0 && сейчас != this.кусок) {
               this.кусок = сейчас;
               if (сейчас < this.говорит.куски().size() && ((Lines.Кусок)this.говорит.куски().get(сейчас)).моргнуть()) {
                  who.eyes().моргнутьСейчас();
               }

               int лицо = this.говорит.взглядКуска(сейчас);
               if (лицо != this.взгляд) {
                  this.взгляд = лицо;
                  if (лицо != 0) {
                     float секунд = this.говорит.держать(сейчас);
                     if (who.eyes().выходкаСейчас() == лицо) {
                        who.eyes().продлить(лицо, секунд);
                     } else {
                        who.eyes().выходка(лицо, секунд);
                     }
                  }
               }

            }
         }
      }
   }

   public List<class_2960> история() {
      return this.история;
   }

   public class_243 улицаСейчас() {
      Сценка с = this.сценка;
      if (с == null) {
         return null;
      } else {
         return с.шаг != Шаг.УЛИЦА && с.ты != null ? null : с.точка;
      }
   }

   public Lines.Фраза последняяФраза() {
      return this.последняяФраза;
   }

   public class_243 смотрелНаТочку() {
      return this.смотрелНаТочку;
   }

   public class_1657 смотрелНаТебя() {
      return this.смотрелНаТебя;
   }

   static {
      Diary.класс("сказал про погоду", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      СБРОС = new AtomicInteger();
   }

   private static enum Шаг {
      УЛИЦА,
      ПОВОРОТ,
      ГОВОРИТ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{УЛИЦА, ПОВОРОТ, ГОВОРИТ};
      }
   }

   private static final class Сценка {
      final class_2960 вид;
      final Lines.Фраза ф;
      final String почему;
      Шаг шаг;
      long с;
      class_243 точка;
      class_1657 ты;

      Сценка(class_2960 вид, Lines.Фраза ф, String почему) {
         this.вид = вид;
         this.ф = ф;
         this.почему = почему;
      }

      boolean естьКуда() {
         return this.точка != null || this.ты != null;
      }
   }
}
