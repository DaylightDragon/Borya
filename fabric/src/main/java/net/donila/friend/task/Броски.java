package net.donila.friend.task;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.entity.player.Player;


import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriendFabric;
import net.donila.friend.debug.ПробаПодарка;
import net.donila.friend.entity.BoryaEntity;
public final class Броски {
   public static final double ПОРОГ = 0.65;
   static final double ОСНОВА = (double)-3.0F;
   static final double ВЗГЛЯД = (double)2.5F;
   static final double БЛИЗКО = (double)1.5F;
   static final double УПАЛА = (double)1.5F;
   static final double СТОЯЛ = (double)1.0F;
   static final double УГОЛ_ДА = (double)15.0F;
   static final double УГОЛ_НЕТ = (double)60.0F;
   static final double ДАЛЬ_ДА = (double)3.0F;
   static final double ДАЛЬ_НЕТ = (double)8.0F;
   static final double УПАЛА_ДА = (double)1.5F;
   static final double УПАЛА_НЕТ = (double)3.5F;
   static final double СКОРОСТЬ_ДА = (double)1.0F;
   static final double СКОРОСТЬ_НЕТ = (double)5.0F;
   static final double ЗАМЕЧАЕТ = (double)16.0F;
   static final int ЛЕЧЬ_ДОЛЬШЕ = 30;
   static final int ГЛЯНУТЬ = 20;
   static final double ЗАБЫТЬ_ДАЛЬ = (double)24.0F;
   static final int ЗАБЫТЬ_ПОСЛЕ = 6000;
   static final int СЛЕД = 6;
   private final Map<UUID, Бросок> все = new LinkedHashMap();
   private final Map<UUID, ArrayDeque<Vec3>> следы = new HashMap();

   public void тик(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         long var12 = мир.getGameTime();

         for(Player ты : мир.players()) {
            ArrayDeque<Vec3> след = (ArrayDeque)this.следы.computeIfAbsent(ты.getUUID(), (u) -> new ArrayDeque());
            if ((double)ты.distanceTo(who) > (double)32.0F) {
               след.clear();
            } else {
               след.addLast(ты.position());

               while(след.size() > 6) {
                  след.removeFirst();
               }
            }
         }

         for(ItemEntity e : мир.getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate((double)16.0F), (в) -> в.isAlive() && в.getAge() <= 2 && в.getOwner() instanceof Player)) {
            if (!this.все.containsKey(e.getUUID())) {
               Entity var8 = e.getOwner();
               if (var8 instanceof Player) {
                  Player ты = (Player)var8;
                  if (!ты.isSpectator()) {
                     Суд суд = просьба(who, e.getItem(), var12) ? Суд.ПРОСЬБА : Суд.ЛЕТИТ;
                     this.все.put(e.getUUID(), new Бросок(e, ты, угол(ты, who), (double)ты.distanceTo(who), this.скорость(ты), суд, var12));
                     if (суд == Суд.ПРОСЬБА) {
                        boolean var10000;
                        label91: {
                           Task var11 = who.tasks().current();
                           if (var11 instanceof Поесть) {
                              Поесть поесть = (Поесть)var11;
                              if (!поесть.просит() && поесть.ищетСебе(who)) {
                                 var10000 = true;
                                 break label91;
                              }
                           }

                           var10000 = false;
                        }

                        boolean ищет = var10000;
                        McFriendFabric.LOGGER.info("Боря: {} от тебя — {}, беру без суда", e.getItem().getHoverName().getString(), ищет ? "голоден, ищу еду" : "это я сам просил");
                     }
                  }
               }
            }
         }

         Iterator<Map.Entry<UUID, Бросок>> it = this.все.entrySet().iterator();

         while(it.hasNext()) {
            Бросок б = (Бросок)((Map.Entry)it.next()).getValue();
            ItemEntity e = б.вещь;
            if (e.isAlive() && e.level() == мир && !((double)e.distanceTo(who) > (double)24.0F) && e.getAge() <= 6000) {
               if (б.суд == Суд.ЛЕТИТ) {
                  boolean легла = e.onGround() || e.isInWater() || e.getAge() > 5 && e.getDeltaMovement().lengthSqr() < 4.0E-4 || e.getAge() >= 30 || !e.hasPickUpDelay();
                  if (легла) {
                     this.судить(who, б, var12);
                  }
               }
            } else {
               it.remove();
            }
         }

      }
   }

   private void судить(BoryaEntity who, Бросок б, long сейчас) {
      double dx = б.вещь.getX() - who.getX();
      double dz = б.вещь.getZ() - who.getZ();
      б.упала = Math.sqrt(dx * dx + dz * dz);
      double взгляд = (double)2.5F * доля(б.угол, (double)15.0F, (double)60.0F);
      double близко = (double)1.5F * доля(б.даль, (double)3.0F, (double)8.0F);
      double рядом = (double)1.5F * доля(б.упала, (double)1.5F, (double)3.5F);
      double стоял = (double)1.0F * доля(б.скорость, (double)1.0F, (double)5.0F);
      б.процент = (double)1.0F / ((double)1.0F + Math.exp(-((double)-3.0F + взгляд + близко + рядом + стоял)));
      б.суд = б.процент >= 0.65 ? Суд.ПОДАРОК : Суд.МУСОР;
      б.судилВ = сейчас;
      String что = б.вещь.getItem().getHoverName().getString();
      McFriendFabric.LOGGER.info("Боря: {} — {} {}% (повёрнут {}°, ты в {} бл, легла в {} бл, шёл {} бл/с)", new Object[]{что, б.суд == Суд.ПОДАРОК ? "подарок" : "мусор, не беру", Math.round(б.процент * (double)100.0F), String.format(Locale.ROOT, "%.0f", б.угол), String.format(Locale.ROOT, "%.1f", б.даль), String.format(Locale.ROOT, "%.1f", б.упала), String.format(Locale.ROOT, "%.1f", б.скорость)});
      if (who.getTags().contains("mcfriend.proba_podarka")) {
         ПробаПодарка.сказать(б.кто, что, б.процент, б.суд == Суд.ПОДАРОК, б.угол, взгляд, б.даль, близко, б.упала, рядом, б.скорость, стоял);
      }

   }

   static boolean просьба(BoryaEntity who, ItemStack s, long сейчас) {
      if (s.has(DataComponents.FOOD)) {
         Task var5 = who.tasks().current();
         if (var5 instanceof Поесть) {
            Поесть поесть = (Поесть)var5;
            if (поесть.просит() || поесть.ищетСебе(who) && Поесть.можноИзРук(s)) {
               return true;
            }
         }

         if (who.голод().кусочекЖдёт(сейчас)) {
            return true;
         }
      }

      if (s.is(ItemTags.AXES) && Инструменты.ждётТопор(who)) {
         return true;
      } else if (!who.запасДерева().просит(who, s) && !who.запасЖелеза().просит(who, s)) {
         if (who.снаряжение().ждёт()) {
            if (who.снаряжение().ждётБроню()) {
               if (s.getItem() instanceof ArmorItem) {
                  return true;
               }
            } else if (s.is(ItemTags.SWORDS)) {
               return true;
            }
         }

         return Рыба.рыба(s) && who.рыба().ждёт(сейчас);
      } else {
         return true;
      }
   }

   static double угол(Player ты, Entity к) {
      double dx = к.getX() - ты.getX();
      double dz = к.getZ() - ты.getZ();
      if (dx * dx + dz * dz < 1.0E-4) {
         return (double)0.0F;
      } else {
         double надо = Math.toDegrees(Math.atan2(-dx, dz));
         return Math.abs(Mth.wrapDegrees((double)ты.getYRot() - надо));
      }
   }

   double скорость(Player ты) {
      ArrayDeque<Vec3> след = (ArrayDeque)this.следы.get(ты.getUUID());
      if (след != null && след.size() >= 2) {
         Vec3 было = (Vec3)след.peekFirst();
         Vec3 стало = (Vec3)след.peekLast();
         double dx = стало.x - было.x;
         double dz = стало.z - было.z;
         return Math.sqrt(dx * dx + dz * dz) * (double)20.0F / (double)(след.size() - 1);
      } else {
         return (double)0.0F;
      }
   }

   static double доля(double x, double да, double нет) {
      return Mth.clamp((нет - x) / (нет - да), (double)0.0F, (double)1.0F);
   }

   public boolean мусор(ItemEntity e) {
      Бросок б = (Бросок)this.все.get(e.getUUID());
      return б != null && б.суд == Суд.МУСОР;
   }

   public boolean ждётСуда(ItemEntity e) {
      Бросок б = (Бросок)this.все.get(e.getUUID());
      return б != null && б.суд == Суд.ЛЕТИТ;
   }

   public Boolean судил(ItemEntity e) {
      Бросок б = (Бросок)this.все.get(e.getUUID());
      return б != null && б.суд != Суд.ЛЕТИТ ? б.взять() : null;
   }

   public ItemEntity ближнийПодарок(BoryaEntity who, Predicate<ItemStack> какой) {
      ItemEntity ближний = null;

      for(Бросок б : this.все.values()) {
         ItemEntity e = б.вещь;
         if (б.взять() && !б.недойти && e.isAlive() && какой.test(e.getItem()) && Pickup.лежит(e) && !Pickup.достаёт(who, e) && !((double)e.distanceTo(who) > (double)8.0F) && (ближний == null || e.distanceToSqr(who) < ближний.distanceToSqr(who))) {
            ближний = e;
         }
      }

      return ближний;
   }

   public void недойти(ItemEntity e) {
      Бросок б = (Бросок)this.все.get(e.getUUID());
      if (б != null) {
         б.недойти = true;
      }

   }

   public ItemEntity глядеть(long сейчас) {
      Бросок последний = null;

      for(Бросок б : this.все.values()) {
         boolean глядит = б.суд == Суд.ЛЕТИТ || б.суд == Суд.ПРОСЬБА && сейчас - б.бросилВ <= 50L || б.судилВ >= 0L && сейчас - б.судилВ <= 20L;
         if (глядит && б.вещь.isAlive() && (последний == null || б.бросилВ >= последний.бросилВ)) {
            последний = б;
         }
      }

      return последний != null ? последний.вещь : null;
   }

   public boolean мусорРядом(Player ты, BoryaEntity who) {
      for(Бросок б : this.все.values()) {
         if (б.суд == Суд.МУСОР && б.кто == ты && б.вещь.isAlive() && (double)б.вещь.distanceTo(who) <= (double)8.0F) {
            return true;
         }
      }

      return false;
   }

   public int этоТебе(Player ты, BoryaEntity who) {
      int стало = 0;

      for(Бросок б : this.все.values()) {
         if (б.суд == Суд.МУСОР && б.кто == ты && б.вещь.isAlive() && (double)б.вещь.distanceTo(who) <= (double)8.0F) {
            б.суд = Суд.ПОДАРОК;
            б.недойти = false;
            ++стало;
         }
      }

      McFriendFabric.LOGGER.info("Боря: «Это тебе» — {} мусорных стали подарками", стало);
      return стало;
   }

   public static enum Суд {
      ЛЕТИТ,
      ПОДАРОК,
      МУСОР,
      ПРОСЬБА;

      // $FF: synthetic method
      private static Суд[] $values() {
         return new Суд[]{ЛЕТИТ, ПОДАРОК, МУСОР, ПРОСЬБА};
      }
   }

   public static final class Бросок {
      final ItemEntity вещь;
      final Player кто;
      final double угол;
      final double даль;
      final double скорость;
      Суд суд;
      double процент = (double)-1.0F;
      double упала = (double)-1.0F;
      long судилВ = -1L;
      long бросилВ;
      boolean недойти;

      Бросок(ItemEntity вещь, Player кто, double угол, double даль, double скорость, Суд суд, long бросилВ) {
         this.вещь = вещь;
         this.кто = кто;
         this.угол = угол;
         this.даль = даль;
         this.скорость = скорость;
         this.суд = суд;
         this.бросилВ = бросилВ;
      }

      boolean взять() {
         return this.суд == Суд.ПОДАРОК || this.суд == Суд.ПРОСЬБА;
      }
   }
}
