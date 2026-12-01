package net.donila.friend.task;

import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.Direction;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Route;
import net.donila.friend.move.Terrain;
import net.donila.friend.move.Thinker;
public final class BedShelter {
   static final int ДАЛЬ = 50;
   static final int ЗА_ТИК = 400;
   static final int ВНИЗ = 12;
   static final int ПО_ВЫСОТЕ = 24;
   static final int ПУТЕЙ = 8;
   static final int РЯДОМ_С_НЕУДАЧЕЙ = 3;
   private Шаг шаг;
   private BlockPos откуда;
   private HomeMemory.Дом дом;
   private int кольцо;
   private int вКольце;
   private final List<Место> кандидаты;
   private final List<BlockPos> неудачи;
   private Thinker дорога;
   private Место пробуем;
   private Место нашёл;
   private int путей;
   private int столбов;
   private String итог;

   public BedShelter() {
      this.шаг = Шаг.НЕ_ИЩЕТ;
      this.кандидаты = new ArrayList();
      this.неудачи = new ArrayList();
      this.итог = "";
   }

   Место место() {
      return this.шаг == Шаг.НАШЁЛ ? this.нашёл : null;
   }

   boolean нет() {
      return this.шаг == Шаг.НЕТ;
   }

   String итог() {
      return this.итог;
   }

   void искать(BoryaEntity who, BlockPos откуда, Set<BlockPos> кроме) {
      this.бросить();
      this.откуда = откуда.immutable();
      this.дом = who.дом().дом();
      this.кольцо = 0;
      this.вКольце = 0;
      this.путей = 0;
      this.столбов = 0;
      this.кандидаты.clear();
      this.неудачи.clear();
      this.неудачи.addAll(кроме);
      this.нашёл = null;
      this.итог = "";
      this.шаг = Шаг.КОЛЬЦА;
   }

   void бросить() {
      if (this.дорога != null) {
         this.дорога.drop();
         this.дорога = null;
      }

      this.шаг = Шаг.НЕ_ИЩЕТ;
   }

   void tick(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel) {
         ServerLevel мир = (ServerLevel)var3;
         switch (this.шаг.ordinal()) {
            case 1 -> this.кольца(who, мир);
            case 2 -> this.ждатьДорогу(who);
         }

      }
   }

   private void кольца(BoryaEntity who, ServerLevel мир) {
      for(int осталось = 400; осталось > 0; this.вКольце = 0) {
         if (this.кольцо > 50) {
            this.кандидаты.sort(Comparator.comparing((Место мx) -> !мx.вДоме()).thenComparingDouble(Место::даль));
            this.следующий(who);
            return;
         }

         int r = this.кольцо;

         int длина;
         for(длина = r == 0 ? 1 : 8 * r; this.вКольце < длина && осталось > 0; --осталось) {
            int[] dxz = наКольце(r, this.вКольце);
            if (dxz[0] * dxz[0] + dxz[1] * dxz[1] <= 2500) {
               ++this.столбов;
               Место м = this.вСтолбе(мир, this.откуда.getX() + dxz[0], this.откуда.getZ() + dxz[1], (double)who.getBbHeight());
               if (м != null) {
                  this.кандидаты.add(м);
               }
            }

            ++this.вКольце;
         }

         if (this.вКольце < длина) {
            return;
         }

         ++this.кольцо;
      }

   }

   private static int[] наКольце(int r, int i) {
      if (r == 0) {
         return new int[]{0, 0};
      } else {
         int сторона = 2 * r;
         int грань = i / сторона;
         int шаг = i % сторона;
         int[] var10000;
         switch (грань) {
            case 0 -> var10000 = new int[]{-r + шаг, -r};
            case 1 -> var10000 = new int[]{r, -r + шаг};
            case 2 -> var10000 = new int[]{r - шаг, r};
            default -> var10000 = new int[]{-r, r - шаг};
         }

         return var10000;
      }
   }

   private Место вСтолбе(ServerLevel мир, int x, int z, double рост) {
      if (!мир.hasChunk(x >> 4, z >> 4)) {
         return null;
      } else {
         int верх = мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
         int низ = Math.max(верх - 12, this.откуда.getY() - 24);
         BlockPos.MutableBlockPos где = new BlockPos.MutableBlockPos();

         for(int y = Math.min(верх, this.откуда.getY() + 24); y >= низ; --y) {
            где.set(x, y, z);
            if (!(где.distSqr(this.откуда) > (double)2500.0F)) {
               Место м = место(мир, где.immutable(), рост, this.дом, this.откуда);
               if (м != null) {
                  return м;
               }
            }
         }

         return null;
      }
   }

   static Место место(ServerLevel мир, BlockPos голова, double рост, HomeMemory.Дом дом, BlockPos откуда) {
      if (!клетка(мир, голова)) {
         return null;
      } else {
         Место наКровать = null;

         for(Direction смотрит : Direction.Plane.HORIZONTAL) {
            BlockPos встать = годится(мир, голова, смотрит, рост);
            if (встать != null) {
               Место м = new Место(голова, смотрит, встать, дом != null && BoryaBed.вДоме(дом, голова), Math.sqrt(голова.distSqr(откуда)));
               if (!встать.equals(голова)) {
                  return м;
               }

               if (наКровать == null) {
                  наКровать = м;
               }
            }
         }

         return наКровать;
      }
   }

   public static BlockPos годится(ServerLevel мир, BlockPos голова, Direction смотрит, double рост) {
      BlockPos ноги = голова.relative(смотрит.getOpposite());
      if (клетка(мир, голова) && клетка(мир, ноги)) {
         for(BlockPos половина : new BlockPos[]{голова, ноги}) {
            for(Direction d : Direction.Plane.HORIZONTAL) {
               BlockPos рядом = половина.relative(d);
               if (!рядом.equals(голова) && !рядом.equals(ноги) && мир.getFluidState(рядом).isEmpty() && Terrain.standable(мир, рядом, рост)) {
                  return рядом.immutable();
               }
            }
         }

         if (пусто(мир, голова.above()) && пусто(мир, голова.above(2))) {
            return голова.immutable();
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   static boolean клетка(ServerLevel мир, BlockPos к) {
      BlockState s = мир.getBlockState(к);
      if (s.getFluidState().isEmpty() && !s.is(BlockTags.FIRE) && (s.isAir() || s.canBeReplaced())) {
         BlockPos под = к.below();
         if (!мир.getBlockState(под).isFaceSturdy(мир, под, Direction.UP)) {
            return false;
         } else {
            return подКрышей(мир, к) && !уДвери(мир, к);
         }
      } else {
         return false;
      }
   }

   static boolean подКрышей(ServerLevel мир, BlockPos к) {
      return мир.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, к).getY() > к.getY() + 1;
   }

   private static boolean уДвери(ServerLevel мир, BlockPos к) {
      for(Direction d : Direction.Plane.HORIZONTAL) {
         BlockState s = мир.getBlockState(к.relative(d));
         if (s.getBlock() instanceof DoorBlock || s.getBlock() instanceof FenceGateBlock || s.getBlock() instanceof TrapDoorBlock) {
            return true;
         }
      }

      return false;
   }

   private static boolean пусто(ServerLevel мир, BlockPos к) {
      return мир.getBlockState(к).getCollisionShape(мир, к).isEmpty() && мир.getFluidState(к).isEmpty();
   }

   private void следующий(BoryaEntity who) {
      this.кандидаты.removeIf((м) -> this.уНеудачи(м.голова()));
      if (this.кандидаты.isEmpty()) {
         this.кончить(String.format(Locale.ROOT, "под крышей мест нет до %d бл, столбов %d, путей %d", 50, this.столбов, this.путей));
      } else if (this.путей >= 8) {
         this.кончить(String.format(Locale.ROOT, "до %d ближних не дойти, столбов %d", this.путей, this.столбов));
      } else {
         this.пробуем = (Место)this.кандидаты.remove(0);
         ++this.путей;
         this.дорога = Thinker.start(who.level(), who.blockPosition(), this.пробуем.встать(), who.body(), (double)0.0F, false);
         this.шаг = Шаг.ПУТЬ;
      }
   }

   private void ждатьДорогу(BoryaEntity who) {
      if (this.дорога != null && this.дорога.ready()) {
         Route ответ = this.дорога.answer();
         this.дорога = null;
         if (ответ.reached()) {
            this.нашёл = this.пробуем;
            this.шаг = Шаг.НАШЁЛ;
            McFriendFabric.LOGGER.info("Боря: навес для кровати — {} (столбов {}, путей {})", new Object[]{this.нашёл.словами(), this.столбов, this.путей});
         } else {
            McFriendFabric.LOGGER.info("Боря: навес для кровати {} — не дойти: {}", this.пробуем.голова().toShortString(), ответ.why());
            this.неудачи.add(this.пробуем.голова());
            this.следующий(who);
         }
      }
   }

   private boolean уНеудачи(BlockPos где) {
      for(BlockPos н : this.неудачи) {
         if (н.distManhattan(где) <= 3) {
            return true;
         }
      }

      return false;
   }

   private void кончить(String почему) {
      this.шаг = Шаг.НЕТ;
      this.итог = почему;
      McFriendFabric.LOGGER.info("Боря: навеса для кровати нет — {}", почему);
   }

   static record Место(BlockPos голова, Direction смотрит, BlockPos встать, boolean вДоме, double даль) {
      BlockPos ноги() {
         return this.голова.relative(this.смотрит.getOpposite());
      }

      String словами() {
         return String.format(Locale.ROOT, "%s%s, %.0f бл от старой, встать %s", this.голова.toShortString(), this.вДоме ? " в доме" : "", this.даль, this.встать.equals(this.голова) ? "на кровать" : "рядом");
      }
   }

   private static enum Шаг {
      НЕ_ИЩЕТ,
      КОЛЬЦА,
      ПУТЬ,
      НАШЁЛ,
      НЕТ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{НЕ_ИЩЕТ, КОЛЬЦА, ПУТЬ, НАШЁЛ, НЕТ};
      }
   }
}
