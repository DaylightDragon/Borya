package net.donila.friend.okno;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.core.Registry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;


import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
public final class ОкноБори extends AbstractContainerMenu {
   public static final MenuType<ОкноБори> ТИП;
   public static final int БОРИНЫХ = 12;
   public static final int ПЕРВАЯ_БРОНЯ = 8;
   public static final EquipmentSlot[] БРОНЯ;
   private final BoryaEntity чей;
   public final МирВокругБори.Послано мир;

   public ОкноБори(int id, Inventory твой) {
      this(id, new МешокБори(), new Броня((BoryaEntity)null), (BoryaEntity)null);
   }

   public ОкноБори(int id, Inventory твой, BoryaEntity боря) {
      this(id, боря.bag(), new Броня(боря), боря);
   }

   private ОкноБори(int id, Container мешок, Container броня, BoryaEntity боря) {
      super(ТИП, id);
      this.мир = new МирВокругБори.Послано();
      this.чей = боря;

      for(int i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
         this.addSlot(new Смотреть(мешок, МешокБори.В_ОКНЕ[i]));
      }

      for(int i = 0; i < БРОНЯ.length; ++i) {
         this.addSlot(new Смотреть(броня, i));
      }

   }

   public BoryaEntity чей() {
      return this.чей;
   }

   public ItemStack quickMoveStack(Player player, int index) {
      return ItemStack.EMPTY;
   }

   public void clicked(int slot, int button, ClickType type, Player player) {
   }

   public boolean stillValid(Player player) {
      return this.чей == null || this.чей.isAlive() && !this.чей.isRemoved();
   }

   static {
      ТИП = (MenuType)Registry.register(BuiltInRegistries.MENU, McFriendFabric.id("borya_window"), new MenuType(ОкноБори::new, FeatureFlags.VANILLA_SET));
      БРОНЯ = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   }

   private static final class Смотреть extends Slot {
      Смотреть(Container ящик, int место) {
         super(ящик, место, 0, 0);
      }

      public boolean mayPlace(ItemStack s) {
         return false;
      }

      public boolean mayPickup(Player player) {
         return false;
      }
   }

   public static final class Броня implements Container {
      private final BoryaEntity боря;
      private final NonNullList<ItemStack> у_клиента;

      public Броня(BoryaEntity боря) {
         this.у_клиента = NonNullList.withSize(4, ItemStack.EMPTY);
         this.боря = боря;
      }

      public int getContainerSize() {
         return 4;
      }

      public boolean isEmpty() {
         for(int i = 0; i < 4; ++i) {
            if (!this.getItem(i).isEmpty()) {
               return false;
            }
         }

         return true;
      }

      public ItemStack getItem(int i) {
         return this.боря == null ? (ItemStack)this.у_клиента.get(i) : this.боря.getItemBySlot(ОкноБори.БРОНЯ[i]);
      }

      public ItemStack removeItem(int i, int сколько) {
         ItemStack там = this.getItem(i);
         if (!там.isEmpty() && сколько > 0) {
            ItemStack взял = там.split(сколько);
            if (там.isEmpty()) {
               this.setItem(i, ItemStack.EMPTY);
            }

            return взял;
         } else {
            return ItemStack.EMPTY;
         }
      }

      public ItemStack removeItemNoUpdate(int i) {
         ItemStack там = this.getItem(i);
         this.setItem(i, ItemStack.EMPTY);
         return там;
      }

      public void setItem(int i, ItemStack s) {
         if (this.боря == null) {
            this.у_клиента.set(i, s);
         } else {
            this.боря.setItemSlot(ОкноБори.БРОНЯ[i], s);
         }

      }

      public boolean canPlaceItem(int i, ItemStack s) {
         Equipable в = Equipable.get(s);
         return в != null && в.getEquipmentSlot() == ОкноБори.БРОНЯ[i];
      }

      public int getMaxStackSize() {
         return 1;
      }

      public void setChanged() {
      }

      public boolean stillValid(Player player) {
         return true;
      }

      public void clearContent() {
         for(int i = 0; i < 4; ++i) {
            this.setItem(i, ItemStack.EMPTY);
         }

      }
   }
}
