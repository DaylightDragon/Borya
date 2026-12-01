package net.donila.friend.debug;

import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.item.Items;


import java.util.List;
import net.donila.friend.McFriendFabric;
final class ПроверкаЛёжа {
   static final int X = -48;
   static final int Z = -240;
   static final List<Проверка.Пункт> ПУНКТЫ = List.of(new Проверка.Пункт("Без сознания: лежит, как упал", "Боря без сознания у тебя под ногами, в 10 блоках за ним стоит кадавр: это он его уложил. У тебя в руке 3 алмаза и доски. Брось Боре алмаз и пару досок, ударь его пару раз, походи вокруг. Потом напиши /боря очнись.", "Пока лежит, тело и голова не поворачиваются ни к кадавру, ни на брошенное, ни на тебя. Руки и ноги не покачиваются. Алмаз и доски лежат рядом, он их не подбирает. Очнулся: кадавр пропадает, Боря встаёт, оглядывается как обычно и подбирает алмаз.", ПроверкаЛёжа::лёжа));

   private ПроверкаЛёжа() {
   }

   private static int земля(ServerLevel мир, int x, int z) {
      мир.getChunk(x >> 4, z >> 4);
      return мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
   }

   private static Проверка.Сцена лёжа(Проверка.Сцена с) {
      ServerLevel мир = с.мир;
      int y = земля(мир, -45, -240);
      с.наМесте(new BlockPos(-45, y, -240), 90.0F);

      for(Animal зверь : мир.getEntitiesOfClass(Animal.class, new AABB((double)-72.0F, (double)(y - 16), (double)-264.0F, (double)-24.0F, (double)(y + 16), (double)-216.0F))) {
         зверь.discard();
      }

      с.ты.getInventory().setItem(с.ты.getInventory().selected, new ItemStack(Items.DIAMOND, 3));
      с.ты.getInventory().add(new ItemStack(Items.OAK_PLANKS, 16));
      Husk[] кадавры = new Husk[]{null};
      return с.потом((б) -> б.teleportTo((double)-47.5F, (double)земля(мир, -48, -240), (double)-239.5F)).когда((б) -> кадавры[0] != null && !б.погиб(), (б) -> {
         кадавры[0].discard();
         McFriendFabric.LOGGER.info("ПРОВЕРКА | лёжа: очнулся — кадавр прочь");
      }).через(20, (б) -> {
         Husk кадавр = (Husk)EntityType.HUSK.create(мир);
         if (кадавр != null) {
            кадавры[0] = кадавр;
            кадавр.moveTo((double)-57.5F, (double)земля(мир, -58, -240), (double)-239.5F, 270.0F, 0.0F);
            кадавр.setNoAi(true);
            кадавр.setSilent(true);
            мир.addFreshEntity(кадавр);
            б.setHealth(1.0F);
            б.hurt(б.damageSources().mobAttack(кадавр), 100.0F);
            McFriendFabric.LOGGER.info("ПРОВЕРКА | лёжа: кадавр уложил Борю, без сознания {}", б.погиб());
         }
      });
   }
}
