package net.donila.friend.task;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.item.Items;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ClipContext;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.Position;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.phys.HitResult;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.player.Player;


import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Met;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
public final class Постройки {
   static final int ДАЛЬ = 10;
   static final double ВНУТРИ = (double)6.0F;
   static final long ПАУТИНА_РАЗ_В = 2400L;
   public static final double ОТ_СПАВНЕРА = (double)5.0F;
   static final int КАНЬОН_ГЛУБЖЕ = 12;
   static final double ОГРОМНАЯ_ВВЕРХ = (double)10.0F;
   static final long ЛАВА_РАЗ_В = 3600L;
   static final double ТЫ_СДВИНУЛСЯ = 0.3;
   static final int ТЫ_СТОИШЬ = 60;
   private final Set<String> сказано = new HashSet();
   private final Map<Long, String> спавнеры = new HashMap();
   private final Set<Long> темницы = new HashSet();
   private boolean жеодуВидел;
   private long паутинаВ = -4611686018427387904L;
   private long лаваВ = -4611686018427387904L;
   private final Map<Long, BlockPos> вошёл = new HashMap();
   private final Map<Long, TrialSpawnerState> испытания = new HashMap();
   private final Map<Long, VaultState> хранилища = new HashMap();
   private boolean тьма;
   private boolean присев;
   private Обзор обзор;
   private boolean естьВстреча;
   private Vec3 тыБыл;
   private long тыСтоишьС;
   private List<Vec3> линия;
   private double поЛинии;
   private long варденВ;
   private static final Set<UUID> ТРОНУТЫ = Collections.synchronizedSet(new HashSet());
   static final double ЛАВА_ТЫ_БЛИЖЕ = (double)8.0F;
   static final int ОГРОМНАЯ_ШАР = 12;
   static final double ОГРОМНАЯ_ВОЗДУХА = 0.45;
   static final double У_ЖЕОДЫ = (double)6.0F;
   private static final List<Ждём> ЖДЁМ = new ArrayList();

   public Постройки() {
      this.обзор = Обзор.ПУСТО;
      this.варденВ = -4611686018427387904L;
   }

   public boolean естьВстреча() {
      return this.естьВстреча;
   }

   static StructureStart постройка(ServerLevel мир, BlockPos где, ResourceKey<Structure> какая) {
      StructureStart s = мир.structureManager().getStructureWithPieceAt(где, (h) -> h.is(какая));
      return s.isValid() ? s : null;
   }

   static StructureStart постройка(ServerLevel мир, BlockPos где, TagKey<Structure> род) {
      StructureStart s = мир.structureManager().getStructureWithPieceAt(где, род);
      return s.isValid() ? s : null;
   }

   static StructurePiece кусок(StructureStart s, BlockPos где) {
      for(StructurePiece p : s.getPieces()) {
         if (p.getBoundingBox().isInside(где)) {
            return p;
         }
      }

      return null;
   }

   static long ключ(StructureStart s) {
      return s.getChunkPos().toLong();
   }

   public static boolean вТьме(Entity who) {
      return who.level().getBiome(who.blockPosition()).is(Biomes.DEEP_DARK);
   }

   public static float тише(Entity who) {
      return who instanceof BoryaEntity && вТьме(who) ? 0.33333334F : 1.0F;
   }

   public boolean тьма() {
      return this.тьма;
   }

   public boolean присев() {
      return this.присев;
   }

   public void tick(BoryaEntity who) {
      Level var3 = who.level();
      if (var3 instanceof ServerLevel мир) {
         long var6 = мир.getGameTime();
         if (who.tickCount % 10 == 0) {
            boolean была = this.тьма;
            this.тьма = вТьме(who);
            if (была != this.тьма) {
               who.applyDefaultSpeed();
               McFriendFabric.LOGGER.info("Боря: {}", this.тьма ? "вошёл в глубокую тьму" : "вышел из глубокой тьмы");
            }

            this.следитьЗаТобой(who, var6);
            this.отметитьВход(мир, who);
         }

         if (this.тьма) {
            who.eyes().бой(16);
            BlockPos цель = who.цельХода();
            this.присев = цель != null && Vec3.atBottomCenterOf(цель).distanceTo(who.position()) <= (double)6.0F;
         } else {
            this.присев = false;
         }

         this.вестиПоРельсам(who);
         if (who.tickCount % 10 == 0) {
            this.паутина(who, var6);
            this.испытанияИХранилища(мир, who);
            this.факел(мир, who);
         }

         if (who.tickCount % 20 == 0) {
            if (Теснота.подЗемлёй(мир, who.blockPosition()) && ПодЗемлёй.ты(who) != null) {
               this.обзор = this.осмотреть(мир, who);
               this.забытьДальнее(who);
               this.естьВстреча = this.встреча(мир, who) != null;
               if (ПодЗемлёй.свободен(who) && !who.bubble().говорит()) {
                  this.сказатьЧтоВидит(мир, who, var6);
               }
            } else {
               this.обзор = Обзор.ПУСТО;
               this.естьВстреча = false;
            }
         }
      }
   }

   private void следитьЗаТобой(BoryaEntity who, long сейчас) {
      Player ты = ПодЗемлёй.ты(who);
      if (ты == null) {
         this.тыБыл = null;
      } else {
         if (this.тыБыл == null || ты.position().distanceTo(this.тыБыл) > 0.3) {
            this.тыБыл = ты.position();
            this.тыСтоишьС = сейчас;
         }

      }
   }

   public boolean тыСтоишь(BoryaEntity who) {
      return this.тыБыл != null && who.level().getGameTime() - this.тыСтоишьС >= 60L;
   }

   private void отметитьВход(ServerLevel мир, BoryaEntity who) {
      BlockPos ноги = who.blockPosition();

      for(ResourceKey<Structure> какая : List.of(BuiltinStructures.STRONGHOLD, BuiltinStructures.ANCIENT_CITY, BuiltinStructures.TRIAL_CHAMBERS)) {
         StructureStart s = постройка(мир, ноги, какая);
         if (s != null) {
            this.вошёл.putIfAbsent(ключ(s), ноги);
         }
      }

   }

   private boolean внутри(StructureStart s, BoryaEntity who) {
      BlockPos вход = (BlockPos)this.вошёл.get(ключ(s));
      return вход != null && Vec3.atBottomCenterOf(вход).distanceTo(who.position()) >= (double)6.0F;
   }

   private void забытьДальнее(BoryaEntity who) {
      BlockPos я = who.blockPosition();
      this.вошёл.values().removeIf((где) -> где.distSqr(я) > (double)90000.0F);
      this.испытания.keySet().removeIf((к) -> BlockPos.of(к).distSqr(я) > (double)4096.0F);
      this.хранилища.keySet().removeIf((к) -> BlockPos.of(к).distSqr(я) > (double)4096.0F);
   }

   private Обзор осмотреть(ServerLevel мир, BoryaEntity who) {
      BlockPos ц = BlockPos.containing(who.getEyePosition());
      List<BlockPos> спавнеры = new ArrayList();
      List<BlockPos> рельсы = new ArrayList();
      List<BlockPos> подпорки = new ArrayList();
      List<BlockPos> паутина = new ArrayList();
      List<BlockPos> полки = new ArrayList();
      List<BlockPos> рамки = new ArrayList();
      List<BlockPos> крикуны = new ArrayList();
      List<BlockPos> испытания = new ArrayList();
      List<BlockPos> хранилища = new ArrayList();
      List<BlockPos> кристаллы = new ArrayList();
      List<BlockPos> аметист = new ArrayList();
      List<BlockPos> кости = new ArrayList();
      List<BlockPos> обсидиан = new ArrayList();
      List<BlockPos> скалк = new ArrayList();
      List<BlockPos> мох = new ArrayList();
      List<BlockPos> залы = new ArrayList();
      BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos();

      for(int dx = -10; dx <= 10; ++dx) {
         for(int dy = -10; dy <= 10; ++dy) {
            for(int dz = -10; dz <= 10; ++dz) {
               if (dx * dx + dy * dy + dz * dz <= 100) {
                  к.set(ц.getX() + dx, ц.getY() + dy, ц.getZ() + dz);
                  BlockState s = мир.getBlockState(к);
                  if (!s.isAir()) {
                     List<BlockPos> куда = s.is(Blocks.SPAWNER) ? спавнеры : (s.is(BlockTags.RAILS) ? рельсы : (s.is(BlockTags.WOODEN_FENCES) ? подпорки : (s.is(Blocks.COBWEB) ? паутина : (s.is(Blocks.BOOKSHELF) ? полки : (s.is(Blocks.END_PORTAL_FRAME) ? рамки : (s.is(Blocks.SCULK_SHRIEKER) ? крикуны : (s.is(Blocks.TRIAL_SPAWNER) ? испытания : (s.is(Blocks.VAULT) ? хранилища : (кристалл(s) ? кристаллы : (!s.is(Blocks.AMETHYST_BLOCK) && !s.is(Blocks.BUDDING_AMETHYST) ? (s.is(Blocks.BONE_BLOCK) ? кости : (!s.is(Blocks.OBSIDIAN) && !s.is(Blocks.CRYING_OBSIDIAN) ? (!s.is(Blocks.SCULK) && !s.is(Blocks.SCULK_SENSOR) && !s.is(Blocks.SCULK_CATALYST) && !s.is(Blocks.SCULK_VEIN) ? (s.is(Blocks.MOSSY_COBBLESTONE) ? мох : (!s.is(Blocks.DECORATED_POT) && !s.is(Blocks.WAXED_COPPER_BULB) && !s.is(Blocks.WAXED_OXIDIZED_COPPER_BULB) && !s.is(Blocks.WAXED_CHISELED_COPPER) && !s.is(Blocks.CHISELED_TUFF) && !s.is(Blocks.CHISELED_TUFF_BRICKS) ? null : залы)) : скалк) : обсидиан)) : аметист))))))))));
                     if (куда != null) {
                        куда.add(к.immutable());
                     }
                  }
               }
            }
         }
      }

      Vec3 глаза = who.getEyePosition();
      Comparator<BlockPos> ближе = Comparator.comparingDouble((р) -> Vec3.atCenterOf(р).distanceToSqr(глаза));

      for(List<BlockPos> список : List.of(спавнеры, рельсы, подпорки, паутина, полки, рамки, крикуны, испытания, хранилища, кристаллы, аметист, кости, обсидиан, скалк, мох, залы)) {
         список.sort(ближе);
      }

      return new Обзор(спавнеры, рельсы, подпорки, паутина, полки, рамки, крикуны, испытания, хранилища, кристаллы, аметист, кости, обсидиан, скалк, мох, залы);
   }

   public static boolean кристалл(BlockState s) {
      return s.is(Blocks.AMETHYST_CLUSTER) || s.is(Blocks.LARGE_AMETHYST_BUD) || s.is(Blocks.MEDIUM_AMETHYST_BUD) || s.is(Blocks.SMALL_AMETHYST_BUD);
   }

   static List<BlockPos> видные(ServerLevel мир, BoryaEntity who, List<BlockPos> что, int n) {
      List<BlockPos> видно = new ArrayList();
      Vec3 глаза = who.getEyePosition();

      for(BlockPos р : что) {
         if (видно(мир, who, глаза, р)) {
            видно.add(р);
            if (видно.size() >= n) {
               break;
            }
         }
      }

      return видно;
   }

   static boolean видно(Level мир, Entity who, Vec3 глаза, BlockPos к) {
      BlockHitResult удар = мир.clip(new ClipContext(глаза, Vec3.atCenterOf(к), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, who));
      return удар.getType() == HitResult.Type.MISS || удар.getBlockPos().equals(к);
   }

   ПодЗемлёй.Встреча встреча(ServerLevel мир, BoryaEntity who) {
      BlockPos ноги = who.blockPosition();
      Met met = who.met();
      StructureStart город = постройка(мир, ноги, BuiltinStructures.ANCIENT_CITY);
      if (город != null && met.встреч(Lines.ШАХТА_ГОРОД) == 0 && this.внутри(город, who)) {
         return первая(Lines.ШАХТА_ГОРОД);
      } else if (город == null && this.тьма && met.встреч(Lines.ШАХТА_ТЬМА) == 0) {
         return первая(Lines.ШАХТА_ТЬМА);
      } else {
         StructureStart крепость = постройка(мир, ноги, BuiltinStructures.STRONGHOLD);
         if (крепость != null && met.встреч(Lines.ШАХТА_КРЕПОСТЬ) == 0 && this.внутри(крепость, who)) {
            return первая(Lines.ШАХТА_КРЕПОСТЬ);
         } else {
            StructureStart залы = постройка(мир, ноги, BuiltinStructures.TRIAL_CHAMBERS);
            if (залы != null && met.встреч(Lines.ШАХТА_ЗАЛЫ) == 0 && this.внутри(залы, who)) {
               return первая(Lines.ШАХТА_ЗАЛЫ);
            } else {
               StructureStart шахта = постройка(мир, ноги, StructureTags.MINESHAFT);
               if (шахта != null && met.встреч(Lines.ШАХТА_ЗАБРОШЕННАЯ) == 0 && !this.цели(мир, who, Lines.ШАХТА_ЗАБРОШЕННАЯ).isEmpty()) {
                  return первая(Lines.ШАХТА_ЗАБРОШЕННАЯ);
               } else if (met.встреч(Lines.ШАХТА_ТЕМНИЦА) == 0 && this.темницаЧиста(мир, who) != null) {
                  return первая(Lines.ШАХТА_ТЕМНИЦА);
               } else if (!this.жеодуВидел && met.встреч(Lines.ШАХТА_ЖЕОДА) == 0 && вЖеоде(мир, who) && видные(мир, who, вместе(this.обзор.кристаллы(), this.обзор.аметист()), 4).size() >= 4) {
                  return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, Lines.ШАХТА_ЖЕОДА, "общее", (Entity)null, Set.of("первый взгляд"), Set.of("первый взгляд"));
               } else if (met.встреч(Lines.ШАХТА_КОСТИ) == 0 && видные(мир, who, this.обзор.кости(), 2).size() >= 2) {
                  return первая(Lines.ШАХТА_КОСТИ);
               } else if (met.встреч(Lines.ШАХТА_КАНЬОН) == 0 && каньон(мир, who) != null) {
                  return первая(Lines.ШАХТА_КАНЬОН);
               } else if (met.встреч(Lines.ШАХТА_ОГРОМНАЯ) == 0 && город == null && !this.тьма && крепость == null && залы == null && огромная(мир, who)) {
                  return первая(Lines.ШАХТА_ОГРОМНАЯ);
               } else {
                  Entity тележка = this.тележка(мир, who);
                  if (тележка == null) {
                     return null;
                  } else {
                     StructureStart её = постройка(мир, тележка.blockPosition(), StructureTags.MINESHAFT);
                     boolean снова = её != null && this.сказано.contains("m:" + ключ(её));
                     return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.СТОЯ, Lines.ШАХТА_ТЕЛЕЖКА, "общее", тележка, снова ? Set.of("снова") : Set.of(), Set.of());
                  }
               }
            }
         }
      }
   }

   private static ПодЗемлёй.Встреча первая(ResourceLocation вид) {
      return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, вид, "общее", (Entity)null);
   }

   private static List<BlockPos> вместе(List<BlockPos> а, List<BlockPos> б) {
      List<BlockPos> всё = new ArrayList(а);
      всё.addAll(б);
      return всё;
   }

   void начато(BoryaEntity who, ПодЗемлёй.Встреча в) {
      if (Lines.ШАХТА_ТЕЛЕЖКА.equals(в.вид()) && в.моб() != null) {
         Level var4 = who.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var4;
            this.сказано.add("c:" + String.valueOf(в.моб().getUUID()));
            StructureStart её = постройка(мир, в.моб().blockPosition(), StructureTags.MINESHAFT);
            if (её != null) {
               this.сказано.add("m:" + ключ(её));
            }
         }
      }

   }

   boolean засчитать(BoryaEntity who, ResourceLocation вид) {
      if (Lines.ШАХТА_ЖЕОДА.equals(вид)) {
         this.жеодуВидел = true;
         return true;
      } else {
         if (Lines.ШАХТА_ГОРОД.equals(вид)) {
            who.met().встретил(Lines.ШАХТА_ТЬМА);
         }

         return false;
      }
   }

   List<Vec3> цели(ServerLevel мир, BoryaEntity who, ResourceLocation вид) {
      List<BlockPos> что;
      if (Lines.ШАХТА_ЗАБРОШЕННАЯ.equals(вид)) {
         List<BlockPos> р = видные(мир, who, this.обзор.рельсы(), 2);
         List<BlockPos> п = видные(мир, who, this.обзор.подпорки(), 2);
         List<BlockPos> в = видные(мир, who, this.обзор.паутина(), 2);
         что = new ArrayList();

         for(int i = 0; i < 2; ++i) {
            for(List<BlockPos> из : List.of(р, п, в)) {
               if (i < из.size()) {
                  что.add((BlockPos)из.get(i));
               }
            }
         }
      } else if (Lines.ШАХТА_ЖЕОДА.equals(вид)) {
         что = видные(мир, who, вместе(this.обзор.кристаллы(), this.обзор.аметист()), 4);
      } else if (Lines.ШАХТА_КОСТИ.equals(вид)) {
         что = видные(мир, who, this.обзор.кости(), 4);
      } else if (Lines.ШАХТА_ТЕМНИЦА.equals(вид)) {
         что = видные(мир, who, this.обзор.мох(), 4);
      } else if (Lines.ШАХТА_ЗАЛЫ.equals(вид)) {
         что = видные(мир, who, вместе(this.обзор.залы(), this.обзор.испытания()), 4);
      } else {
         if (!Lines.ШАХТА_ГОРОД.equals(вид) && !Lines.ШАХТА_ТЬМА.equals(вид)) {
            if (Lines.ШАХТА_КАНЬОН.equals(вид)) {
               BlockPos дно = каньон(мир, who);
               return дно == null ? List.of() : List.of(Vec3.atCenterOf(дно));
            }

            return List.of();
         }

         что = видные(мир, who, вместе(this.обзор.скалк(), this.обзор.крикуны()), 4);
      }

      List<Vec3> точки = new ArrayList();

      for(BlockPos р : что) {
         точки.add(Vec3.atCenterOf(р));
      }

      return List.copyOf(точки);
   }

   List<Vec3> рельсы(ServerLevel мир, BoryaEntity who) {
      List<Vec3> точки = new ArrayList();

      for(BlockPos р : видные(мир, who, this.обзор.рельсы(), 3)) {
         точки.add(Vec3.atBottomCenterOf(р).add((double)0.0F, 0.1, (double)0.0F));
      }

      return точки;
   }

   private Entity тележка(ServerLevel мир, BoryaEntity who) {
      Entity ближняя = null;
      double ближе = Double.MAX_VALUE;

      for(AbstractMinecartContainer т : мир.getEntitiesOfClass(AbstractMinecartContainer.class, who.getBoundingBox().inflate((double)12.0F), (тx) -> тx.isAlive() && тx.getType() == EntityType.CHEST_MINECART)) {
         double даль = т.distanceToSqr(who);
         if (!(даль >= ближе) && !(даль > (double)144.0F) && т.getLootTable() != null && !ТРОНУТЫ.contains(т.getUUID()) && !this.сказано.contains("c:" + String.valueOf(т.getUUID())) && ПодЗемлёй.видноЕго(мир, who, т)) {
            ближе = даль;
            ближняя = т;
         }
      }

      return ближняя;
   }

   private BlockPos темницаЧиста(ServerLevel мир, BoryaEntity who) {
      for(long к : this.темницы) {
         BlockPos где = BlockPos.of(к);
         if (!(где.distSqr(who.blockPosition()) > (double)100.0F) && !мир.getBlockState(где).is(Blocks.SPAWNER) && видно(мир, who, who.getEyePosition(), где) && мир.getEntitiesOfClass(Mob.class, (new AABB(где)).inflate((double)10.0F), (м) -> м.isAlive() && м instanceof Enemy).isEmpty()) {
            return где;
         }
      }

      return null;
   }

   static BlockPos каньон(ServerLevel мир, BoryaEntity who) {
      return who.onGround() ? каньон(мир, who.blockPosition()) : null;
   }

   public static BlockPos каньон(ServerLevel мир, BlockPos ноги) {
      BlockPos ближнееДно = обрыв(мир, ноги);
      if (ближнееДно == null) {
         return null;
      } else {
         double sx = (double)0.0F;
         double sz = (double)0.0F;
         double sxx = (double)0.0F;
         double szz = (double)0.0F;
         double sxz = (double)0.0F;
         int n = 0;

         for(int dx = -12; dx <= 12; ++dx) {
            for(int dz = -12; dz <= 12; ++dz) {
               if (dx * dx + dz * dz <= 144 && дно(мир, ноги.getX() + dx, ноги.getY(), ноги.getZ() + dz) != null) {
                  ++n;
                  sx += (double)dx;
                  sz += (double)dz;
                  sxx += (double)(dx * dx);
                  szz += (double)(dz * dz);
                  sxz += (double)(dx * dz);
               }
            }
         }

         if (n < 12) {
            return null;
         } else {
            double mx = sx / (double)n;
            double mz = sz / (double)n;
            double a = sxx / (double)n - mx * mx;
            double c = szz / (double)n - mz * mz;
            double b = sxz / (double)n - mx * mz;
            double след = a + c;
            double корень = Math.sqrt(Math.max((double)0.0F, (a - c) * (a - c) / (double)4.0F + b * b));
            double l1 = след / (double)2.0F + корень;
            double l2 = след / (double)2.0F - корень;
            if (!(l2 > (double)9.0F) && !(l1 < (double)4.0F * Math.max(l2, (double)0.25F))) {
               return ближнееДно;
            } else {
               return null;
            }
         }
      }
   }

   public static BlockPos обрыв(ServerLevel мир, BlockPos ноги) {
      for(int dx = -2; dx <= 2; ++dx) {
         for(int dz = -2; dz <= 2; ++dz) {
            BlockPos дно = дно(мир, ноги.getX() + dx, ноги.getY(), ноги.getZ() + dz);
            if (дно != null) {
               return дно;
            }
         }
      }

      return null;
   }

   static BlockPos дно(ServerLevel мир, int x, int y, int z) {
      BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos(x, y - 1, z);
      int пусто = 0;

      while(пусто < 64 && к.getY() > мир.getMinBuildHeight()) {
         BlockState s = мир.getBlockState(к);
         if (!s.getCollisionShape(мир, к).isEmpty() || !s.getFluidState().isEmpty()) {
            break;
         }

         ++пусто;
         к.move(0, -1, 0);
      }

      return пусто >= 12 ? к.immutable() : null;
   }

   private static BlockPos лаваВнизу(ServerLevel мир, BoryaEntity who) {
      return лаваВнизу(мир, who.blockPosition(), who.getEyePosition(), who);
   }

   private static BlockPos лаваВнизу(ServerLevel мир, BlockPos ноги, Vec3 глаза, Entity кто) {
      for(int dx = -6; dx <= 6; ++dx) {
         for(int dz = -6; dz <= 6; ++dz) {
            BlockPos дно = дно(мир, ноги.getX() + dx, ноги.getY(), ноги.getZ() + dz);
            if (дно != null && мир.getFluidState(дно).is(FluidTags.LAVA)) {
               Vec3 верх = Vec3.atCenterOf(дно).add((double)0.0F, 0.6, (double)0.0F);
               if (мир.clip(new ClipContext(глаза, верх, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, кто)).getType() == HitResult.Type.MISS) {
                  return дно;
               }
            }
         }
      }

      return null;
   }

   static boolean огромная(ServerLevel мир, BoryaEntity who) {
      return огромная(мир, who.getEyePosition(), who);
   }

   public static boolean огромная(ServerLevel мир, Vec3 глаза, Entity who) {
      if (луч(мир, who, глаза, new Vec3((double)0.0F, (double)1.0F, (double)0.0F), (double)40.0F) < (double)10.0F) {
         return false;
      } else {
         BlockPos ц = BlockPos.containing(глаза);
         BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos();
         int всего = 0;
         int воздуха = 0;
         int r = 12;

         for(int dx = -r; dx <= r; dx += 2) {
            for(int dy = -r; dy <= r; dy += 2) {
               for(int dz = -r; dz <= r; dz += 2) {
                  if (dx * dx + dy * dy + dz * dz <= r * r) {
                     ++всего;
                     к.set(ц.getX() + dx, ц.getY() + dy, ц.getZ() + dz);
                     if (мир.getBlockState(к).isAir()) {
                        ++воздуха;
                     }
                  }
               }
            }
         }

         return (double)воздуха >= (double)всего * 0.45;
      }
   }

   private static double луч(ServerLevel мир, Entity who, Vec3 от, Vec3 куда, double даль) {
      BlockHitResult удар = мир.clip(new ClipContext(от, от.add(куда.scale(даль)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, who == null ? CollisionContext.empty() : CollisionContext.of(who)));
      return удар.getType() == HitResult.Type.MISS ? даль : удар.getLocation().distanceTo(от);
   }

   private void сказатьЧтоВидит(ServerLevel мир, BoryaEntity who, long сейчас) {
      for(BlockPos где : видные(мир, who, this.обзор.спавнеры(), 3)) {
         String чей = чейСпавнер(мир, где);
         this.спавнеры.putIfAbsent(где.asLong(), чей == null ? "" : чей);
         if (темничный(чей) && постройка(мир, где, StructureTags.MINESHAFT) == null && постройка(мир, где, BuiltinStructures.STRONGHOLD) == null && постройка(мир, где, BuiltinStructures.TRIAL_CHAMBERS) == null) {
            this.темницы.add(где.asLong());
         }

         if (this.сказано.add("s:" + где.asLong()) && this.проСпавнер(who, где, чей)) {
            return;
         }
      }

      StructureStart шахта = постройка(мир, who.blockPosition(), StructureTags.MINESHAFT);
      if (шахта != null && who.met().встреч(Lines.ШАХТА_ЗАБРОШЕННАЯ) > 0 && !this.сказано.contains("r:" + ключ(шахта))) {
         List<Vec3> линия = this.линияРельсов(мир, who);
         if (линия.size() >= 4) {
            this.линия = линия;
            this.поЛинии = (double)0.0F;
            who.смотретьПокаГоворит((Vec3)линия.get(0), this);
            if (Remark.сказать(who, Lines.ШАХТА_РЕЛЬСЫ, this)) {
               this.сказано.add("r:" + ключ(шахта));
               McFriendFabric.LOGGER.info("Боря: рельсы — гляжу вдоль, {} точек, от {}", линия.size(), BlockPos.containing((Position)линия.get(0)).toShortString());
               return;
            }

            this.линия = null;
         }
      }

      StructureStart крепость = постройка(мир, who.blockPosition(), BuiltinStructures.STRONGHOLD);
      if (крепость != null) {
         StructurePiece кусок = кусок(крепость, who.blockPosition());
         if (кусок != null && кусок.getType() == StructurePieceType.STRONGHOLD_LIBRARY) {
            String ключ = "l:" + кусок.getBoundingBox().getCenter().asLong();
            List<BlockPos> полки = видные(мир, who, this.обзор.полки(), 5);
            if (полки.size() >= 5 && !this.сказано.contains(ключ)) {
               who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)полки.get(0)), this);
               if (Remark.сказать(who, Lines.ШАХТА_БИБЛИОТЕКА, this)) {
                  this.сказано.add(ключ);
                  return;
               }
            }
         }
      }

      List<BlockPos> рамки = видные(мир, who, this.обзор.рамки(), 12);
      if (рамки.size() >= 2) {
         BlockPos первая = (BlockPos)рамки.get(0);
         StructureStart её = постройка(мир, первая, BuiltinStructures.STRONGHOLD);
         long var10000 = её != null ? ключ(её) : первая.asLong();
         String ключ = "f:" + var10000;
         if (!this.сказано.contains(ключ)) {
            who.смотретьПокаГоворит(середина(рамки), this);
            if (Remark.сказать(who, Lines.ШАХТА_РАМКА, this)) {
               this.сказано.add(ключ);
               return;
            }
         }
      }

      if (who.met().встреч(Lines.ШАХТА_КРИКУН) == 0) {
         List<BlockPos> крикун = видные(мир, who, this.обзор.крикуны(), 1);
         if (!крикун.isEmpty()) {
            who.смотретьПокаГоворит(Vec3.atCenterOf((Vec3i)крикун.get(0)), this);
            if (Remark.сказать(who, Lines.ШАХТА_КРИКУН, this)) {
               who.met().встретил(Lines.ШАХТА_КРИКУН);
               return;
            }
         }
      }

      for(BlockPos камень : видные(мир, who, this.обзор.обсидиан(), 3)) {
         StructureStart портал = постройка(мир, камень, StructureTags.RUINED_PORTAL);
         if (портал != null && !this.сказано.contains("p:" + ключ(портал))) {
            who.смотретьПокаГоворит(Vec3.atCenterOf(камень), this);
            if (Remark.сказать(who, Lines.ШАХТА_РАЗРУШЕННЫЙ_ПОРТАЛ, this)) {
               this.сказано.add("p:" + ключ(портал));
               return;
            }
         }
      }

      Player тыЛава = ПодЗемлёй.ты(who);
      if (сейчас - this.лаваВ >= 3600L && тыЛава != null && (double)тыЛава.distanceTo(who) <= (double)8.0F && тыЛава.onGround() && обрыв(мир, тыЛава.blockPosition()) != null) {
         BlockPos лава = лаваВнизу(мир, тыЛава.blockPosition(), тыЛава.getEyePosition(), тыЛава);
         if (лава == null) {
            лава = лаваВнизу(мир, who.blockPosition(), who.getEyePosition(), who);
         }

         if (лава != null) {
            who.смотретьПокаГоворит(Vec3.atCenterOf(лава), this);
            if (Remark.сказать(who, Lines.ШАХТА_КАНЬОН_ЛАВА, this)) {
               this.лаваВ = сейчас;
            }
         }
      }

   }

   private static Vec3 середина(List<BlockPos> что) {
      double x = (double)0.0F;
      double y = (double)0.0F;
      double z = (double)0.0F;

      for(BlockPos р : что) {
         x += (double)р.getX() + (double)0.5F;
         y += (double)р.getY() + (double)0.5F;
         z += (double)р.getZ() + (double)0.5F;
      }

      return new Vec3(x / (double)что.size(), y / (double)что.size(), z / (double)что.size());
   }

   public static String чейСпавнер(Level мир, BlockPos где) {
      BlockEntity var3 = мир.getBlockEntity(где);
      if (var3 instanceof SpawnerBlockEntity с) {
         return чей(с);
      } else {
         return null;
      }
   }

   static String чей(SpawnerBlockEntity с) {
      CompoundTag т = с.getSpawner().save(new CompoundTag());
      String id = т.getCompound("SpawnData").getCompound("entity").getString("id");
      return id.isEmpty() ? null : id;
   }

   static boolean темничный(String чей) {
      return "minecraft:zombie".equals(чей) || "minecraft:skeleton".equals(чей) || "minecraft:spider".equals(чей);
   }

   private boolean проСпавнер(BoryaEntity who, BlockPos где, String чей) {
      String var10000;
      if (чей == null) {
         var10000 = null;
      } else {
         switch (чей) {
            case "minecraft:zombie" -> var10000 = "зомби";
            case "minecraft:skeleton" -> var10000 = "скелет";
            case "minecraft:spider" -> var10000 = "паук";
            default -> var10000 = null;
         }
      }

      String метка = var10000;
      who.смотретьПокаГоворит(Vec3.atCenterOf(где), this);
      boolean сказал = "minecraft:cave_spider".equals(чей) ? Remark.сказать(who, Lines.ШАХТА_СПАВНЕР_ПАУКОВ, this) : метка != null && Remark.сказать(who, Lines.ШАХТА_СПАВНЕР, this, Set.of(метка), Set.of(метка));
      McFriendFabric.LOGGER.info("Боря: спавнер {} ({}) — {}", new Object[]{где.toShortString(), чей, сказал ? "сказал" : "фраз нет, молчу"});
      return сказал;
   }

   private void факел(ServerLevel мир, BoryaEntity who) {
      if (who.met().встреч(Lines.ШАХТА_ФАКЕЛ) <= 0 && ПодЗемлёй.ты(who) != null) {
         BlockPos лезут = this.лезут(мир, who);
         if (лезут != null) {
            who.смотретьПокаГоворит(Vec3.atCenterOf(лезут), this);
            if (Remark.сказать(who, Lines.ШАХТА_ФАКЕЛ, this)) {
               who.met().встретил(Lines.ШАХТА_ФАКЕЛ);
               McFriendFabric.LOGGER.info("Боря: из спавнера {} лезут — про факел", лезут.toShortString());
            }

         }
      }
   }

   private BlockPos лезут(ServerLevel мир, BoryaEntity who) {
      for(Map.Entry<Long, String> е : this.спавнеры.entrySet()) {
         BlockPos где = BlockPos.of((Long)е.getKey());
         if (!(где.distSqr(who.blockPosition()) > (double)256.0F) && мир.getBlockState(где).is(Blocks.SPAWNER) && !мир.getEntitiesOfClass(Mob.class, (new AABB(где)).inflate((double)4.0F), (м) -> м.isAlive() && м instanceof Enemy && м.tickCount < 60).isEmpty()) {
            return где;
         }
      }

      return null;
   }

   private List<Vec3> линияРельсов(ServerLevel мир, BoryaEntity who) {
      List<BlockPos> видно = видные(мир, who, this.обзор.рельсы(), 1);
      if (видно.isEmpty()) {
         return List.of();
      } else {
         List<BlockPos> путь = new ArrayList();
         Set<BlockPos> было = new HashSet();
         BlockPos сейчас = (BlockPos)видно.get(0);

         BlockPos дальше;
         for(Vec3 глаза = who.getEyePosition(); сейчас != null && путь.size() < 16; сейчас = дальше) {
            путь.add(сейчас);
            было.add(сейчас);
            дальше = null;
            double дальшеОт = (double)-1.0F;

            for(Direction d : Direction.Plane.HORIZONTAL) {
               for(int dy = -1; dy <= 1; ++dy) {
                  BlockPos р = сейчас.relative(d).above(dy);
                  if (!было.contains(р) && мир.getBlockState(р).is(BlockTags.RAILS) && видно(мир, who, глаза, р)) {
                     double от = Vec3.atCenterOf(р).distanceToSqr(глаза);
                     if (от > дальшеОт) {
                        дальшеОт = от;
                        дальше = р;
                     }
                  }
               }
            }
         }

         List<Vec3> точки = new ArrayList();

         for(BlockPos р : путь) {
            точки.add(Vec3.atBottomCenterOf(р).add((double)0.0F, 0.1, (double)0.0F));
         }

         return точки;
      }
   }

   private void вестиПоРельсам(BoryaEntity who) {
      if (this.линия != null) {
         if (!who.bubble().моя(this) && who.bubble().чья() != this) {
            this.линия = null;
         } else if (who.bubble().чья() == this) {
            this.поЛинии += (double)0.125F;
            int n = this.линия.size();
            double круг = (double)(n - 1) * (double)2.0F;
            double т = this.поЛинии % круг;
            double где = т <= (double)(n - 1) ? т : круг - т;
            int i = (int)Math.floor(где);
            Vec3 а = (Vec3)this.линия.get(Math.min(i, n - 1));
            Vec3 б = (Vec3)this.линия.get(Math.min(i + 1, n - 1));
            who.смотретьДальше(а.lerp(б, где - (double)i), this);
         }
      }
   }

   private void паутина(BoryaEntity who, long сейчас) {
      if (сейчас - this.паутинаВ >= 2400L && ПодЗемлёй.ты(who) != null) {
         BlockPos ноги = who.blockPosition();
         if (who.level().getBlockState(ноги).is(Blocks.COBWEB) || who.level().getBlockState(ноги.above()).is(Blocks.COBWEB)) {
            if (Remark.сказать(who, Lines.ШАХТА_ПАУТИНА, this)) {
               this.паутинаВ = сейчас;
               McFriendFabric.LOGGER.info("Боря: застрял в паутине");
            }

         }
      }
   }

   private void испытанияИХранилища(ServerLevel мир, BoryaEntity who) {
      if (ПодЗемлёй.ты(who) != null) {
         for(BlockPos где : this.обзор.испытания()) {
            BlockState s = мир.getBlockState(где);
            if (s.is(Blocks.TRIAL_SPAWNER)) {
               TrialSpawnerState стало = (TrialSpawnerState)s.getValue(TrialSpawnerBlock.STATE);
               TrialSpawnerState было = (TrialSpawnerState)this.испытания.put(где.asLong(), стало);
               if (было != стало && стало == TrialSpawnerState.ACTIVE) {
                  who.смотретьПокаГоворит(Vec3.atCenterOf(где), this);
                  Remark.сказать(who, Lines.ШАХТА_ИСПЫТАНИЕ, this);
                  McFriendFabric.LOGGER.info("Боря: испытательный спавнер {} ожил", где.toShortString());
                  return;
               }
            }
         }

         for(BlockPos где : this.обзор.хранилища()) {
            BlockState s = мир.getBlockState(где);
            if (s.is(Blocks.VAULT)) {
               VaultState стало = (VaultState)s.getValue(VaultBlock.STATE);
               VaultState было = (VaultState)this.хранилища.put(где.asLong(), стало);
               if (было != null && было != стало && стало == VaultState.UNLOCKING) {
                  who.смотретьПокаГоворит(Vec3.atCenterOf(где), this);
                  Remark.сказать(who, Lines.ШАХТА_ХРАНИЛИЩЕ, this);
                  McFriendFabric.LOGGER.info("Боря: хранилище {} открылось ключом", где.toShortString());
                  return;
               }
            }
         }

      }
   }

   public boolean звенеть(BoryaEntity who) {
      if (this.жеодуВидел && who.met().встреч(Lines.ШАХТА_ЖЕОДА) <= 0 && who.onGround()) {
         BlockState под = who.level().getBlockState(who.blockPosition().below());
         return под.is(Blocks.AMETHYST_BLOCK) || под.is(Blocks.BUDDING_AMETHYST);
      } else {
         return false;
      }
   }

   public boolean играть(BoryaEntity who) {
      boolean var10000;
      if (who.met().встреч(Lines.ШАХТА_ЖЕОДА) > 0 && this.тыУЖеоды(who) && !this.обзор.кристаллы().isEmpty()) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            if (!видные(мир, who, this.обзор.кристаллы(), 1).isEmpty()) {
               var10000 = true;
               return var10000;
            }
         }
      }

      var10000 = false;
      return var10000;
   }

   public boolean тыУЖеоды(BoryaEntity who) {
      Player ты = ПодЗемлёй.ты(who);
      if (ты == null) {
         return false;
      } else {
         for(List<BlockPos> что : List.of(this.обзор.кристаллы(), this.обзор.аметист())) {
            for(BlockPos к : что) {
               if (Vec3.atCenterOf(к).distanceTo(ты.position()) <= (double)6.0F) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   static boolean вЖеоде(ServerLevel мир, BoryaEntity who) {
      BlockPos ноги = who.blockPosition();
      if (!блокЖеоды(мир.getBlockState(ноги.below())) && !блокЖеоды(мир.getBlockState(ноги))) {
         BlockPos голова = ноги.above();
         int стен = 0;

         for(Direction d : Direction.values()) {
            for(int i = 1; i <= 5; ++i) {
               BlockState s = мир.getBlockState(голова.relative(d, i));
               if (!s.isAir()) {
                  if (блокЖеоды(s)) {
                     ++стен;
                  }
                  break;
               }
            }
         }

         return стен >= 4;
      } else {
         return true;
      }
   }

   static boolean блокЖеоды(BlockState s) {
      return s.is(Blocks.AMETHYST_BLOCK) || s.is(Blocks.BUDDING_AMETHYST) || s.is(Blocks.CALCITE) || s.is(Blocks.SMOOTH_BASALT) || кристалл(s);
   }

   public List<BlockPos> кристаллы(BoryaEntity who) {
      Level var3 = who.level();
      List var10000;
      if (var3 instanceof ServerLevel мир) {
         var10000 = видные(мир, who, this.обзор.кристаллы(), 6);
      } else {
         var10000 = List.of();
      }

      return var10000;
   }

   public List<BlockPos> аметист() {
      return this.обзор.аметист();
   }

   public static boolean заметил(BoryaEntity who, Mob м, Object чья) {
      ResourceLocation вид = м instanceof Slime && !(м instanceof MagmaCube) ? Lines.ШАХТА_СЛИЗЕНЬ : (м.getType() == EntityType.BREEZE ? Lines.ШАХТА_БРИЗ : (м.getType() == EntityType.WARDEN ? Lines.ШАХТА_ВАРДЕН : null));
      if (вид == null) {
         return false;
      } else {
         long сейчас = who.level().getGameTime();
         if (Lines.ШАХТА_ВАРДЕН.equals(вид)) {
            if (сейчас - who.постройки().варденВ >= 200L && Remark.сказать(who, вид, чья)) {
               who.постройки().варденВ = сейчас;
               McFriendFabric.LOGGER.info("Боря: Варден — «уходим»");
            }

            who.подЗемлёй().сказалПро(м);
            return true;
         } else if (who.met().встреч(вид) > 0) {
            return false;
         } else if (Remark.сказать(who, вид, (Object)null)) {
            who.met().встретил(вид);
            who.подЗемлёй().сказалПро(м);
            McFriendFabric.LOGGER.info("Боря: {} впервые", вид.getPath());
            return true;
         } else {
            return false;
         }
      }
   }

   void спавнерСломан(BoryaEntity who, BlockPos где, String чей) {
      this.спавнеры.remove(где.asLong());
      Level var5 = who.level();
      if (var5 instanceof ServerLevel мир) {
         if (темничный(чей) && постройка(мир, где, StructureTags.MINESHAFT) == null && постройка(мир, где, BuiltinStructures.STRONGHOLD) == null) {
            this.темницы.add(где.asLong());
         }
      }

      if (ПодЗемлёй.ты(who) != null && Remark.сказать(who, Lines.ШАХТА_СПАВНЕР_СЛОМАН, this)) {
         McFriendFabric.LOGGER.info("Боря: ты сломал спавнер {} ({}) — рад", где.toShortString(), чей);
      }

   }

   void чешуйница(BoryaEntity who) {
      if (who.met().встреч(Lines.ШАХТА_ЧЕШУЙНИЦА) == 0 && ПодЗемлёй.ты(who) != null && Remark.сказать(who, Lines.ШАХТА_ЧЕШУЙНИЦА, this)) {
         who.met().встретил(Lines.ШАХТА_ЧЕШУЙНИЦА);
         McFriendFabric.LOGGER.info("Боря: чешуйница из камня в крепости");
      }

   }

   void портал(BoryaEntity who, boolean край, BlockPos где) {
      if (ПодЗемлёй.ты(who) != null) {
         who.смотретьПокаГоворит(Vec3.atCenterOf(где), this);
         boolean дом = who.дом().дом() != null;
         boolean сказал = край ? Remark.сказать(who, Lines.ШАХТА_ПОРТАЛ_КРАЙ, this, дом ? Set.of("дом") : Set.of()) : Remark.сказать(who, Lines.ШАХТА_ПОРТАЛ_АД, this);
         McFriendFabric.LOGGER.info("Боря: портал {} открылся у {} — {}", new Object[]{край ? "в Край" : "в ад", где.toShortString(), сказал ? "сказал" : "не сказал"});
      }
   }

   public static void подключить() {
      PlayerBlockBreakEvents.AFTER.register((PlayerBlockBreakEvents.After)(мир, ты, где, что, блок) -> {
         if (мир instanceof ServerLevel сервер) {
            if (!ты.isSpectator()) {
               if (что.is(Blocks.SPAWNER)) {
                  String var10000;
                  if (блок instanceof SpawnerBlockEntity) {
                     SpawnerBlockEntity с = (SpawnerBlockEntity)блок;
                     var10000 = чей(с);
                  } else {
                     var10000 = null;
                  }

                  String чей = var10000;

                  for(BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, (new AABB(где)).inflate((double)24.0F))) {
                     боря.постройки().спавнерСломан(боря, где, чей);
                  }
               }

               if (что.getBlock() instanceof InfestedBlock && постройка(сервер, где, BuiltinStructures.STRONGHOLD) != null) {
                  for(BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, (new AABB(где)).inflate((double)16.0F))) {
                     боря.постройки().чешуйница(боря);
                  }
               }

               return;
            }
         }

      });
      UseBlockCallback.EVENT.register((UseBlockCallback)(ты, мир, рука, удар) -> {
         if (!мир.isClientSide && мир instanceof ServerLevel сервер) {
            if (!ты.isSpectator()) {
               ItemStack вРуке = ты.getItemInHand(рука);
               BlockPos где = удар.getBlockPos();
               BlockState s = мир.getBlockState(где);
               if (s.is(Blocks.END_PORTAL_FRAME) && вРуке.is(Items.ENDER_EYE) && !(Boolean)s.getValue(EndPortalFrameBlock.HAS_EYE)) {
                  ЖДЁМ.add(new Ждём(сервер, где, true, сервер.getGameTime() + 5L));
               } else if (вРуке.is(Items.FLINT_AND_STEEL) || вРуке.is(Items.FIRE_CHARGE)) {
                  ЖДЁМ.add(new Ждём(сервер, где.relative(удар.getDirection()), false, сервер.getGameTime() + 5L));
               }

               return InteractionResult.PASS;
            }
         }

         return InteractionResult.PASS;
      });
      UseEntityCallback.EVENT.register((UseEntityCallback)(ты, мир, рука, кто, удар) -> {
         if (!мир.isClientSide && кто.getType() == EntityType.CHEST_MINECART) {
            ТРОНУТЫ.add(кто.getUUID());
         }

         return InteractionResult.PASS;
      });
      AttackEntityCallback.EVENT.register((AttackEntityCallback)(ты, мир, рука, кто, удар) -> {
         if (!мир.isClientSide && кто.getType() == EntityType.CHEST_MINECART) {
            ТРОНУТЫ.add(кто.getUUID());
         }

         return InteractionResult.PASS;
      });
      ServerTickEvents.END_SERVER_TICK.register((ServerTickEvents.EndTick)(сервер) -> {
         if (!ЖДЁМ.isEmpty()) {
            for(Ждём ж : List.copyOf(ЖДЁМ)) {
               BlockPos портал = найтиПортал(ж.мир(), ж.где(), ж.край());
               if (портал != null) {
                  ЖДЁМ.remove(ж);

                  for(BoryaEntity боря : ж.мир().getEntitiesOfClass(BoryaEntity.class, (new AABB(портал)).inflate((double)32.0F))) {
                     боря.постройки().портал(боря, ж.край(), портал);
                  }
               } else if (ж.мир().getGameTime() > ж.до()) {
                  ЖДЁМ.remove(ж);
               }
            }

         }
      });
   }

   private static BlockPos найтиПортал(ServerLevel мир, BlockPos где, boolean край) {
      int r = край ? 3 : 2;
      Iterator var4 = BlockPos.betweenClosed(где.offset(-r, -r, -r), где.offset(r, r, r)).iterator();

      BlockPos р;
      while(true) {
         if (!var4.hasNext()) {
            return null;
         }

         р = (BlockPos)var4.next();
         BlockState s = мир.getBlockState(р);
         if (край) {
            if (s.is(Blocks.END_PORTAL)) {
               break;
            }
         } else if (s.is(Blocks.NETHER_PORTAL)) {
            break;
         }
      }

      return р.immutable();
   }

   public static boolean уСпавнера(BoryaEntity who, BlockPos место) {
      for(long к : who.постройки().спавнеры.keySet()) {
         BlockPos где = BlockPos.of(к);
         if (Vec3.atCenterOf(где).distanceTo(Vec3.atBottomCenterOf(место)) < (double)5.0F && who.level().getBlockState(где).is(Blocks.SPAWNER)) {
            return true;
         }
      }

      return false;
   }

   public void save(CompoundTag tag) {
      CompoundTag моё = new CompoundTag();
      ListTag сказано = new ListTag();

      for(String с : this.сказано) {
         сказано.add(StringTag.valueOf(с));
      }

      моё.put("сказано", сказано);
      ListTag спавнеры = new ListTag();

      for(Map.Entry<Long, String> е : this.спавнеры.entrySet()) {
         CompoundTag с = new CompoundTag();
         с.putLong("где", (Long)е.getKey());
         с.putString("чей", (String)е.getValue());
         спавнеры.add(с);
      }

      моё.put("спавнеры", спавнеры);
      моё.putLongArray("темницы", this.темницы.stream().mapToLong(Long::longValue).toArray());
      моё.putBoolean("жеодуВидел", this.жеодуВидел);
      tag.put("mcfriend_постройки", моё);
   }

   public void load(CompoundTag tag) {
      if (tag.contains("mcfriend_постройки")) {
         CompoundTag моё = tag.getCompound("mcfriend_постройки");
         this.сказано.clear();

         for(Tag с : моё.getList("сказано", 8)) {
            this.сказано.add(с.getAsString());
         }

         this.спавнеры.clear();

         for(Tag т : моё.getList("спавнеры", 10)) {
            CompoundTag с = (CompoundTag)т;
            this.спавнеры.put(с.getLong("где"), с.getString("чей"));
         }

         this.темницы.clear();

         for(long к : моё.getLongArray("темницы")) {
            this.темницы.add(к);
         }

         this.жеодуВидел = моё.getBoolean("жеодуВидел");
      }
   }

   public void забыть() {
      this.сказано.clear();
      this.спавнеры.clear();
      this.темницы.clear();
      this.жеодуВидел = false;
      this.вошёл.clear();
      this.паутинаВ = -4611686018427387904L;
      this.лаваВ = -4611686018427387904L;
      this.варденВ = -4611686018427387904L;
   }

   public String обзорСтрокой() {
      Обзор о = this.обзор;
      int var10000 = о.спавнеры().size();
      return "спавнеров " + var10000 + ", рельсов " + о.рельсы().size() + ", подпорок " + о.подпорки().size() + ", паутины " + о.паутина().size() + ", полок " + о.полки().size() + ", рамок " + о.рамки().size() + ", крикунов " + о.крикуны().size() + ", кристаллов " + о.кристаллы().size() + ", аметиста " + о.аметист().size() + ", костей " + о.кости().size() + ", обсидиана " + о.обсидиан().size() + ", скалка " + о.скалк().size() + (this.тьма ? ", тьма" : "");
   }

   static record Обзор(List<BlockPos> спавнеры, List<BlockPos> рельсы, List<BlockPos> подпорки, List<BlockPos> паутина, List<BlockPos> полки, List<BlockPos> рамки, List<BlockPos> крикуны, List<BlockPos> испытания, List<BlockPos> хранилища, List<BlockPos> кристаллы, List<BlockPos> аметист, List<BlockPos> кости, List<BlockPos> обсидиан, List<BlockPos> скалк, List<BlockPos> мох, List<BlockPos> залы) {
      static final Обзор ПУСТО = new Обзор(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
   }

   private static record Ждём(ServerLevel мир, BlockPos где, boolean край, long до) {
   }
}
