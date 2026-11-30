package net.donila.friend.fabric.task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.*;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1935;
import net.minecraft.class_2487;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class Цветы {
   public static final int ОБЫЧНЫХ = 10;
   public static final int ОСОБЫХ = 3;
   public static final long ПАУЗА = 1200L;
   public static final int ВМЕСТЕ = 30;
   static final long ЖДЁТ = 300L;
   public static final float ЛИЦО_СЕКУНД = 1.5F;
   private static final double РЯДОМ = (double)10.0F;
   static final long НА_ХОДУ_ЖДЁТ = 200L;
   private final List<Подарок> ждут = new ArrayList();
   private int сказано;
   private final Map<class_2960, Integer> особые = new HashMap();
   private long фразаВ = -4611686018427387904L;

   public int сказано() {
      return this.сказано;
   }

   public void сказано(int сколько) {
      this.сказано = сколько;
   }

   public int особых(String имя) {
      return (Integer)this.особые.getOrDefault(Lines.цветок(имя), 0);
   }

   public void особых(String имя, int сколько) {
      this.особые.put(Lines.цветок(имя), сколько);
   }

   public void безПаузы() {
      this.фразаВ = -4611686018427387904L;
   }

   public static class_2960 вид(class_1799 что) {
      class_2960 имя = class_7923.field_41178.method_10221(что.method_7909());
      if (!"minecraft".equals(имя.method_12836())) {
         return null;
      } else {
         String путь = имя.method_12832();
         return !Lines.ЦВЕТЫ_ОБЫЧНЫЕ.contains(путь) && !Lines.ЦВЕТЫ_ОСОБЫЕ.contains(путь) ? null : Lines.цветок(путь);
      }
   }

   private static String имя(class_2960 вид) {
      return вид.method_12832().substring("flower_".length());
   }

   private static boolean особый(class_2960 вид) {
      return Lines.ЦВЕТЫ_ОСОБЫЕ.contains(имя(вид));
   }

   private boolean кончились(class_2960 вид) {
      return особый(вид) ? (Integer)this.особые.getOrDefault(вид, 0) >= 3 : this.сказано >= 10;
   }

   public static int лицо(class_2960 вид) {
      byte var10000;
      switch (имя(вид)) {
         case "wither_rose" -> var10000 = 16;
         case "torchflower" -> var10000 = 6;
         default -> var10000 = 9;
      }

      return var10000;
   }

   static boolean свободен(BoryaEntity who) {
      Task дело = who.tasks().current();
      return !who.method_5799() && (дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle || дело instanceof УВхода || дело instanceof Pickup || дело instanceof Tell || дело instanceof Afar || дело instanceof Цветок || дело instanceof Блоки || Follow.стоитСТобой(who));
   }

   static boolean беда(BoryaEntity who) {
      Task дело = who.tasks().current();
      return who.method_6113() || who.злится() || дело instanceof Foe || дело instanceof Fight || дело instanceof Boom || дело instanceof Faint || дело instanceof Fallen || дело instanceof Fear || дело instanceof Замурован || дело instanceof Sleep;
   }

   public void подобрал(BoryaEntity who, Drops.Taken взято) {
      class_2960 вид = вид(взято.what());
      if (вид != null && взято.from() != null) {
         Toss.take(who.bag(), взято.what(), взято.what().method_7947());
         long сейчас = who.method_37908().method_8510();
         Task дело = who.tasks().current();
         if (беда(who)) {
            who.met().встретил(вид);
            McFriend.LOGGER.info("Боря: цветок {} молча, беда: {}", имя(вид), дело == null ? "-" : дело.name());
         } else if (дело instanceof Follow && !свободен(who) && сейчас - this.фразаВ >= 1200L && !this.кончились(вид)) {
            who.eyes().выходка(лицо(вид), 1.5F);
            this.ждут.add(new Подарок(взято.what().method_46651(1), вид, сейчас - (long)взято.возраст(), сейчас, взято.from(), сейчас + 200L));
            McFriend.LOGGER.info("Боря: цветок {} на ходу: улыбка, встанете за 10 с — фраза", имя(вид));
         } else if (сейчас - this.фразаВ < 1200L || this.кончились(вид) || !свободен(who) && !(дело instanceof Grumble) && !(дело instanceof Уступает)) {
            who.met().встретил(вид);
            who.eyes().выходка(лицо(вид), 1.5F);
            McFriend.LOGGER.info("Боря: цветок {} молча, лицом: {}", имя(вид), дело == null ? "-" : дело.name());
         } else {
            this.ждут.add(new Подарок(взято.what().method_46651(1), вид, сейчас - (long)взято.возраст(), сейчас, взято.from(), сейчас + 300L));
            McFriend.LOGGER.info("Боря: цветок {} ждёт фразы", имя(вид));
         }
      }
   }

   boolean ждёт(long сейчас) {
      this.ждут.removeIf((п) -> сейчас > п.до());
      return !this.ждут.isEmpty();
   }

   Подарок первый() {
      return (Подарок)this.ждут.get(0);
   }

   void забыть() {
      this.ждут.clear();
   }

   Выбор выбрать(BoryaEntity who) {
      long сейчас = who.method_37908().method_8510();
      Подарок первый = this.первый();
      Set<class_2960> виды = new LinkedHashSet();

      for(Подарок п : this.ждут) {
         if (Math.abs(п.брошен() - первый.брошен()) <= 30L) {
            виды.add(п.вид());
         }
      }

      for(class_1542 лежит : who.method_37908().method_8390(class_1542.class, who.method_5829().method_1014((double)10.0F), (e) -> e.method_5805() && e.method_24921() instanceof class_1657)) {
         class_2960 вид = вид(лежит.method_6983());
         if (вид != null && Math.abs(сейчас - (long)лежит.method_6985() - первый.брошен()) <= 30L) {
            виды.add(вид);
         }
      }

      for(class_2960 вид : виды) {
         if (особый(вид) && !this.кончились(вид)) {
            int var10003 = (Integer)this.особые.getOrDefault(вид, 0);
            return new Выбор(вид, Set.of("раз " + (var10003 + 1)), new class_1799((class_1935)class_7923.field_41178.method_10223(class_2960.method_60656(имя(вид)))));
         }
      }

      if (this.сказано >= 10) {
         return null;
      } else if (виды.size() > 1) {
         return new Выбор(Lines.ЦВЕТЫ_РАЗНЫЕ, Set.of(), первый.что());
      } else {
         class_2960 вид = первый.вид();
         if (особый(вид)) {
            return null;
         } else {
            return new Выбор(вид, who.met().встреч(вид) == 0 ? Set.of("первый такой") : Set.of(), первый.что());
         }
      }
   }

   void сказал(BoryaEntity who, Выбор выбор) {
      this.фразаВ = who.method_37908().method_8510();
      if (особый(выбор.вид())) {
         this.особые.merge(выбор.вид(), 1, Integer::sum);
      } else {
         ++this.сказано;
      }

      for(Подарок п : this.ждут) {
         who.met().встретил(п.вид());
      }

      McFriend.LOGGER.info("Боря: цветок, фраза из {}: обычных {} из {}, особые {}", new Object[]{выбор.вид().method_12832(), this.сказано, 10, this.особые});
      this.ждут.clear();
   }

   public void save(class_2487 tag) {
      class_2487 ц = new class_2487();
      class_2487 о = new class_2487();
      ц.method_10569("Сказано", this.сказано);
      ц.method_10544("ФразаВ", this.фразаВ);

      for(Map.Entry<class_2960, Integer> одно : this.особые.entrySet()) {
         о.method_10569(((class_2960)одно.getKey()).toString(), (Integer)одно.getValue());
      }

      ц.method_10566("Особые", о);
      tag.method_10566("Цветы", ц);
   }

   public void load(class_2487 tag) {
      class_2487 ц = tag.method_10562("Цветы");
      class_2487 о = ц.method_10562("Особые");
      this.сказано = ц.method_10550("Сказано");
      this.фразаВ = ц.method_10545("ФразаВ") ? ц.method_10537("ФразаВ") : -4611686018427387904L;
      this.особые.clear();

      for(String ключ : о.method_10541()) {
         class_2960 вид = class_2960.method_12829(ключ);
         if (вид != null) {
            this.особые.put(вид, о.method_10550(ключ));
         }
      }

   }

   static record Подарок(class_1799 что, class_2960 вид, long брошен, long взял, class_1657 от, long до) {
   }

   static record Выбор(class_2960 вид, Set<String> есть, class_1799 вРуке) {
   }
}
