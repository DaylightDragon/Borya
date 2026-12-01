package net.donila.friend.task;

import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Pose;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.network.chat.Component;


import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
public final class Faint implements Task {
   static final int RANK = 60;
   static final int ПОСЛЕ_УДАРА = 200;
   private long очнулсяОтУдара = -1L;
   private boolean лежит;
   private int падает = -1;
   static final int ПАДАЕТ_ДОЛЬШЕ = 60;
   private boolean убегает;
   private long прочьВ = -1L;
   private long спокойноС = -1L;
   static final double УГРОЗА_БЛИЖЕ = (double)12.0F;
   static final int ПРОЧЬ = 14;
   static final int СПОКОЙНО = 60;
   static final double ВПЛОТНУЮ = (double)3.0F;
   private Burrow нора;
   private boolean неСпрятаться;

   public static boolean лежит(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Faint обморок) {
         if (обморок.лежит && !обморок.убегает) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public String name() {
      return "обморок";
   }

   public int rank() {
      return 60;
   }

   public String doing() {
      return "лежит без сил";
   }

   public boolean claims(BoryaEntity who) {
      if (who.обморокСохранён()) {
         if (who.meters().value("энергия") < (double)3.0F && who.isAlive() && !who.isSleeping()) {
            return true;
         }

         who.обморокСохранён(false);
      }

      if (!(who.meters().value("энергия") > (double)0.0F) && !who.isSleeping() && who.isAlive()) {
         if (this.очнулсяОтУдара >= 0L && who.level().getGameTime() - this.очнулсяОтУдара < 200L) {
            return false;
         } else {
            return who.isInWater() || who.onGround() && !who.onClimbable();
         }
      } else {
         return false;
      }
   }

   public void begin(BoryaEntity who) {
      boolean дальше = who.обморокСохранён();
      who.обморокСохранён(false);
      this.лежит = false;
      this.убегает = false;
      this.спокойноС = -1L;
      who.stop();
      if (!дальше && !who.isInWater() && Remark.сказать(who, Lines.ПАДАЮ, this)) {
         this.падает = 0;
         McFriendFabric.LOGGER.info("Боря: силы кончаются — «падаю»");
      } else {
         this.упасть(who, дальше);
      }
   }

   private void упасть(BoryaEntity who, boolean дальше) {
      this.падает = -1;
      this.лежит = true;
      who.bubble().спит(true);
      who.setPose(Pose.SLEEPING);
      if (дальше) {
         McFriendFabric.LOGGER.info("Боря: перезашли — лежу в обмороке дальше");
      } else {
         long сейчас = who.level().getGameTime();
         who.diary().write(сейчас, "обморок", "упал в обморок", "", 1, this.name(), who.isInWater() ? "кончились силы в воде" : "кончились силы");
         Level var6 = who.level();
         if (var6 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var6;
            мир.getServer().getPlayerList().broadcastSystemMessage(Component.translatable(who.isInWater() ? "mcfriend.faint.water" : "mcfriend.faint"), false);
         }

         McFriendFabric.LOGGER.info("Боря: ОБМОРОК — силы кончились{}", who.isInWater() ? " в воде" : "");
      }
   }

   public void tick(BoryaEntity who) {
      if (this.падает >= 0) {
         Vec3 стоит = who.getDeltaMovement();
         who.setDeltaMovement((double)0.0F, стоит.y, (double)0.0F);
         if (++this.падает >= 60 || !who.bubble().моя(this) || who.isInWater()) {
            this.упасть(who, false);
         }
      } else {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            if (this.лежит && !this.убегает && !who.нораОткрыть().isEmpty() && who.meters().value("энергия") >= (double)3.0F) {
               Burrow.открыть(who, мир, this);
            } else if (this.нора != null && this.нора.лёг && this.нора.шаг != Burrow.Шаг.ЛЕЖИТ) {
               this.нора.tick(who, мир);
               if (!who.hasPose(Pose.SLEEPING)) {
                  who.setPose(Pose.SLEEPING);
               }

            } else {
               boolean вНоре = !who.нораОткрыть().isEmpty() || this.нора != null && this.нора.шаг == Burrow.Шаг.ЛЕЖИТ;
               Mob угроза = вНоре || who.tickCount % 10 != 0 && !this.убегает ? null : угроза(who);
               if (this.убегает) {
                  if (this.нора != null) {
                     this.прятаться(who, мир, угроза);
                  } else {
                     this.убегать(who, мир, угроза);
                  }

               } else if (угроза != null) {
                  this.убегает = true;
                  this.спокойноС = -1L;
                  who.setPose(Pose.STANDING);
                  who.bubble().спит(false);
                  who.diary().write(who.level().getGameTime(), "обморок", "встал от угрозы", "", 1, this.name(), угроза.getType().getDescription().getString());
                  if ((double)угроза.distanceTo(who) >= (double)3.0F && !this.неСпрятаться) {
                     this.нора = Burrow.найти(who, мир);
                  }

                  if (this.нора != null) {
                     McFriendFabric.LOGGER.info("Боря: в обмороке — рядом {}, встаю и прячусь: {}", угроза.getType().getDescription().getString(), this.нора);
                  } else {
                     McFriendFabric.LOGGER.info("Боря: в обмороке — рядом {}, встаю и бегу", угроза.getType().getDescription().getString());
                     this.прочь(who, угроза);
                  }
               } else {
                  if (!who.hasPose(Pose.SLEEPING)) {
                     who.setPose(Pose.SLEEPING);
                  }

                  Vec3 v = who.getDeltaMovement();
                  who.setDeltaMovement((double)0.0F, v.y, (double)0.0F);
               }
            }
         }
      }
   }

   private void прятаться(BoryaEntity who, ServerLevel мир, Mob угроза) {
      if (угроза != null && (double)угроза.distanceTo(who) < (double)2.0F && !this.нора.лёг) {
         McFriendFabric.LOGGER.info("Боря: прятался — {} настиг, бегу", угроза.getType().getDescription().getString());
         this.нора = null;
         this.прочь(who, угроза);
      } else if (!this.нора.tick(who, мир)) {
         McFriendFabric.LOGGER.info("Боря: спрятаться не вышло — {}", this.нора);
         this.нора = null;
         this.неСпрятаться = true;
         who.stop();
      } else {
         if (this.нора.лёг) {
            this.убегает = false;
            who.удирает(false);
            who.bubble().спит(true);
            who.setPose(Pose.SLEEPING);
         }

      }
   }

   private void убегать(BoryaEntity who, ServerLevel мир, Mob угроза) {
      long сейчас = who.level().getGameTime();
      if (угроза != null) {
         this.спокойноС = -1L;
         if (сейчас - this.прочьВ >= 40L) {
            this.прочь(who, угроза);
         }

      } else {
         if (this.спокойноС < 0L) {
            this.спокойноС = сейчас;
         }

         if (сейчас - this.спокойноС >= 60L && (who.onGround() || who.isInWater())) {
            if (!this.неСпрятаться) {
               this.нора = Burrow.найти(who, мир);
               if (this.нора != null) {
                  McFriendFabric.LOGGER.info("Боря: отбежал — прячусь: {}", this.нора);
                  return;
               }
            }

            this.убегает = false;
            who.удирает(false);
            who.stop();
            who.bubble().спит(true);
            who.setPose(Pose.SLEEPING);
            McFriendFabric.LOGGER.info("Боря: угрозы нет — снова падаю");
         }
      }
   }

   private void прочь(BoryaEntity who, Mob угроза) {
      Vec3 от = who.position().subtract(угроза.position());
      Vec3 куда = от.horizontalDistanceSqr() < 1.0E-4 ? new Vec3((double)1.0F, (double)0.0F, (double)0.0F) : от.normalize();
      BlockPos цель = BlockPos.containing(who.getX() + куда.x * (double)14.0F, who.getY(), who.getZ() + куда.z * (double)14.0F);
      who.удирает(true);
      who.sendTo(цель);
      this.прочьВ = who.level().getGameTime();
   }

   private static Mob угроза(BoryaEntity who) {
      Stream<Mob> var10000 = who.level().getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate((double)12.0F), Threat::угроза).stream();
      Objects.requireNonNull(who);
      return (Mob)var10000.min(Comparator.comparingDouble(who::distanceToSqr)).orElse(null);
   }

   public boolean done(BoryaEntity who) {
      return who.meters().value("энергия") >= (double)3.0F && who.нораОткрыть().isEmpty() || !who.isAlive();
   }

   public void end(BoryaEntity who) {
      this.падает = -1;
      this.нора = null;
      this.неСпрятаться = false;
      if (!who.нораОткрыть().isEmpty()) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;

            for(BlockPos где : who.нораОткрыть()) {
               мир.destroyBlock(где, true, who);
               who.подобрать(где);
            }

            who.нораОткрыть(List.of());
         }
      }

      if (this.лежит) {
         this.лежит = false;
         if (this.убегает) {
            this.убегает = false;
            who.удирает(false);
         }

         who.setPose(Pose.STANDING);
         who.bubble().спит(false);
         long сейчас = who.level().getGameTime();
         boolean выспался = who.meters().value("энергия") >= (double)3.0F;
         if (!выспался) {
            this.очнулсяОтУдара = сейчас;
            if (who.isAlive()) {
               Remark.сказать(who, Lines.УДАРИЛИ_СОННОГО, (Object)null, Set.of("в обмороке"));
            }
         }

         if (выспался) {
            Remark.сказать(who, Lines.ОЧНУЛСЯ, (Object)null);
         }

         who.diary().write(сейчас, "обморок", выспался ? "очнулся" : "очнулся от удара", "", 1, this.name(), String.format(Locale.ROOT, "энергия %.1f", who.meters().value("энергия")));
         McFriendFabric.LOGGER.info("Боря: очнулся{} — энергия {}", выспался ? "" : " раньше времени", String.format(Locale.ROOT, "%.1f", who.meters().value("энергия")));
      }
   }
}
