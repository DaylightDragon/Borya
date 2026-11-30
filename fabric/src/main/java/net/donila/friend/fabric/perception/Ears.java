package net.donila.friend.fabric.perception;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.class_1297;
import net.minecraft.class_1538;
import net.minecraft.class_1541;
import net.minecraft.class_1548;
import net.minecraft.class_1701;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_5321;
import net.minecraft.class_5709;
import net.minecraft.class_5712;
import net.minecraft.class_5714;
import net.minecraft.class_5716;
import net.minecraft.class_6880;
import net.minecraft.class_1297.class_5529;

public final class Ears implements class_5714 {
   public static final int СЛЫШНО = 16;
   private static final int ПОМНИТ = 100;
   private static final int НЕ_БОЛЬШЕ = 32;
   private final class_5716 где;
   private final ArrayDeque<Звук> звуки = new ArrayDeque();
   private static final List<class_6880.class_6883<class_5712>> СЛУШАЕМ;
   public static final int МОЛНИЮ_СЛЫШНО = 48;
   public static final int ВЗРЫВ_СЛЫШНО = 25;
   private final List<class_1297> вотВот = new ArrayList();
   private final LinkedHashSet<Integer> молнии = new LinkedHashSet();

   public Ears(class_1297 who) {
      this.где = new class_5709(who, 1.0F);
   }

   public class_5716 method_32946() {
      return this.где;
   }

   public int method_32948() {
      return 16;
   }

   private static boolean слушаем(class_6880<class_5712> что) {
      for(class_6880.class_6883<class_5712> какой : СЛУШАЕМ) {
         if (что.method_40225(какой.method_40237())) {
            return true;
         }
      }

      return false;
   }

   public void взрывы(class_1297 who) {
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         long var8 = мир.method_8510();

         for(class_1297 был : this.вотВот) {
            if (был.method_35049() == class_5529.field_26999) {
               class_243 где = был.method_19538();
               if (!this.есть(var8, (з) -> з.это(class_5712.field_28178) && var8 - з.когда() <= 2L && з.где().method_1022(где) < (double)4.0F)) {
                  this.запомнить(new Звук(class_5712.field_28178, где, был, var8));
               }
            }
         }

         this.вотВот.clear();
         this.вотВот.addAll(мир.method_8333(who, who.method_5829().method_1014((double)25.0F), (кто) -> кто.method_5739(who) <= 25.0F && рванёт(кто)));
      }
   }

   private static boolean рванёт(class_1297 кто) {
      if (!кто.method_5805()) {
         return false;
      } else if (кто instanceof class_1541) {
         class_1541 динамит = (class_1541)кто;
         return динамит.method_6969() <= 2;
      } else if (кто instanceof class_1548) {
         class_1548 крипер = (class_1548)кто;
         return крипер.method_7003(1.0F) >= 1.0F;
      } else {
         boolean var10000;
         if (кто instanceof class_1701) {
            class_1701 вагонетка = (class_1701)кто;
            if (вагонетка.method_7578() && вагонетка.method_7577() <= 2) {
               var10000 = true;
               return var10000;
            }
         }

         var10000 = false;
         return var10000;
      }
   }

   public void небо(class_1297 who) {
      class_1937 var3 = who.method_37908();
      if (var3 instanceof class_3218 мир) {
         for(class_1538 удар : мир.method_8390(class_1538.class, who.method_5829().method_1014((double)48.0F), (ударx) -> ударx.method_5805() && ударx.method_5739(who) <= 48.0F)) {
            if (this.молнии.add(удар.method_5628())) {
               while(this.молнии.size() > 16) {
                  Iterator<Integer> и = this.молнии.iterator();
                  и.next();
                  и.remove();
               }

               this.запомнить(new Звук(class_5712.field_28152, удар.method_19538(), удар, мир.method_8510()));
            }
         }

      }
   }

   public boolean method_32947(class_3218 мир, class_6880<class_5712> что, class_5712.class_7397 откуда, class_243 где) {
      if (!слушаем(что)) {
         return false;
      } else {
         this.запомнить(new Звук(что, где, откуда.comp_713(), мир.method_8510()));
         return true;
      }
   }

   private void запомнить(Звук з) {
      this.забыть(з.когда());
      this.звуки.addLast(з);

      while(this.звуки.size() > 32) {
         this.звуки.removeFirst();
      }

   }

   public boolean есть(long сейчас, Predicate<Звук> какой) {
      this.забыть(сейчас);

      for(Звук з : this.звуки) {
         if (какой.test(з)) {
            return true;
         }
      }

      return false;
   }

   public Звук найти(long сейчас, Predicate<Звук> какой) {
      this.забыть(сейчас);

      for(Звук з : this.звуки) {
         if (какой.test(з)) {
            return з;
         }
      }

      return null;
   }

   public Звук взять(long сейчас, Predicate<Звук> какой) {
      this.забыть(сейчас);
      Iterator<Звук> и = this.звуки.iterator();

      while(и.hasNext()) {
         Звук з = (Звук)и.next();
         if (какой.test(з)) {
            и.remove();
            return з;
         }
      }

      return null;
   }

   private void забыть(long сейчас) {
      while(!this.звуки.isEmpty() && сейчас - ((Звук)this.звуки.peekFirst()).когда() > 100L) {
         this.звуки.removeFirst();
      }

   }

   public static String словами(class_6880<class_5712> что) {
      return (String)что.method_40230().map(class_5321::method_29177).map(Object::toString).orElse("?");
   }

   static {
      СЛУШАЕМ = List.of(class_5712.field_28178, class_5712.field_28727, class_5712.field_28165, class_5712.field_28164, class_5712.field_28176, class_5712.field_28168, class_5712.field_28735);
   }

   public static record Звук(class_6880<class_5712> что, class_243 где, class_1297 кто, long когда) {
      public boolean это(class_6880.class_6883<class_5712> какой) {
         return this.что.method_40225(какой.method_40237());
      }
   }
}
