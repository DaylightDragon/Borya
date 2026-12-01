package net.donila.friend.task;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriendFabric;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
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
   private final Map<ResourceLocation, Integer> особые = new HashMap();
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

   public static ResourceLocation вид(ItemStack что) {
      ResourceLocation имя = BuiltInRegistries.ITEM.getKey(что.getItem());
      if (!"minecraft".equals(имя.getNamespace())) {
         return null;
      } else {
         String путь = имя.getPath();
         return !Lines.ЦВЕТЫ_ОБЫЧНЫЕ.contains(путь) && !Lines.ЦВЕТЫ_ОСОБЫЕ.contains(путь) ? null : Lines.цветок(путь);
      }
   }

   private static String имя(ResourceLocation вид) {
      return вид.getPath().substring("flower_".length());
   }

   private static boolean особый(ResourceLocation вид) {
      return Lines.ЦВЕТЫ_ОСОБЫЕ.contains(имя(вид));
   }

   private boolean кончились(ResourceLocation вид) {
      return особый(вид) ? (Integer)this.особые.getOrDefault(вид, 0) >= 3 : this.сказано >= 10;
   }

   public static int лицо(ResourceLocation вид) {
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
      return !who.isInWater() && (дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle || дело instanceof УВхода || дело instanceof Pickup || дело instanceof Tell || дело instanceof Afar || дело instanceof Цветок || дело instanceof Блоки || Follow.стоитСТобой(who));
   }

   static boolean беда(BoryaEntity who) {
      Task дело = who.tasks().current();
      return who.isSleeping() || who.злится() || дело instanceof Foe || дело instanceof Fight || дело instanceof Boom || дело instanceof Faint || дело instanceof Fallen || дело instanceof Fear || дело instanceof Замурован || дело instanceof Sleep;
   }

   public void подобрал(BoryaEntity who, Drops.Taken взято) {
      ResourceLocation вид = вид(взято.what());
      if (вид != null && взято.from() != null) {
         Toss.take(who.bag(), взято.what(), взято.what().getCount());
         long сейчас = who.level().getGameTime();
         Task дело = who.tasks().current();
         if (беда(who)) {
            who.met().встретил(вид);
            McFriendFabric.LOGGER.info("Боря: цветок {} молча, беда: {}", имя(вид), дело == null ? "-" : дело.name());
         } else if (дело instanceof Follow && !свободен(who) && сейчас - this.фразаВ >= 1200L && !this.кончились(вид)) {
            who.eyes().выходка(лицо(вид), 1.5F);
            this.ждут.add(new Подарок(взято.what().copyWithCount(1), вид, сейчас - (long)взято.возраст(), сейчас, взято.from(), сейчас + 200L));
            McFriendFabric.LOGGER.info("Боря: цветок {} на ходу: улыбка, встанете за 10 с — фраза", имя(вид));
         } else if (сейчас - this.фразаВ < 1200L || this.кончились(вид) || !свободен(who) && !(дело instanceof Grumble) && !(дело instanceof Уступает)) {
            who.met().встретил(вид);
            who.eyes().выходка(лицо(вид), 1.5F);
            McFriendFabric.LOGGER.info("Боря: цветок {} молча, лицом: {}", имя(вид), дело == null ? "-" : дело.name());
         } else {
            this.ждут.add(new Подарок(взято.what().copyWithCount(1), вид, сейчас - (long)взято.возраст(), сейчас, взято.from(), сейчас + 300L));
            McFriendFabric.LOGGER.info("Боря: цветок {} ждёт фразы", имя(вид));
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
      long сейчас = who.level().getGameTime();
      Подарок первый = this.первый();
      Set<ResourceLocation> виды = new LinkedHashSet();

      for(Подарок п : this.ждут) {
         if (Math.abs(п.брошен() - первый.брошен()) <= 30L) {
            виды.add(п.вид());
         }
      }

      for(ItemEntity лежит : who.level().getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate((double)10.0F), (e) -> e.isAlive() && e.getOwner() instanceof Player)) {
         ResourceLocation вид = вид(лежит.getItem());
         if (вид != null && Math.abs(сейчас - (long)лежит.getAge() - первый.брошен()) <= 30L) {
            виды.add(вид);
         }
      }

      for(ResourceLocation вид : виды) {
         if (особый(вид) && !this.кончились(вид)) {
            int var10003 = (Integer)this.особые.getOrDefault(вид, 0);
            return new Выбор(вид, Set.of("раз " + (var10003 + 1)), new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(имя(вид)))));
         }
      }

      if (this.сказано >= 10) {
         return null;
      } else if (виды.size() > 1) {
         return new Выбор(Lines.ЦВЕТЫ_РАЗНЫЕ, Set.of(), первый.что());
      } else {
         ResourceLocation вид = первый.вид();
         if (особый(вид)) {
            return null;
         } else {
            return new Выбор(вид, who.met().встреч(вид) == 0 ? Set.of("первый такой") : Set.of(), первый.что());
         }
      }
   }

   void сказал(BoryaEntity who, Выбор выбор) {
      this.фразаВ = who.level().getGameTime();
      if (особый(выбор.вид())) {
         this.особые.merge(выбор.вид(), 1, Integer::sum);
      } else {
         ++this.сказано;
      }

      for(Подарок п : this.ждут) {
         who.met().встретил(п.вид());
      }

      McFriendFabric.LOGGER.info("Боря: цветок, фраза из {}: обычных {} из {}, особые {}", new Object[]{выбор.вид().getPath(), this.сказано, 10, this.особые});
      this.ждут.clear();
   }

   public void save(CompoundTag tag) {
      CompoundTag ц = new CompoundTag();
      CompoundTag о = new CompoundTag();
      ц.putInt("Сказано", this.сказано);
      ц.putLong("ФразаВ", this.фразаВ);

      for(Map.Entry<ResourceLocation, Integer> одно : this.особые.entrySet()) {
         о.putInt(((ResourceLocation)одно.getKey()).toString(), (Integer)одно.getValue());
      }

      ц.put("Особые", о);
      tag.put("Цветы", ц);
   }

   public void load(CompoundTag tag) {
      CompoundTag ц = tag.getCompound("Цветы");
      CompoundTag о = ц.getCompound("Особые");
      this.сказано = ц.getInt("Сказано");
      this.фразаВ = ц.contains("ФразаВ") ? ц.getLong("ФразаВ") : -4611686018427387904L;
      this.особые.clear();

      for(String ключ : о.getAllKeys()) {
         ResourceLocation вид = ResourceLocation.tryParse(ключ);
         if (вид != null) {
            this.особые.put(вид, о.getInt(ключ));
         }
      }

   }

   static record Подарок(ItemStack что, ResourceLocation вид, long брошен, long взял, Player от, long до) {
   }

   static record Выбор(ResourceLocation вид, Set<String> есть, ItemStack вРуке) {
   }
}
