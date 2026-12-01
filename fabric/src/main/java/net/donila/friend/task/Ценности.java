package net.donila.friend.task;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;


import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriendFabric;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
public final class Ценности {
   public static final long ПЕРЕРЫВ = 1200L;
   static final long ЖДАТЬ_СВОБОДЫ = 600L;
   static final String ЗОЛОТОЕ = "золотое яблоко";
   private final Deque<Подарок> ждут = new ArrayDeque();
   private final Map<String, Long> фразаВ = new HashMap();

   public static String метка(ItemStack s) {
      if (s.isEmpty()) {
         return null;
      } else if (s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
         return "зачарованное яблоко";
      } else if (s.is(Items.GOLDEN_APPLE)) {
         return "золотое яблоко";
      } else if (s.is(Items.DIAMOND)) {
         return "алмаз";
      } else if (s.is(Items.EMERALD)) {
         return "изумруд";
      } else if (s.is(Items.NETHERITE_INGOT)) {
         return "незерит";
      } else if (s.is(Items.TOTEM_OF_UNDYING)) {
         return "тотем";
      } else {
         return s.is(Items.ELYTRA) ? "элитры" : null;
      }
   }

   public void подобрал(BoryaEntity who, Drops.Taken взято) {
      String метка = метка(взято.what());
      if (метка != null && взято.from() != null) {
         boolean яблоко = взято.what().is(Items.GOLDEN_APPLE) || взято.what().is(Items.ENCHANTED_GOLDEN_APPLE);
         if (яблоко) {
            if (who.голод().ждётОтвета()) {
               return;
            }

            Task var6 = who.tasks().current();
            if (var6 instanceof Поесть) {
               Поесть п = (Поесть)var6;
               if (п.просит()) {
                  return;
               }
            }
         }

         long сейчас = who.level().getGameTime();
         if (!Цветы.беда(who) && !Инструменты.молча(who)) {
            if (this.наПерерыве(метка, сейчас)) {
               who.eyes().выходка(9, 1.5F);
               McFriendFabric.LOGGER.info("Боря: ценное {} от тебя — перерыв, молча и с улыбкой", метка);
            } else {
               this.ждут.add(new Подарок(взято.what().copyWithCount(1), метка, взято.from(), сейчас));
               McFriendFabric.LOGGER.info("Боря: ценное {} от тебя — поднял, скажу", метка);
            }
         } else {
            McFriendFabric.LOGGER.info("Боря: ценное {} от тебя — молча, беда", метка);
         }
      }
   }

   Подарок первый(BoryaEntity who) {
      long сейчас = who.level().getGameTime();

      while(!this.ждут.isEmpty()) {
         Подарок п = (Подарок)this.ждут.peek();
         if (сейчас - п.когда() <= 600L && !this.наПерерыве(п.метка(), сейчас) && п.от() != null && п.от().isAlive()) {
            return п;
         }

         this.ждут.poll();
         McFriendFabric.LOGGER.info("Боря: ценное {} — так и не сказал, молча", п.метка());
      }

      return null;
   }

   void сказал(Подарок п, long сейчас) {
      this.ждут.remove(п);
      this.фразаВ.put(п.метка(), сейчас);
   }

   void забыть(Подарок п) {
      this.ждут.remove(п);
   }

   static ResourceLocation вид(Подарок п) {
      return "золотое яблоко".equals(п.метка()) ? Lines.ЕДА_ЗОЛОТО : Lines.ЦЕННОЕ;
   }

   static Set<String> метки(Подарок п) {
      return "золотое яблоко".equals(п.метка()) ? Set.of() : Set.of(п.метка());
   }

   private boolean наПерерыве(String метка, long сейчас) {
      Long было = (Long)this.фразаВ.get(метка);
      return было != null && сейчас - было < 1200L;
   }

   public void безПерерыва() {
      this.фразаВ.clear();
      this.ждут.clear();
   }

   static record Подарок(ItemStack вещь, String метка, Player от, long когда) {
   }
}
