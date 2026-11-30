package net.donila.friend.fabric.place;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.class_18;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_3218;
import net.minecraft.class_4284;
import net.minecraft.class_7225;

public final class Book extends class_18 {
   private static final String FILE = "mcfriend_места";
   private static final class_18.class_8645<Book> FACTORY;
   public static final long FRESH = 6000L;
   public static final int LIMIT = 2000;
   private final Map<class_2338, Note> notes = new HashMap();
   private long tidied = Long.MIN_VALUE;
   private static final long TIDY_EVERY = 20L;

   public static Book of(class_3218 level) {
      return (Book)level.method_17983().method_17924(FACTORY, "mcfriend_места");
   }

   public class_2487 method_75(class_2487 tag, class_7225.class_7874 lookup) {
      this.save(tag);
      return tag;
   }

   public void own(class_2338 where, Whose whose) {
      if (whose == Whose.UNKNOWN) {
         Note note = (Note)this.notes.get(where);
         if (note != null) {
            note.whose = Whose.UNKNOWN;
            if (note.empty()) {
               this.notes.remove(where);
            }
         }

      } else {
         this.at(where).whose = whose;
         this.method_80();
      }
   }

   public class_2338 nearestOwn(class_2338 from, double radius, Predicate<class_2338> fits) {
      class_2338 best = null;
      double closest = radius * radius;

      for(Map.Entry<class_2338, Note> one : this.notes.entrySet()) {
         if (((Note)one.getValue()).whose == Whose.OWN) {
            double away = ((class_2338)one.getKey()).method_10262(from);
            if (!(away > closest) && (fits == null || fits.test((class_2338)one.getKey()))) {
               closest = away;
               best = (class_2338)one.getKey();
            }
         }
      }

      return best;
   }

   public Whose whose(class_2338 where) {
      Note note = (Note)this.notes.get(where);
      return note == null ? Whose.UNKNOWN : note.whose;
   }

   public void looked(class_2338 where, Set<String> found, long now) {
      Note note = this.at(where);
      note.lookedAt = now;
      note.found = found != null && !found.isEmpty() ? Set.copyOf(found) : Set.of();
      this.maybeTidy(now);
   }

   public long since(class_2338 where, long now) {
      Note note = (Note)this.notes.get(where);
      return note != null && note.lookedAt >= 0L && now - note.lookedAt <= 6000L ? now - note.lookedAt : -1L;
   }

   public boolean found(class_2338 where, String mark, long now) {
      return this.since(where, now) < 0L ? false : ((Note)this.notes.get(where)).found.contains(mark);
   }

   public class_2338 nearest(class_2338 from, String mark, long now) {
      class_2338 best = null;
      double closest = Double.MAX_VALUE;

      for(Map.Entry<class_2338, Note> one : this.notes.entrySet()) {
         if (((Note)one.getValue()).found.contains(mark) && this.since((class_2338)one.getKey(), now) >= 0L) {
            double away = ((class_2338)one.getKey()).method_10262(from);
            if (away < closest) {
               closest = away;
               best = (class_2338)one.getKey();
            }
         }
      }

      return best;
   }

   private void maybeTidy(long now) {
      if (this.notes.size() > 2000 || now - this.tidied >= 20L) {
         this.tidy(now);
      }

   }

   public void tidy(long now) {
      this.tidied = now;
      Iterator<Map.Entry<class_2338, Note>> walk = this.notes.entrySet().iterator();
      int shortOnes = 0;

      while(walk.hasNext()) {
         Note note = (Note)((Map.Entry)walk.next()).getValue();
         if (note.lookedAt >= 0L && now - note.lookedAt > 6000L) {
            note.lookedAt = -1L;
            note.found = Set.of();
         }

         if (note.empty()) {
            walk.remove();
         } else if (note.lookedAt >= 0L) {
            ++shortOnes;
         }
      }

      if (shortOnes > 2000) {
         this.notes.entrySet().stream().filter((one) -> ((Note)one.getValue()).lookedAt >= 0L).sorted((a, b) -> Long.compare(((Note)a.getValue()).lookedAt, ((Note)b.getValue()).lookedAt)).limit((long)(shortOnes - 2000)).toList().forEach((one) -> {
            ((Note)one.getValue()).lookedAt = -1L;
            ((Note)one.getValue()).found = Set.of();
            if (((Note)one.getValue()).empty()) {
               this.notes.remove(one.getKey());
            }

         });
      }
   }

   public int size() {
      return this.notes.size();
   }

   public void save(class_2487 tag) {
      class_2499 list = new class_2499();

      for(Map.Entry<class_2338, Note> one : this.notes.entrySet()) {
         if (((Note)one.getValue()).whose != Whose.UNKNOWN) {
            class_2487 note = new class_2487();
            note.method_10569("х", ((class_2338)one.getKey()).method_10263());
            note.method_10569("у", ((class_2338)one.getKey()).method_10264());
            note.method_10569("з", ((class_2338)one.getKey()).method_10260());
            note.method_10582("чьё", ((Note)one.getValue()).whose.name());
            list.add(note);
         }
      }

      tag.method_10566("Места", list);
   }

   public void load(class_2487 tag) {
      this.notes.clear();
      class_2499 list = tag.method_10554("Места", 10);

      for(int i = 0; i < list.size(); ++i) {
         class_2487 note = list.method_10602(i);

         Whose whose;
         try {
            whose = Whose.valueOf(note.method_10558("чьё"));
         } catch (IllegalArgumentException var7) {
            continue;
         }

         this.at(new class_2338(note.method_10550("х"), note.method_10550("у"), note.method_10550("з"))).whose = whose;
      }

   }

   private Note at(class_2338 where) {
      return (Note)this.notes.computeIfAbsent(where.method_10062(), (any) -> new Note());
   }

   public String say(class_2338 where, long now) {
      Note note = (Note)this.notes.get(where);
      if (note == null) {
         return "ничего не знаю";
      } else {
         StringBuilder out = new StringBuilder();
         String var10001;
         switch (note.whose.ordinal()) {
            case 0 -> var10001 = "твой";
            case 1 -> var10001 = "чужой";
            case 2 -> var10001 = "чей — не знаю";
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         out.append(var10001);
         long since = this.since(where, now);
         if (since < 0L) {
            return out.append(", не заглядывал").toString();
         } else {
            out.append(", заглядывал ").append(since / 20L).append(" с назад");
            if (!note.found.isEmpty()) {
               out.append(", видел: ").append(String.join(", ", new HashSet(note.found)));
            } else {
               out.append(", пусто");
            }

            return out.toString();
         }
      }
   }

   static {
      FACTORY = new class_18.class_8645(Book::new, (tag, lookup) -> {
         Book book = new Book();
         book.load(tag);
         return book;
      }, class_4284.field_45079);
   }

   public static enum Whose {
      OWN,
      FOREIGN,
      UNKNOWN;

      // $FF: synthetic method
      private static Whose[] $values() {
         return new Whose[]{OWN, FOREIGN, UNKNOWN};
      }
   }

   private static final class Note {
      Whose whose;
      long lookedAt;
      Set<String> found;

      private Note() {
         this.whose = Whose.UNKNOWN;
         this.lookedAt = -1L;
         this.found = Set.of();
      }

      boolean empty() {
         return this.whose == Whose.UNKNOWN && this.lookedAt < 0L;
      }
   }
}
