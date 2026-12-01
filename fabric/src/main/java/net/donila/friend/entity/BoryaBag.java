package net.donila.friend.entity;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;


import com.mojang.datafixers.util.Pair;
import net.donila.friend.McFriendFabric;
import net.donila.friend.okno.ОкноБори;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
public final class BoryaBag extends AbstractContainerMenu {
   public static final MenuType<BoryaBag> ТИП;
   static final int МЕШОК = 27;
   public static final int РУКА = 27;
   public static final int БРОНЯ = 28;
   public static final int ЯЧЕЙКИ = 32;
   public static final int БОРИНЫХ;
   public static final int РУКА_X = -30;
   public static final int РУКА_Y = 18;
   public static final int БРОНЯ_Y = 48;
   public static final int РЯДОВ = 5;
   private final Container мешок;
   private final BoryaEntity чей;
   private static final ResourceLocation[] СИЛУЭТ_БРОНИ;

   public static void register() {
      AttackEntityCallback.EVENT.register((AttackEntityCallback)(игрок, мир, рука, кто, попал) -> {
         if (кто instanceof BoryaEntity боря) {
            if (можно(игрок)) {
               if (!мир.isClientSide) {
                  открыть(игрок, боря);
               }

               return InteractionResult.SUCCESS;
            }
         }

         return InteractionResult.PASS;
      });
   }

   public static boolean можно(Player игрок) {
      return игрок.isShiftKeyDown() && игрок.getAbilities().instabuild && !игрок.isSpectator();
   }

   public static void открыть(Player игрок, BoryaEntity боря) {
      игрок.openMenu(new SimpleMenuProvider((id, твой, кто) -> new BoryaBag(id, твой, боря), Component.literal("Мешок Бори")));
   }

   public BoryaBag(int id, Inventory твой) {
      this(id, твой, new МешокБори(), new SimpleContainer(1), new ОкноБори.Броня((BoryaEntity)null), (BoryaEntity)null);
   }

   public BoryaBag(int id, Inventory твой, BoryaEntity боря) {
      this(id, твой, боря.bag(), new Рука(боря), new ОкноБори.Броня(боря), боря);
   }

   private BoryaBag(int id, Inventory твой, Container мешок, Container рука, Container броня, BoryaEntity боря) {
      super(ТИП, id);
      this.мешок = мешок;
      this.чей = боря;
      мешок.startOpen(твой.player);

      for(int ряд = 0; ряд < 3; ++ряд) {
         for(int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(мешок, i + ряд * 9, 8 + i * 18, 18 + ряд * 18));
         }
      }

      this.addSlot(new Slot(рука, 0, -30, 18));

      for(int i = 0; i < 4; ++i) {
         this.addSlot(new Своё(броня, i, -30, 48 + i * 18, СИЛУЭТ_БРОНИ[i]));
      }

      for(int i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
         this.addSlot(new Своё(мешок, МешокБори.В_ОКНЕ[i], 8 + i * 18, 72, МешокБори.контур(МешокБори.В_ОКНЕ[i])));
      }

      this.addSlot(new Своё(мешок, 35, 8, 90, МешокБори.контур(35)));
      this.addSlot(new Своё(мешок, 36, 26, 90, МешокБори.контур(36)));

      for(int i = 0; i < МешокБори.ЗАПАСНЫЕ.length; ++i) {
         this.addSlot(new Своё(мешок, МешокБори.ЗАПАСНЫЕ[i], 8 + (2 + i) * 18, 90, МешокБори.контур(МешокБори.ЗАПАСНЫЕ[i])));
      }

      int вниз = 18;

      for(int ряд = 0; ряд < 3; ++ряд) {
         for(int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(твой, i + ряд * 9 + 9, 8 + i * 18, 103 + вниз + ряд * 18));
         }
      }

      for(int i = 0; i < 9; ++i) {
         this.addSlot(new Slot(твой, i, 8 + i * 18, 161 + вниз));
      }

   }

   public ItemStack quickMoveStack(Player player, int index) {
      Slot slot = (Slot)this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack s = slot.getItem();
         ItemStack было = s.copy();
         if (index < БОРИНЫХ) {
            if (!this.moveItemStackTo(s, БОРИНЫХ, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(s, 0, 27, false)) {
            return ItemStack.EMPTY;
         }

         if (s.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         return было;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public boolean stillValid(Player player) {
      return this.чей == null || this.чей.isAlive() && player.distanceToSqr(this.чей) <= (double)64.0F && player.getAbilities().instabuild;
   }

   public void removed(Player player) {
      super.removed(player);
      this.мешок.stopOpen(player);
   }

   static {
      ТИП = (MenuType)Registry.register(BuiltInRegistries.MENU, McFriendFabric.id("borya_bag"), new MenuType(BoryaBag::new, FeatureFlags.VANILLA_SET));
      БОРИНЫХ = 42 + МешокБори.ЗАПАСНЫЕ.length;
      СИЛУЭТ_БРОНИ = new ResourceLocation[]{InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS};
   }

   private static final class Своё extends Slot {
      private final ResourceLocation контур;

      Своё(Container ящик, int место, int x, int y, ResourceLocation контур) {
         super(ящик, место, x, y);
         this.контур = контур;
      }

      public boolean mayPlace(ItemStack s) {
         return this.container.canPlaceItem(this.getContainerSlot(), s);
      }

      public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
         return this.контур == null ? null : Pair.of(InventoryMenu.BLOCK_ATLAS, this.контур);
      }
   }

   private static final class Рука implements Container {
      private final BoryaEntity боря;

      Рука(BoryaEntity боря) {
         this.боря = боря;
      }

      public int getContainerSize() {
         return 1;
      }

      public boolean isEmpty() {
         return this.боря.getMainHandItem().isEmpty();
      }

      public ItemStack getItem(int i) {
         return this.боря.getMainHandItem();
      }

      public ItemStack removeItem(int i, int сколько) {
         ItemStack вРуке = this.боря.getMainHandItem();
         if (!вРуке.isEmpty() && сколько > 0) {
            ItemStack взял = вРуке.split(сколько);
            if (вРуке.isEmpty()) {
               this.боря.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }

            return взял;
         } else {
            return ItemStack.EMPTY;
         }
      }

      public ItemStack removeItemNoUpdate(int i) {
         ItemStack вРуке = this.боря.getMainHandItem();
         this.боря.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
         return вРуке;
      }

      public void setItem(int i, ItemStack s) {
         this.боря.setItemInHand(InteractionHand.MAIN_HAND, s);
         this.боря.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
      }

      public void setChanged() {
      }

      public boolean stillValid(Player player) {
         return true;
      }

      public void clearContent() {
         this.боря.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      }
   }
}
