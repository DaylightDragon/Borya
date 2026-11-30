package net.donila.friend.fabric.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Route;
import net.donila.friend.task.Teleport;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_3218;

public final class УВхода implements Task {
   static final int RANK = 0;
   static final double ВОКРУГ = (double)12.0F;
   private static final double ДОШЁЛ = (double)6.0F;
   private static final int СТОЯТЬ_ОТ = 100;
   private static final int СТОЯТЬ_ДО = 400;
   private final Survey осмотр = new Survey();
   private int trip = -1;
   private long стоитДо;
   private long идтиНеРаньше;
   private int неВышло;
   private String делает = "";
   public static volatile boolean БЕЗ_СТРОЙКИ;
   static final double ОБХОД_В = (double)2.5F;
   static final double ОБХОД_ЕЩЁ = (double)12.0F;
   private boolean строю;
   private boolean смерил;

   public String name() {
      return "ждёт у входа";
   }

   public int rank() {
      return 0;
   }

   public String doing() {
      return this.делает;
   }

   public boolean claims(BoryaEntity who) {
      return who.шахта().ждётУВхода(who) && !who.method_6113() && !who.вОбмороке();
   }

   public void begin(BoryaEntity who) {
      this.trip = -1;
      this.стоитДо = 0L;
      this.идтиНеРаньше = 0L;
      this.неВышло = 0;
      this.делает = "";
      this.строю = false;
      this.смерил = false;
      McFriend.LOGGER.info("Боря: ты внизу — жду у входа {}", who.шахта().вход().method_23854());
   }

   public void tick(BoryaEntity who) {
      class_2338 вход = who.шахта().вход();
      if (вход != null) {
         class_1937 var4 = who.method_37908();
         if (var4 instanceof class_3218) {
            class_3218 мир = (class_3218)var4;
            boolean идёт = this.trip >= 0 && who.trip() == this.trip;
            double отВхода = Math.hypot(who.method_23317() - (double)вход.method_10263() - (double)0.5F, who.method_23321() - (double)вход.method_10260() - (double)0.5F);
            if (!(отВхода > (double)6.0F) && !Where.вШахте(мир, who.method_24515())) {
               this.неВышло = 0;
               this.строю = false;
               if (идёт) {
                  return;
               }

               this.делает = "ждёт";
               this.осмотр.tick(who);
               if (мир.method_8510() < this.стоитДо) {
                  return;
               }

               who.hurry(false);
               who.вплавь(false);
               who.строить(false);
               class_2338 куда = Spots.wander(мир, Spots.of(мир), who, class_243.method_24955(вход), (double)4.0F, (double)12.0F, (double)12.0F, 16, 6);
               if (куда != null && мир.method_8510() >= this.идтиНеРаньше && !Where.вШахте(мир, куда) && who.sendTo(куда)) {
                  this.trip = who.trip();
                  this.осмотр.сброс(who);
                  this.делает = "бродит у входа";
                  this.идтиНеРаньше = мир.method_8510() + 40L;
               }

               this.стоитДо = мир.method_8510() + 100L + (long)who.method_59922().method_43048(300);
               return;
            }

            if (мир.method_8510() % 20L == 0L && this.неВышло > 1 && Where.вШахте(мир, who.method_24515()) && Teleport.наверх(who, вход)) {
               this.trip = -1;
               this.неВышло = 0;
               return;
            }

            if (!идёт && мир.method_8510() >= this.идтиНеРаньше) {
               if (this.trip >= 0) {
                  ++this.неВышло;
               }

               who.hurry(true);
               who.вплавь(!Tiredness.устал(who));
               who.строить(this.строю && who.естьЧемСтроить());
               this.trip = who.sendTo(вход) ? who.trip() : -1;
               this.смерил = false;
               if (this.trip < 0) {
                  ++this.неВышло;
               }

               this.идтиНеРаньше = мир.method_8510() + (long)(this.неВышло > 1 ? 200 : 40);
               this.делает = this.неВышло > 1 ? "не может дойти ко входу" : "идёт ко входу";
            } else if (идёт && !this.смерил && !this.строю && !БЕЗ_СТРОЙКИ && !who.ищетДорогу()) {
               this.смерить(who, вход);
            }

            return;
         }
      }

   }

   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      who.hurry(false);
      who.вплавь(false);
      who.строить(false);
      this.осмотр.сброс(who);
      this.trip = -1;
   }

   private void смерить(BoryaEntity who, class_2338 вход) {
      Route дорога = who.getRoute();
      if (дорога != null && !дорога.isEmpty()) {
         this.смерил = true;
         if (who.естьЧемСтроить()) {
            List<class_2338> клетки = дорога.positions();
            double пешком = (double)0.0F;

            for(int i = 1; i < клетки.size(); ++i) {
               пешком += Math.sqrt(((class_2338)клетки.get(i)).method_10262((class_2382)клетки.get(i - 1)));
            }

            пешком += Math.sqrt(((class_2338)клетки.get(клетки.size() - 1)).method_10262(вход));
            double прямо = Math.sqrt(who.method_24515().method_10262(вход));
            if (!(пешком <= прямо * (double)2.5F + (double)12.0F)) {
               this.строю = true;
               who.строить(true);
               this.trip = who.sendTo(вход) ? who.trip() : -1;
               McFriend.LOGGER.info("Боря: ко входу {} пешком {} бл в обход, по прямой {} — лезу напрямик, блоки ставлю, как за тобой; я в {}", new Object[]{вход.method_23854(), Math.round(пешком), Math.round(прямо), who.method_24515().method_23854()});
            }
         }
      }
   }

   public boolean done(BoryaEntity who) {
      return !this.claims(who);
   }
}
