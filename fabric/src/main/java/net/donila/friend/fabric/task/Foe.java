package net.donila.friend.fabric.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Откуда;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Aim;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Terrain;
import net.donila.friend.perception.Ears;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.*;
import net.minecraft.class_1267;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1301;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1548;
import net.minecraft.class_1564;
import net.minecraft.class_1569;
import net.minecraft.class_1642;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2389;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2756;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_4050;
import net.minecraft.class_5712;
import net.minecraft.class_5819;
import net.minecraft.class_8103;
import net.minecraft.class_8923;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class Foe implements Task {
   static final int RANK = 55;
   static final double ОПАСНО_БЛИЖЕ = (double)16.0F;
   static final double ПЯТИТСЯ = (double)20.0F;
   static final double ПЯТИТСЯ_ДО = (double)22.0F;
   static final double БЕЖАТЬ = (double)10.0F;
   static final double К_ТЕБЕ = (double)32.0F;
   static final double ДОМ = (double)100.0F;
   static final double ДОМ_САМ = (double)30.0F;
   public static double домСамПроводы = (double)30.0F;
   public static double домСам = (double)100.0F;
   static final int ТЫ_БЕЖИШЬ = 20;
   static final double ТЫ_БЕЖИШЬ_ШАГ = 2.4;
   static final int НА_СТОН = 25;
   static final int ДОМА_ГЛЯДИТ = 50;
   static final double СТОН_УГОЛ = (double)70.0F;
   static final int ДОМА_ДАЛЬ = 12;
   static final double КРИЧИТ_БЛИЖЕ = (double)7.0F;
   static final int ТУТ_ЖДЁТ = 40;
   static final int ТУТ_НЕДАВНО = 100;
   static final double ОТКОПАЛ_БЛИЖЕ = (double)8.0F;
   static final int ВЫШЕЛ_ИДЁТ = 100;
   static final int УЗНАЛ_ЗЛЫХ = 10;
   static final double УШЁЛ_ОТ_НОРЫ = (double)10.0F;
   static final double РЯДОМ_С_ТОБОЙ = (double)8.0F;
   static final int ГЛЯДИТ = 30;
   static final int УДИВИЛСЯ = 12;
   static final int ОГЛЯДЫВАЕТСЯ = 30;
   static final int ДОСМОТРЕТЬ = 6;
   static final double БЕЖАТЬ_СРАЗУ = (double)8.0F;
   static final double ВПЛОТНУЮ = (double)3.0F;
   static final int ПЯТИТЬСЯ_ТИКОВ = 200;
   static final int ТИШИНА = 200;
   static final double ЗА_СПИНОЙ = (double)2.0F;
   static final int ЗА_СПИНОЙ_ВЫСОТА = 1;
   static final double ДОШЁЛ = 1.6;
   static final double ОТСТАЛ = (double)3.0F;
   static final int СПОКОЙНО = 40;
   static final int СПОКОЙНО_УБИТ = 20;
   static final int ЗА_СПИНОЙ_ГОВОРИТ = 100;
   static final int ПРОЧЬ = 14;
   static final double[] ПРОЧЬ_ВЕЕР = new double[]{(double)0.0F, (double)0.5F, (double)-0.5F, (double)1.0F, (double)-1.0F, (double)1.5F, (double)-1.5F, (double)2.0F, (double)-2.0F};
   static final int ПРОЧЬ_ВЫСОТА = 8;
   static final int ПРОЧЬ_ДУМАЕТ = 10;
   static final int ПРОЧЬ_ДУМАЕТ_ДО = 80;
   static final double СТОЛБ_ОТРЫВ = (double)8.0F;
   static final int ДОМ_НЕ_ДОВЕРЯЕТ = 1200;
   static final int ДОМОЙ_ТИКОВ = 600;
   static final int ДВЕРЬ_ТИКОВ = 200;
   static final double У_ДВЕРИ = 1.6;
   static final double У_ДВЕРИ_ПОЧТИ = 2.2;
   static final int ЗАЛИВКА = 10;
   static final int ДВЕРЕЙ = 4;
   static final double ТЫ_У_ДВЕРИ = (double)2.0F;
   static final double КОМНАТ_ДАЛЬ = (double)16.0F;
   static final int КОМНАТ = 6;
   static final double НЕ_МИМО = (double)2.0F;
   static final double НАСТИГ = (double)2.0F;
   static final double КРИПЕР_БЛИЖЕ = (double)8.0F;
   private static final Set<Шаг> СЛЫШИТ_НА_БЕГУ;
   static final double ОТ_КРИПЕРА = (double)8.0F;
   static final int ОТ_КРИПЕРА_ТИКОВ = 120;
   static final double ЩИТ_ОТ_КРИПЕРА = (double)6.0F;
   static final int УКРЫТИЕ_ИЩЕТ = 10;
   static final double ПОДОШЁЛ = (double)4.0F;
   static final double УШЁЛ = (double)24.0F;
   static final int ТИХО_ВЫЙТИ = 100;
   static final int СЛАТЬ_НЕ_ЧАЩЕ = 20;
   static final int НЕ_ПРОЙТИ = 3;
   static final int К_ТЕБЕ_НЕЛЬЗЯ = 600;
   static final int БИЛИ_У_ТЕБЯ = 40;
   static final double У_ТЕБЯ = (double)4.0F;
   private Шаг шаг;
   private static final Set<Шаг> ПРЯЧЕТСЯ;
   private class_1308 моб;
   private int тиков;
   private int trip;
   private class_2338 куда;
   private Burrow нора;
   private boolean нораПодЗемлёй;
   private boolean лёжа;
   private boolean сказал;
   private int доехал;
   private String откудаШаг;
   private class_2338 через;
   private boolean безОбхода;
   private long оглянулсяВ;
   private long оглянутьсяВ;
   private class_1308 глядит;
   private class_1657 заКем;
   private Set<class_2338> дом;
   private boolean закрыватьДвери;
   private ArrayDeque<class_2338[]> комнаты;
   private Поиск комнатаПоиск;
   private class_2338 дверь;
   private class_2338 уДвери;
   private boolean закрывает;
   private final Set<class_2338> неВышло;
   private long заливкаВ;
   private boolean дырявый;
   private class_2338 ждётУ;
   private long спокойноС;
   private long прочьВ;
   private int прочьСдвиг;
   private long домНеДоверяетДо;
   private class_2338[] кКомнате;
   private Set<class_2338> ударенДома;
   private int кКомнатеТиков;
   private long ударенДомаВ;
   private long кТебеНельзяДо;
   private long послалВ;
   private int неДошёл;
   private boolean загнан;
   private long нораСноваВ;
   private boolean пятитсяЗаТобой;
   private int толкнул;
   private long толкнутьВ;
   private long стонБыл;
   private List<class_2338> проёмы;
   private class_243 домаКуда;
   private long домаДо;
   private class_243 тыБыл;
   private long тыБылВ;
   private long тыБежишьС;
   private boolean самДомой;
   private boolean комнатаВыбрана;
   private boolean кНореШёл;
   private boolean кНореПодошёл;
   private boolean крикнулТут;
   private boolean крикнулОнТут;
   private long ближеС;
   private long кричалТутВ;
   private boolean приТебе;
   private boolean сказатьЗарылся;
   private boolean зарылсяСказал;
   private long шлоВ;
   private Pillar столб;
   private Bunker коробка;
   static final double КОРОБКА_НЕ_БЛИЖЕ = (double)1.5F;
   static final double У_КОРОБКИ = (double)16.0F;
   private boolean сказатьЗаметил;
   static final int СКАЗАТЬ_НЕ_ПОЗЖЕ = 15;
   static final int ОГЛЯНУТЬСЯ_КАЖДЫЕ = 50;
   static final int ОГЛЯНУТЬСЯ_НА = 10;
   static final double ОБХОД = (double)2.0F;
   static final double ОБХОД_СБОКУ = (double)3.0F;
   static final double ДОБЕЖАЛ = (double)6.0F;
   static final double ПРИЖАЛ = (double)1.0F;
   static final double МЕСТО_ОТЪЕХАЛО = (double)1.0F;
   static final double МЕСТО_ДОШЁЛ = (double)0.5F;
   static final double СТРЕЛА_ДО_ТЕБЯ = (double)8.0F;
   private static final class_2338[] ИЩЕТ;
   private Поиск поиск;
   static final double У_СТОЛБА = (double)4.0F;
   private float сторонаВНоре;
   private int сторонаВНореДо;
   private int вНореБыл;
   static final int НОРА_СНОВА = 100;
   static final double ЗЛОЙ_НА_ПОДХОДЕ = (double)8.0F;
   static final double ЗАГНАЛ_БЛИЖЕ = (double)4.0F;
   static final double ВЫЗЫВАТЕЛЬ_ДОСТАЁТ = (double)22.0F;
   static final double ВЫЗЫВАТЕЛЬ_ДАЛЬ = (double)26.0F;
   static final double ВЫЗЫВАТЕЛЬ_НЕ_ДАЛЬШЕ = (double)42.0F;
   static final double ВЫЗЫВАТЕЛЬ_ЗАБЫТЬ = (double)48.0F;
   private double отВызывателяДаль;
   private int отВызывателяУдар;
   static final double СБОКУ = (double)2.0F;
   static final double СТОИШЬ_РЯДОМ = (double)3.0F;
   static final double ТЫ_ИДЁШЬ = 0.04;
   private class_243 провожуБыл;
   private long провожуБылВ;
   private class_243 провожуШёл;
   static final double НЕ_ТУДА = (double)16.0F;
   static final double ПРОВОДЫ_БЕГОМ = (double)6.0F;
   private double доДомаВНачале;
   private boolean неТудаСказал;
   private HomeMemory.Дом домПроводов;
   private long проводыС;
   private boolean проситьСнова;
   private boolean сразуИдём;
   static final int ПО_ДОРОГЕ_НЕ_РАНЬШЕ = 600;
   private static final double У_ДОМА = (double)24.0F;
   static final int ДРАЛСЯ = 100;

   public Foe() {
      this.шаг = Шаг.НЕТ;
      this.trip = -1;
      this.доехал = -1;
      this.оглянулсяВ = -1L;
      this.дом = Set.of();
      this.неВышло = new HashSet();
      this.спокойноС = -1L;
      this.домНеДоверяетДо = Long.MIN_VALUE;
      this.кТебеНельзяДо = Long.MIN_VALUE;
      this.послалВ = -4611686018427387904L;
      this.нораСноваВ = -4611686018427387904L;
      this.толкнутьВ = -4611686018427387904L;
      this.стонБыл = Long.MIN_VALUE;
      this.тыБежишьС = -1L;
      this.ближеС = -1L;
      this.кричалТутВ = -4611686018427387904L;
      this.шлоВ = -4611686018427387904L;
      this.вНореБыл = -1000;
      this.отВызывателяДаль = (double)26.0F;
      this.доДомаВНачале = (double)-1.0F;
   }

   public boolean провожают() {
      return this.шаг == Шаг.ПРОВОЖАЮТ;
   }

   public static boolean лежит(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.лёжа) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public static boolean сидитДома(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.ДОМА) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public static class_1657 прячетсяЗа(BoryaEntity who) {
      Task var2 = who.tasks().current();
      class_1657 var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.ЗА_СПИНОЙ) {
            var10000 = дело.заКем;
            return var10000;
         }
      }

      var10000 = null;
      return var10000;
   }

   public static boolean бежитКТебе(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.К_ТЕБЕ) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   static boolean заСпиной(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.ЗА_СПИНОЙ) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public String name() {
      return "враг атакует";
   }

   public int rank() {
      return 55;
   }

   public String doing() {
      return this.шаг.label;
   }

   public boolean claims(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 && who.method_5805() && !who.погиб() && !who.method_6113()) {
         if (!who.нораОткрыть().isEmpty() && !who.обморокСохранён()) {
            return true;
         } else if (who.проводить() != BoryaEntity.Проводить.НЕТ) {
            return true;
         } else if (this.столб != null && this.столб.наСтолбе(who)) {
            return true;
         } else if (this.коробка != null && this.коробка.наМесте(who)) {
            return true;
         } else {
            Enemies враги = who.враги();
            if (who.вПутиДомой()) {
               return враги.шипит(who, (double)8.0F) != null || вызыватель(who) != null || who.ранен() && враги.ближний(who, (double)16.0F) != null;
            } else if (враги.шипит(who, (double)8.0F) == null && вызыватель(who) == null && бежатьОт(who) == null && (!who.ранен() || враги.ближний(who, (double)16.0F) == null)) {
               if (Follow.наХоду(who)) {
                  return false;
               } else {
                  return враги.новый(who) != null || враги.услышан(who) != null && !ПодЗемлёй.слушаетСам(who) && !СамВШахту.слушаетСам(who) || пятиться(who) != null;
               }
            } else {
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private static class_1308 бежатьОт(BoryaEntity who) {
      Enemies враги = who.враги();
      class_1308 стрелок = враги.стрелок(who);
      if (стрелок != null && !ЗлойВШахте.заСтеной(who, стрелок)) {
         return стрелок;
      } else {
         class_1308 нацелился = враги.нацелился(who);
         return нацелился != null && ((double)нацелился.method_5739(who) <= (double)10.0F || who.field_6235 > 0 || рядомСТобой(who)) && !Fight.возьмётся(who, нацелился) && !ЗлойВШахте.заСтеной(who, нацелился) ? нацелился : null;
      }
   }

   public static boolean рядомОпасно(BoryaEntity who) {
      Enemies враги = who.враги();
      return who.tasks().current() instanceof Foe || враги.нацелился(who) != null || враги.ближний(who, (double)16.0F) != null;
   }

   public static Set<String> тонОтказа(BoryaEntity who) {
      Enemies враги = who.враги();
      class_1308 м = враги.нацелился(who);
      return Set.of(Уверенность.тонДоДраки(who, м != null ? м : враги.ближний(who, (double)16.0F)));
   }

   public void begin(BoryaEntity who) {
      this.сброс();
      if (who.method_37908().method_8510() - this.шлоВ > 200L) {
         this.зарылсяСказал = false;
      }

      if (this.коробка != null) {
         if (this.коробка.наМесте(who)) {
            this.моб = who.враги().нацелился(who);
            this.сказатьЗарылся = true;
            this.наШаг(Шаг.КОРОБКА);
            return;
         }

         McFriend.LOGGER.info("Боря: сбили с места — коробку бросаю");
         this.коробка = null;
      }

      if (!who.нораОткрыть().isEmpty()) {
         McFriend.LOGGER.info("Боря: перезашли — сижу в норе дальше");
         this.лечь(who);
         this.наШаг(who.нораСтоя() ? Шаг.В_КОРОБКЕ : Шаг.В_НОРЕ);
      } else {
         if (this.столб != null) {
            if (this.столб.наСтолбе(who)) {
               this.моб = who.враги().нацелился(who);
               this.наШаг(this.столб.готов() ? Шаг.НА_СТОЛБЕ : Шаг.СТОЛБ);
               return;
            }

            McFriend.LOGGER.info("Боря: сбили со столба — бросаю его");
            this.столб = null;
         }

         if (this.ударенДома == null || !this.послеУдараДома(who)) {
            if (who.проводить() == BoryaEntity.Проводить.ПРОСИТ) {
               this.наШаг(Шаг.ПРОСИТ);
               if (this.проситьСнова) {
                  this.проситьСнова = false;
                  McFriend.LOGGER.info("Боря: опасность кончилась — прошу снова");
                  Remark.сказать(who, who.дом().дом() != null ? Lines.БОЙ_ПРОВОДИ_СНОВА : Lines.БОЙ_С_ТОБОЙ_СНОВА, this);
               }

            } else if (who.проводить() == BoryaEntity.Проводить.ПРОВОЖАЮТ) {
               this.провожают(who);
            } else {
               Enemies враги = who.враги();
               class_1308 крипер = враги.шипит(who, (double)8.0F);
               if (крипер != null) {
                  this.отКрипера(who, крипер);
               } else {
                  class_1308 вызыватель = вызыватель(who);
                  if (вызыватель != null) {
                     враги.заметил(вызыватель);
                     this.отВызывателя(who, вызыватель);
                  } else {
                     class_1308 нацелился = бежатьОт(who);
                     if (нацелился != null) {
                        if (!враги.замечен(нацелился) && !сразу(who, нацелился)) {
                           if (враги.видит(нацелился)) {
                              this.заметить(who, нацелился);
                           } else {
                              this.оглянуться(who, нацелился);
                           }

                        } else {
                           враги.заметил(нацелился);
                           this.бежать(who, нацелился, (class_2960)null);
                        }
                     } else {
                        class_1308 рядом = who.ранен() ? враги.ближний(who, (double)16.0F) : null;
                        if (рядом != null) {
                           враги.заметил(рядом);
                           this.бежать(who, рядом, Lines.БОЙ_РАНЕН);
                        } else {
                           class_1308 новый = враги.новый(who);
                           if (новый != null) {
                              this.заметить(who, новый);
                           } else {
                              class_1308 услышан = враги.услышан(who);
                              if (услышан != null) {
                                 this.оглянуться(who, услышан);
                              } else {
                                 class_1308 от = пятиться(who);
                                 if (от != null) {
                                    this.пятиться(who, от);
                                 }

                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void tick(BoryaEntity who) {
      if (this.шаг != Шаг.НЕТ) {
         class_1937 var3 = who.method_37908();
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            this.шлоВ = мир.method_8510();
            if (this.грохнуло(who, мир)) {
               return;
            }

            ++this.тиков;
            if (ПРЯЧЕТСЯ.contains(this.шаг)) {
               who.eyes().бой(16);
            }

            if (this.щитОтКрипера(who)) {
               return;
            }

            if (СЛЫШИТ_НА_БЕГУ.contains(this.шаг)) {
               class_1308 крипер = who.враги().шипит(who, (double)8.0F);
               if (крипер != null) {
                  who.крадётся(false);
                  this.отКрипера(who, крипер);
                  return;
               }
            }

            who.бежитОтЗлого(this.бежит(who));
            this.оглядыватьсяНаБегу(who);
            who.закрыватьЗаСобой(this.шаг == Шаг.ДОМОЙ || this.шаг == Шаг.В_КОМНАТУ);
            switch (this.шаг.ordinal()) {
               case 0:
                  this.глядит(who);
                  break;
               case 1:
                  this.оглядывается(who);
                  break;
               case 2:
                  this.пятится(who);
                  break;
               case 3:
               case 4:
                  this.уТебя(who);
                  break;
               case 5:
                  this.бежитДомой(who);
                  break;
               case 6:
                  this.дома(who);
                  break;
               case 7:
                  this.кДвери(who);
                  break;
               case 8:
                  this.вКомнате(who);
                  break;
               case 9:
                  this.прячется(who, мир);
                  break;
               case 10:
                  this.строитСтолб(who, мир);
                  break;
               case 11:
                  this.наСтолбе(who, мир);
                  break;
               case 12:
                  this.слезает(who, мир);
                  break;
               case 13:
                  this.строитКоробку(who, мир);
                  break;
               case 14:
               case 15:
                  this.вНоре(who, мир);
                  break;
               case 16:
                  this.выходит(who, мир);
                  break;
               case 17:
                  this.убегает(who);
                  break;
               case 18:
                  this.отКрипера(who);
                  break;
               case 19:
                  this.вУкрытии(who);
                  break;
               case 20:
                  this.выкапывается(who, мир);
                  break;
               case 21:
                  this.вышелКТебе(who);
                  break;
               case 22:
                  this.просит(who, мир);
                  break;
               case 23:
                  this.провожаешь(who, мир);
                  break;
               case 24:
                  this.отходитОтВызывателя(who);
            }

            return;
         }
      }

   }

   public void end(BoryaEntity who) {
      Task кто = who.tasks().вытесняет();
      who.опуститьЩит();
      who.закрыватьЗаСобой(false);
      who.бежитОтЗлого(false);
      who.неЗакрывать(this.дверь);
      who.вплавь(false);
      who.строить(false);
      who.строитьЕслиНет(false);
      this.через = null;
      if (who.field_6235 > 0 && who.method_6065() instanceof class_1308) {
         boolean бежит = this.шаг == Шаг.В_КОМНАТУ && this.ещёБежитВКомнату(who);
         if (бежит || this.шаг == Шаг.ДОМА || this.шаг == Шаг.ДВЕРЬ || this.шаг == Шаг.В_КОМНАТУ) {
            this.кКомнате = бежит ? new class_2338[]{this.дверь, this.уДвери} : null;
            this.ударенДома = this.дом;
            this.кКомнатеТиков = this.тиков;
            this.ударенДомаВ = who.method_37908().method_8510();
         }
      }

      if (this.идёт(who)) {
         who.stop();
      }

      this.вольно(who);
      if (who.ordered()) {
         who.проводить(BoryaEntity.Проводить.НЕТ);
      }

      if (!(кто instanceof Faint) && !who.нораОткрыть().isEmpty()) {
         class_1937 var4 = who.method_37908();
         if (var4 instanceof class_3218) {
            class_3218 мир = (class_3218)var4;

            for(class_2338 где : who.нораОткрыть()) {
               мир.method_8651(где, true, who);
               who.подобрать(где);
            }

            who.нораОткрыть(List.of());
         }
      }

      if (this.лёжа) {
         this.лёжа = false;
         if (!(кто instanceof Faint) && !(кто instanceof Fallen)) {
            who.method_18380(class_4050.field_18076);
         }
      }

      this.сброс();
   }

   public boolean done(BoryaEntity who) {
      return this.шаг == Шаг.НЕТ;
   }

   private void сброс() {
      this.наШаг(Шаг.НЕТ);
      this.моб = null;
      this.тиков = 0;
      this.trip = -1;
      this.куда = null;
      this.нора = null;
      this.сказал = false;
      this.доехал = -1;
      this.глядит = null;
      this.заКем = null;
      this.дом = Set.of();
      this.спокойноС = -1L;
      this.неДошёл = 0;
      this.закрыватьДвери = false;
      this.дверь = null;
      this.уДвери = null;
      this.закрывает = false;
      this.неВышло.clear();
      this.заливкаВ = 0L;
      this.поиск = null;
      this.комнаты = null;
      this.комнатаПоиск = null;
      this.дырявый = false;
      this.ждётУ = null;
      this.проёмы = null;
      this.домаКуда = null;
      this.тыБыл = null;
      this.тыБежишьС = -1L;
      this.самДомой = false;
      this.комнатаВыбрана = false;
      this.сказатьЗарылся = false;
      this.прочьСдвиг = 0;
      this.загнан = false;
      this.нораСноваВ = -4611686018427387904L;
      this.толкнул = 0;
      this.толкнутьВ = -4611686018427387904L;
      this.пятитсяЗаТобой = false;
      this.изНорыЗабыть();
   }

   private void вольно(BoryaEntity who) {
      who.удирает(false);
      who.безЛопаты(false);
      who.крадётся(false);
      who.присесть(false);
      who.hurry(false);
      who.догоняет(false);
      who.eyes().отпустить();
   }

   private void кончить(BoryaEntity who) {
      if (this.идёт(who)) {
         who.stop();
      }

      this.вольно(who);
      this.наШаг(Шаг.НЕТ);
      this.зарылсяСказал = false;
      this.загнан = false;
   }

   private boolean идёт(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   private boolean послать(BoryaEntity who, class_2338 цель) {
      this.куда = цель;
      this.послалВ = who.method_37908().method_8510();
      boolean вплавь = this.шаг == Шаг.ПРОВОЖАЮТ && !Tiredness.устал(who);
      who.вплавь(вплавь);
      if (вплавь) {
         who.вплавьДо(who.method_37908().method_8510() + 40L);
      }

      who.строить(false);
      who.строитьЕслиНет(this.шаг == Шаг.К_ТЕБЕ || this.шаг == Шаг.ЗА_СПИНОЙ);
      if (who.sendTo(цель)) {
         this.trip = who.trip();
         return true;
      } else {
         this.trip = -1;
         ++this.неДошёл;
         return false;
      }
   }

   private boolean можноСлать(BoryaEntity who) {
      return who.method_37908().method_8510() - this.послалВ >= 20L;
   }

   private void заметить(BoryaEntity who, class_1308 м) {
      who.враги().заметил(м);
      this.наШаг(Шаг.ГЛЯДИТ);
      this.моб = м;
      this.тиков = 0;
      this.доехал = -1;
      who.eyes().смотреть(м);
      who.враги().стеречь(м);
      вздрогнуть(who, м);
      this.сказал = false;
      this.сказатьЗаметил = true;
      McFriend.LOGGER.info("Боря: заметил злого — {} в {} бл", м.method_5864().method_5897().getString(), String.format(Locale.ROOT, "%.1f", м.method_5739(who)));
   }

   private void сказатьКакДоехал(BoryaEntity who) {
      if (this.сказатьЗаметил && this.моб != null && this.моб.method_5805() && (повёрнут(who, this.моб) || this.тиков >= 15)) {
         boolean var10001;
         label50: {
            this.сказатьЗаметил = false;
            if (!Постройки.заметил(who, this.моб, this)) {
               label48: {
                  if (ПодЗемлёй.вТемноте(who, this.моб)) {
                     if (ПодЗемлёй.вТемнотеСказал(who, this.моб, this)) {
                        break label48;
                     }
                  } else if (Remark.сказать(who, Lines.БОЙ_ЗАМЕТИЛ, this, заметилМетки(who, this.моб))) {
                     break label48;
                  }

                  var10001 = false;
                  break label50;
               }
            }

            var10001 = true;
         }

         this.сказал = var10001;
         if (this.сказал) {
            who.подЗемлёй().сказалПро(this.моб);
         }

      }
   }

   public static boolean смотритНаЗлого(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.ГЛЯДИТ || дело.шаг == Шаг.ОГЛЯДЫВАЕТСЯ) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   private void глядит(BoryaEntity who) {
      this.рывком(who);
      this.сказатьКакДоехал(who);
      if (!this.досмотрел(who) || !this.бежатьЕсли(who)) {
         if (this.моб != null && this.моб.method_5805()) {
            Gaze.глазами(who, (class_1297)this.моб);
            if (this.тиков == 12 && !this.сказал) {
               if (who.eyes().выходкаСейчас() == 15) {
                  who.eyes().продлить(15, 1.0F);
               } else {
                  who.eyes().выходка(15, 1.0F);
               }
            }

            if (this.тиков >= 30) {
               class_1308 от = пятиться(who);
               if (от != null) {
                  this.пятиться(who, от);
               } else {
                  this.кончить(who);
               }

            }
         } else {
            this.кончить(who);
         }
      }
   }

   private void оглянуться(BoryaEntity who, class_1308 м) {
      who.враги().оглянулся(м);
      this.наШаг(Шаг.ОГЛЯДЫВАЕТСЯ);
      this.моб = м;
      this.тиков = 0;
      this.доехал = -1;
      boolean близко = (double)м.method_5739(who) <= (double)8.0F;
      who.eyes().смотреть(м.method_33571(), false);
      if (близко) {
         вздрогнуть(who, м);
         this.рывком(who);
      }

      McFriend.LOGGER.info("Боря: услышал злого — {}, оборачиваюсь{}", м.method_5864().method_5897().getString(), близко ? " рывком" : "");
   }

   private void рывком(BoryaEntity who) {
      class_1308 м = this.моб;
      if (м != null && м.method_5805() && (double)м.method_5739(who) <= (double)8.0F && !повёрнут(who, м)) {
         who.eyes().вздрогнуть(м.method_33571(), 2);
      }

   }

   private void оглядывается(BoryaEntity who) {
      this.рывком(who);
      if (!this.досмотрел(who) || !this.бежатьЕсли(who)) {
         Enemies враги = who.враги();
         class_1308 новый = враги.новый(who);
         if (новый != null) {
            this.заметить(who, новый);
         } else {
            if (this.тиков >= 30 || this.моб == null || !this.моб.method_5805()) {
               class_1308 от = пятиться(who);
               if (от != null) {
                  this.пятиться(who, от);
               } else {
                  this.кончить(who);
               }
            }

         }
      }
   }

   static class_243 заметилНаБегу(BoryaEntity who, Object чья) {
      Enemies враги = who.враги();
      class_1308 новый = враги.новый(who);
      if (новый == null) {
         class_1308 услышан = враги.услышан(who);
         if (услышан == null) {
            return null;
         } else {
            враги.оглянулся(услышан);
            if ((double)услышан.method_5739(who) <= (double)8.0F) {
               вздрогнуть(who, услышан);
            }

            McFriend.LOGGER.info("Боря: услышал злого на бегу — {}", услышан.method_5864().method_5897().getString());
            return услышан.method_33571();
         }
      } else {
         boolean var10000;
         label51: {
            враги.заметил(новый);
            вздрогнуть(who, новый);
            if (!Постройки.заметил(who, новый, чья)) {
               label48: {
                  if (ПодЗемлёй.вТемноте(who, новый)) {
                     if (ПодЗемлёй.вТемнотеСказал(who, новый, чья)) {
                        break label48;
                     }
                  } else if (Remark.сказать(who, Lines.БОЙ_ЗАМЕТИЛ, чья, заметилМетки(who, новый))) {
                     break label48;
                  }

                  var10000 = false;
                  break label51;
               }
            }

            var10000 = true;
         }

         boolean сказал = var10000;
         if (сказал) {
            who.подЗемлёй().сказалПро(новый);
         }

         McFriend.LOGGER.info("Боря: заметил злого на бегу — {} в {} бл{}", new Object[]{новый.method_5864().method_5897().getString(), String.format(Locale.ROOT, "%.1f", новый.method_5739(who)), сказал ? ", сказал" : ""});
         return новый.method_33571();
      }
   }

   private static class_1308 пятиться(BoryaEntity who) {
      Enemies враги = who.враги();
      class_1308 м = рядомСТобой(who) ? null : враги.подходит(who, (double)20.0F);
      if (м == null) {
         м = враги.ближний(who, (double)10.0F);
         if (м != null && Threat.наКого(м) == who) {
            м = null;
         }
      }

      return м != null && !враги.сторонился(м) && !неПятится(who, м) && !ЗлойВШахте.заСтеной(who, м) ? м : null;
   }

   private static boolean неПятится(BoryaEntity who, class_1308 м) {
      return Threat.наКого(м) == null && !Enemies.невраждебенСейчас(м) && "уверенный".equals(Уверенность.тонДоДраки(who, м));
   }

   private void пятиться(BoryaEntity who, class_1308 м) {
      this.наШаг(Шаг.ПЯТИТСЯ);
      this.моб = м;
      this.тиков = 0;
      if (this.идёт(who)) {
         who.stop();
      }

      who.крадётся(true);
      who.eyes().смотреть(м);
   }

   private void пятится(BoryaEntity who) {
      if (!this.бежатьЕсли(who)) {
         Enemies враги = who.враги();
         class_1308 м = this.моб;
         boolean ты = рядомСТобой(who);
         boolean хватит = м == null || !м.method_5805() || (double)м.method_5739(who) > (double)10.0F && (ты || !враги.подходит(м) || !((double)м.method_5739(who) <= (double)22.0F));
         if (хватит || this.тиков > 200 || !Fear.шагНазад(who, (class_1297)м)) {
            who.крадётся(false);
            if (!хватит) {
               if (Threat.наКого(м) == who) {
                  McFriend.LOGGER.info("Боря: пятиться {} — бегу", this.тиков > 200 ? "долго" : "некуда");
                  враги.заметил(м);
                  this.бежать(who, м, (class_2960)null);
                  return;
               }

               враги.сторонится(м);
            } else if (ты && м != null && м.method_5805()) {
               враги.сторонится(м);
            }

            this.кончить(who);
         }
      }
   }

   private boolean досмотрел(BoryaEntity who) {
      return this.досмотрел(who, 0);
   }

   private boolean досмотрел(BoryaEntity who, int наперёд) {
      int тиков = this.тиков + наперёд;
      Enemies враги = who.враги();
      class_1308 нацелился = враги.нацелился(who);
      class_1308 близкий = враги.ближний(who, (double)8.0F);
      boolean обернулсяКБлизкому = this.моб != null && this.моб.method_5805() && (double)this.моб.method_5739(who) <= (double)8.0F && повёрнут(who, this.моб) && !Sights.видноЧасть(who, this.моб);
      if (тиков < 30 && враги.шипит(who, (double)8.0F) == null && (близкий == null || !повёрнут(who, близкий)) && !обернулсяКБлизкому && (нацелился == null || !сразу(who, нацелился))) {
         if (this.доехал < 0 && this.моб != null && враги.видит(this.моб) && повёрнут(who, this.моб)) {
            this.доехал = тиков;
         }

         return this.доехал >= 0 && тиков - this.доехал >= 6;
      } else {
         return true;
      }
   }

   static boolean можноВДраку(BoryaEntity who, class_1308 м) {
      if (сразу(who, м)) {
         return true;
      } else {
         Task var3 = who.tasks().current();
         if (!(var3 instanceof Foe)) {
            return who.враги().замечен(м);
         } else {
            Foe дело = (Foe)var3;
            return дело.шаг != Шаг.ГЛЯДИТ && дело.шаг != Шаг.ОГЛЯДЫВАЕТСЯ || дело.досмотрел(who, 1);
         }
      }
   }

   public static boolean ударНеСбивает(BoryaEntity who) {
      Task var2 = who.tasks().current();
      if (var2 instanceof Fight драка) {
         if (драка.доСмерти()) {
            return true;
         }
      }

      var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.загнан || дело.шаг == Шаг.К_ТЕБЕ || дело.идёт(who) && (дело.шаг == Шаг.ДОМОЙ || дело.шаг == Шаг.ПРОЧЬ || дело.шаг == Шаг.ОТ_КРИПЕРА)) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   static boolean загнан(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.загнан) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   private boolean бежит(BoryaEntity who) {
      return (this.шаг == Шаг.К_ТЕБЕ || this.шаг == Шаг.ДОМОЙ || this.шаг == Шаг.НОРА || this.шаг == Шаг.ПРОЧЬ || this.шаг == Шаг.ОТ_КРИПЕРА || this.шаг == Шаг.В_КОМНАТУ || this.шаг == Шаг.ОТ_ВЫЗЫВАТЕЛЯ) && who.удираетСейчас() && this.идёт(who);
   }

   private void оглядыватьсяНаБегу(BoryaEntity who) {
      boolean бежит = this.бежит(who);
      class_1308 за = who.враги().нацелился(who);
      long сейчас = who.method_37908().method_8510();
      if (бежит && за != null) {
         if (this.оглянулсяВ >= 0L) {
            if (сейчас - this.оглянулсяВ >= 10L) {
               this.оглянулсяВ = -1L;
               this.оглянутьсяВ = сейчас + 50L;
               who.eyes().отпустить();
            }

         } else {
            if (сейчас >= this.оглянутьсяВ) {
               this.оглянулсяВ = сейчас;
               who.eyes().глянуть(за.method_33571());
            }

         }
      } else {
         if (this.оглянулсяВ >= 0L) {
            who.eyes().отпустить();
         }

         this.оглянулсяВ = -1L;
         this.оглянутьсяВ = сейчас + 50L;
      }
   }

   private void наШаг(Шаг шаг) {
      this.шаг = шаг;
      this.откудаШаг = Откуда.где();
   }

   public String откуда() {
      return this.откудаШаг;
   }

   static boolean повёрнут(BoryaEntity who, class_1308 м) {
      class_243 глаза = м.method_33571();
      float[] углы = Aim.pupil(who.method_23317(), who.method_23318() + 1.501, who.method_23321(), глаза.field_1352, глаза.field_1351, глаза.field_1350, who.method_5791(), who.method_36455(), 1.0F);
      return Math.max(Math.abs(углы[0]), Math.abs(углы[1])) <= who.eyes().ходЗрачков();
   }

   private static void вздрогнуть(BoryaEntity who, class_1308 м) {
      who.eyes().выходка((double)м.method_5739(who) < (double)8.0F ? 5 : 15, 1.0F);
   }

   private static boolean сразу(BoryaEntity who, class_1308 м) {
      return (double)м.method_5739(who) <= (double)3.0F || who.field_6235 > 0;
   }

   private boolean бежатьЕсли(BoryaEntity who) {
      Enemies враги = who.враги();
      class_1308 крипер = враги.шипит(who, (double)8.0F);
      if (крипер != null) {
         who.крадётся(false);
         this.отКрипера(who, крипер);
         return true;
      } else {
         class_1308 вызыватель = вызыватель(who);
         if (вызыватель != null) {
            who.крадётся(false);
            враги.заметил(вызыватель);
            this.отВызывателя(who, вызыватель);
            return true;
         } else {
            class_1308 нацелился = бежатьОт(who);
            if (нацелился != null) {
               who.крадётся(false);
               враги.заметил(нацелился);
               this.бежать(who, нацелился, (class_2960)null);
               return true;
            } else {
               class_1308 рядом = who.ранен() ? враги.ближний(who, (double)16.0F) : null;
               if (рядом != null) {
                  who.крадётся(false);
                  враги.заметил(рядом);
                  this.бежать(who, рядом, Lines.БОЙ_РАНЕН);
                  return true;
               } else {
                  return false;
               }
            }
         }
      }
   }

   private void бежать(BoryaEntity who, class_1308 м, class_2960 первая) {
      this.моб = м;
      this.спокойноС = -1L;
      class_3218 мир = (class_3218)who.method_37908();
      boolean домМожно = мир.method_8510() >= this.домНеДоверяетДо;
      boolean говорить = true;
      if (ЗлойВШахте.заложить(who, мир, м)) {
         this.кончить(who);
      } else {
         if (первая == null && who.враги().стрелок(who) != null) {
            первая = Lines.БОЙ_СТРЕЛЯЕТ;
         }

         if (первая != null && Remark.сказать(who, первая, this, Enemies.про(м))) {
            говорить = false;
         }

         Set<class_2338> места = домМожно ? домРядом(who, мир) : Set.of();
         if (места.contains(who.method_24515())) {
            McFriend.LOGGER.info(who.враги().вДоме(who, места) == null ? "Боря: злой нацелился — я дома, сижу дома" : "Боря: злой нацелился — я дома, и он в доме");
            this.дом = места;
            this.закрыватьДвери = true;
            this.вДоме(who);
         } else {
            if (битУТебя(who)) {
               McFriend.LOGGER.info("Боря: у тебя бьют, а я ранен — бегу без тебя");
               this.кТебеНельзяДо = мир.method_8510() + 600L;
            }

            class_1657 ты = мир.method_8510() >= this.кТебеНельзяДо && !who.вПутиДомой() ? игрок(who, (double)32.0F) : null;
            if (ты != null) {
               McFriend.LOGGER.info("Боря: злой нацелился — бегу к тебе");
               this.наШаг(Шаг.К_ТЕБЕ);
               this.тиков = 0;
               this.куда = null;
               if (говорить && (м.method_5864() != class_1299.field_38095 || !Постройки.заметил(who, м, this))) {
                  Remark.сказать(who, Lines.БОЙ_К_ТЕБЕ, this, Enemies.про(м));
               }

               who.безЛопаты(true);
               who.удирает(true);
               who.eyes().отпустить();
               this.через = null;
               this.безОбхода = false;
               this.кТебе(who, ты, true);
            } else {
               class_2338 место = Burrow.серединаДома(места);
               class_2338 вСвойХод = ЗлойВШахте.кудаБежать(who, мир, м);
               if (вСвойХод != null && место != null && ЗлойВШахте.домойОтВхода(who, мир, м, вСвойХод)) {
                  говорить = false;
               } else if (вСвойХод != null) {
                  место = вСвойХод;
                  места = Set.of();
                  говорить = false;
               } else if (ЗлойВШахте.свои(who)) {
                  место = null;
                  места = Set.of();
               }

               if (место != null) {
                  McFriend.LOGGER.info("Боря: злой нацелился — бегу домой, {}", место.method_23854());
                  this.наШаг(Шаг.ДОМОЙ);
                  this.тиков = 0;
                  this.комнатаВыбрана = false;
                  if (говорить) {
                     Remark.сказать(who, Lines.БОЙ_ДОМОЙ, this, Enemies.про(м));
                  }

                  who.безЛопаты(true);
                  who.удирает(true);
                  who.eyes().отпустить();
                  this.дом = места;
                  if (this.послать(who, место)) {
                     return;
                  }

                  McFriend.LOGGER.info("Боря: домой не добежать — дальше");
                  this.домНеДоверяетДо = мир.method_8510() + 1200L;
               }

               if (домРядом(who, мир).contains(who.method_24515()) || !this.вКоробку(who, мир, м, говорить)) {
                  this.сказатьЗарылся = this.вНору(who, мир, говорить);
               }
            }
         }
      }
   }

   private static class_2338 обход(BoryaEntity who, class_1657 ты, class_2338 цель) {
      List<class_1308> рядом = new ArrayList();

      for(class_1308 м : who.враги().злые()) {
         if (м.method_5805() && who.враги().знает(м) && (double)м.method_5739(ты) <= (double)16.0F) {
            рядом.add(м);
         }
      }

      class_243 от = who.method_19538();
      class_243 до = class_243.method_24955(цель);
      double прямо = дальОтЗлых(от, до, рядом);
      if (!рядом.isEmpty() && !(прямо >= (double)2.0F)) {
         double сx = (double)0.0F;
         double сz = (double)0.0F;

         for(class_1308 м : рядом) {
            сx += м.method_23317();
            сz += м.method_23321();
         }

         double dx = ты.method_23317() - сx / (double)рядом.size();
         double dz = ты.method_23321() - сz / (double)рядом.size();
         double длина = Math.hypot(dx, dz);
         if (длина < 0.001) {
            return null;
         } else {
            dx /= длина;
            dz /= длина;
            class_243 лево = new class_243(ты.method_23317() - dz * (double)3.0F, ты.method_23318(), ты.method_23321() + dx * (double)3.0F);
            class_243 право = new class_243(ты.method_23317() + dz * (double)3.0F, ты.method_23318(), ты.method_23321() - dx * (double)3.0F);
            double л = Math.min(дальОтЗлых(от, лево, рядом), дальОтЗлых(лево, до, рядом));
            double п = Math.min(дальОтЗлых(от, право, рядом), дальОтЗлых(право, до, рядом));
            return Math.max(л, п) <= прямо ? null : class_2338.method_49638(л >= п ? лево : право);
         }
      } else {
         return null;
      }
   }

   private static double дальОтЗлых(class_243 а, class_243 б, List<class_1308> злые) {
      double мин = Double.MAX_VALUE;

      for(class_1308 м : злые) {
         double вx = б.field_1352 - а.field_1352;
         double вz = б.field_1350 - а.field_1350;
         double дл = вx * вx + вz * вz;
         double k = дл < 1.0E-6 ? (double)0.0F : class_3532.method_15350(((м.method_23317() - а.field_1352) * вx + (м.method_23321() - а.field_1350) * вz) / дл, (double)0.0F, (double)1.0F);
         мин = Math.min(мин, Math.hypot(м.method_23317() - (а.field_1352 + вx * k), м.method_23321() - (а.field_1350 + вz * k)));
      }

      return мин;
   }

   private static boolean сзади(BoryaEntity who, class_1297 от, class_2338 где) {
      double назадX = who.method_23317() - от.method_23317();
      double назадZ = who.method_23321() - от.method_23321();
      double кX = (double)где.method_10263() + (double)0.5F - who.method_23317();
      double кZ = (double)где.method_10260() + (double)0.5F - who.method_23321();
      double длины = Math.hypot(назадX, назадZ) * Math.hypot(кX, кZ);
      return длины > 0.001 && (назадX * кX + назадZ * кZ) / длины >= -0.1;
   }

   private static boolean злойСзади(BoryaEntity who, class_1297 от) {
      double кX = who.method_23317() - от.method_23317();
      double кZ = who.method_23321() - от.method_23321();

      for(class_1308 м : who.method_37908().method_8390(class_1308.class, who.method_5829().method_1014((double)3.0F), (к) -> к != от && к.method_5805() && Enemies.злой(к))) {
         if ((м.method_23317() - who.method_23317()) * кX + (м.method_23321() - who.method_23321()) * кZ > (double)0.0F) {
            return true;
         }
      }

      return false;
   }

   private static class_2338 заСпиной(BoryaEntity who, class_1657 ты, class_1308 м) {
      class_243 от = м != null && м.method_5805() ? м.method_19538() : who.method_19538();
      double dx = ты.method_23317() - от.field_1352;
      double dz = ты.method_23321() - от.field_1350;
      double длина = Math.hypot(dx, dz);
      if (длина < 0.01) {
         dx = ты.method_23317() - who.method_23317();
         dz = ты.method_23321() - who.method_23321();
         длина = Math.hypot(dx, dz);
      }

      if (длина < 0.01) {
         return null;
      } else {
         int x = class_3532.method_15357(ты.method_23317() + dx / длина * (double)2.0F);
         int z = class_3532.method_15357(ты.method_23321() + dz / длина * (double)2.0F);
         return Spots.ground(who.method_37908(), x, z, ты.method_31478(), 1, 1, (double)who.method_17682());
      }
   }

   private void кТебе(BoryaEntity who, class_1657 ты, boolean сразу) {
      class_2338 цель = this.тыУбегаешь(who) ? рядомСТобой(who, ты, (double)2.0F) : заСпиной(who, ты, this.страшный(who, ты));
      if (цель == null) {
         цель = ты.method_24515();
      }

      if (this.через != null && who.method_19538().method_1022(class_243.method_24955(this.через)) <= 1.6) {
         this.через = null;
         сразу = true;
      }

      if (this.через == null && !this.безОбхода && (сразу || this.можноСлать(who))) {
         class_2338 через = обход(who, ты, цель);
         if (через != null && this.послать(who, через)) {
            this.через = через;
            return;
         }
      }

      if (this.через == null) {
         boolean встал = !this.идёт(who) && who.method_19538().method_1022(class_243.method_24955(цель)) > 1.6;
         if (сразу || this.можноСлать(who)) {
            if (сразу || this.куда == null || цель.method_10262(this.куда) > (double)2.25F || встал) {
               if (встал && !сразу) {
                  ++this.неДошёл;
               }

               this.послать(who, цель);
            }

         }
      }
   }

   private class_1308 страшный(BoryaEntity who, class_1657 ты) {
      Enemies враги = who.враги();
      class_1308 м = враги.стрелок(who);
      if (м == null) {
         м = враги.нацелился(who);
      }

      if (м == null && ты != null) {
         м = враги.наТебя(ты);
      }

      if (м == null) {
         м = враги.ближний(who, (double)16.0F);
      }

      return м != null ? м : (this.моб != null && this.моб.method_5805() ? this.моб : null);
   }

   private static int спокойно(BoryaEntity who) {
      return who.враги().убилиПоследнего() ? 20 : 40;
   }

   private static boolean опасно(BoryaEntity who, class_1657 ты) {
      Enemies враги = who.враги();
      return враги.злыеУ(ты) || who.ранен() && враги.ближний(who, (double)16.0F) != null;
   }

   private static boolean битУТебя(BoryaEntity who) {
      class_1657 ты = игрок(who, (double)32.0F);
      return ты != null && who.ранен() && who.method_6065() instanceof class_1308 && who.field_6012 - who.method_6117() <= 40 && (double)ты.method_5739(who) <= (double)4.0F;
   }

   private boolean стрелаНаБегу(BoryaEntity who) {
      class_1282 чем = who.method_6081();
      if (чем != null && who.field_6235 > 0 && чем.method_48789(class_8103.field_42247)) {
         class_1937 var4 = who.method_37908();
         if (var4 instanceof class_3218) {
            class_3218 мир = (class_3218)var4;
            class_1657 ты = игрок(who, (double)64.0F);
            if (ты != null && (double)ты.method_5739(who) <= (double)8.0F) {
               return false;
            }

            class_1297 var7 = чем.method_5529();
            class_1308 var10000;
            if (var7 instanceof class_1308) {
               class_1308 стрелок = (class_1308)var7;
               var10000 = стрелок;
            } else {
               var10000 = this.страшный(who, (class_1657)null);
            }

            class_1308 от = var10000;
            String доТебя = ты == null ? "—" : String.format(Locale.ROOT, "%.1f", ты.method_5739(who));
            if (!this.вКоробку(who, мир, от, true) && !this.зарыться(who, мир, true)) {
               return false;
            }

            McFriend.LOGGER.info("Боря: стрела на бегу к тебе, до тебя {} бл — дальше не бегу, прячусь на месте", доТебя);
            this.кТебеНельзяДо = мир.method_8510() + 600L;
            return true;
         }
      }

      return false;
   }

   private void уТебя(BoryaEntity who) {
      if (this.шаг != Шаг.К_ТЕБЕ || !this.стрелаНаБегу(who)) {
         if (битУТебя(who) && who.method_37908().method_8510() >= this.кТебеНельзяДо) {
            class_1308 от = this.страшный(who, (class_1657)null);
            if (от != null) {
               this.бежать(who, от, (class_2960)null);
               return;
            }
         }

         class_1657 ты = игрок(who, (double)64.0F);
         if (ты == null) {
            class_1308 м = this.страшный(who, (class_1657)null);
            if (м == null) {
               this.спасся(who);
            } else {
               this.бежать(who, м, (class_2960)null);
            }
         } else {
            long сейчас = who.method_37908().method_8510();
            if (опасно(who, ты)) {
               this.спокойноС = -1L;
            } else if (this.спокойноС < 0L) {
               this.спокойноС = сейчас;
            }

            if (this.спокойноС >= 0L && сейчас - this.спокойноС >= (long)спокойно(who)) {
               this.спасся(who);
            } else {
               class_1308 страшный = this.страшный(who, ты);
               this.замеритьТебя(who, ты, страшный);
               if (this.тыУбегаешь(who) && (double)ты.method_5739(who) > (double)24.0F) {
                  McFriend.LOGGER.info("Боря: ты убежал — не догнать, бегу без тебя");
                  this.кТебеНельзяДо = сейчас + 600L;
                  class_1308 м = this.страшный(who, (class_1657)null);
                  if (м != null) {
                     this.бежать(who, м, (class_2960)null);
                  } else {
                     this.спасся(who);
                  }

               } else {
                  if (this.шаг != Шаг.ЗА_СПИНОЙ && this.тиков % 10 == 0) {
                     this.кТебе(who, ты, false);
                  }

                  double доМеста = this.куда == null ? (double)0.0F : who.method_19538().method_1022(class_243.method_24955(this.куда));
                  if (this.через == null || this.неДошёл < 3 && (this.идёт(who) || !(доМеста > 1.6) || this.тиков <= 20)) {
                     if (this.шаг == Шаг.К_ТЕБЕ && !this.идёт(who) && доМеста > 1.6 && this.тиков > 20 && !добежал(who, ты) && (who.field_6235 > 0 || who.враги().нацелился(who) != null && (double)who.враги().нацелился(who).method_5739(who) < (double)8.0F)) {
                        this.неДошёл = 3;
                     }

                     if (this.неДошёл >= 3) {
                        if (добежал(who, ты)) {
                           McFriend.LOGGER.info("Боря: на место не встать, но я рядом с тобой, в {} бл — за спину", String.format(Locale.ROOT, "%.1f", ты.method_5739(who)));
                           this.неДошёл = 0;
                           this.через = null;
                           this.куда = who.method_24515();
                           this.наШаг(Шаг.ЗА_СПИНОЙ);
                           this.тиков = 0;
                           this.заКем = ты;
                           if (this.идёт(who)) {
                              who.stop();
                           }

                           who.удирает(false);
                           this.отдатьМобов(who, ты);
                        } else {
                           McFriend.LOGGER.info("Боря: к тебе не пройти — бегу без тебя");
                           this.кТебеНельзяДо = сейчас + 600L;
                           this.неДошёл = 0;
                           class_1308 м = this.страшный(who, (class_1657)null);
                           if (м != null) {
                              this.бежать(who, м, (class_2960)null);
                           } else {
                              this.спасся(who);
                           }

                        }
                     } else {
                        if (доМеста <= 1.6) {
                           this.неДошёл = 0;
                        }

                        if (this.шаг == Шаг.К_ТЕБЕ && this.через == null && !this.тыУбегаешь(who) && (доМеста <= 1.6 || !this.идёт(who) && this.тиков > 20 && добежал(who, ты))) {
                           this.наШаг(Шаг.ЗА_СПИНОЙ);
                           this.тиков = 0;
                           this.заКем = ты;
                           if (this.идёт(who)) {
                              who.stop();
                           }

                           who.удирает(false);
                           this.отдатьМобов(who, ты);
                        }

                        if (this.шаг == Шаг.ЗА_СПИНОЙ) {
                           this.заКем = ты;
                           if (this.тиков % 10 == 0) {
                              this.отдатьМобов(who, ты);
                           }

                           class_2338 место = страшный != null ? заСпиной(who, ты, страшный) : null;
                           double доНего = место == null ? доМеста : who.method_19538().method_1022(class_243.method_24955(место));
                           boolean уехало = доНего > (double)3.0F;
                           boolean местоСзади = место != null && доНего > (this.пятитсяЗаТобой ? (double)0.5F : (double)1.0F) && сзади(who, страшный, место);
                           boolean надоНазад = страшный != null && ((double)ты.method_5739(who) < (this.пятитсяЗаТобой ? 1.3 : (double)1.0F) || местоСзади);
                           if (надоНазад && !уехало && место != null && !this.тыУбегаешь(who) && !злойСзади(who, страшный) && Fear.лицомК(who, страшный, место)) {
                              this.пятитсяЗаТобой = true;
                              this.куда = who.method_24515();
                              who.присесть(false);
                           } else {
                              this.пятитсяЗаТобой = false;
                              if ((!уехало && !надоНазад || !this.можноСлать(who)) && !this.тыУбегаешь(who)) {
                                 this.глядетьНа(who, страшный);
                                 who.присесть(!this.идёт(who) && доМеста <= 1.6);
                                 if (страшный != null && this.тиков >= 100) {
                                    Set<String> метки = new HashSet(Enemies.про(страшный));
                                    if (who.враги().нацелился(who) != null) {
                                       метки.add("на меня");
                                    }

                                    Remark.сказать(who, Lines.БОЙ_ЗА_СПИНОЙ, this, метки);
                                 }

                              } else {
                                 this.наШаг(Шаг.К_ТЕБЕ);
                                 this.тиков = 0;
                                 who.присесть(false);
                                 who.удирает(true);
                                 this.глядетьНа(who, (class_1308)null);
                                 this.кТебе(who, ты, true);
                              }
                           }
                        }
                     }
                  } else {
                     McFriend.LOGGER.info("Боря: обход не вышел, {} — прямо к тебе", this.через.method_23854());
                     this.через = null;
                     this.безОбхода = true;
                     this.неДошёл = 0;
                     this.кТебе(who, ты, true);
                  }
               }
            }
         }
      }
   }

   private void замеритьТебя(BoryaEntity who, class_1657 ты, class_1308 злой) {
      long сейчас = who.method_37908().method_8510();
      if (this.тыБыл == null || сейчас - this.тыБылВ >= 10L) {
         boolean прочь = false;
         if (this.тыБыл != null && злой != null && сейчас - this.тыБылВ <= 15L) {
            double шx = ты.method_23317() - this.тыБыл.field_1352;
            double шz = ты.method_23321() - this.тыБыл.field_1350;
            double шаг = Math.hypot(шx, шz);
            double отx = ты.method_23317() - злой.method_23317();
            double отz = ты.method_23321() - злой.method_23321();
            double от = Math.hypot(отx, отz);
            прочь = шаг >= 2.4 && от > 0.01 && (шx * отx + шz * отz) / (шаг * от) >= 0.7;
         }

         if (!прочь) {
            this.тыБежишьС = -1L;
         } else if (this.тыБежишьС < 0L) {
            this.тыБежишьС = this.тыБылВ;
         }

         this.тыБыл = ты.method_19538();
         this.тыБылВ = сейчас;
      }
   }

   private static boolean добежал(BoryaEntity who, class_1657 ты) {
      return (double)ты.method_5739(who) <= (double)6.0F && who.method_6057(ты);
   }

   private boolean тыУбегаешь(BoryaEntity who) {
      return this.тыБежишьС >= 0L && who.method_37908().method_8510() - this.тыБежишьС >= 20L;
   }

   private void отдатьМобов(BoryaEntity who, class_1657 ты) {
      if (ты.method_33190()) {
         int сколько = 0;

         for(class_1308 м : who.враги().злые()) {
            if (м.method_5805() && м.method_5968() == who) {
               м.method_5980(ты);
               ++сколько;
            }
         }

         if (сколько > 0) {
            McFriend.LOGGER.info("Боря: добежал за спину — мобы на тебя ({})", сколько);
         }

      }
   }

   private void глядетьНа(BoryaEntity who, class_1308 м) {
      if (м != null && who.враги().видит(м)) {
         Gaze.глазами(who, (class_1297)м);
         this.глядит = м;
      } else if (this.глядит != null) {
         Gaze.отпустить(who, this.глядит);
         this.глядит = null;
      }

   }

   private void бежитДомой(BoryaEntity who) {
      class_3218 мир = (class_3218)who.method_37908();
      if (ЗлойВШахте.наБегу(who, мир, this.моб)) {
         this.кончить(who);
      } else {
         if (!this.комнатаВыбрана && this.дом.contains(who.method_24515()) && !who.закроетЗаСобой()) {
            this.комнатаВыбрана = true;
            Set<class_2338> комната = this.комнатаГде(who.method_24515());
            if (this.куда != null && !комната.contains(this.куда)) {
               class_2338 сюда = Burrow.серединаДома(комната);
               McFriend.LOGGER.info("Боря: вошёл, дверь за собой закрыл — вглубь не иду, встану в {}", сюда.method_23854());
               this.послать(who, сюда);
            }
         }

         if (!this.дом.contains(who.method_24515()) || this.идёт(who) && this.куда != null && (!(who.method_19538().method_1022(class_243.method_24955(this.куда)) <= (double)1.0F) || who.закроетЗаСобой())) {
            if (!this.самДомой || this.идёт(who) && this.тиков <= 600) {
               if (!this.идёт(who) || this.тиков > 600) {
                  McFriend.LOGGER.info("Боря: до дома не добежал — дальше");
                  ЗлойВШахте.неДобежал(who, this.куда);
                  this.домНеДоверяетДо = мир.method_8510() + 1200L;
                  this.бежать(who, this.страшный(who, игрок(who, (double)32.0F)), (class_2960)null);
               }

            } else {
               McFriend.LOGGER.info("Боря: сам до дома не дошёл — дальше как было");
               this.кончить(who);
            }
         } else if (this.самДомой) {
            McFriend.LOGGER.info("Боря: сам добежал домой");
            this.кончить(who);
         } else {
            this.закрыватьДвери = true;
            this.вДоме(who);
         }
      }
   }

   private Set<class_2338> комнатаГде(class_2338 я) {
      Set<class_2338> комната = new HashSet();
      ArrayDeque<class_2338> очередь = new ArrayDeque();
      комната.add(я);
      очередь.add(я);

      while(!очередь.isEmpty()) {
         class_2338 к = (class_2338)очередь.poll();

         for(class_2350 ход : class_2353.field_11062) {
            for(int dy = -1; dy <= 1; ++dy) {
               class_2338 рядом = к.method_10093(ход).method_10086(dy);
               if (this.дом.contains(рядом) && комната.add(рядом)) {
                  очередь.add(рядом);
               }
            }
         }
      }

      return комната;
   }

   private void вДоме(BoryaEntity who) {
      this.наШаг(Шаг.ДОМА);
      this.тиков = 0;
      if (this.идёт(who)) {
         who.stop();
      }

      who.удирает(false);
      who.безЛопаты(false);
      this.стонБыл = who.враги().стонВ();
      this.проёмы = null;
      this.домаКуда = null;
   }

   private void дома(BoryaEntity who) {
      if (!this.опасноДома(who) && !this.закрытьЕсли(who)) {
         Enemies враги = who.враги();
         class_1308 ломится = враги.неспокойный(who, (double)32.0F);
         this.глядетьНа(who, ломится);
         if (ломится == null) {
            this.оглядыватьсяДома(who);
         }

         if (враги.тихо() >= 200L) {
            this.спасся(who);
         }

      }
   }

   private void оглядыватьсяДома(BoryaEntity who) {
      class_3218 мир = (class_3218)who.method_37908();
      long сейчас = мир.method_8510();
      Enemies враги = who.враги();
      class_243 стон = враги.стонПосле(this.стонБыл);
      if (стон != null) {
         this.стонБыл = враги.стонВ();
         class_243 куда = this.проёмК(who, мир, стон);
         if (куда != null) {
            who.eyes().оглянуться(куда, 25);
            this.домаКуда = куда;
            this.домаДо = сейчас + 25L + 50L;
            if (who.eyes().выходкаСейчас() == 15) {
               who.eyes().продлить(15, 1.0F);
            } else if (!who.eyes().выходкаИдёт()) {
               who.eyes().выходка(15, 1.0F);
            }

            McFriend.LOGGER.info("Боря: дома — стонут за стеной, гляжу на {} {}", мир.method_8320(class_2338.method_49638(куда)).method_26204() instanceof class_2323 ? "дверь" : "окно", class_2338.method_49638(куда).method_23854());
         }
      }

      if (this.домаКуда == null || сейчас >= this.домаДо) {
         this.домаКуда = this.кудаДома(who, мир);
         this.домаДо = сейчас + 50L + (long)who.method_59922().method_43048(50);
      }

      if (this.домаКуда != null) {
         Gaze.глазами(who, this.домаКуда);
      }

   }

   private List<class_2338> проёмы(BoryaEntity who, class_3218 мир) {
      if (this.проёмы != null) {
         return this.проёмы;
      } else {
         Set<class_2338> нашли = new LinkedHashSet();
         class_2338 я = who.method_24515();

         for(class_2338 клетка : this.дом) {
            if (!(клетка.method_10262(я) > (double)144.0F)) {
               for(class_2350 вбок : class_2353.field_11062) {
                  for(int вверх = 0; вверх <= 2; ++вверх) {
                     class_2338 где = клетка.method_10093(вбок).method_10086(вверх);
                     if (!this.дом.contains(где)) {
                        class_2680 блок = мир.method_8320(где);
                        if (блок.method_26204() instanceof class_2323) {
                           нашли.add(блок.method_11654(class_2323.field_10946) == class_2756.field_12609 ? где.method_10062() : где.method_10084());
                        } else if (блок.method_26204() instanceof class_8923 || блок.method_26204() instanceof class_2389) {
                           нашли.add(где.method_10062());
                        }
                     }
                  }
               }
            }
         }

         this.проёмы = new ArrayList(нашли);
         return this.проёмы;
      }
   }

   private class_243 проёмК(BoryaEntity who, class_3218 мир, class_243 стон) {
      class_243 глаза = who.method_33571();
      double кx = стон.field_1352 - глаза.field_1352;
      double кz = стон.field_1350 - глаза.field_1350;
      double к = Math.hypot(кx, кz);
      class_243 лучше = null;
      double ближе = Math.cos(Math.toRadians((double)70.0F));
      if (к > 0.01) {
         for(class_2338 где : this.проёмы(who, мир)) {
            class_243 с = class_243.method_24953(где);
            double дx = с.field_1352 - глаза.field_1352;
            double дz = с.field_1350 - глаза.field_1350;
            double д = Math.hypot(дx, дz);
            if (!(д < (double)0.5F) && !(д > (double)12.0F)) {
               double угол = (кx * дx + кz * дz) / (к * д);
               if (угол > ближе && Sights.видноВКлетке(who, где)) {
                  ближе = угол;
                  лучше = с;
               }
            }
         }
      }

      return лучше != null ? лучше : this.своюДверь(who, мир);
   }

   private class_243 своюДверь(BoryaEntity who, class_3218 мир) {
      class_243 лучше = null;
      double ближе = Double.MAX_VALUE;

      for(class_2338 где : this.проёмы(who, мир)) {
         if (мир.method_8320(где).method_26204() instanceof class_2323) {
            double д = who.method_33571().method_1025(class_243.method_24953(где));
            if (д < ближе && Sights.видноВКлетке(who, где)) {
               ближе = д;
               лучше = class_243.method_24953(где);
            }
         }
      }

      return лучше;
   }

   private class_243 кудаДома(BoryaEntity who, class_3218 мир) {
      class_5819 жребий = who.method_59922();
      if (жребий.method_43048(5) < 2) {
         class_243 дверь = this.своюДверь(who, мир);
         if (дверь != null && (this.домаКуда == null || дверь.method_1025(this.домаКуда) > (double)0.25F)) {
            return дверь;
         }
      }

      List<class_243> можно = new ArrayList();

      for(class_2338 где : this.проёмы(who, мир)) {
         if (Sights.видноВКлетке(who, где)) {
            можно.add(class_243.method_24953(где));
         }
      }

      for(Sights.Приметное п : Sights.приметное(мир, who, 6, 2, жребий)) {
         if ((п.вид() == Sights.Примета.ВЕЩЬ || п.вид() == Sights.Примета.СВЕТ) && this.уКомнаты(п.где()) && Sights.видноВКлетке(who, п.где())) {
            можно.add(class_243.method_24953(п.где()));
         }
      }

      if (this.домаКуда != null) {
         class_243 было = this.домаКуда;
         можно.removeIf((в) -> в.method_1025(было) < (double)0.25F);
      }

      return можно.isEmpty() ? null : (class_243)можно.get(жребий.method_43048(можно.size()));
   }

   private boolean уКомнаты(class_2338 где) {
      if (this.дом.contains(где)) {
         return true;
      } else {
         for(class_2350 к : class_2350.values()) {
            if (this.дом.contains(где.method_10093(к))) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean опасноДома(BoryaEntity who) {
      Enemies враги = who.враги();
      class_1308 вДоме = враги.вДоме(who, this.дом);
      class_1308 нацелился = враги.нацелился(who);
      boolean настиг = нацелился != null && (double)нацелился.method_5739(who) < (double)2.0F && нацелился.method_6057(who);
      if (вДоме == null && !настиг && this.всёЕщёДома(who)) {
         this.комнаты = null;
         return false;
      } else {
         class_1308 ворвался = вДоме != null ? вДоме : (настиг ? нацелился : null);
         if (ворвался != null && this.всёЕщёДома(who)) {
            class_1937 var8 = who.method_37908();
            if (var8 instanceof class_3218) {
               class_3218 мир = (class_3218)var8;
               if (this.комнаты == null) {
                  this.комнаты = this.комнатыРядом(who, мир, ворвался);
                  this.комнатаПоиск = new Поиск(who, Set.of());
                  this.комнатаПоиск.учесть(ворвался);
               }

               class_2338[] где = this.комната(мир);
               if (где == ИЩЕТ) {
                  return true;
               }

               this.комнаты = null;
               if (где != null) {
                  this.вКомнату(who, где, ворвался);
                  return true;
               }
            }
         }

         this.комнаты = null;
         this.изДома(who, вДоме, нацелился, настиг);
         return true;
      }
   }

   private boolean всёЕщёДома(BoryaEntity who) {
      class_2338 где = who.method_24515();
      if (this.дом.contains(где)) {
         return true;
      } else {
         class_2680 s = who.method_37908().method_8320(где);
         if (!(s.method_26204() instanceof class_2323)) {
            return false;
         } else {
            class_2350 вдоль = (class_2350)s.method_11654(class_2323.field_10938);
            return this.дом.contains(где.method_10093(вдоль)) || this.дом.contains(где.method_10093(вдоль.method_10153()));
         }
      }
   }

   private void изДома(BoryaEntity who, class_1308 вДоме, class_1308 нацелился, boolean настиг) {
      McFriend.LOGGER.info("Боря: дома опасно ({}) — бегу дальше", вДоме != null ? "злой в доме" : (настиг ? "настиг" : "я не дома"));
      this.отДвери(who);
      this.домНеДоверяетДо = who.method_37908().method_8510() + 1200L;
      this.бежать(who, вДоме != null ? вДоме : (нацелился != null ? нацелился : this.моб), вДоме != null ? Lines.БОЙ_В_ДОМЕ : null);
   }

   private ArrayDeque<class_2338[]> комнатыРядом(BoryaEntity who, class_3218 мир, class_1308 вДоме) {
      Поиск поиск = new Поиск(who, Set.of());
      поиск.учесть(вДоме);
      List<class_1308> злые = поиск.злые;
      List<class_2338[]> все = new ArrayList();

      for(class_2338 у : this.дом) {
         if (!(у.method_10262(who.method_24515()) > (double)256.0F)) {
            for(class_2350 к : class_2353.field_11062) {
               class_2338 дверь = у.method_10093(к);
               class_2680 s = мир.method_8320(дверь);
               if (Terrain.openableDoor(s) && s.method_11654(class_2323.field_10946) == class_2756.field_12607 && ((class_2350)s.method_11654(class_2323.field_10938)).method_10166() == к.method_10166() && !this.неВышло.contains(дверь) && неМимо(who, у, злые)) {
                  все.add(new class_2338[]{дверь.method_10062(), у});
               }
            }
         }
      }

      все.sort(Comparator.comparingDouble((кx) -> who.method_5707(class_243.method_24955(кx[1]))));
      return new ArrayDeque(все.subList(0, Math.min(6, все.size())));
   }

   private class_2338[] комната(class_3218 мир) {
      class_2338[] к = (class_2338[])this.комнаты.poll();
      if (к == null) {
         return null;
      } else {
         Поиск п = this.комнатаПоиск;
         Breach.Итог итог = Breach.найти(мир, к[1], this.дом, п.где, п.падение, Set.of(к[0]));
         if (итог.вид() == Breach.Вид.ЗАКРЫТО) {
            return к;
         } else {
            return this.комнаты.isEmpty() ? null : ИЩЕТ;
         }
      }
   }

   private boolean послеУдараДома(BoryaEntity who) {
      Set<class_2338> места = this.ударенДома;
      class_2338[] где = this.кКомнате;
      this.ударенДома = null;
      this.кКомнате = null;
      if (who.method_37908().method_8510() - this.ударенДомаВ > 40L) {
         return false;
      } else {
         class_1308 злой = who.враги().нацелился(who);
         if (злой == null) {
            class_1309 var6 = who.method_6065();
            if (var6 instanceof class_1308) {
               class_1308 м = (class_1308)var6;
               if (м.method_5805()) {
                  злой = м;
               }
            }
         }

         this.дом = места;
         if (this.всёЕщёДома(who) && злой != null) {
            class_1308 вДоме = who.враги().вДоме(who, места);
            boolean настиг = (double)злой.method_5739(who) < (double)2.0F && злой.method_6057(who);
            if (где != null || вДоме != null || настиг) {
               this.моб = злой;
               this.закрыватьДвери = true;
               who.враги().заметил(злой);
               if (где == null) {
                  this.вДоме(who);
                  return true;
               }

               this.вКомнату(who, где, злой);
               if (this.шаг == Шаг.В_КОМНАТУ) {
                  this.тиков = this.кКомнатеТиков;
               }

               return true;
            }
         }

         this.дом = Set.of();
         this.домНеДоверяетДо = who.method_37908().method_8510() + 1200L;
         return false;
      }
   }

   boolean укрылся() {
      boolean var10000;
      switch (this.шаг.ordinal()) {
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 15:
         case 16:
         case 20:
            var10000 = true;
            break;
         case 17:
         case 18:
         case 19:
         default:
            var10000 = false;
      }

      return var10000;
   }

   private boolean ещёБежитВКомнату(BoryaEntity who) {
      class_2680 s = who.method_37908().method_8320(this.дверь);
      return s.method_26204() instanceof class_2323 && ((Boolean)s.method_11654(class_2323.field_10945) || who.method_19538().method_1022(class_243.method_24955(this.уДвери)) > 1.6);
   }

   private static boolean неМимо(BoryaEntity who, class_2338 куда, List<class_1308> злые) {
      class_243 а = who.method_19538();
      class_243 б = class_243.method_24955(куда);

      for(class_1308 м : злые) {
         if (м.method_19538().method_1022(а) < (double)2.0F) {
            if (б.method_1020(а).method_1029().method_1026(м.method_19538().method_1020(а).method_1029()) > (double)0.5F) {
               return false;
            }
         } else if (доОтрезка(м.method_19538(), а, б) < (double)2.0F) {
            return false;
         }
      }

      return true;
   }

   private static double доОтрезка(class_243 т, class_243 а, class_243 б) {
      double dx = б.field_1352 - а.field_1352;
      double dz = б.field_1350 - а.field_1350;
      double длина = dx * dx + dz * dz;
      double доля = длина < 1.0E-6 ? (double)0.0F : class_3532.method_15350(((т.field_1352 - а.field_1352) * dx + (т.field_1350 - а.field_1350) * dz) / длина, (double)0.0F, (double)1.0F);
      return Math.hypot(т.field_1352 - (а.field_1352 + dx * доля), т.field_1350 - (а.field_1350 + dz * доля));
   }

   private void вКомнату(BoryaEntity who, class_2338[] где, class_1308 вДоме) {
      McFriend.LOGGER.info("Боря: злой в доме — прячусь в другой комнате, за дверью {}", где[0].method_23854());
      who.неЗакрывать(this.дверь);
      this.дверь = где[0];
      this.уДвери = где[1];
      this.закрывает = false;
      this.наШаг(Шаг.В_КОМНАТУ);
      this.тиков = 0;
      who.безЛопаты(true);
      who.удирает(true);
      who.eyes().отпустить();
      Remark.сказать(who, Lines.БОЙ_В_ДОМЕ, this, Enemies.про(вДоме));
      if (who.method_19538().method_1022(class_243.method_24955(где[1])) <= (double)1.0F) {
         if (this.идёт(who)) {
            who.stop();
         }

         this.trip = -1;
      } else if (!this.послать(who, где[1])) {
         this.изДома(who, вДоме, (class_1308)null, false);
      }

   }

   private void вКомнате(BoryaEntity who) {
      class_2680 s = who.method_37908().method_8320(this.дверь);
      class_1308 нацелился = who.враги().нацелился(who);
      boolean настиг = нацелился != null && (double)нацелился.method_5739(who) < (double)2.0F && нацелился.method_6057(who);
      boolean наМесте = who.method_19538().method_1022(class_243.method_24955(this.уДвери)) <= 1.6;
      boolean закрывают = who.закрываетДверь();
      if (s.method_26204() instanceof class_2323 && this.тиков <= 200) {
         label82: {
            if (настиг) {
               if (наМесте) {
                  if (!(Boolean)s.method_11654(class_2323.field_10945)) {
                     break label82;
                  }
               } else if (!неМимо(who, this.уДвери, List.of(нацелился))) {
                  break label82;
               }
            }

            if ((!this.закрывает || закрывают || !(Boolean)s.method_11654(class_2323.field_10945)) && (this.идёт(who) || наМесте || закрывают)) {
               if (закрывают) {
                  return;
               }

               if (!(Boolean)s.method_11654(class_2323.field_10945)) {
                  if (наМесте) {
                     McFriend.LOGGER.info("Боря: спрятался за дверью {}", this.дверь.method_23854());
                     this.неВышло.add(this.дверь);
                     this.отДвери(who);
                     this.вДоме(who);
                  }

                  return;
               }

               if (наМесте && !this.закрывает) {
                  if (this.идёт(who)) {
                     who.stop();
                  }

                  who.закрытьДверь(this.дверь, this.уДвери);
                  this.закрывает = true;
                  return;
               }

               return;
            }
         }
      }

      this.изДома(who, who.враги().вДоме(who, this.дом), нацелился, настиг);
   }

   private boolean закрытьЕсли(BoryaEntity who) {
      if (this.закрыватьДвери && !who.закрываетДверь()) {
         class_1937 var3 = who.method_37908();
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            if (this.поиск == null) {
               if (мир.method_8510() < this.заливкаВ) {
                  return false;
               }

               this.поиск = new Поиск(who, this.неВышло);
            }

            class_2338[] найдена = this.искать(who, мир);
            if (найдена == null) {
               return false;
            }

            this.дверь = найдена[0];
            this.уДвери = найдена[1];
            this.закрывает = false;
            this.наШаг(Шаг.ДВЕРЬ);
            this.тиков = 0;
            if (доДвери(who, найдена[0]) <= 1.6) {
               if (this.идёт(who)) {
                  who.stop();
               }

               this.trip = -1;
            } else if (!this.послать(who, найдена[1])) {
               McFriend.LOGGER.info("Боря: к двери не пройти — сижу дома как есть");
               this.неВышло.add(найдена[0]);
               this.отДвери(who);
               this.вДоме(who);
            }

            return true;
         }
      }

      return false;
   }

   private class_2338[] искать(BoryaEntity who, class_3218 мир) {
      Поиск п = this.поиск;
      long с = System.nanoTime();
      Breach.Итог итог = Breach.найти(мир, who.method_24515(), this.дом, п.где, п.падение, п.мимо);
      п.нс += System.nanoTime() - с;
      п.клеток += итог.клеток();
      ++п.заливок;
      if (итог.вид() == Breach.Вид.ДВЕРЬ) {
         п.двери.add(итог);
         п.мимо.add(итог.дверь());
         if (п.двери.size() < 4) {
            return null;
         }
      } else if (итог.вид() == Breach.Вид.ДЫРЯВЫЙ && п.двери.isEmpty() && !this.дырявый && this.дом.contains(who.method_24515())) {
         this.дырявый = true;
         McFriend.LOGGER.info("Боря: дом дырявый — с улицы дойдут мимо дверей, двери не трогаю (заливка {} клеток)", п.клеток);
      }

      this.поиск = null;
      this.заливкаВ = мир.method_8510() + 10L;
      return this.выбрать(who, мир, п);
   }

   private class_2338[] выбрать(BoryaEntity who, class_3218 мир, Поиск п) {
      Breach.Итог лучше = null;
      double ближе = Double.MAX_VALUE;

      for(Breach.Итог д : п.двери) {
         class_243 середина = class_243.method_24953(д.дверь());
         double мне = who.method_19538().method_1022(середина);
         if (!п.злые.stream().anyMatch((м) -> м.method_19538().method_1022(середина) < мне)) {
            if (тыУ(мир, д.дверь())) {
               if (!д.дверь().equals(this.ждётУ)) {
                  this.ждётУ = д.дверь();
                  McFriend.LOGGER.info("Боря: ты у двери {} — жду, пока отойдёшь", д.дверь().method_23854());
               }
            } else {
               double даль = who.method_5707(class_243.method_24955(д.изнутри()));
               if (даль < ближе) {
                  ближе = даль;
                  лучше = д;
               }
            }
         }
      }

      if (лучше == null) {
         return null;
      } else {
         this.ждётУ = null;
         McFriend.LOGGER.info("Боря: с улицы дойдут через дверь {} — иду закрыть (дверей {}, заливок {} по тику, {} клеток, {} мс)", new Object[]{лучше.дверь().method_23854(), п.двери.size(), п.заливок, п.клеток, String.format(Locale.ROOT, "%.2f", (double)п.нс / (double)1000000.0F)});
         return new class_2338[]{лучше.дверь(), лучше.изнутри()};
      }
   }

   private static boolean тыУ(class_3218 мир, class_2338 дверь) {
      class_243 середина = class_243.method_24955(дверь);

      for(class_1657 ты : мир.method_18456()) {
         if (class_1301.field_6155.test(ты) && ты.method_5805() && Math.abs(ты.method_23318() - середина.field_1351) < (double)2.0F && ты.method_19538().method_1020(середина).method_37267() < (double)2.0F) {
            return true;
         }
      }

      return false;
   }

   private void кДвери(BoryaEntity who) {
      if (!this.опасноДома(who)) {
         class_2680 s = who.method_37908().method_8320(this.дверь);
         if (s.method_26204() instanceof class_2323 && (Boolean)s.method_11654(class_2323.field_10945)) {
            class_1937 var4 = who.method_37908();
            if (var4 instanceof class_3218) {
               class_3218 мир = (class_3218)var4;
               if (тыУ(мир, this.дверь)) {
                  McFriend.LOGGER.info("Боря: ты у двери {} — жду, пока отойдёшь", this.дверь.method_23854());
                  this.ждётУ = this.дверь;
                  this.отДвери(who);
                  this.вДоме(who);
                  return;
               }
            }

            if (this.тиков <= 200 && (!this.закрывает || who.закрываетДверь())) {
               if (!this.закрывает) {
                  this.глядетьНа(who, who.враги().ближний(who, (double)32.0F));
                  boolean уДвери = доДвери(who, this.дверь) <= 1.6;
                  if (!this.идёт(who) || уДвери) {
                     if (!уДвери && доДвери(who, this.дверь) > 2.2) {
                        McFriend.LOGGER.info("Боря: до двери {} не дошёл — сижу дома как есть", this.дверь.method_23854());
                        this.неВышло.add(this.дверь);
                        this.отДвери(who);
                        this.вДоме(who);
                     } else {
                        if (this.идёт(who)) {
                           who.stop();
                        }

                        if (this.глядит != null) {
                           Gaze.отпустить(who, this.глядит);
                           this.глядит = null;
                        }

                        who.закрытьДверь(this.дверь, this.уДвери);
                        this.закрывает = true;
                     }
                  }
               }
            } else {
               McFriend.LOGGER.info("Боря: дверь {} закрыть не вышло — сижу дома как есть", this.дверь.method_23854());
               this.неВышло.add(this.дверь);
               this.отДвери(who);
               this.вДоме(who);
            }
         } else {
            McFriend.LOGGER.info("Боря: дверь {} закрыта — сижу дома", this.дверь.method_23854());
            this.отДвери(who);
            this.вДоме(who);
         }
      }
   }

   private static double доДвери(BoryaEntity who, class_2338 дверь) {
      return who.method_19538().method_1020(class_243.method_24955(дверь)).method_37267();
   }

   private void отДвери(BoryaEntity who) {
      who.неЗакрывать(this.дверь);
      this.дверь = null;
      this.уДвери = null;
      this.закрывает = false;
      this.заливкаВ = 0L;
      this.поиск = null;
   }

   private boolean вНору(BoryaEntity who, class_3218 мир, boolean говорить) {
      if (this.зарыться(who, мир, говорить)) {
         return true;
      } else {
         McFriend.LOGGER.info("Боря: злой нацелился — спрятаться негде, бегу прочь");
         this.прочь(who);
         return false;
      }
   }

   private boolean зарыться(BoryaEntity who, class_3218 мир, boolean говорить) {
      Burrow нора = Burrow.найтиБезДома(who, мир);
      if (нора == null) {
         return false;
      } else {
         McFriend.LOGGER.info("Боря: злой нацелился — прячусь: {}", нора);
         if (говорить) {
            Set<String> метки = new HashSet(Enemies.про(this.моб));
            метки.addAll(небо(who));
            Remark.сказать(who, Lines.БОЙ_НОРА, this, метки);
         }

         this.нора = нора;
         this.нораПодЗемлёй = Where.подЗемлёй(мир, who.method_24515());
         this.наШаг(Шаг.НОРА);
         this.тиков = 0;
         this.изНорыЗабыть();
         who.безЛопаты(true);
         who.удирает(true);
         who.eyes().отпустить();
         return true;
      }
   }

   private void прячется(BoryaEntity who, class_3218 мир) {
      class_1308 нацелился = who.враги().нацелился(who);
      if (нацелился != null && (double)нацелился.method_5739(who) < (double)2.0F && !this.нора.лёг && !this.загнан) {
         this.нора = null;
         this.моб = нацелился;
         if (!this.наСтолб(who, мир, нацелился)) {
            McFriend.LOGGER.info("Боря: прятался — настиг, бегу");
            this.прочь(who);
         }
      } else {
         if (нацелился != null && this.загнан && !this.нора.лёг && (double)нацелился.method_5739(who) < (double)2.0F && this.толкнул < 2 && мир.method_8510() >= this.толкнутьВ) {
            ++this.толкнул;
            this.толкнутьВ = мир.method_8510() + 12L;
            Bunker.оттолкнуть(who, нацелился);
         }

         if (!this.нора.tick(who, мир)) {
            McFriend.LOGGER.info("Боря: спрятаться не вышло — {}", this.нора);
            this.нора = null;
            this.нораСноваВ = мир.method_8510() + 100L;
            this.прочь(who);
         } else {
            if (this.нора.лёг) {
               this.лечь(who);
               if (this.нора.шаг == Burrow.Шаг.ЛЕЖИТ) {
                  if (this.нора.ниша()) {
                     this.нора.лицомКВыходу(who);
                  }

                  this.приТебе = игрок(who, (double)16.0F) != null;
                  this.наШаг(Шаг.В_НОРЕ);
                  this.тиков = 0;
                  this.загнан = false;
                  this.зарылся(who, мир);
               }
            }

         }
      }
   }

   private void зарылся(BoryaEntity who, class_3218 мир) {
      if (this.сказатьЗарылся && !this.зарылсяСказал) {
         this.сказатьЗарылся = false;
         this.зарылсяСказал = true;
         class_1657 кому = мир.method_8604(who.method_23317(), who.method_23318(), who.method_23321(), (double)512.0F, (кто) -> кто.method_5805());
         if (кому != null) {
            кому.method_7353(class_2561.method_43469(who.нораСтоя() ? "mcfriend.box.hid" : "mcfriend.burrow.hid", new Object[]{who.method_31477(), who.method_31478(), who.method_31479()}), false);
         }

      }
   }

   private boolean вКоробку(BoryaEntity who, class_3218 мир, class_1308 от, boolean говорить) {
      Bunker коробка = Bunker.вокруг(who, мир, от);
      if (коробка == null) {
         return false;
      } else {
         if (от != null && (double)от.method_5739(who) < (double)1.5F) {
            if (this.наСтолб(who, мир, от)) {
               return true;
            }

            if (!this.загнан) {
               return false;
            }

            if (this.толкнул < 2 && мир.method_8510() >= this.толкнутьВ) {
               ++this.толкнул;
               this.толкнутьВ = мир.method_8510() + 12L;
               Bunker.оттолкнуть(who, от);
            }
         }

         McFriend.LOGGER.info("Боря: {} в {} бл — окапываюсь в {}", new Object[]{от != null ? от.method_5864().method_5897().getString() : "злых нет", от != null ? String.format(Locale.ROOT, "%.1f", от.method_5739(who)) : "-", коробка.низ.method_23854()});
         if (говорить) {
            Remark.сказать(who, Lines.БОЙ_КОРОБКА, this, от != null ? Enemies.про(от) : Set.of());
         }

         коробка.толкнул = this.толкнул;
         this.коробка = коробка;
         this.нораПодЗемлёй = Where.подЗемлёй(мир, who.method_24515());
         this.нора = null;
         this.моб = от;
         this.сказатьЗарылся = true;
         this.наШаг(Шаг.КОРОБКА);
         this.тиков = 0;
         if (this.идёт(who)) {
            who.stop();
         }

         who.удирает(false);
         who.безЛопаты(false);
         who.eyes().отпустить();
         коробка.держать(who);
         return true;
      }
   }

   private void строитКоробку(BoryaEntity who, class_3218 мир) {
      if (this.коробка.готов()) {
         McFriend.LOGGER.info("Боря: окопался — {} блоков, {}", this.коробка.поставлено.size(), this.коробка.низ.method_23854());
         List<class_2338> ломать = new ArrayList(who.нораОткрыть());
         ломать.addAll(this.коробка.чтоЛомать(who, мир));
         who.нораОткрыть(ломать);
         who.нораСтоя(true);
         this.коробка = null;
         this.загнан = false;
         this.наШаг(Шаг.В_КОРОБКЕ);
         this.тиков = 0;
         this.изНорыЗабыть();
         this.зарылся(who, мир);
      } else if (this.коробка.наМесте(who) && this.коробка.строить(who, мир)) {
         if (this.коробка.ждёт()) {
            class_1308 нацелился = who.враги().нацелился(who);
            if (нацелился != null && who.method_6057(нацелился)) {
               Gaze.глазами(who, (class_1297)нацелился);
            }
         }

      } else {
         McFriend.LOGGER.info("Боря: коробка не вышла — поставил {}", this.коробка.поставлено.size());
         this.толкнул = this.коробка.толкнул;
         this.коробка = null;
         class_1308 нацелился = who.враги().нацелился(who);
         if (нацелился == null || !this.наСтолб(who, мир, нацелился)) {
            this.прочь(who);
         }

      }
   }

   private static boolean злойУКоробки(BoryaEntity who) {
      return who.враги().рядом(who, (double)16.0F);
   }

   private boolean пробита(BoryaEntity who, class_3218 мир) {
      if (who.field_6012 % 10 == 0 && this.дыра(who, мир)) {
         class_1308 от = who.враги().нацелился(who);
         McFriend.LOGGER.info("Боря: коробку пробили");
         if (this.вКоробку(who, мир, от, false)) {
            return true;
         } else {
            who.нораОткрыть(List.of());
            class_1308 кто = от != null ? от : this.моб;
            if (кто != null && кто.method_5805()) {
               this.бежать(who, кто, (class_2960)null);
            } else {
               this.спасся(who);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private boolean дыра(BoryaEntity who, class_3218 мир) {
      for(class_2338 где : who.нораОткрыть()) {
         if (мир.method_8320(где).method_26215()) {
            return true;
         }
      }

      return false;
   }

   private boolean наСтолб(BoryaEntity who, class_3218 мир, class_1308 от) {
      Pillar столб = от instanceof class_1642 ? Pillar.под(who, мир, от) : null;
      if (столб == null) {
         return false;
      } else {
         McFriend.LOGGER.info("Боря: {} в {} бл — ставлю столб в {} блока", new Object[]{от.method_5864().method_5897().getString(), String.format(Locale.ROOT, "%.1f", от.method_5739(who)), столб.высота});
         this.столб = столб;
         this.наШаг(Шаг.СТОЛБ);
         this.тиков = 0;
         if (this.идёт(who)) {
            who.stop();
         }

         who.удирает(false);
         столб.держать(who);
         return true;
      }
   }

   private void строитСтолб(BoryaEntity who, class_3218 мир) {
      if (this.столб.готов()) {
         McFriend.LOGGER.info("Боря: на столбе — сижу, пока не уйдёт");
         if (!this.столб.сказал) {
            this.столб.сказал = true;
            Remark.сказать(who, Lines.БОЙ_НА_СТОЛБЕ, this, Enemies.про(this.моб));
         }

         this.наШаг(Шаг.НА_СТОЛБЕ);
         this.тиков = 0;
      } else if (this.столб.наСтолбе(who) && this.столб.строить(who, мир)) {
         class_1308 внизу = who.враги().нацелился(who);
         if (внизу != null) {
            this.моб = внизу;
            Gaze.глазами(who, (class_1297)внизу);
         }

      } else {
         McFriend.LOGGER.info("Боря: столб не вышел — бегу");
         this.столб = null;
         this.прочь(who);
      }
   }

   private void наСтолбе(BoryaEntity who, class_3218 мир) {
      class_1308 достаёт = Wood.достаёт(who);
      if (this.столб.наСтолбе(who) && достаёт == null) {
         this.столб.держать(who);
         class_1308 внизу = who.враги().нацелился(who);
         if (внизу != null) {
            this.моб = внизу;
            Gaze.глазами(who, (class_1297)внизу);
         } else {
            if (тихоРядом(who) && !злойУСтолба(who)) {
               McFriend.LOGGER.info("Боря: ушёл — слезаю, разбирая столб");
               this.наШаг(Шаг.СЛЕЗАЕТ);
               this.тиков = 0;
            }

         }
      } else {
         McFriend.LOGGER.info("Боря: со столба — {}", достаёт != null ? "достаёт " + достаёт.method_5864().method_5897().getString() : "сбили");
         this.столб = null;
         class_1308 от = достаёт != null ? достаёт : who.враги().нацелился(who);
         if (от != null) {
            this.бежать(who, от, (class_2960)null);
         } else {
            this.спасся(who);
         }

      }
   }

   private static boolean злойУСтолба(BoryaEntity who) {
      for(class_1308 м : who.враги().злые()) {
         if (м.method_5805() && Math.hypot(м.method_23317() - who.method_23317(), м.method_23321() - who.method_23321()) <= (double)4.0F) {
            return true;
         }
      }

      return false;
   }

   private void слезает(BoryaEntity who, class_3218 мир) {
      if (who.враги().нацелился(who) != null) {
         McFriend.LOGGER.info("Боря: слезал — снова нацелился, наверх");
         this.наШаг(Шаг.СТОЛБ);
      } else {
         if (this.столб.разобрать(who, мир)) {
            McFriend.LOGGER.info("Боря: слез, столб разобрал");
            this.столб = null;
            this.спасся(who);
         }

      }
   }

   private void лечь(BoryaEntity who) {
      label27: {
         if (!who.нораСтоя()) {
            if (this.нора != null) {
               if (!this.нора.ниша()) {
                  break label27;
               }
            } else if (!Burrow.вРост(who)) {
               break label27;
            }
         }

         this.лёжа = false;
         if (who.method_41328(class_4050.field_18078)) {
            who.method_18380(class_4050.field_18076);
         }

         class_243 стоя = who.method_18798();
         who.method_18800((double)0.0F, стоя.field_1351, (double)0.0F);
         return;
      }

      this.лёжа = true;
      who.удирает(false);
      if (!who.method_41328(class_4050.field_18078)) {
         who.method_18380(class_4050.field_18078);
      }

      class_243 v = who.method_18798();
      who.method_18800((double)0.0F, v.field_1351, (double)0.0F);
   }

   private void бояться(BoryaEntity who) {
      if (!this.лёжа) {
         who.присесть(true);
      }

      who.осматриваться();
      if (who.field_6012 - this.вНореБыл > 40) {
         McFriend.LOGGER.info("Боря: в норе — {}, голова по сторонам, лицо страх", this.лёжа ? "лёжа" : "присел");
      }

      this.вНореБыл = who.field_6012;
      if (who.field_6012 >= this.сторонаВНореДо || this.сторонаВНореДо - who.field_6012 > 120) {
         float угол = 20.0F + who.method_59922().method_43057() * 40.0F;
         this.сторонаВНоре = this.сторонаВНоре > 0.0F ? -угол : угол;
         float наклон = who.method_59922().method_43057() < 0.3F ? -(5.0F + who.method_59922().method_43057() * 15.0F) : 0.0F;
         this.сторонаВНореДо = who.field_6012 + 40 + who.method_59922().method_43048(61);
         class_243 куда = who.method_33571().method_1019(class_243.method_1030(наклон, who.field_6283 + this.сторонаВНоре).method_1021((double)8.0F));
         who.eyes().смотреть(куда, false);
         who.eyes().выходка(16, (float)(this.сторонаВНореДо - who.field_6012) / 20.0F + 0.5F);
      }
   }

   private boolean ночьДляНоры(class_3218 мир) {
      return мир.method_23886() && мир.method_8407() != class_1267.field_5801 && !this.нораПодЗемлёй;
   }

   private void вНоре(BoryaEntity who, class_3218 мир) {
      this.лечь(who);
      this.бояться(who);
      boolean вКоробке = who.нораСтоя();
      if (!вКоробке || !this.пробита(who, мир)) {
         if (вКоробке || !this.откопали(who, мир)) {
            boolean тихо;
            boolean var10000;
            label86: {
               label85: {
                  тихо = this.тиков >= 10 && тихоУНоры(who) && (!вКоробке || !злойУКоробки(who) && this.тиков >= 100);
                  this.кричатьИзНоры(who, тихо);
                  if (!вКоробке) {
                     if (this.нора != null) {
                        if (this.нора.ниша()) {
                           break label85;
                        }
                     } else if (Burrow.вРост(who)) {
                        break label85;
                     }
                  }

                  var10000 = false;
                  break label86;
               }

               var10000 = true;
            }

            boolean вНише = var10000;
            if ((вКоробке || вНише) && ЗлойВШахте.изКоробкиНаверх(who, мир, тихо)) {
               who.нораОткрыть(List.of());
               this.коробка = null;
               this.нора = null;
               this.лёжа = false;
               who.method_18380(class_4050.field_18076);
               this.кончить(who);
            } else if (!this.ночьДляНоры(мир) || who.вПутиДомой() && !who.ранен()) {
               if (вКоробке) {
                  if (!тихо) {
                     return;
                  }
               } else if (!тихо || who.враги().тихо() < 200L && игрок(who, (double)4.0F) == null) {
                  return;
               }

               this.наШаг(Шаг.ВЫХОДИТ);
               this.тиков = 0;
            } else if ("провожу".equals(who.ответПроводить())) {
               who.ответПроводить("");
               this.сразуИдём = true;
               this.наШаг(Шаг.ВЫКАПЫВАЕТСЯ);
               this.тиков = 0;
            } else {
               if (игрок(who, (double)4.0F) != null && !who.отказалиПроводить() && тихо) {
                  this.наШаг(Шаг.ВЫКАПЫВАЕТСЯ);
                  this.тиков = 0;
               }

            }
         }
      }
   }

   private static Set<class_2338> домРядом(BoryaEntity who, class_3218 мир) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом != null && мир.method_8477(class_2338.method_49637(дом.x(), (double)дом.низ(), дом.z())) ? Burrow.местаДома(who, мир, (double)100.0F) : Set.of();
   }

   private static boolean тихоРядом(BoryaEntity who) {
      Enemies враги = who.враги();
      return враги.нацелился(who) == null && враги.ближний(who, (double)16.0F) == null && враги.тихо() >= 100L;
   }

   private static boolean тихоУНоры(BoryaEntity who) {
      class_1657 ты = игрок(who, (double)7.0F);
      return ты != null ? who.враги().уНоры(who, ты).isEmpty() : тихоРядом(who);
   }

   private boolean откопали(BoryaEntity who, class_3218 мир) {
      class_1657 ты = игрок(who, (double)8.0F);
      if (ты != null && who.field_6012 % 5 == 0) {
         List<class_2338> вход = who.нораВход().isEmpty() ? who.нораОткрыть() : who.нораВход();
         if (вход.stream().noneMatch((где) -> мир.method_8320(где).method_26215())) {
            return false;
         } else {
            McFriend.LOGGER.info("Боря: ты меня откопал");
            List<class_1308> злые = who.враги().уНоры(who, ты);
            if (!злые.isEmpty() && Burrow.вРост(who)) {
               who.нораОткрыть(List.of());
               this.лёжа = false;
               who.method_18380(class_4050.field_18076);
               this.бежать(who, (class_1308)злые.get(0), (class_2960)null);
               return true;
            } else {
               this.наШаг(this.ночьДляНоры(мир) && !who.отказалиПроводить() ? Шаг.ВЫКАПЫВАЕТСЯ : Шаг.ВЫХОДИТ);
               this.тиков = 0;
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private void вылезКТебе(BoryaEntity who, class_3218 мир, class_1657 ты) {
      McFriend.LOGGER.info("Боря: вылез к тебе{}", this.приТебе ? ", зарылся при тебе" : "");
      if (мир.method_8510() - this.кричалТутВ < 100L || !Remark.сказать(who, Lines.БОЙ_ВЫЛЕЗ, this, this.тыПришёл())) {
         who.eyes().выходка(9, 1.0F);
      }

      class_2338 место = Spots.near(who.method_37908(), Spots.of(who.method_37908()), ты.method_24515(), 1, 4, 4, 3, ты.method_24515(), (double)who.method_17682());
      if (место != null && !место.equals(who.method_24515())) {
         this.наШаг(Шаг.ВЫШЕЛ_К_ТЕБЕ);
         this.тиков = 0;
         who.hurry(true);
         if (!this.послать(who, место)) {
            this.кончить(who);
         }

      } else {
         this.кончить(who);
      }
   }

   private Set<String> тыПришёл() {
      return this.приТебе ? Set.of() : Set.of("ты пришёл");
   }

   private void вышелКТебе(BoryaEntity who) {
      if (!this.бежатьЕсли(who)) {
         if (!this.идёт(who) || this.тиков > 100) {
            this.кончить(who);
         }

      }
   }

   private void кричатьИзНоры(BoryaEntity who, boolean тихо) {
      class_1657 ты = игрок(who, (double)16.0F);
      double даль = ты == null ? Double.MAX_VALUE : (double)ты.method_5739(who);
      long сейчас = who.method_37908().method_8510();
      if (даль <= (double)4.0F) {
         this.кНореПодошёл = true;
      }

      if (даль <= (double)7.0F) {
         this.кНореШёл = true;
         if (this.ближеС < 0L) {
            this.ближеС = сейчас;
         }

         if (тихо && !this.крикнулТут && даль > (double)4.0F && сейчас - this.ближеС >= 40L) {
            this.крикнулТут = true;
            this.кричалТутВ = сейчас;
            McFriend.LOGGER.info("Боря: из норы тебе — «я тут»");
            Remark.сказать(who, Lines.БОЙ_Я_ТУТ, this, this.тыПришёл());
         } else if (!тихо && !this.крикнулОнТут && this.тиков >= 10) {
            this.крикнулОнТут = true;
            int злых = who.враги().уНоры(who, ты).size();
            McFriend.LOGGER.info("Боря: из норы тебе — «он ещё тут», злых {}", злых);
            Remark.сказать(who, Lines.БОЙ_ОН_ТУТ, this, Set.of(злых > 1 ? "много злых" : "один злой"));
         }

      } else {
         this.ближеС = -1L;
         if (даль > (double)10.0F && this.кНореШёл) {
            if (!this.кНореПодошёл) {
               McFriend.LOGGER.info("Боря: из норы тебе — «не уходи»");
               Remark.сказать(who, Lines.БОЙ_НЕ_УХОДИ, this);
            }

            this.изНорыЗабыть();
         }

      }
   }

   private void изНорыЗабыть() {
      this.кНореШёл = false;
      this.кНореПодошёл = false;
      this.крикнулТут = false;
      this.крикнулОнТут = false;
      this.ближеС = -1L;
   }

   private boolean домойСам(BoryaEntity who, class_3218 мир) {
      Set<class_2338> места = домРядом(who, мир);
      class_2338 место = Burrow.серединаДома(места);
      if (место == null) {
         return false;
      } else {
         this.дом = места;
         this.самДомой = true;
         this.моб = null;
         this.наШаг(Шаг.ДОМОЙ);
         this.тиков = 0;
         this.комнатаВыбрана = false;
         who.безЛопаты(true);
         who.hurry(true);
         who.догоняет(true);
         who.eyes().отпустить();
         if (this.послать(who, место)) {
            return true;
         } else {
            this.самДомой = false;
            this.вольно(who);
            return false;
         }
      }
   }

   private void выходит(BoryaEntity who, class_3218 мир) {
      if (who.нораСтоя() && who.враги().нацелился(who) != null && this.вКоробку(who, мир, who.враги().нацелился(who), false)) {
         McFriend.LOGGER.info("Боря: выходил из коробки — снова нацелился, закрываюсь");
      } else if (!Burrow.открыть(who, мир, this)) {
         this.лечь(who);
      } else {
         this.лёжа = false;
         who.method_18380(class_4050.field_18076);
         class_1657 ты = игрок(who, (double)7.0F);
         if (ты != null && !тыДрался(ты)) {
            List<class_1308> злые = who.враги().уНоры(who, ты);
            if (!злые.isEmpty()) {
               this.бежать(who, (class_1308)злые.get(0), (class_2960)null);
            } else {
               this.вылезКТебе(who, мир, ты);
            }

         } else {
            this.спасся(who);
         }
      }
   }

   private void прочь(BoryaEntity who) {
      class_1308 стрелок = who.враги().стрелок(who);
      class_2338 укрытие = стрелок != null ? укрытие(who, стрелок) : null;
      if (укрытие != null) {
         McFriend.LOGGER.info("Боря: стреляют — в укрытие {}", укрытие.method_23854());
         Remark.сказать(who, Lines.БОЙ_СТРЕЛЯЕТ, this);
         this.моб = стрелок;
         this.наШаг(Шаг.УКРЫТИЕ);
         this.тиков = 0;
         this.спокойноС = -1L;
         who.безЛопаты(true);
         who.удирает(true);
         this.послать(who, укрытие);
      } else {
         class_1308 от = this.моб != null && this.моб.method_5805() ? this.моб : who.враги().нацелился(who);
         if (от == null) {
            this.кончить(who);
         } else {
            this.моб = от;
            this.наШаг(Шаг.ПРОЧЬ);
            this.тиков = 0;
            class_2338 цель = прочьОт(who, от, (double)14.0F, this.прочьСдвиг);
            who.безЛопаты(true);
            who.удирает(true);
            this.прочьВ = who.method_37908().method_8510();
            if (цель != null) {
               this.загнан = false;
               this.глядетьНа(who, (class_1308)null);
               this.послать(who, цель);
            } else {
               this.некуда(who);
            }

         }
      }
   }

   private void некуда(BoryaEntity who) {
      class_3218 мир = (class_3218)who.method_37908();
      boolean был = this.загнан;
      this.загнан = true;
      this.куда = null;
      if (!this.вКоробку(who, мир, this.моб != null && this.моб.method_5805() ? this.моб : who.враги().нацелился(who), false)) {
         if (мир.method_8510() >= this.нораСноваВ && this.зарыться(who, мир, false)) {
            this.сказатьЗарылся = true;
         } else {
            who.удирает(false);
            if (!был) {
               McFriend.LOGGER.info("Боря: бежать прочь некуда, зарыться негде — стою, гляжу на него");
            }

         }
      }
   }

   private void убегает(BoryaEntity who) {
      long сейчас = who.method_37908().method_8510();
      class_1308 нацелился = who.враги().нацелился(who);
      if (нацелился != null || who.ранен() && who.враги().ближний(who, (double)16.0F) != null) {
         this.спокойноС = -1L;
         if (нацелился == null || !who.method_24828() || !((double)нацелился.method_5739(who) >= (double)8.0F) || !this.вКоробку(who, (class_3218)who.method_37908(), нацелился, true) && !this.наСтолб(who, (class_3218)who.method_37908(), нацелился)) {
            boolean идёт = this.идёт(who);
            boolean думает = идёт && who.getRoute().isEmpty();
            if (идёт && !думает) {
               this.прочьСдвиг = 0;
            }

            class_1308 злой = нацелился != null ? нацелился : who.враги().ближний(who, (double)16.0F);
            boolean вплотную = злой != null && (double)злой.method_5739(who) < (double)4.0F;
            if (!идёт && !this.загнан && вплотную && this.куда != null && who.method_19538().method_1022(class_243.method_24955(this.куда)) > 1.6) {
               this.некуда(who);
               if (this.шаг != Шаг.ПРОЧЬ) {
                  return;
               }
            }

            if (this.загнан && вплотную) {
               if (сейчас - this.прочьВ >= 20L) {
                  this.прочьВ = сейчас;
                  this.некуда(who);
                  if (this.шаг != Шаг.ПРОЧЬ) {
                     return;
                  }
               }

               if (who.method_6057(злой)) {
                  Gaze.глазами(who, (class_1297)злой);
                  this.глядит = злой;
               }

            } else {
               if (!идёт && сейчас - this.прочьВ >= 20L || думает && сейчас - this.прочьВ >= (long)Math.min(80, 10 << this.прочьСдвиг)) {
                  if (думает) {
                     this.прочьСдвиг = (this.прочьСдвиг + 1) % ПРОЧЬ_ВЕЕР.length;
                  }

                  this.моб = нацелился != null ? нацелился : this.моб;
                  this.прочь(who);
               }

            }
         }
      } else {
         if (this.спокойноС < 0L) {
            this.спокойноС = сейчас;
         }

         if (сейчас - this.спокойноС >= (long)спокойно(who)) {
            this.спасся(who);
         }

      }
   }

   private boolean грохнуло(BoryaEntity who, class_3218 мир) {
      long сейчас = мир.method_8510();
      Ears.Звук взрыв = who.уши().найти(сейчас, (з) -> з.это(class_5712.field_28178));
      if (взрыв == null) {
         return false;
      } else {
         boolean знакомый = взрыв.кто() instanceof class_1548 && who.враги().помнит(взрыв.кто().method_5667());
         if (знакомый && !Boom.опасноРядом(who) && !this.claims(who)) {
            McFriend.LOGGER.info("Боря: рванул крипер, больше никого — гляну, где рванул ({})", this.шаг.label);
            class_1657 ты = игрок(who, (double)16.0F);
            if (ты != null) {
               who.послеДраки(ты);
            } else {
               who.пронесло();
            }

            who.враги().забытьДраку();
            this.кончить(who);
            return true;
         } else {
            who.уши().взять(сейчас, (з) -> з == взрыв);
            McFriend.LOGGER.info("Боря: грохнуло в бою — вздрогнул ({})", this.шаг.label);
            Boom.вздрогнутьВБою(who, взрыв.где());
            return false;
         }
      }
   }

   private boolean щитОтКрипера(BoryaEntity who) {
      class_1308 крипер = who.враги().шипит(who, (double)6.0F);
      if (крипер != null) {
         label20: {
            if (крипер instanceof class_1548) {
               class_1548 к = (class_1548)крипер;
               if (Fight.успеет(who, к)) {
                  break label20;
               }
            }

            if (Снаряжение.умеетЩит(who) && who.снаряжение().достатьЩит(who)) {
               if (this.идёт(who)) {
                  who.stop();
               }

               Fear.телом(who, крипер);
               who.eyes().смотреть(крипер);
               who.поднятьЩит();
               return true;
            }
         }
      }

      who.опуститьЩит();
      return false;
   }

   private void отКрипера(BoryaEntity who, class_1308 крипер) {
      McFriend.LOGGER.info("Боря: крипер шипит в {} бл — прочь", String.format(Locale.ROOT, "%.1f", крипер.method_5739(who)));
      this.наШаг(Шаг.ОТ_КРИПЕРА);
      this.моб = крипер;
      this.тиков = 0;
      Remark.сказать(who, Lines.БОЙ_КРИПЕР, this);
      who.безЛопаты(true);
      who.удирает(true);
      who.eyes().отпустить();
      this.отКрипераНоги(who, крипер);
   }

   private void отКрипераНоги(BoryaEntity who, class_1308 крипер) {
      class_2338 цель = прочьОт(who, крипер, (double)11.0F, 0);
      if (цель != null) {
         this.послать(who, цель);
      }

   }

   private void отКрипера(BoryaEntity who) {
      class_1308 крипер = this.моб;
      boolean далеко = крипер == null || !крипер.method_5805() || (double)крипер.method_5739(who) >= (double)8.0F;
      if (!далеко && Enemies.шипит(крипер) && this.тиков <= 120) {
         if (!this.идёт(who) && this.можноСлать(who)) {
            this.отКрипераНоги(who, крипер);
         }

      } else {
         class_1308 нацелился = who.враги().нацелился(who);
         if (нацелился != null && нацелился != крипер) {
            this.бежать(who, нацелился, (class_2960)null);
         } else if (крипер != null && крипер.method_5805() && Threat.наКого(крипер) == who && !далеко) {
            this.бежать(who, крипер, (class_2960)null);
         } else {
            this.спасся(who);
         }

      }
   }

   static class_1308 вызыватель(BoryaEntity who) {
      class_1308 ближний = null;
      double ближе = Double.MAX_VALUE;

      for(class_1564 м : who.method_37908().method_8390(class_1564.class, who.method_5829().method_1014((double)22.0F), (мx) -> мx.method_5805() && мx.method_5968() != null)) {
         double д = (double)м.method_5739(who);
         if (д <= (double)22.0F && д < ближе && !Fight.возьмётся(who, м)) {
            ближний = м;
            ближе = д;
         }
      }

      return ближний;
   }

   private void отВызывателя(BoryaEntity who, class_1308 м) {
      if (this.шаг != Шаг.ОТ_ВЫЗЫВАТЕЛЯ) {
         this.отВызывателяДаль = (double)26.0F;
         this.отВызывателяУдар = who.method_6117();
         McFriend.LOGGER.info("Боря: вызыватель в {} бл — отхожу от клыков", String.format(Locale.ROOT, "%.1f", м.method_5739(who)));
      }

      this.наШаг(Шаг.ОТ_ВЫЗЫВАТЕЛЯ);
      this.моб = м;
      this.тиков = 0;
      who.удирает(true);
      who.eyes().отпустить();
      this.отВызывателяНоги(who, м);
   }

   private void отВызывателяНоги(BoryaEntity who, class_1308 м) {
      double ещё = Math.max((double)4.0F, this.отВызывателяДаль - (double)м.method_5739(who) + (double)2.0F);
      class_2338 цель = прочьОт(who, м, ещё, 0);
      if (цель != null) {
         this.послать(who, цель);
      }

   }

   private void отходитОтВызывателя(BoryaEntity who) {
      Enemies враги = who.враги();
      class_1308 крипер = враги.шипит(who, (double)8.0F);
      if (крипер != null) {
         this.отКрипера(who, крипер);
      } else {
         class_1308 другой = вызыватель(who);
         if (другой != null) {
            this.моб = другой;
         }

         class_1308 м = this.моб;
         if (м instanceof class_1564) {
            class_1564 вызыватель = (class_1564)м;
            if (вызыватель.method_5805() && вызыватель.method_37908() == who.method_37908() && !((double)вызыватель.method_5739(who) > (double)48.0F) && (вызыватель.method_5968() != null || !((double)вызыватель.method_5739(who) > (double)22.0F))) {
               if (who.method_6117() != this.отВызывателяУдар && who.method_6065() instanceof class_1564) {
                  this.отВызывателяУдар = who.method_6117();
                  this.отВызывателяДаль = Math.min((double)42.0F, this.отВызывателяДаль + (double)8.0F);
                  McFriend.LOGGER.info("Боря: клыки задели и тут — отхожу дальше, на {} бл", (int)this.отВызывателяДаль);
                  who.удирает(true);
                  this.отВызывателяНоги(who, вызыватель);
                  return;
               }

               if ((double)вызыватель.method_5739(who) >= this.отВызывателяДаль - (double)2.0F) {
                  if (this.идёт(who)) {
                     who.stop();
                  }

                  who.удирает(false);
                  who.eyes().смотреть(вызыватель);
                  return;
               }

               if (!this.идёт(who) && this.можноСлать(who)) {
                  who.удирает(true);
                  this.отВызывателяНоги(who, вызыватель);
               }

               return;
            }
         }

         McFriend.LOGGER.info("Боря: вызывателя не стало — дальше как было");
         who.удирает(false);
         this.кончить(who);
      }
   }

   static class_2338 прочьОт(BoryaEntity who, class_1308 от, double даль, int сдвиг) {
      double dx = who.method_23317() - от.method_23317();
      double dz = who.method_23321() - от.method_23321();
      double угол = Math.hypot(dx, dz) < 0.01 ? who.method_59922().method_43058() * Math.PI * (double)2.0F : Math.atan2(dz, dx);

      for(double сколько : new double[]{даль, даль * 0.7}) {
         for(int i = сдвиг; i < ПРОЧЬ_ВЕЕР.length; ++i) {
            double куда = угол + ПРОЧЬ_ВЕЕР[i];
            int x = class_3532.method_15357(who.method_23317() + Math.cos(куда) * сколько);
            int z = class_3532.method_15357(who.method_23321() + Math.sin(куда) * сколько);
            class_2338 клетка = Spots.ground(who.method_37908(), x, z, who.method_31478(), 8, 8, (double)who.method_17682());
            if (клетка != null && class_243.method_24955(клетка).method_1022(от.method_19538()) >= сколько - (double)1.0F) {
               return клетка;
            }
         }
      }

      return null;
   }

   private static class_2338 укрытие(BoryaEntity who, class_1308 стрелок) {
      class_2338 лучше = null;
      double ближе = Double.MAX_VALUE;
      class_243 глаза = стрелок.method_33571();

      for(int dx = -10; dx <= 10; ++dx) {
         for(int dz = -10; dz <= 10; ++dz) {
            double даль = (double)(dx * dx + dz * dz);
            if (!(даль > (double)100.0F) && !(даль >= ближе)) {
               class_2338 клетка = Spots.ground(who.method_37908(), who.method_31477() + dx, who.method_31479() + dz, who.method_31478(), 3, 3, (double)who.method_17682());
               if (клетка != null && !(class_243.method_24955(клетка).method_1022(стрелок.method_19538()) < (double)4.0F)) {
                  class_243 низ = class_243.method_24955(клетка);
                  if (закрыто(who, глаза, низ.method_1031((double)0.0F, (double)who.method_5751(), (double)0.0F), стрелок) && закрыто(who, глаза, низ.method_1031((double)0.0F, (double)who.method_17682() * (double)0.5F, (double)0.0F), стрелок)) {
                     ближе = даль;
                     лучше = клетка;
                  }
               }
            }
         }
      }

      return лучше;
   }

   private static boolean закрыто(BoryaEntity who, class_243 от, class_243 до, class_1308 стрелок) {
      return who.method_37908().method_17742(new class_3959(от, до, class_3960.field_17558, class_242.field_1348, стрелок)).method_17783() != class_240.field_1333;
   }

   private void вУкрытии(BoryaEntity who) {
      long сейчас = who.method_37908().method_8510();
      class_1308 стрелок = who.враги().стрелок(who);
      class_1308 нацелился = who.враги().нацелился(who);
      if (нацелился != null && (double)нацелился.method_5739(who) < (double)3.0F) {
         this.моб = нацелился;
         this.прочь(who);
      } else if (стрелок == null && нацелился == null) {
         if (this.спокойноС < 0L) {
            this.спокойноС = сейчас;
         }

         if (сейчас - this.спокойноС >= (long)спокойно(who)) {
            this.спасся(who);
         }

      } else {
         this.спокойноС = -1L;
         if (стрелок != null && !this.идёт(who) && this.тиков % 20 == 0) {
            class_2338 другое = укрытие(who, стрелок);
            if (другое != null && !другое.equals(this.куда)) {
               who.удирает(true);
               this.послать(who, другое);
            }
         }

         if (!this.идёт(who)) {
            who.удирает(false);
            this.глядетьНа(who, стрелок != null ? стрелок : нацелился);
         }

      }
   }

   private void выкапывается(BoryaEntity who, class_3218 мир) {
      if (!Burrow.открыть(who, мир, this)) {
         this.лечь(who);
      } else {
         this.лёжа = false;
         who.method_18380(class_4050.field_18076);
         if (this.сразуИдём) {
            this.сразуИдём = false;
            who.проводить(BoryaEntity.Проводить.ПРОВОЖАЮТ);
            McFriend.LOGGER.info("Боря: позвал колесом у норы — выкопался, идём");
            Remark.сказать(who, Lines.БОЙ_ПОШЛИ, this);
            this.проводыНачались(who);
            this.провожают(who);
         } else {
            class_1657 рядом = игрок(who, (double)7.0F);
            if (who.switched("ходить за мной") && рядом != null) {
               this.вылезКТебе(who, мир, рядом);
            } else if (доДома(who) <= домСам && this.домойСам(who, мир)) {
               McFriend.LOGGER.info("Боря: ночью в норе — ты пришёл, дом близко, бегу домой сам");
               Remark.сказать(who, Lines.БОЙ_ИЗ_НОРЫ_ДОМОЙ, this);
            } else {
               who.проводить(BoryaEntity.Проводить.ПРОСИТ);
               this.наШаг(Шаг.ПРОСИТ);
               this.тиков = 0;
               McFriend.LOGGER.info("Боря: ночью в норе — ты пришёл, выкопался, прошу {}", who.дом().дом() != null ? "проводить" : "с тобой");
               if (!who.бросили() || !Remark.сказать(who, Lines.БОЙ_БРОСИЛ, this)) {
                  Remark.сказать(who, who.дом().дом() != null ? Lines.БОЙ_ПРОВОДИ : Lines.БОЙ_С_ТОБОЙ, this);
               }

            }
         }
      }
   }

   private void просит(BoryaEntity who, class_3218 мир) {
      if (this.бежатьЕсли(who)) {
         this.проситьСнова = true;
      } else if (!мир.method_23886() || !никогоВИгре(мир)) {
         class_1657 ты = игрок(who, (double)24.0F);
         if (мир.method_23886() && ты != null) {
            Gaze.глазами(who, (class_1297)ты);
            String ответ = who.ответПроводить();
            if ("провожу".equals(ответ)) {
               who.проводить(BoryaEntity.Проводить.ПРОВОЖАЮТ);
               McFriend.LOGGER.info("Боря: «Провожу» — идём домой");
               Remark.сказать(who, Lines.БОЙ_ПОШЛИ, this);
               this.проводыНачались(who);
               this.провожают(who);
            } else if ("не_провожу".equals(ответ)) {
               who.проводить(BoryaEntity.Проводить.НЕТ);
               who.отказалиПроводить(true);
               McFriend.LOGGER.info("Боря: «Нет» — зарываюсь обратно до утра");
               Remark.сказать(who, Lines.БОЙ_НЕ_ПРОВОДИЛ, this);
               this.вНору(who, мир, false);
            }

         } else {
            who.проводить(BoryaEntity.Проводить.НЕТ);
            if (мир.method_23886()) {
               McFriend.LOGGER.info("Боря: ты ушёл, не ответив — зарываюсь обратно");
               this.вНору(who, мир, false);
            } else {
               this.кончить(who);
            }

         }
      }
   }

   public static boolean вНоре(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.В_НОРЕ || дело.шаг == Шаг.В_КОРОБКЕ) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   private void проводыНачались(BoryaEntity who) {
      this.доДомаВНачале = доДома(who);
      this.неТудаСказал = false;
      this.проводыС = who.method_37908().method_8510();
   }

   private static double доДома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом == null ? Double.MAX_VALUE : Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z());
   }

   private static boolean домЦел(HomeMemory.Дом дом) {
      return дом != null && (дом.вероятность() > (double)0.0F || дом.ночует());
   }

   private void освежитьДом(BoryaEntity who, class_3218 мир) {
      HomeMemory.Дом д = who.дом().дом();
      if (д != this.домПроводов) {
         boolean былПуст = this.дом.isEmpty();
         this.домПроводов = д;
         this.дом = домЦел(д) ? Burrow.местаДома(who, мир, Double.MAX_VALUE) : Set.of();
         if (былПуст && !this.дом.isEmpty()) {
            this.доДомаВНачале = доДома(who);
            this.неТудаСказал = false;
            McFriend.LOGGER.info("Боря: провожаешь — дом появился, мест {}", this.дом.size());
         } else if (!былПуст && this.дом.isEmpty()) {
            McFriend.LOGGER.info("Боря: провожаешь — дома больше нет, иду с тобой дальше");
         }

      }
   }

   private boolean домСтоит(BoryaEntity who, class_3218 мир) {
      class_1657 var4 = игрок(who, (double)64.0F);
      if (var4 instanceof class_3222 ты) {
         who.дом().проверить(who, ты);
      }

      this.освежитьДом(who, мир);
      return !this.дом.isEmpty();
   }

   private void провожают(BoryaEntity who) {
      class_3218 мир = (class_3218)who.method_37908();
      this.домПроводов = who.дом().дом();
      this.дом = домЦел(this.домПроводов) ? Burrow.местаДома(who, мир, Double.MAX_VALUE) : Set.of();
      this.наШаг(Шаг.ПРОВОЖАЮТ);
      this.тиков = 0;
      this.куда = null;
      this.провожуБыл = null;
      this.провожуШёл = null;
      if (this.доДомаВНачале < (double)0.0F) {
         this.проводыНачались(who);
      }

      this.вольно(who);
   }

   private void провожаешь(BoryaEntity who, class_3218 мир) {
      if (!this.бежатьЕсли(who)) {
         if (Sleep.тыЛёг(мир, who)) {
            this.проводыКончились(who);
            McFriend.LOGGER.info("Боря: провожал — ты лёг, ложусь и я");
            who.бросили(false);
            this.кончить(who);
         } else {
            this.освежитьДом(who, мир);
            if (this.дом.contains(who.method_24515()) && this.домСтоит(who, мир) && this.дом.contains(who.method_24515())) {
               this.проводыКончились(who);
               McFriend.LOGGER.info("Боря: проводил — дома");
               who.бросили(false);
               Remark.сказать(who, Lines.БОЙ_ДОШЛИ, this);
               this.кончить(who);
            } else if (!мир.method_23886()) {
               this.проводыКончились(who);
               McFriend.LOGGER.info("Боря: провожал — утро, дальше сам");
               who.бросили(false);
               Remark.сказать(who, Lines.БОЙ_УТРО, this, небо(who));
               this.кончить(who);
            } else if (!никогоВИгре(мир)) {
               class_1657 ты = игрок(who, (double)64.0F);
               if (ты != null && !((double)ты.method_5739(who) > (double)24.0F)) {
                  if (!this.дом.isEmpty() && доДома(who) <= домСамПроводы && тихоРядом(who) && this.домСтоит(who, мир) && this.домойСам(who, мир)) {
                     this.проводыКончились(who);
                     McFriend.LOGGER.info("Боря: провожал — дом рядом, дальше сам");
                     Remark.сказать(who, Lines.БОЙ_ДАЛЬШЕ_САМ, this);
                  } else {
                     if (!this.неТудаСказал && !this.дом.isEmpty() && доДома(who) >= this.доДомаВНачале + (double)16.0F) {
                        this.неТудаСказал = true;
                        McFriend.LOGGER.info("Боря: провожаешь не к дому — спрашиваю");
                        Remark.сказать(who, Lines.БОЙ_НЕ_ТУДА, this);
                     }

                     if (who.method_37908().method_8510() - this.проводыС >= 600L) {
                        Remark.сказать(who, Lines.БОЙ_ПО_ДОРОГЕ, this, небо(who));
                     }

                     Enemies враги = who.враги();
                     class_1308 новый = враги.новый(who);
                     if (новый != null) {
                        враги.заметил(новый);
                        вздрогнуть(who, новый);
                        if (!Постройки.заметил(who, новый, this)) {
                           Remark.сказать(who, Lines.БОЙ_ЗАМЕТИЛ, this, заметилМетки(who, новый));
                        }
                     }

                     class_1308 отКого = пятиться(who);
                     if (отКого != null) {
                        McFriend.LOGGER.info("Боря: провожаешь — злой рядом, пячусь, как без проводов");
                        this.пятиться(who, отКого);
                     } else {
                        if (who.method_5799() && !Tiredness.устал(who)) {
                           who.вплавьДо(who.method_37908().method_8510() + 40L);
                        }

                        if (this.тиков % 5 == 0 && (this.можноСлать(who) || this.идёт(who))) {
                           long сейчас = who.method_37908().method_8510();
                           class_243 тыСейчас = ты.method_19538();
                           boolean стоишь = true;
                           if (this.провожуБыл != null && сейчас > this.провожуБылВ) {
                              double шёл = Math.hypot(тыСейчас.field_1352 - this.провожуБыл.field_1352, тыСейчас.field_1350 - this.провожуБыл.field_1350);
                              if (шёл / (double)(сейчас - this.провожуБылВ) >= 0.04) {
                                 стоишь = false;
                                 this.провожуШёл = new class_243(тыСейчас.field_1352 - this.провожуБыл.field_1352, (double)0.0F, тыСейчас.field_1350 - this.провожуБыл.field_1350);
                              }
                           }

                           this.провожуБыл = тыСейчас;
                           this.провожуБылВ = сейчас;
                           if (!стоишь || !((double)who.method_5739(ты) <= (double)3.0F)) {
                              class_2338 место = рядомСТобой(who, ты, (double)2.0F, стоишь ? null : this.провожуШёл);
                              if (место != null) {
                                 boolean уехало = this.куда == null || место.method_10262(this.куда) > (double)2.25F;
                                 boolean встал = !this.идёт(who) && who.method_19538().method_1022(class_243.method_24955(место)) > 1.2;
                                 if ((уехало || встал) && this.можноСлать(who)) {
                                    who.hurry(true);
                                    who.догоняет(ты.method_5624() || (double)who.method_5739(ты) > (double)6.0F);
                                    who.eyes().отпустить();
                                    this.послать(who, место);
                                 }

                              }
                           }
                        }
                     }
                  }
               } else {
                  this.проводыКончились(who);
                  McFriend.LOGGER.info("Боря: провожал — ты ушёл, не успел; зарываюсь");
                  class_1657 далеко = мир.method_8604(who.method_23317(), who.method_23318(), who.method_23321(), (double)512.0F, class_1301.field_6155);
                  if (далеко != null) {
                     далеко.method_7353(class_2561.method_43469("mcfriend.escort.lost", new Object[]{who.method_31477(), who.method_31478(), who.method_31479()}), false);
                     who.бросили(далеко.method_5805());
                  }

                  this.вНору(who, мир, false);
               }
            }
         }
      }
   }

   private static Set<String> небо(BoryaEntity who) {
      Set<String> метки = new HashSet();
      if (!who.method_37908().method_8419() && !who.method_37908().method_8546()) {
         метки.add("ясно");
      }

      метки.add(who.method_37908().method_8311(class_2338.method_49638(who.method_33571())) ? "не под крышей" : "под крышей");
      return метки;
   }

   private static Set<String> заметилМетки(BoryaEntity who, class_1308 м) {
      Set<String> метки = new HashSet(Enemies.про(м));
      if (доДома(who) <= (double)24.0F) {
         метки.add("у дома");
      }

      метки.add(Уверенность.тонДоДраки(who, м));
      return метки;
   }

   private void проводыКончились(BoryaEntity who) {
      who.проводить(BoryaEntity.Проводить.НЕТ);
      this.доДомаВНачале = (double)-1.0F;
      this.неТудаСказал = false;
   }

   private static class_2338 рядомСТобой(BoryaEntity who, class_1657 ты, double сбоку) {
      class_243 взгляд = ты.method_5828(1.0F);
      if (Math.hypot(взгляд.field_1352, взгляд.field_1350) < 0.01) {
         взгляд = new class_243(who.method_23317() - ты.method_23317(), (double)0.0F, who.method_23321() - ты.method_23321());
      }

      return рядомСТобой(who, ты, сбоку, взгляд);
   }

   private static class_2338 рядомСТобой(BoryaEntity who, class_1657 ты, double сбоку, class_243 ход) {
      double вx = ход == null ? (double)0.0F : ход.field_1352;
      double вz = ход == null ? (double)0.0F : ход.field_1350;
      double длина = Math.hypot(вx, вz);
      double бx;
      double бz;
      if (длина < 0.01) {
         double кнего = Math.max(0.01, Math.hypot(who.method_23317() - ты.method_23317(), who.method_23321() - ты.method_23321()));
         бx = (who.method_23317() - ты.method_23317()) / кнего;
         бz = (who.method_23321() - ты.method_23321()) / кнего;
      } else {
         бx = -вz / длина;
         бz = вx / длина;
         if (бx * (who.method_23317() - ты.method_23317()) + бz * (who.method_23321() - ты.method_23321()) < (double)0.0F) {
            бx = -бx;
            бz = -бz;
         }
      }

      int x = class_3532.method_15357(ты.method_23317() + бx * сбоку);
      int z = class_3532.method_15357(ты.method_23321() + бz * сбоку);
      class_2338 плечом = Spots.ground(who.method_37908(), x, z, ты.method_31478(), 3, 3, (double)who.method_17682());
      if (плечом != null) {
         return плечом;
      } else {
         class_2338 рядом = Spots.near(who.method_37908(), Spots.of(who.method_37908()), ты.method_24515(), 2, 4, 4, 3, who.method_24515(), (double)who.method_17682());
         if (рядом != null) {
            return рядом;
         } else {
            class_2338 ноги = ты.method_24515();

            for(class_2338 вода : List.of(ноги, ноги.method_10074())) {
               if (Terrain.wet(who.method_37908().method_8320(вода))) {
                  class_2338 верх;
                  for(верх = вода; Terrain.wet(who.method_37908().method_8320(верх.method_10084())); верх = верх.method_10084()) {
                  }

                  return верх;
               }
            }

            return null;
         }
      }
   }

   private void спасся(BoryaEntity who) {
      McFriend.LOGGER.info("Боря: опасность кончилась ({})", this.шаг.label);
      class_1657 ты = игрок(who, (double)16.0F);
      if (ты != null && тыДрался(ты)) {
         who.послеДраки(ты);
         who.враги().забытьДраку();
      } else if (!Remark.сказать(who, Lines.БОЙ_СПАССЯ, this)) {
         who.eyes().выходка(9, 1.0F);
      }

      this.кончить(who);
   }

   static boolean тыДрался(class_1657 ты) {
      return ты.method_6052() instanceof class_1569 && ты.field_6012 - ты.method_6083() <= 100;
   }

   private static boolean никогоВИгре(class_3218 мир) {
      return мир.method_8503().method_3760().method_14574() == 0;
   }

   static class_1657 игрок(BoryaEntity who, double даль) {
      return who.шахта().тыНедоступен() ? null : who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), даль, (кто) -> class_1301.field_6155.test(кто) && кто.method_5805());
   }

   static boolean рядомСТобой(BoryaEntity who) {
      return игрок(who, (double)8.0F) != null;
   }

   static {
      СЛЫШИТ_НА_БЕГУ = EnumSet.of(Шаг.К_ТЕБЕ, Шаг.ЗА_СПИНОЙ, Шаг.ДОМОЙ, Шаг.НОРА, Шаг.ПРОЧЬ);
      ПРЯЧЕТСЯ = EnumSet.of(Шаг.ПЯТИТСЯ, Шаг.К_ТЕБЕ, Шаг.ЗА_СПИНОЙ, Шаг.ДОМОЙ, Шаг.ДОМА, Шаг.ДВЕРЬ, Шаг.В_КОМНАТУ, Шаг.НОРА, Шаг.СТОЛБ, Шаг.НА_СТОЛБЕ, Шаг.КОРОБКА, Шаг.В_КОРОБКЕ, Шаг.В_НОРЕ, Шаг.ПРОЧЬ, Шаг.ОТ_КРИПЕРА, Шаг.УКРЫТИЕ, Шаг.ОТ_ВЫЗЫВАТЕЛЯ);
      ИЩЕТ = new class_2338[0];
   }

   static enum Шаг {
      ГЛЯДИТ("заметил злого"),
      ОГЛЯДЫВАЕТСЯ("оглянулся на звук"),
      ПЯТИТСЯ("пятится от злого"),
      К_ТЕБЕ("бежит к тебе"),
      ЗА_СПИНОЙ("у тебя за спиной"),
      ДОМОЙ("бежит домой"),
      ДОМА("прячется дома"),
      ДВЕРЬ("закрывает дверь"),
      В_КОМНАТУ("прячется в другой комнате"),
      НОРА("прячется в нору"),
      СТОЛБ("лезет на столб"),
      НА_СТОЛБЕ("сидит на столбе"),
      СЛЕЗАЕТ("слезает со столба"),
      КОРОБКА("окапывается"),
      В_КОРОБКЕ("сидит в коробке"),
      В_НОРЕ("сидит в норе"),
      ВЫХОДИТ("выходит из норы"),
      ПРОЧЬ("убегает"),
      ОТ_КРИПЕРА("убегает от крипера"),
      УКРЫТИЕ("прячется от стрел"),
      ВЫКАПЫВАЕТСЯ("выкапывается к тебе"),
      ВЫШЕЛ_К_ТЕБЕ("вылез, идёт к тебе"),
      ПРОСИТ("просит проводить до дома"),
      ПРОВОЖАЮТ("идёт домой с тобой"),
      ОТ_ВЫЗЫВАТЕЛЯ("отходит от вызывателя"),
      НЕТ("");

      final String label;

      private Шаг(String label) {
         this.label = label;
      }

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{ГЛЯДИТ, ОГЛЯДЫВАЕТСЯ, ПЯТИТСЯ, К_ТЕБЕ, ЗА_СПИНОЙ, ДОМОЙ, ДОМА, ДВЕРЬ, В_КОМНАТУ, НОРА, СТОЛБ, НА_СТОЛБЕ, СЛЕЗАЕТ, КОРОБКА, В_КОРОБКЕ, В_НОРЕ, ВЫХОДИТ, ПРОЧЬ, ОТ_КРИПЕРА, УКРЫТИЕ, ВЫКАПЫВАЕТСЯ, ВЫШЕЛ_К_ТЕБЕ, ПРОСИТ, ПРОВОЖАЮТ, ОТ_ВЫЗЫВАТЕЛЯ, НЕТ};
      }
   }

   private static final class Поиск {
      final List<class_1308> злые = new ArrayList();
      final List<class_2338> где = new ArrayList();
      final Set<class_2338> мимо;
      final List<Breach.Итог> двери = new ArrayList();
      int падение = 3;
      int заливок;
      int клеток;
      long нс;

      Поиск(BoryaEntity who, Set<class_2338> неВышло) {
         this.мимо = new HashSet(неВышло);

         for(class_1308 м : who.враги().злые()) {
            if (м.method_5805() && who.враги().знает(м)) {
               this.злые.add(м);
               this.где.add(м.method_24515());
               this.падение = Math.max(this.падение, м.method_5850());
            }
         }

      }

      void учесть(class_1308 м) {
         if (!this.злые.contains(м)) {
            this.злые.add(м);
            this.где.add(м.method_24515());
            this.падение = Math.max(this.падение, м.method_5850());
         }

      }
   }
}
