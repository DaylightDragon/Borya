package net.donila.friend.fabric.task;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.*;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_5803;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class Ягоды implements Task {
   static final int RANK = 11;
   static final int ЛОЗА_ДАЛЬ = 8;
   static final double ДОТЯНЕТСЯ = 2.6;
   static final int ДОЛЬШЕ = 800;
   static final int ПОТОМ_РАЗ_ИЗ = 3;
   static final int СТОЛБ_ДО = 6;
   static final long НЕ_ДОСТАТЬ_ТИКОВ = 1200L;
   private static final Map<class_2338, Long> НЕ_ДОСТАТЬ = new HashMap();
   private Шаг шаг;
   private class_2338 лоза;
   private class_1657 ты;
   private int с;
   private final Посылка посылка;
   private int trip;
   private boolean впервые;
   private boolean спросил;
   private boolean засвечусь;
   private boolean съел;
   private boolean кончил;
   private Pillar столб;
   private class_2338 низ;
   private int съедено;
   private boolean ест;
   private int наВерху;
   static final int НА_ВЕРХУ = 15;
   static final int ПОДНЯТЬ_ТИКОВ = 160;
   static final double ПОДНЯТЬ_ДАЛЬ = (double)6.0F;
   static final String ХОЧУ = "ягоды";
   private long сбилВ;
   private long поднимаетС;
   private boolean ягодаВнизу;
   private class_1799 вМешке;
   private class_1799 костюм;
   private boolean вРуке;
   private int ждал;
   private int пауза;
   private int жевал;
   private int жевать;
   private static final Map<BoryaEntity, long[]> РЯДОМ = new WeakHashMap();
   private int искалВ;
   private boolean нашёл;

   public Ягоды() {
      this.шаг = Шаг.ИДЁТ;
      this.посылка = new Посылка();
      this.trip = -1;
      this.сбилВ = -1L;
      this.поднимаетС = -1L;
      this.вМешке = class_1799.field_8037;
      this.костюм = class_1799.field_8037;
      this.искалВ = -1073741824;
   }

   public String name() {
      return "рвёт ягоды";
   }

   public String doing() {
      String var10000;
      switch (this.шаг.ordinal()) {
         case 0 -> var10000 = "идёт к ягодам";
         case 1 -> var10000 = "строит столб к ягодам";
         case 2 -> var10000 = this.съел ? "съел ягоду" : "рвёт";
         case 3 -> var10000 = "поднимает ягоду";
         case 4 -> var10000 = "жуёт ягоду";
         case 5 -> var10000 = "разбирает столб";
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   public int rank() {
      return 11;
   }

   static boolean впервые(BoryaEntity who) {
      return who.met().встреч(Lines.ШАХТА_ЯГОДЫ_ЧТО) == 0;
   }

   static boolean голоден(BoryaEntity who) {
      double сыт = Поесть.сытость(who);
      return сыт < (double)5.0F && Поесть.выбрать(who, сыт).method_7960();
   }

   static boolean голодКЯгодам(BoryaEntity who, class_3218 мир) {
      if (голоден(who) && Теснота.подЗемлёй(мир, who.method_24515())) {
         long[] было = (long[])РЯДОМ.get(who);
         if (было != null && (long)who.field_6012 - было[0] < 10L && (long)who.field_6012 >= было[0]) {
            return было[1] != 0L;
         } else {
            boolean есть = лоза(мир, who) != null;
            РЯДОМ.put(who, new long[]{(long)who.field_6012, есть ? 1L : 0L});
            return есть;
         }
      } else {
         return false;
      }
   }

   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         class_1937 var3 = who.method_37908();
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            if (Теснота.подЗемлёй(мир, who.method_24515()) && ПодЗемлёй.свободен(who)) {
               if (Lines.ШАХТА_ПЫШНАЯ.equals(ПодЗемлёй.пещера(мир, who.method_24515())) && who.met().встреч(Lines.ШАХТА_ПЫШНАЯ) == 0) {
                  return false;
               }

               class_1657 ты = ПодЗемлёй.ты(who);
               boolean попробовать = впервые(who) && ты != null && (double)who.method_5739(ты) <= (double)8.0F;
               if (!попробовать && !голоден(who)) {
                  return false;
               }

               if (who.field_6012 - this.искалВ >= 10 || who.field_6012 < this.искалВ) {
                  this.искалВ = who.field_6012;
                  this.нашёл = лоза(мир, who) != null;
               }

               return this.нашёл;
            }
         }

         return false;
      }
   }

   static class_2338 лоза(class_3218 мир, BoryaEntity who) {
      long сейчас = мир.method_8510();
      НЕ_ДОСТАТЬ.values().removeIf((до) -> до <= сейчас);
      class_2338 я = who.method_24515();
      class_243 глаза = who.method_33571();
      class_2338 лучшая = null;
      double ближе = Double.MAX_VALUE;

      for(class_2338 к : class_2338.method_10097(я.method_10069(-8, -2, -8), я.method_10069(8, 9, 8))) {
         class_2680 что = мир.method_8320(к);
         if (что.method_26204() instanceof class_5803 && class_5803.method_33618(что) && !НЕ_ДОСТАТЬ.containsKey(к)) {
            class_243 ягода = class_243.method_24953(к);
            double даль = ягода.method_1025(глаза);
            if (!(даль >= ближе) && мир.method_17742(new class_3959(глаза, ягода, class_3960.field_17558, class_242.field_1348, who)).method_17783() == class_240.field_1333) {
               ближе = даль;
               лучшая = к.method_10062();
            }
         }
      }

      return лучшая;
   }

   public void begin(BoryaEntity who) {
      class_1937 var3 = who.method_37908();
      class_2338 var10001;
      if (var3 instanceof class_3218 мир) {
         var10001 = лоза(мир, who);
      } else {
         var10001 = null;
      }

      this.лоза = var10001;
      this.ты = ПодЗемлёй.ты(who);
      this.с = who.field_6012;
      this.впервые = впервые(who);
      this.ест = голоден(who);
      this.съедено = 0;
      this.кончил = this.лоза == null;
      this.кЛозе();
      if (this.кончил) {
         this.нашёл = false;
         this.искалВ = who.field_6012;
      }

      if (!this.кончил) {
         who.строить(true);
         who.копатьЗаБлоками(true);
         McFriend.LOGGER.info("Боря: под землёй {} — рву светящиеся ягоды, {}", this.впервые ? "впервые вижу" : "голоден", this.лоза.method_23854());
      }

   }

   private void кЛозе() {
      this.шаг = Шаг.ИДЁТ;
      this.посылка.сброс();
      this.trip = -1;
      this.спросил = false;
      this.засвечусь = false;
      this.съел = false;
      this.низ = null;
      this.наВерху = 0;
      this.сбилВ = -1L;
      this.поднимаетС = -1L;
      this.ягодаВнизу = false;
   }

   public void tick(BoryaEntity who) {
      if (!this.кончил) {
         class_1937 var3 = who.method_37908();
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            if (who.field_6012 - this.с > 800 && this.шаг != Шаг.РАЗБИРАЕТ) {
               this.ест = false;
               if (this.столб != null) {
                  this.шаг = Шаг.РАЗБИРАЕТ;
               } else {
                  this.кончил = true;
               }

               return;
            }

            if (this.шаг == Шаг.РАЗБИРАЕТ) {
               if (this.столб == null || this.столб.разобрать(who, мир)) {
                  this.столб = null;
                  if (this.ягодаВнизу) {
                     this.ягодаВнизу = false;
                     this.шаг = Шаг.ПОДБИРАЕТ;
                     this.поднимаетС = мир.method_8510();
                     return;
                  }

                  this.дальше(who, мир);
               }

               return;
            }

            if (this.съел) {
               if (!who.bubble().моя(this)) {
                  this.слезтьИли(who, мир);
               }

               return;
            }

            if (this.шаг == Шаг.ПОДБИРАЕТ) {
               this.подбирать(who, мир);
               return;
            }

            if (this.шаг == Шаг.ЖУЁТ) {
               this.жевать(who, мир);
               return;
            }

            if (this.впервые && this.ты != null && (double)who.method_5739(this.ты) > (double)8.0F && !who.bubble().моя(this)) {
               McFriend.LOGGER.info("Боря: ягоды впервые — ты в {} бл, бросаю, иду к тебе", String.format(Locale.ROOT, "%.0f", who.method_5739(this.ты)));
               this.бросить(who, мир);
               return;
            }

            class_2680 что = мир.method_8320(this.лоза);
            if (что.method_26204() instanceof class_5803 && class_5803.method_33618(что)) {
               class_243 ягода = class_243.method_24953(this.лоза);
               Gaze.глазами(who, ягода);
               if (!(who.method_33571().method_1022(ягода) <= 2.6) || this.шаг == Шаг.СТРОИТ && !who.method_24828()) {
                  if (this.шаг == Шаг.СТРОИТ) {
                     if (this.столб.готов()) {
                        this.столб.держать(who);
                        if (++this.наВерху > 15) {
                           this.недостать(who, мир, "достроил столб, а не дотянуться");
                        }
                     } else if (!this.столб.строить(who, мир)) {
                        this.недостать(who, мир, "столб не строится");
                     }

                     return;
                  }

                  if (!this.посылка.пора(who, ягода, (double)1.5F)) {
                     return;
                  }

                  this.посылка.отметить(who);
                  class_2338 к = this.низ == null ? this.гдеВстать(мир, who) : null;
                  if (к != null && who.sendTo(к)) {
                     this.trip = who.trip();
                     this.посылка.послал(who, ягода);
                     return;
                  }

                  if (this.низ == null) {
                     this.низ = this.подЛозой(мир, who);
                     if (this.низ == null) {
                        this.недостать(who, мир, "под лозой встать негде");
                        return;
                     }
                  }

                  if (who.method_24515().equals(this.низ) && who.method_24828()) {
                     int высота = class_3532.method_15384((double)this.лоза.method_10264() + (double)0.5F - 2.3000000000000003 - (double)((float)this.низ.method_10264() + who.method_5751()));
                     this.столб = высота > 6 ? null : Pillar.вверх(who, мир, Math.max(1, высота));
                     if (this.столб == null) {
                        this.недостать(who, мир, высота > 6 ? "высоко, столб в " + высота : "столб не поставить");
                        return;
                     }

                     who.stop();
                     this.шаг = Шаг.СТРОИТ;
                     McFriend.LOGGER.info("Боря: ягоды высоко — строю столб в {} под лозой, {}", высота, this.низ.method_23854());
                     return;
                  }

                  if (!who.sendTo(this.низ)) {
                     this.недостать(who, мир, "под лозу не дойти");
                     return;
                  }

                  this.trip = who.trip();
                  this.посылка.послал(who, ягода);
                  return;
               }

               this.рвать(who, мир, что);
               return;
            }

            this.слезтьИли(who, мир);
            return;
         }
      }

   }

   private void рвать(BoryaEntity who, class_3218 мир, class_2680 что) {
      if (this.шаг == Шаг.СТРОИТ && this.столб != null) {
         this.столб.держать(who);
      } else {
         who.stop();
      }

      if (!this.спросил) {
         this.спросил = true;
         if (впервые(who)) {
            this.засвечусь = who.method_59922().method_43048(6) == 0;
            Set<String> метки = this.засвечусь ? Set.of("засвечусь") : Set.of();
            if (Remark.сказать(who, Lines.ШАХТА_ЯГОДЫ_ЧТО, this, метки, метки)) {
               return;
            }

            this.засвечусь = false;
         }
      }

      if (!who.bubble().моя(this)) {
         this.сбить(мир, who, что);
      }
   }

   private void слезтьИли(BoryaEntity who, class_3218 мир) {
      if (this.столб != null) {
         this.шаг = Шаг.РАЗБИРАЕТ;
      } else {
         this.дальше(who, мир);
      }
   }

   private void дальше(BoryaEntity who, class_3218 мир) {
      double сыт = Поесть.сытость(who);
      boolean ещё = this.ест && сыт < (double)7.0F && Поесть.выбрать(who, сыт).method_7960() && who.field_6012 - this.с < 800;
      class_2338 следующая = ещё ? лоза(мир, who) : null;
      if (следующая == null) {
         this.кончил = true;
      } else {
         this.лоза = следующая;
         this.впервые = false;
         this.кЛозе();
      }
   }

   private void бросить(BoryaEntity who, class_3218 мир) {
      this.впервые = false;
      this.ест = false;
      if (this.столб != null) {
         this.шаг = Шаг.РАЗБИРАЕТ;
      } else {
         this.кончил = true;
      }
   }

   private void недостать(BoryaEntity who, class_3218 мир, String почему) {
      НЕ_ДОСТАТЬ.put(this.лоза, мир.method_8510() + 1200L);
      McFriend.LOGGER.info("Боря: до ягод в {} не достать — {}", this.лоза.method_23854(), почему);
      if (this.столб != null && !this.столб.блоки.isEmpty()) {
         this.шаг = Шаг.РАЗБИРАЕТ;
      } else {
         this.столб = null;
         this.дальше(who, мир);
      }
   }

   private class_2338 гдеВстать(class_3218 мир, BoryaEntity who) {
      class_2338 лучшая = null;

      for(class_2338 к : class_2338.method_10097(this.лоза.method_10069(-2, -4, -2), this.лоза.method_10069(2, 0, 2))) {
         if (Terrain.standable(мир, к, (double)who.method_17682()) && !(class_243.method_24955(к).method_1031((double)0.0F, (double)who.method_5751(), (double)0.0F).method_1022(class_243.method_24953(this.лоза)) > 2.4) && (лучшая == null || к.method_10262(who.method_24515()) < лучшая.method_10262(who.method_24515()))) {
            лучшая = к.method_10062();
         }
      }

      return лучшая;
   }

   private class_2338 подЛозой(class_3218 мир, BoryaEntity who) {
      for(int dy = 1; dy <= 12; ++dy) {
         class_2338 к = this.лоза.method_10087(dy);
         if (Terrain.standable(мир, к, (double)who.method_17682())) {
            return к.method_10062();
         }

         if (!мир.method_8320(к).method_26220(мир, к).method_1110()) {
            return null;
         }
      }

      return null;
   }

   private void сбить(class_3218 мир, BoryaEntity who, class_2680 что) {
      who.method_6104(class_1268.field_5808);
      class_5803.method_33619(who, что, мир, this.лоза);
      this.сбилВ = мир.method_8510();
      this.поднимаетС = this.сбилВ;
      this.ягодаВнизу = false;
      this.шаг = Шаг.ПОДБИРАЕТ;
      class_243 откуда = class_243.method_24953(this.лоза);
      who.хочу("ягоды", (лежит) -> лежит.method_6983().method_31574(class_1802.field_28659) && лежит.method_19538().method_1022(откуда) <= (double)6.0F, this.сбилВ + 800L);
      McFriend.LOGGER.info("Боря: сбил светящуюся ягоду с лозы {} — подниму и съем", this.лоза.method_23854());
   }

   private class_1542 упавшая(class_3218 мир, BoryaEntity who) {
      class_243 откуда = class_243.method_24953(this.лоза);
      class_1542 лучшая = null;

      for(class_1542 лежит : мир.method_8390(class_1542.class, (new class_238(this.лоза)).method_1014((double)6.0F), (л) -> л.method_5805() && л.method_6983().method_31574(class_1802.field_28659) && л.method_19538().method_1022(откуда) <= (double)6.0F)) {
         if (лучшая == null || лежит.method_5858(who) < лучшая.method_5858(who)) {
            лучшая = лежит;
         }
      }

      return лучшая;
   }

   private void подбирать(BoryaEntity who, class_3218 мир) {
      if (this.столб != null) {
         this.столб.держать(who);
      }

      BoryaEntity.Подобрал п = who.подобрал();
      if (п != null && п.что().method_31574(class_1802.field_28659) && п.когда() >= this.сбилВ) {
         who.неХочу("ягоды");
         this.начатьЖевать(who, мир);
      } else {
         class_1542 лежит = this.упавшая(мир, who);
         long ждёт = мир.method_8510() - this.поднимаетС;
         if ((лежит != null || ждёт <= 20L) && ждёт <= 160L) {
            if (лежит != null) {
               Gaze.глазами(who, (class_1297)лежит);
               if (лежит.method_24828()) {
                  if (this.столб != null) {
                     if (лежит.method_23318() < who.method_23318() - 0.6) {
                        McFriend.LOGGER.info("Боря: ягода упала мимо столба — слезаю за ней");
                        this.ягодаВнизу = true;
                        this.шаг = Шаг.РАЗБИРАЕТ;
                     }

                  } else {
                     if ((double)who.method_5739(лежит) > 1.2 && this.посылка.пора(who, лежит.method_19538(), (double)1.5F)) {
                        this.посылка.отметить(who);
                        if (who.sendTo(лежит.method_24515())) {
                           this.trip = who.trip();
                           this.посылка.послал(who, лежит.method_19538());
                        }
                     }

                  }
               }
            }
         } else {
            who.неХочу("ягоды");
            McFriend.LOGGER.info("Боря: сбитую ягоду не поднял — {}", лежит == null ? "её нет" : "не достать, в " + лежит.method_24515().method_23854());
            this.слезтьИли(who, мир);
         }
      }
   }

   private void начатьЖевать(BoryaEntity who, class_3218 мир) {
      this.вМешке = class_1799.field_8037;
      class_1263 мешок = who.bag();

      for(int i = 0; i < мешок.method_5439(); ++i) {
         if (мешок.method_5438(i).method_31574(class_1802.field_28659)) {
            this.вМешке = мешок.method_5438(i);
            break;
         }
      }

      if (this.вМешке.method_7960()) {
         McFriend.LOGGER.info("Боря: поднятой ягоды в мешке нет — без неё");
         this.слезтьИли(who, мир);
      } else {
         if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
         }

         this.шаг = Шаг.ЖУЁТ;
         this.вРуке = false;
         this.костюм = class_1799.field_8037;
         class_1799 держал = who.method_6047();
         class_1799 неВлезло = держал.method_7960() ? class_1799.field_8037 : who.stow(держал);
         if (неВлезло.method_7960()) {
            this.костюм = this.вМешке.method_46651(1);
            who.method_6122(class_1268.field_5808, this.костюм);
            who.method_5946(class_1304.field_6173, 0.0F);
            this.вРуке = true;
         } else {
            who.method_6122(class_1268.field_5808, неВлезло);
         }

         this.пауза = Settings.get().eatPause();
         this.ждал = 0;
         this.жевал = 0;
         this.жевать = Math.max(1, Food.chewTicks(this.вМешке) - 1);
         McFriend.LOGGER.info("Боря: поднял светящуюся ягоду — жую");
      }
   }

   private void жевать(BoryaEntity who, class_3218 мир) {
      if (this.столб != null) {
         this.столб.держать(who);
      }

      if (this.ждал < this.пауза) {
         ++this.ждал;
         if (this.ждал == this.пауза && this.вРуке) {
            who.method_6019(class_1268.field_5808);
         }

      } else if (++this.жевал >= this.жевать) {
         if (this.вРуке && !who.method_6115()) {
            this.снятьКостюм(who);
            this.съел = true;
            this.шаг = Шаг.РВЁТ;
         } else {
            if (this.вРуке) {
               who.method_6021();
            }

            double даёт = Food.eat(who.bag(), this.вМешке);
            Meter сытость = who.meters().get("сытость");
            if (сытость != null) {
               сытость.add(даёт);
            }

            who.усталость().поел(who);
            мир.method_43128((class_1657)null, who.method_23317(), who.method_23318(), who.method_23321(), class_3417.field_19149, class_3419.field_15254, 0.4F, 1.0F);
            this.снятьКостюм(who);
            this.съел = true;
            ++this.съедено;
            this.шаг = Шаг.РВЁТ;
            McFriend.LOGGER.info("Боря: съел светящуюся ягоду — сытости прибыло {}, стало {}", String.format(Locale.ROOT, "%.1f", даёт), String.format(Locale.ROOT, "%.1f", Поесть.сытость(who)));
            boolean послеВопроса = who.met().встреч(Lines.ШАХТА_ЯГОДЫ_СЪЕЛ) == 0 || this.засвечусь;
            if (послеВопроса || who.method_59922().method_43048(3) == 0) {
               Set<String> метки = this.засвечусь ? Set.of("засвечусь") : Set.of();
               Remark.сказать(who, Lines.ШАХТА_ЯГОДЫ_СЪЕЛ, this, метки, метки);
            }

         }
      }
   }

   public boolean done(BoryaEntity who) {
      return this.кончил || who.field_6012 - this.с > 800 && this.столб == null;
   }

   private void снятьКостюм(BoryaEntity who) {
      this.вМешке = class_1799.field_8037;
      if (this.вРуке) {
         this.вРуке = false;
         if (who.method_6115()) {
            who.method_6021();
         }

         if (who.method_6047() == this.костюм) {
            who.method_6122(class_1268.field_5808, class_1799.field_8037);
            who.method_5946(class_1304.field_6173, 2.0F);
         } else {
            class_1263 мешок = who.bag();

            for(int i = 0; i < мешок.method_5439(); ++i) {
               if (мешок.method_5438(i) == this.костюм) {
                  мешок.method_5447(i, class_1799.field_8037);
                  break;
               }
            }
         }

         this.костюм = class_1799.field_8037;
      }
   }

   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      who.неХочу("ягоды");
      this.снятьКостюм(who);
      who.строить(false);
      who.копатьЗаБлоками(false);
      if (this.лоза != null) {
         Gaze.отпустить(who, class_243.method_24953(this.лоза));
      }

      this.лоза = null;
      this.ты = null;
      this.trip = -1;
      this.столб = null;
      this.низ = null;
   }

   private static enum Шаг {
      ИДЁТ,
      СТРОИТ,
      РВЁТ,
      ПОДБИРАЕТ,
      ЖУЁТ,
      РАЗБИРАЕТ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{ИДЁТ, СТРОИТ, РВЁТ, ПОДБИРАЕТ, ЖУЁТ, РАЗБИРАЕТ};
      }
   }
}
