package net.donila.friend.task;

import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;


import java.util.Locale;
import net.donila.friend.McFriendFabric;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
public final class СажаетРощу implements Task {
   static final int RANK = 1;
   public static final String БЕРЁТ = "берёт саженцы из сундука";
   public static final String САЖАЕТ = "сажает рощу";
   public static final String ДОМОЙ = "идёт домой";
   static final int СМОТРЕТЬ_КАЖДЫЕ = 100;
   static final int ДОЙТИ = 2400;
   static final double ПРИШЁЛ = (double)8.0F;
   private Шаг шаг;
   private BlockPos решено;
   private boolean кончил;
   private boolean назадНачат;
   private long смотрелВ;
   private int начал;
   private final ДоСундука сундук;
   private final Посылка посылка;
   private final Сажалка сажалка;
   private final ИзРощиДомой домой;
   private static final BlockPos СУНДУК_НЕ_НУЖЕН = new BlockPos(0, -10000, 0);

   public СажаетРощу() {
      this.шаг = Шаг.ВЗЯТЬ;
      this.смотрелВ = -4611686018427387904L;
      this.сундук = new ДоСундука();
      this.посылка = new Посылка();
      this.сажалка = new Сажалка();
      this.домой = new ИзРощиДомой();
   }

   public String name() {
      String var10000;
      switch (this.шаг.ordinal()) {
         case 0:
            var10000 = "берёт саженцы из сундука";
            break;
         case 1:
         case 2:
         default:
            var10000 = "сажает рощу";
            break;
         case 3:
            var10000 = "кладёт саженцы в сундук";
            break;
         case 4:
            var10000 = "идёт домой";
      }

      return var10000;
   }

   public int rank() {
      return 1;
   }

   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            if (Роща.свободен(who)) {
               long сейчас = мир.getGameTime();
               Роща роща = who.роща();
               if (сейчас - this.смотрелВ < 100L && !роща.держит(сейчас)) {
                  return this.решено != null;
               }

               this.смотрелВ = сейчас;
               this.решено = null;
               HomeMemory.Дом дом = who.дом().дом();
               if (дом != null && роща.рядом(who) && роща.пораСажать(мир, who)) {
                  boolean изСундука = Роща.вСундуках(мир, дом) > 0 && роща.надо(мир) > Роща.клетокВМешке(who);
                  this.решено = изСундука ? Роща.сундукССаженцами(мир, дом) : СУНДУК_НЕ_НУЖЕН;
                  return this.решено != null;
               }

               return false;
            }
         }

         return false;
      }
   }

   private void пошёл(BoryaEntity who) {
      this.шаг = Шаг.ИДТИ;
      this.начал = who.tickCount;
      this.посылка.сброс();
      Роща роща = who.роща();
      McFriendFabric.LOGGER.info("Боря: роща — с собой {} саженцев, иду сажать в {}{}", new Object[]{Роща.вМешке(who), роща.середина().toShortString(), роща.досадить() ? " (досаживаю)" : ""});
      if (Роща.тыРядом(who) && who.запасБлоков().уСвоегоДома(who)) {
         Remark.сказать(who, Lines.РОЩА_ИДУ, this, роща.метки());
      }

   }

   public void begin(BoryaEntity who) {
      this.шаг = Шаг.ВЗЯТЬ;
      this.кончил = this.решено == null;
      this.назадНачат = false;
      this.начал = who.tickCount;
      this.посылка.сброс();
      this.сажалка.сброс();
      who.роща().отпустить();
      if (!this.кончил) {
         if (this.решено == СУНДУК_НЕ_НУЖЕН) {
            this.пошёл(who);
         } else {
            this.сундук.начать(who, this.решено);
            McFriendFabric.LOGGER.info("Боря: роща — беру саженцы из сундука {}, с собой {}", this.решено.toShortString(), Роща.вМешке(who));
         }
      }

      this.решено = null;
   }

   public void tick(BoryaEntity who) {
      if (!this.кончил) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            Роща var6 = who.роща();
            switch (this.шаг.ordinal()) {
               case 0:
                  ДоСундука.Итог итог = this.сундук.тик(мир, who, (ящик) -> Роща.взять(who, ящик, var6.надо(мир) - Роща.клетокВМешке(who)));
                  if (итог == ДоСундука.Итог.ИДЁТ) {
                     return;
                  }

                  if (итог != ДоСундука.Итог.НЕ_ДОШЁЛ && Роща.вМешке(who) != 0) {
                     this.пошёл(who);
                     break;
                  }

                  McFriendFabric.LOGGER.info("Боря: роща — из сундука ничего не взял ({})", итог == ДоСундука.Итог.ГОТОВО ? "пусто" : "не дошёл");
                  this.кончил = true;
                  return;
               case 1:
                  BlockPos ц = var6.середина();
                  if (ц == null) {
                     this.назад();
                     return;
                  }

                  if (Math.hypot(who.getX() - ((double)ц.getX() + (double)0.5F), who.getZ() - ((double)ц.getZ() + (double)0.5F)) <= (double)8.0F) {
                     if (this.посылка.идёт(who)) {
                        who.stop();
                     }

                     this.сажалка.начать(мир, who, var6);
                     this.шаг = Шаг.САЖАТЬ;
                     return;
                  }

                  if (who.tickCount - this.начал > 2400) {
                     McFriendFabric.LOGGER.info("Боря: роща — до рощи не дошёл, несу саженцы назад");
                     this.назад();
                     return;
                  }

                  this.посылка.к(who, ц, Vec3.atBottomCenterOf(ц), (double)2.0F);
                  break;
               case 2:
                  if (!this.сажалка.тик(мир, who, var6)) {
                     return;
                  }

                  McFriendFabric.LOGGER.info("Боря: роща — посадил {}, саженцев с собой {}", this.сажалка.посадил(), Роща.вМешке(who));
                  var6.досадить(false);
                  if (Роща.вМешке(who) > 0) {
                     this.назад();
                  } else if (!who.запасБлоков().уСвоегоДома(who)) {
                     this.шаг = Шаг.ДОМОЙ;
                     this.домой.начать(who);
                  } else {
                     this.кончил = true;
                  }
                  break;
               case 3:
                  if (!this.назадНачат) {
                     HomeMemory.Дом дом = who.дом().дом();
                     BlockPos с = дом == null ? null : Роща.сундукСМестом(мир, who, дом);
                     if (с == null) {
                        this.кончил = true;
                        return;
                     }

                     this.сундук.начать(who, с);
                     this.назадНачат = true;
                  }

                  if (this.сундук.тик(мир, who, (ящик) -> Box.move(who.bag(), ящик, Роща::саженец, Integer.MAX_VALUE)) != ДоСундука.Итог.ИДЁТ) {
                     McFriendFabric.LOGGER.info("Боря: роща — остаток в сундук, с собой {}", Роща.вМешке(who));
                     this.кончил = true;
                  }
                  break;
               case 4:
                  if (this.домой.тик(мир, who)) {
                     this.кончил = true;
                  }
            }

            return;
         }
      }

   }

   private void назад() {
      this.шаг = Шаг.НАЗАД;
      this.назадНачат = false;
   }

   public boolean done(BoryaEntity who) {
      if (!this.кончил) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            if (this.шаг != Шаг.ИДТИ && this.шаг != Шаг.САЖАТЬ) {
               return false;
            }

            return Роща.пораБросить(мир, who) || Роща.льёт(мир, who.роща().середина());
         }
      }

      return true;
   }

   public void end(BoryaEntity who) {
      Роща роща = who.роща();
      boolean перебили = !this.кончил && (this.шаг == Шаг.ИДТИ || this.шаг == Шаг.САЖАТЬ) && Роща.вМешке(who) > 0;
      if (перебили) {
         роща.досадить(true);
         McFriendFabric.LOGGER.info("Боря: роща — посадку перебили, с собой {} саженцев: досажу потом", Роща.вМешке(who));
      }

      Level var5 = who.level();
      if (var5 instanceof ServerLevel мир) {
         this.сундук.закрыть(мир);
         if (перебили && Роща.льёт(мир, роща.середина())) {
            роща.держать(мир.getGameTime());
         }

         this.смотрелВ = перебили ? -4611686018427387904L : мир.getGameTime();
      }

      this.сундук.стоп(who);
      if (this.посылка.идёт(who)) {
         who.stop();
      }

      this.сажалка.стоп(who);
      this.сажалка.сброс();
      this.домой.стоп(who);
      this.кончил = false;
      this.шаг = Шаг.ВЗЯТЬ;
   }

   public String doing() {
      return this.шаг.name().toLowerCase(Locale.ROOT);
   }

   private static enum Шаг {
      ВЗЯТЬ,
      ИДТИ,
      САЖАТЬ,
      НАЗАД,
      ДОМОЙ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{ВЗЯТЬ, ИДТИ, САЖАТЬ, НАЗАД, ДОМОЙ};
      }
   }
}
