package net.donila.friend.fabric.home;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2495;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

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
   private class_3222 игрок;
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

   public class_3222 игрок() {
      return this.игрок;
   }

   public boolean tick(BoryaEntity who) {
      if (++this.тиков >= 200) {
         class_1937 var3 = who.method_37908();
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            this.тиков = 0;
            class_1657 var4 = мир.method_8604(who.method_23317(), who.method_23318(), who.method_23321(), (double)128.0F, class_1301.field_6155);
            if (var4 instanceof class_3222) {
               class_3222 игрок = (class_3222)var4;
               if (игрок.method_5805()) {
                  this.проверить(who, игрок);
                  return true;
               }
            }

            return false;
         }
      }

      return false;
   }

   public void проверить(BoryaEntity who, class_3222 игрок) {
      class_3218 мир = игрок.method_51469();
      long сейчас = мир.method_8510();
      List<HomeGuess.Оценка> рядом = HomeGuess.оценить(мир, игрок.method_24515(), 48, игрок);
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

   private Дом предложить(class_3222 игрок, List<HomeGuess.Оценка> рядом, long сейчас) {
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
      class_2338 кровать = игрок.method_26281() == игрок.method_51469().method_27983() ? игрок.method_26280() : null;
      if (this.дом != null && !видно && кровать != null && Math.hypot((double)кровать.method_10263() + (double)0.5F - this.дом.x(), (double)кровать.method_10260() + (double)0.5F - this.дом.z()) <= (double)9.0F) {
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

   private void ночи(class_3222 игрок, List<HomeGuess.Оценка> рядом) {
      long день = игрок.method_51469().method_8532() / 24000L;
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

   private boolean неБыл(class_3222 игрок, long сейчас) {
      long был = Presence.of(игрок.method_51469()).последний(игрок.method_5667(), this.дом.x(), this.дом.z(), this.дом.низ(), this.дом.верх(), (double)16.0F);
      return был == Long.MIN_VALUE || сейчас - был >= 72000L;
   }

   private Дом какДом(HomeGuess.Оценка о, class_3222 игрок, long сейчас) {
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
      return new Дом(тотЖе ? this.дом.x() : cx, тотЖе ? this.дом.z() : cz, з.низ(), з.верх(), ux, uz, ступень, о.вероятность(), о.есть(HomeGuess.Улика.НОЧУЕТ), тотЖе ? this.дом.с() : сейчас, игрок.method_5667());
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

   private boolean видно(Дом дом, class_3222 игрок) {
      return Math.abs(дом.x() - игрок.method_23317()) <= (double)44.0F && Math.abs(дом.z() - игрок.method_23321()) <= (double)44.0F && Math.abs((double)дом.низ() - игрок.method_23318()) <= (double)44.0F && игрок.method_51469().method_14178().method_21730((int)Math.floor(дом.x()) >> 4, (int)Math.floor(дом.z()) >> 4) != null;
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

   public void save(class_2487 tag) {
      tag.method_10569("ДомНочей", this.ночей);
      tag.method_10549("ДомДругойX", this.другойX);
      tag.method_10549("ДомДругойZ", this.другойZ);
      tag.method_10544("ДомДень", this.день);
      if (this.дом != null) {
         class_2487 д = new class_2487();
         д.method_10549("x", this.дом.x());
         д.method_10549("z", this.дом.z());
         д.method_10569("низ", this.дом.низ());
         д.method_10569("верх", this.дом.верх());
         д.method_10566("углыX", new class_2495(биты(this.дом.углыX())));
         д.method_10566("углыZ", new class_2495(биты(this.дом.углыZ())));
         д.method_10582("ступень", this.дом.ступень().name());
         д.method_10549("вероятность", this.дом.вероятность());
         д.method_10556("ночует", this.дом.ночует());
         д.method_10544("с", this.дом.с());
         if (this.дом.чей() != null) {
            д.method_25927("чей", this.дом.чей());
         }

         tag.method_10566("Дом", д);
      }
   }

   public void load(class_2487 tag) {
      this.дом = null;
      this.ждёт = null;
      this.ночей = tag.method_10550("ДомНочей");
      this.другойX = tag.method_10574("ДомДругойX");
      this.другойZ = tag.method_10574("ДомДругойZ");
      this.день = tag.method_10545("ДомДень") ? tag.method_10537("ДомДень") : -1L;
      if (tag.method_10545("Дом")) {
         class_2487 д = tag.method_10562("Дом");

         HomeGuess.Ступень ступень;
         try {
            ступень = HomeGuess.Ступень.valueOf(д.method_10558("ступень"));
         } catch (IllegalArgumentException var5) {
            ступень = HomeGuess.Ступень.ПОСТРОЙКА;
         }

         this.дом = new Дом(д.method_10574("x"), д.method_10574("z"), д.method_10550("низ"), д.method_10550("верх"), числа(д.method_10561("углыX")), числа(д.method_10561("углыZ")), ступень, д.method_10574("вероятность"), д.method_10577("ночует"), д.method_10537("с"), д.method_25928("чей") ? д.method_25926("чей") : null);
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
