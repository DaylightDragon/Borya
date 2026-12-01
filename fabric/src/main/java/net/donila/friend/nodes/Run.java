package net.donila.friend.nodes;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;


import net.donila.friend.entity.BoryaEntity;
public final class Run {
   BoryaEntity who;
   ServerLevel level;
   BlockPos chest;
   Player player;
   Entity lookAt;
   ItemStack gift;
   Player giver;

   public Run() {
      this.gift = ItemStack.EMPTY;
   }

   void bind(BoryaEntity who) {
      this.who = who;
      Level var3 = who.level();
      ServerLevel var10001;
      if (var3 instanceof ServerLevel server) {
         var10001 = server;
      } else {
         var10001 = null;
      }

      this.level = var10001;
   }

   void forget() {
      this.chest = null;
      this.player = null;
      this.lookAt = null;
      this.gift = ItemStack.EMPTY;
      this.giver = null;
   }

   public BoryaEntity who() {
      return this.who;
   }

   public ServerLevel level() {
      return this.level;
   }

   public BlockPos chest() {
      return this.chest;
   }

   public Player player() {
      return this.player;
   }

   public ItemStack gift() {
      return this.gift;
   }

   public Player giver() {
      return this.giver;
   }

   public void gift(ItemStack what) {
      this.gift(what, (Player)null);
   }

   public void gift(ItemStack what, Player from) {
      this.gift = what == null ? ItemStack.EMPTY : what;
      this.giver = from;
   }
}
