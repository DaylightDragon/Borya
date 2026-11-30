package net.donila.friend.fabric.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.mind.Settings;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.wood.Request;
import net.minecraft.class_124;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1277;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1831;
import net.minecraft.class_1834;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3489;
import net.minecraft.class_7225;

public final class Инструменты {
   public static final long ПЕРЕРЫВ = 1200L;
   static final int ВМЕСТЕ = 30;
   static final int СОБРАТЬ = 12;
   static final int ЖДЁТ_РУКИ = 60;
   static final double ПОЧТИ = 0.1;
   static final double ЗЛЫЕ_БЛИЖЕ = (double)16.0F;
   private final List<Подарок> ждут = new ArrayList();
   private final List<class_1799> некуда = new ArrayList();
   private final List<class_1799> послеЗагрузки = new ArrayList();
   private class_2499 сырые;
   private final Map<Род, Long> фразаВ = new EnumMap(Род.class);
   private class_7225.class_7874 реестры;
   static final int ЗАНЯТ_НЕДАВНО = 200;
   private long занятВ = -4611686018427387904L;
   public static volatile String последняяПодсказка;

   public static Род род(class_1799 s) {
      if (s.method_7960()) {
         return null;
      } else if (s.method_31573(class_3489.field_42614)) {
         return Род.КИРКА;
      } else if (s.method_31573(class_3489.field_42612)) {
         return Род.ТОПОР;
      } else if (s.method_31573(class_3489.field_42615)) {
         return Род.ЛОПАТА;
      } else if (s.method_31573(class_3489.field_42613)) {
         return Род.МОТЫГА;
      } else {
         return s.method_31574(class_1802.field_8378) ? Род.УДОЧКА : null;
      }
   }

   public static boolean судить(BoryaEntity who, class_1799 s) {
      Род р = род(s);
      return р != null && (р != Род.ТОПОР || !ждётТопор(who));
   }

   static boolean ждётТопор(BoryaEntity who) {
      Request р = who.дрова();
      return р != null && р.шаг == Request.Шаг.ТОПОР && "топор".equals(р.вопрос);
   }

   static boolean молча(BoryaEntity who) {
      return Цветы.беда(who) || who.враги().рядом(who, (double)16.0F);
   }

   boolean свободен(BoryaEntity who) {
      return (Цветы.свободен(who) || Follow.самСтоит(who)) && !(who.tasks().current() instanceof Блоки) && (!(who.tasks().current() instanceof Pickup) || who.method_37908().method_8510() - this.занятВ > 200L);
   }

   private void делоЗапомнить(BoryaEntity who) {
      Task дело = who.tasks().current();
      if (дело != null && (!Цветы.свободен(who) || дело instanceof Блоки) && !(дело instanceof Pickup) && !(дело instanceof Инструмент) && !(дело instanceof Получил) && !(дело instanceof Вернуть) && !(дело instanceof ДержитРыбу) && !(дело instanceof Follow) && !переждать(who) && !молча(who)) {
         this.занятВ = who.method_37908().method_8510();
      }
   }

   private static boolean наХоду(BoryaEntity who) {
      return who.tasks().current() instanceof Follow && !Follow.стоитСТобой(who);
   }

   private static boolean переждать(BoryaEntity who) {
      Task дело = who.tasks().current();
      return дело instanceof Grumble || дело instanceof Уступает;
   }

   private boolean наПерерыве(Род род, long сейчас) {
      Long было = (Long)this.фразаВ.get(род);
      return было != null && сейчас - было < 1200L;
   }

   public void безПерерыва() {
      this.фразаВ.clear();
   }

   public void подобрал(BoryaEntity who, Drops.Taken взято) {
      Род род = род(взято.what());
      if (род != null && взято.from() != null && !ждётТопор(who)) {
         long сейчас = who.method_37908().method_8510();
         this.ждут.add(new Подарок(взято.what().method_46651(1), род, взято.from(), сейчас - (long)взято.возраст(), сейчас, false));
         McFriend.LOGGER.info("Боря: инструмент {} от тебя — поднял", взято.what().method_7909());
      }
   }

   public void тик(BoryaEntity who) {
      this.реестры = who.method_56673();
      if (this.сырые != null) {
         for(int i = 0; i < this.сырые.size(); ++i) {
            Optional var10000 = class_1799.method_57360(this.реестры, this.сырые.method_10602(i));
            List var10001 = this.послеЗагрузки;
            Objects.requireNonNull(var10001);
            var10000.ifPresent(var10001::add);
         }

         this.сырые = null;
      }

      if (!this.послеЗагрузки.isEmpty()) {
         class_1657 ты = who.method_37908().method_18460(who, (double)32.0F);

         for(class_1799 s : this.послеЗагрузки) {
            Toss.подНоги(who, s, ты != null ? ты.method_19538() : who.method_19538());
         }

         McFriend.LOGGER.info("Боря: инструменты — вышел из игры, не кинув {} шт., кинул сейчас", this.послеЗагрузки.size());
         this.послеЗагрузки.clear();
      }

      this.делоЗапомнить(who);
      if (who.field_6012 % 10 == 5) {
         this.некудаИскать(who);
      }

      if (!this.ждут.isEmpty() && !(who.tasks().current() instanceof Инструмент)) {
         long сейчас = who.method_37908().method_8510();
         Подарок первый = (Подарок)this.ждут.get(0);
         if (молча(who)) {
            this.безРуки(who, Режим.МОЛЧА);
         } else if (this.всеНаПерерыве(сейчас)) {
            this.безРуки(who, Режим.БЕЗ_РУКИ);
         } else if (!this.свободен(who) && !переждать(who)) {
            if (сейчас - первый.взял() >= 12L) {
               this.безРуки(who, наХоду(who) ? Режим.НА_ХОДУ : Режим.ЗАНЯТ);
            }

         } else {
            if (сейчас - первый.взял() > 60L) {
               this.безРуки(who, Режим.БЕЗ_РУКИ);
            }

         }
      }
   }

   boolean ждётРуку(BoryaEntity who) {
      if (!this.ждут.isEmpty() && !молча(who) && !ждётТопор(who)) {
         long сейчас = who.method_37908().method_8510();
         return сейчас - ((Подарок)this.ждут.get(0)).взял() <= 60L && !this.всеНаПерерыве(сейчас);
      } else {
         return false;
      }
   }

   private boolean всеНаПерерыве(long сейчас) {
      for(Подарок п : this.пачка()) {
         if (!this.наПерерыве(п.род(), сейчас)) {
            return false;
         }
      }

      return true;
   }

   private List<Подарок> пачка() {
      Подарок первый = (Подарок)this.ждут.get(0);
      List<Подарок> пачка = new ArrayList();

      for(Подарок п : this.ждут) {
         if (Math.abs(п.брошен() - первый.брошен()) <= 30L) {
            пачка.add(п);
         }
      }

      return пачка;
   }

   void безРуки(BoryaEntity who, Режим режим) {
      Выбор выбор = this.выбрать(who, режим);
      if (выбор == null) {
         this.ждут.clear();
      } else {
         this.принять(who, выбор, режим);
         this.кинуть(who, выбор);
         if (выбор.вид() != null) {
            who.ответить(выбор.вид(), выбор.от(), выбор.метки());
         }

      }
   }

   private void некудаИскать(BoryaEntity who) {
      if (!ждётТопор(who) && !молча(who)) {
         long сейчас = who.method_37908().method_8510();
         double рука = Settings.get().pickupReach();

         for(class_1542 e : who.method_37908().method_8390(class_1542.class, who.method_5829().method_1009(рука, (double)0.5F, рука), (в) -> в.method_5805() && Drops.ОТЛЕЖАВШЕЕСЯ.test(в) && Drops.notFrom(who).test(в) && в.method_24921() instanceof class_1657 && род(в.method_6983()) != null && !who.цветокМусор(в))) {
            class_1799 лежит;
            Род род;
            boolean var10000;
            label26: {
               лежит = e.method_6983();
               род = род(лежит);
               class_1263 var12 = who.bag();
               if (var12 instanceof class_1277) {
                  class_1277 мешок = (class_1277)var12;
                  if (!мешок.method_27070(лежит)) {
                     var10000 = false;
                     break label26;
                  }
               }

               var10000 = true;
            }

            boolean влезет = var10000;
            if (!влезет && !this.наПерерыве(род, сейчас)) {
               class_1297 var14 = e.method_24921();
               if (var14 instanceof class_1657) {
                  class_1657 от = (class_1657)var14;
                  class_1799 взял = лежит.method_7972();
                  who.method_6103(e, взял.method_7947());
                  e.method_31472();
                  this.некуда.add(взял);
                  this.ждут.add(new Подарок(взял, род, от, сейчас - (long)e.method_6985(), сейчас, true));
                  McFriend.LOGGER.info("Боря: инструмент {} от тебя — класть некуда, мешок полон: подержу и верну", взял.method_7909());
               }
            }
         }

      }
   }

   private static List<class_1799> есть(BoryaEntity who, Род род) {
      List<class_1799> все = new ArrayList();
      if (род(who.method_6047()) == род) {
         все.add(who.method_6047());
      }

      for(int i = 0; i < who.bag().method_5439(); ++i) {
         class_1799 s = who.bag().method_5438(i);
         if (род(s) == род) {
            все.add(s);
         }
      }

      return все;
   }

   private static int вес(class_1799 s) {
      return МешокБори.весИнструмента(s);
   }

   static boolean почти(class_1799 s) {
      return s.method_7963() && s.method_7936() > 0 && (double)(s.method_7936() - s.method_7919()) < 0.1 * (double)s.method_7936();
   }

   Выбор выбрать(BoryaEntity who, Режим режим) {
      if (this.ждут.isEmpty()) {
         return null;
      } else {
         long сейчас = who.method_37908().method_8510();
         List<Подарок> пачка = this.пачка();
         Map<Род, List<class_1799>> было = new EnumMap(Род.class);
         Map<Подарок, class_1799> чьё = new IdentityHashMap();
         Set<class_1799> поднято = Collections.newSetFromMap(new IdentityHashMap());

         for(Подарок п : пачка) {
            if (п.некуда()) {
               for(class_1799 s : this.некуда) {
                  if (s == п.что()) {
                     чьё.put(п, s);
                  }
               }
            } else {
               for(class_1799 s : (List)было.computeIfAbsent(п.род(), (р) -> есть(who, р))) {
                  if (!поднято.contains(s) && class_1799.method_31577(s, п.что())) {
                     поднято.add(s);
                     чьё.put(п, s);
                     break;
                  }
               }
            }
         }

         for(List<class_1799> все : было.values()) {
            Objects.requireNonNull(поднято);
            все.removeIf(поднято::contains);
         }

         Map<Подарок, Итог> итоги = new IdentityHashMap();
         List<Возврат> обратно = new ArrayList();
         List<class_1799> неПоСилам = new ArrayList();
         StringBuilder словами = new StringBuilder();

         for(Подарок п : пачка) {
            class_1799 s = (class_1799)чьё.get(п);
            if (s != null) {
               Итог итог;
               if (п.род() == Род.УДОЧКА) {
                  итог = Итог.УДОЧКА;
               } else if (!МешокБори.поСилам(s)) {
                  итог = Итог.НЕ_ПО_СИЛАМ;
                  неПоСилам.add(s);
               } else if (п.некуда()) {
                  итог = Итог.НЕКУДА;
               } else {
                  List<class_1799> свои = (List)было.get(п.род());
                  свои.sort(Comparator.comparingInt(Инструменты::вес).reversed());
                  int n = свои.size();
                  int в = вес(s);
                  if (n == 0) {
                     итог = Итог.СПАСИБО;
                  } else if (в > вес((class_1799)свои.get(0))) {
                     итог = Итог.ЛУЧШЕ_В_ДЕЛЕ;
                  } else if (n == 1) {
                     итог = Итог.ЗАПАС;
                  } else if (в > вес((class_1799)свои.get(1))) {
                     итог = Итог.ЛУЧШЕ_ЗАПАСНОГО;
                  } else {
                     итог = Итог.ТРЕТИЙ;
                  }

                  if (итог == Итог.ТРЕТИЙ) {
                     обратно.add(new Возврат(s, false));
                  } else {
                     if (n >= 2) {
                        int худший;
                        for(худший = n - 1; худший >= 0 && КиркаХозяйки.она((class_1799)свои.get(худший)); --худший) {
                        }

                        if (худший >= 0) {
                           обратно.add(new Возврат((class_1799)свои.remove(худший), false));
                        }
                     }

                     свои.add(s);
                  }
               }

               if (итог == Итог.УДОЧКА || итог == Итог.НЕ_ПО_СИЛАМ || итог == Итог.НЕКУДА) {
                  обратно.add(new Возврат(s, п.некуда()));
               }

               итоги.put(п, итог);
               словами.append(s.method_7909()).append(' ').append(итог).append(this.наПерерыве(п.род(), сейчас) ? " (перерыв)" : "").append("; ");
            }
         }

         class_1657 от = ((Подарок)пачка.get(0)).от();
         if (режим == Режим.МОЛЧА) {
            обратно.removeIf((вx) -> !вx.некуда());
            неПоСилам.clear();
            return new Выбор((class_2960)null, Set.of(), class_1799.field_8037, false, false, обратно, пачка, Set.of(), от, неПоСилам, словами.toString());
         } else {
            List<Подарок> громкие = new ArrayList();

            for(Подарок п : пачка) {
               if (итоги.containsKey(п) && !this.наПерерыве(п.род(), сейчас)) {
                  громкие.add(п);
               }
            }

            if (громкие.isEmpty()) {
               return new Выбор((class_2960)null, Set.of(), class_1799.field_8037, false, false, обратно, пачка, Set.of(), от, неПоСилам, словами.toString());
            } else {
               Set<Род> роды = new LinkedHashSet();
               boolean оставил = false;

               for(Подарок п : громкие) {
                  роды.add(п.род());
                  оставил |= ((Итог)итоги.get(п)).оставил();
               }

               Подарок г = (Подарок)громкие.get(0);
               class_1799 его = (class_1799)чьё.get(г);
               Итог итог = (Итог)итоги.get(г);
               if (громкие.size() >= 2 && оставил) {
                  return new Выбор(режим == Режим.ЗАНЯТ ? Lines.ПОДАРОК_ЗАНЯТ : Lines.ПОДАРОК_МНОГО, Set.of(), его, false, false, обратно, пачка, роды, от, неПоСилам, словами.toString());
               } else if (режим == Режим.ЗАНЯТ && итог.оставил()) {
                  return new Выбор(Lines.ПОДАРОК_ЗАНЯТ, Set.of(), его, false, false, обратно, пачка, роды, от, неПоСилам, словами.toString());
               } else if (итог.оставил() && почти(его)) {
                  return new Выбор(Lines.ПОДАРОК_ПОЧТИ, Set.of(), его, false, false, обратно, пачка, роды, от, неПоСилам, словами.toString());
               } else {
                  boolean наВещь = итог.держи() && итог != Итог.ЛУЧШЕ_ЗАПАСНОГО;
                  return new Выбор(вид(г.род(), итог), метки(г.род(), итог, его), его, наВещь, итог.держи(), обратно, пачка, роды, от, неПоСилам, словами.toString());
               }
            }
         }
      }
   }

   private static class_2960 вид(Род род, Итог итог) {
      class_2960 var10000;
      switch (итог.ordinal()) {
         case 0 -> var10000 = Lines.подарок(род.имя, "thanks");
         case 1 -> var10000 = Lines.подарок(род.имя, "spare");
         case 2 -> var10000 = Lines.подарок(род.имя, "third");
         case 3 -> var10000 = Lines.подарок(род.имя, "better_spare");
         case 4 -> var10000 = Lines.подарок(род.имя, "better_main");
         case 5 -> var10000 = род == Род.ЛОПАТА ? Lines.ЛОПАТА_НЕ_УМЕЮ : Lines.подарок(род.имя, "too_good");
         case 6 -> var10000 = Lines.ПОДАРОК_УДОЧКА;
         case 7 -> var10000 = Lines.ПОДАРОК_НЕКУДА;
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   private static Set<String> метки(Род род, Итог итог, class_1799 что) {
      if (итог == Итог.НЕ_ПО_СИЛАМ) {
         class_1792 var4 = что.method_7909();
         if (var4 instanceof class_1831) {
            class_1831 t = (class_1831)var4;
            boolean он = род == Род.ТОПОР;
            String материал = t.method_8022() == class_1834.field_8922 ? (он ? "деревянный" : "деревянная") : (t.method_8022() == class_1834.field_8927 ? (он ? "каменный" : "каменная") : (t.method_8022() == class_1834.field_8923 ? (он ? "железный" : "железная") : (t.method_8022() == class_1834.field_8929 ? (он ? "золотой" : "золотая") : (t.method_8022() == class_1834.field_8930 ? (он ? "алмазный" : "алмазная") : (он ? "незеритовый" : "незеритовая")))));
            return род == Род.ЛОПАТА ? Set.of("лопата", материал) : Set.of(материал);
         }
      }

      return Set.of();
   }

   void принять(BoryaEntity who, Выбор выбор, Режим режим) {
      long сейчас = who.method_37908().method_8510();
      this.ждут.removeAll(выбор.пачка());

      for(Род р : выбор.роды()) {
         this.фразаВ.put(р, сейчас);
      }

      if (выбор.вид() == null && режим != Режим.МОЛЧА) {
         who.eyes().выходка(9, 1.5F);
      }

      for(class_1799 s : выбор.неПоСилам()) {
         Род р = род(s);
         String ключ = р == Род.ЛОПАТА ? "mcfriend.gear.no_shovel" : (р == Род.МОТЫГА ? "mcfriend.gear.no_hoe" : (р == Род.КИРКА ? (!OpenSkills.шахта() ? "mcfriend.gear.no_pickaxe_branch" : (!Кирка.умеет() ? "mcfriend.gear.no_pickaxe_learn" : "mcfriend.gear.no_pickaxe")) : "mcfriend.gear.no_axe"));
         последняяПодсказка = ключ;
         выбор.от().method_7353(class_2561.method_43471(ключ).method_27692(class_124.field_1080), false);
      }

      McFriend.LOGGER.info("Боря: инструменты, {} — {}фраза {}, обратно {} шт.", new Object[]{режим, выбор.словами(), выбор.вид() == null ? "молча" : выбор.вид().method_12832(), выбор.обратно().size()});
   }

   void кинуть(BoryaEntity who, Выбор выбор) {
      for(Возврат в : выбор.обратно()) {
         this.кинуть(who, в, выбор.от());
      }

   }

   private void кинуть(BoryaEntity who, Возврат в, class_1657 от) {
      class_1799 s = в.что();
      class_243 куда = от != null ? от.method_19538() : who.method_19538();
      if (в.некуда()) {
         if (this.некуда.removeIf((x) -> x == s)) {
            Toss.подНоги(who, s, куда);
         }

      } else {
         class_1799 взял = this.вынуть(who, s, true);
         if (взял.method_7960()) {
            взял = this.вынуть(who, s, false);
         }

         if (!взял.method_7960()) {
            Toss.подНоги(who, взял, куда);
         }

      }
   }

   private class_1799 вынуть(BoryaEntity who, class_1799 s, boolean та) {
      class_1799 вРуке;
      label36: {
         вРуке = who.method_6047();
         if (та) {
            if (вРуке == s) {
               break label36;
            }
         } else if (class_1799.method_31577(вРуке, s)) {
            break label36;
         }

         int i = 0;

         class_1799 там;
         while(true) {
            if (i >= who.bag().method_5439()) {
               return class_1799.field_8037;
            }

            там = who.bag().method_5438(i);
            if (!там.method_7960()) {
               if (та) {
                  if (там == s) {
                     break;
                  }
               } else if (class_1799.method_31577(там, s)) {
                  break;
               }
            }

            ++i;
         }

         who.bag().method_5447(i, class_1799.field_8037);
         return там;
      }

      who.method_6122(class_1268.field_5808, class_1799.field_8037);
      return вРуке;
   }

   public void сохранить(class_2487 тег) {
      class_2487 и = new class_2487();
      class_2487 когда = new class_2487();

      for(Map.Entry<Род, Long> одно : this.фразаВ.entrySet()) {
         когда.method_10544(((Род)одно.getKey()).имя, (Long)одно.getValue());
      }

      и.method_10566("Фраза", когда);
      class_2499 вещи = this.сырые != null ? this.сырые.method_10612() : new class_2499();
      if (this.реестры != null) {
         for(class_1799 s : this.некуда) {
            if (!s.method_7960()) {
               вещи.add(s.method_57358(this.реестры));
            }
         }

         for(class_1799 s : this.послеЗагрузки) {
            if (!s.method_7960()) {
               вещи.add(s.method_57358(this.реестры));
            }
         }
      }

      if (!вещи.isEmpty()) {
         и.method_10566("Некуда", вещи);
      }

      тег.method_10566("Инструменты", и);
   }

   public void прочитать(class_2487 тег) {
      class_2487 и = тег.method_10562("Инструменты");
      class_2487 когда = и.method_10562("Фраза");
      this.фразаВ.clear();

      for(Род р : Род.values()) {
         if (когда.method_10545(р.имя)) {
            this.фразаВ.put(р, когда.method_10537(р.имя));
         }
      }

      this.ждут.clear();
      this.некуда.clear();
      this.послеЗагрузки.clear();
      this.сырые = и.method_10545("Некуда") ? и.method_10554("Некуда", 10).method_10612() : null;
   }

   public static enum Род {
      КИРКА("pickaxe"),
      ТОПОР("axe"),
      ЛОПАТА("shovel"),
      МОТЫГА("hoe"),
      УДОЧКА("rod");

      final String имя;

      private Род(String имя) {
         this.имя = имя;
      }

      // $FF: synthetic method
      private static Род[] $values() {
         return new Род[]{КИРКА, ТОПОР, ЛОПАТА, МОТЫГА, УДОЧКА};
      }
   }

   static enum Итог {
      СПАСИБО,
      ЗАПАС,
      ТРЕТИЙ,
      ЛУЧШЕ_ЗАПАСНОГО,
      ЛУЧШЕ_В_ДЕЛЕ,
      НЕ_ПО_СИЛАМ,
      УДОЧКА,
      НЕКУДА;

      boolean оставил() {
         return this == СПАСИБО || this == ЗАПАС || this == ЛУЧШЕ_ЗАПАСНОГО || this == ЛУЧШЕ_В_ДЕЛЕ;
      }

      boolean держи() {
         return this == ТРЕТИЙ || this == ЛУЧШЕ_ЗАПАСНОГО || this == НЕ_ПО_СИЛАМ || this == УДОЧКА || this == НЕКУДА;
      }

      // $FF: synthetic method
      private static Итог[] $values() {
         return new Итог[]{СПАСИБО, ЗАПАС, ТРЕТИЙ, ЛУЧШЕ_ЗАПАСНОГО, ЛУЧШЕ_В_ДЕЛЕ, НЕ_ПО_СИЛАМ, УДОЧКА, НЕКУДА};
      }
   }

   static enum Режим {
      РУКА,
      ЗАНЯТ,
      НА_ХОДУ,
      БЕЗ_РУКИ,
      МОЛЧА;

      // $FF: synthetic method
      private static Режим[] $values() {
         return new Режим[]{РУКА, ЗАНЯТ, НА_ХОДУ, БЕЗ_РУКИ, МОЛЧА};
      }
   }

   static record Подарок(class_1799 что, Род род, class_1657 от, long брошен, long взял, boolean некуда) {
   }

   static record Возврат(class_1799 что, boolean некуда) {
   }

   static record Выбор(class_2960 вид, Set<String> метки, class_1799 вРуке, boolean смотретьНаВещь, boolean держи, List<Возврат> обратно, List<Подарок> пачка, Set<Род> роды, class_1657 от, List<class_1799> неПоСилам, String словами) {
   }
}
