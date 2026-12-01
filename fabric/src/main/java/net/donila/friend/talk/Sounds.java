package net.donila.friend.talk;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;


import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.McFriendFabric;
import net.donila.friend.task.Постройки;
public final class Sounds {
   private static final Map<String, List<SoundEvent>> ГОЛОСА = new LinkedHashMap();
   private static final Map<String, Integer> ПРОШЛЫЙ = new LinkedHashMap();
   private static final Map<String, String> ПОКА = Map.of("злой", "ворчит");
   public static final String УРОН = "урон";
   public static final String МУРЧИТ = "мурчит";

   private Sounds() {
   }

   public static void register() {
      завести("спокойно", "calm", 6);
      завести("радость", "joy", 0);
      завести("испуг", "fear", 0);
      завести("вопрос", "ask", 0);
      завести("ворчит", "mad", 5);
      завести("злой", "angry", 0);
   }

   private static String какое(String настроение) {
      if (есть(настроение)) {
         return настроение;
      } else {
         String замена = (String)ПОКА.get(настроение);
         return замена != null && есть(замена) ? замена : "спокойно";
      }
   }

   private static boolean есть(String настроение) {
      return ГОЛОСА.containsKey(настроение) && !((List)ГОЛОСА.get(настроение)).isEmpty();
   }

   public static void ай(Entity who) {
      who.level().playSound((Player)null, who, SoundEvents.CAT_HURT, SoundSource.NEUTRAL, Постройки.тише(who), 1.0F);
   }

   public static void голосом(Entity who, String настроение) {
      if ("урон".equals(настроение)) {
         ай(who);
      } else {
         List<SoundEvent> голоса = (List)ГОЛОСА.get(какое(настроение));
         if (голоса != null && !голоса.isEmpty()) {
            who.level().playSound((Player)null, who, (SoundEvent)голоса.get(who.getRandom().nextInt(голоса.size())), SoundSource.NEUTRAL, Постройки.тише(who), 1.0F);
         }
      }
   }

   public static boolean знаю(String настроение) {
      return "урон".equals(настроение) || ГОЛОСА.containsKey(настроение);
   }

   private static void завести(String настроение, String файл, int сколько) {
      List<SoundEvent> голоса = new ArrayList();

      for(int номер = 1; номер <= сколько; ++номер) {
         ResourceLocation имя = McFriendFabric.id(файл + номер);
         голоса.add((SoundEvent)Registry.register(BuiltInRegistries.SOUND_EVENT, имя, SoundEvent.createVariableRangeEvent(имя)));
      }

      ГОЛОСА.put(настроение, голоса);
   }

   public static void мяу(Entity who, String настроение) {
      float громкость = Постройки.тише(who);
      if ("урон".equals(настроение)) {
         who.level().playLocalSound(who, SoundEvents.CAT_HURT, SoundSource.NEUTRAL, громкость, 1.0F);
      } else if ("мурчит".equals(настроение)) {
         who.level().playLocalSound(who, SoundEvents.CAT_PURR, SoundSource.NEUTRAL, громкость, 1.0F);
      } else {
         String какое = какое(настроение);
         List<SoundEvent> голоса = (List)ГОЛОСА.get(какое);
         if (голоса != null && !голоса.isEmpty()) {
            who.level().playLocalSound(who, выбрать(какое, голоса), SoundSource.NEUTRAL, громкость, 1.0F);
         }
      }
   }

   private static SoundEvent выбрать(String настроение, List<SoundEvent> голоса) {
      if (голоса.size() == 1) {
         return (SoundEvent)голоса.get(0);
      } else {
         Integer прошлый = (Integer)ПРОШЛЫЙ.get(настроение);
         int взят = (int)(Math.random() * (double)(голоса.size() - (прошлый == null ? 0 : 1)));
         if (прошлый != null && взят >= прошлый) {
            ++взят;
         }

         ПРОШЛЫЙ.put(настроение, взят);
         return (SoundEvent)голоса.get(взят);
      }
   }
}
