package net.donila.friend.fabric.move;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2791;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3610;
import net.minecraft.class_2902.class_2903;

public final class Snapshot implements class_1922 {
   private static final class_2680 AIR;
   private static final class_2680 UNKNOWN;
   private final Map<Long, class_2818> chunks;
   private final int minY;
   private final int height;
   private final boolean ultraWarm;
   private int unknown;
   private class_2818 recent;
   private long recentKey = Long.MIN_VALUE;

   private Snapshot(Map<Long, class_2818> chunks, int minY, int height, boolean ultraWarm) {
      this.chunks = chunks;
      this.minY = minY;
      this.height = height;
      this.ultraWarm = ultraWarm;
   }

   public boolean ultraWarm() {
      return this.ultraWarm;
   }

   public class_2826 section(int sectionX, int sectionY, int sectionZ) {
      class_2818 chunk = this.chunkAt(sectionX, sectionZ);
      if (chunk == null) {
         return null;
      } else {
         class_2826[] sections = chunk.method_12006();
         int index = chunk.method_31603(sectionY);
         if (index >= 0 && index < sections.length) {
            class_2826 section = sections[index];
            return section != null && !section.method_38292() ? section : null;
         } else {
            return null;
         }
      }
   }

   public static Snapshot around(class_1937 level, class_2338 centre, int radius) {
      int fromX = centre.method_10263() - radius >> 4;
      int toX = centre.method_10263() + radius >> 4;
      int fromZ = centre.method_10260() - radius >> 4;
      int toZ = centre.method_10260() + radius >> 4;
      Map<Long, class_2818> taken = new HashMap();

      for(int x = fromX; x <= toX; ++x) {
         for(int z = fromZ; z <= toZ; ++z) {
            class_2791 chunk = level.method_8398().method_12126(x, z, false);
            if (chunk instanceof class_2818 full) {
               taken.put(key(x, z), full);
            }
         }
      }

      return new Snapshot(taken, level.method_31607(), level.method_31605(), level.method_8597().comp_644());
   }

   public int unknown() {
      return this.unknown;
   }

   public int size() {
      return this.chunks.size();
   }

   private static long key(int chunkX, int chunkZ) {
      return (long)chunkX << 32 ^ (long)chunkZ & 4294967295L;
   }

   public class_2680 method_8320(class_2338 pos) {
      int y = pos.method_10264();
      if (y >= this.minY && y < this.minY + this.height) {
         class_2818 chunk = this.chunkAt(pos.method_10263() >> 4, pos.method_10260() >> 4);
         if (chunk == null) {
            ++this.unknown;
            return UNKNOWN;
         } else {
            class_2826[] sections = chunk.method_12006();
            int index = chunk.method_31602(y);
            if (index >= 0 && index < sections.length) {
               class_2826 section = sections[index];
               return section != null && !section.method_38292() ? section.method_12254(pos.method_10263() & 15, y & 15, pos.method_10260() & 15) : AIR;
            } else {
               return AIR;
            }
         }
      } else {
         return AIR;
      }
   }

   public class_3610 method_8316(class_2338 pos) {
      return this.method_8320(pos).method_26227();
   }

   public class_2586 method_8321(class_2338 pos) {
      return null;
   }

   public int method_31607() {
      return this.minY;
   }

   public int method_31605() {
      return this.height;
   }

   public int top(int x, int z) {
      class_2818 chunk = this.chunkAt(x >> 4, z >> 4);
      return chunk == null ? Integer.MIN_VALUE : chunk.method_12005(class_2903.field_13203, x & 15, z & 15) + 1;
   }

   private class_2818 chunkAt(int chunkX, int chunkZ) {
      long want = key(chunkX, chunkZ);
      if (want == this.recentKey) {
         return this.recent;
      } else {
         class_2818 found = (class_2818)this.chunks.get(want);
         this.recentKey = want;
         this.recent = found;
         return found;
      }
   }

   static {
      AIR = class_2246.field_10124.method_9564();
      UNKNOWN = class_2246.field_10499.method_9564();
   }
}
