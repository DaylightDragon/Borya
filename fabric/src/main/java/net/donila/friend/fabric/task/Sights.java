package net.donila.friend.fabric.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Threat;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1429;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2304;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2354;
import net.minecraft.class_2363;
import net.minecraft.class_238;
import net.minecraft.class_2389;
import net.minecraft.class_243;
import net.minecraft.class_2544;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_2756;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3481;
import net.minecraft.class_3726;
import net.minecraft.class_3965;
import net.minecraft.class_4076;
import net.minecraft.class_4739;
import net.minecraft.class_5819;
import net.minecraft.class_8810;
import net.minecraft.class_8923;

public final class Sights {
   private static final int LIMIT = 256;
   static final double ПОЛЕ = (double)60.0F;
   private static final double НЕБО_ДАЛЬ = (double)96.0F;
   private static final int ЯРКО = 10;
   private static final int ПРИМЕТ_ВИДА = 12;

   private Sights() {
   }

   static boolean живое(class_1297 кто) {
      return кто.method_5805() && (кто instanceof class_1429 || Lines.знаем(кто)) && !Threat.угроза(кто) && !Lines.боится(кто);
   }

   static boolean видно(class_1297 who, class_1297 кого) {
      return видно(who, who.method_33571(), кого);
   }

   public static boolean видитТебя(class_1297 who, class_1297 ты) {
      return видно(who, ты);
   }

   static class_2338 откудаВидно(BoryaEntity who, class_1297 ты) {
      return Spots.near(who.method_37908(), Spots.of(who.method_37908()), ты.method_24515(), 2, 4, 4, 3, who.method_24515(), (double)who.method_17682(), (место) -> видноОттуда(who, место, ты));
   }

   public static boolean передГлазами(class_1297 who, class_243 точка) {
      class_243 до = точка.method_1020(who.method_33571());
      double длина = до.method_1033();
      if (длина < 0.01) {
         return true;
      } else {
         return who.method_5828(1.0F).method_1026(до) / длина >= Math.cos(Math.toRadians((double)60.0F));
      }
   }

   static boolean видит(class_1297 who, class_1297 кого) {
      return передГлазами(who, кого.method_5829().method_1005()) && видно(who, кого);
   }

   static boolean видитЧасть(class_1297 who, class_1297 кого) {
      if (кого.method_37908() != who.method_37908()) {
         return false;
      } else {
         class_243 глаза = who.method_33571();

         for(class_243 точка : точки(кого.method_5829())) {
            if (передГлазами(who, точка) && видноТочку(who, глаза, точка)) {
               return true;
            }
         }

         return false;
      }
   }

   static boolean видноЧасть(class_1297 who, class_1297 кого) {
      if (кого.method_37908() != who.method_37908()) {
         return false;
      } else {
         class_243 глаза = who.method_33571();

         for(class_243 точка : точки(кого.method_5829())) {
            if (видноТочку(who, глаза, точка)) {
               return true;
            }
         }

         return false;
      }
   }

   static boolean видитЧастьСпереди(class_1297 who, class_1297 кого) {
      if (кого.method_37908() != who.method_37908()) {
         return false;
      } else {
         class_243 глаза = who.method_33571();
         double смотритX = -Math.sin(Math.toRadians((double)who.method_5791()));
         double смотритZ = Math.cos(Math.toRadians((double)who.method_5791()));

         for(class_243 точка : точки(кого.method_5829())) {
            double dx = точка.field_1352 - глаза.field_1352;
            double dz = точка.field_1350 - глаза.field_1350;
            boolean спереди = dx * dx + dz * dz < 1.0E-4 || смотритX * dx + смотритZ * dz >= (double)0.0F;
            if (спереди && видноТочку(who, глаза, точка)) {
               return true;
            }
         }

         return false;
      }
   }

   private static List<class_243> точки(class_238 коробка) {
      class_238 внутри = коробка.method_1011(0.1);
      class_243 середина = коробка.method_1005();
      List<class_243> точки = new ArrayList();
      точки.add(середина);
      точки.add(new class_243(середина.field_1352, внутри.field_1325, середина.field_1350));

      for(double x : new double[]{внутри.field_1323, внутри.field_1320}) {
         for(double y : new double[]{внутри.field_1322, внутри.field_1325}) {
            for(double z : new double[]{внутри.field_1321, внутри.field_1324}) {
               точки.add(new class_243(x, y, z));
            }
         }
      }

      return точки;
   }

   static boolean видитТочку(class_1297 who, class_243 точка) {
      return передГлазами(who, точка) && видноКлетку(who, class_2338.method_49638(точка));
   }

   static boolean видноОттуда(class_1297 who, class_2338 стоять, class_1297 кого) {
      return видно(who, new class_243((double)стоять.method_10263() + (double)0.5F, (double)((float)стоять.method_10264() + who.method_5751()), (double)стоять.method_10260() + (double)0.5F), кого);
   }

   private static boolean видно(class_1297 who, class_243 от, class_1297 кого) {
      return кого.method_37908() != who.method_37908() ? false : видноТочку(who, от, кого.method_33571());
   }

   static boolean видноТочку(class_1297 who, class_243 от, class_243 до) {
      if (от.method_1025(до) > (double)16384.0F) {
         return false;
      } else {
         class_1937 мир = who.method_37908();
         Boolean заслонило = (Boolean)class_1922.method_17744(от, до, class_3726.method_16195(who), (тело, клетка) -> {
            class_2680 блок = мир.method_8320(клетка);
            if (сквозной(блок)) {
               return null;
            } else {
               return блок.method_26202(мир, клетка, тело).method_1092(от, до, клетка) != null ? Boolean.TRUE : null;
            }
         }, (тело) -> Boolean.FALSE);
         return !заслонило;
      }
   }

   static boolean небоВидно(class_1297 who, class_243 куда) {
      return открыто(who, куда, (double)96.0F);
   }

   static boolean открыто(class_1297 who, class_243 куда, double даль) {
      class_1937 мир = who.method_37908();
      class_243 от = who.method_33571();
      class_243 до = от.method_1019(куда.method_1029().method_1021(даль));
      int верх = мир.method_31600();
      Boolean заслонило = (Boolean)class_1922.method_17744(от, до, class_3726.method_16195(who), (тело, клетка) -> {
         if (клетка.method_10264() < верх && мир.method_8477(клетка)) {
            class_2680 блок = мир.method_8320(клетка);
            if (сквозной(блок)) {
               return null;
            } else {
               return блок.method_26202(мир, клетка, тело).method_1092(от, до, клетка) != null ? Boolean.TRUE : null;
            }
         } else {
            return Boolean.FALSE;
         }
      }, (тело) -> Boolean.FALSE);
      return !заслонило;
   }

   static double открытоНа(class_1297 who, class_243 куда, double даль) {
      class_1937 мир = who.method_37908();
      class_243 от = who.method_33571();
      class_243 до = от.method_1019(куда.method_1029().method_1021(даль));
      int верх = мир.method_31600();
      return (Double)class_1922.method_17744(от, до, class_3726.method_16195(who), (тело, клетка) -> {
         if (клетка.method_10264() < верх && мир.method_8477(клетка)) {
            class_2680 блок = мир.method_8320(клетка);
            if (сквозной(блок)) {
               return null;
            } else {
               class_3965 попал = блок.method_26202(мир, клетка, тело).method_1092(от, до, клетка);
               return попал != null ? попал.method_17784().method_1022(от) : null;
            }
         } else {
            return даль;
         }
      }, (тело) -> даль);
   }

   static boolean видноКлетку(class_1297 who, class_2338 где) {
      return видноДоКлетки(who, где, class_243.method_24953(где));
   }

   public static boolean видноВКлетке(class_1297 who, class_2338 где) {
      class_243 с = class_243.method_24953(где);
      class_243[] точки = new class_243[]{с, с.method_1031((double)0.0F, 0.45, (double)0.0F), с.method_1031(0.45, 0.2, (double)0.0F), с.method_1031(-0.45, 0.2, (double)0.0F), с.method_1031((double)0.0F, 0.2, 0.45), с.method_1031((double)0.0F, 0.2, -0.45)};

      for(class_243 точка : точки) {
         if (видноДоКлетки(who, где, точка)) {
            return true;
         }
      }

      return false;
   }

   private static boolean видноДоКлетки(class_1297 who, class_2338 где, class_243 до) {
      class_1937 мир = who.method_37908();
      class_243 от = who.method_33571();
      if (от.method_1025(до) > (double)2304.0F) {
         return false;
      } else {
         Boolean заслонило = (Boolean)class_1922.method_17744(от, до, class_3726.method_16195(who), (тело, клетка) -> {
            if (клетка.equals(где)) {
               return Boolean.FALSE;
            } else {
               class_2680 блок = мир.method_8320(клетка);
               if (сквозной(блок)) {
                  return null;
               } else {
                  return блок.method_26202(мир, клетка, тело).method_1092(от, до, клетка) != null ? Boolean.TRUE : null;
               }
            }
         }, (тело) -> Boolean.FALSE);
         return !заслонило;
      }
   }

   static Примета примета(class_2680 state) {
      if (state.method_26164(class_3481.field_15503)) {
         return Примета.ЛИСТВА;
      } else if (state.method_27852(class_2246.field_10382)) {
         return Примета.ВОДА;
      } else if (state.method_26213() >= 10) {
         return Примета.СВЕТ;
      } else if (!state.method_26164(class_3481.field_15480) && !state.method_26164(class_3481.field_20338) && !state.method_27852(class_2246.field_10559) && !state.method_27852(class_2246.field_10251)) {
         if (руда(state)) {
            return Примета.РУДА;
         } else {
            return curious(state) ? Примета.ВЕЩЬ : null;
         }
      } else {
         return Примета.ЦВЕТОК;
      }
   }

   private static boolean руда(class_2680 state) {
      return state.method_26164(class_3481.field_29193) || state.method_26164(class_3481.field_28988) || state.method_26164(class_3481.field_29195) || state.method_26164(class_3481.field_23062) || state.method_26164(class_3481.field_28990) || state.method_26164(class_3481.field_28991) || state.method_26164(class_3481.field_28989) || state.method_26164(class_3481.field_29194) || state.method_27852(class_2246.field_10213) || state.method_27852(class_2246.field_22109);
   }

   static List<Приметное> приметное(class_1937 level, class_1297 who, int radius, int height, class_5819 жребий) {
      Примета[] все = Примета.values();
      List<List<Приметное>> по = new ArrayList();
      int[] всего = new int[все.length];

      for(int i = 0; i < все.length; ++i) {
         по.add(new ArrayList());
      }

      class_2338 centre = who.method_24515();
      int minX = centre.method_10263() - radius;
      int maxX = centre.method_10263() + radius;
      int minZ = centre.method_10260() - radius;
      int maxZ = centre.method_10260() + radius;
      int minY = Math.max(level.method_31607(), centre.method_10264() - height);
      int maxY = Math.min(level.method_31600() - 1, centre.method_10264() + height);

      for(int cx = minX >> 4; cx <= maxX >> 4; ++cx) {
         for(int cz = minZ >> 4; cz <= maxZ >> 4; ++cz) {
            class_2818 chunk = level.method_8398().method_21730(cx, cz);
            if (chunk != null) {
               for(int sy = minY >> 4; sy <= maxY >> 4; ++sy) {
                  int index = chunk.method_31603(sy);
                  if (index >= 0 && index < chunk.method_12006().length) {
                     class_2826 section = chunk.method_38259(index);
                     if (!section.method_38292() && section.method_19523((state) -> примета(state) != null)) {
                        int x0 = Math.max(minX, class_4076.method_18688(cx));
                        int x1 = Math.min(maxX, class_4076.method_18688(cx) + 15);
                        int y0 = Math.max(minY, class_4076.method_18688(sy));
                        int y1 = Math.min(maxY, class_4076.method_18688(sy) + 15);
                        int z0 = Math.max(minZ, class_4076.method_18688(cz));
                        int z1 = Math.min(maxZ, class_4076.method_18688(cz) + 15);

                        for(int y = y0; y <= y1; ++y) {
                           for(int x = x0; x <= x1; ++x) {
                              for(int z = z0; z <= z1; ++z) {
                                 Примета вид = примета(section.method_12254(x & 15, y & 15, z & 15));
                                 if (вид != null) {
                                    int i = вид.ordinal();
                                    List<Приметное> взяли = (List)по.get(i);
                                    Приметное это = new Приметное(вид, new class_2338(x, y, z));
                                    int var10002 = всего[i]++;
                                    if (взяли.size() < 12) {
                                       взяли.add(это);
                                    } else {
                                       int куда = жребий.method_43048(всего[i]);
                                       if (куда < 12) {
                                          взяли.set(куда, это);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      List<Приметное> вышло = new ArrayList();

      for(List<Приметное> взяли : по) {
         вышло.addAll(взяли);
      }

      return вышло;
   }

   static boolean сквозной(class_2680 блок) {
      class_2248 b = блок.method_26204();
      return b instanceof class_8923 || b instanceof class_2389 || b instanceof class_2354 || b instanceof class_2349 || b instanceof class_2544;
   }

   static List<Thing> around(class_1937 level, class_1297 who, int radius, int height) {
      List<Thing> found = new ArrayList();
      class_2338 centre = who.method_24515();
      class_238 box = (new class_238(centre)).method_1009((double)radius, (double)height, (double)radius);

      for(class_1308 живой : level.method_8390(class_1308.class, box, (кто) -> живое(кто) && !Lines.издалека(кто))) {
         found.add(new Thing(живой.method_5864().method_5897().getString(), (class_2338)null, живой));
      }

      int minX = centre.method_10263() - radius;
      int maxX = centre.method_10263() + radius;
      int minZ = centre.method_10260() - radius;
      int maxZ = centre.method_10260() + radius;
      int minY = Math.max(level.method_31607(), centre.method_10264() - height);
      int maxY = Math.min(level.method_31600() - 1, centre.method_10264() + height);

      for(int cx = minX >> 4; cx <= maxX >> 4; ++cx) {
         for(int cz = minZ >> 4; cz <= maxZ >> 4; ++cz) {
            class_2818 chunk = level.method_8398().method_21730(cx, cz);
            if (chunk != null) {
               for(int sy = minY >> 4; sy <= maxY >> 4; ++sy) {
                  int index = chunk.method_31603(sy);
                  if (index >= 0 && index < chunk.method_12006().length) {
                     class_2826 section = chunk.method_38259(index);
                     if (!section.method_38292() && section.method_19523(Sights::curious) && scan(section, found, Math.max(minX, class_4076.method_18688(cx)), Math.min(maxX, class_4076.method_18688(cx) + 15), Math.max(minY, class_4076.method_18688(sy)), Math.min(maxY, class_4076.method_18688(sy) + 15), Math.max(minZ, class_4076.method_18688(cz)), Math.min(maxZ, class_4076.method_18688(cz) + 15))) {
                        return found;
                     }
                  }
               }
            }
         }
      }

      return found;
   }

   private static boolean scan(class_2826 section, List<Thing> found, int x0, int x1, int y0, int y1, int z0, int z1) {
      for(int y = y0; y <= y1; ++y) {
         for(int x = x0; x <= x1; ++x) {
            for(int z = z0; z <= z1; ++z) {
               class_2680 state = section.method_12254(x & 15, y & 15, z & 15);
               if (curious(state)) {
                  found.add(new Thing(state.method_26204().method_9518().getString(), new class_2338(x, y, z), (class_1297)null));
                  if (found.size() >= 256) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   static boolean curious(class_2680 state) {
      class_2248 block = state.method_26204();
      if (!(block instanceof class_4739) && !(block instanceof class_2363) && !(block instanceof class_2304) && !(block instanceof class_8810)) {
         if (block instanceof class_2244) {
            return state.method_11654(class_2244.field_9967) == class_2742.field_12560;
         } else if (block instanceof class_2323) {
            return state.method_11654(class_2323.field_10946) == class_2756.field_12607;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   static record Thing(String what, class_2338 cell, class_1297 animal) {
      class_243 point() {
         return this.animal != null ? this.animal.method_33571() : class_243.method_24953(this.cell);
      }

      class_2338 where() {
         return this.animal != null ? this.animal.method_24515() : this.cell;
      }

      Object key() {
         return this.animal != null ? this.animal.method_5667() : this.cell;
      }

      boolean still(class_1297 who, double reach) {
         return this.animal == null || this.animal.method_5805() && !this.animal.method_31481() && (double)this.animal.method_5739(who) <= reach;
      }
   }

   static enum Примета {
      СВЕТ("на свет"),
      ЦВЕТОК("на цветок"),
      РУДА("на руду"),
      ВЕЩЬ("на вещь"),
      ЛИСТВА("на листву"),
      ВОДА("на воду");

      final String словами;

      private Примета(String словами) {
         this.словами = словами;
      }

      // $FF: synthetic method
      private static Примета[] $values() {
         return new Примета[]{СВЕТ, ЦВЕТОК, РУДА, ВЕЩЬ, ЛИСТВА, ВОДА};
      }
   }

   static record Приметное(Примета вид, class_2338 где) {
   }
}
