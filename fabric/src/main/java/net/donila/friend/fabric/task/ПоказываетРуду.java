package net.donila.friend.fabric.task;

import java.util.Set;
import java.util.stream.Collectors;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_243;

public final class ПоказываетРуду implements Task {
   static final int RANK = 11;
   static final int НА_ХОДУ = 30;
   static final int ТЫ_СТОИШЬ = 30;
   static final double ТЫ_ПОШЁЛ = 0.6;
   static final int ПЕРЕВОДИТ = 40;
   static final int ДОЛЬШЕ = 200;
   static final int ПОСЛЕ_ФРАЗЫ = 120;
   static final double ОТ_РУДЫ = (double)5.0F;
   private ПодЗемлёй.Показ показ;
   private class_1657 ты;
   private int с;
   private int договорилВ = -1;
   private boolean кончил;
   private class_243 тыГде;
   private int тыСтоишьС;
   private class_2338 кРуде;
   private int trip = -1;
   private boolean наТебя;
   private int перевестиВ;

   public String name() {
      return "показывает руду";
   }

   public String doing() {
      return this.кРуде != null ? "подошёл к руде" : "глядит на руду";
   }

   public int rank() {
      return 11;
   }

   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         return who.подЗемлёй().ждёт() != null && ПодЗемлёй.свободен(who) && твой(who) != null && !who.bubble().говорит() && !who.тебяНеВидит(this) && who.подЗемлёй().показГоден(who, (double)5.0F);
      }
   }

   private static class_1657 твой(BoryaEntity who) {
      return who.method_37908().method_8604(who.method_23317(), who.method_23318(), who.method_23321(), (double)16.0F, (кто) -> class_1301.field_6155.test(кто) && кто.method_5805());
   }

   public void begin(BoryaEntity who) {
      this.показ = who.подЗемлёй().взятьСейчас(who);
      this.ты = твой(who);
      this.с = who.field_6012;
      this.кончил = this.показ == null || this.ты == null;
      this.кРуде = null;
      this.trip = -1;
      this.наТебя = false;
      this.перевестиВ = who.field_6012 + 40;
      this.договорилВ = -1;
      if (!this.кончил) {
         this.тыГде = this.ты.method_19538();
         this.тыСтоишьС = who.field_6012;
         who.stop();
         who.присесть(true);
         who.смотретьПокаГоворит(this.показ.точка(), this);
         who.bubble().неДальше(this, who.method_19538(), (double)5.0F);
         Set<String> нужно = this.показ.нужно().contains("под") ? (Set)this.показ.нужно().stream().filter((м) -> !"под".equals(м)).collect(Collectors.toUnmodifiableSet()) : this.показ.нужно();
         if (!Remark.сказать(who, this.показ.вид(), this, this.показ.нужно(), нужно, this.показ.слова(), this.показ.взгляд(), this.показ.голос())) {
            who.bubble().безМеста(this);
            this.кончил = true;
         } else {
            who.кирка().показал(who, this.показ.где(), ПодЗемлёй.руда(who.method_37908().method_8320(this.показ.где())));
            McFriend.LOGGER.info("Боря: под землёй — показываю руду {}, {}", this.показ.нужно(), this.показ.где().method_23854());
         }
      }
   }

   public void tick(BoryaEntity who) {
      if (!this.кончил && this.показ != null && this.ты != null) {
         int сейчас = who.field_6012;
         if (this.договорилВ < 0 && !who.bubble().моя(this)) {
            this.договорилВ = сейчас;
         }

         class_243 точка = this.показ.точка();
         boolean идёшь = this.ты.method_19538().method_1022(this.тыГде) > 0.6;
         if (идёшь) {
            this.тыГде = this.ты.method_19538();
            this.тыСтоишьС = сейчас;
            if (this.кРуде != null || сейчас - this.с >= 30 && !who.bubble().моя(this)) {
               this.кончил = true;
               return;
            }
         }

         boolean лава = Lines.ШАХТА_ЛАВА_У.equals(this.показ.вид()) || Lines.ШАХТА_ЛАВА_ЗА.equals(this.показ.вид());
         if (this.кРуде == null && !идёшь && !лава && сейчас - this.тыСтоишьС >= 30 && !who.bubble().говорит()) {
            this.кРуде = this.клеткаУРуды(who);
            if (this.кРуде == null) {
               this.кончил = true;
               return;
            }

            who.присесть(false);
            who.sendTo(this.кРуде);
            this.trip = who.trip();
         }

         boolean уРуды = this.кРуде != null && who.method_19538().method_1022(class_243.method_24955(this.кРуде)) <= 1.2;
         if (this.кРуде != null && !уРуды) {
            Gaze.at(who, точка);
         } else if (уРуды) {
            who.присесть(true);
            if (сейчас >= this.перевестиВ) {
               this.наТебя = !this.наТебя;
               this.перевестиВ = сейчас + 40;
            }

            Gaze.at(who, this.наТебя ? this.ты.method_33571() : точка);
         } else {
            who.присесть(true);
            Gaze.at(who, точка);
         }
      }
   }

   private class_2338 клеткаУРуды(BoryaEntity who) {
      class_2338 руда = this.показ.где();
      class_243 центр = class_243.method_24953(руда);
      class_2338 лучшая = null;
      double лучшаяКРуде = Double.MAX_VALUE;

      for(int dx = -2; dx <= 2; ++dx) {
         for(int dy = -2; dy <= 1; ++dy) {
            for(int dz = -2; dz <= 2; ++dz) {
               class_2338 к = руда.method_10069(dx, dy, dz);
               if (!к.equals(руда) && Terrain.standable(who.method_37908(), к, (double)who.method_17682())) {
                  double кРуде = class_243.method_24955(к).method_1031((double)0.0F, (double)0.5F, (double)0.0F).method_1022(центр);
                  if (лучшая == null || кРуде < лучшаяКРуде - 0.01 || кРуде < лучшаяКРуде + 0.01 && к.method_10262(who.method_24515()) < лучшая.method_10262(who.method_24515())) {
                     лучшая = к;
                     лучшаяКРуде = кРуде;
                  }
               }
            }
         }
      }

      return лучшая;
   }

   public boolean done(BoryaEntity who) {
      return this.кончил || this.ты == null || !this.ты.method_5805() || (double)who.method_5739(this.ты) > (double)16.0F || who.field_6012 - this.с > 200 && this.договорилВ >= 0 && who.field_6012 - this.договорилВ > 120;
   }

   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      who.присесть(false);
      if (this.показ != null) {
         Gaze.отпустить(who, this.показ.точка());
      }

      this.показ = null;
      this.ты = null;
      this.кРуде = null;
      this.trip = -1;
   }
}
