package net.donila.friend.task;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;


import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
public final class Цветок implements Task {
   static final int RANK = 11;
   static final int СМОТРЕТЬ = 10;
   static final int ДОВЕРНУТЬСЯ = 12;
   static final int ДОЛЬШЕ = 200;
   static final int ТЫ_КАЖДЫЕ = 10;
   static final int НЕ_ВОЗВРАЩАТЬСЯ = 40;
   private static final float ВЫПАДЕТ = 0.085F;
   private Шаг шаг;
   private ItemEntity цветок;
   private Player ты;
   private Vec3 рука;
   private Vec3 тыБыл;
   private int с;
   private final Посылка посылка;
   private int взялВ;
   private int смотритС;
   private int неИдтиДо;
   private boolean кончил;

   public Цветок() {
      this.шаг = Шаг.СМОТРИТ;
      this.посылка = new Посылка();
   }

   public String name() {
      return "цветок";
   }

   public int rank() {
      return 11;
   }

   public String doing() {
      String var10000;
      switch (this.шаг.ordinal()) {
         case 0 -> var10000 = "идёт к цветку";
         case 1 -> var10000 = "смотрит на цветок";
         case 2 -> var10000 = "говорит про цветок";
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   public boolean claims(BoryaEntity who) {
      if (who.цветы().ждёт(who.level().getGameTime())) {
         return Цветы.свободен(who) && !who.bubble().говорит();
      } else {
         return who.tickCount >= this.неИдтиДо && Follow.стоитСТобой(who) && лежит(who) != null;
      }
   }

   private static ItemEntity лежит(BoryaEntity who) {
      ItemEntity e = who.брошеноМне((s) -> Цветы.вид(s) != null);
      return e != null && Цветы.вид(e.getItem()) != null && !who.цветокМусор(e) && Pickup.лежит(e) && !Pickup.достаёт(who, e) && (double)e.distanceTo(who) <= (double)8.0F ? e : null;
   }

   public void begin(BoryaEntity who) {
      this.с = who.tickCount;
      this.кончил = false;
      this.ты = null;
      this.рука = null;
      this.тыБыл = null;
      if (who.цветы().ждёт(who.level().getGameTime())) {
         this.смотреть(who);
      } else {
         this.шаг = Шаг.ИДЁТ;
         this.цветок = лежит(who);
         this.посылка.сброс();
      }
   }

   public void tick(BoryaEntity who) {
      switch (this.шаг.ordinal()) {
         case 0:
            this.идёт(who);
            break;
         case 1:
            this.смотрит(who);
            break;
         case 2:
            if (this.ты != null) {
               Gaze.глазами(who, (Entity)this.ты);
            }
      }

   }

   private void идёт(BoryaEntity who) {
      if (who.цветы().ждёт(who.level().getGameTime())) {
         this.смотреть(who);
      } else if (this.цветок != null && this.цветок.isAlive()) {
         if (this.тыПошёл(who)) {
            this.неИдтиДо = who.tickCount + 40;
            this.кончил = true;
         } else {
            Gaze.глазами(who, (Entity)this.цветок);
            if (Pickup.достаёт(who, this.цветок)) {
               who.stop();
            } else {
               this.посылка.к(who, this.цветок.blockPosition(), this.цветок.position(), (double)1.5F);
            }
         }
      }
   }

   private boolean тыПошёл(BoryaEntity who) {
      Entity var3 = this.цветок.getOwner();
      if (var3 instanceof Player бросил) {
         if ((who.tickCount - this.с) % 10 == 0) {
            Vec3 где = бросил.position();
            boolean пошёл = this.тыБыл != null && где.distanceTo(this.тыБыл) > (double)0.5F;
            this.тыБыл = где;
            return пошёл;
         }
      }

      return false;
   }

   private void смотреть(BoryaEntity who) {
      who.stop();
      Цветы.Подарок первый = who.цветы().первый();
      this.шаг = Шаг.СМОТРИТ;
      this.ты = первый.от();
      this.взялВ = who.tickCount;
      this.смотритС = -1;
      this.вРуку(who, первый.что());
      this.рука = гдеРука(who);
      who.eyes().смотреть(this.рука, false);
   }

   private void вРуку(BoryaEntity who, ItemStack что) {
      who.setItemSlot(EquipmentSlot.OFFHAND, что.copyWithCount(1));
      who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
   }

   private static Vec3 гдеРука(BoryaEntity who) {
      float угол = who.yBodyRot * ((float)Math.PI / 180F);
      double вперёд = 0.55;
      double влево = 0.3;
      return new Vec3(who.getX() - (double)Mth.sin(угол) * вперёд + (double)Mth.cos(угол) * влево, who.getY() + (double)who.getBbHeight() * 0.58, who.getZ() + (double)Mth.cos(угол) * вперёд + (double)Mth.sin(угол) * влево);
   }

   private void смотрит(BoryaEntity who) {
      if (this.смотритС < 0) {
         if (!who.eyes().наЦели() && who.tickCount - this.взялВ < 12) {
            return;
         }

         this.смотритС = who.tickCount;
      }

      if (who.tickCount - this.смотритС >= 10) {
         this.сказать(who);
      }

   }

   private void сказать(BoryaEntity who) {
      Цветы цветы = who.цветы();
      if (!цветы.ждёт(who.level().getGameTime())) {
         this.кончил = true;
      } else {
         ResourceLocation запасное = цветы.первый().вид();
         Цветы.Выбор выбор = цветы.выбрать(who);
         if (выбор == null) {
            this.лицо(who, запасное);
         } else {
            this.вРуку(who, выбор.вРуке());
            if (this.ты != null) {
               who.eyes().смотреть(this.ты);
            }

            if (!Remark.сказать(who, выбор.вид(), this, выбор.есть())) {
               McFriendFabric.LOGGER.info("Боря: цветок, сказать не вышло: {}", выбор.вид().getPath());
               this.лицо(who, запасное);
            } else {
               цветы.сказал(who, выбор);
               this.шаг = Шаг.ГОВОРИТ;
            }
         }
      }
   }

   private void лицо(BoryaEntity who, ResourceLocation вид) {
      who.цветы().забыть();
      who.eyes().выходка(Цветы.лицо(вид), 1.5F);
      this.кончил = true;
   }

   public boolean done(BoryaEntity who) {
      if (this.кончил) {
         return true;
      } else {
         boolean var10000;
         switch (this.шаг.ordinal()) {
            case 0 -> var10000 = !who.цветы().ждёт(who.level().getGameTime()) && (this.цветок == null || !this.цветок.isAlive() || who.tickCount - this.с > 200 || (double)this.цветок.distanceTo(who) > (double)12.0F);
            case 1 -> var10000 = false;
            case 2 -> var10000 = !who.bubble().моя(this);
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      }
   }

   public void end(BoryaEntity who) {
      if (this.шаг == Шаг.ИДЁТ) {
         who.stop();
         Gaze.отпустить(who, this.цветок);
      }

      who.цветы().забыть();
      убратьИзРуки(who);
      Gaze.отпустить(who, this.рука);
      Gaze.отпустить(who, this.ты);
      this.цветок = null;
      this.ты = null;
      this.рука = null;
   }

   public static void убратьИзРуки(BoryaEntity who) {
      if (who.getOffhandItem().is(ItemTags.FLOWERS)) {
         who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
         who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
      }

   }

   private static enum Шаг {
      ИДЁТ,
      СМОТРИТ,
      ГОВОРИТ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{ИДЁТ, СМОТРИТ, ГОВОРИТ};
      }
   }
}
