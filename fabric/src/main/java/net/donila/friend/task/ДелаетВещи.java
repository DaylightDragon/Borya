package net.donila.friend.task;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.Container;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.donila.friend.McFriendFabric;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.wood.Request;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
public final class ДелаетВещи implements Task, Мастерит {
   static final int RANK = 1;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
   static final int У_СУНДУКА = 10;
   static final int ДОЙТИ = 1200;
   static final int ЖДАТЬ_ОТВЕТ = 1200;
   static final double К_ТЕБЕ = (double)3.5F;
   private Шаг решено;
   private Шаг шаг;
   private boolean кончил;
   private BlockPos сундук;
   private ДеревянныеВещи.Вещь вещь;
   private ДеревянныеВещи.Ступень ступень;
   private BlockPos верстак;
   private boolean временный;
   private final List<ДеревянныеВещи.Заказ> делать = new ArrayList();
   private int камняНадо;
   private Мастерская мастерская;
   private final List<ЖелезныеВещи.Доспех> доспехи = new ArrayList();
   private Плавильня плавильня;
   private BlockPos печка;
   private int железаНадо;
   private boolean ставитПечку;
   private boolean просилВернуть;
   private boolean сказалСломал;
   private Ставит ставит;
   private BlockPos куда;
   private boolean уТебя;
   private long ждётДо;
   private Player ты;
   private int trip = -1;
   private BlockPos послан;
   private long идтиНеРаньше;
   private int неВышло;
   private long шагС;
   private boolean уСундука;
   private BlockPos открыт;
   private long паузаДо;
   private boolean переложил;
   private Vec3 тыСтоял;
   static final double ТЫ_СДВИНУЛСЯ = (double)3.0F;

   public String name() {
      if (this.шаг == null) {
         return "делает себе вещи";
      } else {
         String var10000;
         switch (this.шаг.ordinal()) {
            case 0 -> var10000 = "берёт инструмент из сундука";
            case 1 -> var10000 = "берёт дерево из сундука";
            case 2 -> var10000 = "ставит верстак";
            case 3 -> var10000 = this.мастерская != null && this.мастерская.сейчас() != null ? this.мастерская.сейчас().дело() : "делает себе вещи";
            case 4 -> var10000 = "кладёт дерево в сундук";
            case 5 -> var10000 = "идёт за деревом";
            case 6 -> var10000 = "просит дерево";
            case 7 -> var10000 = "забирает свой верстак";
            case 8 -> var10000 = "берёт булыжник из сундука";
            case 9 -> var10000 = "просит булыжник";
            case 10 -> var10000 = "делает себе вещи";
            case 11 -> var10000 = "идёт за камнем";
            case 12 -> var10000 = "берёт железо из сундука";
            case 13 -> var10000 = "берёт топливо из сундука";
            case 14 -> var10000 = "просит железо";
            case 15 -> var10000 = "ставит печку";
            case 16 -> var10000 = "плавит железо";
            case 17 -> var10000 = "просит вернуть";
            case 18 -> var10000 = "подбирает своё у печки";
            case 19 -> var10000 = "забирает свою печку";
            case 20 -> var10000 = "просит булыжник";
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      }
   }

   public ItemStack мастерит() {
      return this.шаг == Шаг.ДЕЛАЕТ && this.мастерская != null ? this.мастерская.мастерит() : ItemStack.EMPTY;
   }

   static boolean делаетРядомСТобой(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof ДелаетВещи д) {
         if (д.тыСтоял != null) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   static boolean тыУшёл(BoryaEntity who) {
      Task var2 = who.tasks().current();
      if (var2 instanceof ДелаетВещи д) {
         if (д.тыСтоял != null) {
            Player ты = ДеревянныеВещи.тыРядом(who);
            return ты == null || ты.position().distanceTo(д.тыСтоял) > (double)3.0F;
         }
      }

      return false;
   }

   public String doing() {
      String var10000 = this.шаг == null ? "" : this.шаг.name().toLowerCase();
      return var10000 + (this.делать.isEmpty() ? "" : " " + String.valueOf(this.делать)) + (this.доспехи.isEmpty() ? "" : " " + String.valueOf(this.доспехи)) + (this.ставит == null ? "" : ", верстак: " + this.ставит.name().toLowerCase());
   }

   public int rank() {
      return 1;
   }

   public boolean claims(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (ДеревянныеВещи.добыча() && !who.ordered() && !who.isSleeping() && !who.isInWater() && !who.вОбмороке() && (!who.злится() || who.злитсяЗаПечку()) && who.дрова() == null) {
            Task сейчас = who.tasks().current();
            if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle) && !(сейчас instanceof УВхода)) {
               return false;
            }

            if (who.tickCount % 40 != 0) {
               return false;
            }

            this.решено = this.решить(who, мир);
            return this.решено != null;
         }
      }

      return false;
   }

   private Шаг решить(BoryaEntity who, ServerLevel мир) {
      ЗапасДерева з = who.запасДерева();
      HomeMemory.Дом дом = who.дом().дом();
      List<ДеревянныеВещи.Заказ> нужны = ДеревянныеВещи.нужны(who);
      this.делать.clear();
      this.сундук = null;
      this.вещь = null;
      this.ступень = null;
      this.верстак = null;
      this.камняНадо = 0;
      this.доспехи.clear();
      this.печка = null;
      this.железаНадо = 0;
      ЖелезныеВещи.Расклад жр = null;
      if (ЖелезныеВещи.делает()) {
         who.запасЖелеза().пересчитать();
         жр = who.запасЖелеза().расклад(who, мир);
         Шаг срочно = this.железоСрочно(who, мир);
         if (срочно != null) {
            return срочно;
         }
      }

      BlockPos уличный = з.уличныйВерстак();
      if (уличный != null) {
         if (мир.isLoaded(уличный) && мир.getBlockState(уличный).is(Blocks.CRAFTING_TABLE)) {
            if ((дом == null || верстакДома(who, мир, дом, уличный)) && уличный.distSqr(who.blockPosition()) <= (double)1024.0F) {
               this.верстак = уличный;
               return Шаг.УЛИЧНЫЙ;
            }
         } else {
            з.уличныйВерстак((BlockPos)null);
         }
      }

      if (дом == null && ДеревянныеВещи.тыРядом(who) == null) {
         return null;
      } else {
         ДеревянныеВещи.Дерево вМешке = ДеревянныеВещи.вМешке(who);
         if (нужны.isEmpty()) {
            Шаг железный = жр == null ? null : this.железо(who, мир, жр, дом);
            if (железный != null) {
               return железный;
            } else if (жр != null && !жр.доспехиСейчас.isEmpty()) {
               this.доспехи.addAll(жр.доспехиСейчас);
               return this.дерево(who, мир, з, дом, вМешке);
            } else if (!ДеревянныеВещи.наборПолон(who)) {
               return вМешке.вДосках() >= ДеревянныеВещи.досокНаНабор(who) ? Шаг.НАБОР : this.дерево(who, мир, з, дом, вМешке);
            } else if (дом != null && who.запасБлоков().уСвоегоДома(who) && лишнееДерево(who) > 0) {
               this.сундук = ДеревянныеВещи.сундукКуда(who, мир, ДеревянныеВещи::дерево);
               return this.сундук != null ? Шаг.ЛИШНЕЕ : null;
            } else {
               return жр == null ? null : this.железоПотом(who, мир, жр, дом);
            }
         } else {
            if (дом != null) {
               for(ДеревянныеВещи.Заказ з1 : нужны) {
                  ДеревянныеВещи.Вещь в = з1.вещь();
                  List<ItemStack> мои = ДеревянныеВещи.мои(who, в);

                  for(BlockPos p : ДеревянныеВещи.сундукиДома(who, мир)) {
                     Container ящик = Box.at(мир, p);
                     if (ящик != null && !ДеревянныеВещи.готоваяВ(ящик, в, мои, з1.ступень()).isEmpty()) {
                        this.сундук = p;
                        this.вещь = в;
                        this.ступень = з1.ступень();
                        return Шаг.ГОТОВОЕ;
                     }
                  }
               }
            }

            Шаг железный = жр == null ? null : this.железо(who, мир, жр, дом);
            if (железный != null) {
               return железный;
            } else {
               int камняУНего = ДеревянныеВещи.камняУНего(who);
               int камняНаВсе = ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(нужны));
               if (дом != null && камняНаВсе > камняУНего) {
                  BlockPos сКамнем = ДеревянныеВещи.сундукС(who, мир, ДеревянныеВещи::камень);
                  if (сКамнем != null) {
                     Container сам = who.bag();
                     if (сам instanceof МешокБори) {
                        МешокБори мешок = (МешокБори)сам;
                        if (мешок.canAddItem(new ItemStack(Items.COBBLESTONE))) {
                           this.сундук = сКамнем;
                           this.камняНадо = камняНаВсе - камняУНего;
                           return Шаг.КАМЕНЬ;
                        }
                     }
                  }
               }

               List<ДеревянныеВещи.Заказ> ждутЕщё = ДеревянныеВещи.ждутКамня(нужны, камняУНего);
               if (!ждутЕщё.isEmpty() && дом != null && з.лесенка() != null && who.blockPosition().distSqr(з.лесенка()) < (double)256.0F && Кирка.ступеньКирки() >= 1 && who.естьКирка() && ЗапасБлоков.днём(мир) && !Sleep.тыЛёг(мир, who) && who.meters().value("энергия") >= (double)5.0F) {
                  this.камняНадо = ДеревянныеВещи.камняНа(ждутЕщё);
                  return Шаг.КОПАТЬ_КАМЕНЬ;
               } else {
                  this.делать.addAll(ДеревянныеВещи.сделаетИз(who, мир, нужны, камняУНего));
                  if (жр != null) {
                     this.доспехи.addAll(жр.доспехиСейчас);
                  }

                  if (!this.пусто()) {
                     return this.дерево(who, мир, з, дом, вМешке);
                  } else {
                     List<ДеревянныеВещи.Заказ> ждут = ДеревянныеВещи.ждутКамня(нужны, камняУНего);
                     if (!ждут.isEmpty()) {
                        boolean сам = ДеревянныеВещи.добудетСам(who, мир, ДеревянныеВещи.Ступень.КАМЕНЬ);
                        if (!сам && !з.камняПросил() && ДеревянныеВещи.тыРядом(who) != null) {
                           return Шаг.КАМЕНЬ_ДАЙ;
                        } else if (дом != null && сам && who.естьКирка() && ЗапасБлоков.днём(мир) && !Wood.дождь(мир, who) && !Sleep.тыЛёг(мир, who) && who.meters().value("энергия") >= (double)5.0F) {
                           this.камняНадо = ДеревянныеВещи.камняНа(ждут);
                           return Шаг.КОПАТЬ_КАМЕНЬ;
                        } else if (!ДеревянныеВещи.наборПолон(who)) {
                           return вМешке.вДосках() >= ДеревянныеВещи.досокНаНабор(who) ? Шаг.НАБОР : this.дерево(who, мир, з, дом, вМешке);
                        } else {
                           return жр == null ? null : this.железоПотом(who, мир, жр, дом);
                        }
                     } else {
                        return жр == null ? null : this.железоПотом(who, мир, жр, дом);
                     }
                  }
               }
            }
         }
      }
   }

   private Шаг дерево(BoryaEntity who, ServerLevel мир, ЗапасДерева з, HomeMemory.Дом дом, ДеревянныеВещи.Дерево вМешке) {
      BlockPos рядом = верстакДома(who, мир, дом);
      boolean верстакЕсть = рядом != null || ДеревянныеВещи.верстакВМешке(who);
      ДеревянныеВещи.Дерево всего = дом == null ? вМешке : вМешке.плюс(ДеревянныеВещи.вСундуках(who, мир));
      int набор = this.пусто() ? ДеревянныеВещи.досокНаНабор(who) : 0;
      int надо = ДеревянныеВещи.досокНа(this.делать, !верстакЕсть && !this.пусто(), всего.палок()) + набор + this.досокСверх();
      if (всего.вДосках() >= надо) {
         if (вМешке.вДосках() < ДеревянныеВещи.досокНа(this.делать, !верстакЕсть && !this.пусто(), вМешке.палок()) + набор + this.досокСверх()) {
            this.сундук = ДеревянныеВещи.сундукС(who, мир, ДеревянныеВещи::дерево);
            return this.сундук != null ? Шаг.ДЕРЕВО : null;
         } else if (this.пусто()) {
            return Шаг.НАБОР;
         } else if (рядом != null) {
            this.верстак = рядом;
            return Шаг.ДЕЛАЕТ;
         } else {
            return Шаг.ВЕРСТАК;
         }
      } else if (!з.деревьевНет(мир)) {
         if (ЗапасБлоков.днём(мир) && !Wood.дождь(мир, who) && !Sleep.тыЛёг(мир, who) && !(who.meters().value("энергия") < (double)5.0F)) {
            return дом == null && ДеревянныеВещи.тыРядом(who) == null ? null : Шаг.ПОХОД;
         } else {
            return null;
         }
      } else {
         return !з.просилДерево() && ДеревянныеВещи.тыРядом(who) != null ? Шаг.ПРОСИТ : null;
      }
   }

   private static BlockPos верстакДома(BoryaEntity who, ServerLevel мир, HomeMemory.Дом дом) {
      return ДеревянныеВещи.верстакРядом(мир, дом == null ? who.blockPosition() : BlockPos.containing(дом.x(), (double)дом.низ(), дом.z()));
   }

   private static int лишнееДерево(BoryaEntity who) {
      ДеревянныеВещи.Дерево д = ДеревянныеВещи.вМешке(who);
      int держит = ДеревянныеВещи.наборСДосками() ? Math.min(д.досок(), 3) : 0;
      return Math.max(0, д.вДосках() - держит);
   }

   private static boolean верстакДома(BoryaEntity who, ServerLevel мир, HomeMemory.Дом дом, BlockPos кроме) {
      BlockPos центр = BlockPos.containing(дом.x(), (double)дом.низ(), дом.z());
      BlockPos в = ДеревянныеВещи.верстакРядом(мир, центр);
      return в != null && !в.equals(кроме) && BoryaBed.вДоме(дом, в);
   }

   public void begin(BoryaEntity who) {
      this.шаг = this.решено;
      this.решено = null;
      this.кончил = false;
      this.мастерская = null;
      this.временный = false;
      this.ставит = this.шаг != Шаг.ВЕРСТАК && this.шаг != Шаг.ПЕЧКА ? null : Ставит.СДЕЛАТЬ;
      this.ставитПечку = this.шаг == Шаг.ПЕЧКА;
      who.запасЖелеза().ставитПечку = this.ставитПечку;
      this.плавильня = this.шаг == Шаг.ПЛАВИТ && this.печка != null ? new Плавильня(this.печка) : null;
      this.просилВернуть = false;
      this.сказалСломал = false;
      this.куда = null;
      this.уТебя = false;
      this.ты = null;
      this.trip = -1;
      this.послан = null;
      this.неВышло = 0;
      this.шагС = who.level().getGameTime();
      this.уСундука = false;
      this.открыт = null;
      this.переложил = false;
      this.паузаДо = 0L;
      Player тыТут = who.дом().дом() == null ? ДеревянныеВещи.тыРядом(who) : null;
      this.тыСтоял = тыТут == null ? null : тыТут.position();
      McFriendFabric.LOGGER.info("Боря: добыча — {} {}{}{}", new Object[]{this.шаг, this.делать, this.доспехи.isEmpty() ? "" : " " + String.valueOf(this.доспехи), this.шаг == Шаг.КАМЕНЬ ? " (камня взять " + this.камняНадо + ")" : ""});
      if (this.шаг == Шаг.ДЕЛАЕТ && this.верстак != null) {
         this.мастерская = new Мастерская(this.верстак, this.очередь());
      }

   }

   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   public void end(BoryaEntity who) {
      if (this.мастерская != null) {
         this.мастерская.бросить(who);
      }

      if (this.плавильня != null) {
         this.плавильня.бросить(who);
         this.плавильня = null;
      }

      who.запасЖелеза().ставитПечку = false;
      if (this.открыт != null) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            Box.close(мир, this.открыт);
            this.открыт = null;
         }
      }

      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.trip = -1;
      who.вплавь(false);
      ЗапасДерева з = who.запасДерева();
      if (з.ждётОтвета() || this.ставит == Ставит.ЖДЁТ_ПОКАЗ) {
         з.вопрос = "";
         з.ответ = "";
         з.показКончен();
         if (this.ставит == Ставит.ЖДЁТ_ПОКАЗ) {
            this.показ(this.ты, false);
         }
      }

      if (this.временный && this.верстак != null) {
         Level var4 = who.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var4;
            if (мир.getBlockState(this.верстак).is(Blocks.CRAFTING_TABLE)) {
               if (this.верстак.distToCenterSqr(who.position()) <= (double)25.0F) {
                  ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
               } else {
                  з.уличныйВерстак(this.верстак);
               }
            }
         }
      }

      this.временный = false;
      this.мастерская = null;
      this.шаг = null;
      this.тыСтоял = null;
   }

   public void tick(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (this.шаг != null) {
            long сейчас = мир.getGameTime();
            if (who.отвечает()) {
               return;
            }

            switch (this.шаг.ordinal()) {
               case 0:
               case 1:
               case 4:
               case 8:
               case 12:
               case 13:
                  this.уСундука(who, мир, сейчас);
                  break;
               case 2:
               case 15:
                  this.верстак(who, мир, сейчас);
                  break;
               case 3:
                  this.делает(who, мир);
                  break;
               case 5:
                  this.поход(who, мир);
                  break;
               case 6:
                  this.просит(who, мир, сейчас);
                  break;
               case 7:
                  this.уличный(who, мир, сейчас);
                  break;
               case 9:
                  this.проситКамень(who, мир, сейчас);
                  break;
               case 10:
                  boolean полон = ДеревянныеВещи.собратьНабор(who, мир);
                  McFriendFabric.LOGGER.info("Боря: добыча — набор с собой {}: верстак {}, палок {}, досок {}", new Object[]{полон ? "собран" : "собран не весь", ДеревянныеВещи.верстакВМешке(who), Box.count(who.bag(), ДеревянныеВещи::палка), Box.count(who.bag(), ДеревянныеВещи::доска)});
                  this.кончил = true;
                  break;
               case 11:
                  who.запасДерева().копатьКамня(this.камняНадо);
                  McFriendFabric.LOGGER.info("Боря: добыча — камня не хватает на {}: иду копать себе {} камня", ДеревянныеВещи.ждутКамня(ДеревянныеВещи.нужны(who), ДеревянныеВещи.камняУНего(who)), this.камняНадо);
                  this.кончил = true;
                  break;
               case 14:
                  ResourceLocation var7 = Lines.ЖЕЛЕЗО_ДАЙ;
                  ЗапасЖелеза var8 = who.запасЖелеза();
                  Objects.requireNonNull(var8);
                  this.попросить(who, мир, сейчас, var7, var8::попросил, "железо");
                  break;
               case 16:
                  this.плавит(who, мир);
                  break;
               case 17:
                  this.верни(who, мир, сейчас);
                  break;
               case 18:
                  this.подобрать(who, мир, сейчас);
                  break;
               case 19:
                  this.уличнаяПечка(who, мир, сейчас);
                  break;
               case 20:
                  ResourceLocation var10004 = Lines.ПЕЧКА_КАМЕНЬ_ДАЙ;
                  ЗапасЖелеза var10005 = who.запасЖелеза();
                  Objects.requireNonNull(var10005);
                  this.попросить(who, мир, сейчас, var10004, var10005::попросилКамень, "булыжник на печку");
            }

            return;
         }
      }

      this.кончил = true;
   }

   private void уСундука(BoryaEntity who, ServerLevel мир, long сейчас) {
      if (this.сундук != null && мир.getBlockState(this.сундук).getBlock() instanceof ChestBlock) {
         if (!this.уСундука) {
            if (this.подойти(who, мир, this.сундук, 1.8)) {
               who.stop();
               this.trip = -1;
               Box.open(мир, this.сундук);
               this.открыт = this.сундук;
               Gaze.глазами(who, Vec3.atCenterOf(this.сундук));
               this.уСундука = true;
               this.паузаДо = сейчас + 10L;
            } else {
               if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
                  McFriendFabric.LOGGER.info("Боря: добыча — до сундука {} не дошёл", this.сундук.toShortString());
                  this.кончил = true;
               }

            }
         } else {
            Gaze.глазами(who, Vec3.atCenterOf(this.сундук));
            if (сейчас >= this.паузаДо) {
               if (!this.переложил) {
                  Container ящик = Box.at(мир, this.сундук);
                  if (ящик != null) {
                     switch (this.шаг.ordinal()) {
                        case 0:
                           this.взятьГотовое(who, ящик);
                           break;
                        case 1:
                           this.взятьДерево(who, ящик);
                        case 2:
                        case 3:
                        case 5:
                        case 6:
                        case 7:
                        case 9:
                        case 10:
                        case 11:
                        default:
                           break;
                        case 4:
                           this.положитьДерево(who, ящик);
                           break;
                        case 8:
                           this.взятьКамень(who, ящик);
                           break;
                        case 12:
                           this.взятьЖелезо(who, ящик);
                           break;
                        case 13:
                           this.взятьТопливо(who, ящик);
                     }

                     ящик.setChanged();
                  }

                  who.swing(InteractionHand.MAIN_HAND);
                  this.переложил = true;
                  this.паузаДо = сейчас + 10L;
               } else {
                  Box.close(мир, this.сундук);
                  this.открыт = null;
                  this.кончил = true;
               }
            }
         }
      } else {
         this.кончил = true;
      }
   }

   private void взятьГотовое(BoryaEntity who, Container ящик) {
      ItemStack готовая = ДеревянныеВещи.готоваяВ(ящик, this.вещь, ДеревянныеВещи.мои(who, this.вещь), this.ступень);
      if (!готовая.isEmpty()) {
         ItemStack взял = готовая.split(1);
         ItemStack остаток = who.stow(взял);
         if (!остаток.isEmpty()) {
            готовая.grow(остаток.getCount());
         } else {
            McFriendFabric.LOGGER.info("Боря: добыча — взял из сундука {}", взял.getItem());
         }
      }
   }

   private void взятьДерево(BoryaEntity who, Container ящик) {
      boolean верстакЕсть = верстакДома(who, (ServerLevel)who.level(), who.дом().дом()) != null || ДеревянныеВещи.верстакВМешке(who);
      int взял = 0;

      while(ДеревянныеВещи.вМешке(who).вДосках() < ДеревянныеВещи.досокНа(this.делать, !верстакЕсть && !this.пусто(), ДеревянныеВещи.вМешке(who).палок()) + (this.пусто() ? ДеревянныеВещи.досокНаНабор(who) : 0) + this.досокСверх()) {
         int было = взял;

         for(int i = 0; i < ящик.getContainerSize(); ++i) {
            ItemStack s = ящик.getItem(i);
            if (ДеревянныеВещи.дерево(s)) {
               ItemStack одно = s.split(1);
               ItemStack остаток = who.stow(одно);
               if (остаток.isEmpty()) {
                  ++взял;
                  break;
               }

               s.grow(остаток.getCount());
            }
         }

         if (взял == было) {
            break;
         }
      }

      McFriendFabric.LOGGER.info("Боря: добыча — взял из сундука дерева {} шт., в мешке {}", взял, ДеревянныеВещи.вМешке(who));
   }

   private void положитьДерево(BoryaEntity who, Container ящик) {
      int палокОставить = ДеревянныеВещи.наборНужен() ? 2 : 0;
      int досокОставить = ДеревянныеВещи.наборСДосками() ? 3 : 0;
      int сколько = Box.move(who.bag(), ящик, ДеревянныеВещи::бревно, Integer.MAX_VALUE);
      сколько += Box.move(who.bag(), ящик, ДеревянныеВещи::доска, Math.max(0, Box.count(who.bag(), ДеревянныеВещи::доска) - досокОставить));
      сколько += Box.move(who.bag(), ящик, ДеревянныеВещи::палка, Math.max(0, Box.count(who.bag(), ДеревянныеВещи::палка) - палокОставить));
      McFriendFabric.LOGGER.info("Боря: добыча — положил в сундук дерева {} шт.", сколько);
   }

   private void взятьКамень(BoryaEntity who, Container ящик) {
      int взял = 0;

      for(int i = 0; i < ящик.getContainerSize() && взял < this.камняНадо; ++i) {
         ItemStack s = ящик.getItem(i);
         if (ДеревянныеВещи.камень(s)) {
            int n = Math.min(s.getCount(), this.камняНадо - взял);
            ItemStack остаток = who.stow(s.split(n));
            взял += n - остаток.getCount();
            if (!остаток.isEmpty()) {
               s.grow(остаток.getCount());
               break;
            }
         }
      }

      McFriendFabric.LOGGER.info("Боря: добыча — взял из сундука камня {} (нужно было {}), у меня {}", new Object[]{взял, this.камняНадо, ДеревянныеВещи.камняУНего(who)});
   }

   private void верстак(BoryaEntity who, ServerLevel мир, long сейчас) {
      ЗапасДерева з = who.запасДерева();
      HomeMemory.Дом дом = who.дом().дом();
      switch (this.ставит.ordinal()) {
         case 0:
            label267: {
               if (this.ставитПечку) {
                  if (Печка.вМешке(who) || Печка.сделать(who, мир)) {
                     break label267;
                  }
               } else if (ДеревянныеВещи.верстакВМешке(who) || ДеревянныеВещи.сделатьВерстак(who, мир)) {
                  break label267;
               }

               McFriendFabric.LOGGER.info("Боря: добыча — {}", this.ставитПечку ? "на печку не хватило булыжника" : "на верстак не хватило досок");
               this.кончил = true;
               return;
            }

            this.ставит = Ставит.РЕШИТЬ;
            break;
         case 1:
            if (дом == null) {
               this.куда = ДеревянныеВещи.гдеПоставить(мир, who, who.blockPosition());
               this.временный = true;
               this.ставит = Ставит.ПОСТАВИТЬ;
            } else if ((this.ты = ДеревянныеВещи.тыРядом(who)) != null) {
               this.ставит = Ставит.К_ТЕБЕ;
               this.шагС = сейчас;
            } else {
               this.куда = this.наУлице(who, мир, дом);
               this.ставит = Ставит.ИДТИ;
               this.шагС = сейчас;
            }

            if (this.ставит != Ставит.К_ТЕБЕ && this.куда == null) {
               McFriendFabric.LOGGER.info("Боря: добыча — некуда поставить верстак");
               this.кончил = true;
            }
            break;
         case 2:
            if (this.ты != null && this.ты.isAlive() && !((double)this.ты.distanceTo(who) > (double)32.0F)) {
               if (!this.подойти(who, мир, this.ты.blockPosition(), (double)3.5F)) {
                  if (сейчас - this.шагС > 1200L) {
                     this.кончил = true;
                  }

                  return;
               }

               who.stop();
               this.trip = -1;
               з.вопрос = "верстак";
               з.ответ = "";
               this.ждётДо = сейчас + 1200L;
               Remark.сказать(who, this.ставитПечку ? Lines.ПЕЧКА_ГДЕ : Lines.ВЕРСТАК_ГДЕ, this);
               McFriendFabric.LOGGER.info("Боря: добыча — спрашиваю, где поставить {}", this.ставитПечку ? "печку" : "верстак");
               this.ставит = Ставит.ЖДЁТ_ОТВЕТ;
               break;
            }

            this.ставит = Ставит.РЕШИТЬ;
            this.ты = null;
            this.куда = this.наУлице(who, мир, дом);
            this.ставит = this.куда != null ? Ставит.ИДТИ : Ставит.РЕШИТЬ;
            if (this.куда == null) {
               this.кончил = true;
            }

            return;
         case 3:
            if (this.ты != null) {
               Gaze.глазами(who, this.ты.getEyePosition());
            }

            if ("покажу".equals(з.ответ) && this.ты != null) {
               з.вопрос = "";
               з.ответ = "";
               з.ждатьПоказа(this.ты.getUUID());
               this.показ(this.ты, true);
               this.ждётДо = сейчас + 1200L;
               who.ответить(this.ставитПечку ? Lines.ПЕЧКА_ПОКАЖУ : Lines.ВЕРСТАК_ПОКАЖУ, this.ты);
               this.ты.displayClientMessage(Component.translatable(this.ставитПечку ? "mcfriend.furnace.show" : "mcfriend.table.show"), true);
               this.ставит = Ставит.ЖДЁТ_ПОКАЗ;
               McFriendFabric.LOGGER.info("Боря: добыча — «Сейчас покажу»: жду твой щелчок по блоку");
               return;
            }

            boolean где = "где хочешь".equals(з.ответ);
            if (где || сейчас > this.ждётДо) {
               з.вопрос = "";
               з.ответ = "";
               if (где && this.ты != null) {
                  who.ответить(this.ставитПечку ? Lines.ПЕЧКА_ГДЕ_ХОЧЕШЬ : Lines.ВЕРСТАК_ГДЕ_ХОЧЕШЬ, this.ты);
               }

               this.куда = this.уСебя(who, мир, дом);
               this.уТебя = this.ты != null;
               this.ставит = this.куда != null ? Ставит.ИДТИ : Ставит.РЕШИТЬ;
               this.шагС = сейчас;
               McFriendFabric.LOGGER.info("Боря: добыча — {}: ставлю у себя {}", где ? "«Ставь где хочешь»" : "ответа нет", this.куда);
               if (this.куда == null) {
                  this.кончил = true;
               }
            }
            break;
         case 4:
            BlockPos показано = з.показано();
            if (this.ты != null) {
               Gaze.глазами(who, this.ты.getEyePosition());
            }

            if (показано != null) {
               з.показКончен();
               this.показ(this.ты, false);
               this.куда = показано;
               this.уТебя = true;
               this.ставит = Ставит.ИДТИ;
               this.шагС = сейчас;
               McFriendFabric.LOGGER.info("Боря: добыча — ты показал место верстаку {}", показано.toShortString());
            } else if (сейчас > this.ждётДо) {
               з.показКончен();
               this.показ(this.ты, false);
               this.куда = this.уСебя(who, мир, дом);
               this.уТебя = this.ты != null;
               this.ставит = this.куда != null ? Ставит.ИДТИ : Ставит.РЕШИТЬ;
               this.шагС = сейчас;
               if (this.куда == null) {
                  this.кончил = true;
               }
            }
            break;
         case 5:
            if (this.подойти(who, мир, this.куда, (double)2.5F)) {
               who.stop();
               this.trip = -1;
               this.ставит = Ставит.ПОСТАВИТЬ;
            } else if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
               McFriendFabric.LOGGER.info("Боря: добыча — до места верстака {} не дошёл", this.куда.toShortString());
               this.кончил = true;
            }
            break;
         case 6:
            if (this.куда == null || !ДеревянныеВещи.можноПоставить(мир, who, this.куда)) {
               this.куда = ДеревянныеВещи.гдеПоставить(мир, who, this.куда != null ? this.куда : who.blockPosition());
            }

            Gaze.глазами(who, this.куда == null ? who.getEyePosition() : Vec3.atCenterOf(this.куда));
            if (this.ставитПечку) {
               if (this.куда != null && Печка.поставить(who, мир, this.куда)) {
                  who.запасЖелеза().печка(this.куда, дом != null && !BoryaBed.вДоме(дом, this.куда));
                  McFriendFabric.LOGGER.info("Боря: добыча — поставил печку {}{}", this.куда.toShortString(), who.запасЖелеза().уличная() ? " на улице" : "");
                  if (this.уТебя && this.ты != null && (double)this.ты.distanceTo(who) <= (double)16.0F) {
                     who.ответить(Lines.ПЕЧКА_ПОСТАВИЛ, this.ты);
                  }

                  this.кончил = true;
                  return;
               }

               McFriendFabric.LOGGER.info("Боря: добыча — печку поставить не вышло");
               this.кончил = true;
               return;
            }

            if (this.куда == null || !ДеревянныеВещи.поставитьВерстак(who, мир, this.куда)) {
               McFriendFabric.LOGGER.info("Боря: добыча — верстак поставить не вышло");
               this.кончил = true;
               return;
            }

            this.верстак = this.куда;
            McFriendFabric.LOGGER.info("Боря: добыча — поставил верстак {}{}", this.куда.toShortString(), this.временный ? " на время" : "");
            if (дом != null && !BoryaBed.вДоме(дом, this.куда)) {
               з.уличныйВерстак(this.куда);
            }

            if (!this.временный && this.уТебя && this.ты != null && (double)this.ты.distanceTo(who) <= (double)16.0F) {
               who.ответить(Lines.ВЕРСТАК_ПОСТАВИЛ, this.ты);
            }

            this.шаг = Шаг.ДЕЛАЕТ;
            this.мастерская = new Мастерская(this.верстак, this.очередь());
      }

   }

   private void показ(Player ты, boolean on) {
      if (ты instanceof ServerPlayer игрок) {
         if (ServerPlayNetworking.canSend(игрок, ВерстакПоказ.TYPE)) {
            ServerPlayNetworking.send(игрок, new ВерстакПоказ(on, this.ставитПечку));
         }
      }

   }

   private BlockPos уСебя(BoryaEntity who, ServerLevel мир, HomeMemory.Дом дом) {
      BlockPos кровать = who.кровать().где();
      if (кровать != null) {
         BlockPos у = ДеревянныеВещи.гдеПоставить(мир, who, кровать);
         if (у != null && (дом == null || BoryaBed.вДоме(дом, у))) {
            return у;
         }
      }

      return ДеревянныеВещи.гдеПоставить(мир, who, who.blockPosition());
   }

   private BlockPos наУлице(BoryaEntity who, ServerLevel мир, HomeMemory.Дом дом) {
      if (дом == null) {
         return ДеревянныеВещи.гдеПоставить(мир, who, who.blockPosition());
      } else {
         BlockPos лучшее = null;
         double лучше = Double.MAX_VALUE;
         int cx = (int)Math.floor(дом.x());
         int cz = (int)Math.floor(дом.z());

         for(int dx = -16; dx <= 16; ++dx) {
            for(int dz = -16; dz <= 16; ++dz) {
               double отКрая = ЗапасБлоков.отКраяДома(дом, (double)(cx + dx) + (double)0.5F, (double)(cz + dz) + (double)0.5F);
               if (!(отКрая < (double)2.0F) && !(отКрая > (double)6.0F)) {
                  for(int y = дом.низ() - 2; y <= дом.низ() + 2; ++y) {
                     BlockPos p = new BlockPos(cx + dx, y, cz + dz);
                     double д = p.distToCenterSqr(who.position());
                     if (д < лучше && !BoryaBed.вДоме(дом, p) && ДеревянныеВещи.можноПоставить(мир, who, p) && мир.canSeeSky(p)) {
                        лучше = д;
                        лучшее = p.immutable();
                     }
                  }
               }
            }
         }

         return лучшее;
      }
   }

   public static InteractionResult щелчок(Player игрок, Level level, InteractionHand рука, BlockHitResult куда) {
      if (!level.isClientSide() && level instanceof ServerLevel мир) {
         if (рука == InteractionHand.MAIN_HAND) {
            for(BoryaEntity б : мир.getEntitiesOfClass(BoryaEntity.class, игрок.getBoundingBox().inflate((double)64.0F))) {
               if (б.запасДерева().ждётПоказа(игрок.getUUID())) {
                  BlockPos клетка = мир.getBlockState(куда.getBlockPos()).canBeReplaced() ? куда.getBlockPos() : куда.getBlockPos().relative(куда.getDirection());
                  if (!ДеревянныеВещи.можноПоставить(мир, б, клетка)) {
                     игрок.displayClientMessage(Component.translatable(б.запасЖелеза().ставитПечку ? "mcfriend.furnace.cant" : "mcfriend.table.cant"), true);
                     return InteractionResult.SUCCESS;
                  }

                  б.запасДерева().показал(клетка);
                  игрок.displayClientMessage(Component.translatable(б.запасЖелеза().ставитПечку ? "mcfriend.furnace.shown" : "mcfriend.table.shown"), true);
                  return InteractionResult.SUCCESS;
               }
            }

            return InteractionResult.PASS;
         }
      }

      return InteractionResult.PASS;
   }

   private boolean пусто() {
      return this.делать.isEmpty() && this.доспехи.isEmpty();
   }

   private int досокСверх() {
      return this.доспехи.stream().mapToInt(ЖелезныеВещи.Доспех::досокСверх).sum();
   }

   private List<ДеревянныеВещи.Изделие> очередь() {
      List<ДеревянныеВещи.Изделие> всё = new ArrayList();

      for(ДеревянныеВещи.Заказ з : this.делать) {
         if (з.вещь() != ДеревянныеВещи.Вещь.ЛОПАТА && з.вещь() != ДеревянныеВещи.Вещь.МОТЫГА) {
            всё.add(з);
         }
      }

      всё.addAll(this.доспехи);

      for(ДеревянныеВещи.Заказ з : this.делать) {
         if (з.вещь() == ДеревянныеВещи.Вещь.ЛОПАТА || з.вещь() == ДеревянныеВещи.Вещь.МОТЫГА) {
            всё.add(з);
         }
      }

      return всё;
   }

   private Шаг железоСрочно(BoryaEntity who, ServerLevel мир) {
      ЗапасЖелеза ж = who.запасЖелеза();
      if (ж.долг() > 0) {
         Player кто = ж.должник(мир);
         if (кто != null && кто.isAlive() && (double)кто.distanceTo(who) <= (double)16.0F && who.hasLineOfSight(кто)) {
            return Шаг.ВЕРНИ;
         }
      }

      BlockPos сломана = ж.сломана();
      return сломана != null && мир.isLoaded(сломана) && сломана.distSqr(who.blockPosition()) <= (double)2304.0F ? Шаг.ПОДОБРАТЬ : null;
   }

   private static boolean топливо(ItemStack s) {
      return ЖелезныеВещи.уголь(s) || ДеревянныеВещи.бревно(s) || ДеревянныеВещи.доска(s);
   }

   private static boolean подДождём(BoryaEntity who, ServerLevel мир, HomeMemory.Дом дом, BlockPos печка) {
      return Wood.дождь(мир, who) && !BoryaBed.вДоме(дом, печка) && мир.canSeeSky(печка.above());
   }

   static int плавить(ЖелезныеВещи.Расклад р) {
      return Math.min(Math.max(0, р.наЦель - р.слитков - р.вПечке), р.сырья);
   }

   private Шаг железо(BoryaEntity who, ServerLevel мир, ЖелезныеВещи.Расклад р, HomeMemory.Дом дом) {
      if (дом == null) {
         return null;
      } else {
         int приНём = р.слитков + р.сырья + р.вПечке;
         if (р.вСундуках > 0 && приНём < р.наЦель) {
            BlockPos с = ДеревянныеВещи.сундукС(who, мир, ЖелезныеВещи::железо);
            if (с != null) {
               this.сундук = с;
               this.железаНадо = р.наЦель - приНём;
               return Шаг.ЖЕЛЕЗО;
            }
         }

         int плавить = плавить(р);
         if (плавить <= 0) {
            return null;
         } else {
            BlockPos печка = Печка.выбрать(who, мир, BlockPos.containing(дом.x(), (double)дом.низ(), дом.z()));
            if (печка == null) {
               return this.печкуСтавить(who, мир);
            } else if (подДождём(who, мир, дом, печка)) {
               return null;
            } else {
               AbstractFurnaceBlockEntity печь = Печка.тут(мир, печка);
               if (печь != null && Печка.огня(мир, печь) < (Печка.руды(печь) + плавить) * 200 && !Печка.естьЧемТопить(who)) {
                  BlockPos с = ДеревянныеВещи.сундукС(who, мир, ДелаетВещи::топливо);
                  if (с == null) {
                     return null;
                  } else {
                     this.сундук = с;
                     this.железаНадо = плавить;
                     return Шаг.ТОПЛИВО;
                  }
               } else {
                  this.печка = печка;
                  return Шаг.ПЛАВИТ;
               }
            }
         }
      }
   }

   private Шаг печкуСтавить(BoryaEntity who, ServerLevel мир) {
      if (!Печка.вМешке(who) && ДеревянныеВещи.камняУНего(who) < 8) {
         BlockPos сКамнем = ДеревянныеВещи.сундукС(who, мир, ДеревянныеВещи::камень);
         if (сКамнем != null) {
            this.сундук = сКамнем;
            this.камняНадо = 8 - ДеревянныеВещи.камняУНего(who);
            return Шаг.КАМЕНЬ;
         } else {
            Player ты = ДеревянныеВещи.тыРядом(who);
            return !who.запасЖелеза().просилКамень() && ты != null && who.hasLineOfSight(ты) ? Шаг.ПЕЧКА_КАМЕНЬ : null;
         }
      } else {
         return Шаг.ПЕЧКА;
      }
   }

   private Шаг железоПотом(BoryaEntity who, ServerLevel мир, ЖелезныеВещи.Расклад р, HomeMemory.Дом дом) {
      ЗапасЖелеза ж = who.запасЖелеза();
      if (ж.плавит() != null && дом != null && мир.isLoaded(ж.плавит())) {
         AbstractFurnaceBlockEntity печь = Печка.тут(мир, ж.плавит());
         if (печь != null && !подДождём(who, мир, дом, ж.плавит())) {
            boolean готовое = Math.min(Печка.слитков(печь), ж.моёВПечке()) > 0;
            if (готовое || Печка.огня(мир, печь) > 0 || Печка.естьЧемТопить(who) || ж.топливаЗабрали() > 0) {
               this.печка = ж.плавит();
               return Шаг.ПЛАВИТ;
            }

            BlockPos с = ДеревянныеВещи.сундукС(who, мир, ДелаетВещи::топливо);
            if (с != null) {
               this.сундук = с;
               this.железаНадо = Math.max(1, Печка.руды(печь));
               return Шаг.ТОПЛИВО;
            }
         }
      }

      if (ж.уличная() && ж.плавит() == null && дом != null) {
         BlockPos своя = ж.печка();
         if (мир.isLoaded(своя) && Печка.тут(мир, своя) != null && своя.distSqr(who.blockPosition()) <= (double)1024.0F) {
            BlockPos другая = Печка.свободнаяРядом(мир, BlockPos.containing(дом.x(), (double)дом.низ(), дом.z()), своя);
            if (другая != null && BoryaBed.вДоме(дом, другая)) {
               this.печка = своя;
               return Шаг.УЛИЧНАЯ;
            }
         }
      }

      if (р.неХватает() > 0 && !ж.просил()) {
         Player ты = ДеревянныеВещи.тыРядом(who);
         if (ты != null && who.hasLineOfSight(ты)) {
            return Шаг.ЖЕЛЕЗО_ДАЙ;
         }
      }

      return null;
   }

   private void плавит(BoryaEntity who, ServerLevel мир) {
      if (this.плавильня == null || this.плавильня.тик(who, мир, this)) {
         this.плавильня = null;
         who.запасЖелеза().проверить(who, мир);
         Шаг срочно = this.железоСрочно(who, мир);
         if (срочно != null) {
            this.шаг = срочно;
            this.просилВернуть = false;
            this.сказалСломал = false;
            this.шагС = мир.getGameTime();
            this.trip = -1;
            this.послан = null;
            this.неВышло = 0;
            McFriendFabric.LOGGER.info("Боря: добыча — {} сразу, от печки", срочно);
            return;
         }

         this.кончил = true;
      }

   }

   private void попросить(BoryaEntity who, ServerLevel мир, long сейчас, ResourceLocation вид, Runnable отметить, String что) {
      Player ты = ДеревянныеВещи.тыРядом(who);
      if (ты != null && who.hasLineOfSight(ты)) {
         if (!this.подойти(who, мир, ты.blockPosition(), (double)3.5F)) {
            if (сейчас - this.шагС > 1200L) {
               this.кончил = true;
            }

         } else {
            who.stop();
            this.trip = -1;
            ЖелезныеВещи.Расклад р = вид.equals(Lines.ЖЕЛЕЗО_ДАЙ) ? ЖелезныеВещи.посчитать(who, мир) : null;
            who.ответить(вид, ты, р != null && р.всего() <= 0 ? Set.of("железа нет") : Set.of());
            отметить.run();
            McFriendFabric.LOGGER.info("Боря: железо — попросил у тебя {}{}", что, р == null ? "" : ", своего железа " + р.всего() + ", нужно " + р.нужно);
            this.кончил = true;
         }
      } else {
         this.кончил = true;
      }
   }

   private void верни(BoryaEntity who, ServerLevel мир, long сейчас) {
      ЗапасЖелеза ж = who.запасЖелеза();
      if (ж.долг() <= 0) {
         if (this.просилВернуть && this.ты != null) {
            who.ответить(Lines.ПЕЧКА_ВЕРНУЛ, this.ты);
            McFriendFabric.LOGGER.info("Боря: железо — ты вернул, спасибо");
         }

         this.кончил = true;
      } else {
         Player кто = ж.должник(мир);
         if (кто != null && кто.isAlive()) {
            if (this.просилВернуть) {
               Gaze.глазами(who, кто.getEyePosition());
               if (сейчас > this.ждётДо) {
                  ServerPlayer var10003;
                  if (кто instanceof ServerPlayer) {
                     ServerPlayer игрок = (ServerPlayer)кто;
                     var10003 = игрок;
                  } else {
                     var10003 = null;
                  }

                  ж.наказать(who, мир, var10003);
                  this.кончил = true;
               }

            } else {
               boolean рядом = (double)кто.distanceTo(who) <= (double)6.0F && who.hasLineOfSight(кто);
               if (!рядом && !this.подойти(who, мир, кто.blockPosition(), (double)3.5F)) {
                  if (сейчас - this.шагС > 1200L || (double)кто.distanceTo(who) > (double)32.0F) {
                     this.кончил = true;
                  }

               } else {
                  who.stop();
                  this.trip = -1;
                  this.ты = кто;
                  this.просилВернуть = true;
                  this.ждётДо = сейчас + 200L;
                  who.ответить(ж.фразаВерни(), кто);
                  McFriendFabric.LOGGER.info("Боря: железо — прошу вернуть: {} {}, жду {} с", new Object[]{ж.долг(), ж.долгЧто(), 10});
               }
            }
         } else {
            this.кончил = true;
         }
      }
   }

   private void подобрать(BoryaEntity who, ServerLevel мир, long сейчас) {
      ЗапасЖелеза ж = who.запасЖелеза();
      BlockPos где = ж.сломана();
      if (где == null) {
         this.кончил = true;
      } else if (this.подойти(who, мир, ДеревянныеВещи.гдеВстать(мир, who, где), 1.6)) {
         who.stop();
         this.trip = -1;
         if (!this.сказалСломал) {
            this.сказалСломал = true;
            Player кто = ж.сломалКто(мир);
            if (кто != null && кто.isAlive() && (double)кто.distanceTo(who) <= (double)16.0F && who.hasLineOfSight(кто)) {
               who.ответить(Lines.ПЕЧКА_СЛОМАЛ, кто);
               return;
            }
         }

         Gaze.глазами(who, Vec3.atCenterOf(где));
         who.swing(InteractionHand.MAIN_HAND);
         ж.подобратьСЗемли(who, мир);
         this.кончил = true;
      } else {
         if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
            McFriendFabric.LOGGER.info("Боря: железо — до сломанной печки {} не дошёл", где.toShortString());
            ж.сломануЗабыть();
            this.кончил = true;
         }

      }
   }

   private void уличнаяПечка(BoryaEntity who, ServerLevel мир, long сейчас) {
      ЗапасЖелеза ж = who.запасЖелеза();
      if (this.печка != null && Печка.тут(мир, this.печка) != null) {
         if (this.подойти(who, мир, this.печка, (double)2.5F)) {
            who.stop();
            this.trip = -1;
            Gaze.глазами(who, Vec3.atCenterOf(this.печка));
            if (Печка.забрать(who, мир, this.печка)) {
               McFriendFabric.LOGGER.info("Боря: железо — забрал свою печку с улицы {}", this.печка.toShortString());
            }

            ж.печка((BlockPos)null, false);
            this.кончил = true;
         } else {
            if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
               this.кончил = true;
            }

         }
      } else {
         ж.печка((BlockPos)null, false);
         this.кончил = true;
      }
   }

   private void взятьЖелезо(BoryaEntity who, Container ящик) {
      int взял = 0;

      for(int круг = 0; круг < 2 && взял < this.железаНадо; ++круг) {
         for(int i = 0; i < ящик.getContainerSize() && взял < this.железаНадо; ++i) {
            ItemStack s = ящик.getItem(i);
            if (круг == 0) {
               if (!ЖелезныеВещи.слиток(s)) {
                  continue;
               }
            } else if (!ЖелезныеВещи.сырьё(s)) {
               continue;
            }

            int n = Math.min(s.getCount(), this.железаНадо - взял);
            ItemStack остаток = who.stow(s.split(n));
            взял += n - остаток.getCount();
            if (!остаток.isEmpty()) {
               s.grow(остаток.getCount());
               круг = 2;
               break;
            }
         }
      }

      int угля = this.взятьУголь(who, ящик, ЖелезныеВещи.угляНа(ЖелезныеВещи.сырьяУНего(who)) - ЖелезныеВещи.угляУНего(who));
      who.запасЖелеза().пересчитать();
      McFriendFabric.LOGGER.info("Боря: железо — взял из сундука железа {} (нужно было {}), угля {}; у меня слитков {}, сырья {}", new Object[]{взял, this.железаНадо, угля, ЖелезныеВещи.слитковУНего(who), ЖелезныеВещи.сырьяУНего(who)});
   }

   private int взятьУголь(BoryaEntity who, Container ящик, int надо) {
      int взял = 0;

      for(int i = 0; i < ящик.getContainerSize() && взял < надо; ++i) {
         ItemStack s = ящик.getItem(i);
         if (ЖелезныеВещи.уголь(s)) {
            int n = Math.min(s.getCount(), надо - взял);
            ItemStack остаток = who.stow(s.split(n));
            взял += n - остаток.getCount();
            if (!остаток.isEmpty()) {
               s.grow(остаток.getCount());
               break;
            }
         }
      }

      return взял;
   }

   private void взятьТопливо(BoryaEntity who, Container ящик) {
      int угля = this.взятьУголь(who, ящик, ЖелезныеВещи.угляНа(this.железаНадо) - ЖелезныеВещи.угляУНего(who));
      int дерева = 0;
      if (ЖелезныеВещи.угляУНего(who) <= 0) {
         int досок = ЖелезныеВещи.досокНаПлавку(this.железаНадо);

         for(int i = 0; i < ящик.getContainerSize() && ДеревянныеВещи.вМешке(who).вДосках() < досок; ++i) {
            for(ItemStack s = ящик.getItem(i); !s.isEmpty() && (ДеревянныеВещи.бревно(s) || ДеревянныеВещи.доска(s)) && ДеревянныеВещи.вМешке(who).вДосках() < досок; ++дерева) {
               ItemStack остаток = who.stow(s.split(1));
               if (!остаток.isEmpty()) {
                  s.grow(остаток.getCount());
                  i = ящик.getContainerSize();
                  break;
               }
            }
         }
      }

      McFriendFabric.LOGGER.info("Боря: железо — взял из сундука топливо: угля {}, дерева {} (на {} руды)", new Object[]{угля, дерева, this.железаНадо});
   }

   private void делает(BoryaEntity who, ServerLevel мир) {
      if (this.мастерская == null) {
         this.кончил = true;
      } else if (this.мастерская.тик(who, мир, this)) {
         McFriendFabric.LOGGER.info("Боря: добыча — за верстаком {}: сделал {}{}", new Object[]{this.мастерская.шаг(), this.мастерская.сделал, this.мастерская.почему.isEmpty() ? "" : ", " + this.мастерская.почему});
         if (this.временный && this.верстак != null) {
            ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
            this.временный = false;
         }

         this.мастерская = null;
         this.кончил = true;
      }
   }

   private void поход(BoryaEntity who, ServerLevel мир) {
      HomeMemory.Дом дом = who.дом().дом();
      List<ДеревянныеВещи.Заказ> нужны = ДеревянныеВещи.наДерево(who, мир);
      ДеревянныеВещи.Дерево есть = ДеревянныеВещи.своё(who, мир, 0);
      int брёвен = Math.max(1, ДеревянныеВещи.брёвенСебе(who, мир, нужны, 0));
      BlockPos откуда = дом == null ? who.blockPosition() : BlockPos.containing(дом.x(), (double)дом.низ(), дом.z());
      Request р = new Request(who.getUUID(), откуда);
      р.себе = true;
      р.сколько = брёвен;
      р.переменБыло = who.запасДерева().перемен();
      who.дрова(р);
      р.идуОткуда = who.position();
      McFriendFabric.LOGGER.info("Боря: добыча — иду за деревом себе: {} брёвен (нужно {}, есть досок {})", new Object[]{брёвен, нужны, есть.вДосках()});
      this.кончил = true;
   }

   private void просит(BoryaEntity who, ServerLevel мир, long сейчас) {
      Player ты = ДеревянныеВещи.тыРядом(who);
      if (ты == null) {
         this.кончил = true;
      } else if (!this.подойти(who, мир, ты.blockPosition(), (double)3.5F)) {
         if (сейчас - this.шагС > 1200L) {
            this.кончил = true;
         }

      } else {
         who.stop();
         this.trip = -1;
         who.ответить(Lines.ИНСТР_ДЕРЕВА_НЕТ, ты);
         who.запасДерева().попросилДерево();
         McFriendFabric.LOGGER.info("Боря: добыча — деревьев нет, попросил у тебя дерево");
         this.кончил = true;
      }
   }

   private void проситКамень(BoryaEntity who, ServerLevel мир, long сейчас) {
      Player ты = ДеревянныеВещи.тыРядом(who);
      if (ты != null && who.hasLineOfSight(ты)) {
         if (!this.подойти(who, мир, ты.blockPosition(), (double)3.5F)) {
            if (сейчас - this.шагС > 1200L) {
               this.кончил = true;
            }

         } else {
            who.stop();
            this.trip = -1;
            who.ответить(Lines.КАМЕНЬ_ДАЙ, ты);
            who.запасДерева().попросилКамень();
            McFriendFabric.LOGGER.info("Боря: добыча — {}: попросил у тебя булыжник", Кирка.ступеньКирки() < 1 ? "навыка кирки нет" : "камня рядом нет");
            this.кончил = true;
         }
      } else {
         this.кончил = true;
      }
   }

   private void уличный(BoryaEntity who, ServerLevel мир, long сейчас) {
      if (this.верстак != null && мир.getBlockState(this.верстак).is(Blocks.CRAFTING_TABLE)) {
         if (this.подойти(who, мир, this.верстак, (double)2.5F)) {
            who.stop();
            this.trip = -1;
            Gaze.глазами(who, Vec3.atCenterOf(this.верстак));
            ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
            who.запасДерева().уличныйВерстак((BlockPos)null);
            McFriendFabric.LOGGER.info("Боря: добыча — забрал свой верстак с улицы {}", this.верстак.toShortString());
            this.кончил = true;
         } else {
            if (сейчас - this.шагС > 1200L || this.неВышло >= 3) {
               this.кончил = true;
            }

         }
      } else {
         who.запасДерева().уличныйВерстак((BlockPos)null);
         this.кончил = true;
      }
   }

   private boolean подойти(BoryaEntity who, ServerLevel мир, BlockPos куда, double близко) {
      double dx = who.getX() - ((double)куда.getX() + (double)0.5F);
      double dz = who.getZ() - ((double)куда.getZ() + (double)0.5F);
      if (Math.hypot(dx, dz) <= близко && Math.abs(who.getY() - (double)куда.getY()) < (double)2.5F) {
         return true;
      } else {
         long сейчас = мир.getGameTime();
         boolean идёт = this.trip >= 0 && who.trip() == this.trip;
         boolean ушла = this.послан == null || this.послан.distSqr(куда) > (double)9.0F;
         if ((!идёт || ушла) && сейчас >= this.идтиНеРаньше) {
            who.вплавь(true);
            if (who.sendTo(куда)) {
               this.trip = who.trip();
               this.послан = куда;
            } else {
               ++this.неВышло;
            }

            this.идтиНеРаньше = сейчас + 20L;
         }

         return false;
      }
   }

   static enum Шаг {
      ГОТОВОЕ,
      ДЕРЕВО,
      ВЕРСТАК,
      ДЕЛАЕТ,
      ЛИШНЕЕ,
      ПОХОД,
      ПРОСИТ,
      УЛИЧНЫЙ,
      КАМЕНЬ,
      КАМЕНЬ_ДАЙ,
      НАБОР,
      КОПАТЬ_КАМЕНЬ,
      ЖЕЛЕЗО,
      ТОПЛИВО,
      ЖЕЛЕЗО_ДАЙ,
      ПЕЧКА,
      ПЛАВИТ,
      ВЕРНИ,
      ПОДОБРАТЬ,
      УЛИЧНАЯ,
      ПЕЧКА_КАМЕНЬ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{ГОТОВОЕ, ДЕРЕВО, ВЕРСТАК, ДЕЛАЕТ, ЛИШНЕЕ, ПОХОД, ПРОСИТ, УЛИЧНЫЙ, КАМЕНЬ, КАМЕНЬ_ДАЙ, НАБОР, КОПАТЬ_КАМЕНЬ, ЖЕЛЕЗО, ТОПЛИВО, ЖЕЛЕЗО_ДАЙ, ПЕЧКА, ПЛАВИТ, ВЕРНИ, ПОДОБРАТЬ, УЛИЧНАЯ, ПЕЧКА_КАМЕНЬ};
      }
   }

   private static enum Ставит {
      СДЕЛАТЬ,
      РЕШИТЬ,
      К_ТЕБЕ,
      ЖДЁТ_ОТВЕТ,
      ЖДЁТ_ПОКАЗ,
      ИДТИ,
      ПОСТАВИТЬ;

      // $FF: synthetic method
      private static Ставит[] $values() {
         return new Ставит[]{СДЕЛАТЬ, РЕШИТЬ, К_ТЕБЕ, ЖДЁТ_ОТВЕТ, ЖДЁТ_ПОКАЗ, ИДТИ, ПОСТАВИТЬ};
      }
   }
}
