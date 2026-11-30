package net.donila.friend.fabric.task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3532;

final class Survey {
   static final int РАДИУС = 12;
   static final int ВЫСОТА = 6;
   static final int ПЕРЕСМОТР = 40;
   static final int НЕ_ЧАЩЕ = 600;
   static final int ПАУЗА_ОТ = 4;
   static final int ПАУЗА_ДО = 10;
   static final int ПОД_НОГИ_ОТ = 25;
   static final int ПОД_НОГИ_ДО = 50;
   static final int ПРИМЕТНОЕ_ОТ = 25;
   static final int ПРИМЕТНОЕ_ДО = 70;
   static final int ВДАЛЬ_ОТ = 50;
   static final int ВДАЛЬ_ДО = 100;
   static final int ПЛЕЧО_ОТ = 20;
   static final int ПЛЕЧО_ДО = 35;
   static final float ДОЛГИЙ = 0.08F;
   static final int СКАН_ТОЧЕК_ОТ = 3;
   static final int СКАН_ТОЧЕК_ДО = 5;
   static final int СКАН_ОТ = 8;
   static final int СКАН_ДО = 14;
   static final float СКАН_ШАГ_ОТ = 6.0F;
   static final float СКАН_ШАГ_ДО = 9.0F;
   static final float СКАН = 0.35F;
   static final float ЩУРИТСЯ = 0.3F;
   static final double ОТКРЫТО = (double)12.0F;
   static final double ДАЛЬ = (double)32.0F;
   static final double ПОД_НОГИ_БЛИЖЕ = (double)2.0F;
   static final double ПОД_НОГИ_ДАЛЬШЕ = (double)4.0F;
   static final float ГЛАЗАМИ = 20.0F;
   static final float ШИРЕ = 55.0F;
   static final float РЯДОМ_ДОЛЯ = 0.8F;
   static final int ДЕРЖИТ_ОТ = 40;
   static final int ДЕРЖИТ_ДО = 100;
   static final float ВБОК_ОТ = 20.0F;
   static final float ВБОК_ДО = 60.0F;
   static final float ИНОЕ = 15.0F;
   static final float НАКЛОН_ОТ = 5.0F;
   static final float НАКЛОН_ДО = 20.0F;
   static final float ВЫШЕ = 0.3F;
   static final float НИЖЕ = 0.3F;
   static final int ПОВОРОТ_ОТ = 20;
   static final int ПОВОРОТ_ДО = 35;
   static final double СТЕНА = (double)2.0F;
   static final int СТОРОН = 16;
   static final float ДОГНАЛО = 10.0F;
   static final int ОТ_СТЕНЫ_ДО = 60;
   static final int ОГЛЯНУТЬСЯ_ОТ = 400;
   static final int ОГЛЯНУТЬСЯ_ДО = 800;
   static final int ВЕС_ПРИМЕТНОГО = 5;
   static final int ВЕС_ВДАЛЬ = 3;
   static final int ВЕС_ПОД_НОГИ = 2;
   static final int ПРИМЕРИТЬ = 6;
   static final int ДАВНО = 900;
   static final double НОВОЕ_ВЕЩИ = (double)2.0F;
   static final double НОВОЕ_ВИДА = (double)1.5F;
   private class_243 точка;
   private int left;
   private String что = "";
   private boolean щурится;
   private final List<class_243> скан = new ArrayList();
   private int пауза;
   private int оглянуться;
   private final Map<Long, Integer> видел = new HashMap();
   private final Map<Sights.Примета, Integer> видПоследний = new HashMap();
   private float держитВбок;
   private float держитНаклон;
   private int держитДо;
   private boolean оглядывается;
   private boolean начал;
   private boolean отворачивается;
   private int отворачиваетсяС;
   private List<Sights.Приметное> приметы = List.of();
   private int искатьСнова;
   private class_2338 искалГде;

   void tick(BoryaEntity who) {
      if (this.точка != null && who.eyes().точка() != this.точка) {
         this.забыть(who);
      }

      if (!this.начал) {
         this.начал = true;
         this.держитДо = 0;
      }

      if (this.отворачивается) {
         if (!this.отвернулся(who)) {
            return;
         }

         this.отворачивается = false;
         this.держитДо = who.field_6012 + this.between(who, 40, 100);
         this.досмотрел(who);
         this.пауза = this.between(who, 4, 10);
      }

      who.осматриваться();
      if (who.field_6012 >= this.держитДо && !this.оглядывается) {
         if (this.отСтены(who)) {
            return;
         }

         if (!Tiredness.устал(who)) {
            this.новаяСторона(who);
            return;
         }

         this.держитДо = who.field_6012 + this.between(who, 40, 100);
      }

      if (this.пауза > 0) {
         --this.пауза;
      } else if (this.точка != null && this.left > 0) {
         if (--this.left <= 0) {
            if (!this.скан.isEmpty()) {
               this.туда(who, (class_243)this.скан.remove(0), this.between(who, 8, 14), this.что, true);
            } else {
               this.досмотрел(who);
               this.пауза = this.between(who, 4, 10);
            }
         }
      } else {
         this.выбрать(who);
      }
   }

   void сброс(BoryaEntity who) {
      if (this.точка != null) {
         this.кончить(who);
      }

      this.пауза = 0;
      this.начал = false;
      this.отворачивается = false;
      this.оглядывается = false;
   }

   String что() {
      return this.точка != null && this.left > 0 ? this.что : "";
   }

   private void выбрать(BoryaEntity who) {
      if (Tiredness.устал(who)) {
         this.подНоги(who);
      } else {
         boolean ночь = who.method_37908().method_23886();
         if (this.оглянуться == 0) {
            this.оглянуться = who.field_6012 + this.когдаОглянуться(who, ночь);
         }

         if (who.field_6012 >= this.оглянуться) {
            this.оглянуться = who.field_6012 + this.когдаОглянуться(who, ночь);
            this.черезПлечо(who);
         } else {
            Sights.Приметное вещь = this.приметное(who, ночь);
            double весПримет = вещь == null ? (double)0.0F : (double)5.0F * this.заметно(who, вещь.где()) * (this.давно(who, вещь.вид()) ? (double)1.5F : (double)1.0F);
            double жребий = who.method_59922().method_43058() * (весПримет + (double)3.0F + (double)2.0F);
            if (жребий < весПримет) {
               this.наПриметное(who, вещь);
            } else if (!(жребий < весПримет + (double)3.0F) || who.враги().настороже() || !this.вдаль(who)) {
               this.подНоги(who);
            }
         }
      }
   }

   private void подНоги(BoryaEntity who) {
      float поворот = this.опора(who);

      for(int попытка = 0; попытка < 4; ++попытка) {
         float можно = this.опора(who) + this.вбок(who);
         if (this.открыто(who, можно) >= (double)2.0F) {
            поворот = можно;
            break;
         }
      }

      double даль = (double)2.0F + who.method_59922().method_43058() * (double)2.0F;
      double угол = Math.toRadians((double)поворот);
      class_243 куда = who.method_19538().method_1031(-Math.sin(угол) * даль, 0.1, Math.cos(угол) * даль);
      this.туда(who, куда, this.длина(who, 25, 50), "под ноги", true);
   }

   private boolean вдаль(BoryaEntity who) {
      for(int попытка = 0; попытка < 4; ++попытка) {
         float поворот = this.опора(who) + this.вбок(who);
         float наклон = this.держитНаклон - who.method_59922().method_43057() * 4.0F;
         class_243 сторона = class_243.method_1030(наклон, поворот);
         if (Sights.открыто(who, сторона, (double)12.0F)) {
            int всего;
            if (who.method_59922().method_43057() < 0.35F) {
               int точек = this.between(who, 3, 5);
               float шаг = 6.0F + who.method_59922().method_43057() * 3.0F;
               if (who.method_59922().method_43056()) {
                  шаг = -шаг;
               }

               float начало = поворот - шаг * (float)(точек - 1) / 2.0F;
               this.скан.clear();

               for(int i = 1; i < точек; ++i) {
                  this.скан.add(this.вдаль(who, наклон, начало + шаг * (float)i));
               }

               int первая = this.between(who, 8, 14);
               this.туда(who, this.вдаль(who, наклон, начало), первая, "вдаль", true);
               всего = первая + (точек - 1) * 14;
            } else {
               всего = this.длина(who, 50, 100);
               this.туда(who, who.method_33571().method_1019(сторона.method_1021((double)32.0F)), всего, "вдаль", true);
            }

            if (who.method_59922().method_43057() < 0.3F) {
               this.прищуриться(who, всего);
            }

            return true;
         }
      }

      return false;
   }

   private class_243 вдаль(BoryaEntity who, float наклон, float поворот) {
      return who.method_33571().method_1019(class_243.method_1030(наклон, поворот).method_1021((double)32.0F));
   }

   private void черезПлечо(BoryaEntity who) {
      Sights.Приметное сзади = this.сзади(who);
      if (сзади != null) {
         int сколько = this.between(who, 20, 35) + 10;
         this.видел.put(сзади.где().method_10063(), who.field_6012 + 600);
         this.видПоследний.put(сзади.вид(), who.field_6012);
         this.туда(who, class_243.method_24953(сзади.где()), сколько, "через плечо " + сзади.вид().словами, false);
         this.оглядывается = true;
         if (сзади.вид() == Sights.Примета.ВОДА) {
            this.прищуриться(who, сколько);
         }

      } else {
         for(int попытка = 0; попытка < 4; ++попытка) {
            float поворот = who.field_6283 + 180.0F + (who.method_59922().method_43057() * 2.0F - 1.0F) * 40.0F;
            if (!(this.открыто(who, поворот) < (double)2.0F)) {
               class_243 куда = who.method_33571().method_1019(class_243.method_1030(0.0F, поворот).method_1021((double)8.0F));
               this.туда(who, куда, this.between(who, 20, 35), "через плечо", false);
               this.оглядывается = true;
               return;
            }
         }

         this.подНоги(who);
      }
   }

   private Sights.Приметное сзади(BoryaEntity who) {
      this.искать(who);
      List<Sights.Приметное> можно = new ArrayList();

      for(Sights.Приметное вещь : this.приметы) {
         Integer до = (Integer)this.видел.get(вещь.где().method_10063());
         if ((до == null || до <= who.field_6012) && !(this.наВиду(who, вещь.где()) > 0.15) && вещь.вид() != Sights.Примета.ЛИСТВА) {
            можно.add(вещь);
         }
      }

      for(int попытка = 0; попытка < 6 && !можно.isEmpty(); ++попытка) {
         Sights.Приметное вещь = (Sights.Приметное)можно.remove(who.method_59922().method_43048(можно.size()));
         if (Sights.видноКлетку(who, вещь.где())) {
            return вещь;
         }
      }

      return null;
   }

   private void наПриметное(BoryaEntity who, Sights.Приметное вещь) {
      class_2338 где = вещь.где();
      class_243 куда;
      int сколько;
      switch (вещь.вид()) {
         case ВОДА:
            куда = new class_243((double)где.method_10263() + (double)0.5F, (double)где.method_10264() + 0.9, (double)где.method_10260() + (double)0.5F);
            сколько = this.длина(who, 25, 50);
            break;
         case ЛИСТВА:
            куда = new class_243((double)где.method_10263() + (double)0.5F, (double)где.method_10264(), (double)где.method_10260() + (double)0.5F);
            сколько = this.длина(who, 25, 50);
            break;
         default:
            куда = class_243.method_24953(где);
            сколько = this.длина(who, 25, 70);
      }

      this.видел.put(где.method_10063(), who.field_6012 + 600);
      this.видПоследний.put(вещь.вид(), who.field_6012);
      this.туда(who, куда, сколько, вещь.вид().словами, true);
      if (вещь.вид() == Sights.Примета.ВОДА) {
         this.прищуриться(who, сколько);
      }

   }

   private Sights.Приметное приметное(BoryaEntity who, boolean ночь) {
      this.искать(who);
      List<Sights.Приметное> можно = new ArrayList();
      List<Double> веса = new ArrayList();
      double глазаВысота = who.method_23320();

      for(Sights.Приметное вещь : this.приметы) {
         Integer до = (Integer)this.видел.get(вещь.где().method_10063());
         if ((до == null || до <= who.field_6012) && (вещь.вид() != Sights.Примета.ЛИСТВА || !((double)вещь.где().method_10264() < глазаВысота + (double)1.0F)) && (вещь.вид() != Sights.Примета.ВОДА || who.method_37908().method_8316(вещь.где().method_10084()).method_15769())) {
            double даль = Math.sqrt(вещь.где().method_19770(who.method_33571()));
            можно.add(вещь);
            веса.add(this.вес(вещь.вид(), ночь) / ((double)1.0F + даль / (double)6.0F) * this.наВиду(who, вещь.где()) * (this.давно(who, вещь.вид()) ? (double)2.0F : (double)1.0F));
         }
      }

      for(int попытка = 0; попытка < 6 && !можно.isEmpty(); ++попытка) {
         int i = this.наугад(who, веса);
         Sights.Приметное вещь = (Sights.Приметное)можно.remove(i);
         веса.remove(i);
         if (Sights.видноКлетку(who, вещь.где())) {
            return вещь;
         }
      }

      return null;
   }

   private double наВиду(BoryaEntity who, class_2338 где) {
      double dx = (double)где.method_10263() + (double)0.5F - who.method_23317();
      double dz = (double)где.method_10260() + (double)0.5F - who.method_23321();
      float туда = (float)(Math.toDegrees(Math.atan2(dz, dx)) - (double)90.0F);
      float угол = Math.abs(class_3532.method_15393(туда - this.опора(who)));
      if (угол <= 25.0F) {
         return (double)3.0F;
      } else {
         return угол <= 70.0F ? 0.6 : 0.1;
      }
   }

   private boolean давно(BoryaEntity who, Sights.Примета вид) {
      Integer когда = (Integer)this.видПоследний.get(вид);
      return когда == null || who.field_6012 - когда > 900;
   }

   private double заметно(BoryaEntity who, class_2338 где) {
      double наВиду = this.наВиду(who, где);
      return наВиду >= (double)3.0F ? (double)1.0F : (наВиду >= 0.6 ? 0.4 : 0.1);
   }

   private double вес(Sights.Примета вид, boolean ночь) {
      double var10000;
      switch (вид) {
         case ВОДА:
         case ЛИСТВА:
         case ВЕЩЬ:
            var10000 = (double)1.0F;
            break;
         case РУДА:
            var10000 = (double)3.0F;
            break;
         case СВЕТ:
            var10000 = ночь ? (double)4.0F : (double)2.0F;
            break;
         case ЦВЕТОК:
            var10000 = (double)2.0F;
            break;
         default:
            throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   private void искать(BoryaEntity who) {
      class_2338 здесь = who.method_24515();
      if (who.field_6012 >= this.искатьСнова || this.искалГде == null || здесь.method_19455(this.искалГде) > 2) {
         this.приметы = Sights.приметное(who.method_37908(), who, 12, 6, who.method_59922());
         this.искатьСнова = who.field_6012 + 40;
         this.искалГде = здесь;
         this.видел.values().removeIf((до) -> до <= who.field_6012);
      }
   }

   private void туда(BoryaEntity who, class_243 куда, int тиков, String что, boolean глазами) {
      this.точка = куда;
      this.left = Math.max(1, тиков);
      this.что = что;
      if (глазами) {
         who.eyes().глянуть(куда);
      } else {
         who.eyes().смотреть(куда, false);
      }

   }

   private void прищуриться(BoryaEntity who, int тиков) {
      who.eyes().мимоходом(3, (float)тиков / 20.0F);
      this.щурится = true;
   }

   private void досмотрел(BoryaEntity who) {
      if (this.щурится) {
         who.eyes().погасить(3);
      }

      this.щурится = false;
      this.оглядывается = false;
      this.скан.clear();
      this.left = 0;
      this.что = "";
   }

   private void кончить(BoryaEntity who) {
      if (who.eyes().точка() == this.точка) {
         who.eyes().отпустить();
      }

      this.забыть(who);
   }

   private void забыть(BoryaEntity who) {
      if (this.щурится) {
         who.eyes().погасить(3);
      }

      this.щурится = false;
      this.оглядывается = false;
      this.отворачивается = false;
      this.точка = null;
      this.скан.clear();
      this.что = "";
   }

   private float опора(BoryaEntity who) {
      return who.field_6283 + this.держитВбок;
   }

   private void новаяСторона(BoryaEntity who) {
      float вбок = Float.NaN;
      float рядом = Float.NaN;
      float дальшеВбок = this.держитВбок;
      double дальше = (double)-1.0F;

      for(int попытка = 0; попытка < 8; ++попытка) {
         float угол = 20.0F + who.method_59922().method_43057() * 40.0F;
         float можно = who.method_59922().method_43056() ? угол : -угол;
         double даль = this.открыто(who, who.field_6283 + можно);
         if (даль >= (double)2.0F) {
            if (Math.abs(можно - this.держитВбок) >= 15.0F) {
               вбок = можно;
               break;
            }

            if (Float.isNaN(рядом)) {
               рядом = можно;
            }
         }

         if (даль > дальше) {
            дальше = даль;
            дальшеВбок = можно;
         }
      }

      if (Float.isNaN(вбок)) {
         вбок = Float.isNaN(рядом) ? дальшеВбок : рядом;
      }

      float r = who.method_59922().method_43057();
      float наклон = 5.0F + who.method_59922().method_43057() * 15.0F;
      this.держитВбок = вбок;
      this.держитНаклон = r < 0.3F ? -наклон : (r < 0.6F ? наклон : 0.0F);
      this.держитДо = who.field_6012 + this.between(who, 40, 100);
      this.досмотрел(who);
      this.пауза = 0;
      class_243 куда = who.method_33571().method_1019(class_243.method_1030(this.держитНаклон, this.опора(who)).method_1021((double)8.0F));
      this.туда(who, куда, this.between(who, 20, 35), "по сторонам", false);
   }

   private double открыто(BoryaEntity who, float поворот) {
      return Sights.открытоНа(who, class_243.method_1030(0.0F, поворот), (double)12.0F);
   }

   private boolean отСтены(BoryaEntity who) {
      if (this.открыто(who, who.field_6283) >= (double)2.0F) {
         return false;
      } else {
         double[] даль = new double[16];
         double дальше = (double)0.0F;

         for(int i = 1; i < 16; ++i) {
            даль[i] = this.открыто(who, who.field_6283 + (float)i * 360.0F / 16.0F);
            дальше = Math.max(дальше, даль[i]);
         }

         if (дальше < (double)2.0F) {
            return false;
         } else {
            int лучше = -1;

            for(int i = 1; i < 16; ++i) {
               if (даль[i] >= дальше - (double)0.5F && (лучше < 0 || Math.min(i, 16 - i) < Math.min(лучше, 16 - лучше))) {
                  лучше = i;
               }
            }

            float поворот = who.field_6283 + (float)лучше * 360.0F / 16.0F;
            class_243 куда = who.method_33571().method_1019(class_243.method_1030(0.0F, поворот).method_1021((double)8.0F));
            this.держитВбок = 0.0F;
            this.держитНаклон = 0.0F;
            this.отворачивается = true;
            this.отворачиваетсяС = who.field_6012;
            this.туда(who, куда, 60, "отворачивается от стены", false);
            McFriend.LOGGER.info("Боря: встал лицом к стене ({} бл) — поворачиваюсь на {}°, там открыто на {} бл", new Object[]{String.format(Locale.ROOT, "%.1f", this.открыто(who, who.field_6283)), Math.round(class_3532.method_15393((float)лучше * 360.0F / 16.0F)), String.format(Locale.ROOT, "%.0f", даль[лучше])});
            return true;
         }
      }
   }

   private boolean отвернулся(BoryaEntity who) {
      if (this.точка != null && who.field_6012 - this.отворачиваетсяС < 60) {
         return Gaze.вбокДо(who, this.точка) <= (double)10.0F && Math.abs(class_3532.method_15393(who.method_5791() - who.field_6283)) <= 10.0F;
      } else {
         return true;
      }
   }

   private float вбок(BoryaEntity who) {
      float размах = who.method_59922().method_43057() < 0.8F ? 20.0F : 55.0F;
      return (who.method_59922().method_43057() * 2.0F - 1.0F) * размах;
   }

   private int длина(BoryaEntity who, int от, int до) {
      double r = who.method_59922().method_43058();
      int сколько = от + (int)Math.round((double)(до - от) * r * r);
      return who.method_59922().method_43057() < 0.08F ? сколько * 2 : сколько;
   }

   private int когдаОглянуться(BoryaEntity who, boolean ночь) {
      int сколько = this.between(who, 400, 800);
      return ночь ? сколько / 2 : сколько;
   }

   private int наугад(BoryaEntity who, List<Double> веса) {
      double всего = (double)0.0F;

      for(double в : веса) {
         всего += в;
      }

      double r = who.method_59922().method_43058() * всего;

      for(int i = 0; i < веса.size(); ++i) {
         r -= (Double)веса.get(i);
         if (r < (double)0.0F) {
            return i;
         }
      }

      return веса.size() - 1;
   }

   private int between(BoryaEntity who, int least, int most) {
      return least + who.method_59922().method_43048(most - least + 1);
   }
}
