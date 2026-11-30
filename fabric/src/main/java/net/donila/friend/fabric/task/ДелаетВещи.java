package net.donila.friend.fabric.task;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.*;
import net.donila.friend.wood.Request;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2609;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3965;

public final class ДелаетВещи implements Task, Мастерит {
   static final int RANK = 1;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
   static final int У_СУНДУКА = 10;
   static final int ДОЙТИ = 1200;
   static final int ЖДАТЬ_ОТВЕТ = 1200;
   static final double К_ТЕБЕ = (double)3.5F;
   private Шаг решено;
   private Шаг шаг;
   private boolean кончил;
   private class_2338 сундук;
   private ДеревянныеВещи.Вещь вещь;
   private ДеревянныеВещи.Ступень ступень;
   private class_2338 верстак;
   private boolean временный;
   private final List<ДеревянныеВещи.Заказ> делать = new ArrayList();
   private int камняНадо;
   private Мастерская мастерская;
   private final List<ЖелезныеВещи.Доспех> доспехи = new ArrayList();
   private Плавильня плавильня;
   private class_2338 печка;
   private int железаНадо;
   private boolean ставитПечку;
   private boolean просилВернуть;
   private boolean сказалСломал;
   private Ставит ставит;
   private class_2338 куда;
   private boolean уТебя;
   private long ждётДо;
   private class_1657 ты;
   private int trip = -1;
   private class_2338 послан;
   private long идтиНеРаньше;
   private int неВышло;
   private long шагС;
   private boolean уСундука;
   private class_2338 открыт;
   private long паузаДо;
   private boolean переложил;
   private class_243 тыСтоял;
   static final double ТЫ_СДВИНУЛСЯ = (double)3.0F;

   public String name() {
      if (this.шаг == null) {
         return "делает себе вещи";
      } else {
         String var10000;
         switch (this.шаг.ordinal()) {
            case 0 -> var10000 = "берёт инструмент из сундука";
            case 1 -> var10000 = "берёт дерево из сундука";
            case 2 -> var10000 = "ставит верстак";
            case 3 -> var10000 = this.мастерская != null && this.мастерская.сейчас() != null ? this.мастерская.сейчас().дело() : "делает себе вещи";
            case 4 -> var10000 = "кладёт дерево в сундук";
            case 5 -> var10000 = "идёт за деревом";
            case 6 -> var10000 = "просит дерево";
            case 7 -> var10000 = "забирает свой верстак";
            case 8 -> var10000 = "берёт булыжник из сундука";
            case 9 -> var10000 = "просит булыжник";
            case 10 -> var10000 = "делает себе вещи";
            case 11 -> var10000 = "идёт за камнем";
            case 12 -> var10000 = "берёт железо из сундука";
            case 13 -> var10000 = "берёт топливо из сундука";
            case 14 -> var10000 = "просит железо";
            case 15 -> var10000 = "ставит печку";
            case 16 -> var10000 = "плавит железо";
            case 17 -> var10000 = "просит вернуть";
            case 18 -> var10000 = "подбирает своё у печки";
            case 19 -> var10000 = "забирает свою печку";
            case 20 -> var10000 = "просит булыжник";
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      }
   }

   public class_1799 мастерит() {
      return this.шаг == Шаг.ДЕЛАЕТ && this.мастерская != null ? this.мастерская.мастерит() : class_1799.field_8037;
   }

   static boolean делаетРядомСТобой(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof ДелаетВещи д) {
         if (д.тыСтоял != null) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   static boolean тыУшёл(BoryaEntity who) {
      Task var2 = who.tasks().current();
      if (var2 instanceof ДелаетВещи д) {
         if (д.тыСтоял != null) {
            class_1657 ты = ДеревянныеВещи.тыРядом(who);
            return ты == null || ты.method_19538().method_1022(д.тыСтоял) > (double)3.0F;
         }
      }

      return false;
   }

   public String doing() {
      String var10000 = this.шаг == null ? "" : this.шаг.name().toLowerCase();
      return var10000 + (this.делать.isEmpty() ? "" : " " + String.valueOf(this.делать)) + (this.доспехи.isEmpty() ? "" : " " + String.valueOf(this.доспехи)) + (this.ставит == null ? "" : ", верстак: " + this.ставит.name().toLowerCase());
   }

   public int rank() {
      return 1;
   }

   public boolean claims(BoryaEntity who) {
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         if (ДеревянныеВещи.добыча() && !who.ordered() && !who.method_6113() && !who.method_5799() && !who.вОбмороке() && (!who.злится() || who.злитсяЗаПечку()) && who.дрова() == null) {
            Task сейчас = who.tasks().current();
            if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle) && !(сейчас instanceof УВхода)) {
               return false;
            }

            if (who.field_6012 % 40 != 0) {
               return false;
            }

            this.решено = this.решить(who, мир);
            return this.решено != null;
         }
      }

      return false;
   }

   private Шаг решить(BoryaEntity who, class_3218 мир) {
      ЗапасДерева з = who.запасДерева();
      HomeMemory.Дом дом = who.дом().дом();
      List<ДеревянныеВещи.Заказ> нужны = ДеревянныеВещи.нужны(who);
      this.делать.clear();
      this.сундук = null;
      this.вещь = null;
      this.ступень = null;
      this.верстак = null;
      this.камняНадо = 0;
      this.доспехи.clear();
      this.печка = null;
      this.железаНадо = 0;
      ЖелезныеВещи.Расклад жр = null;
      if (ЖелезныеВещи.делает()) {
         who.запасЖелеза().пересчитать();
         жр = who.запасЖелеза().расклад(who, мир);
         Шаг срочно = this.железоСрочно(who, мир);
         if (срочно != null) {
            return срочно;
         }
      }

      class_2338 уличный = з.уличныйВерстак();
      if (уличный != null) {
         if (мир.method_8477(уличный) && мир.method_8320(уличный).method_27852(class_2246.field_9980)) {
            if ((дом == null || верстакДома(who, мир, дом, уличный)) && уличный.method_10262(who.method_24515()) <= (double)1024.0F) {
               this.верстак = уличный;
               return Шаг.УЛИЧНЫЙ;
            }
         } else {
            з.уличныйВерстак((class_2338)null);
         }
      }

      if (дом == null && ДеревянныеВещи.тыРядом(who) == null) {
         return null;
      } else {
         ДеревянныеВещи.Дерево вМешке = ДеревянныеВещи.вМешке(who);
         if (нужны.isEmpty()) {
            Шаг железный = жр == null ? null : this.железо(who, мир, жр, дом);
            if (железный != null) {
               return железный;
            } else if (жр != null && !жр.доспехиСейчас.isEmpty()) {
               this.доспехи.addAll(жр.доспехиСейчас);
               return this.дерево(who, мир, з, дом, вМешке);
            } else if (!ДеревянныеВещи.наборПолон(who)) {
               return вМешке.вДосках() >= ДеревянныеВещи.досокНаНабор(who) ? Шаг.НАБОР : this.дерево(who, мир, з, дом, вМешке);
            } else if (дом != null && who.запасБлоков().уСвоегоДома(who) && лишнееДерево(who) > 0) {
               this.сундук = ДеревянныеВещи.сундукКуда(who, мир, ДеревянныеВещи::дерево);
               return this.сундук != null ? Шаг.ЛИШНЕЕ : null;
            } else {
               return жр == null ? null : this.железоПотом(who, мир, жр, дом);
            }
         } else {
            if (дом != null) {
               for(ДеревянныеВещи.Заказ з1 : нужны) {
                  ДеревянныеВещи.Вещь в = з1.вещь();
                  List<class_1799> мои = ДеревянныеВещи.мои(who, в);

                  for(class_2338 p : ДеревянныеВещи.сундукиДома(who, мир)) {
                     class_1263 ящик = Box.at(мир, p);
                     if (ящик != null && !ДеревянныеВещи.готоваяВ(ящик, в, мои, з1.ступень()).method_7960()) {
                        this.сундук = p;
                        this.вещь = в;
                        this.ступень = з1.ступень();
                        return Шаг.ГОТОВОЕ;
                     }
                  }
               }
            }

            Шаг железный = жр == null ? null : this.железо(who, мир, жр, дом);
            if (железный != null) {
               return железный;
            } else {
               int камняУНего = ДеревянныеВещи.камняУНего(who);
               int камняНаВсе = ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(нужны));
               if (дом != null && камняНаВсе > камняУНего) {
                  class_2338 сКамнем = ДеревянныеВещи.сундукС(who, мир, ДеревянныеВещи::камень);
                  if (сКамнем != null) {
                     class_1263 сам = who.bag();
                     if (сам instanceof МешокБори) {
                        МешокБори мешок = (МешокБори)сам;
                        if (мешок.method_27070(new class_1799(class_1802.field_20412))) {
                           this.сундук = сКамнем;
                           this.камняНадо = камняНаВсе - камняУНего;
                           return Шаг.КАМЕНЬ;
                        }
                     }
                  }
               }

               List<ДеревянныеВещи.Заказ> ждутЕщё = ДеревянныеВещи.ждутКамня(нужны, камняУНего);
               if (!ждутЕщё.isEmpty() && дом != null && з.лесенка() != null && who.method_24515().method_10262(з.лесенка()) < (double)256.0F && Кирка.ступеньКирки() >= 1 && who.естьКирка() && ЗапасБлоков.днём(мир) && !Sleep.тыЛёг(мир, who) && who.meters().value("энергия") >= (double)5.0F) {
                  this.камняНадо = ДеревянныеВещи.камняНа(ждутЕщё);
                  return Шаг.КОПАТЬ_КАМЕНЬ;
               } else {
                  this.делать.addAll(ДеревянныеВещи.сделаетИз(who, мир, нужны, камняУНего));
                  if (жр != null) {
                     this.доспехи.addAll(жр.доспехиСейчас);
                  }

                  if (!this.пусто()) {
                     return this.дерево(who, мир, з, дом, вМешке);
                  } else {
                     List<ДеревянныеВещи.Заказ> ждут = ДеревянныеВещи.ждутКамня(нужны, камняУНего);
                     if (!ждут.isEmpty()) {
                        boolean сам = ДеревянныеВещи.добудетСам(who, мир, ДеревянныеВещи.Ступень.КАМЕНЬ);
                        if (!сам && !з.камняПросил() && ДеревянныеВещи.тыРядом(who) != null) {
                           return Шаг.КАМЕНЬ_ДАЙ;
                        } else if (дом != null && сам && who.естьКирка() && ЗапасБлоков.днём(мир) && !Wood.дождь(мир, who) && !Sleep.тыЛёг(мир, who) && who.meters().value("энергия") >= (double)5.0F) {
                           this.камняНадо = ДеревянныеВещи.камняНа(ждут);
                           return Шаг.КОПАТЬ_КАМЕНЬ;
                        } else if (!ДеревянныеВещи.наборПолон(who)) {
                           return вМешке.вДосках() >= ДеревянныеВещи.досокНаНабор(who) ? Шаг.НАБОР : this.дерево(who, мир, з, дом, вМешке);
                        } else {
                           return жр == null ? null : this.железоПотом(who, мир, жр, дом);
                        }
                     } else {
                        return жр == null ? null : this.железоПотом(who, мир, жр, дом);
                     }
                  }
               }
            }
         }
      }
   }

   private Шаг дерево(BoryaEntity who, class_3218 мир, ЗапасДерева з, HomeMemory.Дом дом, ДеревянныеВещи.Дерево вМешке) {
      class_2338 рядом = верстакДома(who, мир, дом);
      boolean верстакЕсть = рядом != null || ДеревянныеВещи.верстакВМешке(who);
      ДеревянныеВещи.Дерево всего = дом == null ? вМешке : вМешке.плюс(ДеревянныеВещи.вСундуках(who, мир));
      int набор = this.пусто() ? ДеревянныеВещи.досокНаНабор(who) : 0;
      int надо = ДеревянныеВещи.досокНа(this.делать, !верстакЕсть && !this.пусто(), всего.палок()) + набор + this.досокСверх();
      if (всего.вДосках() >= надо) {
         if (вМешке.вДосках() < ДеревянныеВещи.досокНа(this.делать, !верстакЕсть && !this.пусто(), вМешке.палок()) + набор + this.досокСверх()) {
            this.сундук = ДеревянныеВещи.сундукС(who, мир, ДеревянныеВещи::дерево);
            return this.сундук != null ? Шаг.ДЕРЕВО : null;
         } else if (this.пусто()) {
            return Шаг.НАБОР;
         } else if (рядом != null) {
            this.верстак = рядом;
            return Шаг.ДЕЛАЕТ;
         } else {
            return Шаг.ВЕРСТАК;
         }
      } else if (!з.деревьевНет(мир)) {
         if (ЗапасБлоков.днём(мир) && !Wood.дождь(мир, who) && !Sleep.тыЛёг(мир, who) && !(who.meters().value("энергия") < (double)5.0F)) {
            return дом == null && ДеревянныеВещи.тыРядом(who) == null ? null : Шаг.ПОХОД;
         } else {
            return null;
         }
      } else {
         return !з.просилДерево() && ДеревянныеВещи.тыРядом(who) != null ? Шаг.ПРОСИТ : null;
      }
   }

   private static class_2338 верстакДома(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом) {
      return ДеревянныеВещи.верстакРядом(мир, дом == null ? who.method_24515() : class_2338.method_49637(дом.x(), (double)дом.низ(), дом.z()));
   }

   private static int лишнееДерево(BoryaEntity who) {
      ДеревянныеВещи.Дерево д = ДеревянныеВещи.вМешке(who);
      int держит = ДеревянныеВещи.наборСДосками() ? Math.min(д.досок(), 3) : 0;
      return Math.max(0, д.вДосках() - держит);
   }

   private static boolean верстакДома(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом, class_2338 кроме) {
      class_2338 центр = class_2338.method_49637(дом.x(), (double)дом.низ(), дом.z());
      class_2338 в = ДеревянныеВещи.верстакРядом(мир, центр);
      return в != null && !в.equals(кроме) && BoryaBed.вДоме(дом, в);
   }

   public void begin(BoryaEntity who) {
      this.шаг = this.решено;
      this.решено = null;
      this.кончил = false;
      this.мастерская = null;
      this.временный = false;
      this.ставит = this.шаг != Шаг.ВЕРСТАК && this.шаг != Шаг.ПЕЧКА ? null : Ставит.СДЕЛАТЬ;
      this.ставитПечку = this.шаг == Шаг.ПЕЧКА;
      who.запасЖелеза().ставитПечку = this.ставитПечку;
      this.плавильня = this.шаг == Шаг.ПЛАВИТ && this.печка != null ? new Плавильня(this.печка) : null;
      this.просилВернуть = false;
      this.сказалСломал = false;
      this.куда = null;
      this.уТебя = false;
      this.ты = null;
      this.trip = -1;
      this.послан = null;
      this.неВышло = 0;
      this.шагС = who.method_37908().method_8510();
      this.уСундука = false;
      this.открыт = null;
      this.переложил = false;
      this.паузаДо = 0L;
      class_1657 тыТут = who.дом().дом() == null ? ДеревянныеВещи.тыРядом(who) : null;
      this.тыСтоял = тыТут == null ? null : тыТут.method_19538();
      McFriend.LOGGER.info("Боря: добыча — {} {}{}{}", new Object[]{this.шаг, this.делать, this.доспехи.isEmpty() ? "" : " " + String.valueOf(this.доспехи), this.шаг == Шаг.КАМЕНЬ ? " (камня взять " + this.камняНадо + ")" : ""});
      if (this.шаг == Шаг.ДЕЛАЕТ && this.верстак != null) {
         this.мастерская = new Мастерская(this.верстак, this.очередь());
      }

   }

   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   public void end(BoryaEntity who) {
      if (this.мастерская != null) {
         this.мастерская.бросить(who);
      }

      if (this.плавильня != null) {
         this.плавильня.бросить(who);
         this.плавильня = null;
      }

      who.запасЖелеза().ставитПечку = false;
      if (this.открыт != null) {
         class_1937 var3 = who.method_37908();
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            Box.close(мир, this.открыт);
            this.открыт = null;
         }
      }

      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.trip = -1;
      who.вплавь(false);
      ЗапасДерева з = who.запасДерева();
      if (з.ждётОтвета() || this.ставит == Ставит.ЖДЁТ_ПОКАЗ) {
         з.вопрос = "";
         з.ответ = "";
         з.показКончен();
         if (this.ставит == Ставит.ЖДЁТ_ПОКАЗ) {
            this.показ(this.ты, false);
         }
      }

      if (this.временный && this.верстак != null) {
         class_1937 var4 = who.method_37908();
         if (var4 instanceof class_3218) {
            class_3218 мир = (class_3218)var4;
            if (мир.method_8320(this.верстак).method_27852(class_2246.field_9980)) {
               if (this.верстак.method_19770(who.method_19538()) <= (double)25.0F) {
                  ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
               } else {
                  з.уличныйВерстак(this.верстак);
               }
            }
         }
      }

      this.временный = false;
      this.мастерская = null;
      this.шаг = null;
      this.тыСтоял = null;
   }

   public void tick(BoryaEntity who) {
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         if (this.шаг != null) {
            long сейчас = мир.method_8510();
            if (who.отвечает()) {
               return;
            }

            switch (this.шаг.ordinal()) {
               case 0:
               case 1:
               case 4:
               case 8:
               case 12:
               case 13:
                  this.уСундука(who, мир, сейчас);
                  break;
               case 2:
               case 15:
                  this.верстак(who, мир, сейчас);
                  break;
               case 3:
                  this.делает(who, мир);
                  break;
               case 5:
                  this.поход(who, мир);
                  break;
               case 6:
                  this.просит(who, мир, сейчас);
                  break;
               case 7:
                  this.уличный(who, мир, сейчас);
                  break;
               case 9:
                  this.проситКамень(who, мир, сейчас);
                  break;
               case 10:
                  boolean полон = ДеревянныеВещи.собратьНабор(who, мир);
                  McFriend.LOGGER.info("Боря: добыча — набор с собой {}: верстак {}, палок {}, досок {}", new Object[]{полон ? "собран" : "собран не весь", ДеревянныеВещи.верстакВМешке(who), Box.count(who.bag(), ДеревянныеВещи::палка), Box.count(who.bag(), ДеревянныеВещи::доска)});
                  this.кончил = true;
                  break;
               case 11:
                  who.запасДерева().копатьКамня(this.камняНадо);
                  McFriend.LOGGER.info("Боря: добыча — камня не хватает на {}: иду копать себе {} камня", ДеревянныеВещи.ждутКамня(ДеревянныеВещи.нужны(who), ДеревянныеВещи.камняУНего(who)), this.камняНадо);
                  this.кончил = true;
                  break;
               case 14:
                  class_2960 var7 = Lines.ЖЕЛЕЗО_ДАЙ;
                  ЗапасЖелеза var8 = who.запасЖелеза();
                  Objects.requireNonNull(var8);
                  this.попросить(who, мир, сейчас, var7, var8::попросил, "железо");
                  break;
               case 16:
                  this.плавит(who, мир);
                  break;
               case 17:
                  this.верни(who, мир, сейчас);
                  break;
               case 18:
                  this.подобрать(who, мир, сейчас);
                  break;
               case 19:
                  this.уличнаяПечка(who, мир, сейчас);
                  break;
               case 20:
                  class_2960 var10004 = Lines.ПЕЧКА_КАМЕНЬ_ДАЙ;
                  ЗапасЖелеза var10005 = who.запасЖелеза();
                  Objects.requireNonNull(var10005);
                  this.попросить(who, мир, сейчас, var10004, var10005::попросилКамень, "булыжник на печку");
            }

            return;
         }
      }

      this.кончил = true;
   }

   private void уСундука(BoryaEntity who, class_3218 мир, long сейчас) {
      if (this.сундук != null && мир.method_8320(this.сундук).method_26204() instanceof class_2281) {
         if (!this.уСундука) {
            if (this.подойти(who, мир, this.сундук, 1.8)) {
               who.stop();
               this.trip = -1;
               Box.open(мир, this.сундук);
               this.открыт = this.сундук;
               Gaze.глазами(who, class_243.method_24953(this.сундук));
               this.уСундука = true;
               this.паузаДо = сейчас + 10L;
            } else {
               if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
                  McFriend.LOGGER.info("Боря: добыча — до сундука {} не дошёл", this.сундук.method_23854());
                  this.кончил = true;
               }

            }
         } else {
            Gaze.глазами(who, class_243.method_24953(this.сундук));
            if (сейчас >= this.паузаДо) {
               if (!this.переложил) {
                  class_1263 ящик = Box.at(мир, this.сундук);
                  if (ящик != null) {
                     switch (this.шаг.ordinal()) {
                        case 0:
                           this.взятьГотовое(who, ящик);
                           break;
                        case 1:
                           this.взятьДерево(who, ящик);
                        case 2:
                        case 3:
                        case 5:
                        case 6:
                        case 7:
                        case 9:
                        case 10:
                        case 11:
                        default:
                           break;
                        case 4:
                           this.положитьДерево(who, ящик);
                           break;
                        case 8:
                           this.взятьКамень(who, ящик);
                           break;
                        case 12:
                           this.взятьЖелезо(who, ящик);
                           break;
                        case 13:
                           this.взятьТопливо(who, ящик);
                     }

                     ящик.method_5431();
                  }

                  who.method_6104(class_1268.field_5808);
                  this.переложил = true;
                  this.паузаДо = сейчас + 10L;
               } else {
                  Box.close(мир, this.сундук);
                  this.открыт = null;
                  this.кончил = true;
               }
            }
         }
      } else {
         this.кончил = true;
      }
   }

   private void взятьГотовое(BoryaEntity who, class_1263 ящик) {
      class_1799 готовая = ДеревянныеВещи.готоваяВ(ящик, this.вещь, ДеревянныеВещи.мои(who, this.вещь), this.ступень);
      if (!готовая.method_7960()) {
         class_1799 взял = готовая.method_7971(1);
         class_1799 остаток = who.stow(взял);
         if (!остаток.method_7960()) {
            готовая.method_7933(остаток.method_7947());
         } else {
            McFriend.LOGGER.info("Боря: добыча — взял из сундука {}", взял.method_7909());
         }
      }
   }

   private void взятьДерево(BoryaEntity who, class_1263 ящик) {
      boolean верстакЕсть = верстакДома(who, (class_3218)who.method_37908(), who.дом().дом()) != null || ДеревянныеВещи.верстакВМешке(who);
      int взял = 0;

      while(ДеревянныеВещи.вМешке(who).вДосках() < ДеревянныеВещи.досокНа(this.делать, !верстакЕсть && !this.пусто(), ДеревянныеВещи.вМешке(who).палок()) + (this.пусто() ? ДеревянныеВещи.досокНаНабор(who) : 0) + this.досокСверх()) {
         int было = взял;

         for(int i = 0; i < ящик.method_5439(); ++i) {
            class_1799 s = ящик.method_5438(i);
            if (ДеревянныеВещи.дерево(s)) {
               class_1799 одно = s.method_7971(1);
               class_1799 остаток = who.stow(одно);
               if (остаток.method_7960()) {
                  ++взял;
                  break;
               }

               s.method_7933(остаток.method_7947());
            }
         }

         if (взял == было) {
            break;
         }
      }

      McFriend.LOGGER.info("Боря: добыча — взял из сундука дерева {} шт., в мешке {}", взял, ДеревянныеВещи.вМешке(who));
   }

   private void положитьДерево(BoryaEntity who, class_1263 ящик) {
      int палокОставить = ДеревянныеВещи.наборНужен() ? 2 : 0;
      int досокОставить = ДеревянныеВещи.наборСДосками() ? 3 : 0;
      int сколько = Box.move(who.bag(), ящик, ДеревянныеВещи::бревно, Integer.MAX_VALUE);
      сколько += Box.move(who.bag(), ящик, ДеревянныеВещи::доска, Math.max(0, Box.count(who.bag(), ДеревянныеВещи::доска) - досокОставить));
      сколько += Box.move(who.bag(), ящик, ДеревянныеВещи::палка, Math.max(0, Box.count(who.bag(), ДеревянныеВещи::палка) - палокОставить));
      McFriend.LOGGER.info("Боря: добыча — положил в сундук дерева {} шт.", сколько);
   }

   private void взятьКамень(BoryaEntity who, class_1263 ящик) {
      int взял = 0;

      for(int i = 0; i < ящик.method_5439() && взял < this.камняНадо; ++i) {
         class_1799 s = ящик.method_5438(i);
         if (ДеревянныеВещи.камень(s)) {
            int n = Math.min(s.method_7947(), this.камняНадо - взял);
            class_1799 остаток = who.stow(s.method_7971(n));
            взял += n - остаток.method_7947();
            if (!остаток.method_7960()) {
               s.method_7933(остаток.method_7947());
               break;
            }
         }
      }

      McFriend.LOGGER.info("Боря: добыча — взял из сундука камня {} (нужно было {}), у меня {}", new Object[]{взял, this.камняНадо, ДеревянныеВещи.камняУНего(who)});
   }

   private void верстак(BoryaEntity who, class_3218 мир, long сейчас) {
      ЗапасДерева з = who.запасДерева();
      HomeMemory.Дом дом = who.дом().дом();
      switch (this.ставит.ordinal()) {
         case 0:
            label267: {
               if (this.ставитПечку) {
                  if (Печка.вМешке(who) || Печка.сделать(who, мир)) {
                     break label267;
                  }
               } else if (ДеревянныеВещи.верстакВМешке(who) || ДеревянныеВещи.сделатьВерстак(who, мир)) {
                  break label267;
               }

               McFriend.LOGGER.info("Боря: добыча — {}", this.ставитПечку ? "на печку не хватило булыжника" : "на верстак не хватило досок");
               this.кончил = true;
               return;
            }

            this.ставит = Ставит.РЕШИТЬ;
            break;
         case 1:
            if (дом == null) {
               this.куда = ДеревянныеВещи.гдеПоставить(мир, who, who.method_24515());
               this.временный = true;
               this.ставит = Ставит.ПОСТАВИТЬ;
            } else if ((this.ты = ДеревянныеВещи.тыРядом(who)) != null) {
               this.ставит = Ставит.К_ТЕБЕ;
               this.шагС = сейчас;
            } else {
               this.куда = this.наУлице(who, мир, дом);
               this.ставит = Ставит.ИДТИ;
               this.шагС = сейчас;
            }

            if (this.ставит != Ставит.К_ТЕБЕ && this.куда == null) {
               McFriend.LOGGER.info("Боря: добыча — некуда поставить верстак");
               this.кончил = true;
            }
            break;
         case 2:
            if (this.ты != null && this.ты.method_5805() && !((double)this.ты.method_5739(who) > (double)32.0F)) {
               if (!this.подойти(who, мир, this.ты.method_24515(), (double)3.5F)) {
                  if (сейчас - this.шагС > 1200L) {
                     this.кончил = true;
                  }

                  return;
               }

               who.stop();
               this.trip = -1;
               з.вопрос = "верстак";
               з.ответ = "";
               this.ждётДо = сейчас + 1200L;
               Remark.сказать(who, this.ставитПечку ? Lines.ПЕЧКА_ГДЕ : Lines.ВЕРСТАК_ГДЕ, this);
               McFriend.LOGGER.info("Боря: добыча — спрашиваю, где поставить {}", this.ставитПечку ? "печку" : "верстак");
               this.ставит = Ставит.ЖДЁТ_ОТВЕТ;
               break;
            }

            this.ставит = Ставит.РЕШИТЬ;
            this.ты = null;
            this.куда = this.наУлице(who, мир, дом);
            this.ставит = this.куда != null ? Ставит.ИДТИ : Ставит.РЕШИТЬ;
            if (this.куда == null) {
               this.кончил = true;
            }

            return;
         case 3:
            if (this.ты != null) {
               Gaze.глазами(who, this.ты.method_33571());
            }

            if ("покажу".equals(з.ответ) && this.ты != null) {
               з.вопрос = "";
               з.ответ = "";
               з.ждатьПоказа(this.ты.method_5667());
               this.показ(this.ты, true);
               this.ждётДо = сейчас + 1200L;
               who.ответить(this.ставитПечку ? Lines.ПЕЧКА_ПОКАЖУ : Lines.ВЕРСТАК_ПОКАЖУ, this.ты);
               this.ты.method_7353(class_2561.method_43471(this.ставитПечку ? "mcfriend.furnace.show" : "mcfriend.table.show"), true);
               this.ставит = Ставит.ЖДЁТ_ПОКАЗ;
               McFriend.LOGGER.info("Боря: добыча — «Сейчас покажу»: жду твой щелчок по блоку");
               return;
            }

            boolean где = "где хочешь".equals(з.ответ);
            if (где || сейчас > this.ждётДо) {
               з.вопрос = "";
               з.ответ = "";
               if (где && this.ты != null) {
                  who.ответить(this.ставитПечку ? Lines.ПЕЧКА_ГДЕ_ХОЧЕШЬ : Lines.ВЕРСТАК_ГДЕ_ХОЧЕШЬ, this.ты);
               }

               this.куда = this.уСебя(who, мир, дом);
               this.уТебя = this.ты != null;
               this.ставит = this.куда != null ? Ставит.ИДТИ : Ставит.РЕШИТЬ;
               this.шагС = сейчас;
               McFriend.LOGGER.info("Боря: добыча — {}: ставлю у себя {}", где ? "«Ставь где хочешь»" : "ответа нет", this.куда);
               if (this.куда == null) {
                  this.кончил = true;
               }
            }
            break;
         case 4:
            class_2338 показано = з.показано();
            if (this.ты != null) {
               Gaze.глазами(who, this.ты.method_33571());
            }

            if (показано != null) {
               з.показКончен();
               this.показ(this.ты, false);
               this.куда = показано;
               this.уТебя = true;
               this.ставит = Ставит.ИДТИ;
               this.шагС = сейчас;
               McFriend.LOGGER.info("Боря: добыча — ты показал место верстаку {}", показано.method_23854());
            } else if (сейчас > this.ждётДо) {
               з.показКончен();
               this.показ(this.ты, false);
               this.куда = this.уСебя(who, мир, дом);
               this.уТебя = this.ты != null;
               this.ставит = this.куда != null ? Ставит.ИДТИ : Ставит.РЕШИТЬ;
               this.шагС = сейчас;
               if (this.куда == null) {
                  this.кончил = true;
               }
            }
            break;
         case 5:
            if (this.подойти(who, мир, this.куда, (double)2.5F)) {
               who.stop();
               this.trip = -1;
               this.ставит = Ставит.ПОСТАВИТЬ;
            } else if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
               McFriend.LOGGER.info("Боря: добыча — до места верстака {} не дошёл", this.куда.method_23854());
               this.кончил = true;
            }
            break;
         case 6:
            if (this.куда == null || !ДеревянныеВещи.можноПоставить(мир, who, this.куда)) {
               this.куда = ДеревянныеВещи.гдеПоставить(мир, who, this.куда != null ? this.куда : who.method_24515());
            }

            Gaze.глазами(who, this.куда == null ? who.method_33571() : class_243.method_24953(this.куда));
            if (this.ставитПечку) {
               if (this.куда != null && Печка.поставить(who, мир, this.куда)) {
                  who.запасЖелеза().печка(this.куда, дом != null && !BoryaBed.вДоме(дом, this.куда));
                  McFriend.LOGGER.info("Боря: добыча — поставил печку {}{}", this.куда.method_23854(), who.запасЖелеза().уличная() ? " на улице" : "");
                  if (this.уТебя && this.ты != null && (double)this.ты.method_5739(who) <= (double)16.0F) {
                     who.ответить(Lines.ПЕЧКА_ПОСТАВИЛ, this.ты);
                  }

                  this.кончил = true;
                  return;
               }

               McFriend.LOGGER.info("Боря: добыча — печку поставить не вышло");
               this.кончил = true;
               return;
            }

            if (this.куда == null || !ДеревянныеВещи.поставитьВерстак(who, мир, this.куда)) {
               McFriend.LOGGER.info("Боря: добыча — верстак поставить не вышло");
               this.кончил = true;
               return;
            }

            this.верстак = this.куда;
            McFriend.LOGGER.info("Боря: добыча — поставил верстак {}{}", this.куда.method_23854(), this.временный ? " на время" : "");
            if (дом != null && !BoryaBed.вДоме(дом, this.куда)) {
               з.уличныйВерстак(this.куда);
            }

            if (!this.временный && this.уТебя && this.ты != null && (double)this.ты.method_5739(who) <= (double)16.0F) {
               who.ответить(Lines.ВЕРСТАК_ПОСТАВИЛ, this.ты);
            }

            this.шаг = Шаг.ДЕЛАЕТ;
            this.мастерская = new Мастерская(this.верстак, this.очередь());
      }

   }

   private void показ(class_1657 ты, boolean on) {
      if (ты instanceof class_3222 игрок) {
         if (ServerPlayNetworking.canSend(игрок, ВерстакПоказ.TYPE)) {
            ServerPlayNetworking.send(игрок, new ВерстакПоказ(on, this.ставитПечку));
         }
      }

   }

   private class_2338 уСебя(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом) {
      class_2338 кровать = who.кровать().где();
      if (кровать != null) {
         class_2338 у = ДеревянныеВещи.гдеПоставить(мир, who, кровать);
         if (у != null && (дом == null || BoryaBed.вДоме(дом, у))) {
            return у;
         }
      }

      return ДеревянныеВещи.гдеПоставить(мир, who, who.method_24515());
   }

   private class_2338 наУлице(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом) {
      if (дом == null) {
         return ДеревянныеВещи.гдеПоставить(мир, who, who.method_24515());
      } else {
         class_2338 лучшее = null;
         double лучше = Double.MAX_VALUE;
         int cx = (int)Math.floor(дом.x());
         int cz = (int)Math.floor(дом.z());

         for(int dx = -16; dx <= 16; ++dx) {
            for(int dz = -16; dz <= 16; ++dz) {
               double отКрая = ЗапасБлоков.отКраяДома(дом, (double)(cx + dx) + (double)0.5F, (double)(cz + dz) + (double)0.5F);
               if (!(отКрая < (double)2.0F) && !(отКрая > (double)6.0F)) {
                  for(int y = дом.низ() - 2; y <= дом.низ() + 2; ++y) {
                     class_2338 p = new class_2338(cx + dx, y, cz + dz);
                     double д = p.method_19770(who.method_19538());
                     if (д < лучше && !BoryaBed.вДоме(дом, p) && ДеревянныеВещи.можноПоставить(мир, who, p) && мир.method_8311(p)) {
                        лучше = д;
                        лучшее = p.method_10062();
                     }
                  }
               }
            }
         }

         return лучшее;
      }
   }

   public static class_1269 щелчок(class_1657 игрок, class_1937 level, class_1268 рука, class_3965 куда) {
      if (!level.method_8608() && level instanceof class_3218 мир) {
         if (рука == class_1268.field_5808) {
            for(BoryaEntity б : мир.method_18467(BoryaEntity.class, игрок.method_5829().method_1014((double)64.0F))) {
               if (б.запасДерева().ждётПоказа(игрок.method_5667())) {
                  class_2338 клетка = мир.method_8320(куда.method_17777()).method_45474() ? куда.method_17777() : куда.method_17777().method_10093(куда.method_17780());
                  if (!ДеревянныеВещи.можноПоставить(мир, б, клетка)) {
                     игрок.method_7353(class_2561.method_43471(б.запасЖелеза().ставитПечку ? "mcfriend.furnace.cant" : "mcfriend.table.cant"), true);
                     return class_1269.field_5812;
                  }

                  б.запасДерева().показал(клетка);
                  игрок.method_7353(class_2561.method_43471(б.запасЖелеза().ставитПечку ? "mcfriend.furnace.shown" : "mcfriend.table.shown"), true);
                  return class_1269.field_5812;
               }
            }

            return class_1269.field_5811;
         }
      }

      return class_1269.field_5811;
   }

   private boolean пусто() {
      return this.делать.isEmpty() && this.доспехи.isEmpty();
   }

   private int досокСверх() {
      return this.доспехи.stream().mapToInt(ЖелезныеВещи.Доспех::досокСверх).sum();
   }

   private List<ДеревянныеВещи.Изделие> очередь() {
      List<ДеревянныеВещи.Изделие> всё = new ArrayList();

      for(ДеревянныеВещи.Заказ з : this.делать) {
         if (з.вещь() != ДеревянныеВещи.Вещь.ЛОПАТА && з.вещь() != ДеревянныеВещи.Вещь.МОТЫГА) {
            всё.add(з);
         }
      }

      всё.addAll(this.доспехи);

      for(ДеревянныеВещи.Заказ з : this.делать) {
         if (з.вещь() == ДеревянныеВещи.Вещь.ЛОПАТА || з.вещь() == ДеревянныеВещи.Вещь.МОТЫГА) {
            всё.add(з);
         }
      }

      return всё;
   }

   private Шаг железоСрочно(BoryaEntity who, class_3218 мир) {
      ЗапасЖелеза ж = who.запасЖелеза();
      if (ж.долг() > 0) {
         class_1657 кто = ж.должник(мир);
         if (кто != null && кто.method_5805() && (double)кто.method_5739(who) <= (double)16.0F && who.method_6057(кто)) {
            return Шаг.ВЕРНИ;
         }
      }

      class_2338 сломана = ж.сломана();
      return сломана != null && мир.method_8477(сломана) && сломана.method_10262(who.method_24515()) <= (double)2304.0F ? Шаг.ПОДОБРАТЬ : null;
   }

   private static boolean топливо(class_1799 s) {
      return ЖелезныеВещи.уголь(s) || ДеревянныеВещи.бревно(s) || ДеревянныеВещи.доска(s);
   }

   private static boolean подДождём(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом, class_2338 печка) {
      return Wood.дождь(мир, who) && !BoryaBed.вДоме(дом, печка) && мир.method_8311(печка.method_10084());
   }

   static int плавить(ЖелезныеВещи.Расклад р) {
      return Math.min(Math.max(0, р.наЦель - р.слитков - р.вПечке), р.сырья);
   }

   private Шаг железо(BoryaEntity who, class_3218 мир, ЖелезныеВещи.Расклад р, HomeMemory.Дом дом) {
      if (дом == null) {
         return null;
      } else {
         int приНём = р.слитков + р.сырья + р.вПечке;
         if (р.вСундуках > 0 && приНём < р.наЦель) {
            class_2338 с = ДеревянныеВещи.сундукС(who, мир, ЖелезныеВещи::железо);
            if (с != null) {
               this.сундук = с;
               this.железаНадо = р.наЦель - приНём;
               return Шаг.ЖЕЛЕЗО;
            }
         }

         int плавить = плавить(р);
         if (плавить <= 0) {
            return null;
         } else {
            class_2338 печка = Печка.выбрать(who, мир, class_2338.method_49637(дом.x(), (double)дом.низ(), дом.z()));
            if (печка == null) {
               return this.печкуСтавить(who, мир);
            } else if (подДождём(who, мир, дом, печка)) {
               return null;
            } else {
               class_2609 печь = Печка.тут(мир, печка);
               if (печь != null && Печка.огня(мир, печь) < (Печка.руды(печь) + плавить) * 200 && !Печка.естьЧемТопить(who)) {
                  class_2338 с = ДеревянныеВещи.сундукС(who, мир, ДелаетВещи::топливо);
                  if (с == null) {
                     return null;
                  } else {
                     this.сундук = с;
                     this.железаНадо = плавить;
                     return Шаг.ТОПЛИВО;
                  }
               } else {
                  this.печка = печка;
                  return Шаг.ПЛАВИТ;
               }
            }
         }
      }
   }

   private Шаг печкуСтавить(BoryaEntity who, class_3218 мир) {
      if (!Печка.вМешке(who) && ДеревянныеВещи.камняУНего(who) < 8) {
         class_2338 сКамнем = ДеревянныеВещи.сундукС(who, мир, ДеревянныеВещи::камень);
         if (сКамнем != null) {
            this.сундук = сКамнем;
            this.камняНадо = 8 - ДеревянныеВещи.камняУНего(who);
            return Шаг.КАМЕНЬ;
         } else {
            class_1657 ты = ДеревянныеВещи.тыРядом(who);
            return !who.запасЖелеза().просилКамень() && ты != null && who.method_6057(ты) ? Шаг.ПЕЧКА_КАМЕНЬ : null;
         }
      } else {
         return Шаг.ПЕЧКА;
      }
   }

   private Шаг железоПотом(BoryaEntity who, class_3218 мир, ЖелезныеВещи.Расклад р, HomeMemory.Дом дом) {
      ЗапасЖелеза ж = who.запасЖелеза();
      if (ж.плавит() != null && дом != null && мир.method_8477(ж.плавит())) {
         class_2609 печь = Печка.тут(мир, ж.плавит());
         if (печь != null && !подДождём(who, мир, дом, ж.плавит())) {
            boolean готовое = Math.min(Печка.слитков(печь), ж.моёВПечке()) > 0;
            if (готовое || Печка.огня(мир, печь) > 0 || Печка.естьЧемТопить(who) || ж.топливаЗабрали() > 0) {
               this.печка = ж.плавит();
               return Шаг.ПЛАВИТ;
            }

            class_2338 с = ДеревянныеВещи.сундукС(who, мир, ДелаетВещи::топливо);
            if (с != null) {
               this.сундук = с;
               this.железаНадо = Math.max(1, Печка.руды(печь));
               return Шаг.ТОПЛИВО;
            }
         }
      }

      if (ж.уличная() && ж.плавит() == null && дом != null) {
         class_2338 своя = ж.печка();
         if (мир.method_8477(своя) && Печка.тут(мир, своя) != null && своя.method_10262(who.method_24515()) <= (double)1024.0F) {
            class_2338 другая = Печка.свободнаяРядом(мир, class_2338.method_49637(дом.x(), (double)дом.низ(), дом.z()), своя);
            if (другая != null && BoryaBed.вДоме(дом, другая)) {
               this.печка = своя;
               return Шаг.УЛИЧНАЯ;
            }
         }
      }

      if (р.неХватает() > 0 && !ж.просил()) {
         class_1657 ты = ДеревянныеВещи.тыРядом(who);
         if (ты != null && who.method_6057(ты)) {
            return Шаг.ЖЕЛЕЗО_ДАЙ;
         }
      }

      return null;
   }

   private void плавит(BoryaEntity who, class_3218 мир) {
      if (this.плавильня == null || this.плавильня.тик(who, мир, this)) {
         this.плавильня = null;
         who.запасЖелеза().проверить(who, мир);
         Шаг срочно = this.железоСрочно(who, мир);
         if (срочно != null) {
            this.шаг = срочно;
            this.просилВернуть = false;
            this.сказалСломал = false;
            this.шагС = мир.method_8510();
            this.trip = -1;
            this.послан = null;
            this.неВышло = 0;
            McFriend.LOGGER.info("Боря: добыча — {} сразу, от печки", срочно);
            return;
         }

         this.кончил = true;
      }

   }

   private void попросить(BoryaEntity who, class_3218 мир, long сейчас, class_2960 вид, Runnable отметить, String что) {
      class_1657 ты = ДеревянныеВещи.тыРядом(who);
      if (ты != null && who.method_6057(ты)) {
         if (!this.подойти(who, мир, ты.method_24515(), (double)3.5F)) {
            if (сейчас - this.шагС > 1200L) {
               this.кончил = true;
            }

         } else {
            who.stop();
            this.trip = -1;
            ЖелезныеВещи.Расклад р = вид.equals(Lines.ЖЕЛЕЗО_ДАЙ) ? ЖелезныеВещи.посчитать(who, мир) : null;
            who.ответить(вид, ты, р != null && р.всего() <= 0 ? Set.of("железа нет") : Set.of());
            отметить.run();
            McFriend.LOGGER.info("Боря: железо — попросил у тебя {}{}", что, р == null ? "" : ", своего железа " + р.всего() + ", нужно " + р.нужно);
            this.кончил = true;
         }
      } else {
         this.кончил = true;
      }
   }

   private void верни(BoryaEntity who, class_3218 мир, long сейчас) {
      ЗапасЖелеза ж = who.запасЖелеза();
      if (ж.долг() <= 0) {
         if (this.просилВернуть && this.ты != null) {
            who.ответить(Lines.ПЕЧКА_ВЕРНУЛ, this.ты);
            McFriend.LOGGER.info("Боря: железо — ты вернул, спасибо");
         }

         this.кончил = true;
      } else {
         class_1657 кто = ж.должник(мир);
         if (кто != null && кто.method_5805()) {
            if (this.просилВернуть) {
               Gaze.глазами(who, кто.method_33571());
               if (сейчас > this.ждётДо) {
                  class_3222 var10003;
                  if (кто instanceof class_3222) {
                     class_3222 игрок = (class_3222)кто;
                     var10003 = игрок;
                  } else {
                     var10003 = null;
                  }

                  ж.наказать(who, мир, var10003);
                  this.кончил = true;
               }

            } else {
               boolean рядом = (double)кто.method_5739(who) <= (double)6.0F && who.method_6057(кто);
               if (!рядом && !this.подойти(who, мир, кто.method_24515(), (double)3.5F)) {
                  if (сейчас - this.шагС > 1200L || (double)кто.method_5739(who) > (double)32.0F) {
                     this.кончил = true;
                  }

               } else {
                  who.stop();
                  this.trip = -1;
                  this.ты = кто;
                  this.просилВернуть = true;
                  this.ждётДо = сейчас + 200L;
                  who.ответить(ж.фразаВерни(), кто);
                  McFriend.LOGGER.info("Боря: железо — прошу вернуть: {} {}, жду {} с", new Object[]{ж.долг(), ж.долгЧто(), 10});
               }
            }
         } else {
            this.кончил = true;
         }
      }
   }

   private void подобрать(BoryaEntity who, class_3218 мир, long сейчас) {
      ЗапасЖелеза ж = who.запасЖелеза();
      class_2338 где = ж.сломана();
      if (где == null) {
         this.кончил = true;
      } else if (this.подойти(who, мир, ДеревянныеВещи.гдеВстать(мир, who, где), 1.6)) {
         who.stop();
         this.trip = -1;
         if (!this.сказалСломал) {
            this.сказалСломал = true;
            class_1657 кто = ж.сломалКто(мир);
            if (кто != null && кто.method_5805() && (double)кто.method_5739(who) <= (double)16.0F && who.method_6057(кто)) {
               who.ответить(Lines.ПЕЧКА_СЛОМАЛ, кто);
               return;
            }
         }

         Gaze.глазами(who, class_243.method_24953(где));
         who.method_6104(class_1268.field_5808);
         ж.подобратьСЗемли(who, мир);
         this.кончил = true;
      } else {
         if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
            McFriend.LOGGER.info("Боря: железо — до сломанной печки {} не дошёл", где.method_23854());
            ж.сломануЗабыть();
            this.кончил = true;
         }

      }
   }

   private void уличнаяПечка(BoryaEntity who, class_3218 мир, long сейчас) {
      ЗапасЖелеза ж = who.запасЖелеза();
      if (this.печка != null && Печка.тут(мир, this.печка) != null) {
         if (this.подойти(who, мир, this.печка, (double)2.5F)) {
            who.stop();
            this.trip = -1;
            Gaze.глазами(who, class_243.method_24953(this.печка));
            if (Печка.забрать(who, мир, this.печка)) {
               McFriend.LOGGER.info("Боря: железо — забрал свою печку с улицы {}", this.печка.method_23854());
            }

            ж.печка((class_2338)null, false);
            this.кончил = true;
         } else {
            if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
               this.кончил = true;
            }

         }
      } else {
         ж.печка((class_2338)null, false);
         this.кончил = true;
      }
   }

   private void взятьЖелезо(BoryaEntity who, class_1263 ящик) {
      int взял = 0;

      for(int круг = 0; круг < 2 && взял < this.железаНадо; ++круг) {
         for(int i = 0; i < ящик.method_5439() && взял < this.железаНадо; ++i) {
            class_1799 s = ящик.method_5438(i);
            if (круг == 0) {
               if (!ЖелезныеВещи.слиток(s)) {
                  continue;
               }
            } else if (!ЖелезныеВещи.сырьё(s)) {
               continue;
            }

            int n = Math.min(s.method_7947(), this.железаНадо - взял);
            class_1799 остаток = who.stow(s.method_7971(n));
            взял += n - остаток.method_7947();
            if (!остаток.method_7960()) {
               s.method_7933(остаток.method_7947());
               круг = 2;
               break;
            }
         }
      }

      int угля = this.взятьУголь(who, ящик, ЖелезныеВещи.угляНа(ЖелезныеВещи.сырьяУНего(who)) - ЖелезныеВещи.угляУНего(who));
      who.запасЖелеза().пересчитать();
      McFriend.LOGGER.info("Боря: железо — взял из сундука железа {} (нужно было {}), угля {}; у меня слитков {}, сырья {}", new Object[]{взял, this.железаНадо, угля, ЖелезныеВещи.слитковУНего(who), ЖелезныеВещи.сырьяУНего(who)});
   }

   private int взятьУголь(BoryaEntity who, class_1263 ящик, int надо) {
      int взял = 0;

      for(int i = 0; i < ящик.method_5439() && взял < надо; ++i) {
         class_1799 s = ящик.method_5438(i);
         if (ЖелезныеВещи.уголь(s)) {
            int n = Math.min(s.method_7947(), надо - взял);
            class_1799 остаток = who.stow(s.method_7971(n));
            взял += n - остаток.method_7947();
            if (!остаток.method_7960()) {
               s.method_7933(остаток.method_7947());
               break;
            }
         }
      }

      return взял;
   }

   private void взятьТопливо(BoryaEntity who, class_1263 ящик) {
      int угля = this.взятьУголь(who, ящик, ЖелезныеВещи.угляНа(this.железаНадо) - ЖелезныеВещи.угляУНего(who));
      int дерева = 0;
      if (ЖелезныеВещи.угляУНего(who) <= 0) {
         int досок = ЖелезныеВещи.досокНаПлавку(this.железаНадо);

         for(int i = 0; i < ящик.method_5439() && ДеревянныеВещи.вМешке(who).вДосках() < досок; ++i) {
            for(class_1799 s = ящик.method_5438(i); !s.method_7960() && (ДеревянныеВещи.бревно(s) || ДеревянныеВещи.доска(s)) && ДеревянныеВещи.вМешке(who).вДосках() < досок; ++дерева) {
               class_1799 остаток = who.stow(s.method_7971(1));
               if (!остаток.method_7960()) {
                  s.method_7933(остаток.method_7947());
                  i = ящик.method_5439();
                  break;
               }
            }
         }
      }

      McFriend.LOGGER.info("Боря: железо — взял из сундука топливо: угля {}, дерева {} (на {} руды)", new Object[]{угля, дерева, this.железаНадо});
   }

   private void делает(BoryaEntity who, class_3218 мир) {
      if (this.мастерская == null) {
         this.кончил = true;
      } else if (this.мастерская.тик(who, мир, this)) {
         McFriend.LOGGER.info("Боря: добыча — за верстаком {}: сделал {}{}", new Object[]{this.мастерская.шаг(), this.мастерская.сделал, this.мастерская.почему.isEmpty() ? "" : ", " + this.мастерская.почему});
         if (this.временный && this.верстак != null) {
            ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
            this.временный = false;
         }

         this.мастерская = null;
         this.кончил = true;
      }
   }

   private void поход(BoryaEntity who, class_3218 мир) {
      HomeMemory.Дом дом = who.дом().дом();
      List<ДеревянныеВещи.Заказ> нужны = ДеревянныеВещи.наДерево(who, мир);
      ДеревянныеВещи.Дерево есть = ДеревянныеВещи.своё(who, мир, 0);
      int брёвен = Math.max(1, ДеревянныеВещи.брёвенСебе(who, мир, нужны, 0));
      class_2338 откуда = дом == null ? who.method_24515() : class_2338.method_49637(дом.x(), (double)дом.низ(), дом.z());
      Request р = new Request(who.method_5667(), откуда);
      р.себе = true;
      р.сколько = брёвен;
      р.переменБыло = who.запасДерева().перемен();
      who.дрова(р);
      р.идуОткуда = who.method_19538();
      McFriend.LOGGER.info("Боря: добыча — иду за деревом себе: {} брёвен (нужно {}, есть досок {})", new Object[]{брёвен, нужны, есть.вДосках()});
      this.кончил = true;
   }

   private void просит(BoryaEntity who, class_3218 мир, long сейчас) {
      class_1657 ты = ДеревянныеВещи.тыРядом(who);
      if (ты == null) {
         this.кончил = true;
      } else if (!this.подойти(who, мир, ты.method_24515(), (double)3.5F)) {
         if (сейчас - this.шагС > 1200L) {
            this.кончил = true;
         }

      } else {
         who.stop();
         this.trip = -1;
         who.ответить(Lines.ИНСТР_ДЕРЕВА_НЕТ, ты);
         who.запасДерева().попросилДерево();
         McFriend.LOGGER.info("Боря: добыча — деревьев нет, попросил у тебя дерево");
         this.кончил = true;
      }
   }

   private void проситКамень(BoryaEntity who, class_3218 мир, long сейчас) {
      class_1657 ты = ДеревянныеВещи.тыРядом(who);
      if (ты != null && who.method_6057(ты)) {
         if (!this.подойти(who, мир, ты.method_24515(), (double)3.5F)) {
            if (сейчас - this.шагС > 1200L) {
               this.кончил = true;
            }

         } else {
            who.stop();
            this.trip = -1;
            who.ответить(Lines.КАМЕНЬ_ДАЙ, ты);
            who.запасДерева().попросилКамень();
            McFriend.LOGGER.info("Боря: добыча — {}: попросил у тебя булыжник", Кирка.ступеньКирки() < 1 ? "навыка кирки нет" : "камня рядом нет");
            this.кончил = true;
         }
      } else {
         this.кончил = true;
      }
   }

   private void уличный(BoryaEntity who, class_3218 мир, long сейчас) {
      if (this.верстак != null && мир.method_8320(this.верстак).method_27852(class_2246.field_9980)) {
         if (this.подойти(who, мир, this.верстак, (double)2.5F)) {
            who.stop();
            this.trip = -1;
            Gaze.глазами(who, class_243.method_24953(this.верстак));
            ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
            who.запасДерева().уличныйВерстак((class_2338)null);
            McFriend.LOGGER.info("Боря: добыча — забрал свой верстак с улицы {}", this.верстак.method_23854());
            this.кончил = true;
         } else {
            if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
               this.кончил = true;
            }

         }
      } else {
         who.запасДерева().уличныйВерстак((class_2338)null);
         this.кончил = true;
      }
   }

   private boolean подойти(BoryaEntity who, class_3218 мир, class_2338 куда, double близко) {
      double dx = who.method_23317() - ((double)куда.method_10263() + (double)0.5F);
      double dz = who.method_23321() - ((double)куда.method_10260() + (double)0.5F);
      if (Math.hypot(dx, dz) <= близко && Math.abs(who.method_23318() - (double)куда.method_10264()) < (double)2.5F) {
         return true;
      } else {
         long сейчас = мир.method_8510();
         boolean идёт = this.trip >= 0 && who.trip() == this.trip;
         boolean ушла = this.послан == null || this.послан.method_10262(куда) > (double)9.0F;
         if ((!идёт || ушла) && сейчас >= this.идтиНеРаньше) {
            who.вплавь(true);
            if (who.sendTo(куда)) {
               this.trip = who.trip();
               this.послан = куда;
            } else {
               ++this.неВышло;
            }

            this.идтиНеРаньше = сейчас + 20L;
         }

         return false;
      }
   }

   static enum Шаг {
      ГОТОВОЕ,
      ДЕРЕВО,
      ВЕРСТАК,
      ДЕЛАЕТ,
      ЛИШНЕЕ,
      ПОХОД,
      ПРОСИТ,
      УЛИЧНЫЙ,
      КАМЕНЬ,
      КАМЕНЬ_ДАЙ,
      НАБОР,
      КОПАТЬ_КАМЕНЬ,
      ЖЕЛЕЗО,
      ТОПЛИВО,
      ЖЕЛЕЗО_ДАЙ,
      ПЕЧКА,
      ПЛАВИТ,
      ВЕРНИ,
      ПОДОБРАТЬ,
      УЛИЧНАЯ,
      ПЕЧКА_КАМЕНЬ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{ГОТОВОЕ, ДЕРЕВО, ВЕРСТАК, ДЕЛАЕТ, ЛИШНЕЕ, ПОХОД, ПРОСИТ, УЛИЧНЫЙ, КАМЕНЬ, КАМЕНЬ_ДАЙ, НАБОР, КОПАТЬ_КАМЕНЬ, ЖЕЛЕЗО, ТОПЛИВО, ЖЕЛЕЗО_ДАЙ, ПЕЧКА, ПЛАВИТ, ВЕРНИ, ПОДОБРАТЬ, УЛИЧНАЯ, ПЕЧКА_КАМЕНЬ};
      }
   }

   private static enum Ставит {
      СДЕЛАТЬ,
      РЕШИТЬ,
      К_ТЕБЕ,
      ЖДЁТ_ОТВЕТ,
      ЖДЁТ_ПОКАЗ,
      ИДТИ,
      ПОСТАВИТЬ;

      // $FF: synthetic method
      private static Ставит[] $values() {
         return new Ставит[]{СДЕЛАТЬ, РЕШИТЬ, К_ТЕБЕ, ЖДЁТ_ОТВЕТ, ЖДЁТ_ПОКАЗ, ИДТИ, ПОСТАВИТЬ};
      }
   }
}
