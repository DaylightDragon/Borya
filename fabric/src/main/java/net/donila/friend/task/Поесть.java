package net.donila.friend.task;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Items;
import net.minecraft.core.Direction;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.Container;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.wood.Axes;
public final class Поесть implements Task {
   static final int RANK = 11;
   public static final double ЕСТ_НИЖЕ = (double)7.0F;
   public static final double ДОБЫВАЕТ_НИЖЕ = (double)5.0F;
   static final double ЗАПАС = (double)10.0F;
   static final int ДОМ_ДАЛЬ = 64;
   static final int ДОМ_ДАЛЬ_С_КНОПКОЙ = 32;
   static final int ЗВЕРЬ_ДАЛЬ = 64;
   static final int ЗВЕРЬ_ДАЛЬ_С_КНОПКОЙ = 16;
   static final double ТЫ_ДАЛЬ = (double)64.0F;
   static final double КРИКНУТЬ_БЛИЖЕ = (double)10.0F;
   static final int ЖДЁТ_ОТВЕТА = 30;
   static final double ЖДЁТ_ИДЯ = (double)3.0F;
   static final int ЖДЁТ_ПЕРВЫЙ = 10;
   static final int МЯСО_БРОСИТЬ = 100;
   static final double ИЗ_ВОДЫ = (double)4.0F;
   static final int ПЛАН_КАЖДЫЕ = 20;
   static final int ИДТИ_ДОЛЬШЕ = 1200;
   static final int ГНАТЬСЯ_ДОЛЬШЕ = 600;
   static final long НЕ_ДОСТАТЬ = 1200L;
   static final int ПОДБИРАТЬ = 400;
   static final double ДОБЫЧА_ДАЛЬ = (double)8.0F;
   static final double ДОСТАТЬ = 2.6;
   static final int УДАР_КАЖДЫЕ = 12;
   static final int ЗАГОН_ДАЛЬ = 16;
   static final int ЗАГОН_КЛЕТОК = 400;
   static final int У_СУНДУКА = 10;
   static final String ХОЧУ = "голод: охота";
   private ДомЖителя.Сундук чужой;
   private long чужойС;
   private boolean сказалЧужой;
   private final Map<Long, Long> чужиеНедостать = new HashMap();
   static final long НАВЕРХ_СНОВА = 1200L;
   private long наверхНеДо;
   static final double ОБХОД_БЕЗ_ТЕБЯ = (double)64.0F;
   static final double ОБХОД_С_ТОБОЙ = (double)48.0F;
   static final int ОБХОД_ТОЧЕК = 8;
   static final int ОБХОД_ДО_ТОЧКИ = 600;
   public static final double ДОМОЙ_НИЖЕ = (double)3.0F;
   static final int ДАЛЕКО_ДОЛЬШЕ = 6000;
   static final double ПРИШЁЛ = (double)48.0F;
   private План план;
   private long планДо;
   private Шаг шаг;
   private boolean кончил;
   private long шагС;
   private BlockPos сундук;
   private BlockPos открыт;
   private boolean взял;
   private long паузаДо;
   private Animal зверь;
   private Vec3 гдеУбил;
   private boolean охотился;
   private boolean убратьТопор;
   private long готовВ;
   private int неДошёл;
   private long уБерегаС;
   static final int У_БЕРЕГА = 40;
   private BlockPos куда;
   private long послалВ;
   private ServerPlayer ты;
   private boolean спросил;
   private boolean рядомПросить;
   private double ближеВсего;
   private long ближеС;
   static final long НЕ_БЛИЖЕ_ТИКОВ = 300L;
   private long спросилВ;
   private long ждатьДо;
   private long взятоДо;
   private final List<BoryaEntity.Подобрал> разом;
   private long разомС;
   static final long ЖДЁТ_РАЗОМ = 80L;
   private boolean напомнил;
   private boolean благодарить;
   private boolean своё;
   private final Object охотаЧья;
   private final Map<UUID, ItemEntity> добыча;
   private final Map<UUID, Map<Item, Integer>> былоУТебя;
   static final double ПОДОБРАЛ_ТЫ = (double)3.0F;
   static final long ДУЕТСЯ = 1200L;
   private Vec3 обходС;
   private ServerPlayer обходТы;
   private double обходУгол;
   private int обходТочка;
   private long точкаС;
   private BlockPos точкаКуда;
   private double точкаБыло;
   private long точкаПровер;
   private ServerPlayer кТебе;
   private Object взгляд;
   private int trip;
   private BlockPos послан;
   private final Map<UUID, Long> недостать;
   private final Set<UUID> вВоде;
   private final Map<UUID, Загон> загоны;
   private ItemStack еда;
   private ItemStack костюм;
   private boolean вРуке;
   private int пауза;
   private int ждал;
   private int жевал;
   private int жевать;
   private boolean кБрошеннойШёл;
   private long кБрошеннойПослал;
   private boolean уходилСКнопки;
   private long золотоВ;
   private long отдалСвоюВ;
   private long бурчитВ;
   static final int ЗАКАЗ_ДОЛЬШЕ = 12000;
   private long заказС;
   private int заказЦель;
   private int заказКругов;
   private boolean обходШире;
   private int отложено;
   private ServerPlayer отложеноКому;
   private long отложеноС;
   private static final Pattern СЛОВО_ОТДАТЬ = Pattern.compile("(^|[^а-яё])(держи|на|вот|бери|возьми|угощайся|забери)([^а-яё]|$)");
   private boolean елСам;
   private long отдатьС;
   private long кинутьВ;
   private boolean далеко;
   private boolean приВстрече;
   private long приВстречеДля;
   static final double ПРИ_ВСТРЕЧЕ_ДАЛЬ = (double)60.0F;
   private Vec3 заказГдеТы;
   private double ближеК;
   private long ближеВ;
   private ResourceLocation просьба;
   private long просьбаДо;
   private static final Set<Item> СЫРОЕ;
   private ItemStack назад;
   private ServerPlayer кому;
   private long назадС;

   public Поесть() {
      this.план = План.НИЧЕГО;
      this.шаг = Шаг.ЕСТ;
      this.уБерегаС = -1L;
      this.ближеС = -1L;
      this.разом = new ArrayList();
      this.охотаЧья = new Object();
      this.добыча = new HashMap();
      this.былоУТебя = new HashMap();
      this.trip = -1;
      this.недостать = new HashMap();
      this.вВоде = new HashSet();
      this.загоны = new HashMap();
      this.еда = ItemStack.EMPTY;
      this.костюм = ItemStack.EMPTY;
      this.заказС = -1L;
      this.ближеК = Double.MAX_VALUE;
      this.назад = ItemStack.EMPTY;
   }

   public boolean просит() {
      return this.шаг == Шаг.ПРОСИТ;
   }

   private boolean неБлиже(BoryaEntity who, ServerPlayer ты, long сейчас) {
      double d = (double)who.distanceTo(ты);
      if (this.ближеС >= 0L && !(d < this.ближеВсего - (double)1.0F)) {
         if (сейчас - this.ближеС >= 300L && (!(d <= (double)3.0F) || !Sights.видитТебя(who, ты))) {
            if (!Теснота.подЗемлёй(who.level(), who.blockPosition()) && !Теснота.подЗемлёй(who.level(), ты.blockPosition())) {
               return false;
            } else {
               this.ближеС = сейчас;
               McFriend.LOGGER.info("Боря: голоден — {} с не ближе к тебе ({} бл), под землёй: переношусь к тебе", 15L, String.format(Locale.ROOT, "%.0f", d));
               return true;
            }
         } else {
            return false;
         }
      } else {
         this.ближеВсего = d;
         this.ближеС = сейчас;
         return false;
      }
   }

   public String name() {
      return "Поесть";
   }

   public int rank() {
      return 11;
   }

   public String doing() {
      String var10000;
      switch (this.шаг.ordinal()) {
         case 0:
            var10000 = "ест";
            break;
         case 1:
         case 2:
            var10000 = this.чужой != null ? "ворует еду в доме жителя" : "за едой в сундук";
            break;
         case 3:
            var10000 = "охотится";
            break;
         case 4:
            var10000 = "подбирает добычу";
            break;
         case 5:
            var10000 = "просит еду";
            break;
         case 6:
            var10000 = "обходит округу, ищет зверя";
            break;
         case 7:
            var10000 = "идёт домой за едой";
            break;
         case 8:
            var10000 = "идёт к тебе за едой";
            break;
         case 9:
            var10000 = "несёт тебе еду";
            break;
         case 10:
            var10000 = "выбирается наверх за едой";
            break;
         default:
            throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   public boolean claims(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (!who.погиб() && !who.вОбмороке() && !who.isSleeping()) {
            double сыт = сытость(who);
            this.отложенное(who);
            this.попутно(who, мир, сыт);
            if (who.голод().кусочекДали() != null) {
               return true;
            }

            if (who.найдиЕды() == null || !(сыт >= (double)7.0F) && (!(сыт >= (double)5.0F) || !выбрать(who, сыт).isEmpty())) {
               if (сыт >= (double)7.0F) {
                  return false;
               }

               if (!выбрать(who, сыт).isEmpty()) {
                  return true;
               }

               if (сыт >= (double)5.0F) {
                  return false;
               }

               if (Ягоды.голодКЯгодам(who, мир)) {
                  return false;
               }

               long сейчас = мир.getGameTime();
               if (сейчас >= this.планДо) {
                  this.планДо = сейчас + 20L;
                  this.план = this.спланировать(who, мир, сыт);
                  who.голод().некуда(this.план == План.НИЧЕГО && !who.вПутиДомой());
               }

               return this.план != План.НИЧЕГО;
            }

            return this.заказ(who, мир);
         }
      }

      return false;
   }

   public void begin(BoryaEntity who) {
      ServerLevel мир = (ServerLevel)who.level();
      this.кончил = false;
      this.шагС = мир.getGameTime();
      this.рядомПросить = false;
      this.ближеС = -1L;
      this.открыт = null;
      this.взял = false;
      this.гдеУбил = null;
      this.охотился = false;
      this.убратьТопор = false;
      this.куда = null;
      this.неДошёл = 0;
      this.уБерегаС = -1L;
      this.послалВ = -4611686018427387904L;
      this.спросил = false;
      this.взятоДо = who.подобрал() != null ? who.подобрал().когда() : Long.MIN_VALUE;
      this.разом.clear();
      this.напомнил = false;
      this.благодарить = false;
      this.своё = false;
      this.добыча.clear();
      this.былоУТебя.clear();
      this.trip = -1;
      this.послан = null;
      this.уходилСКнопки = false;
      double сыт = сытость(who);
      BoryaEntity.Подобрал кусочек = who.голод().взятьКусочек();
      if (кусочек != null) {
         ItemStack вМешке = вМешке(who, кусочек.что());
         if (!вМешке.isEmpty()) {
            this.благодарить = true;
            this.начатьЕсть(who, вМешке);
            McFriend.LOGGER.info("Боря: ем, что ты дал на «дашь откусить?» — {}", вМешке.getHoverName().getString());
         } else {
            Remark.сказать(who, Lines.ЕДА_СПАСИБО, (Object)null);
            this.кончил = true;
         }
      } else {
         ItemStack своё = выбрать(who, сыт);
         if (своё.isEmpty() || who.найдиЕды() != null && !(сыт < (double)7.0F)) {
            this.отдатьС = 0L;
            this.кинутьВ = 0L;
            switch (this.план.ordinal()) {
               case 1:
                  this.шаг = Шаг.К_СУНДУКУ;
                  this.ухожу(who);
                  break;
               case 2:
                  this.шаг = Шаг.ОХОТА;
                  this.ухожу(who);
                  this.взятьОружие(who);
                  if (!who.switched("ходить за мной")) {
                     Remark.сказать(who, Lines.ЕДА_ОХОТА, this.охотаЧья, Set.of("охота"));
                  }
                  break;
               case 3:
                  this.шаг = Шаг.ПРОСИТ;
                  break;
               case 4:
                  this.шаг = Шаг.ОБХОДИТ;
                  this.начатьОбход(who, мир);
                  break;
               case 5:
                  this.шаг = Шаг.ДОМОЙ;
                  Remark.сказать(who, Lines.ЕДА_ДОМОЙ, (Object)null);
                  break;
               case 6:
                  this.шаг = Шаг.К_ТЕБЕ;
                  this.просить(Lines.ЕДА_ПРИШЁЛ, мир.getGameTime() + 6000L);
                  break;
               case 7:
                  this.шаг = Шаг.ОТДАЁТ;
                  break;
               case 8:
                  this.сундук = this.чужой.где();
                  this.шаг = Шаг.К_СУНДУКУ;
                  this.чужойС = мир.getGameTime();
                  this.сказалЧужой = false;
                  this.ухожу(who);
                  McFriend.LOGGER.info("Боря: голоден, еды нигде нет — иду в дом жителя к сундуку {}{}", this.сундук.toShortString(), this.чужой.твой() ? " (сундук поставил игрок)" : "");
                  break;
               case 9:
                  this.шаг = Шаг.НАВЕРХ;
                  break;
               default:
                  this.кончил = true;
            }

            McFriend.LOGGER.info("Боря: голоден, сытость {} — {}", String.format(Locale.ROOT, "%.1f", сыт), this.doing());
         } else {
            this.начатьЕсть(who, своё);
         }
      }
   }

   public void tick(BoryaEntity who) {
      if (!this.кончил) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            long var5 = мир.getGameTime();
            this.показ(who, var5);
            this.отложенное(who);
            if (this.шаг != Шаг.ПРОСИТ && who.подобрал() != null) {
               this.взятоДо = Math.max(this.взятоДо, who.подобрал().когда());
            }

            if (this.ищетСебе(who) && this.кБрошенному(who, мир, var5)) {
               return;
            }

            if (this.чужой != null && this.изДеревни(who, мир, var5)) {
               return;
            }

            if (who.найдиЕды() != null && who.найдиЕдыПозвал() && this.шаг != Шаг.ОТДАЁТ && this.шаг != Шаг.ЕСТ) {
               McFriend.LOGGER.info("Боря: «Найди еды» — ты позвал, бросаю «{}», несу тебе, что добыл", this.doing());
               if (this.trip >= 0 && who.trip() == this.trip) {
                  who.stop();
               }

               this.trip = -1;
               this.шаг = Шаг.ОТДАЁТ;
               this.отдатьС = 0L;
               this.кинутьВ = 0L;
            }

            switch (this.шаг.ordinal()) {
               case 0:
                  this.есть(who);
                  break;
               case 1:
               case 2:
                  this.кСундуку(who, мир, var5);
                  break;
               case 3:
                  this.охота(who, мир, var5);
                  break;
               case 4:
                  this.подбирать(who, мир, var5);
                  break;
               case 5:
                  this.просить(who, мир, var5);
                  break;
               case 6:
                  this.обходить(who, мир, var5);
                  break;
               case 7:
                  this.домой(who, мир, var5);
                  break;
               case 8:
                  this.кТебе(who, мир, var5);
                  break;
               case 9:
                  this.отдать(who, мир, var5);
                  break;
               case 10:
                  this.наверх(who, мир, var5);
            }

            return;
         }
      }

   }

   boolean ищетСебе(BoryaEntity who) {
      return (this.шаг == Шаг.ОХОТА || this.шаг == Шаг.ОБХОДИТ || this.шаг == Шаг.К_СУНДУКУ || this.шаг == Шаг.СУНДУК || this.шаг == Шаг.ДОМОЙ || this.шаг == Шаг.К_ТЕБЕ || this.шаг == Шаг.НАВЕРХ) && (who.найдиЕды() == null || сытость(who) < (double)7.0F);
   }

   private boolean кБрошенному(BoryaEntity who, ServerLevel мир, long сейчас) {
      if (this.кБрошеннойШёл) {
         ItemStack своё = выбрать(who, сытость(who));
         if (!своё.isEmpty()) {
            this.кБрошеннойШёл = false;
            McFriend.LOGGER.info("Боря: голоден, искал еду — поднял, что ты кинул: ем {}", своё.getHoverName().getString());
            this.начатьЕсть(who, своё);
            return true;
         }
      }

      ItemEntity вещь = null;

      for(ItemEntity e : мир.getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate((double)8.0F), (ex) -> ex.isAlive() && ex.getOwner() instanceof ServerPlayer && Pickup.лежит(ex) && !who.цветокМусор(ex) && можноИзРук(ex.getItem()))) {
         if (вещь == null || e.distanceToSqr(who) < вещь.distanceToSqr(who)) {
            вещь = e;
         }
      }

      if (вещь == null) {
         if (this.кБрошеннойШёл) {
            this.кБрошеннойШёл = false;
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }
         }

         return false;
      } else {
         if (!this.кБрошеннойШёл) {
            McFriend.LOGGER.info("Боря: голоден, ищу еду — ты кинул {}, беру", вещь.getItem().getHoverName().getString());
         }

         this.кБрошеннойШёл = true;
         this.смотреть(who, вещь);
         if (Pickup.достаёт(who, вещь)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }

            if (вещь.hasPickUpDelay()) {
               вещь.setNoPickUpDelay();
            }

            who.притянуть(вещь);
            return true;
         } else {
            if (сейчас - this.кБрошеннойПослал >= 20L || who.цельХода() == null) {
               this.кБрошеннойПослал = сейчас;
               if (who.sendTo(вещь.blockPosition())) {
                  this.trip = who.trip();
               }
            }

            return true;
         }
      }
   }

   private boolean изДеревни(BoryaEntity who, ServerLevel мир, long сейчас) {
      if (!who.switched("ходить за мной")) {
         return false;
      } else if (сейчас - this.чужойС > 600L) {
         McFriend.LOGGER.info("Боря: в доме жителя уже 30 с — бросаю, к тебе");
         this.кончил = true;
         return true;
      } else if (ДомЖителя.злыеРядом(мир, who.position())) {
         McFriend.LOGGER.info("Боря: в деревне злой — бросаю поход за едой, к тебе");
         ДомЖителя.кТебе(who);
         this.кончил = true;
         return true;
      } else {
         return false;
      }
   }

   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   public void end(BoryaEntity who) {
      if (this.вРуке) {
         who.stopUsingItem();
      }

      if (this.уходилСКнопки && who.switched("ходить за мной")) {
         who.заМнойОтсюда((BlockPos)null, 0L);
         McFriend.LOGGER.info("Боря: с «Иди за мной» ходил есть — полминуты стоянки считаю заново");
      }

      this.уходилСКнопки = false;
      this.чужой = null;
      this.снять(who);
      this.отдатьНазад(who);
      this.обходШире = false;
      who.голод().неЖдать();
      this.спросил = false;
      if (this.открыт != null) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            Box.close(мир, this.открыт);
         }
      }

      this.открыт = null;
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.trip = -1;
      who.hurry(false);
      who.догоняет(false);
      who.вплавь(false);
      who.строить(false);
      who.неХочу("голод: охота");
      this.смотреть(who, (Object)null);
      if (this.убратьТопор) {
         ItemStack рука = who.getMainHandItem();
         if (Axes.ступень(рука) > 0) {
            who.setItemInHand(InteractionHand.MAIN_HAND, who.stow(рука));
         }

         this.убратьТопор = false;
      }

      this.планДо = 0L;
      this.зверь = null;
      this.ты = null;
   }

   private План спланировать(BoryaEntity who, ServerLevel мир, double сыт) {
      План п = this.выбратьПлан(who, мир, сыт);
      return this.сперваНаверх(who, мир, п) ? План.НАВЕРХ : п;
   }

   private boolean сперваНаверх(BoryaEntity who, ServerLevel мир, План п) {
      return (п == План.СУНДУК || п == План.ДЕРЕВНЯ || п == План.ОХОТА || п == План.ОБХОД || п == План.ДОМОЙ) && мир.getGameTime() >= this.наверхНеДо && !WalkerEntity.выбрался(мир, who.blockPosition()) && !who.шахта().глубоко(who);
   }

   private План выбратьПлан(BoryaEntity who, ServerLevel мир, double сыт) {
      this.сундук = null;
      this.зверь = null;
      this.ты = null;
      this.чужой = null;
      if (!свободен(who, сыт)) {
         return План.НИЧЕГО;
      } else if (who.шахта().глубоко(who)) {
         this.ты = кого(who, мир, мир.getGameTime());
         return this.ты != null ? План.ПРОСИТЬ : План.НИЧЕГО;
      } else if (who.вПутиДомой()) {
         if (можноОхотиться(who, мир, сыт)) {
            this.зверь = this.найтиЗверя(who, мир, 16, мир.getGameTime());
            if (this.зверь != null) {
               return План.ОХОТА;
            }
         }

         return План.НИЧЕГО;
      } else {
         boolean кнопка = who.switched("ходить за мной");
         long сейчас = мир.getGameTime();
         this.сундук = сундукСЕдой(who, мир, кнопка ? 32 : 64);
         if (this.сундук != null) {
            return План.СУНДУК;
         } else {
            ServerPlayer ты = кого(who, мир, сейчас);
            if (ты != null && who.погода().снаружиДождь() && (!who.погода().вУкрытии() || (double)ты.distanceTo(who) > (double)6.0F)) {
               ты = null;
            }

            if (ты != null && who.голод().сразуПросит()) {
               this.ты = ты;
               this.просить(Lines.ЕДА_ЛЕНЬ, сейчас + 600L);
               return План.ПРОСИТЬ;
            } else {
               boolean охота = можноОхотиться(who, мир, сыт);
               if (охота) {
                  this.зверь = this.найтиЗверя(who, мир, кнопка ? 16 : 64, сейчас);
                  if (this.зверь != null) {
                     return План.ОХОТА;
                  }
               }

               if (кнопка) {
                  if (this.вДеревню(who, мир, true, сейчас)) {
                     return План.ДЕРЕВНЯ;
                  } else {
                     this.ты = ты;
                     return ты != null ? План.ПРОСИТЬ : План.НИЧЕГО;
                  }
               } else {
                  ServerPlayer рядом = рядом(who, мир);
                  HomeMemory.Дом дом = who.дом().дом();
                  if (рядом == null && сыт < (double)3.0F) {
                     if (this.вДеревню(who, мир, false, сейчас)) {
                        return План.ДЕРЕВНЯ;
                     }

                     if (дом != null && вдалиОтДома(who)) {
                        return План.ДОМОЙ;
                     }

                     if (дом == null) {
                        this.кТебе = ктоНибудь(who, мир);
                        if (this.кТебе != null) {
                           return План.К_ТЕБЕ;
                        }
                     }
                  }

                  if (охота && !who.голод().обошёлНедавно(сейчас) && !who.getTags().contains("голод_без_обхода")) {
                     return План.ОБХОД;
                  } else if (this.вДеревню(who, мир, false, сейчас)) {
                     return План.ДЕРЕВНЯ;
                  } else if (ты != null) {
                     this.ты = ты;
                     return План.ПРОСИТЬ;
                  } else {
                     if (рядом == null && охота) {
                        this.кТебе = ктоНибудь(who, мир);
                        if (this.кТебе != null) {
                           return План.К_ТЕБЕ;
                        }
                     }

                     return План.НИЧЕГО;
                  }
               }
            }
         }
      }
   }

   private boolean вДеревню(BoryaEntity who, ServerLevel мир, boolean кнопка, long сейчас) {
      this.чужой = ДомЖителя.найти(who, мир, кнопка, this.чужиеНедостать, сейчас);
      return this.чужой != null;
   }

   private static boolean вдалиОтДома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом == null || Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > (double)64.0F;
   }

   static ServerPlayer рядом(BoryaEntity who, ServerLevel мир) {
      if (who.шахта().тыНедоступен()) {
         return null;
      } else {
         ServerPlayer ближний = null;
         double ближе = (double)4096.0F;

         for(ServerPlayer п : мир.players()) {
            double d = п.distanceToSqr(who);
            if (п.isAlive() && !п.isSpectator() && d <= ближе) {
               ближний = п;
               ближе = d;
            }
         }

         return ближний;
      }
   }

   private static ServerPlayer ктоНибудь(BoryaEntity who, ServerLevel мир) {
      if (who.шахта().тыНедоступен()) {
         return null;
      } else {
         ServerPlayer ближний = null;
         double ближе = Double.MAX_VALUE;

         for(ServerPlayer п : мир.players()) {
            double d = п.distanceToSqr(who);
            if (п.isAlive() && !п.isSpectator() && d < ближе) {
               ближний = п;
               ближе = d;
            }
         }

         return ближний;
      }
   }

   private static boolean можноОхотиться(BoryaEntity who, ServerLevel мир, double сыт) {
      return сыт < (double)2.0F || !who.погода().снаружиДождь() && !Sleep.ночь(мир) && !Tiredness.устал(who);
   }

   private static boolean свободен(BoryaEntity who, double сыт) {
      Task дело = who.tasks().current();
      if (дело instanceof Поесть) {
         return true;
      } else if (Sleep.пораСпать(who)) {
         return false;
      } else if (дело != null && !(дело instanceof NothingToDo) && !(дело instanceof HomeIdle) && !(дело instanceof УВхода) && !(дело instanceof Follow) && !(дело instanceof Hide) && !(дело instanceof Блоки)) {
         return сыт < (вдалиОтДома(who) ? (double)3.0F : (double)2.0F);
      } else {
         return true;
      }
   }

   private static ServerPlayer кого(BoryaEntity who, ServerLevel мир, long сейчас) {
      if (!who.злится() && who.голод().можноПросить(who, сейчас) && !who.шахта().тыНедоступен()) {
         ServerPlayer ближний = null;
         double ближе = (double)4096.0F;

         for(ServerPlayer п : мир.players()) {
            if (п.isAlive() && !п.isSpectator()) {
               double d = п.distanceToSqr(who);
               if (d <= ближе) {
                  ближний = п;
                  ближе = d;
               }
            }
         }

         return ближний;
      } else {
         return null;
      }
   }

   private void ухожу(BoryaEntity who) {
      if (who.switched("ходить за мной")) {
         this.уходилСКнопки = true;
         if (!who.голод().ушёлСКнопки()) {
            who.голод().ушёлСКнопки(true);
            Remark.сказать(who, Lines.ЕДА_СХОЖУ, (Object)null);
         }

      }
   }

   static double сытость(BoryaEntity who) {
      return who.meters().value("сытость");
   }

   static boolean плохая(ItemStack s) {
      FoodProperties еда = (FoodProperties)s.get(DataComponents.FOOD);
      if (еда != null && !s.is(Items.CHICKEN)) {
         for(FoodProperties.PossibleEffect что : еда.effects()) {
            if (!((MobEffect)что.effect().getEffect().value()).isBeneficial()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   static boolean особая(ItemStack s) {
      return s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE) || s.is(Items.GOLDEN_CARROT) || s.is(Items.CHORUS_FRUIT) || s.is(Items.SUSPICIOUS_STEW);
   }

   public static boolean можноСамому(ItemStack s) {
      return Food.edible(s) && !плохая(s) && !особая(s);
   }

   static boolean можноИзРук(ItemStack s) {
      return можноСамому(s) || s.is(Items.GOLDEN_CARROT);
   }

   public static ItemStack выбрать(BoryaEntity who, double сыт) {
      Meter сытость = who.meters().get("сытость");
      double место = (сытость == null ? (double)10.0F : сытость.max()) - сыт;
      ItemStack лучшая = ItemStack.EMPTY;
      double меньше = Double.MAX_VALUE;
      Container мешок = who.bag();

      for(int i = 0; i < мешок.getContainerSize(); ++i) {
         ItemStack s = мешок.getItem(i);
         if (можноСамому(s)) {
            double даёт = Food.restores(s);
            if (даёт <= место && даёт < меньше) {
               лучшая = s;
               меньше = даёт;
            }
         }
      }

      return лучшая;
   }

   static double запас(BoryaEntity who) {
      double всего = (double)0.0F;
      Container мешок = who.bag();

      for(int i = 0; i < мешок.getContainerSize(); ++i) {
         ItemStack s = мешок.getItem(i);
         if (можноСамому(s)) {
            всего += Food.restores(s) * (double)s.getCount();
         }
      }

      return всего;
   }

   private void начатьЕсть(BoryaEntity who, ItemStack что) {
      this.шаг = Шаг.ЕСТ;
      this.еда = что;
      this.просьба = null;
      if (who.найдиЕды() != null) {
         this.елСам = true;
         Remark.сказать(who, Lines.НАЙДИ_СЪЕЛ, (Object)null, Set.of("охота"));
      } else if (СЫРОЕ.contains(что.getItem()) && who.getRandom().nextFloat() < 0.3F) {
         Remark.сказать(who, Lines.ЕДА_СЫРОЕ, (Object)null);
      }

      this.вРуке = false;
      this.костюм = ItemStack.EMPTY;
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
         this.trip = -1;
      }

      ItemStack держал = who.getMainHandItem();
      ItemStack неВлезло = держал.isEmpty() ? ItemStack.EMPTY : who.stow(держал);
      if (неВлезло.isEmpty()) {
         this.костюм = что.copyWithCount(1);
         who.setItemInHand(InteractionHand.MAIN_HAND, this.костюм);
         who.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
         this.вРуке = true;
      } else {
         who.setItemInHand(InteractionHand.MAIN_HAND, неВлезло);
      }

      this.пауза = Settings.get().eatPause();
      this.ждал = 0;
      this.жевал = 0;
      this.жевать = Math.max(1, Food.chewTicks(что) - 1);
   }

   private void есть(BoryaEntity who) {
      if (this.еда.isEmpty()) {
         this.снять(who);
         this.поел(who);
      } else if (this.ждал < this.пауза) {
         ++this.ждал;
         if (this.ждал == this.пауза && this.вРуке) {
            who.startUsingItem(InteractionHand.MAIN_HAND);
         }

      } else if (++this.жевал >= this.жевать) {
         if (this.вРуке && !who.isUsingItem()) {
            this.снять(who);
            this.поел(who);
         } else {
            if (this.вРуке) {
               who.stopUsingItem();
            }

            String имя = this.еда.getHoverName().getString();
            double даёт = Food.eat(who.bag(), this.еда);
            Meter сытость = who.meters().get("сытость");
            if (сытость != null) {
               сытость.add(даёт);
            }

            who.усталость().поел(who);
            who.level().playSound((Player)null, who.getX(), who.getY(), who.getZ(), SoundEvents.PLAYER_BURP, SoundSource.NEUTRAL, 0.4F, 1.0F);
            McFriend.LOGGER.info("Боря: съел {} — сытости прибыло {}, теперь {}", new Object[]{имя, String.format(Locale.ROOT, "%.1f", даёт), String.format(Locale.ROOT, "%.1f", сытость(who))});
            this.снять(who);
            this.поел(who);
         }
      }
   }

   private void поел(BoryaEntity who) {
      double сыт = сытость(who);
      if (this.благодарить) {
         this.благодарить = false;
         Remark.сказать(who, this.своё ? Lines.ЕДА_МОЁ_СПАСИБО : Lines.ЕДА_СПАСИБО, (Object)null);
      }

      if (сыт >= (double)5.0F && who.голод().ушёлСКнопки()) {
         who.голод().ушёлСКнопки(false);
         who.голод().поелСКнопки(who.switched("ходить за мной"));
      }

      ItemStack ещё = сыт < (double)7.0F ? выбрать(who, сыт) : ItemStack.EMPTY;
      if (!ещё.isEmpty()) {
         this.начатьЕсть(who, ещё);
      } else {
         if (this.охотился) {
            Level var6 = who.level();
            if (var6 instanceof ServerLevel) {
               ServerLevel мир = (ServerLevel)var6;
               if (this.охотаДальше(who, мир, мир.getGameTime())) {
                  return;
               }
            }
         }

         this.кончил = true;
      }
   }

   private void снять(BoryaEntity who) {
      this.еда = ItemStack.EMPTY;
      if (this.вРуке) {
         this.вРуке = false;
         if (who.getMainHandItem() == this.костюм) {
            who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
         } else {
            Container мешок = who.bag();

            for(int i = 0; i < мешок.getContainerSize(); ++i) {
               if (мешок.getItem(i) == this.костюм) {
                  мешок.setItem(i, ItemStack.EMPTY);
                  break;
               }
            }
         }

         this.костюм = ItemStack.EMPTY;
      }
   }

   static BlockPos сундукСЕдой(BoryaEntity who, ServerLevel мир, int даль) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && !(Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > (double)(даль + 24))) {
         int cx = Mth.floor(дом.x());
         int cz = Mth.floor(дом.z());
         BlockPos лучший = null;
         double ближе = (double)даль * (double)даль;

         for(BlockPos p : BlockPos.betweenClosed(cx - 24, дом.низ() - 1, cz - 24, cx + 24, дом.верх() + 1, cz + 24)) {
            if (мир.isLoaded(p) && мир.getBlockState(p).getBlock() instanceof ChestBlock && !Box.trapped(мир, p) && BoryaBed.вДоме(дом, p)) {
               double d = who.distanceToSqr(Vec3.atCenterOf(p));
               if (!(d > ближе)) {
                  Container ящик = Box.at(мир, p);
                  if (ящик != null && Box.has(ящик, Поесть::можноСамому)) {
                     лучший = p.immutable();
                     ближе = d;
                  }
               }
            }
         }

         return лучший;
      } else {
         return null;
      }
   }

   private void кСундуку(BoryaEntity who, ServerLevel мир, long сейчас) {
      if (this.сундук == null) {
         this.кончил = true;
      } else if (this.шаг == Шаг.К_СУНДУКУ) {
         if (this.подойти(who, this.сундук, 1.8)) {
            if (this.чужой != null && !this.чужой.твой() && !this.сказалЧужой) {
               this.сказалЧужой = true;
               Remark.сказать(who, Lines.ЕДА_ЖИТЕЛЬ, (Object)null);
            }

            who.stop();
            this.trip = -1;
            Box.open(мир, this.сундук);
            this.открыт = this.сундук;
            this.смотреть(who, Vec3.atCenterOf(this.сундук));
            this.шаг = Шаг.СУНДУК;
            this.паузаДо = сейчас + 10L;
         } else {
            if (this.чужой != null && сейчас - this.шагС > 300L) {
               McFriend.LOGGER.info("Боря: голоден — до сундука в доме жителя {} не дошёл за 15 с, 5 минут к нему не иду", this.сундук.toShortString());
               this.чужиеНедостать.put(this.сундук.asLong(), сейчас + 6000L);
               this.кончил = true;
            } else if (сейчас - this.шагС > 1200L) {
               McFriend.LOGGER.info("Боря: голоден — до сундука {} не дошёл", this.сундук.toShortString());
               this.кончил = true;
            }

         }
      } else {
         this.смотреть(who, Vec3.atCenterOf(this.сундук));
         if (сейчас >= this.паузаДо) {
            if (!this.взял) {
               this.взятьЕду(who, мир);
               who.swing(InteractionHand.MAIN_HAND);
               this.взял = true;
               this.паузаДо = сейчас + 10L;
            } else {
               Box.close(мир, this.сундук);
               this.открыт = null;
               this.смотреть(who, (Object)null);
               this.поел(who);
            }
         }
      }
   }

   private void взятьЕду(BoryaEntity who, ServerLevel мир) {
      Container ящик = Box.at(мир, this.сундук);
      if (ящик != null) {
         double есть = запас(who);
         List<Integer> места = new ArrayList();

         for(int i = 0; i < ящик.getContainerSize(); ++i) {
            if (можноСамому(ящик.getItem(i))) {
               места.add(i);
            }
         }

         места.sort(Comparator.comparingDouble((ix) -> Food.restores(ящик.getItem(ix))));
         int взял = 0;

         for(int i : места) {
            ItemStack стопка;
            for(стопка = ящик.getItem(i); есть < (double)10.0F && !стопка.isEmpty(); ++взял) {
               ItemStack один = стопка.split(1);
               if (!who.stow(один).isEmpty()) {
                  стопка.grow(1);
                  есть = (double)10.0F;
                  break;
               }

               есть += Food.restores(один);
            }

            ящик.setItem(i, стопка.isEmpty() ? ItemStack.EMPTY : стопка);
            if (есть >= (double)10.0F) {
               break;
            }
         }

         ящик.setChanged();
         McFriend.LOGGER.info("Боря: голоден — взял из сундука {} шт. еды, в кармане на {} сытости", взял, String.format(Locale.ROOT, "%.1f", запас(who)));
      }
   }

   static boolean годится(Animal a) {
      EntityType<?> т = a.getType();
      return (т == EntityType.COW || т == EntityType.PIG || т == EntityType.CHICKEN || т == EntityType.SHEEP) && a.isAlive() && !a.isBaby() && !a.hasCustomName() && !a.isLeashed();
   }

   private Animal найтиЗверя(BoryaEntity who, ServerLevel мир, int даль, long сейчас) {
      this.недостать.values().removeIf((до) -> до < сейчас);
      this.загоны.values().removeIf((з) -> з.до() < сейчас);
      Animal лучший = null;
      double ближе = (double)даль * (double)даль;

      for(Animal a : мир.getEntitiesOfClass(Animal.class, who.getBoundingBox().inflate((double)даль, (double)8.0F, (double)даль), Поесть::годится)) {
         double d = who.distanceToSqr(a);
         if (this.вВоде.contains(a.getUUID())) {
            if (a.isInWater()) {
               continue;
            }

            this.вВоде.remove(a.getUUID());
         }

         if (!(d > ближе) && !this.недостать.containsKey(a.getUUID()) && !this.вЗагоне(мир, a, сейчас)) {
            лучший = a;
            ближе = d;
         }
      }

      return лучший;
   }

   private boolean вЗагоне(ServerLevel мир, Animal a, long сейчас) {
      Загон было = (Загон)this.загоны.get(a.getUUID());
      if (было != null && было.где().distManhattan(a.blockPosition()) <= 2) {
         return было.да();
      } else {
         boolean да = загон(мир, a.blockPosition());
         this.загоны.put(a.getUUID(), new Загон(да, a.blockPosition(), сейчас + 600L));
         McFriend.LOGGER.info("Боря: голоден — {} {}: {}", new Object[]{a.getName().getString(), a.blockPosition().toShortString(), да ? "в загоне, не трогаю" : "не в загоне"});
         return да;
      }
   }

   static boolean загон(ServerLevel мир, BlockPos старт) {
      ArrayDeque<BlockPos> очередь = new ArrayDeque();
      Set<Long> были = new HashSet();
      очередь.add(старт);
      были.add(старт.asLong());
      boolean забор = false;
      int клеток = 0;

      while(true) {
         if (очередь.isEmpty()) {
            return забор;
         }

         BlockPos p = (BlockPos)очередь.poll();
         if (Math.abs(p.getX() - старт.getX()) > 16 || Math.abs(p.getZ() - старт.getZ()) > 16) {
            break;
         }

         ++клеток;
         if (клеток > 400) {
            break;
         }

         for(Direction сторона : Direction.Plane.HORIZONTAL) {
            BlockPos q = p.relative(сторона);
            if (были.add(q.asLong())) {
               if (!мир.isLoaded(q)) {
                  return true;
               }

               BlockState ноги = мир.getBlockState(q);
               if (!заборный(ноги) && !заборный(мир.getBlockState(q.above()))) {
                  if (ноги.getCollisionShape(мир, q).isEmpty()) {
                     очередь.add(q);
                  }
               } else {
                  забор = true;
               }
            }
         }
      }

      return false;
   }

   private static boolean заборный(BlockState s) {
      return s.is(BlockTags.FENCES) || s.is(BlockTags.WALLS) || s.is(BlockTags.FENCE_GATES);
   }

   private void взятьОружие(BoryaEntity who) {
      if (!Снаряжение.лучшийМеч(who).isEmpty()) {
         who.снаряжение().достатьМеч(who, (Entity)null);
      } else {
         ItemStack топор = Axes.лучший(who);
         if (!топор.isEmpty() && топор != who.getMainHandItem()) {
            Container мешок = who.bag();

            for(int i = 0; i < мешок.getContainerSize(); ++i) {
               if (мешок.getItem(i) == топор) {
                  мешок.setItem(i, who.getMainHandItem());
                  who.setItemInHand(InteractionHand.MAIN_HAND, топор);
                  this.убратьТопор = true;
                  return;
               }
            }

         }
      }
   }

   private void охота(BoryaEntity who, ServerLevel мир, long сейчас) {
      Animal з = this.зверь;
      if (з == null) {
         this.кончил = true;
      } else if (!з.isAlive()) {
         if (з.getLastHurtByMob() == who) {
            McFriend.LOGGER.info("Боря: голоден — добыл {}", з.getName().getString());
            Remark.сказать(who, Lines.ЕДА_ДОБЫЛ, this.охотаЧья);
            this.ближеК = Double.MAX_VALUE;
            this.ближеВ = сейчас;
            this.гдеУбил = з.position();
            this.шаг = Шаг.ПОДБИРАЕТ;
            this.шагС = сейчас;
            Vec3 там = this.гдеУбил;
            who.хочу("голод: охота", (e) -> e.position().distanceToSqr(там) < (double)64.0F && сОхоты(e.getItem()), сейчас + 400L + 40L);
         } else {
            this.зверь = null;
            if (!this.охотаДальше(who, мир, сейчас)) {
               this.кончил = true;
            }

         }
      } else if (сейчас - this.шагС > 600L) {
         McFriend.LOGGER.info("Боря: голоден — {} не догнать, бросаю", з.getName().getString());
         Remark.сказать(who, Lines.ЕДА_УБЕЖАЛ, (Object)null);
         this.просить(Lines.ЕДА_ОХОТА_НЕ_ВЫШЛА, сейчас + 600L);
         this.недостать.put(з.getUUID(), сейчас + 1200L);
         this.кончил = true;
      } else {
         who.снаряжение().дерётся(who);
         this.смотреть(who, з);
         if (!((double)who.distanceTo(з) > 2.6) && who.hasLineOfSight(з)) {
            this.неДошёл = 0;
            this.уБерегаС = -1L;
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }

            if (сейчас >= this.готовВ) {
               this.ударить(who, з, сейчас);
            }

         } else {
            this.догнать(who, мир, з, сейчас);
         }
      }
   }

   private void догнать(BoryaEntity who, ServerLevel мир, Animal з, long сейчас) {
      BlockPos там = з.blockPosition();
      boolean ушёл = this.куда == null || там.distSqr(this.куда) > (double)2.25F;
      boolean стоит = this.trip < 0 || who.trip() != this.trip;
      if (з.isInWater() && стоит && this.куда != null && !who.isInWater()) {
         this.trip = -1;
         if (this.уБерегаС < 0L) {
            this.уБерегаС = сейчас;
            McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достаю, смотрю пару секунд", з.getName().getString(), з.blockPosition().toShortString());
         }

         if (сейчас - this.уБерегаС >= 40L) {
            this.уБерегаС = -1L;
            McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу", з.getName().getString(), з.blockPosition().toShortString());
            this.вВоде.add(з.getUUID());
            Remark.сказать(who, Lines.ЕДА_ЗВЕРЬ_В_ВОДЕ, (Object)null);
            if (!this.охотаДальше(who, мир, сейчас)) {
               this.кончил = true;
            }

         }
      } else {
         this.уБерегаС = -1L;
         if (this.trip >= 0 && who.trip() != this.trip) {
            this.trip = -1;
            if (з.isInWater()) {
               McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу", з.getName().getString(), з.blockPosition().toShortString());
               this.вВоде.add(з.getUUID());
               Remark.сказать(who, Lines.ЕДА_ЗВЕРЬ_В_ВОДЕ, (Object)null);
               if (!this.охотаДальше(who, мир, сейчас)) {
                  this.кончил = true;
               }

               return;
            }

            if (!ушёл && ++this.неДошёл >= 2) {
               McFriend.LOGGER.info("Боря: голоден — до {} {} не дойти, бросаю", з.getName().getString(), там.toShortString());
               this.неДостать(who, з, сейчас);
               this.недостать.put(з.getUUID(), сейчас + 1200L);
               if (!this.охотаДальше(who, мир, сейчас)) {
                  this.кончил = true;
               }

               return;
            }

            ушёл = true;
         }

         if (ушёл && сейчас - this.послалВ >= 10L) {
            this.послалВ = сейчас;
            this.куда = там;
            who.hurry(true);
            who.вплавь(false);
            who.строить(з.getY() - who.getY() >= (double)1.0F);
            who.догоняет((double)who.distanceTo(з) > (double)6.0F);
            if (who.sendTo(там)) {
               this.trip = who.trip();
            }
         }

      }
   }

   private ServerPlayer ктоЗабрал(ServerLevel мир, List<ItemEntity> лежит) {
      ServerPlayer забрал = null;
      Set<UUID> есть = new HashSet();

      for(ItemEntity e : лежит) {
         есть.add(e.getUUID());
      }

      Iterator<Map.Entry<UUID, ItemEntity>> it = this.добыча.entrySet().iterator();

      while(it.hasNext()) {
         Map.Entry<UUID, ItemEntity> было = (Map.Entry)it.next();
         if (!есть.contains(было.getKey())) {
            it.remove();
            ItemEntity e = (ItemEntity)было.getValue();
            if (забрал == null) {
               Item что = e.getItem().getItem();

               for(ServerPlayer ты : мир.players()) {
                  Map<Item, Integer> было2 = (Map)this.былоУТебя.get(ты.getUUID());
                  if (!ты.isSpectator() && ты.position().distanceTo(e.position()) <= (double)3.0F && было2 != null && ты.getInventory().countItem(что) > (Integer)было2.getOrDefault(что, 0)) {
                     забрал = ты;
                     break;
                  }
               }
            }
         }
      }

      for(ItemEntity e : лежит) {
         if (this.добыча.putIfAbsent(e.getUUID(), e) == null) {
            Item что = e.getItem().getItem();

            for(ServerPlayer ты : мир.players()) {
               if ((double)ты.distanceTo(e) <= (double)32.0F) {
                  ((Map)this.былоУТебя.computeIfAbsent(ты.getUUID(), (к) -> new HashMap())).putIfAbsent(что, ты.getInventory().countItem(что));
               }
            }
         }
      }

      return забрал;
   }

   private void ударить(BoryaEntity who, Animal з, long сейчас) {
      this.готовВ = сейчас + 12L;
      who.swing(InteractionHand.MAIN_HAND);
      ItemStack рука = who.getMainHandItem();
      boolean оружием = Снаряжение.ступеньМеча(рука) > 0 || Axes.ступень(рука) > 0;
      float сила = оружием ? Снаряжение.урон(рука, з) : 2.0F;
      if (з.hurt(who.damageSources().mobAttack(who), сила)) {
         who.setLastHurtMob(з);
         who.playSound(оружием ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK, 1.0F, 1.0F);
         if (оружием) {
            рука.hurtAndBreak(1, who, EquipmentSlot.MAINHAND);
         }
      }

   }

   static boolean сОхоты(ItemStack s) {
      return s.has(DataComponents.FOOD) || s.is(Items.LEATHER) || s.is(Items.FEATHER) || s.is(ItemTags.WOOL);
   }

   private void подбирать(BoryaEntity who, ServerLevel мир, long сейчас) {
      List<ItemEntity> лежит = мир.getEntitiesOfClass(ItemEntity.class, (new AABB(BlockPos.containing(this.гдеУбил))).inflate((double)8.0F), (ex) -> ex.isAlive() && сОхоты(ex.getItem()));
      ServerPlayer забрал = this.ктоЗабрал(мир, лежит);
      if (забрал != null) {
         McFriend.LOGGER.info("Боря: голоден — ты подобрал мою добычу, прошу назад");
         who.bubble().оборвать(this.охотаЧья);
         who.неХочу("голод: охота");
         this.смотреть(who, (Object)null);
         this.ты = забрал;
         this.своё = true;
         this.спросил = false;
         this.напомнил = false;
         this.шаг = Шаг.ПРОСИТ;
         this.шагС = сейчас;
         this.добыча.clear();
         this.былоУТебя.clear();
      } else {
         boolean притянул = false;

         for(ItemEntity e : лежит) {
            if (e.isAlive() && e.isInWater() && !Pickup.достаёт(who, e) && (double)e.distanceTo(who) <= (double)4.0F && who.hasLineOfSight(e) && who.притянуть(e)) {
               McFriend.LOGGER.info("Боря: голоден — добыча {} на воде в {} бл: притянул к себе", e.getItem().getHoverName().getString(), String.format(Locale.ROOT, "%.1f", e.distanceTo(who)));
               притянул = true;
            }
         }

         if (притянул) {
            лежит = лежит.stream().filter(Entity::isAlive).toList();
         }

         ItemEntity ближайшее = (ItemEntity)лежит.stream().min(Comparator.comparingDouble((ex) -> ex.distanceToSqr(who))).orElse((Object)null);
         if (ближайшее != null && !Pickup.достаёт(who, ближайшее)) {
            double д = (double)ближайшее.distanceTo(who);
            if (д < this.ближеК - (double)0.5F) {
               this.ближеК = д;
               this.ближеВ = сейчас;
            } else if (сейчас - this.ближеВ > 100L) {
               McFriend.LOGGER.info("Боря: голоден — к добыче {} не подойти 5 с, бросаю{}", ближайшее.blockPosition().toShortString(), ближайшее.isInWater() ? " (в воде)" : "");
               if (ближайшее.isInWater()) {
                  Remark.сказать(who, Lines.ЕДА_МЯСО_В_ВОДЕ, (Object)null);
               }

               лежит = List.of();
            }
         }

         if (!лежит.isEmpty() && сейчас - this.шагС <= 400L) {
            ItemEntity ближнее = (ItemEntity)лежит.get(0);

            for(ItemEntity e : лежит) {
               if (e.distanceToSqr(who) < ближнее.distanceToSqr(who)) {
                  ближнее = e;
               }
            }

            this.смотреть(who, ближнее);
            if (Pickup.достаёт(who, ближнее)) {
               if (this.trip >= 0 && who.trip() == this.trip) {
                  who.stop();
                  this.trip = -1;
               }

            } else {
               if (сейчас - this.послалВ >= 20L && (who.цельХода() == null || this.куда == null || ближнее.blockPosition().distSqr(this.куда) > (double)2.25F)) {
                  this.послалВ = сейчас;
                  this.куда = ближнее.blockPosition();
                  if (who.sendTo(ближнее.blockPosition())) {
                     this.trip = who.trip();
                  }
               }

            }
         } else {
            who.неХочу("голод: охота");
            this.смотреть(who, (Object)null);
            this.охотился = true;
            this.поел(who);
         }
      }
   }

   private boolean охотаДальше(BoryaEntity who, ServerLevel мир, long сейчас) {
      if (!(запас(who) >= (double)10.0F) && можноОхотиться(who, мир, сытость(who))) {
         Animal ещё = this.найтиЗверя(who, мир, who.switched("ходить за мной") ? 16 : 64, сейчас);
         if (ещё == null) {
            return false;
         } else {
            this.зверь = ещё;
            this.шаг = Шаг.ОХОТА;
            this.шагС = сейчас;
            this.куда = null;
            this.неДошёл = 0;
            this.уБерегаС = -1L;
            this.trip = -1;
            this.взятьОружие(who);
            return true;
         }
      } else {
         return false;
      }
   }

   private void начатьОбход(BoryaEntity who, ServerLevel мир) {
      this.обходТы = рядом(who, мир);
      this.обходС = this.обходТы != null ? this.обходТы.position() : who.position();
      Vec3 к = who.position().subtract(this.обходС);
      this.обходУгол = к.horizontalDistanceSqr() < (double)1.0F ? who.getRandom().nextDouble() * Math.PI * (double)2.0F : Math.atan2(к.z, к.x);
      this.обходТочка = 0;
      this.trip = -1;
      McFriend.LOGGER.info("Боря: голоден — зверей в {} бл нет, обхожу округу {}", 64, this.обходТы != null ? "вокруг тебя" : "вокруг себя");
   }

   private void обходить(BoryaEntity who, ServerLevel мир, long сейчас) {
      if (!this.зверьПоПути(who, мир, сейчас, false)) {
         if (this.обходТочка >= 8) {
            who.голод().обошёл(сейчас);
            McFriend.LOGGER.info("Боря: голоден — обошёл округу, зверей нет");
            this.просить(Lines.ЕДА_ОБОШЁЛ, сейчас + 600L);
            this.кончил = true;
         } else if (this.trip >= 0) {
            boolean идёт = who.trip() == this.trip;
            boolean далеко = this.обходТы != null && this.обходТы.isAlive() && this.обходТы.level() == мир && (double)who.distanceTo(this.обходТы) > (double)64.0F * (this.обходШире ? (double)2.0F : (double)1.0F);
            boolean стоит = false;
            if (идёт && сейчас - this.точкаПровер >= 60L) {
               double д = who.position().distanceTo(Vec3.atBottomCenterOf(this.точкаКуда));
               стоит = д > this.точкаБыло - (double)2.0F;
               this.точкаБыло = д;
               this.точкаПровер = сейчас;
            }

            if (!идёт || далеко || стоит || сейчас - this.точкаС >= 600L) {
               if (идёт) {
                  who.stop();
               }

               if (далеко || стоит) {
                  McFriend.LOGGER.info("Боря: голоден — обход: к точке {} {}, дальше", this.обходТочка + 1, далеко ? "ушёл бы от тебя дальше 64" : "не подойти");
               }

               this.trip = -1;
               ++this.обходТочка;
            }
         } else {
            boolean вокругТебя = this.обходТы != null && this.обходТы.isAlive() && this.обходТы.level() == мир;
            Vec3 центр = вокругТебя ? this.обходТы.position() : this.обходС;
            double радиус = (this.обходТы != null ? (double)48.0F : (double)64.0F) * (this.обходШире ? (double)2.0F : (double)1.0F);
            double угол = this.обходУгол + (double)this.обходТочка * (Math.PI / 4D);
            BlockPos куда = null;

            for(double r : new double[]{радиус, радиус - (double)12.0F, радиус - (double)24.0F, радиус + (double)12.0F}) {
               куда = наЗемле(мир, Mth.floor(центр.x + Math.cos(угол) * r), Mth.floor(центр.z + Math.sin(угол) * r));
               if (куда != null) {
                  break;
               }
            }

            if (куда == null) {
               McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {} в воде, в лаве или не загружена, дальше", this.обходТочка + 1, 8);
               ++this.обходТочка;
            } else {
               McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {}, {}", new Object[]{this.обходТочка + 1, 8, куда.toShortString()});
               who.hurry(false);
               who.вплавь(false);
               who.строить(false);
               if (who.sendTo(куда)) {
                  this.trip = who.trip();
                  this.точкаС = сейчас;
                  this.точкаКуда = куда;
                  this.точкаБыло = who.position().distanceTo(Vec3.atBottomCenterOf(куда));
                  this.точкаПровер = сейчас;
               } else {
                  ++this.обходТочка;
               }

            }
         }
      }
   }

   private void домой(BoryaEntity who, ServerLevel мир, long сейчас) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && сейчас - this.шагС <= 6000L && !(Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) <= (double)48.0F)) {
         if (!this.зверьПоПути(who, мир, сейчас, true)) {
            this.идтиДалеко(who, BlockPos.containing(дом.x(), (double)(дом.низ() + 1), дом.z()), сейчас);
         }
      } else {
         this.кончил = true;
      }
   }

   private void кТебе(BoryaEntity who, ServerLevel мир, long сейчас) {
      ServerPlayer ты = this.кТебе;
      if (ты != null && ты.isAlive() && ты.level() == мир && !ты.isSpectator() && сейчас - this.шагС <= 6000L && !((double)who.distanceTo(ты) <= (double)48.0F) && !who.шахта().тыНедоступен()) {
         if (!this.зверьПоПути(who, мир, сейчас, true)) {
            this.идтиДалеко(who, ты.blockPosition(), сейчас);
         }
      } else {
         this.кончил = true;
      }
   }

   private void идтиДалеко(BoryaEntity who, BlockPos куда, long сейчас) {
      boolean идёт = this.trip >= 0 && who.trip() == this.trip;
      if ((!идёт || this.куда != null && !(this.куда.distSqr(куда) < (double)64.0F)) && сейчас - this.послалВ >= 40L) {
         this.послалВ = сейчас;
         this.куда = куда;
         who.hurry(true);
         who.вплавь(true);
         who.строить(false);
         if (who.sendTo(куда)) {
            this.trip = who.trip();
         }

      }
   }

   private boolean зверьПоПути(BoryaEntity who, ServerLevel мир, long сейчас, boolean спешит) {
      if ((сейчас - this.шагС) % 20L == 0L && (можноОхотиться(who, мир, сытость(who)) || спешит && сытость(who) < (double)3.0F)) {
         Animal з = this.найтиЗверя(who, мир, 64, сейчас);
         if (з == null) {
            return false;
         } else {
            McFriend.LOGGER.info("Боря: голоден — по пути нашёл {} {}, охочусь", з.getName().getString(), з.blockPosition().toShortString());
            if (who.hasLineOfSight(з)) {
               Remark.сказать(who, Lines.ЕДА_ЗАМЕТИЛ, (Object)null);
            }

            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
            }

            this.зверь = з;
            this.шаг = Шаг.ОХОТА;
            this.шагС = сейчас;
            this.куда = null;
            this.неДошёл = 0;
            this.trip = -1;
            this.ухожу(who);
            this.взятьОружие(who);
            return true;
         }
      } else {
         return false;
      }
   }

   private static BlockPos наЗемле(ServerLevel мир, int x, int z) {
      BlockPos низ = new BlockPos(x, мир.getMinBuildHeight(), z);
      if (!мир.hasChunkAt(низ)) {
         return null;
      } else {
         BlockPos ноги = new BlockPos(x, мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
         return мир.getFluidState(ноги).isEmpty() && мир.getFluidState(ноги.below()).isEmpty() && !Terrain.burning(мир, ноги.below()) ? ноги : null;
      }
   }

   private void просить(BoryaEntity who, ServerLevel мир, long сейчас) {
      ServerPlayer ты = this.ты;
      if (ты != null && ты.isAlive() && ты.level() == мир && !ты.isSpectator()) {
         if (who.шахта().тыНедоступен()) {
            McFriend.LOGGER.info("Боря: голоден — ты в шахте, вниз просить не иду");
            who.голод().неЖдать();
            if (this.спросил) {
               who.голод().непросил();
            }

            this.кончил = true;
         } else {
            long до = this.взятоДо;

            for(BoryaEntity.Подобрал п : who.подобрано()) {
               if (п.когда() > this.взятоДо) {
                  до = Math.max(до, п.когда());
                  if (п.от() == ты) {
                     if (this.разом.isEmpty()) {
                        this.разомС = сейчас;
                     }

                     this.разом.add(п);
                  }
               }
            }

            this.взятоДо = до;
            if (!this.разом.isEmpty()) {
               BoryaEntity.Подобрал ответ = ответ(this.разом);
               if (!можноИзРук(ответ.что()) && сейчас - this.разомС < 80L && едаВместе(who, мир, ты, this.разом, сейчас)) {
                  this.ждать(who, мир, ты, сейчас);
                  return;
               }

               if (this.разом.size() > 1) {
                  McFriend.LOGGER.info("Боря: голоден — ты кинул разом {} вещей: отвечаю на {}, прочее молча себе", this.разом.size(), ответ.что().getHoverName().getString());
               }

               this.разом.clear();
               if (this.спросил || this.напомнил || можноИзРук(ответ.что()) || ответ.что().is(Items.GOLDEN_APPLE) || ответ.что().is(Items.ENCHANTED_GOLDEN_APPLE)) {
                  this.спросил = false;
                  who.голод().неЖдать();
                  this.дали(who, ты, ответ.что(), сейчас);
                  return;
               }
            }

            if (!this.спросил) {
               double d = (double)who.distanceTo(ты);
               if (!(d > (double)80.0F) && сейчас - this.шагС <= 1200L) {
                  if (d <= (double)10.0F) {
                     this.рядомПросить = true;
                  } else if (d > (double)16.0F) {
                     this.рядомПросить = false;
                  }

                  if (this.неБлиже(who, ты, сейчас) && Teleport.кТебеНетДороги(who, ты, "голоден, иду просить еду")) {
                     this.ближеС = -1L;
                  } else if (!this.рядомПросить) {
                     this.подойти(who, ты.blockPosition(), (double)3.0F);
                  } else if (!Sights.видитТебя(who, ты)) {
                     BlockPos откуда = Sights.откудаВидно(who, ты);
                     this.подойти(who, откуда != null ? откуда : ты.blockPosition(), откуда != null ? (double)1.0F : (double)3.0F);
                  } else {
                     if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                        this.trip = -1;
                     }

                     this.смотреть(who, ты);
                     if (!who.bubble().говорит() || сейчас - this.шагС >= 100L) {
                        ResourceLocation вид = this.своё ? Lines.ЕДА_МОЁ : (this.напомнил ? Lines.ЕДА_НАПОМНИТЬ : this.просьба(who, сейчас));
                        if (!Remark.сказать(who, вид, this)) {
                           who.bubble().сказать(фраза(who, вид), "спокойно", this);
                        }

                        this.спросил = true;
                        this.спросилВ = сейчас;
                        this.ждатьДо = сейчас + (long)(this.напомнил ? 30 : 10) * 20L;
                        who.голод().ждать(ты.getUUID());
                        who.голод().попросил(сейчас);
                        McFriend.LOGGER.info("Боря: голоден — прошу у тебя еду ({}), жду ответа колесом", вид.getPath());
                     }
                  }
               } else {
                  this.кончил = true;
               }
            } else if (who.погода().снаружиДождь() && !who.погода().вУкрытии()) {
               McFriend.LOGGER.info("Боря: голоден — пошёл дождь, ждать ответа не стал, прячусь");
               who.голод().неЖдать();
               who.голод().непросил();
               this.кончил = true;
            } else {
               boolean нет = who.голод().ответилНет();
               if (!нет && сейчас <= this.ждатьДо) {
                  this.ждать(who, мир, ты, сейчас);
               } else if (!нет && !this.напомнил && !this.своё) {
                  McFriend.LOGGER.info("Боря: голоден — ты промолчал, напоминаю");
                  this.напомнил = true;
                  this.спросил = false;
                  this.шагС = сейчас - 100L;
               } else {
                  McFriend.LOGGER.info("Боря: голоден — ты {}", нет ? "ответил «Нет»" : "промолчал");
                  who.голод().неЖдать();
                  if (this.своё) {
                     Remark.сказать(who, Lines.ЕДА_МОЁ_НЕТ, (Object)null);
                     who.дуться(ты, сейчас + 1200L);
                     who.обиделсяЗаДобычу(сейчас + 1200L);
                  } else {
                     Remark.сказать(who, Lines.ЕДА_НУ_ЛАДНО, (Object)null);
                  }

                  this.кончил = true;
               }
            }
         }
      } else {
         this.кончил = true;
      }
   }

   static String фраза(BoryaEntity who, ResourceLocation вид) {
      Lines.Фраза ф = Lines.про(вид, who, who.met(), who.getRandom());
      if (!ф.пусто()) {
         return ф.текст();
      } else {
         return Lines.ЕДА_НАПОМНИТЬ.equals(вид) ? "дай пожалуйста еды чувак" : "есть что поесть?";
      }
   }

   private void ждать(BoryaEntity who, ServerLevel мир, ServerPlayer ты, long сейчас) {
      ItemEntity вещь = брошено(who, мир, ты);
      if (вещь == null) {
         this.смотреть(who, ты);
         if (who.switched("ходить за мной")) {
            if (this.подойти(who, ты.blockPosition(), (double)3.0F) && this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }

         } else {
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }

         }
      } else {
         ++this.ждатьДо;
         this.смотреть(who, вещь);
         if (Pickup.достаёт(who, вещь)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
               this.trip = -1;
            }

         } else {
            if (сейчас - this.послалВ >= 20L && (who.цельХода() == null || this.куда == null || вещь.blockPosition().distSqr(this.куда) > (double)2.25F)) {
               this.послалВ = сейчас;
               this.куда = вещь.blockPosition();
               if (who.sendTo(вещь.blockPosition())) {
                  this.trip = who.trip();
               }
            }

         }
      }
   }

   private static ItemEntity брошено(BoryaEntity who, ServerLevel мир, ServerPlayer ты) {
      ItemEntity ближнее = null;

      for(ItemEntity e : мир.getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate((double)8.0F), (ex) -> ex.isAlive() && ex.getOwner() == ты && Pickup.лежит(ex) && !who.цветокМусор(ex))) {
         if (ближнее == null || e.distanceToSqr(who) < ближнее.distanceToSqr(who)) {
            ближнее = e;
         }
      }

      return ближнее;
   }

   private static BoryaEntity.Подобрал ответ(List<BoryaEntity.Подобрал> разом) {
      for(BoryaEntity.Подобрал п : разом) {
         if (можноИзРук(п.что())) {
            return п;
         }
      }

      for(BoryaEntity.Подобрал п : разом) {
         if (п.что().is(Items.GOLDEN_APPLE) || п.что().is(Items.ENCHANTED_GOLDEN_APPLE)) {
            return п;
         }
      }

      return (BoryaEntity.Подобрал)разом.get(0);
   }

   private static boolean едаВместе(BoryaEntity who, ServerLevel мир, ServerPlayer ты, List<BoryaEntity.Подобрал> разом, long сейчас) {
      long с = Long.MAX_VALUE;
      long по = Long.MIN_VALUE;

      for(BoryaEntity.Подобрал п : разом) {
         с = Math.min(с, п.брошено());
         по = Math.max(по, п.брошено());
      }

      for(ItemEntity e : мир.getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate((double)8.0F), (ex) -> ex.isAlive() && ex.getOwner() == ты && можноИзРук(ex.getItem()))) {
         long брошен = сейчас - (long)e.getAge();
         if (брошен >= с - 30L && брошен <= по + 30L) {
            return true;
         }
      }

      return false;
   }

   private void дали(BoryaEntity who, ServerPlayer ты, ItemStack дали, long сейчас) {
      McFriend.LOGGER.info("Боря: голоден — ты дал {}", дали.getHoverName().getString());
      if (можноИзРук(дали)) {
         ItemStack вМешке = вМешке(who, дали);
         if (!вМешке.isEmpty()) {
            this.благодарить = true;
            this.начатьЕсть(who, вМешке);
         } else {
            Remark.сказать(who, this.своё ? Lines.ЕДА_МОЁ_СПАСИБО : Lines.ЕДА_СПАСИБО, (Object)null);
            this.кончил = true;
         }
      } else if (!дали.is(Items.GOLDEN_APPLE) && !дали.is(Items.ENCHANTED_GOLDEN_APPLE)) {
         this.показать(who, Toss.take(who.bag(), дали, дали.getCount()), ты, сейчас);
         Remark.сказать(who, Lines.ЕДА_НЕ_ЕДА, (Object)null);
         if (!this.напомнил) {
            this.напомнил = true;
            this.шагС = сейчас;
         } else {
            this.кончил = true;
         }
      } else {
         if (!Remark.сказать(who, Lines.ЕДА_ЗОЛОТО_ВМЕСТО, this)) {
            who.bubble().сказать(фраза(who, Lines.ЕДА_НАПОМНИТЬ), "спокойно", this);
         }

         this.напомнил = true;
         this.спросил = true;
         this.спросилВ = сейчас;
         this.ждатьДо = сейчас + 600L;
         who.голод().ждать(ты.getUUID());
         McFriend.LOGGER.info("Боря: голоден — ты дал яблоко вместо еды: сберегу, жду обычную еду");
      }
   }

   private static ItemStack вМешке(BoryaEntity who, ItemStack как) {
      Container мешок = who.bag();

      for(int i = 0; i < мешок.getContainerSize(); ++i) {
         ItemStack s = мешок.getItem(i);
         if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, как)) {
            return s;
         }
      }

      return ItemStack.EMPTY;
   }

   private boolean подойти(BoryaEntity who, BlockPos куда, double близко) {
      double dx = who.getX() - ((double)куда.getX() + (double)0.5F);
      double dz = who.getZ() - ((double)куда.getZ() + (double)0.5F);
      if (Math.hypot(dx, dz) <= близко && Math.abs(who.getY() - (double)куда.getY()) < (double)2.5F) {
         return true;
      } else {
         boolean идёт = this.trip >= 0 && who.trip() == this.trip;
         boolean ушла = this.послан == null || this.послан.distSqr(куда) > (double)9.0F;
         if (!идёт || ушла) {
            who.вплавь(true);
            who.строить(false);
            who.hurry(true);
            if (who.sendTo(куда)) {
               this.trip = who.trip();
               this.послан = куда.immutable();
            }
         }

         return false;
      }
   }

   private void попутно(BoryaEntity who, ServerLevel мир, double сыт) {
      if (who.tickCount % 20 == 0) {
         long сейчас = мир.getGameTime();
         if (who.getHealth() < who.getMaxHealth() * 0.35F && сейчас >= this.золотоВ) {
            for(int i = 0; i < who.bag().getContainerSize(); ++i) {
               ItemStack s = who.bag().getItem(i);
               if (s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                  who.eat(мир, s.copyWithCount(1), (FoodProperties)s.get(DataComponents.FOOD));
                  s.shrink(1);
                  this.золотоВ = сейчас + 600L;
                  Remark.сказать(who, Lines.ЕДА_ЗОЛОТО_СЪЕЛ, (Object)null);
                  McFriend.LOGGER.info("Боря: съел золотое яблоко от беды, здоровье {}", who.getHealth());
                  return;
               }
            }
         }

         if (who.switched("ходить за мной") && сыт >= (double)5.0F && сыт < (double)7.0F && сейчас >= this.бурчитВ) {
            if (this.бурчитВ != 0L) {
               Remark.сказать(who, Lines.ЕДА_БУРЧИТ, (Object)null);
            }

            this.бурчитВ = сейчас + (long)(this.бурчитВ == 0L ? 600 + who.getRandom().nextInt(600) : 2400 + who.getRandom().nextInt(1200));
         }

         Player i = мир.getNearestPlayer(who, (double)8.0F);
         if (i instanceof ServerPlayer) {
            ServerPlayer ты = (ServerPlayer)i;
            if (!ты.isSpectator() && who.hasLineOfSight(ты)) {
               if (ты.getFoodData().getFoodLevel() <= 6 && сейчас >= this.отдалСвоюВ && !who.злится()) {
                  for(int i = 0; i < who.bag().getContainerSize(); ++i) {
                     ItemStack s = who.bag().getItem(i);
                     if (s.has(DataComponents.FOOD) && !s.is(Items.GOLDEN_APPLE) && !s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                        this.отдалСвоюВ = сейчас + 6000L;
                        Remark.сказать(who, Lines.ЕДА_ОТДАЁТ_СВОЮ, (Object)null);
                        this.отложить(1, ты, сейчас);
                        McFriend.LOGGER.info("Боря: у тебя полоска еды почти пустая — отдал своё");
                        return;
                     }
                  }
               }

               if (тыЕшь(ты) && просилБыКусочек(who, сыт) && who.голод().можноКусочек(сейчас) && Remark.сказать(who, Lines.ЕДА_ТЫ_ЕШЬ, (Object)null)) {
                  who.голод().кусочек(ты.getUUID(), сейчас);
               }

               return;
            }
         }

      }
   }

   static boolean тыЕшь(Player ты) {
      return ты.isUsingItem() && ты.getUseItem().has(DataComponents.FOOD);
   }

   static boolean просилБыКусочек(BoryaEntity who, double сыт) {
      boolean var10000;
      label25: {
         if (сыт < (double)7.0F && запас(who) <= (double)0.0F) {
            Task var4 = who.tasks().current();
            if (!(var4 instanceof Поесть)) {
               break label25;
            }

            Поесть п = (Поесть)var4;
            if (п.шаг != Шаг.ЕСТ) {
               break label25;
            }
         }

         var10000 = false;
         return var10000;
      }

      var10000 = true;
      return var10000;
   }

   private void отложить(int сколько, ServerPlayer кому, long сейчас) {
      this.отложено = сколько;
      this.отложеноКому = кому;
      this.отложеноС = сейчас;
   }

   private void отложенное(BoryaEntity who) {
      if (this.отложено != 0 && this.отложеноКому != null) {
         long сейчас = who.level().getGameTime();
         String текст = who.bubble().текст();
         boolean слово = текст != null && СЛОВО_ОТДАТЬ.matcher(текст.toLowerCase(Locale.ROOT)).find();
         if (сейчас - this.отложеноС >= 5L && (слово || !who.bubble().говорит() || сейчас - this.отложеноС >= 100L)) {
            for(int i = 0; i < who.bag().getContainerSize() && this.отложено != 0; ++i) {
               ItemStack s = who.bag().getItem(i);
               if (s.has(DataComponents.FOOD) && !s.is(Items.GOLDEN_APPLE) && !s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                  int сколько = this.отложено < 0 ? s.getCount() : Math.min(this.отложено, s.getCount());
                  Toss.подНоги(who, s.split(сколько), this.отложеноКому.position());
                  if (this.отложено > 0) {
                     this.отложено -= сколько;
                  }
               }
            }

            this.отложено = 0;
            this.отложеноКому = null;
         }
      }
   }

   private boolean заказ(BoryaEntity who, ServerLevel мир) {
      long сейчас = мир.getGameTime();
      ServerPlayer ты = мир.getServer().getPlayerList().getPlayer(who.найдиЕды());
      if (this.приВстрече && this.приВстречеДля != who.найдиЕдыС()) {
         this.приВстрече = false;
      }

      if (ты != null && (сейчас - who.найдиЕдыС() <= 12000L || this.приВстрече)) {
         if (this.приВстрече) {
            if (ты.level() == мир && !((double)who.distanceTo(ты) > (double)60.0F)) {
               this.приВстрече = false;
               this.ты = ты;
               this.план = План.ОТДАТЬ;
               McFriend.LOGGER.info("Боря: «Найди еды» — ты ближе {} блоков, несу и отдаю", 60);
               return true;
            } else {
               return false;
            }
         } else if (who.найдиЕдыПозвал()) {
            this.ты = ты;
            this.план = План.ОТДАТЬ;
            return true;
         } else if (who.погода().снаружиДождь()) {
            return false;
         } else if (сейчас < this.планДо) {
            return this.план != План.НИЧЕГО;
         } else {
            this.планДо = сейчас + 20L;
            if (this.заказС != who.найдиЕдыС()) {
               this.заказС = who.найдиЕдыС();
               this.заказГдеТы = ты.position();
               this.заказЦель = 4 + who.getRandom().nextInt(4);
               this.заказКругов = 0;
               this.елСам = false;
            }

            this.ты = ты;
            if (еды(who) >= this.заказЦель) {
               this.план = План.ОТДАТЬ;
               return true;
            } else if (who.шахта().глубоко(who)) {
               this.план = План.ОТДАТЬ;
               return true;
            } else {
               this.зверь = this.найтиЗверя(who, мир, 64, сейчас);
               План п = this.зверь != null ? План.ОХОТА : (this.заказКругов < 2 ? План.ОБХОД : План.ОТДАТЬ);
               if (this.сперваНаверх(who, мир, п)) {
                  this.план = План.НАВЕРХ;
                  return true;
               } else {
                  if (п == План.ОБХОД) {
                     this.обходШире = this.заказКругов == 1;
                     ++this.заказКругов;
                  }

                  this.план = п;
                  return true;
               }
            }
         }
      } else {
         McFriend.LOGGER.info("Боря: «Найди еды» — тебя нет или ищу дольше 10 минут, бросаю");
         who.найдиЕды((UUID)null, 0L, false);
         this.приВстрече = false;
         return false;
      }
   }

   private void наверх(BoryaEntity who, ServerLevel мир, long сейчас) {
      if (this.trip < 0 || who.trip() != this.trip) {
         if (WalkerEntity.выбрался(мир, who.blockPosition())) {
            McFriend.LOGGER.info("Боря: голоден — выбрался наверх в {}, ищу еду отсюда", who.blockPosition().toShortString());
            this.кончил = true;
         } else {
            if (this.trip < 0) {
               who.hurry(false);
               who.вплавь(true);
               who.строить(true);
               if (who.выбратьсяНаверх()) {
                  this.trip = who.trip();
                  McFriend.LOGGER.info("Боря: голоден — под землёй ({}), за едой сперва наверх", who.blockPosition().toShortString());
                  return;
               }
            }

            this.наверхНеДо = сейчас + 1200L;
            this.кончил = true;
            McFriend.LOGGER.info("Боря: голоден — наверх не выбрался ({}), решаю, как было", who.blockPosition().toShortString());
         }
      }
   }

   private static int еды(BoryaEntity who) {
      int всего = 0;

      for(int i = 0; i < who.bag().getContainerSize(); ++i) {
         ItemStack s = who.bag().getItem(i);
         if (s.has(DataComponents.FOOD) && !s.is(Items.GOLDEN_APPLE) && !s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            всего += s.getCount();
         }
      }

      return всего;
   }

   private void отдать(BoryaEntity who, ServerLevel мир, long сейчас) {
      ServerPlayer ты = this.ты;
      if (ты != null && ты.isAlive() && ты.level() == мир) {
         if (this.отдатьС == 0L) {
            this.отдатьС = сейчас;
            this.далеко = this.заказГдеТы != null && ты.position().distanceTo(this.заказГдеТы) > (double)24.0F;
         }

         if (this.кинутьВ != 0L || !((double)who.distanceTo(ты) > (double)3.5F) && who.hasLineOfSight(ты)) {
            this.смотреть(who, ты);
            if (this.кинутьВ == 0L) {
               if (this.trip >= 0 && who.trip() == this.trip) {
                  who.stop();
                  this.trip = -1;
               }

               int есть = еды(who);
               ResourceLocation вид = who.найдиЕдыПозвал() ? (есть == 0 ? Lines.НАЙДИ_ЗА_МНОЙ_ПУСТО : Lines.НАЙДИ_ЗА_МНОЙ_ДЕРЖИ) : (есть == 0 ? Lines.НАЙДИ_НИЧЕГО : (this.далеко ? Lines.НАЙДИ_НАШЁЛ_ТЕБЯ : (ты.getInventory().getFreeSlot() < 0 ? Lines.НАЙДИ_ПОЛНЫЙ : Lines.НАЙДИ_ДЕРЖИ)));
               Set<String> метки = new HashSet();
               метки.add("охота");

               for(int i = 0; i < who.bag().getContainerSize(); ++i) {
                  if (СЫРОЕ.contains(who.bag().getItem(i).getItem())) {
                     метки.add("сырое");
                  }
               }

               if (this.елСам) {
                  метки.add("ел сам");
               }

               Remark.сказать(who, вид, (Object)null, метки);
               McFriend.LOGGER.info("Боря: «Найди еды» — принёс тебе {} ({})", есть, вид.getPath());
               if (есть > 0) {
                  this.отложить(-1, ты, сейчас);
               }

               this.кинутьВ = сейчас;
            }

            if (who.найдиЕдыЗаМной()) {
               who.flip("ходить за мной", true);
            }

            who.найдиЕды((UUID)null, 0L, false);
            this.кончил = true;
         } else if ((double)who.distanceTo(ты) > (double)60.0F) {
            this.приВстрече = true;
            this.приВстречеДля = who.найдиЕдыС();
            this.кончил = true;
            McFriend.LOGGER.info("Боря: «Найди еды» — ты дальше {} блоков, ношу с собой, отдам при встрече", 60);
         } else if (this.неБлиже(who, ты, сейчас) && Teleport.кТебеНетДороги(who, ты, "«Найди еды», несу тебе")) {
            this.ближеС = -1L;
         } else if (сейчас - this.отдатьС > 6000L) {
            McFriend.LOGGER.info("Боря: «Найди еды» — до тебя не дойти, бросаю");
            who.найдиЕды((UUID)null, 0L, false);
            this.кончил = true;
         } else {
            if (сейчас % 10L == 0L || this.взгляд instanceof Animal) {
               this.смотреть(who, Sights.видитТебя(who, ты) ? ты : null);
            }

            this.идтиДалеко(who, ты.blockPosition(), сейчас);
         }
      } else {
         who.найдиЕды((UUID)null, 0L, false);
         this.кончил = true;
      }
   }

   private void просить(ResourceLocation вид, long до) {
      this.просьба = вид;
      this.просьбаДо = до;
   }

   private ResourceLocation просьба(BoryaEntity who, long сейчас) {
      ResourceLocation своя = this.просьба != null && сейчас <= this.просьбаДо ? this.просьба : null;
      this.просьба = null;
      if (Lines.ЕДА_ПРИШЁЛ.equals(своя)) {
         who.голод().дождался(who);
         return своя;
      } else if (!who.голод().ждалТебя() && !who.голод().ждалБы(who, сейчас)) {
         return своя != null ? своя : Lines.ЕДА_ПРОСИТ;
      } else {
         who.голод().дождался(who);
         return Lines.ЕДА_ЖДАЛ;
      }
   }

   private void неДостать(BoryaEntity who, Animal з, long сейчас) {
      ResourceLocation вид = з instanceof Cow ? Lines.ЕДА_НЕ_ДОСТАТЬ_КОРОВУ : (з instanceof Pig ? Lines.ЕДА_НЕ_ДОСТАТЬ_СВИНЬЮ : (з instanceof Sheep ? Lines.ЕДА_НЕ_ДОСТАТЬ_ОВЦУ : (з instanceof Chicken ? Lines.ЕДА_НЕ_ДОСТАТЬ_КУРИЦУ : null)));
      double выше = з.getY() - who.getY();
      String где = выше > (double)1.5F ? "выше" : (выше < (double)-1.5F ? "ниже" : "за преградой");
      if (вид != null) {
         Remark.сказать(who, вид, (Object)null, Set.of(где));
      }

      this.просить(Lines.ЕДА_ОХОТА_НЕ_ВЫШЛА, сейчас + 600L);
   }

   private void показать(BoryaEntity who, ItemStack что, ServerPlayer ты, long сейчас) {
      this.отдатьНазад(who);
      if (!что.isEmpty()) {
         if (!who.getOffhandItem().isEmpty()) {
            Toss.toss(who, что, ты.getEyePosition());
         } else {
            this.назад = что;
            this.кому = ты;
            this.назадС = сейчас;
            who.setItemInHand(InteractionHand.OFF_HAND, что);
            who.показывать(true);
         }
      }
   }

   private void показ(BoryaEntity who, long сейчас) {
      if (!this.назад.isEmpty()) {
         Vec3 рука = who.position().add((double)0.0F, (double)1.0F, (double)0.0F).add(Vec3.directionFromRotation(0.0F, who.yBodyRot).scale(0.6));
         Gaze.глазами(who, рука);
         if (сейчас - this.назадС > 20L && !who.bubble().говорит() || сейчас - this.назадС > 80L) {
            this.отдатьНазад(who);
         }

      }
   }

   private void отдатьНазад(BoryaEntity who) {
      if (!this.назад.isEmpty()) {
         ItemStack что = who.getOffhandItem();
         who.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
         who.показывать(false);
         Gaze.отпустить(who, (Object)null);
         if (!что.isEmpty()) {
            Toss.toss(who, что, this.кому != null ? this.кому.getEyePosition() : who.getEyePosition());
         }

         this.назад = ItemStack.EMPTY;
         this.кому = null;
      }
   }

   private void смотреть(BoryaEntity who, Object на) {
      if (this.взгляд != null && this.взгляд != на) {
         Gaze.отпустить(who, this.взгляд);
      }

      this.взгляд = на;
      if (на instanceof Entity кто) {
         Gaze.глазами(who, кто);
      } else if (на instanceof Vec3 точка) {
         Gaze.глазами(who, точка);
      }

   }

   static {
      СЫРОЕ = Set.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON);
   }

   private static enum План {
      НИЧЕГО,
      СУНДУК,
      ОХОТА,
      ПРОСИТЬ,
      ОБХОД,
      ДОМОЙ,
      К_ТЕБЕ,
      ОТДАТЬ,
      ДЕРЕВНЯ,
      НАВЕРХ;

      // $FF: synthetic method
      private static План[] $values() {
         return new План[]{НИЧЕГО, СУНДУК, ОХОТА, ПРОСИТЬ, ОБХОД, ДОМОЙ, К_ТЕБЕ, ОТДАТЬ, ДЕРЕВНЯ, НАВЕРХ};
      }
   }

   private static enum Шаг {
      ЕСТ,
      К_СУНДУКУ,
      СУНДУК,
      ОХОТА,
      ПОДБИРАЕТ,
      ПРОСИТ,
      ОБХОДИТ,
      ДОМОЙ,
      К_ТЕБЕ,
      ОТДАЁТ,
      НАВЕРХ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{ЕСТ, К_СУНДУКУ, СУНДУК, ОХОТА, ПОДБИРАЕТ, ПРОСИТ, ОБХОДИТ, ДОМОЙ, К_ТЕБЕ, ОТДАЁТ, НАВЕРХ};
      }
   }

   private static record Загон(boolean да, BlockPos где, long до) {
   }
}
