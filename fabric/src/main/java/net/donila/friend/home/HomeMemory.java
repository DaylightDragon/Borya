package net.donila.friend.home;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.IntArrayTag;


import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
public final class HomeMemory {
   public static final int КАЖДЫЕ = 200;
   private static final int РАДИУС = 48;
   private static final int ВИДНО = 44;
   private static final double ИГРОК_ДАЛЬШЕ = (double)128.0F;
   private static final double ТОТ_ЖЕ = (double)3.0F;
   public static final String НАШЁЛ = "дом нашёл";
   public static final String ПЕРЕЕЗД = "дом переезд";
   public static final String СТУПЕНЬ = "дом ступень";
   private Дом дом;
   private Дом ждёт;
   private int тиков;
   private List<HomeGuess.Оценка> последние = List.of();
   private ServerPlayer игрок;
   static final double ДРУГИЕ_ЗА = (double)0.5F;
   static final int НОЧЕЙ_ПОДРЯД = 2;
   static final long НЕ_БЫЛ = 72000L;
   static final double БЫЛ_У = (double)16.0F;
   private int ночей;
   private double другойX;
   private double другойZ;
   private long день = -1L;

   public Дом дом() {
      return this.дом;
   }

   public void поставить(Дом дом) {
      this.дом = дом;
      this.ждёт = null;
   }

   public void забыть() {
      this.дом = null;
      this.ждёт = null;
      this.ночей = 0;
   }

   public List<HomeGuess.Оценка> последние() {
      return this.последние;
   }

   public ServerPlayer игрок() {
      return this.игрок;
   }

   public boolean tick(BoryaEntity who) {
      if (++this.тиков >= 200) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            this.тиков = 0;
            Player var4 = мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), (double)128.0F, EntitySelector.NO_SPECTATORS);
            if (var4 instanceof ServerPlayer) {
               ServerPlayer игрок = (ServerPlayer)var4;
               if (игрок.isAlive()) {
                  this.проверить(who, игрок);
                  return true;
               }
            }

            return false;
         }
      }

      return false;
   }

   public void проверить(BoryaEntity who, ServerPlayer игрок) {
      ServerLevel мир = игрок.serverLevel();
      long сейчас = мир.getGameTime();
      List<HomeGuess.Оценка> рядом = HomeGuess.оценить(мир, игрок.blockPosition(), 48, игрок);
      this.последние = рядом;
      this.игрок = игрок;
      this.ночи(игрок, рядом);
      Дом предложено = this.предложить(игрок, рядом, сейчас);
      if (одно(предложено, this.дом)) {
         this.дом = предложено;
         this.ждёт = null;
      } else if (this.ждёт != null && одно(предложено, this.ждёт)) {
         this.записать(who, this.дом, предложено, сейчас);
         if (this.дом != null && предложено != null && !this.дом.тамЖе(предложено)) {
            this.ночей = 0;
         }

         this.дом = предложено;
         this.ждёт = null;
      } else {
         this.ждёт = предложено;
      }
   }

   private Дом предложить(ServerPlayer игрок, List<HomeGuess.Оценка> рядом, long сейчас) {
      if (this.дом != null && this.ночей >= 2 && this.неБыл(игрок, сейчас)) {
         HomeGuess.Оценка новый = рядом.isEmpty() ? null : (HomeGuess.Оценка)рядом.get(0);
         if (новый != null && новый.ступень().ordinal() >= HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal() && !this.тот(this.дом, новый)) {
            return this.какДом(новый, игрок, сейчас);
         }
      }

      if (this.дом == null) {
         for(HomeGuess.Оценка о : рядом) {
            if (о.есть(HomeGuess.Улика.НОЧУЕТ)) {
               return this.какДом(о, игрок, сейчас);
            }
         }
      }

      boolean видно = this.дом != null && this.видно(this.дом, игрок);
      BlockPos кровать = игрок.getRespawnDimension() == игрок.serverLevel().dimension() ? игрок.getRespawnPosition() : null;
      if (this.дом != null && !видно && кровать != null && Math.hypot((double)кровать.getX() + (double)0.5F - this.дом.x(), (double)кровать.getZ() + (double)0.5F - this.дом.z()) <= (double)9.0F) {
         return this.дом;
      } else {
         Дом нынешний = this.дом;
         if (видно) {
            HomeGuess.Оценка найден = null;

            for(HomeGuess.Оценка о : рядом) {
               if (this.тот(this.дом, о)) {
                  найден = о;
                  break;
               }
            }

            нынешний = найден != null ? this.какДом(найден, игрок, сейчас) : new Дом(this.дом.x(), this.дом.z(), this.дом.низ(), this.дом.верх(), this.дом.углыX(), this.дом.углыZ(), HomeGuess.Ступень.ПОСТРОЙКА, (double)0.0F, false, this.дом.с(), this.дом.чей());
         }

         HomeGuess.Оценка лучший = рядом.isEmpty() ? null : (HomeGuess.Оценка)рядом.get(0);
         return лучший == null || лучший.ступень().ordinal() < HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal() || нынешний != null && (this.тот(нынешний, лучший) || !(лучший.вероятность() * (double)0.5F > нынешний.вероятность() + 0.05)) ? нынешний : this.какДом(лучший, игрок, сейчас);
      }
   }

   private void ночи(ServerPlayer игрок, List<HomeGuess.Оценка> рядом) {
      long день = игрок.serverLevel().getDayTime() / 24000L;
      if (this.день >= 0L && день >= this.день) {
         if (день != this.день) {
            HomeGuess.Оценка там = null;
            if (this.дом != null && день - this.день == 1L) {
               for(HomeGuess.Оценка о : рядом) {
                  if (о.есть(HomeGuess.Улика.НОЧУЕТ) && о.ступень().ordinal() >= HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal() && !this.тот(this.дом, о)) {
                     там = о;
                     break;
                  }
               }
            }

            if (там == null) {
               this.ночей = 0;
            } else {
               double cx = (double)0.0F;
               double cz = (double)0.0F;
               int n = там.зона().x().length;

               for(int i = 0; i < n; ++i) {
                  cx += там.зона().x()[i] / (double)n;
                  cz += там.зона().z()[i] / (double)n;
               }

               this.ночей = this.ночей > 0 && Math.hypot(cx - this.другойX, cz - this.другойZ) <= (double)9.0F ? this.ночей + 1 : 1;
               this.другойX = cx;
               this.другойZ = cz;
            }

            this.день = день;
         }
      } else {
         this.день = день;
      }
   }

   private boolean неБыл(ServerPlayer игрок, long сейчас) {
      long был = Presence.of(игрок.serverLevel()).последний(игрок.getUUID(), this.дом.x(), this.дом.z(), this.дом.низ(), this.дом.верх(), (double)16.0F);
      return был == Long.MIN_VALUE || сейчас - был >= 72000L;
   }

   private Дом какДом(HomeGuess.Оценка о, ServerPlayer игрок, long сейчас) {
      Zones.Зона з = о.зона();
      double cx = (double)0.0F;
      double cz = (double)0.0F;
      float[] ux = new float[з.x().length];
      float[] uz = new float[з.z().length];

      for(int i = 0; i < ux.length; ++i) {
         cx += з.x()[i] / (double)ux.length;
         cz += з.z()[i] / (double)uz.length;
         ux[i] = (float)з.x()[i];
         uz[i] = (float)з.z()[i];
      }

      boolean тотЖе = this.дом != null && this.тот(this.дом, о);
      HomeGuess.Ступень ступень = тотЖе ? HomeGuess.ступень(о.вероятность(), this.дом.ступень()) : о.ступень();
      return new Дом(тотЖе ? this.дом.x() : cx, тотЖе ? this.дом.z() : cz, з.низ(), з.верх(), ux, uz, ступень, о.вероятность(), о.есть(HomeGuess.Улика.НОЧУЕТ), тотЖе ? this.дом.с() : сейчас, игрок.getUUID());
   }

   private boolean тот(Дом дом, HomeGuess.Оценка о) {
      if (дом == null) {
         return false;
      } else if (HomeGuess.внутри(о.зона(), дом.x(), дом.z())) {
         return true;
      } else {
         double cx = (double)0.0F;
         double cz = (double)0.0F;
         int n = о.зона().x().length;

         for(int i = 0; i < n; ++i) {
            cx += о.зона().x()[i] / (double)n;
            cz += о.зона().z()[i] / (double)n;
         }

         return Math.hypot(cx - дом.x(), cz - дом.z()) <= (double)3.0F;
      }
   }

   private boolean видно(Дом дом, ServerPlayer игрок) {
      return Math.abs(дом.x() - игрок.getX()) <= (double)44.0F && Math.abs(дом.z() - игрок.getZ()) <= (double)44.0F && Math.abs((double)дом.низ() - игрок.getY()) <= (double)44.0F && игрок.serverLevel().getChunkSource().getChunkNow((int)Math.floor(дом.x()) >> 4, (int)Math.floor(дом.z()) >> 4) != null;
   }

   private static boolean одно(Дом а, Дом б) {
      if (а != null && б != null) {
         return а.тамЖе(б) && а.ступень() == б.ступень();
      } else {
         return а == б;
      }
   }

   private void записать(BoryaEntity who, Дом было, Дом стало, long сейчас) {
      if (стало != null) {
         String где = String.format(Locale.ROOT, "%.0f %.0f", стало.x(), стало.z());
         if (было == null) {
            who.diary().write(сейчас, "дом нашёл", стало.ступень().слово, "", 1, "", String.format(Locale.ROOT, "%.0f%%%s, у %s", стало.вероятность() * (double)100.0F, стало.ночует() ? ", ты тут ночуешь" : "", где));
         } else if (!было.тамЖе(стало)) {
            who.diary().write(сейчас, "дом переезд", стало.ступень().слово, "", 1, "", String.format(Locale.ROOT, "%.0f%%%s, у %s", стало.вероятность() * (double)100.0F, стало.ночует() ? ", ты тут ночуешь" : "", где));
         } else {
            who.diary().write(сейчас, "дом ступень", было.ступень().слово + " → " + стало.ступень().слово, "", 1, "", String.format(Locale.ROOT, "%.0f%%, у %s", стало.вероятность() * (double)100.0F, где));
         }

      }
   }

   public void save(CompoundTag tag) {
      tag.putInt("ДомНочей", this.ночей);
      tag.putDouble("ДомДругойX", this.другойX);
      tag.putDouble("ДомДругойZ", this.другойZ);
      tag.putLong("ДомДень", this.день);
      if (this.дом != null) {
         CompoundTag д = new CompoundTag();
         д.putDouble("x", this.дом.x());
         д.putDouble("z", this.дом.z());
         д.putInt("низ", this.дом.низ());
         д.putInt("верх", this.дом.верх());
         д.put("углыX", new IntArrayTag(биты(this.дом.углыX())));
         д.put("углыZ", new IntArrayTag(биты(this.дом.углыZ())));
         д.putString("ступень", this.дом.ступень().name());
         д.putDouble("вероятность", this.дом.вероятность());
         д.putBoolean("ночует", this.дом.ночует());
         д.putLong("с", this.дом.с());
         if (this.дом.чей() != null) {
            д.putUUID("чей", this.дом.чей());
         }

         tag.put("Дом", д);
      }
   }

   public void load(CompoundTag tag) {
      this.дом = null;
      this.ждёт = null;
      this.ночей = tag.getInt("ДомНочей");
      this.другойX = tag.getDouble("ДомДругойX");
      this.другойZ = tag.getDouble("ДомДругойZ");
      this.день = tag.contains("ДомДень") ? tag.getLong("ДомДень") : -1L;
      if (tag.contains("Дом")) {
         CompoundTag д = tag.getCompound("Дом");

         HomeGuess.Ступень ступень;
         try {
            ступень = HomeGuess.Ступень.valueOf(д.getString("ступень"));
         } catch (IllegalArgumentException var5) {
            ступень = HomeGuess.Ступень.ПОСТРОЙКА;
         }

         this.дом = new Дом(д.getDouble("x"), д.getDouble("z"), д.getInt("низ"), д.getInt("верх"), числа(д.getIntArray("углыX")), числа(д.getIntArray("углыZ")), ступень, д.getDouble("вероятность"), д.getBoolean("ночует"), д.getLong("с"), д.hasUUID("чей") ? д.getUUID("чей") : null);
      }
   }

   private static int[] биты(float[] a) {
      int[] b = new int[a.length];

      for(int i = 0; i < a.length; ++i) {
         b[i] = Float.floatToIntBits(a[i]);
      }

      return b;
   }

   private static float[] числа(int[] b) {
      float[] a = new float[b.length];

      for(int i = 0; i < b.length; ++i) {
         a[i] = Float.intBitsToFloat(b[i]);
      }

      return a;
   }

   static {
      Diary.класс("дом нашёл", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("дом переезд", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("дом ступень", Diary.Класс.ВПЕЧАТЛЕНИЯ);
   }

   public static record Дом(double x, double z, int низ, int верх, float[] углыX, float[] углыZ, HomeGuess.Ступень ступень, double вероятность, boolean ночует, long с, UUID чей) {
      boolean тамЖе(Дом другой) {
         return другой != null && Math.hypot(this.x - другой.x, this.z - другой.z) <= (double)3.0F;
      }
   }
}
