package net.donila.friend.task;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;


import java.util.Locale;
import net.donila.friend.McFriendFabric;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
public final class ПослеСна implements Task {
   static final int RANK = 12;
   static final double БЛИЖЕ = (double)3.0F;
   static final int ПЕШКОМ = 300;
   static final long ЖИВЁТ = 2400L;
   static final double ЗА_СПИНОЙ = (double)6.0F;
   private Player ты;
   private int с;
   private final Посылка посылка = new Посылка();
   private int trip = -1;
   private boolean кончил;
   private boolean вРуке;

   public String name() {
      return "после сна в шахте";
   }

   public String doing() {
      return "несёт тебе кровать";
   }

   public int rank() {
      return 12;
   }

   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         if (!who.isSleeping() && !who.вОбмороке()) {
            Level var3 = who.level();
            if (var3 instanceof ServerLevel) {
               ServerLevel мир = (ServerLevel)var3;
               Кирка к = who.кирка();
               boolean проснулся = к.проснулсяВ >= 0L && мир.getGameTime() - к.проснулсяВ <= 2400L;
               if (!проснулся && к.проснулсяВ >= 0L) {
                  к.проснулсяВ = -1L;
               }

               return (к.несётКровать && естьКровать(who) || проснулся) && Кирка.ты(мир, who, (double)512.0F) != null;
            }
         }

         return false;
      }
   }

   public void begin(BoryaEntity who) {
      this.кончил = false;
      this.с = who.tickCount;
      this.посылка.сброс();
      this.trip = -1;
      this.вРуке = false;
      Level var3 = who.level();
      if (!(var3 instanceof ServerLevel мир)) {
         this.кончил = true;
      } else {
         Кирка var4 = who.кирка();
         this.ты = Кирка.ты(мир, who, (double)512.0F);
         if (!var4.несётКровать) {
            var4.проснулсяВ = -1L;
            if (var4.тыБылТут || this.ты == null) {
               if (this.ты != null) {
                  Remark.сказать(who, Lines.СОН_ТЫ_ТУТ, (Object)null);
               }

               McFriendFabric.LOGGER.info("Боря: сон в шахте — проснулся, ты рядом: кровать оставил");
               this.кончил = true;
               return;
            }

            if (!this.снять(who, мир, var4.кроватьПослеСна)) {
               McFriendFabric.LOGGER.info("Боря: сон в шахте — проснулся, тебя нет, а кровати уже нет: иду к тебе");
               this.кончил = true;
               return;
            }

            var4.несётКровать = true;
         }

         this.показать(who);
         McFriendFabric.LOGGER.info("Боря: сон в шахте — несу тебе кровать, ты в {} бл", String.format(Locale.ROOT, "%.0f", who.distanceTo(this.ты)));
         if ((double)who.distanceTo(this.ты) > (double)60.0F) {
            this.перенестись(who);
         }

      }
   }

   static boolean естьКровать(BoryaEntity who) {
      for(int i = 0; i < who.bag().getContainerSize(); ++i) {
         if (who.bag().getItem(i).getItem() instanceof BedItem) {
            return true;
         }
      }

      return false;
   }

   static BlockPos изголовье(BlockPos где, BlockState s) {
      return s.getValue(BedBlock.PART) == BedPart.HEAD ? где.immutable() : где.relative((Direction)s.getValue(BedBlock.FACING)).immutable();
   }

   private boolean снять(BoryaEntity who, ServerLevel мир, BlockPos где) {
      if (где != null && мир.getBlockState(где).getBlock() instanceof BedBlock) {
         BlockState s = мир.getBlockState(где);
         BlockPos голова = изголовье(где, s);
         BlockState г = мир.getBlockState(голова);
         if (г.getBlock() instanceof BedBlock && !голова.equals(who.кровать().где())) {
            ItemStack кровать = new ItemStack(г.getBlock());
            Container var9 = who.bag();
            if (var9 instanceof SimpleContainer) {
               SimpleContainer мешок = (SimpleContainer)var9;
               if (мешок.canAddItem(кровать)) {
                  BlockPos ноги = голова.relative(((Direction)г.getValue(BedBlock.FACING)).getOpposite());
                  BlockState н = мир.getBlockState(ноги);
                  who.swing(InteractionHand.MAIN_HAND);
                  мир.destroyBlock(голова, false, who);
                  if (н.getBlock() instanceof BedBlock) {
                     мир.levelEvent(2001, ноги, Block.getId(н));
                     if (мир.getBlockState(ноги).getBlock() instanceof BedBlock) {
                        мир.removeBlock(ноги, false);
                     }
                  }

                  мешок.addItem(кровать);
                  McFriendFabric.LOGGER.info("Боря: сон в шахте — снял кровать {}, несу тебе", голова.toShortString());
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void показать(BoryaEntity who) {
      for(int i = 0; i < who.bag().getContainerSize(); ++i) {
         ItemStack s = who.bag().getItem(i);
         if (s.getItem() instanceof BedItem) {
            who.setItemSlot(EquipmentSlot.OFFHAND, s.copyWithCount(1));
            who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
            this.вРуке = true;
            return;
         }
      }

   }

   private void убрать(BoryaEntity who) {
      if (this.вРуке && who.getOffhandItem().getItem() instanceof BedItem) {
         who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
         who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
      }

      this.вРуке = false;
   }

   public void tick(BoryaEntity who) {
      if (!this.кончил && this.ты != null) {
         if (!this.ты.isAlive()) {
            this.кончил = true;
         } else if ((double)who.distanceTo(this.ты) <= (double)3.0F) {
            who.stop();
            Gaze.at(who, this.ты.getEyePosition());
            Remark.сказать(who, Lines.СОН_ТЫ_НЕДАЛЕКО, (Object)null);
            this.кинуть(who);
         } else if (who.tickCount - this.с <= 300 && !((double)who.distanceTo(this.ты) > (double)60.0F) || !this.перенестись(who)) {
            if (this.посылка.пора(who, this.ты.position(), (double)2.0F)) {
               BlockPos к = Spots.near(who.level(), Spots.of(who.level()), this.ты.blockPosition(), 1, 2, 2, 2, who.blockPosition(), (double)who.getBbHeight());
               this.посылка.кТебе(who, к != null ? к : this.ты.blockPosition(), this.ты.position(), (double)2.0F);
               this.trip = who.trip();
            }

         }
      }
   }

   private boolean перенестись(BoryaEntity who) {
      if (!Teleport.заСпину(who, this.ты, (double)6.0F) && !Teleport.поближе(who, this.ты)) {
         return false;
      } else {
         Gaze.at(who, this.ты.getEyePosition());
         Remark.сказать(who, Lines.СОН_ОДИН_ДАЛЕКО, (Object)null);
         this.кинуть(who);
         McFriendFabric.LOGGER.info("Боря: сон в шахте — проснулся один, ты далеко: перенёсся к тебе с кроватью");
         return true;
      }
   }

   private void кинуть(BoryaEntity who) {
      this.убрать(who);

      for(int i = 0; i < who.bag().getContainerSize(); ++i) {
         ItemStack s = who.bag().getItem(i);
         if (s.getItem() instanceof BedItem) {
            ItemStack одна = s.split(1);
            who.bag().setItem(i, s.isEmpty() ? ItemStack.EMPTY : s);
            ItemEntity лежит = Toss.подНоги(who, одна, this.ты.position());
            McFriendFabric.LOGGER.info("Боря: сон в шахте — кинул тебе кровать {}", лежит == null ? "(не вышло)" : лежит.blockPosition().toShortString());
            break;
         }
      }

      who.кирка().несётКровать = false;
      this.кончил = true;
   }

   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.убрать(who);
      Gaze.отпустить(who, this.ты != null ? this.ты.getEyePosition() : null);
      this.ты = null;
      this.trip = -1;
   }
}
