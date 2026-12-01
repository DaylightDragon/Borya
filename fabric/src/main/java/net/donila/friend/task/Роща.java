package net.donila.friend.task;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.core.Vec3i;
import net.minecraft.world.Container;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriendFabric;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.talk.Lines;
import net.donila.friend.wood.Trees;
public final class Роща {
   static final int КЛЕТОК = 5;
   static final int КЛЕТКА = 4;
   static final int СТОРОНА = 20;
   static final double ОТ_ДОМА = (double)32.0F;
   static final double ДО_ДОМА = (double)64.0F;
   public static final double У_ДОМА = (double)64.0F;
   static final int ИДТИ_С = 10;
   static final long СОБРАТЬ_ПОСЛЕ = 1200L;
   static final long ПРОПАДУТ = 6000L;
   static final double ЗА_САЖЕНЦАМИ_ДО = (double)64.0F;
   static final int СРУБЛЕННЫХ = 12;
   static final long ИСКАТЬ_СНОВА = 1200L;
   static final int ПЛОХИХ = 24;
   static final int КАНДИДАТОВ = 400;
   static final int СТАК = 64;
   static final double ТЕБЕ_СЛЫШНО = (double)16.0F;
   static final int СУНДУКИ_ДО = 24;
   static final long ВТОРОЙ_НЕ_ПОЗЖЕ = 4800L;
   static final long ДЕРЖИТ = 60L;
   public static boolean наСтенде = Boolean.getBoolean("mcfriend.grove.stand");
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   private BlockPos угол;
   private int[] верх;
   private boolean сажал;
   private boolean досадить;
   private final List<Срубленное> срубленные = new ArrayList();
   private long держитДо = -4611686018427387904L;
   private long искалВ = -4611686018427387904L;
   private Object ответилНа;

   public static boolean выключена() {
      return СТЕНД && !наСтенде;
   }

   public boolean есть() {
      return this.угол != null && this.сажал;
   }

   boolean досадить() {
      return this.досадить;
   }

   void досадить(boolean да) {
      this.досадить = да;
   }

   public Set<String> метки() {
      return Set.of(this.есть() ? "роща есть" : "рощи нет");
   }

   public boolean вРоще(BlockPos p) {
      return this.угол != null && p.getX() >= this.угол.getX() && p.getX() < this.угол.getX() + 20 && p.getZ() >= this.угол.getZ() && p.getZ() < this.угол.getZ() + 20;
   }

   public boolean своё(Trees.Дерево д) {
      return д != null && !выключена() && this.вРоще(д.низ());
   }

   public boolean гигант(Trees.Дерево д) {
      return д != null && д.гигант() && !this.своё(д);
   }

   public static boolean уДома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом != null && ЗапасБлоков.отКраяДома(дом, who.getX(), who.getZ()) <= (double)64.0F;
   }

   public void срубил(ServerLevel мир, Trees.Дерево д) {
      if (д != null && !выключена()) {
         long сейчас = мир.getGameTime();
         this.срубленные.removeIf((с) -> с.низ().equals(д.низ()) || сейчас - с.когда() >= 6000L || с.когда() > сейчас);
         this.срубленные.add(new Срубленное(д.низ().immutable(), д.рамка(), сейчас, this.вРоще(д.низ()), 0));

         while(this.срубленные.size() > 12) {
            this.срубленные.remove(0);
         }

         McFriendFabric.LOGGER.info("Боря: роща — срубил дерево {}{}, через минуту за саженцами", д.низ().toShortString(), this.вРоще(д.низ()) ? " (в роще)" : "");
      }
   }

   List<Срубленное> заход(ServerLevel мир, BoryaEntity who) {
      long сейчас = мир.getGameTime();
      this.срубленные.removeIf((сx) -> сейчас - сx.когда() >= 6000L || сx.когда() > сейчас);
      long последняя = Long.MIN_VALUE;
      long раннийВторой = Long.MAX_VALUE;

      for(Срубленное с : this.срубленные) {
         последняя = Math.max(последняя, с.когда());
         if (с.заходов() > 0) {
            раннийВторой = Math.min(раннийВторой, с.когда());
         }
      }

      boolean первый = последняя != Long.MIN_VALUE && сейчас - последняя >= 1200L;
      boolean второй = раннийВторой != Long.MAX_VALUE && (сейчас - раннийВторой >= 4800L || !this.листваВисит(мир));
      if (второй) {
         this.срубленные.removeIf((сx) -> сx.заходов() > 0 && мир.isLoaded(сx.низ()) && !саженцыЛежат(мир, сx));
      }

      List<Срубленное> куда = new ArrayList();

      for(Срубленное с : this.срубленные) {
         if (с.заходов() == 0) {
            if (!первый) {
               continue;
            }
         } else if (!второй) {
            continue;
         }

         if (мир.isLoaded(с.низ()) && !(Math.sqrt(who.distanceToSqr(Vec3.atBottomCenterOf(с.низ()))) > (double)64.0F)) {
            куда.add(с);
         }
      }

      if (куда.stream().noneMatch((сx) -> саженцыЛежат(мир, сx))) {
         return List.of();
      } else {
         куда.sort(Comparator.comparingDouble((сx) -> who.distanceToSqr(Vec3.atBottomCenterOf(сx.низ()))));
         return куда;
      }
   }

   private boolean листваВисит(ServerLevel мир) {
      for(Срубленное с : this.срубленные) {
         if (с.заходов() != 0 && мир.isLoaded(с.низ())) {
            AABB р = с.рамка();

            for(BlockPos p : BlockPos.betweenClosed(Mth.floor(р.minX), Mth.floor(р.minY), Mth.floor(р.minZ), Mth.ceil(р.maxX) - 1, Mth.ceil(р.maxY) - 1, Mth.ceil(р.maxZ) - 1)) {
               BlockState s = мир.getBlockState(p);
               if (s.getBlock() instanceof LeavesBlock && !(Boolean)s.getValue(LeavesBlock.PERSISTENT) && (Integer)s.getValue(LeavesBlock.DISTANCE) >= 7) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   static List<ItemEntity> лежит(ServerLevel мир, Срубленное с) {
      return мир.getEntitiesOfClass(ItemEntity.class, с.рамка(), (e) -> e.isAlive() && Wood.упавшееСДерева(e.getItem()) && !(e.getOwner() instanceof Player) && наЗемле(мир, e, с));
   }

   private static boolean наЗемле(ServerLevel мир, ItemEntity e, Срубленное с) {
      if (e.getY() > (double)с.низ().getY() + (double)1.5F) {
         return false;
      } else {
         BlockPos под = BlockPos.containing(e.getX(), e.getY() - 0.2, e.getZ());
         return !мир.getBlockState(под).is(BlockTags.LEAVES);
      }
   }

   static boolean саженцыЛежат(ServerLevel мир, Срубленное с) {
      return лежит(мир, с).stream().anyMatch((e) -> e.getItem().is(ItemTags.SAPLINGS));
   }

   void собрал(List<Срубленное> какие) {
      for(Срубленное с : какие) {
         int i = this.срубленные.indexOf(с);
         if (i >= 0) {
            if (с.заходов() == 0) {
               this.срубленные.set(i, new Срубленное(с.низ(), с.рамка(), с.когда(), с.вРоще(), 1));
            } else {
               this.срубленные.remove(i);
            }
         }
      }

   }

   public boolean держит(long сейчас) {
      return сейчас < this.держитДо;
   }

   void держать(long сейчас) {
      this.держитДо = сейчас + 60L;
   }

   void отпустить() {
      this.держитДо = -4611686018427387904L;
   }

   boolean пораСажать(ServerLevel мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && можноИдти(мир, who)) {
         int есть = вСундуках(мир, дом) + вМешке(who);
         if (есть >= 10 || this.досадить && есть > 0) {
            return this.место(мир, who) && !льёт(мир, this.середина()) && this.надо(мир) > 0;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   boolean досадитьЕщё(ServerLevel мир) {
      return this.досадить && this.угол != null && this.надо(мир) > 0;
   }

   boolean рядом(BoryaEntity who) {
      if (who.запасБлоков().уСвоегоДома(who)) {
         return true;
      } else {
         BlockPos ц = this.угол == null ? null : this.середина();
         return ц != null && Math.hypot(who.getX() - ((double)ц.getX() + (double)0.5F), who.getZ() - ((double)ц.getZ() + (double)0.5F)) <= (double)20.0F;
      }
   }

   static int клетокВМешке(BoryaEntity who) {
      int тёмных = Box.count(who.bag(), (s) -> s.is(Items.DARK_OAK_SAPLING));
      return вМешке(who) - тёмных + тёмных / 4;
   }

   static List<BlockPos> сундуки(ServerLevel мир, HomeMemory.Дом дом) {
      List<BlockPos> все = new ArrayList();
      int cx = Mth.floor(дом.x());
      int cz = Mth.floor(дом.z());

      for(BlockPos p : BlockPos.betweenClosed(cx - 24, дом.низ() - 1, cz - 24, cx + 24, дом.верх() + 1, cz + 24)) {
         if (мир.isLoaded(p)) {
            BlockState s = мир.getBlockState(p);
            if (s.getBlock() instanceof ChestBlock && !Box.trapped(мир, p) && BoryaBed.вДоме(дом, p) && (!s.hasProperty(ChestBlock.TYPE) || s.getValue(ChestBlock.TYPE) != ChestType.LEFT) && Box.at(мир, p) != null) {
               все.add(p.immutable());
            }
         }
      }

      return все;
   }

   static boolean саженец(ItemStack s) {
      return !s.isEmpty() && s.is(ItemTags.SAPLINGS) && s.getItem() instanceof BlockItem;
   }

   static int вСундуках(ServerLevel мир, HomeMemory.Дом дом) {
      int n = 0;

      for(BlockPos p : сундуки(мир, дом)) {
         n += Box.count(Box.at(мир, p), Роща::саженец);
      }

      return n;
   }

   static int вМешке(BoryaEntity who) {
      return Box.count(who.bag(), Роща::саженец);
   }

   static boolean местоЕсть(Container ящик) {
      if (ящик == null) {
         return false;
      } else {
         for(int i = 0; i < ящик.getContainerSize(); ++i) {
            ItemStack s = ящик.getItem(i);
            if (s.isEmpty() || саженец(s) && s.getCount() < s.getMaxStackSize()) {
               return true;
            }
         }

         return false;
      }
   }

   static BlockPos сундукСМестом(ServerLevel мир, BoryaEntity who, HomeMemory.Дом дом) {
      BlockPos ближе = null;
      double даль = Double.MAX_VALUE;

      for(BlockPos p : сундуки(мир, дом)) {
         double d = who.distanceToSqr(Vec3.atCenterOf(p));
         if (d < даль && местоЕсть(Box.at(мир, p))) {
            ближе = p;
            даль = d;
         }
      }

      return ближе;
   }

   static BlockPos сундукССаженцами(ServerLevel мир, HomeMemory.Дом дом) {
      BlockPos лучше = null;
      int больше = 0;

      for(BlockPos p : сундуки(мир, дом)) {
         int n = Box.count(Box.at(мир, p), Роща::саженец);
         if (n > больше) {
            лучше = p;
            больше = n;
         }
      }

      return лучше;
   }

   static int взять(BoryaEntity who, Container ящик, int клеток) {
      int взял = 0;
      int осталось = клеток;

      for(int i = 0; i < ящик.getContainerSize() && осталось > 0; ++i) {
         ItemStack s = ящик.getItem(i);
         if (саженец(s)) {
            Item что = s.getItem();
            int надо = что == Items.DARK_OAK_SAPLING ? Math.min(s.getCount() / 4, осталось) * 4 : Math.min(s.getCount(), осталось);
            if (надо > 0) {
               int n = Box.move(ящик, who.bag(), (x) -> x.is(что), надо);
               взял += n;
               осталось -= что == Items.DARK_OAK_SAPLING ? n / 4 : n;
            }
         }
      }

      ящик.setChanged();
      who.bag().setChanged();
      return взял;
   }

   boolean место(ServerLevel мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return false;
      } else {
         if (this.угол != null) {
            double от = ЗапасБлоков.отКраяДома(дом, (double)this.угол.getX() + (double)10.0F, (double)this.угол.getZ() + (double)10.0F);
            if (от > (double)32.0F && от <= (double)104.0F) {
               return true;
            }

            McFriendFabric.LOGGER.info("Боря: роща — дом теперь в {} блоках от неё, ищу новое место", Math.round(от));
            this.угол = null;
            this.верх = null;
            this.сажал = false;
            this.досадить = false;
         }

         long сейчас = мир.getGameTime();
         if (сейчас - this.искалВ < 1200L) {
            return false;
         } else {
            this.искалВ = сейчас;
            return this.найти(мир, who, дом);
         }
      }
   }

   private boolean найти(ServerLevel мир, BoryaEntity who, HomeMemory.Дом дом) {
      double minX = дом.x();
      double maxX = дом.x();
      double minZ = дом.z();
      double maxZ = дом.z();

      for(float x : дом.углыX()) {
         minX = Math.min(minX, (double)x);
         maxX = Math.max(maxX, (double)x);
      }

      for(float z : дом.углыZ()) {
         minZ = Math.min(minZ, (double)z);
         maxZ = Math.max(maxZ, (double)z);
      }

      List<double[]> кандидаты = new ArrayList();

      for(int x = Mth.floor(minX - (double)64.0F - (double)20.0F); x <= Mth.ceil(maxX + (double)64.0F); x += 4) {
         for(int z = Mth.floor(minZ - (double)64.0F - (double)20.0F); z <= Mth.ceil(maxZ + (double)64.0F); z += 4) {
            double ц = ЗапасБлоков.отКраяДома(дом, (double)x + (double)10.0F, (double)z + (double)10.0F);
            if (!(ц > (double)64.0F) && !(ЗапасБлоков.отКраяДома(дом, (double)x, (double)z) < (double)32.0F) && !(ЗапасБлоков.отКраяДома(дом, (double)(x + 20), (double)z) < (double)32.0F) && !(ЗапасБлоков.отКраяДома(дом, (double)x, (double)(z + 20)) < (double)32.0F) && !(ЗапасБлоков.отКраяДома(дом, (double)(x + 20), (double)(z + 20)) < (double)32.0F) && !(ЗапасБлоков.отКраяДома(дом, (double)x + (double)10.0F, (double)z) < (double)32.0F) && !(ЗапасБлоков.отКраяДома(дом, (double)x + (double)10.0F, (double)(z + 20)) < (double)32.0F) && !(ЗапасБлоков.отКраяДома(дом, (double)x, (double)z + (double)10.0F) < (double)32.0F) && !(ЗапасБлоков.отКраяДома(дом, (double)(x + 20), (double)z + (double)10.0F) < (double)32.0F)) {
               кандидаты.add(new double[]{(double)x, (double)z, ц});
            }
         }
      }

      кандидаты.sort((a, b) -> Double.compare(a[2], b[2]));
      ЗапасБлоков.Яма яма = who.запасБлоков().место();
      int проверено = 0;

      for(double[] к : кандидаты) {
         if (проверено++ >= 400) {
            break;
         }

         int x = (int)к[0];
         int z = (int)к[1];
         if (яма == null || яма.центр.getX() <= x - 12 || яма.центр.getX() >= x + 20 + 12 || яма.центр.getZ() <= z - 12 || яма.центр.getZ() >= z + 20 + 12) {
            int[] высоты = снять(мир, x, z);
            if (высоты != null) {
               this.угол = new BlockPos(x, высоты[0], z);
               this.верх = высоты;
               this.сажал = false;
               McFriendFabric.LOGGER.info("Боря: роща — место {} … {}, середина в {} блоках от края дома", new Object[]{this.угол.toShortString(), (new BlockPos(x + 20 - 1, высоты[высоты.length - 1], z + 20 - 1)).toShortString(), Math.round(к[2])});
               return true;
            }
         }
      }

      McFriendFabric.LOGGER.info("Боря: роща — места нет (кандидатов {}, проверил {})", кандидаты.size(), Math.min(проверено, кандидаты.size()));
      return false;
   }

   private static int[] снять(ServerLevel мир, int x0, int z0) {
      for(int i = 0; i < 5; ++i) {
         for(int j = 0; j < 5; ++j) {
            if (!столбГоден(мир, x0 + i * 4 + 1, z0 + j * 4 + 1)) {
               return null;
            }
         }
      }

      int[] верх = new int[400];
      int плохих = 0;
      int низ = Integer.MAX_VALUE;
      int выс = Integer.MIN_VALUE;

      for(int dx = 0; dx < 20; ++dx) {
         for(int dz = 0; dz < 20; ++dz) {
            int x = x0 + dx;
            int z = z0 + dz;
            if (!мир.isLoaded(new BlockPos(x, 0, z))) {
               return null;
            }

            int y = ЗапасБлоков.Яма.верхСтолба(мир, x, z);
            верх[dx * 20 + dz] = y;
            if (!столбГоден(мир, x, z)) {
               ++плохих;
               if (плохих > 24) {
                  return null;
               }
            } else {
               низ = Math.min(низ, y);
               выс = Math.max(выс, y);
            }
         }
      }

      BlockPos ц = new BlockPos(x0 + 10, (низ + выс) / 2, z0 + 10);
      if (Placed.of(мир).естьРядом(ц, 16)) {
         return null;
      } else {
         for(BlockPos p : BlockPos.betweenClosed(x0 - 4, низ - 1, z0 - 4, x0 + 20 + 3, выс + 1, z0 + 20 + 3)) {
            if (мир.getBlockState(p).is(Blocks.FARMLAND)) {
               return null;
            }
         }

         return верх;
      }
   }

   private static boolean столбГоден(ServerLevel мир, int x, int z) {
      if (!мир.isLoaded(new BlockPos(x, 0, z))) {
         return false;
      } else {
         BlockPos земля = new BlockPos(x, ЗапасБлоков.Яма.верхСтолба(мир, x, z), z);
         if (!ЗапасБлоков.Яма.земля(мир.getBlockState(земля))) {
            return false;
         } else {
            BlockPos над = земля.above();
            return ЗапасБлоков.Яма.сверхуМожно(мир.getBlockState(над)) && мир.getFluidState(над).isEmpty() && мир.canSeeSky(над.above());
         }
      }
   }

   private int верх(int x, int z) {
      return this.верх[(x - this.угол.getX()) * 20 + z - this.угол.getZ()];
   }

   BlockPos середина() {
      if (this.угол == null) {
         return null;
      } else {
         int x = this.угол.getX() + 10;
         int z = this.угол.getZ() + 10;
         return new BlockPos(x, this.верх(x, z) + 1, z);
      }
   }

   Клетка клетка(ServerLevel мир, int i, int j) {
      for(int dx = 0; dx < 4; ++dx) {
         for(int dz = 0; dz < 4; ++dz) {
            int x = this.угол.getX() + i * 4 + dx;
            int z = this.угол.getZ() + j * 4 + dz;
            BlockPos над = new BlockPos(x, this.верх(x, z) + 1, z);
            if (!мир.isLoaded(над)) {
               return Клетка.НЕЛЬЗЯ;
            }

            BlockState s = мир.getBlockState(над);
            if (s.is(BlockTags.SAPLINGS) || s.is(Blocks.MANGROVE_PROPAGULE) || s.is(BlockTags.LOGS)) {
               return Клетка.ЗАНЯТО;
            }
         }
      }

      return Клетка.ПУСТО;
   }

   int надо(ServerLevel мир) {
      if (this.угол == null) {
         return 25;
      } else {
         int n = 0;

         for(int i = 0; i < 5; ++i) {
            for(int j = 0; j < 5; ++j) {
               if (this.клетка(мир, i, j) == Клетка.ПУСТО) {
                  ++n;
               }
            }
         }

         return n;
      }
   }

   List<Лунка> план(ServerLevel мир, BoryaEntity who, RandomSource случай) {
      List<Лунка> план = new ArrayList();
      if (this.угол == null) {
         return план;
      } else {
         List<int[]> свободные = new ArrayList();

         for(int i = 0; i < 5; ++i) {
            for(int j = 0; j < 5; ++j) {
               if (this.клетка(мир, i, j) == Клетка.ПУСТО) {
                  свободные.add(new int[]{i, j});
               }
            }
         }

         перемешать(свободные, случай);
         List<Item> одиночки = new ArrayList();
         int тёмных = 0;
         Container мешок = who.bag();

         for(int k = 0; k < мешок.getContainerSize(); ++k) {
            ItemStack s = мешок.getItem(k);
            if (саженец(s)) {
               if (s.is(Items.DARK_OAK_SAPLING)) {
                  тёмных += s.getCount();
               } else {
                  for(int c = 0; c < s.getCount(); ++c) {
                     одиночки.add(s.getItem());
                  }
               }
            }
         }

         перемешать(одиночки, случай);
         int квадратов = тёмных / 4;
         List<int[]> тёмныеКлетки = new ArrayList();

         for(int[] к : свободные) {
            if (квадратов == 0 && одиночки.isEmpty()) {
               break;
            }

            if (квадратов > 0 && (одиночки.isEmpty() || случай.nextInt(квадратов + одиночки.size()) < квадратов) && !this.тёмныйРядом(мир, к[0], к[1], тёмныеКлетки)) {
               BlockPos p = this.лунка(мир, к[0], к[1], true, Blocks.DARK_OAK_SAPLING.defaultBlockState(), случай);
               if (p != null) {
                  план.add(new Лунка(List.of(p, p.east(), p.south(), p.south().east()), Items.DARK_OAK_SAPLING));
                  тёмныеКлетки.add(к);
                  --квадратов;
                  continue;
               }
            }

            if (!одиночки.isEmpty()) {
               Item что = (Item)одиночки.get(одиночки.size() - 1);
               BlockPos p = this.лунка(мир, к[0], к[1], false, ((BlockItem)что).getBlock().defaultBlockState(), случай);
               if (p != null) {
                  план.add(new Лунка(List.of(p), что));
                  одиночки.remove(одиночки.size() - 1);
               }
            }
         }

         return план;
      }
   }

   private boolean тёмныйРядом(ServerLevel мир, int i, int j, List<int[]> вПлане) {
      for(int[] к : вПлане) {
         if (Math.abs(к[0] - i) <= 1 && Math.abs(к[1] - j) <= 1) {
            return true;
         }
      }

      for(int di = -1; di <= 1; ++di) {
         for(int dj = -1; dj <= 1; ++dj) {
            int ci = i + di;
            int cj = j + dj;
            if ((di != 0 || dj != 0) && ci >= 0 && cj >= 0 && ci < 5 && cj < 5) {
               for(int dx = 0; dx < 4; ++dx) {
                  for(int dz = 0; dz < 4; ++dz) {
                     int x = this.угол.getX() + ci * 4 + dx;
                     int z = this.угол.getZ() + cj * 4 + dz;
                     BlockState s = мир.getBlockState(new BlockPos(x, this.верх(x, z) + 1, z));
                     if (s.is(Blocks.DARK_OAK_SAPLING) || s.is(Blocks.DARK_OAK_LOG)) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private BlockPos лунка(ServerLevel мир, int i, int j, boolean квадрат, BlockState саженец, RandomSource случай) {
      List<int[]> сдвиги = new ArrayList(квадрат ? List.of(new int[]{0, 0}) : List.of(new int[]{0, 0}, new int[]{0, 1}, new int[]{1, 0}, new int[]{1, 1}));
      перемешать(сдвиги, случай);
      Iterator var8 = сдвиги.iterator();

      BlockPos p;
      while(true) {
         if (!var8.hasNext()) {
            return null;
         }

         int[] с = (int[])var8.next();
         int x = this.угол.getX() + i * 4 + с[0];
         int z = this.угол.getZ() + j * 4 + с[1];
         p = new BlockPos(x, this.верх(x, z) + 1, z);
         if (годно(мир, p, саженец)) {
            if (!квадрат) {
               break;
            }

            boolean все = true;

            for(BlockPos q : List.of(p.east(), p.south(), p.south().east())) {
               if (this.верх(q.getX(), q.getZ()) + 1 != p.getY() || !годно(мир, q, саженец)) {
                  все = false;
                  break;
               }
            }

            if (все) {
               break;
            }
         }
      }

      return p;
   }

   static boolean годно(ServerLevel мир, BlockPos p, BlockState саженец) {
      return мир.isLoaded(p) && ЗапасБлоков.Яма.сверхуМожно(мир.getBlockState(p)) && мир.getFluidState(p).isEmpty() && саженец.canSurvive(мир, p) && мир.getBlockState(p.above()).getCollisionShape(мир, p.above()).isEmpty();
   }

   boolean посадить(ServerLevel мир, BoryaEntity who, Лунка л) {
      BlockState s = ((BlockItem)л.что()).getBlock().defaultBlockState();

      for(BlockPos p : л.где()) {
         if (!годно(мир, p, s)) {
            return false;
         }
      }

      if (Box.count(who.bag(), (x) -> x.is(л.что())) < л.где().size()) {
         return false;
      } else {
         Toss.take(who.bag(), new ItemStack(л.что()), л.где().size());
         who.bag().setChanged();

         for(BlockPos p : л.где()) {
            мир.setBlock(p, s, 3);
            мир.gameEvent(GameEvent.BLOCK_PLACE, p, GameEvent.Context.of(who, s));
         }

         мир.playSound((Player)null, (BlockPos)л.где().get(0), s.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.8F);
         who.swing(InteractionHand.MAIN_HAND);
         Gaze.глазами(who, Vec3.atCenterOf((Vec3i)л.где().get(0)));
         this.сажал = true;
         McFriendFabric.LOGGER.info("Боря: роща — посадил {} в {}", BuiltInRegistries.ITEM.getKey(л.что()).getPath(), ((BlockPos)л.где().get(0)).toShortString());
         return true;
      }
   }

   private static <T> void перемешать(List<T> что, RandomSource случай) {
      for(int i = что.size() - 1; i > 0; --i) {
         int j = случай.nextInt(i + 1);
         T t = (T)что.get(i);
         что.set(i, что.get(j));
         что.set(j, t);
      }

   }

   public void тик(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         if (who.tickCount % 5 == 0 && !выключена()) {
            BoryaEntity.Подобрал п = who.подобрал();
            if (п != null && п != this.ответилНа) {
               this.ответилНа = п;
               if (п.от() != null && саженец(п.что())) {
                  HomeMemory.Дом дом = who.дом().дом();
                  if (дом == null) {
                     return;
                  }

                  int было = вМешке(who) - п.что().getCount() + вСундуках(мир, дом);
                  int надо = this.надо(мир);
                  if (было < надо) {
                     who.ответить(Lines.САЖЕНЦЫ_СПАСИБО, п.от(), this.метки());
                  } else if (было >= надо + 64) {
                     who.ответить(Lines.САЖЕНЦЫ_МНОГО, п.от(), this.метки());
                  }

                  return;
               }

               return;
            }

            return;
         }
      }

   }

   static boolean свободен(BoryaEntity who) {
      if (!выключена() && !who.ordered() && !who.isSleeping() && !who.isInWater() && !who.вОбмороке()) {
         Task дело = who.tasks().current();
         return дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle;
      } else {
         return false;
      }
   }

   static boolean можноИдти(ServerLevel мир, BoryaEntity who) {
      return ЗапасБлоков.днём(мир) && !Sleep.тыЛёг(мир, who) && who.meters().value("энергия") >= (double)5.0F;
   }

   static boolean пораБросить(ServerLevel мир, BoryaEntity who) {
      return ЗапасБлоков.закат(мир) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < (double)3.0F;
   }

   static boolean льёт(ServerLevel мир, BlockPos где) {
      return где != null && мир.isRaining() && мир.isRainingAt(где.above(2));
   }

   static boolean тыРядом(BoryaEntity who) {
      Player ты = who.level().getNearestPlayer(who, (double)16.0F);
      return ты != null && !ты.isSpectator();
   }

   public void сохранить(CompoundTag tag) {
      if (this.угол != null && this.верх != null) {
         tag.putLong("РощаУгол", this.угол.asLong());
         tag.putIntArray("РощаВерх", this.верх);
      }

      tag.putBoolean("РощаСажал", this.сажал);
      tag.putBoolean("РощаДосадить", this.досадить);
      ListTag список = new ListTag();

      for(Срубленное с : this.срубленные) {
         CompoundTag t = new CompoundTag();
         t.putLong("Низ", с.низ().asLong());
         t.putLong("Когда", с.когда());
         t.putBoolean("ВРоще", с.вРоще());
         t.putInt("Заходов", с.заходов());
         AABB р = с.рамка();
         t.putDouble("X0", р.minX);
         t.putDouble("Y0", р.minY);
         t.putDouble("Z0", р.minZ);
         t.putDouble("X1", р.maxX);
         t.putDouble("Y1", р.maxY);
         t.putDouble("Z1", р.maxZ);
         список.add(t);
      }

      tag.put("РощаСрубленные", список);
   }

   public void прочитать(CompoundTag tag, long сейчас) {
      this.угол = null;
      this.верх = null;
      if (tag.contains("РощаУгол") && tag.contains("РощаВерх")) {
         int[] в = tag.getIntArray("РощаВерх");
         if (в.length == 400) {
            this.угол = BlockPos.of(tag.getLong("РощаУгол"));
            this.верх = в;
         }
      }

      this.сажал = tag.getBoolean("РощаСажал");
      this.досадить = tag.getBoolean("РощаДосадить");
      this.срубленные.clear();
      ListTag список = tag.getList("РощаСрубленные", 10);

      for(int i = 0; i < список.size(); ++i) {
         CompoundTag t = список.getCompound(i);
         AABB р = new AABB(t.getDouble("X0"), t.getDouble("Y0"), t.getDouble("Z0"), t.getDouble("X1"), t.getDouble("Y1"), t.getDouble("Z1"));
         this.срубленные.add(new Срубленное(BlockPos.of(t.getLong("Низ")), р, Math.min(t.getLong("Когда"), сейчас), t.getBoolean("ВРоще"), t.getInt("Заходов")));
      }

   }

   public void поставитьДляПроверки(ServerLevel мир, BlockPos угол, boolean сажал) {
      int[] в = new int[400];

      for(int dx = 0; dx < 20; ++dx) {
         for(int dz = 0; dz < 20; ++dz) {
            в[dx * 20 + dz] = ЗапасБлоков.Яма.верхСтолба(мир, угол.getX() + dx, угол.getZ() + dz);
         }
      }

      this.угол = new BlockPos(угол.getX(), в[0], угол.getZ());
      this.верх = в;
      this.сажал = сажал;
   }

   public void срубленоДляПроверки(ServerLevel мир, BlockPos низ) {
      AABB рамка = (new AABB(низ)).expandTowards((double)0.0F, (double)6.0F, (double)0.0F).inflate((double)4.0F, (double)3.0F, (double)4.0F);
      this.срубленные.add(new Срубленное(низ.immutable(), рамка, мир.getGameTime() - 1200L, this.вРоще(низ), 0));
   }

   public BlockPos клеткаДляПроверки(int i, int j) {
      if (this.угол == null) {
         return null;
      } else {
         int x = this.угол.getX() + i * 4;
         int z = this.угол.getZ() + j * 4;
         return new BlockPos(x, this.верх(x, z) + 1, z);
      }
   }

   public BlockPos угол() {
      return this.угол;
   }

   public boolean найтиДляПроверки(ServerLevel мир, BoryaEntity who) {
      this.искалВ = -4611686018427387904L;
      return this.место(мир, who);
   }

   public static int сторона() {
      return 20;
   }

   public String дляОтметки(ServerLevel мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      long искал = мир.getGameTime() - this.искалВ;
      String поиск = this.угол != null ? "" : (this.искалВ <= -2305843009213693952L ? ", место ещё не искал" : ", места нет (искал " + искал / 20L + " с назад)");
      String var10000 = this.кратко();
      return var10000 + поиск + "; саженцев в сундуках дома " + String.valueOf(дом == null ? "— (дома нет)" : вСундуках(мир, дом)) + ", с собой " + вМешке(who) + (выключена() ? "; роща выключена (стенд)" : "");
   }

   public String кратко() {
      return this.угол == null ? "рощи нет" : "роща " + this.угол.toShortString() + (this.сажал ? ", сажал" : ", ещё не сажал") + ", срубленных " + this.срубленные.size();
   }

   static record Срубленное(BlockPos низ, AABB рамка, long когда, boolean вРоще, int заходов) {
   }

   static record Лунка(List<BlockPos> где, Item что) {
   }

   static enum Клетка {
      ПУСТО,
      ЗАНЯТО,
      НЕЛЬЗЯ;

      // $FF: synthetic method
      private static Клетка[] $values() {
         return new Клетка[]{ПУСТО, ЗАНЯТО, НЕЛЬЗЯ};
      }
   }
}
