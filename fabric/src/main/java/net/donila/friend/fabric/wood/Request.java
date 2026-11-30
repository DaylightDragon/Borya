package net.donila.friend.fabric.wood;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2501;

public final class Request {
   public UUID чей;
   public class_2338 откуда;
   public int сколько;
   public int нарублено;
   public Шаг шаг;
   public class_2338 дерево;
   public final LongArrayList брёвнаДерева;
   public boolean деревоГигант;
   public boolean деревоТвоё;
   public boolean можноТвоё;
   public boolean руками;
   public boolean просилТопор;
   public long ждётДо;
   public boolean заМной;
   public boolean далеко;
   public String бросил;
   public final LongOpenHashSet нельзя;
   public final List<class_2338> столб;
   public final List<class_2338> мост;
   public final List<class_2338> ямки;
   public class_2338 сундук;
   public int вСундуке;
   public boolean ужеГоворил;
   public int выбрано;
   public String вопрос;
   public String ответ;
   public boolean помощь;
   public boolean взялсяРядом;
   public boolean далекоСказал;
   public boolean ушёл;
   public boolean убежал;
   public boolean другаяСказал;
   public boolean спал;
   public long ждуСпускаДо;
   public boolean ждалСпуска;
   public long неРаньше;
   public boolean столбКТебе;
   public boolean мимоТебя;
   public boolean себе;
   public int кубик;
   public static final int ПРОСИТ = 1;
   public static final int САМ = 2;
   public boolean делаетТопор;
   public int тебе;
   public int себеНадо;
   public int своих;
   public int своихПалок;
   public boolean сменилась;
   public int переменБыло;
   public class_243 идуОткуда;
   public static final String ТОПОР = "топор";
   public static final String ТВОЁ = "твоё";
   public static final String СУНДУК = "сундук";
   public static final String РУКАМИ = "руками";
   public static final String МОЖНО = "можно";
   public static final String НЕЛЬЗЯ = "нельзя";
   public static final String ОТДАЙ = "отдай";
   public static final String ПУСТЬ = "пусть";

   public Request(UUID чей, class_2338 откуда) {
      this.шаг = Шаг.ТОПОР;
      this.брёвнаДерева = new LongArrayList();
      this.ждётДо = -1L;
      this.бросил = "";
      this.нельзя = new LongOpenHashSet();
      this.столб = new ArrayList();
      this.мост = new ArrayList();
      this.ямки = new ArrayList();
      this.вопрос = "";
      this.ответ = "";
      this.ждуСпускаДо = -1L;
      this.неРаньше = -1L;
      this.тебе = -1;
      this.переменБыло = -1;
      this.чей = чей;
      this.откуда = откуда.method_10062();
   }

   public boolean идёт() {
      return this.шаг != Шаг.ДОЛОЖИТЬ && this.шаг != Шаг.ПРИ_ВСТРЕЧЕ && this.шаг != Шаг.МЕСТО;
   }

   public class_2487 save() {
      class_2487 t = new class_2487();
      t.method_25927("who", this.чей);
      t.method_10544("from", this.откуда.method_10063());
      t.method_10569("want", this.сколько);
      t.method_10569("have", this.нарублено);
      t.method_10582("step", this.шаг.name());
      if (this.дерево != null) {
         t.method_10544("tree", this.дерево.method_10063());
      }

      t.method_10556("yours", this.можноТвоё);
      t.method_10556("hands", this.руками);
      t.method_10556("asked", this.просилТопор);
      t.method_10544("until", this.ждётДо);
      t.method_10556("follow", this.заМной);
      t.method_10556("far", this.далеко);
      t.method_10582("quit", this.бросил);
      t.method_10566("no", new class_2501(this.нельзя.toLongArray()));
      t.method_10566("pillar", new class_2501(this.столб.stream().mapToLong(class_2338::method_10063).toArray()));
      t.method_10566("bridge", new class_2501(this.мост.stream().mapToLong(class_2338::method_10063).toArray()));
      t.method_10566("holes", new class_2501(this.ямки.stream().mapToLong(class_2338::method_10063).toArray()));
      if (this.сундук != null) {
         t.method_10544("chest", this.сундук.method_10063());
         t.method_10569("inChest", this.вСундуке);
      }

      t.method_10556("already", this.ужеГоворил);
      t.method_10569("chosen", this.выбрано);
      t.method_10582("question", this.вопрос);
      t.method_10582("answer", this.ответ);
      t.method_10556("slept", this.спал);
      t.method_10556("help", this.помощь);
      t.method_10566("treeLogs", new class_2501(this.брёвнаДерева.toLongArray()));
      t.method_10556("treeGiant", this.деревоГигант);
      t.method_10556("treeYours", this.деревоТвоё);
      t.method_10556("helpStarted", this.взялсяРядом);
      t.method_10556("helpFarSaid", this.далекоСказал);
      t.method_10556("helpYouLeft", this.ушёл);
      t.method_10556("helpYouRan", this.убежал);
      t.method_10544("waitDown", this.ждуСпускаДо);
      t.method_10556("waitedDown", this.ждалСпуска);
      t.method_10544("notBefore", this.неРаньше);
      t.method_10556("pillarToYou", this.столбКТебе);
      t.method_10556("pastYou", this.мимоТебя);
      t.method_10556("self", this.себе);
      t.method_10569("die", this.кубик);
      t.method_10556("makeAxe", this.делаетТопор);
      t.method_10569("yourShare", this.тебе);
      t.method_10569("selfNeed", this.себеНадо);
      t.method_10569("ownLogs", this.своих);
      t.method_10569("ownSticks", this.своихПалок);
      return t;
   }

   public static Request load(class_2487 t) {
      Request р = new Request(t.method_25926("who"), class_2338.method_10092(t.method_10537("from")));
      р.сколько = t.method_10550("want");
      р.нарублено = t.method_10550("have");

      try {
         р.шаг = Шаг.valueOf(t.method_10558("step"));
      } catch (IllegalArgumentException var7) {
         р.шаг = Шаг.ИСКАТЬ;
      }

      р.дерево = t.method_10573("tree", 4) ? class_2338.method_10092(t.method_10537("tree")) : null;
      р.можноТвоё = t.method_10577("yours");
      р.руками = t.method_10577("hands");
      р.просилТопор = t.method_10577("asked");
      р.ждётДо = t.method_10537("until");
      р.заМной = t.method_10577("follow");
      р.далеко = t.method_10577("far");
      р.бросил = t.method_10558("quit");

      for(long к : t.method_10565("no")) {
         р.нельзя.add(к);
      }

      for(long к : t.method_10565("bridge")) {
         р.мост.add(class_2338.method_10092(к));
      }

      for(long к : t.method_10565("pillar")) {
         р.столб.add(class_2338.method_10092(к));
      }

      for(long к : t.method_10565("holes")) {
         р.ямки.add(class_2338.method_10092(к));
      }

      if (t.method_10573("chest", 4)) {
         р.сундук = class_2338.method_10092(t.method_10537("chest"));
         р.вСундуке = t.method_10550("inChest");
      }

      р.ужеГоворил = t.method_10577("already");
      р.выбрано = t.method_10550("chosen");
      р.вопрос = t.method_10558("question");
      р.ответ = t.method_10558("answer");
      р.спал = t.method_10577("slept");
      р.помощь = t.method_10577("help");

      for(long к : t.method_10565("treeLogs")) {
         р.брёвнаДерева.add(к);
      }

      р.деревоГигант = t.method_10577("treeGiant");
      р.деревоТвоё = t.method_10577("treeYours");
      р.взялсяРядом = t.method_10577("helpStarted");
      р.далекоСказал = t.method_10577("helpFarSaid");
      р.ушёл = t.method_10577("helpYouLeft");
      р.убежал = t.method_10577("helpYouRan");
      р.ждуСпускаДо = t.method_10545("waitDown") ? t.method_10537("waitDown") : -1L;
      р.ждалСпуска = t.method_10577("waitedDown");
      р.неРаньше = t.method_10545("notBefore") ? t.method_10537("notBefore") : -1L;
      р.столбКТебе = t.method_10577("pillarToYou");
      р.мимоТебя = t.method_10577("pastYou");
      р.себе = t.method_10577("self");
      р.кубик = t.method_10550("die");
      р.делаетТопор = t.method_10577("makeAxe");
      р.тебе = t.method_10545("yourShare") ? t.method_10550("yourShare") : -1;
      р.себеНадо = t.method_10550("selfNeed");
      р.своих = t.method_10550("ownLogs");
      р.своихПалок = t.method_10550("ownSticks");
      return р;
   }

   public static enum Шаг {
      ТОПОР,
      ИСКАТЬ,
      СПРОСИТЬ,
      ИДТИ,
      РУБИТЬ,
      СПУСК,
      ОТДАТЬ,
      СУНДУК,
      ПРЯТАТЬСЯ,
      ДОЛОЖИТЬ,
      ПРИ_ВСТРЕЧЕ,
      МЕСТО,
      ЖДАТЬ,
      КРАФТ;

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{ТОПОР, ИСКАТЬ, СПРОСИТЬ, ИДТИ, РУБИТЬ, СПУСК, ОТДАТЬ, СУНДУК, ПРЯТАТЬСЯ, ДОЛОЖИТЬ, ПРИ_ВСТРЕЧЕ, МЕСТО, ЖДАТЬ, КРАФТ};
      }
   }
}
