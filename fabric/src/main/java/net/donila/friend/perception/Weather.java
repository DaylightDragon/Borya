package net.donila.friend.perception;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;


import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.entity.BoryaEntity;
public final class Weather {
   public static volatile Biome.Precipitation навязано;
   public static final int ДАЛЬ = 32;
   static final int ОСМОТР = 20;
   private Сводка сейчас;
   private Столб вокруг;
   private int доОсмотра;

   public Weather() {
      this.сейчас = Сводка.ЯСНО;
   }

   public void tick(BoryaEntity who) {
      Level мир = who.level();
      BlockPos ноги = who.blockPosition();
      if (--this.доОсмотра <= 0) {
         this.доОсмотра = 20;
         this.вокруг = ближний(мир, ноги);
      }

      this.сейчас = оценить(мир, ноги, голова(who), this.вокруг);
   }

   public Сводка сейчас() {
      return this.сейчас;
   }

   public boolean снаружиДождь() {
      Осадки что = this.сейчас.что();
      Где где = this.сейчас.где();
      return (что == Осадки.ДОЖДЬ || что == Осадки.ГРОЗА) && (где == Где.НА_НЁМ || где == Где.УКРЫТ);
   }

   public boolean вУкрытии() {
      return this.снаружиДождь() && this.сейчас.где() == Где.УКРЫТ;
   }

   public boolean вСухомУДождя() {
      Осадки что = this.сейчас.что();
      return this.вУкрытии() || (что == Осадки.ДОЖДЬ || что == Осадки.ГРОЗА) && this.сейчас.где() == Где.РЯДОМ;
   }

   public static BlockPos голова(BoryaEntity who) {
      BlockPos ноги = who.blockPosition();
      return BlockPos.containing((double)ноги.getX(), who.getBoundingBox().maxY, (double)ноги.getZ());
   }

   public static Сводка оценить(Level мир, BlockPos ноги, BlockPos голова) {
      return оценить(мир, ноги, голова, ближний(мир, ноги));
   }

   private static Сводка оценить(Level мир, BlockPos ноги, BlockPos голова, Столб вокруг) {
      if (бываетПогода(мир) && мир.isRaining()) {
         Biome.Precipitation наНогах = падает(мир, ноги);
         Biome.Precipitation наГолове = падает(мир, голова);
         Biome.Precipitation наНём = наНогах != Biome.Precipitation.RAIN && наГолове != Biome.Precipitation.RAIN ? (наНогах != Biome.Precipitation.NONE ? наНогах : наГолове) : Biome.Precipitation.RAIN;
         if (наНём != Biome.Precipitation.NONE) {
            return new Сводка(осадки(мир, наНём), Где.НА_НЁМ, Крыша.НЕТ, (double)0.0F);
         } else {
            BlockPos верх = мир.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, ноги);
            Biome.Precipitation тут = верх.getY() > ноги.getY() ? ((Biome)мир.getBiome(верх).value()).getPrecipitationAt(верх) : Biome.Precipitation.NONE;
            double доВерха = (double)(верх.getY() - ноги.getY());
            if (тут == Biome.Precipitation.NONE || !(доВерха <= (double)32.0F) && вокруг == null) {
               return тут == Biome.Precipitation.NONE && вокруг != null ? new Сводка(осадки(мир, вокруг.осадки()), Где.РЯДОМ, Крыша.НЕТ, вокруг.даль()) : Сводка.ЯСНО;
            } else {
               return new Сводка(осадки(мир, тут), Где.УКРЫТ, крыша(мир, ноги, голова, верх), доВерха);
            }
         }
      } else {
         return Сводка.ЯСНО;
      }
   }

   private static boolean бываетПогода(Level мир) {
      return мир.dimensionType().hasSkyLight() && !мир.dimensionType().hasCeiling();
   }

   public static Biome.Precipitation падает(Level мир, BlockPos где) {
      return мир.isRaining() && мир.canSeeSky(где) && мир.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, где).getY() <= где.getY() ? ((Biome)мир.getBiome(где).value()).getPrecipitationAt(где) : Biome.Precipitation.NONE;
   }

   private static Осадки осадки(Level мир, Biome.Precipitation что) {
      if (что == Biome.Precipitation.SNOW) {
         return Осадки.СНЕГ;
      } else {
         return мир.isThundering() ? Осадки.ГРОЗА : Осадки.ДОЖДЬ;
      }
   }

   private static Крыша крыша(Level мир, BlockPos ноги, BlockPos голова, BlockPos верх) {
      BlockPos.MutableBlockPos где = new BlockPos.MutableBlockPos();

      for(int y = Math.max(ноги.getY() + 1, голова.getY()); y < верх.getY(); ++y) {
         BlockState блок = мир.getBlockState(где.set(ноги.getX(), y, ноги.getZ()));
         if (блок.getBlock() instanceof LeavesBlock) {
            return Крыша.ЛИСТВА;
         }

         if (!блок.getFluidState().isEmpty()) {
            return Крыша.ВОДА;
         }

         if (блок.blocksMotion()) {
            return Крыша.КРЫША;
         }
      }

      return Крыша.КРЫША;
   }

   static Столб ближний(Level мир, BlockPos ноги) {
      if (бываетПогода(мир) && мир.isRaining()) {
         Столб лучший = null;
         BlockPos.MutableBlockPos где = new BlockPos.MutableBlockPos();
         Map<Long, Biome.Precipitation> кусочки = new HashMap();

         for(int dx = -32; dx <= 32; ++dx) {
            for(int dz = -32; dz <= 32; ++dz) {
               if (dx * dx + dz * dz <= 1024) {
                  int x = ноги.getX() + dx;
                  int z = ноги.getZ() + dz;
                  if (мир.hasChunk(x >> 4, z >> 4)) {
                     int y = мир.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                     int dy = y - ноги.getY();
                     double даль = Math.sqrt((double)(dx * dx + dz * dz + dy * dy));
                     if (!(даль > (double)32.0F) && (лучший == null || !(даль >= лучший.даль()))) {
                        где.set(x, y, z);
                        Biome.Precipitation что = (Biome.Precipitation)кусочки.computeIfAbsent(BlockPos.asLong(x >> 2, y >> 2, z >> 2), (к) -> ((Biome)мир.getNoiseBiome(x >> 2, y >> 2, z >> 2).value()).getPrecipitationAt(где));
                        if (что != Biome.Precipitation.NONE) {
                           лучший = new Столб(где.immutable(), что, даль);
                        }
                     }
                  }
               }
            }
         }

         return лучший;
      } else {
         return null;
      }
   }

   public static enum Осадки {
      ЯСНО("ясно"),
      ДОЖДЬ("дождь"),
      ГРОЗА("гроза"),
      СНЕГ("снег");

      public final String слово;

      private Осадки(String слово) {
         this.слово = слово;
      }

      // $FF: synthetic method
      private static Осадки[] $values() {
         return new Осадки[]{ЯСНО, ДОЖДЬ, ГРОЗА, СНЕГ};
      }
   }

   public static enum Где {
      НЕТ(""),
      НА_НЁМ("льёт на меня"),
      УКРЫТ("в укрытии"),
      РЯДОМ("рядом");

      public final String слово;

      private Где(String слово) {
         this.слово = слово;
      }

      // $FF: synthetic method
      private static Где[] $values() {
         return new Где[]{НЕТ, НА_НЁМ, УКРЫТ, РЯДОМ};
      }
   }

   public static enum Крыша {
      НЕТ(""),
      КРЫША("крышей"),
      ЛИСТВА("листвой"),
      ВОДА("водой");

      public final String слово;

      private Крыша(String слово) {
         this.слово = слово;
      }

      // $FF: synthetic method
      private static Крыша[] $values() {
         return new Крыша[]{НЕТ, КРЫША, ЛИСТВА, ВОДА};
      }
   }

   public static record Сводка(Осадки что, Где где, Крыша чем, double даль) {
      public static final Сводка ЯСНО;

      public String словами() {
         String var10000;
         switch (this.где.ordinal()) {
            case 0 -> var10000 = this.что.слово;
            case 1 -> var10000 = this.что.слово + ", " + this.где.слово;
            case 2 -> var10000 = this.что.слово + ", " + this.где.слово + " " + this.чем.слово;
            case 3 -> var10000 = String.format(Locale.ROOT, "%s рядом, %.0f бл", this.что.слово, this.даль);
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      }

      public boolean тоЖе(Сводка другая) {
         return this.что == другая.что && this.где == другая.где && this.чем == другая.чем;
      }

      static {
         ЯСНО = new Сводка(Осадки.ЯСНО, Где.НЕТ, Крыша.НЕТ, (double)-1.0F);
      }
   }

   static record Столб(BlockPos верх, Biome.Precipitation осадки, double даль) {
   }
}
