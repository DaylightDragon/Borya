package net.donila.friend.wood;

import net.minecraft.world.level.Level;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.saveddata.SavedData;


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
public final class Chops {
   static final int ПОМНИТ = 5;
   public static final long ПЕРЕРЫВ = 600L;
   private static volatile Помнит сейчас = new Помнит();

   private Chops() {
   }

   public static void register() {
      ServerWorldEvents.LOAD.register((ServerWorldEvents.Load)(сервер, мир) -> {
         if (мир.dimension() == Level.OVERWORLD) {
            сейчас = Помнит.of(мир);
         }

      });
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerLifecycleEvents.ServerStopped)(сервер) -> сейчас = new Помнит());
      PlayerBlockBreakEvents.AFTER.register((PlayerBlockBreakEvents.After)(мир, игрок, где, что, блок) -> {
         if (игрок instanceof ServerPlayer кто) {
            if (мир instanceof ServerLevel сервер) {
               if (Trees.бревно(что)) {
                  if (!листваРядом(сервер, где)) {
                     return;
                  }

                  Помнит.of(сервер).рубка(кто.getUUID(), new Рубка(сервер.getGameTime(), где.immutable(), что.getBlock(), Axes.ступень(кто.getMainHandItem())));
                  return;
               }
            }
         }

      });
   }

   static boolean листваРядом(ServerLevel мир, BlockPos где) {
      for(BlockPos p : BlockPos.betweenClosed(где.offset(-2, -1, -2), где.offset(2, 3, 2))) {
         if (Trees.живаяЛиства(мир.getBlockState(p))) {
            return true;
         }
      }

      return false;
   }

   public static Set<Block> породы(ServerLevel мир, UUID кто) {
      Set<Block> породы = new LinkedHashSet(Помнит.of(мир).породы(кто));
      if (кто != null) {
         Player var4 = мир.getPlayerByUUID(кто);
         if (var4 instanceof ServerPlayer) {
            ServerPlayer игрок = (ServerPlayer)var4;

            for(ItemStack s : игрок.getInventory().items) {
               if (s.is(ItemTags.LOGS)) {
                  Item var7 = s.getItem();
                  if (var7 instanceof BlockItem) {
                     BlockItem б = (BlockItem)var7;
                     породы.add(б.getBlock());
                  }
               }
            }
         }
      }

      return породы;
   }

   public static long серия(UUID кто) {
      return сейчас.серия(кто);
   }

   public static void забыть(UUID кто) {
      сейчас.забыть(кто);
   }

   public static void рубил(ServerPlayer кто, BlockPos где, Block порода, int топор) {
      Помнит.of(кто.serverLevel()).рубка(кто.getUUID(), new Рубка(кто.serverLevel().getGameTime(), где.immutable(), порода, топор));
   }

   public static Рубка последняя(UUID кто) {
      return сейчас.последняя(кто);
   }

   public static record Рубка(long когда, BlockPos где, Block порода, int топор) {
   }

   public static final class Помнит extends SavedData {
      static final SavedData.Factory<Помнит> FACTORY = new SavedData.Factory(Помнит::new, Помнит::load, (DataFixTypes)null);
      static final String ИМЯ = "mcfriend_chops";
      private final Map<UUID, Deque<ResourceLocation>> породы = new HashMap();
      private final Map<UUID, Deque<Рубка>> рубки = new HashMap();
      private final Map<UUID, Long> серии = new HashMap();
      static final String РУБКИ = "рубки";
      static final String СЕРИИ = "серии";

      public static Помнит of(ServerLevel мир) {
         return (Помнит)мир.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "mcfriend_chops");
      }

      void рубка(UUID кто, Рубка р) {
         Deque<Рубка> мои = (Deque)this.рубки.computeIfAbsent(кто, (к) -> new ArrayDeque());
         if (мои.isEmpty() || р.когда() - ((Рубка)мои.peekFirst()).когда() > 600L) {
            this.серии.put(кто, р.когда());
         }

         мои.addFirst(р);

         while(мои.size() > 40) {
            мои.removeLast();
         }

         this.срубил(кто, р.порода());
         this.setDirty();
      }

      Рубка последняя(UUID кто) {
         Deque<Рубка> мои = (Deque)this.рубки.get(кто);
         return мои != null && !мои.isEmpty() ? (Рубка)мои.peekFirst() : null;
      }

      long серия(UUID кто) {
         return (Long)this.серии.getOrDefault(кто, -1L);
      }

      void забыть(UUID кто) {
         boolean было = this.рубки.remove(кто) != null;
         было |= this.серии.remove(кто) != null;
         if (было) {
            this.setDirty();
         }

      }

      void срубил(UUID кто, Block порода) {
         ResourceLocation имя = BuiltInRegistries.BLOCK.getKey(порода);
         Deque<ResourceLocation> мои = (Deque)this.породы.computeIfAbsent(кто, (к) -> new ArrayDeque());
         if (!имя.equals(мои.peekFirst())) {
            мои.remove(имя);
            мои.addFirst(имя);

            while(мои.size() > 5) {
               мои.removeLast();
            }

            this.setDirty();
         }
      }

      public List<Block> породы(UUID кто) {
         List<Block> всё = new ArrayList();

         for(ResourceLocation имя : (Deque)this.породы.getOrDefault(кто, new ArrayDeque())) {
            Optional var10000 = BuiltInRegistries.BLOCK.getOptional(имя);
            Objects.requireNonNull(всё);
            var10000.ifPresent(всё::add);
         }

         return всё;
      }

      public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
         for(Map.Entry<UUID, Deque<ResourceLocation>> е : this.породы.entrySet()) {
            ListTag список = new ListTag();

            for(ResourceLocation имя : (Deque)е.getValue()) {
               список.add(StringTag.valueOf(имя.toString()));
            }

            tag.put(((UUID)е.getKey()).toString(), список);
         }

         CompoundTag рубки = new CompoundTag();

         for(Map.Entry<UUID, Deque<Рубка>> е : this.рубки.entrySet()) {
            ListTag список = new ListTag();

            for(Рубка р : (Deque)е.getValue()) {
               CompoundTag одна = new CompoundTag();
               одна.putLong("когда", р.когда());
               одна.putLong("где", р.где().asLong());
               одна.putString("порода", BuiltInRegistries.BLOCK.getKey(р.порода()).toString());
               одна.putInt("топор", р.топор());
               список.add(одна);
            }

            рубки.put(((UUID)е.getKey()).toString(), список);
         }

         tag.put("рубки", рубки);
         CompoundTag серии = new CompoundTag();
         this.серии.forEach((кто, с) -> серии.putLong(кто.toString(), с));
         tag.put("серии", серии);
         return tag;
      }

      public static Помнит load(CompoundTag tag, HolderLookup.Provider registries) {
         Помнит п = new Помнит();
         CompoundTag рубки = tag.getCompound("рубки");

         for(String кто : рубки.getAllKeys()) {
            try {
               Deque<Рубка> мои = new ArrayDeque();

               for(Tag т : рубки.getList(кто, 10)) {
                  CompoundTag одна = (CompoundTag)т;
                  ResourceLocation имя = ResourceLocation.tryParse(одна.getString("порода"));
                  Block порода = имя == null ? null : (Block)BuiltInRegistries.BLOCK.getOptional(имя).orElse((Object)null);
                  if (порода != null) {
                     мои.addLast(new Рубка(одна.getLong("когда"), BlockPos.of(одна.getLong("где")), порода, одна.getInt("топор")));
                  }
               }

               п.рубки.put(UUID.fromString(кто), мои);
            } catch (IllegalArgumentException var14) {
            }
         }

         CompoundTag серии = tag.getCompound("серии");

         for(String кто : серии.getAllKeys()) {
            try {
               п.серии.put(UUID.fromString(кто), серии.getLong(кто));
            } catch (IllegalArgumentException var12) {
            }
         }

         for(String кто : tag.getAllKeys()) {
            try {
               Deque<ResourceLocation> мои = new ArrayDeque();

               for(Tag т : tag.getList(кто, 8)) {
                  ResourceLocation имя = ResourceLocation.tryParse(т.getAsString());
                  if (имя != null) {
                     мои.addLast(имя);
                  }
               }

               п.породы.put(UUID.fromString(кто), мои);
            } catch (IllegalArgumentException var13) {
            }
         }

         return п;
      }
   }
}
