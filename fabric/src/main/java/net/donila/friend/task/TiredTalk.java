package net.donila.friend.task;

import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;


import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
public final class TiredTalk {
   public static final double ЗЕВАЕТ = (double)5.0F;
   static final double РЯДОМ = (double)16.0F;
   static final int УТРОМ_ЧЕРЕЗ = 100;
   static final int УТРОМ_РАЗБРОС = 100;
   private ResourceLocation утроВид;
   private long утроВ;

   public void утром(BoryaEntity who, ResourceLocation вид) {
      long сейчас = who.level().getGameTime();
      this.утроВид = вид;
      this.утроВ = сейчас + 100L + (long)who.getRandom().nextInt(101);
      if (Lines.НЕ_ВЫСПАЛСЯ.equals(вид)) {
         who.said().сказал(Lines.УСТАЛ, сейчас);
      }

   }

   private void утроСказать(BoryaEntity who) {
      ResourceLocation вид = this.утроВид;
      this.утроВид = null;
      Task дело = who.tasks().current();
      if (!who.isSleeping() && !who.вОбмороке() && !(дело instanceof Boom) && !(дело instanceof Fear) && !(дело instanceof Foe) && !(дело instanceof Fight) && !(дело instanceof Fallen)) {
         Remark.сказать(who, вид, (Object)null);
      }

   }

   public void tick(BoryaEntity who) {
      if (this.утроВид != null && who.level().getGameTime() >= this.утроВ) {
         this.утроСказать(who);
      }

      if (who.tickCount % 20 == 0 && !who.isSleeping() && !who.вОбмороке() && !(who.meters().value("энергия") >= (double)5.0F) && !who.bubble().говорит()) {
         Task дело = who.tasks().current();
         if (!(дело instanceof Boom) && !(дело instanceof Fear) && !(дело instanceof Tell) && !(дело instanceof Ashore) && !(дело instanceof Faint) && !(дело instanceof Foe) && !(дело instanceof Fallen)) {
            double сил = who.meters().value("энергия");
            if (!who.isInWater() || !(сил <= (double)1.0F) || !this.вместо(who, Lines.В_ВОДЕ_БЕЗ_СИЛ)) {
               if (!(дело instanceof Sleep)) {
                  if (!who.switched("ходить за мной")) {
                     Level var6 = who.level();
                     if (var6 instanceof ServerLevel) {
                        ServerLevel мир0 = (ServerLevel)var6;
                        if (Sleep.ночь(мир0) && Sleep.кудаЛечь(мир0, who) != null) {
                           return;
                        }
                     }
                  }

                  if (Tiredness.безСил(who) && who.шахта().заперта()) {
                     Level var11 = who.level();
                     if (var11 instanceof ServerLevel) {
                        ServerLevel мирШ = (ServerLevel)var11;
                        if (мирШ.getNearestPlayer(who, (double)16.0F) != null && Sleep.кроватьВШахте(мирШ, who) == null && this.вместо(who, Lines.ШАХТА_БЕЗ_СИЛ)) {
                           return;
                        }
                     }
                  }

                  if (Tiredness.устал(who) && !who.шахта().заперта()) {
                     Level var12 = who.level();
                     if (var12 instanceof ServerLevel) {
                        ServerLevel мир = (ServerLevel)var12;
                        if (мир.getNearestPlayer(who, (double)16.0F) != null && Sleep.кудаЛечь(мир, who) == null && this.вместо(who, who.дом().дом() == null ? Lines.НЕТ_ДОМА : Lines.НЕТ_КРОВАТИ, Sleep.домОченьДалеко(who) ? Set.of("дом далеко") : Set.of("кровати нет"))) {
                           return;
                        }
                     }
                  }

                  if (Tiredness.устал(who) && who.switched("ходить за мной")) {
                     Level var14 = who.level();
                     if (var14 instanceof ServerLevel) {
                        ServerLevel мир3 = (ServerLevel)var14;
                        if (мир3.getNearestPlayer(who, (double)16.0F) != null) {
                           this.вместо(who, Lines.УСТАЛ_ЗА_ТОБОЙ);
                        }
                     }

                  } else {
                     if (who.ждётНочиУ() != null) {
                        Level var13 = who.level();
                        if (var13 instanceof ServerLevel) {
                           ServerLevel мир2 = (ServerLevel)var13;
                           if (мир2.getNearestPlayer(who, (double)16.0F) != null && this.вместо(who, Lines.ЖДУ_НОЧИ)) {
                              return;
                           }
                        }
                     }

                     Remark.сказать(who, Lines.УСТАЛ, this);
                  }
               }
            }
         }
      }
   }

   private boolean вместо(BoryaEntity who, ResourceLocation вид) {
      return this.вместо(who, вид, Set.of());
   }

   private boolean вместо(BoryaEntity who, ResourceLocation вид, Set<String> есть) {
      if (!Remark.сказать(who, вид, this, есть)) {
         return false;
      } else {
         who.said().сказал(Lines.УСТАЛ, who.level().getGameTime());
         return true;
      }
   }
}
