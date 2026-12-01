package net.donila.friend.client.skills;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;


import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriendFabric;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
@Environment(EnvType.CLIENT)
final class Branches {
   static final Set<String> ЗАБАГОВАНЫ = Set.of("шахта", "добыча");
   static final String ЗАБАГОВАНО = "Пока очень забаговано";
   static final int ЗАБАГОВАНО_ЦВЕТ = 16733525;
   private static final String[] МАТЕРИАЛ = new String[]{"Деревянные", "Каменные и золотые", "Железные", "Алмазные", "Незеритовые"};
   private static final String[] ЧЕМ = new String[]{"деревянными", "каменными и золотыми", "железными", "алмазными", "незеритовыми"};
   private static final Item[][] ИНСТРУМЕНТЫ;
   static final Ветка БОРЯ;

   private Branches() {
   }

   static {
      ИНСТРУМЕНТЫ = new Item[][]{{Items.WOODEN_AXE, Items.WOODEN_SHOVEL, Items.WOODEN_HOE}, {Items.STONE_AXE, Items.STONE_SHOVEL, Items.STONE_HOE}, {Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE}, {Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_HOE}, {Items.NETHERITE_AXE, Items.NETHERITE_SHOVEL, Items.NETHERITE_HOE}};
      List<Узел> узлы = new ArrayList();

      for(int i = 0; i < 5; ++i) {
         Item[] и = ИНСТРУМЕНТЫ[i];
         String var10003 = "и" + (i + 1);
         int var10005 = i + 1;
         Вид var10006 = Вид.МОЖНО;
         ItemStack var10007 = new ItemStack(и[0]);
         List var10012 = List.of(new Веер(new ItemStack(и[1]), -38.0F), new Веер(new ItemStack(и[2]), 38.0F));
         Знак var10014 = Знак.НИЧЕГО;
         String var10015 = МАТЕРИАЛ[i] + " инструменты";
         String var10016 = ЧЕМ[i];
         узлы.add(new Узел(var10003, 0, var10005, var10006, var10007, -1.0F, -2.0F, -11.0F, 13.0F, var10012, true, var10014, var10015, "Работает " + var10016 + " инструментами."));
      }

      узлы.add(new Узел("бой", 1, 1, Вид.МОЖНО, new ItemStack(Items.IRON_SWORD), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Знак.НИЧЕГО, "Бой", "Учится драться. Открывает ветку боя."));
      узлы.add(new Узел("шахта", 1, 2, Вид.МОЖНО, new ItemStack(Items.LANTERN), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Знак.НИЧЕГО, "Шахта", "Ходит с тобой в шахту."));
      узлы.add(new Узел("добыча", 1, 4, Вид.МОЖНО, new ItemStack(Items.CRAFTING_TABLE), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Знак.НИЧЕГО, "Добыча", "Сам делает себе вещи."));
      int[][] пустые = new int[][]{{1, 5}, {2, 1}, {2, 3}, {2, 5}, {3, 2}, {3, 3}, {3, 5}};

      for(int[] п : пустые) {
         узлы.add(new Узел("?" + п[0] + п[1], п[0], п[1], Вид.ПУСТО, ItemStack.EMPTY, 0.0F, 0.0F, 0.0F, 0.0F, List.of(), true, Знак.НИЧЕГО, "", ""));
      }

      БОРЯ = new Ветка("borya", "Боря", McFriendFabric.id("textures/gui/skills/branch_borya.png"), List.copyOf(узлы), List.of("Инструменты", "Ловкость", "Выносливость", "Мешок"), Set.of());
   }

   @Environment(EnvType.CLIENT)
   static enum Вид {
      ЕСТЬ,
      МОЖНО,
      ПУСТО;

      // $FF: synthetic method
      private static Вид[] $values() {
         return new Вид[]{ЕСТЬ, МОЖНО, ПУСТО};
      }
   }

   @Environment(EnvType.CLIENT)
   static enum Знак {
      НИЧЕГО,
      КРИТ,
      ВЗМАХ;

      // $FF: synthetic method
      private static Знак[] $values() {
         return new Знак[]{НИЧЕГО, КРИТ, ВЗМАХ};
      }
   }

   @Environment(EnvType.CLIENT)
   static record Веер(ItemStack что, float угол) {
   }

   @Environment(EnvType.CLIENT)
   static record Узел(String id, int ряд, int ст, Вид вид, ItemStack значок, float sx, float sy, float рукX, float рукY, List<Веер> веер, boolean место, Знак знак, String имя, String что) {
   }

   @Environment(EnvType.CLIENT)
   static record Ветка(String id, String название, ResourceLocation окно, List<Узел> узлы, List<String> ряды, Set<Integer> безСвязей) {
   }
}
