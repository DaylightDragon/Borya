package net.donila.friend.fabric.client.skills;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;

@Environment(EnvType.CLIENT)
final class Branches {
   static final Set<String> ЗАБАГОВАНЫ = Set.of("шахта", "добыча");
   static final String ЗАБАГОВАНО = "Пока очень забаговано";
   static final int ЗАБАГОВАНО_ЦВЕТ = 16733525;
   private static final String[] МАТЕРИАЛ = new String[]{"Деревянные", "Каменные и золотые", "Железные", "Алмазные", "Незеритовые"};
   private static final String[] ЧЕМ = new String[]{"деревянными", "каменными и золотыми", "железными", "алмазными", "незеритовыми"};
   private static final class_1792[][] ИНСТРУМЕНТЫ;
   static final Ветка БОРЯ;

   private Branches() {
   }

   static {
      ИНСТРУМЕНТЫ = new class_1792[][]{{class_1802.field_8406, class_1802.field_8876, class_1802.field_8167}, {class_1802.field_8062, class_1802.field_8776, class_1802.field_8431}, {class_1802.field_8475, class_1802.field_8699, class_1802.field_8609}, {class_1802.field_8556, class_1802.field_8250, class_1802.field_8527}, {class_1802.field_22025, class_1802.field_22023, class_1802.field_22026}};
      List<Узел> узлы = new ArrayList();

      for(int i = 0; i < 5; ++i) {
         class_1792[] и = ИНСТРУМЕНТЫ[i];
         String var10003 = "и" + (i + 1);
         int var10005 = i + 1;
         Вид var10006 = Вид.МОЖНО;
         class_1799 var10007 = new class_1799(и[0]);
         List var10012 = List.of(new Веер(new class_1799(и[1]), -38.0F), new Веер(new class_1799(и[2]), 38.0F));
         Знак var10014 = Знак.НИЧЕГО;
         String var10015 = МАТЕРИАЛ[i] + " инструменты";
         String var10016 = ЧЕМ[i];
         узлы.add(new Узел(var10003, 0, var10005, var10006, var10007, -1.0F, -2.0F, -11.0F, 13.0F, var10012, true, var10014, var10015, "Работает " + var10016 + " инструментами."));
      }

      узлы.add(new Узел("бой", 1, 1, Вид.МОЖНО, new class_1799(class_1802.field_8371), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Знак.НИЧЕГО, "Бой", "Учится драться. Открывает ветку боя."));
      узлы.add(new Узел("шахта", 1, 2, Вид.МОЖНО, new class_1799(class_1802.field_16539), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Знак.НИЧЕГО, "Шахта", "Ходит с тобой в шахту."));
      узлы.add(new Узел("добыча", 1, 4, Вид.МОЖНО, new class_1799(class_1802.field_8465), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Знак.НИЧЕГО, "Добыча", "Сам делает себе вещи."));
      int[][] пустые = new int[][]{{1, 5}, {2, 1}, {2, 3}, {2, 5}, {3, 2}, {3, 3}, {3, 5}};

      for(int[] п : пустые) {
         узлы.add(new Узел("?" + п[0] + п[1], п[0], п[1], Вид.ПУСТО, class_1799.field_8037, 0.0F, 0.0F, 0.0F, 0.0F, List.of(), true, Знак.НИЧЕГО, "", ""));
      }

      БОРЯ = new Ветка("borya", "Боря", McFriend.id("textures/gui/skills/branch_borya.png"), List.copyOf(узлы), List.of("Инструменты", "Ловкость", "Выносливость", "Мешок"), Set.of());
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
   static record Веер(class_1799 что, float угол) {
   }

   @Environment(EnvType.CLIENT)
   static record Узел(String id, int ряд, int ст, Вид вид, class_1799 значок, float sx, float sy, float рукX, float рукY, List<Веер> веер, boolean место, Знак знак, String имя, String что) {
   }

   @Environment(EnvType.CLIENT)
   static record Ветка(String id, String название, class_2960 окно, List<Узел> узлы, List<String> ряды, Set<Integer> безСвязей) {
   }
}
