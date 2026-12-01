package net.donila.friend.task;

import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;


import java.util.List;
import net.donila.friend.McFriendFabric;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Route;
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
      return who.шахта().ждётУВхода(who) && !who.isSleeping() && !who.вОбмороке();
   }

   public void begin(BoryaEntity who) {
      this.trip = -1;
      this.стоитДо = 0L;
      this.идтиНеРаньше = 0L;
      this.неВышло = 0;
      this.делает = "";
      this.строю = false;
      this.смерил = false;
      McFriendFabric.LOGGER.info("Боря: ты внизу — жду у входа {}", who.шахта().вход().toShortString());
   }

   public void tick(BoryaEntity who) {
      BlockPos вход = who.шахта().вход();
      if (вход != null) {
         Level var4 = who.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var4;
            boolean идёт = this.trip >= 0 && who.trip() == this.trip;
            double отВхода = Math.hypot(who.getX() - (double)вход.getX() - (double)0.5F, who.getZ() - (double)вход.getZ() - (double)0.5F);
            if (!(отВхода > (double)6.0F) && !Where.вШахте(мир, who.blockPosition())) {
               this.неВышло = 0;
               this.строю = false;
               if (идёт) {
                  return;
               }

               this.делает = "ждёт";
               this.осмотр.tick(who);
               if (мир.getGameTime() < this.стоитДо) {
                  return;
               }

               who.hurry(false);
               who.вплавь(false);
               who.строить(false);
               BlockPos куда = Spots.wander(мир, Spots.of(мир), who, Vec3.atBottomCenterOf(вход), (double)4.0F, (double)12.0F, (double)12.0F, 16, 6);
               if (куда != null && мир.getGameTime() >= this.идтиНеРаньше && !Where.вШахте(мир, куда) && who.sendTo(куда)) {
                  this.trip = who.trip();
                  this.осмотр.сброс(who);
                  this.делает = "бродит у входа";
                  this.идтиНеРаньше = мир.getGameTime() + 40L;
               }

               this.стоитДо = мир.getGameTime() + 100L + (long)who.getRandom().nextInt(300);
               return;
            }

            if (мир.getGameTime() % 20L == 0L && this.неВышло > 1 && Where.вШахте(мир, who.blockPosition()) && Teleport.наверх(who, вход)) {
               this.trip = -1;
               this.неВышло = 0;
               return;
            }

            if (!идёт && мир.getGameTime() >= this.идтиНеРаньше) {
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

               this.идтиНеРаньше = мир.getGameTime() + (long)(this.неВышло > 1 ? 200 : 40);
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

   private void смерить(BoryaEntity who, BlockPos вход) {
      Route дорога = who.getRoute();
      if (дорога != null && !дорога.isEmpty()) {
         this.смерил = true;
         if (who.естьЧемСтроить()) {
            List<BlockPos> клетки = дорога.positions();
            double пешком = (double)0.0F;

            for(int i = 1; i < клетки.size(); ++i) {
               пешком += Math.sqrt(((BlockPos)клетки.get(i)).distSqr((Vec3i)клетки.get(i - 1)));
            }

            пешком += Math.sqrt(((BlockPos)клетки.get(клетки.size() - 1)).distSqr(вход));
            double прямо = Math.sqrt(who.blockPosition().distSqr(вход));
            if (!(пешком <= прямо * (double)2.5F + (double)12.0F)) {
               this.строю = true;
               who.строить(true);
               this.trip = who.sendTo(вход) ? who.trip() : -1;
               McFriendFabric.LOGGER.info("Боря: ко входу {} пешком {} бл в обход, по прямой {} — лезу напрямик, блоки ставлю, как за тобой; я в {}", new Object[]{вход.toShortString(), Math.round(пешком), Math.round(прямо), who.blockPosition().toShortString()});
            }
         }
      }
   }

   public boolean done(BoryaEntity who) {
      return !this.claims(who);
   }
}
