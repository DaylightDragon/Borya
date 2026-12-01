package net.donila.friend.task;

import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;


import java.util.HashSet;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.OpenSkills;
final class Уверенность {
   static final double ЗАПАС = (double)10.0F;
   static final double СЧИТАЕТ = (double)16.0F;
   static final double НА_ТЕБЕ = (double)5.0F;
   static final double НА_ТЕБЕ_НЕ_ИЗ_ТАБЛИЦЫ = (double)2.0F;
   static final double НЕ_ИЗ_ТАБЛИЦЫ = (double)50.0F;
   static final double НИКОГДА = (double)1000.0F;
   private static final float ВЕСЬ_ЗАПАС_ОТ = 0.75F;
   private static final double СЛЕДУЮЩИЙ_ПРИ_РАЗМАХЕ = 0.6666666666666666;
   private static final double КРИПЕР_У_ДОМА = (double)12.0F;
   static final double НЕЙТРАЛЬНЫЙ_ОТ = (double)5.0F;
   static final double УВЕРЕННЫЙ_ОТ = (double)10.0F;

   static double вес(Mob м, boolean незеритВесь) {
      EntityType<?> т = м.getType();
      if (т != EntityType.BEE && т != EntityType.WARDEN && т != EntityType.WITHER && т != EntityType.ENDER_DRAGON && т != EntityType.ELDER_GUARDIAN && т != EntityType.PHANTOM) {
         if (м instanceof Slime) {
            Slime слизень = (Slime)м;
            if (!(м instanceof MagmaCube)) {
               return слизень.getSize() >= 4 ? (double)8.0F : (double)2.0F;
            }
         }

         if (т != EntityType.SILVERFISH && т != EntityType.ENDERMITE && т != EntityType.GOAT) {
            if (т != EntityType.SPIDER && т != EntityType.WOLF) {
               if (т != EntityType.SKELETON && т != EntityType.STRAY && т != EntityType.BOGGED && т != EntityType.PILLAGER) {
                  if (т == EntityType.DROWNED && м.getMainHandItem().is(Items.TRIDENT)) {
                     return незеритВесь ? (double)15.0F : (double)1000.0F;
                  } else if (т == EntityType.CREEPER) {
                     return Снаряжение.навыкКрипера() ? (double)12.0F : (double)1000.0F;
                  } else if (т != EntityType.ZOMBIE && т != EntityType.HUSK && т != EntityType.ZOMBIE_VILLAGER && т != EntityType.DROWNED) {
                     if (т == EntityType.CAVE_SPIDER) {
                        return (double)8.0F;
                     } else if (т != EntityType.WITCH && т != EntityType.POLAR_BEAR && т != EntityType.GUARDIAN && т != EntityType.ZOMBIFIED_PIGLIN && т != EntityType.VEX) {
                        return т != EntityType.VINDICATOR && т != EntityType.ENDERMAN && т != EntityType.EVOKER ? (double)50.0F : (double)30.0F;
                     } else {
                        return (double)16.0F;
                     }
                  } else {
                     double var10000;
                     if (м instanceof Zombie) {
                        Zombie зомби = (Zombie)м;
                        if (зомби.isBaby()) {
                           var10000 = (double)8.0F;
                           return var10000;
                        }
                     }

                     var10000 = (double)6.0F;
                     return var10000;
                  }
               } else {
                  return Снаряжение.навыкСкелетов() ? (double)15.0F : (double)1000.0F;
               }
            } else {
               return (double)4.0F;
            }
         } else {
            return (double)2.0F;
         }
      } else {
         return (double)1000.0F;
      }
   }

   static boolean вплотную(Mob м) {
      EntityType<?> т = м.getType();
      return !Enemies.стрелок(м) && т != EntityType.WITCH && т != EntityType.CREEPER && т != EntityType.GUARDIAN && т != EntityType.EVOKER && (т != EntityType.DROWNED || !м.getMainHandItem().is(Items.TRIDENT));
   }

   static double запас(BoryaEntity who) {
      return запас(who, false, (Mob)null);
   }

   static double запас(BoryaEntity who, boolean стрелки, Mob цель) {
      float доля = who.getHealth() / who.getMaxHealth();
      return ((double)10.0F + Снаряжение.бонус(who, стрелки, цель)) * (double)(доля > 0.75F ? 1.0F : доля);
   }

   static boolean стрелкиВСчёте(BoryaEntity who, Mob цель) {
      if (цель != null && Enemies.стрелок(цель)) {
         return true;
      } else {
         Enemies враги = who.враги();

         for(Mob м : враги.злые()) {
            if (м.isAlive() && (double)м.distanceTo(who) <= (double)16.0F && враги.знает(м) && Enemies.стрелок(м)) {
               return true;
            }
         }

         return false;
      }
   }

   static double сумма(BoryaEntity who, Mob цель) {
      double сумма = (double)0.0F;
      double самый = цель == null ? (double)0.0F : сколько(who, цель);
      Enemies враги = who.враги();

      for(Mob м : враги.злые()) {
         if (м.isAlive() && м != цель && !((double)м.distanceTo(who) > (double)16.0F) && враги.знает(м)) {
            сумма += сколько(who, м);
            самый = Math.max(самый, сколько(who, м));
         }
      }

      сумма = цель == null ? сумма : сумма + сколько(who, цель);
      return Снаряжение.умеетРазмах(who) ? самый + (сумма - самый) * 0.6666666666666666 : сумма;
   }

   private static double сколько(BoryaEntity who, Mob м) {
      double вес = вес(м, Снаряжение.незеритВесь(who));
      return Threat.наКого(м) instanceof Player && вплотную(м) ? вес / (вес == (double)50.0F ? (double)2.0F : (double)5.0F) : вес;
   }

   static boolean осилит(BoryaEntity who, Mob цель) {
      return сумма(who, цель) <= запас(who, стрелкиВСчёте(who, цель), цель);
   }

   static Set<String> метки(BoryaEntity who, Mob цель) {
      Set<String> метки = new HashSet(Enemies.про(цель));
      Enemies враги = who.враги();
      int ещё = 0;
      boolean разные = false;

      for(Mob м : враги.злые()) {
         if (м.isAlive() && м != цель && (double)м.distanceTo(who) <= (double)16.0F && враги.знает(м)) {
            ++ещё;
            разные |= м.getType() != цель.getType();
         }
      }

      if (ещё > 0) {
         метки.add("много");
      }

      if (разные) {
         метки.add("разные");
      }

      if (цель instanceof Drowned) {
         метки.add(цель.isInWater() ? "в воде" : "на суше");
      }

      Level var10 = who.level();
      if (var10 instanceof ServerLevel мир) {
         if (мир.isVillage(who.blockPosition())) {
            метки.add("в деревне");
         }
      }

      HomeMemory.Дом дом = who.дом().дом();
      if (цель instanceof Creeper && дом != null && Math.hypot(цель.getX() - дом.x(), цель.getZ() - дом.z()) <= (double)12.0F) {
         метки.add("у дома");
      }

      метки.add(тон(сильнее(who, цель)));
      if (who.getMainHandItem().isEmpty()) {
         метки.add("кулаки");
      }

      return метки;
   }

   static double сильнее(BoryaEntity who, Mob цель) {
      return запас(who, стрелкиВСчёте(who, цель), цель) - сумма(who, цель);
   }

   static String тон(double сильнее) {
      return сильнее >= (double)10.0F ? "уверенный" : (сильнее >= (double)5.0F ? "нейтральный" : "неуверенный");
   }

   static String тонДоДраки(BoryaEntity who, Mob цель) {
      boolean дерётся = (Fight.всегда || OpenSkills.бой()) && !who.getTags().contains("mcfriend.без_драки");
      return дерётся ? тон(сильнее(who, цель)) : "неуверенный";
   }

   private Уверенность() {
   }
}
