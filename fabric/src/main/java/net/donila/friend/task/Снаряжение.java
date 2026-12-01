package net.donila.friend.task;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Tiers;
import net.minecraft.core.Holder;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.Container;
import net.minecraft.world.item.TieredItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;


import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriendFabric;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
public final class Снаряжение {
   public static int умеетНаСтенде;
   static final int ЖДЁТ = 600;
   static final double ПРОСИТ_БЛИЖЕ = (double)8.0F;
   static final int УБРАТЬ_ПОСЛЕ = 40;
   private BoryaEntity.Подобрал виделПодарок;
   private long дракаВ = -4611686018427387904L;
   private long лукВзялВ = -4611686018427387904L;
   private long щитВзялВ = -4611686018427387904L;
   private int просилМеч;
   private int просилБроню;
   private long ждётС = -1L;
   private boolean ждётБроню;
   public static boolean размахНаСтенде;
   public static boolean прыжокНаСтенде;
   public static boolean лукНаСтенде;
   public static boolean щитНаСтенде;
   public static boolean скелетыНаСтенде;
   public static boolean криперНаСтенде;
   private ItemStack мечДраки;
   private final Инструменты инструменты;
   private Получено получено;
   private Обратно обратно;

   public Снаряжение() {
      this.мечДраки = ItemStack.EMPTY;
      this.инструменты = new Инструменты();
   }

   boolean лукТолькоВзял(BoryaEntity who) {
      return who.level().getGameTime() == this.лукВзялВ;
   }

   public boolean щитТолькоВзял(BoryaEntity who) {
      return who.level().getGameTime() == this.щитВзялВ;
   }

   private boolean можно() {
      return умеетНаСтенде > 0 || OpenSkills.бой();
   }

   public static int ступеньМеча(ItemStack чем) {
      if (!чем.isEmpty() && чем.getItem() instanceof SwordItem) {
         Item var2 = чем.getItem();
         if (var2 instanceof TieredItem) {
            TieredItem t = (TieredItem)var2;
            if (t.getTier() == Tiers.WOOD) {
               return 1;
            }

            if (t.getTier() == Tiers.STONE) {
               return 2;
            }

            if (t.getTier() != Tiers.IRON && t.getTier() != Tiers.GOLD) {
               return t.getTier() == Tiers.DIAMOND ? 4 : 5;
            }

            return 3;
         }
      }

      return 0;
   }

   public static int ступеньБрони(ItemStack чем) {
      if (!чем.isEmpty()) {
         Item var2 = чем.getItem();
         if (var2 instanceof ArmorItem) {
            ArmorItem броня = (ArmorItem)var2;
            Holder<ArmorMaterial> материал = броня.getMaterial();
            if (!материал.equals(ArmorMaterials.LEATHER) && !материал.equals(ArmorMaterials.CHAIN) && !материал.equals(ArmorMaterials.TURTLE)) {
               if (!материал.equals(ArmorMaterials.IRON) && !материал.equals(ArmorMaterials.GOLD)) {
                  return материал.equals(ArmorMaterials.DIAMOND) ? 3 : 4;
               }

               return 2;
            }

            return 1;
         }
      }

      return 0;
   }

   private static boolean умеетМеч(int ступень) {
      return ступень > 0 && (умеетНаСтенде >= ступень || OpenSkills.открыт("fight", "м" + ступень));
   }

   static boolean умеетМечом(ItemStack меч) {
      return умеетМеч(ступеньМеча(меч));
   }

   static boolean умеетРазмах(BoryaEntity who) {
      return (размахНаСтенде || OpenSkills.открыт("fight", "размах")) && !лучшийМеч(who).isEmpty();
   }

   static boolean умеетПрыжок(BoryaEntity who) {
      return прыжокНаСтенде || OpenSkills.открыт("fight", "прыжок");
   }

   private static boolean навыкЛука() {
      return лукНаСтенде || OpenSkills.открыт("fight", "лук");
   }

   static boolean умеетЛук(BoryaEntity who) {
      return навыкЛука() && !найти(who, Items.BOW, true).isEmpty() && !найти(who, Items.ARROW, false).isEmpty();
   }

   private static boolean навыкЩита() {
      return щитНаСтенде || OpenSkills.открыт("fight", "щит");
   }

   static boolean умеетЩит() {
      return навыкЩита();
   }

   static boolean навыкКрипера() {
      return криперНаСтенде || OpenSkills.открыт("fight", "крипер");
   }

   static boolean навыкСкелетов() {
      return скелетыНаСтенде || OpenSkills.открыт("fight", "скелеты");
   }

   static boolean умеетЩит(BoryaEntity who) {
      return навыкЩита() && (who.getOffhandItem().is(Items.SHIELD) || !найти(who, Items.SHIELD, false).isEmpty()) && who.щитМожно();
   }

   boolean достатьЩит(BoryaEntity who) {
      this.дракаВ = who.level().getGameTime();
      if (who.getOffhandItem().is(Items.SHIELD)) {
         return true;
      } else {
         ItemStack щит = найти(who, Items.SHIELD, false);
         Container мешок = who.bag();

         for(int i = 0; i < мешок.getContainerSize() && !щит.isEmpty(); ++i) {
            if (мешок.getItem(i) == щит) {
               мешок.setItem(i, who.getOffhandItem());
               who.setItemInHand(InteractionHand.OFF_HAND, щит);
               this.щитВзялВ = who.level().getGameTime();
               return true;
            }
         }

         return false;
      }
   }

   private static ItemStack найти(BoryaEntity who, Item что, boolean рука) {
      if (рука && who.getMainHandItem().is(что)) {
         return who.getMainHandItem();
      } else {
         for(int i = 0; i < who.bag().getContainerSize(); ++i) {
            if (who.bag().getItem(i).is(что)) {
               return who.bag().getItem(i);
            }
         }

         return ItemStack.EMPTY;
      }
   }

   static boolean естьСтрелы(BoryaEntity who) {
      return !найти(who, Items.ARROW, false).isEmpty();
   }

   static void минусСтрела(BoryaEntity who, ItemStack лук) {
      if (!бесконечный(лук)) {
         найти(who, Items.ARROW, false).shrink(1);
      }

   }

   static boolean бесконечный(ItemStack лук) {
      return Чары.уровень(лук, Enchantments.INFINITY) > 0;
   }

   static ItemStack лучшийЛук(BoryaEntity who) {
      ItemStack лучший = who.getMainHandItem().is(Items.BOW) ? who.getMainHandItem() : ItemStack.EMPTY;

      for(int i = 0; i < who.bag().getContainerSize(); ++i) {
         ItemStack s = who.bag().getItem(i);
         if (s.is(Items.BOW) && (лучший.isEmpty() || Чары.уровень(s, Enchantments.POWER) > Чары.уровень(лучший, Enchantments.POWER))) {
            лучший = s;
         }
      }

      return лучший;
   }

   void достатьЛук(BoryaEntity who) {
      this.дракаВ = who.level().getGameTime();
      ItemStack лук = лучшийЛук(who);
      if (!лук.isEmpty() && лук != who.getMainHandItem()) {
         Container мешок = who.bag();

         for(int i = 0; i < мешок.getContainerSize(); ++i) {
            if (мешок.getItem(i) == лук) {
               мешок.setItem(i, who.getMainHandItem());
               who.setItemInHand(InteractionHand.MAIN_HAND, лук);
               this.лукВзялВ = who.level().getGameTime();
               return;
            }
         }

      }
   }

   void убратьЛук(BoryaEntity who, Entity цель) {
      ItemStack вРуке = who.getMainHandItem();
      if (вРуке.is(Items.BOW)) {
         this.вернутьМеч(who, цель);
         if (who.getMainHandItem() == вРуке) {
            Container мешок = who.bag();

            for(int i = 0; i < мешок.getContainerSize(); ++i) {
               if (мешок.getItem(i).isEmpty()) {
                  мешок.setItem(i, вРуке);
                  who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                  return;
               }
            }

         }
      }
   }

   private static boolean умеетБроню(int ступень) {
      return ступень > 0 && (умеетНаСтенде >= ступень || OpenSkills.открыт("fight", "б" + ступень));
   }

   static boolean умеетЖелезнуюБроню() {
      return умеетБроню(2);
   }

   public void ужеПросил() {
      this.просилМеч = умеетМечДо();
      this.просилБроню = умеетБронюДо();
   }

   private static int умеетМечДо() {
      for(int с = 5; с >= 1; --с) {
         if (умеетМеч(с)) {
            return с;
         }
      }

      return 0;
   }

   private static int умеетБронюДо() {
      for(int с = 4; с >= 1; --с) {
         if (умеетБроню(с)) {
            return с;
         }
      }

      return 0;
   }

   static float уронБезЧар(ItemStack меч) {
      Item var2 = меч.getItem();
      float var10000;
      if (var2 instanceof TieredItem t) {
         var10000 = t.getTier().getAttackDamageBonus() + 4.0F;
      } else {
         var10000 = 2.0F;
      }

      return var10000;
   }

   public static float урон(ItemStack меч, Entity цель) {
      float урон = уронБезЧар(меч);
      int острота = Чары.уровень(меч, Enchantments.SHARPNESS);
      if (острота > 0) {
         урон += 0.5F * (float)острота + 0.5F;
      }

      if (цель != null && цель.getType().is(EntityTypeTags.SENSITIVE_TO_SMITE)) {
         урон += 2.5F * (float)Чары.уровень(меч, Enchantments.SMITE);
      }

      if (цель != null && цель.getType().is(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) {
         урон += 2.5F * (float)Чары.уровень(меч, Enchantments.BANE_OF_ARTHROPODS);
      }

      return урон;
   }

   public static float силаМеча(ItemStack меч) {
      return урон(меч, (Entity)null);
   }

   static double очкиМеча(ItemStack меч, Entity цель) {
      return ступеньМеча(меч) > 0 ? (double)3.0F * (double)(урон(меч, цель) - 3.0F) : (double)0.0F;
   }

   static ItemStack лучшийМеч(BoryaEntity who, Entity цель) {
      ItemStack вРуке = who.getMainHandItem();
      ItemStack лучший = умеетМеч(ступеньМеча(вРуке)) ? вРуке : ItemStack.EMPTY;
      float сила = лучший.isEmpty() ? 0.0F : урон(лучший, цель);

      for(int i = 0; i < who.bag().getContainerSize(); ++i) {
         ItemStack s = who.bag().getItem(i);
         if (умеетМеч(ступеньМеча(s))) {
            float с = урон(s, цель);
            if (лучший.isEmpty() || с > сила) {
               лучший = s;
               сила = с;
            }
         }
      }

      return лучший;
   }

   static ItemStack лучшийМеч(BoryaEntity who) {
      return лучшийМеч(who, (Entity)null);
   }

   static boolean незеритВесь(BoryaEntity who) {
      if (!естьМеч(who, 5)) {
         return false;
      } else {
         for(EquipmentSlot место : EquipmentSlot.values()) {
            if (место.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && ступеньБрони(who.getItemBySlot(место)) < 4) {
               return false;
            }
         }

         return true;
      }
   }

   private static boolean естьМеч(BoryaEntity who, int ступень) {
      if (!умеетМеч(ступень)) {
         return false;
      } else if (ступеньМеча(who.getMainHandItem()) == ступень) {
         return true;
      } else {
         for(int i = 0; i < who.bag().getContainerSize(); ++i) {
            if (ступеньМеча(who.bag().getItem(i)) == ступень) {
               return true;
            }
         }

         return false;
      }
   }

   static double очкиБрони(ItemStack часть) {
      Item var2 = часть.getItem();
      if (var2 instanceof ArmorItem броня) {
         return (double)броня.getDefense() / (double)2.0F + (double)броня.getToughness() / (double)2.0F + (double)0.5F * (double)Чары.уровень(часть, Enchantments.PROTECTION);
      } else {
         return (double)0.0F;
      }
   }

   static double бонус(BoryaEntity who, boolean стрелки, Entity цель) {
      double бонус = очкиМеча(who.снаряжение().мечДляДраки(who, цель), цель);
      if (умеетЛук(who)) {
         бонус += стрелки ? (double)1.0F : (double)3.0F;
      }

      if (умеетЩит(who)) {
         бонус += стрелки ? (double)8.0F : (double)6.0F;
      }

      for(EquipmentSlot место : EquipmentSlot.values()) {
         if (место.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
            бонус += очкиБрони(who.getItemBySlot(место));
         }
      }

      return бонус;
   }

   void достатьМеч(BoryaEntity who, Entity цель) {
      this.дракаВ = who.level().getGameTime();
      this.мечДраки = лучшийМеч(who, цель);
      this.вРуку(who, this.мечДраки);
   }

   void вернутьМеч(BoryaEntity who, Entity цель) {
      if (!есть(who, this.мечДраки)) {
         this.достатьМеч(who, цель);
      } else {
         this.дракаВ = who.level().getGameTime();
         this.вРуку(who, this.мечДраки);
      }
   }

   ItemStack мечДляДраки(BoryaEntity who, Entity цель) {
      return who.tasks().current() instanceof Fight && есть(who, this.мечДраки) ? this.мечДраки : лучшийМеч(who, цель);
   }

   private static boolean есть(BoryaEntity who, ItemStack вещь) {
      if (вещь.isEmpty()) {
         return false;
      } else if (who.getMainHandItem() == вещь) {
         return true;
      } else {
         for(int i = 0; i < who.bag().getContainerSize(); ++i) {
            if (who.bag().getItem(i) == вещь) {
               return true;
            }
         }

         return false;
      }
   }

   private void вРуку(BoryaEntity who, ItemStack вещь) {
      if (!вещь.isEmpty() && вещь != who.getMainHandItem()) {
         Container мешок = who.bag();

         for(int i = 0; i < мешок.getContainerSize(); ++i) {
            if (мешок.getItem(i) == вещь) {
               мешок.setItem(i, who.getMainHandItem());
               who.setItemInHand(InteractionHand.MAIN_HAND, вещь);
               return;
            }
         }

      }
   }

   void дерётся(BoryaEntity who) {
      this.дракаВ = who.level().getGameTime();
   }

   public boolean ждёт() {
      return this.ждётС >= 0L;
   }

   public boolean ждётБроню() {
      return this.ждётБроню;
   }

   public void покаТак(BoryaEntity who, Player ты) {
      this.ждётС = -1L;
      who.ответить(Lines.БОЙ_КУЛАКАМИ, ты, Set.of(this.ждётБроню ? "броня" : "меч"));
   }

   public Инструменты инструменты() {
      return this.инструменты;
   }

   public void тик(BoryaEntity who) {
      this.инструменты.тик(who);
      if (this.можно()) {
         long сейчас = who.level().getGameTime();
         ItemStack вРуке = who.getMainHandItem();
         if ((ступеньМеча(вРуке) > 0 || вРуке.is(Items.BOW)) && сейчас - this.дракаВ > 40L && !(who.tasks().current() instanceof Fight)) {
            this.мечДраки = ItemStack.EMPTY;
            Container мешок = who.bag();

            for(int i = 0; i < мешок.getContainerSize(); ++i) {
               if (мешок.getItem(i).isEmpty()) {
                  мешок.setItem(i, вРуке);
                  who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                  break;
               }
            }
         }

         ItemStack вЛевой = who.getOffhandItem();
         if (вЛевой.is(Items.SHIELD) && сейчас - this.дракаВ > 40L && !(who.tasks().current() instanceof Fight) && !(who.tasks().current() instanceof Вернуть) && !who.щитПоднят()) {
            Container мешок = who.bag();

            for(int i = 0; i < мешок.getContainerSize(); ++i) {
               if (мешок.getItem(i).isEmpty()) {
                  мешок.setItem(i, вЛевой);
                  who.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                  break;
               }
            }
         }

         BoryaEntity.Подобрал п = who.подобрал();
         if (п != null && п != this.виделПодарок) {
            this.виделПодарок = п;
            if (п.от() != null) {
               this.подарок(who, п.что(), п.от());
            }
         }

         this.просить(who, сейчас);
      }
   }

   Получено получено() {
      return this.получено;
   }

   void забытьПолученное() {
      this.получено = null;
   }

   public boolean показать(BoryaEntity who, ItemStack что, Player от, ResourceLocation вид, Set<String> метки) {
      if (!Получил.можно(who)) {
         return false;
      } else {
         this.получено = new Получено(что, от, вид, метки, who.level().getGameTime());
         return true;
      }
   }

   static ResourceLocation неУмею(ItemStack что) {
      return что.is(ItemTags.SHOVELS) ? Lines.ЛОПАТА_НЕ_УМЕЮ : (что.is(ItemTags.AXES) ? Lines.ДРОВА_НЕ_УМЕЮ : Lines.БОЙ_НЕ_УМЕЮ);
   }

   public void подарок(BoryaEntity who, ItemStack что, Player от) {
      if (!МешокБори.лопатаНеПоСилам(что)) {
         if (!что.is(Items.BOW) && !что.is(Items.ARROW) && !что.is(Items.SHIELD)) {
            int меч = ступеньМеча(что);
            int броня = ступеньБрони(что);
            if (меч == 0 && броня == 0) {
               if (this.ждётС >= 0L) {
                  this.ждётС = who.level().getGameTime();
                  if (Цветы.вид(что) == null && !МешокБори.блок(что) && Инструменты.род(что) == null) {
                     who.ответить(Lines.БОЙ_ДРУГОЕ, от, Set.of(this.ждётБроню ? "броня" : "меч"));
                  }
               }

            } else {
               Set<String> метки = new HashSet();
               метки.add(меч > 0 ? "меч" : "броня");
               метки.add(меч > 0 ? видМеча(что) : видБрони(что));
               if (умеетМеч(4)) {
                  метки.add("умеет алмазный");
               }

               boolean умеет = меч > 0 ? умеетМеч(меч) : умеетБроню(броня);
               if (!умеет) {
                  this.отдатьОбратно(who, что, от, метки);
                  от.displayClientMessage(Component.translatable(меч > 0 ? "mcfriend.gear.no_sword" : "mcfriend.gear.no_armor").withStyle(ChatFormatting.GRAY), false);
                  McFriendFabric.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", что.getItem());
               } else {
                  boolean просил = this.ждётС >= 0L && !this.ждётБроню;
                  this.ждётС = -1L;
                  if (броня > 0) {
                     надеть(who);
                  }

                  if (!просил || меч == 0 || !this.показать(who, что, от, Lines.БОЙ_ВЗЯЛ, метки)) {
                     who.ответить(Lines.БОЙ_ВЗЯЛ, от, метки);
                  }

                  McFriendFabric.LOGGER.info("Боря: снаряжение — ты дал {}", что.getItem());
               }
            }
         } else {
            this.подарокЛук(who, что, от);
         }
      }
   }

   private void подарокЛук(BoryaEntity who, ItemStack что, Player от) {
      boolean щит = что.is(Items.SHIELD);
      boolean стрелы = что.is(Items.ARROW);
      boolean умеет = щит ? навыкЩита() : навыкЛука();
      Set<String> метки = Set.of(щит ? "щит" : (стрелы ? "стрелы" : "лук"));
      if (!стрелы && !умеет) {
         this.отдатьОбратно(who, что, от, метки);
         от.displayClientMessage(Component.translatable(щит ? "mcfriend.gear.no_shield" : "mcfriend.gear.no_bow").withStyle(ChatFormatting.GRAY), false);
         McFriendFabric.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", что.getItem());
      } else {
         if (умеет && (!стрелы || !найти(who, Items.BOW, true).isEmpty())) {
            who.ответить(Lines.БОЙ_ВЗЯЛ, от, метки);
         }

         McFriendFabric.LOGGER.info("Боря: снаряжение — ты дал {}", что.getItem());
      }
   }

   private static String видМеча(ItemStack чем) {
      Item var2 = чем.getItem();
      if (var2 instanceof TieredItem t) {
         return t.getTier() == Tiers.WOOD ? "деревянный" : (t.getTier() == Tiers.STONE ? "каменный" : (t.getTier() == Tiers.IRON ? "железный" : (t.getTier() == Tiers.GOLD ? "золотой" : (t.getTier() == Tiers.DIAMOND ? "алмазный" : "незеритовый"))));
      } else {
         return "";
      }
   }

   private static String видБрони(ItemStack чем) {
      Item var2 = чем.getItem();
      if (var2 instanceof ArmorItem броня) {
         Holder<ArmorMaterial> материал = броня.getMaterial();
         return материал.equals(ArmorMaterials.LEATHER) ? "кожаная" : (материал.equals(ArmorMaterials.CHAIN) ? "кольчужная" : (материал.equals(ArmorMaterials.IRON) ? "железная" : (материал.equals(ArmorMaterials.GOLD) ? "золотая" : (материал.equals(ArmorMaterials.DIAMOND) ? "алмазная" : (материал.equals(ArmorMaterials.NETHERITE) ? "незеритовая" : "")))));
      } else {
         return "";
      }
   }

   Обратно обратно() {
      return this.обратно;
   }

   private void отдатьОбратно(BoryaEntity who, ItemStack что, Player от, Set<String> метки) {
      if (this.обратно != null) {
         this.вернутьСейчас(who);
      }

      if (Вернуть.можно(who)) {
         this.обратно = new Обратно(что.copy(), от, метки, who.level().getGameTime());
      } else {
         this.вернуть(who, что, от);
         who.ответить(неУмею(что), от, метки);
      }
   }

   boolean подержатьИВернуть(BoryaEntity who, ItemStack что, Player от) {
      if (!Вернуть.можно(who)) {
         return false;
      } else {
         if (this.обратно != null) {
            this.вернутьСейчас(who);
         }

         this.обратно = new Обратно(что.copy(), от, Set.of(), who.level().getGameTime());
         return true;
      }
   }

   void вернутьСейчас(BoryaEntity who) {
      if (this.обратно != null) {
         this.вернуть(who, this.обратно.что(), this.обратно.от());
         this.обратно = null;
      }

   }

   void вернутьПоСтарому(BoryaEntity who) {
      Обратно о = this.обратно;
      if (о != null) {
         this.вернутьСейчас(who);
         who.ответить(неУмею(о.что()), о.от(), о.метки());
      }

   }

   private void вернуть(BoryaEntity who, ItemStack что, Player от) {
      Container мешок = who.bag();

      for(int i = 0; i < мешок.getContainerSize(); ++i) {
         ItemStack s = мешок.getItem(i);
         if (ItemStack.isSameItem(s, что)) {
            мешок.setItem(i, ItemStack.EMPTY);
            Toss.подНоги(who, s, от.position());
            return;
         }
      }

      ItemStack вРуке = who.getMainHandItem();
      if (ItemStack.isSameItem(вРуке, что)) {
         who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
         Toss.подНоги(who, вРуке, от.position());
      }

   }

   public static void надеть(BoryaEntity who) {
      Container мешок = who.bag();

      for(int i = 0; i < мешок.getContainerSize(); ++i) {
         ItemStack s = мешок.getItem(i);
         int с = ступеньБрони(s);
         if (с != 0 && умеетБроню(с)) {
            Item var6 = s.getItem();
            if (var6 instanceof ArmorItem) {
               ArmorItem броня = (ArmorItem)var6;
               EquipmentSlot место = броня.getEquipmentSlot();
               ItemStack надето = who.getItemBySlot(место);
               if (очкиБрони(s) > очкиБрони(надето)) {
                  мешок.setItem(i, надето);
                  who.setItemSlot(место, s);
                  who.setDropChance(место, 2.0F);
               }
            }
         }
      }

   }

   private void просить(BoryaEntity who, long сейчас) {
      if (this.ждётС >= 0L) {
         if (сейчас - this.ждётС >= 600L) {
            this.ждётС = -1L;
            Player ты = who.level().getNearestPlayer(who, (double)-1.0F);
            if (!this.ждётБроню && ты != null && who.hasLineOfSight(ты)) {
               Remark.сказать(who, Lines.БОЙ_КУЛАКАМИ, (Object)null, Set.of("меч"));
            }
         }

      } else if (who.tickCount % 40 == 0 && (who.tasks().current() instanceof NothingToDo || who.tasks().current() instanceof Follow)) {
         Player ты = who.level().getNearestPlayer(who, (double)8.0F);
         if (ты instanceof ServerPlayer && !ты.isSpectator() && who.hasLineOfSight(ты)) {
            int меч = умеетМечДо();
            if (меч > this.просилМеч && лучшийМеч(who).isEmpty() && !ДеревянныеВещи.добыча()) {
               this.просилМеч = меч;
               this.ждётС = сейчас;
               this.ждётБроню = false;
               who.ответить(Lines.БОЙ_ДАЙ, ты, Set.of("меч"));
            } else {
               int броня = умеетБронюДо();
               if (броня >= 2 && броня > this.просилБроню && !естьБроня(who) && !ЖелезныеВещи.делает()) {
                  this.просилБроню = броня;
                  this.ждётС = сейчас;
                  this.ждётБроню = true;
                  who.ответить(Lines.БОЙ_ДАЙ, ты, Set.of("броня"));
               }

            }
         }
      }
   }

   private static boolean естьБроня(BoryaEntity who) {
      for(EquipmentSlot место : EquipmentSlot.values()) {
         if (место.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && !who.getItemBySlot(место).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public void сохранить(CompoundTag тег) {
      тег.putInt("ПросилМеч", this.просилМеч);
      тег.putInt("ПросилБроню", this.просилБроню);
      this.инструменты.сохранить(тег);
   }

   public void прочитать(CompoundTag тег) {
      this.просилМеч = тег.getInt("ПросилМеч");
      this.просилБроню = тег.getInt("ПросилБроню");
      this.инструменты.прочитать(тег);
   }

   static record Получено(ItemStack что, Player от, ResourceLocation вид, Set<String> метки, long когда) {
   }

   static record Обратно(ItemStack что, Player от, Set<String> метки, long когда) {
   }
}
