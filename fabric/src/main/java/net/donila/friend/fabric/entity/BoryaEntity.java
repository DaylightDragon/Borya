package net.donila.friend.fabric.entity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ActionLog;
import net.donila.friend.debug.Panel;
import net.donila.friend.debug.WeatherPanel;
import net.donila.friend.debug.Откуда;
import net.donila.friend.diary.Diary;
import net.donila.friend.diary.When;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.face.Eyes;
import net.donila.friend.face.Faced;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeEvents;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.meter.Meter;
import net.donila.friend.meter.Meters;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Danger;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Terrain;
import net.donila.friend.note.Notes;
import net.donila.friend.perception.Ears;
import net.donila.friend.perception.Weather;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Met;
import net.donila.friend.talk.Remark;
import net.donila.friend.talk.Said;
import net.donila.friend.talk.Speaks;
import net.donila.friend.talk.Talk;
import net.donila.friend.talk.TalkPanel;
import net.donila.friend.task.Ashore;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.RainTalk;
import net.donila.friend.task.Shelter;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tasks;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.TiredTalk;
import net.donila.friend.task.Watched;
import net.donila.friend.task.Water;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Броски;
import net.donila.friend.task.Голод;
import net.donila.friend.task.ДержитРыбу;
import net.donila.friend.task.ДолгийБег;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.Замурован;
import net.donila.friend.task.ЗапасБлоков;
import net.donila.friend.task.ЗапасДерева;
import net.donila.friend.task.ЗапасЖелеза;
import net.donila.friend.task.Инвентарь;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.ПоказываетРуду;
import net.donila.friend.task.Получил;
import net.donila.friend.task.Постройка;
import net.donila.friend.task.Постройки;
import net.donila.friend.task.Разглядывает;
import net.donila.friend.task.Разлука;
import net.donila.friend.task.Роща;
import net.donila.friend.task.Рыба;
import net.donila.friend.task.СвояШахта;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.task.Теснота;
import net.donila.friend.task.УВхода;
import net.donila.friend.task.Цветок;
import net.donila.friend.task.Цветы;
import net.donila.friend.task.Ценности;
import net.donila.friend.task.Шахта;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wood.Request;
import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1282;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1295;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1301;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1322;
import net.minecraft.class_1324;
import net.minecraft.class_1330;
import net.minecraft.class_1542;
import net.minecraft.class_1548;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_1686;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2709;
import net.minecraft.class_2940;
import net.minecraft.class_2943;
import net.minecraft.class_2945;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3468;
import net.minecraft.class_3532;
import net.minecraft.class_4050;
import net.minecraft.class_4081;
import net.minecraft.class_5134;
import net.minecraft.class_5321;
import net.minecraft.class_5454;
import net.minecraft.class_5715;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_8103;
import net.minecraft.class_8110;
import net.minecraft.class_8111;
import net.minecraft.class_1304.class_1305;
import net.minecraft.class_1322.class_1323;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2902.class_2903;

public class BoryaEntity extends WalkerEntity implements Faced, Speaks {
   private static final class_2940<class_2487> FACE;
   private final Eyes eyes;
   private static final class_2940<class_2487> SAYS;
   private static final class_2940<Integer> VEIN;
   private static final class_2940<Float> VEIN_HOLD;
   private static final class_2940<Integer> LIE;
   private static final class_2940<Boolean> SHOWS;
   private static final class_2940<Boolean> LOOKS;
   private static final class_2940<Boolean> TIGHT;
   private int теснотаДо;
   private int осматриваетсяДо;
   private static final class_2940<Float> HUNT;
   private final Bubble bubble;
   private final Said said;
   private final Met met;
   private class_2960 велено;
   private long веленоКогда;
   private boolean присел;
   private static final double СДВИНУЛИ = (double)0.5F;
   private class_243 гдеПрисел;
   private boolean крадётся;
   class_1923 билетГде;
   int билетРадиус;
   private boolean вЩитСейчас;
   private static final double ПЫЛЬ_ОТ = 0.1;
   private long щитНельзяДо;
   private String щитГде;
   private long отпустилВ;
   private static final class_2960 ЩИТ_МЕДЛЕННО;
   private final ArrayDeque<UUID> стрелыВНего;
   private long взрывомВ;
   public static final float ЗЕЛЬЯ_СЛАБЕЕ = 2.5F;
   private long больноВ;
   private boolean горел;
   public static final int НЕ_ДО_РАЗГОВОРОВ = 60;
   private final Meters meters;
   private final Tiredness усталость;
   private final TiredTalk обУсталости;
   private boolean обморокСохранён;
   private List<class_2338> нораОткрыть;
   private List<class_2338> нораВход;
   private boolean нораСтоя;
   private class_2338 ждётНочиУ;
   private long разбудилиВ;
   private boolean разбудилиДоУтра;
   private boolean разбудилиБезСил;
   private final Object ворчание;
   private class_1657 ворчитНа;
   private static final double ВОРЧАТЬ_ДАЛЬ = (double)16.0F;
   private int ударовВоСне;
   private long ударыВоСнеС;
   private long обиделсяДо;
   public static final long УДАРЫ_ОКНО = 2400L;
   private UUID дуетсяНа;
   private long дуетсяДо;
   private long обидаЗаСтенуДо;
   private long обидаЗаДобычуДо;
   private long обидаЗаВодуДо;
   private long обидаЗаПечкуДо;
   private UUID толкнулКто;
   private long толкнулВ;
   private class_1657 сдачиКому;
   private long сдачиВ;
   private static final double СДАЧИ_ДОСТАТЬ = (double)3.5F;
   private static final int СДАЧИ_ВСТАТЬ = 6;
   private static final int СДАЧИ_ЖДАТЬ = 160;
   private static final double СДАЧИ_ДОГОНЯТЬ = (double)16.0F;
   private static final int СДАЧИ_ДОГОНЯТЬ_ТИКОВ = 200;
   private long сдачиДогоняетС;
   private class_2960 подойдёшьВид;
   private class_1657 подойдёшьКому;
   private long подойдёшьДо;
   public static final double ПОДОЙДЁШЬ_БЛИЖЕ = (double)5.0F;
   private static final long НЕ_ДОГНАЛ_ПОМНИТ = 2400L;
   private class_243 смотрюНа;
   private Object смотрюЧья;
   private long смотрюЖдатьДо;
   private boolean смотрюНачал;
   private Object ответ;
   private class_1657 отвечаю;
   private long отвечаюС;
   private long отвечаюДоехал;
   private long отвечаюВ;
   static final int ОТВЕТ_ЖДЁТ = 200;
   static final int ГЛЯНУТЬ_ОТВЕЧАЯ = 20;
   static final int ГЛЯНУТЬ_НЕ_ДОЛЬШЕ = 40;
   private static final double ПРЫЖОК_БЕЗ_ПОЛЁТА = (double)16.0F;
   private Lines.Фраза тебеФраза;
   private class_1657 тебеКто;
   private long тебеС;
   private long тебеДоехал;
   static final double ТЕБЕ_РЯДОМ = (double)12.0F;
   static final int ПОСЛЕ_ДРАКИ_ГЛЯДИТ = 30;
   static final int ПОСЛЕ_ДРАКИ_НЕ_ДОЛЬШЕ = 60;
   private class_1657 послеДракиКто;
   private long послеДракиС;
   private long послеДракиДоехал;
   private boolean послеДракиСказать;
   private boolean пронеслоСказать;
   private final Броски броски;
   private static final class_5321<class_8110> СДАЧИ_ВИД;
   private static final float СДАЧИ_УРОН = 1.0F;
   private class_2338 замуровал;
   private UUID замуровалКто;
   private static final float ВЕНА_ПУЛЬС = 0.4F;
   private static final float ВЕНА_ГАСНЕТ = 0.2F;
   private static final int ВЕНА_ЗЛОЙ = 100;
   private int венаЗнал;
   private long венаС;
   private float венаДержит;
   private static final double ЛЁЖА_ДЛИНА = (double)2.0F;
   private static final double ЛЁЖА_ВБОК = 0.35;
   private static final double ЛЁЖА_УШИ = 0.1;
   private boolean вКровать;
   private long злойОтказалДо;
   private boolean погиб;
   private long пострадалВ;
   static final int ЛЕЧИТСЯ_ПОСЛЕ = 200;
   static final int ЛЕЧИТСЯ_КАЖДЫЕ = 80;
   private Проводить проводить;
   private String ответПроводить;
   private boolean отказалиПроводить;
   private final Снаряжение снаряжение;
   private final ПодЗемлёй подЗемлёй;
   private final Кирка кирка;
   private final Постройки постройки;
   private final ДругойМир другойМир;
   private boolean изЗаписи;
   private final Инвентарь инвентарь;
   private final ЗапасБлоков запасБлоков;
   private final ЗапасДерева запасДерева;
   private final ЗапасЖелеза запасЖелеза;
   private final Роща роща;
   private boolean дерётся;
   private boolean бросили;
   private int уровеньПоказанДо;
   private final Notes notes;
   public static final String ДАЛ = "игрок дал";
   public static final String СКАЗАЛ = "сказал игроку";
   public static final String СКАЗАЛ_ЗВЕРЮ_ИГРОКА = "сказал зверю игрока";
   public static final String СКАЗАЛ_ЗВЕРЮ = "сказал зверю";
   public static final String СКАЗАЛ_ПРО_НЕБО = "сказал про небо";
   public static final String БРОСИЛ_РАЗГОВОР = "бросил разговор";
   public static final String СКАЗАЛ_ПРО_ГРОХОТ = "сказал про грохот";
   public static final String ВЗДРОГНУЛ = "вздрогнул";
   public static final String ОБМОРОК = "обморок";
   public static final String ПОГИБ = "без сознания";
   public static final String ДИНАМИТ_ИГРОКА = "игрок поджёг динамит";
   private final class_5715<Ears> уши;
   private final Enemies враги;
   private final Watched watched;
   private final HomeMemory дом;
   private final BoryaBed кровать;
   private final HomeEvents событияДома;
   private final Water вода;
   private final Weather погода;
   private final Шахта шахта;
   private final Разлука разлука;
   private final ДолгийБег долгийБег;
   private final Цветы цветы;
   private final Ценности ценности;
   private final Голод голод;
   private final Рыба рыба;
   private final СвояШахта свояШахта;
   private final ArrayDeque<class_243> тыБыл;
   private UUID тыБылКто;
   private boolean заМнойДалеко;
   public static final double ДАЛЕКО_ОТ_ДОМА = (double)100.0F;
   public static final double ДОМА_РЯДОМ = (double)32.0F;
   private final Shelter укрытие;
   private final RainTalk оДожде;
   private final Diary diary;
   private static final int GATHER_EVERY = 10;
   private int sinceGathered;
   private final Map<String, Хочет> хочет;
   private Request дрова;
   private UUID найдиЕды;
   private long найдиЕдыС;
   private boolean найдиЕдыЗаМной;
   private boolean найдиЕдыПозвал;
   private boolean уДома;
   private boolean домойПоКнопке;
   private boolean домойРазошлись;
   private boolean поздороваться;
   private boolean домДошёл;
   private long помощьНеНадо;
   private boolean былЗанят;
   public static final double СЛЫШНО = (double)24.0F;
   public static volatile boolean УДАР_НЕ_СБИВАЕТ_ДОМОЙ;
   static final double КОРОТКИЙ_ДАЛЬШЕ = (double)64.0F;
   static final double КОРОТКИЙ_ОТ_ДОМА = (double)32.0F;
   private String дроваОтказ;
   public static final String ОТКАЗ_ДОЖДЬ = "дождь";
   public static final String ОТКАЗ_УСТАЛ = "устал";
   private String едаОтказ;
   private static final double ДОМОЙ_ВЕРНУТЬСЯ_БЛИЖЕ = (double)20.0F;
   private boolean былРядом;
   private boolean пешкомПослеСмерти;
   private int твоихСмертей;
   private Подобрал подобрал;
   private final ArrayDeque<Подобрал> подобрано;
   static final int ПОМНИТ_ПОДОБРАННОГО = 32;
   private static final int EVERY = 5;
   private int sinceShown;
   public static final String ЗА_МНОЙ = "ходить за мной";
   public static final String ИЗ_СУНДУКОВ = "брать из моих сундуков";
   public static final String ЛЛМ = "говорить через ЛЛМ";
   private final Map<String, Boolean> switches;
   private class_2338 заМнойМесто;
   private long заМнойС;
   private final Tasks tasks;
   private boolean ordered;
   private int trip;
   private boolean hurry;
   private boolean догоняет;
   private boolean удирает;
   private boolean бежитОтЗлого;
   private class_2338 целишьсяВ;
   private long целишьсяКогда;
   private class_2338 сломалГде;
   private long сломалКогда;
   private int стоитНаЗвукДо;
   static final double ЗЛЫЕ_ДАЛЬ = (double)48.0F;
   private boolean вплавь;
   private boolean строить;
   private boolean строитьЕслиНет;
   private boolean копатьЗаБлоками;
   private final Постройка постройка;
   private long вплавьДо;
   private boolean digging;
   private boolean безЛопаты;
   private boolean подСебя;
   private boolean подЗемлёйКопает;
   private boolean пешком;
   private static final double ПОД_ЗЕМЛЁЙ_К_ТЕБЕ = (double)8.0F;
   private long наверхЖдуС;
   private static final long НАВЕРХ_ЖДАТЬ = 600L;
   private int круговБезТолку;
   private long кругБлижеТик;
   private static final int ПРОСТОР = 64;

   public BoryaEntity(class_1299<? extends BoryaEntity> type, class_1937 level) {
      super(type, level);
      this.eyes = (new Eyes(this, FACE)).головаСвоя(false);
      this.bubble = new Bubble(this, SAYS);
      this.said = new Said();
      this.met = new Met();
      this.отпустилВ = -4611686018427387904L;
      this.стрелыВНего = new ArrayDeque();
      this.взрывомВ = -1000L;
      this.больноВ = -4611686018427387904L;
      this.meters = Meters.forBorya(Settings.get().satietyPerMinute(), Settings.get().attentionPerMinute(), Settings.get().energyPerMinute());
      this.усталость = new Tiredness();
      this.обУсталости = new TiredTalk();
      this.нораОткрыть = List.of();
      this.нораВход = List.of();
      this.разбудилиВ = -1L;
      this.ворчание = new Object();
      this.ударыВоСнеС = -1L;
      this.обиделсяДо = -1L;
      this.дуетсяДо = -1L;
      this.обидаЗаСтенуДо = -1L;
      this.обидаЗаДобычуДо = -1L;
      this.обидаЗаВодуДо = -1L;
      this.обидаЗаПечкуДо = -1L;
      this.толкнулВ = -4611686018427387904L;
      this.сдачиВ = -1L;
      this.сдачиДогоняетС = -1L;
      this.подойдёшьДо = -1L;
      this.ответ = new Object();
      this.отвечаюС = -1L;
      this.отвечаюДоехал = -1L;
      this.отвечаюВ = -1L;
      this.тебеС = -1L;
      this.тебеДоехал = -1L;
      this.послеДракиДоехал = -1L;
      this.броски = new Броски();
      this.венаЗнал = -1;
      this.злойОтказалДо = -1L;
      this.пострадалВ = -4611686018427387904L;
      this.проводить = Проводить.НЕТ;
      this.ответПроводить = "";
      this.снаряжение = new Снаряжение();
      this.подЗемлёй = new ПодЗемлёй();
      this.кирка = new Кирка();
      this.постройки = new Постройки();
      this.другойМир = new ДругойМир();
      this.инвентарь = new Инвентарь();
      this.запасБлоков = new ЗапасБлоков();
      this.запасДерева = new ЗапасДерева();
      this.запасЖелеза = new ЗапасЖелеза();
      this.роща = new Роща();
      this.notes = new Notes();
      this.уши = new class_5715(new Ears(this));
      this.враги = new Enemies();
      this.watched = new Watched();
      this.дом = new HomeMemory();
      this.кровать = new BoryaBed();
      this.событияДома = new HomeEvents();
      this.вода = new Water();
      this.погода = new Weather();
      this.шахта = new Шахта();
      this.разлука = new Разлука();
      this.долгийБег = new ДолгийБег();
      this.цветы = new Цветы();
      this.ценности = new Ценности();
      this.голод = new Голод();
      this.рыба = new Рыба();
      this.свояШахта = new СвояШахта();
      this.тыБыл = new ArrayDeque();
      this.укрытие = new Shelter();
      this.оДожде = new RainTalk();
      this.diary = new Diary();
      this.diary.обстановка(() -> {
         class_1937 patt0$temp = this.method_37908();
         Diary.Обстановка var10000;
         if (patt0$temp instanceof class_3218 мир) {
            var10000 = new Diary.Обстановка(Where.словами(мир, this.method_24515()), When.словами(мир, this.method_24515()));
         } else {
            var10000 = Diary.Обстановка.НЕ_ЗНАЕМ;
         }

         return var10000;
      });
      this.хочет = new HashMap();
      this.помощьНеНадо = -2L;
      this.дроваОтказ = "";
      this.едаОтказ = "";
      this.твоихСмертей = -1;
      this.подобрано = new ArrayDeque();
      this.switches = new LinkedHashMap();
      this.switches.put("ходить за мной", false);
      this.switches.put("брать из моих сундуков", false);
      this.switches.put("говорить через ЛЛМ", false);
      this.tasks = Tasks.forBorya();
      this.целишьсяКогда = -1L;
      this.сломалКогда = -1L;
      this.стоитНаЗвукДо = -1073741824;
      this.постройка = new Постройка();
      this.вплавьДо = Long.MIN_VALUE;
      this.наверхЖдуС = -1L;
      this.кругБлижеТик = Long.MIN_VALUE;
   }

   public Eyes eyes() {
      return this.eyes;
   }

   public int method_20240() {
      return this.eyes != null && this.eyes.ставитГолову() ? this.eyes.getHeadRotSpeed() : super.method_20240();
   }

   protected boolean глядетьГлазами(class_243 куда, boolean работа) {
      this.eyes.ноги(куда, работа);
      return true;
   }

   public boolean показывает() {
      return (Boolean)this.field_6011.method_12789(SHOWS);
   }

   public void показывать(boolean да) {
      this.field_6011.method_12778(SHOWS, да);
   }

   public boolean тесно() {
      return (Boolean)this.field_6011.method_12789(TIGHT);
   }

   public boolean method_5810() {
      return !this.тесно() && super.method_5810();
   }

   public boolean method_5863() {
      return !this.тесно() && super.method_5863();
   }

   protected void method_6087(class_1297 кого) {
      if (!this.тесно()) {
         super.method_6087(кого);
      }

   }

   public boolean осматривается() {
      return (Boolean)this.field_6011.method_12789(LOOKS);
   }

   public void осматриваться() {
      this.осматриваетсяДо = this.field_6012 + 2;
      if (!(Boolean)this.field_6011.method_12789(LOOKS)) {
         this.field_6011.method_12778(LOOKS, true);
      }

   }

   protected class_1330 method_5963() {
      return new class_1330(this) {
         private int головаСтоит;
         private float головаГде;

         public void method_6224() {
            BoryaEntity я = BoryaEntity.this;
            double dx = я.method_23317() - я.field_6014;
            double dz = я.method_23321() - я.field_5969;
            float предел = (float)я.method_5986();
            if (dx * dx + dz * dz > (double)2.5000003E-7F) {
               я.field_6283 = я.method_36454();
               я.field_6241 = class_3532.method_20306(я.field_6241, я.field_6283, предел);
               this.головаГде = я.field_6241;
               this.головаСтоит = 0;
            } else if (!(я.method_31483() instanceof class_1308)) {
               if (я.осматривается()) {
                  я.field_6283 = class_3532.method_20306(я.field_6283, я.field_6241, предел - 10.0F);
                  this.головаГде = я.field_6241;
                  this.головаСтоит = 0;
               } else {
                  if (Math.abs(я.field_6241 - this.головаГде) > 15.0F) {
                     this.головаСтоит = 0;
                     this.головаГде = я.field_6241;
                     я.field_6283 = class_3532.method_20306(я.field_6283, я.field_6241, предел);
                  } else if (++this.головаСтоит > 10) {
                     float доля = class_3532.method_15363((float)(this.головаСтоит - 10) / 10.0F, 0.0F, 1.0F);
                     я.field_6283 = class_3532.method_20306(я.field_6283, я.field_6241, предел * (1.0F - доля));
                  }

               }
            }
         }
      };
   }

   public float охотаСила() {
      return (Float)this.field_6011.method_12789(HUNT);
   }

   public void охотаСила(float сила) {
      if (Math.abs((Float)this.field_6011.method_12789(HUNT) - сила) >= 0.02F) {
         this.field_6011.method_12778(HUNT, сила);
      }

   }

   public Bubble bubble() {
      return this.bubble;
   }

   public Said said() {
      return this.said;
   }

   public Met met() {
      return this.met;
   }

   public void присесть(boolean надо) {
      if (надо && !this.присел) {
         this.гдеПрисел = this.method_19538();
      }

      this.присел = надо;
   }

   public void крадётся(boolean надо) {
      this.крадётся = надо;
   }

   protected boolean присесть() {
      if (!this.крадётся && !this.постройки.присев()) {
         if (this.присел && this.гдеПрисел != null && this.method_19538().method_1025(this.гдеПрисел) > (double)0.25F) {
            this.присел = false;
         }

         return this.присел;
      } else {
         return true;
      }
   }

   public void велеть(class_2960 вид) {
      this.велено = вид;
      this.веленоКогда = this.method_37908().method_8510();
   }

   public class_2960 велено() {
      class_2960 вид = this.велено;
      this.велено = null;
      return вид != null && this.method_37908().method_8510() - this.веленоКогда > 100L ? null : вид;
   }

   protected void method_5693(class_2945.class_9222 builder) {
      super.method_5693(builder);
      builder.method_56912(FACE, Eyes.начало());
      builder.method_56912(SAYS, Bubble.начало());
      builder.method_56912(VEIN, 0);
      builder.method_56912(VEIN_HOLD, 0.0F);
      builder.method_56912(LIE, -1);
      builder.method_56912(SHOWS, false);
      builder.method_56912(HUNT, 0.0F);
      builder.method_56912(LOOKS, false);
      builder.method_56912(TIGHT, false);
   }

   public void method_5773() {
      super.method_5773();
      if (!this.неВСвоёмМире()) {
         if (!this.method_37908().field_9236 && this.field_6012 > this.осматриваетсяДо && (Boolean)this.field_6011.method_12789(LOOKS)) {
            this.field_6011.method_12778(LOOKS, false);
         }

         if (!this.method_37908().field_9236 && this.field_6012 % 5 == 0 && Теснота.узко(this.method_37908(), this.method_24515()) && Теснота.подЗемлёй(this.method_37908(), this.method_24515()) && this.method_37908().method_8604(this.method_23317(), this.method_23318(), this.method_23321(), (double)8.0F, (кто) -> class_1301.field_6155.test(кто)) != null) {
            this.теснотаДо = this.field_6012 + 40;
         }

         if (!this.method_37908().field_9236 && this.field_6012 < this.теснотаДо != (Boolean)this.field_6011.method_12789(TIGHT)) {
            this.field_6011.method_12778(TIGHT, this.field_6012 < this.теснотаДо);
         }

         this.eyes.tick();
         this.bubble.tick();
         if (!this.method_37908().field_9236 && this.злится() && this.field_6012 % 100 == 0 && !this.bubble.говорит() && !this.method_6113()) {
            this.вена(1.2F);
         }

         if (!this.method_37908().field_9236) {
            long сейчас = this.method_37908().method_8510();
            boolean злится = сейчас < this.обиделсяДо && this.method_5805() && !this.method_6113() && !this.вОбмороке();
            Task дело = this.tasks.current();
            boolean важное = this.bubble.говорит() || дело instanceof Boom || дело instanceof Fear;
            this.eyes.злиться(злится ? (float)(this.обиделсяДо - сейчас) / 20.0F : 0.0F, важное);
         }

         if (!this.method_37908().field_9236 && this.method_5805()) {
            OwnLoading.держать(this);
         }

         if (!this.method_37908().field_9236 && this.method_60953()) {
            this.method_5932(true, true);
         }

         if (!this.method_37908().field_9236 && this.method_41328(class_4050.field_18078)) {
            this.method_5847(this.field_6283);
            this.field_6259 = this.field_6241;
            this.method_36457(0.0F);
            this.field_6004 = 0.0F;
         }

         if (!this.method_37908().field_9236) {
            boolean горит = this.method_5809() && this.method_5805();
            if (горит && !this.горел) {
               this.загорелся();
            }

            this.горел = горит;
         }

         if (!this.method_37908().field_9236) {
            ActionLog.тик(this);
         } else {
            ActionLog.тикКлиента(this);
         }

      }
   }

   protected class_3414 method_6011(class_1282 откуда) {
      return class_3417.field_14867;
   }

   public void method_6005(double сила, double x, double z) {
      if (!this.вЩитСейчас) {
         super.method_6005(сила, x, z);
      }
   }

   protected void method_6013(class_1282 откуда) {
      if (!this.вЩитСейчас) {
         super.method_6013(откуда);
      }
   }

   public boolean method_27298() {
      return super.method_27298() && this.method_18798().method_37267() > 0.1;
   }

   public boolean method_5931() {
      return false;
   }

   public boolean щитМожно() {
      return this.method_37908().method_8510() >= this.щитНельзяДо;
   }

   public boolean щитПоднят() {
      return this.method_6115() && this.method_6030().method_31574(class_1802.field_8255);
   }

   public void поднятьЩит() {
      if (!this.щитПоднят() && this.method_6079().method_31574(class_1802.field_8255) && this.щитМожно() && !this.снаряжение.щитТолькоВзял(this)) {
         if (this.method_6115()) {
            this.method_6021();
         }

         this.method_6019(class_1268.field_5810);
      }
   }

   public void опуститьЩит() {
      if (this.щитПоднят()) {
         this.method_6021();
      }

   }

   public String щитГде() {
      return this.щитГде;
   }

   public void method_6019(class_1268 рука) {
      if (this.method_37908().field_9236 || this.method_37908().method_8510() != this.отпустилВ) {
         super.method_6019(рука);
         if (!this.method_37908().field_9236 && this.щитПоднят()) {
            this.щитГде = Откуда.где(BoryaEntity.class);
         }

      }
   }

   public void method_6021() {
      if (!this.method_37908().field_9236 && this.method_6115()) {
         this.отпустилВ = this.method_37908().method_8510();
      }

      if (!this.method_37908().field_9236 && this.щитПоднят()) {
         this.щитГде = Откуда.где(BoryaEntity.class);
      }

      super.method_6021();
   }

   protected void дорогиНет(class_2338 куда) {
      ActionLog.дорогиНет(this, куда);
   }

   public void method_6056(float урон) {
      if (this.field_6277.method_31574(class_1802.field_8255) && !(урон < 3.0F)) {
         class_1268 рука = this.method_6058();
         this.field_6277.method_7970(1 + class_3532.method_15375(урон), this, method_56079(рука));
         if (this.field_6277.method_7960()) {
            this.щитГде = "щит сломался";
            this.method_5673(рука == class_1268.field_5808 ? class_1304.field_6173 : class_1304.field_6171, class_1799.field_8037);
            this.field_6277 = class_1799.field_8037;
            this.method_5783(class_3417.field_15239, 0.8F, 0.8F + this.method_37908().field_9229.method_43057() * 0.4F);
            Remark.сказать(this, Lines.БОЙ_СЛОМАЛОСЬ, (Object)null, Set.of("щит"));
         }

      }
   }

   protected void method_6090(class_1309 кто) {
      super.method_6090(кто);
      if (кто.method_42149()) {
         this.щитНельзяДо = this.method_37908().method_8510() + 100L;
         this.method_6021();
         this.method_37908().method_8421(this, (byte)30);
      }

   }

   private void щитЗамедляет() {
      class_1324 скорость = this.method_5996(class_5134.field_23719);
      if (скорость != null && this.щитПоднят() != скорость.method_6196(ЩИТ_МЕДЛЕННО)) {
         if (this.щитПоднят()) {
            скорость.method_26835(new class_1322(ЩИТ_МЕДЛЕННО, -0.8, class_1323.field_6331));
         } else {
            скорость.method_6200(ЩИТ_МЕДЛЕННО);
         }

      }
   }

   public boolean стрелаПопала(UUID стрела) {
      return this.стрелыВНего.contains(стрела);
   }

   public long взрывомВ() {
      return this.взрывомВ;
   }

   public boolean method_37222(class_1293 эффект, class_1297 откуда) {
      return super.method_37222(слабее(эффект), откуда);
   }

   private static class_1293 слабее(class_1293 эффект) {
      class_6880<class_1291> что = эффект.method_5579();
      return ((class_1291)что.comp_349()).method_18792() == class_4081.field_18272 && !((class_1291)что.comp_349()).method_5561() && !эффект.method_48559() ? new class_1293(что, Math.max(1, Math.round((float)эффект.method_5584() / 2.5F)), эффект.method_5578(), эффект.method_5591(), эффект.method_5581(), эффект.method_5592()) : эффект;
   }

   public boolean неДоРазговоров() {
      return this.method_5809() || this.method_37908().method_8510() - this.больноВ < 60L;
   }

   private void загорелся() {
      boolean сказал = !this.method_6113() && !this.вОбмороке() && Remark.сказать(this, Lines.ГОРИТ, (Object)null);
      McFriend.LOGGER.info("Боря: загорелся — {}", сказал ? "фраза про огонь" : "молча");
   }

   public boolean method_5643(class_1282 откуда, float сколько) {
      if (откуда.method_49708(class_8111.field_42349) && откуда.method_5529() == null && сколько > 1.0F || откуда.method_49708(class_8111.field_42329) && (откуда.method_5526() instanceof class_1686 || откуда.method_5526() instanceof class_1295)) {
         сколько /= 2.5F;
      }

      if (!this.method_37908().field_9236) {
         class_1297 var4 = откуда.method_5526();
         if (var4 instanceof class_1665) {
            class_1665 стрела = (class_1665)var4;
            this.стрелыВНего.addLast(стрела.method_5667());

            while(this.стрелыВНего.size() > 8) {
               this.стрелыВНего.removeFirst();
            }
         }
      }

      boolean щит = this.щитПоднят();
      int щитТиков = щит ? this.method_6048() : -1;
      boolean держит = this.method_6039();
      boolean вЩит = !this.method_37908().field_9236 && this.method_6061(откуда);
      float было = this.method_6032();
      class_243 ходДо = this.method_18798();
      this.вЩитСейчас = вЩит && сколько > 0.0F;

      boolean больно;
      try {
         больно = super.method_5643(откуда, сколько);
      } finally {
         this.вЩитСейчас = false;
      }

      if (!this.method_37908().field_9236) {
         class_1297 var11 = откуда.method_5529();
         if (var11 instanceof class_1657) {
            class_1657 игрок = (class_1657)var11;
            if (!игрок.method_7325()) {
               this.толкнули(игрок);
            }
         }
      }

      if (вЩит && сколько > 0.0F) {
         this.method_5783(class_3417.field_15150, 1.0F, 0.8F + this.method_37908().field_9229.method_43057() * 0.4F);
      }

      if (больно && !this.method_37908().field_9236 && откуда.method_48789(class_8103.field_42249)) {
         this.взрывомВ = this.method_37908().method_8510();
      }

      if (вЩит && откуда.method_5526() instanceof class_1665 && this.method_59922().method_43048(3) == 0) {
         Remark.сказать(this, Lines.БОЙ_В_ЩИТ, this.tasks.current());
      }

      if (!this.method_37908().field_9236 && (больно || вЩит) && (откуда.method_5529() != null || откуда.method_5526() != null)) {
         ActionLog.поНему(this, откуда, было, щит, щитТиков, держит, вЩит, this.method_18798().method_1020(ходДо).method_37267());
      }

      if (больно && !this.method_37908().field_9236) {
         this.eyes.ударили(откуда);
         this.больноВ = this.method_37908().method_8510();
         this.присел = false;
         if (откуда.method_5529() != null || откуда.method_5526() != null) {
            this.bubble.замолчать();
            if (!Foe.ударНеСбивает(this) && !this.ударНеСбиваетДорогуДомой(откуда)) {
               this.tasks.прервать(this, "ударили");
            }
         }
      }

      if (больно && !this.method_37908().field_9236 && откуда.method_48789(class_8103.field_42249)) {
         class_1297 var17 = откуда.method_5529();
         if (var17 instanceof class_1548) {
            class_1548 крипер = (class_1548)var17;
            if (Fight.ждалВзрыва(крипер, this.method_37908().method_8510())) {
               Fight.рванулЗадело(this);
            }
         }
      }

      return больно;
   }

   public void method_5674(class_2940<?> ключ) {
      super.method_5674(ключ);
      if (this.eyes != null) {
         this.eyes.число(ключ);
         this.bubble.число(ключ);
      }
   }

   public void method_48850(List<class_2945.class_7834<?>> список) {
      super.method_48850(список);
      if (this.eyes != null) {
         this.eyes.числа(список);
         this.bubble.числа(список);
      }
   }

   public Meters meters() {
      return this.meters;
   }

   public Tiredness усталость() {
      return this.усталость;
   }

   public TiredTalk обУсталости() {
      return this.обУсталости;
   }

   public boolean вОбмороке() {
      return this.tasks.current() instanceof Faint;
   }

   public boolean обморокСохранён() {
      return this.обморокСохранён;
   }

   public void обморокСохранён(boolean было) {
      this.обморокСохранён = было;
   }

   public List<class_2338> нораОткрыть() {
      return this.нораОткрыть;
   }

   public void нораОткрыть(List<class_2338> что) {
      this.нораОткрыть = List.copyOf(что);
      if (что.isEmpty()) {
         this.нораСтоя = false;
         this.нораВход = List.of();
      }

   }

   public List<class_2338> нораВход() {
      return this.нораВход;
   }

   public void нораВход(List<class_2338> что) {
      this.нораВход = List.copyOf(что);
   }

   public boolean нораСтоя() {
      return this.нораСтоя;
   }

   public void нораСтоя(boolean стоя) {
      this.нораСтоя = стоя;
   }

   public class_2338 ждётНочиУ() {
      return this.ждётНочиУ;
   }

   public void ждётНочиУ(class_2338 кровать) {
      this.ждётНочиУ = кровать;
   }

   public long разбудилиВ() {
      return this.разбудилиВ;
   }

   public boolean разбудилиДоУтра() {
      return this.разбудилиДоУтра;
   }

   public boolean разбудилиБезСил() {
      return this.разбудилиБезСил;
   }

   public void разбудили(long когда, boolean доУтра, boolean безСил) {
      this.разбудилиВ = когда;
      this.разбудилиДоУтра = доУтра;
      this.разбудилиБезСил = безСил;
   }

   public void разбудилиЗабыть() {
      this.разбудилиВ = -1L;
      this.разбудилиДоУтра = false;
      this.разбудилиБезСил = false;
   }

   public boolean ворчать(class_2960 вид, Set<String> есть, class_1657 кому) {
      if (!Remark.сказать(this, вид, this.ворчание, есть)) {
         return false;
      } else {
         this.ворчитНа = кому;
         return true;
      }
   }

   public boolean ворчатьНеГлядя(class_2960 вид) {
      this.ворчитНа = null;
      return Remark.сказать(this, вид, this.ворчание, Set.of());
   }

   public class_1657 ворчитНа() {
      return this.ворчитНа;
   }

   private void ворчит() {
      if (this.ворчитНа != null && (!this.bubble.моя(this.ворчание) || !this.ворчитНа.method_5805() || this.ворчитНа.method_37908() != this.method_37908() || (double)this.ворчитНа.method_5739(this) > (double)16.0F)) {
         this.ворчитНа = null;
      }

   }

   public int ударВоСне(long сейчас) {
      if (this.ударыВоСнеС < 0L || сейчас - this.ударыВоСнеС > 2400L) {
         this.ударовВоСне = 0;
         this.ударыВоСнеС = сейчас;
      }

      return ++this.ударовВоСне;
   }

   public void ударыВоСнеЗабыть() {
      this.ударовВоСне = 0;
      this.ударыВоСнеС = -1L;
   }

   public long обиделсяДо() {
      return this.обиделсяДо;
   }

   public void обиделсяДо(long когда) {
      this.обиделсяДо = когда;
   }

   public void дуться(class_1657 на, long до) {
      this.дуетсяНа = на.method_5667();
      this.дуетсяДо = до;
   }

   public boolean дуетсяНа(class_1297 кто) {
      return кто != null && this.дуетсяНа != null && this.дуетсяНа.equals(кто.method_5667()) && this.method_37908().method_8510() < this.дуетсяДо;
   }

   public class_1657 дуетсяНаКого() {
      return this.дуетсяНа != null && this.method_37908().method_8510() < this.дуетсяДо ? this.method_37908().method_18470(this.дуетсяНа) : null;
   }

   public void обиделсяЗаСтену(long когда) {
      this.обиделсяДо = когда;
      this.обидаЗаСтенуДо = когда;
   }

   public boolean злитсяЗаСтену() {
      return this.злится() && this.обиделсяДо == this.обидаЗаСтенуДо;
   }

   public void обиделсяЗаДобычу(long когда) {
      this.обиделсяДо = когда;
      this.обидаЗаДобычуДо = когда;
   }

   public boolean злитсяЗаДобычу() {
      return this.злится() && this.обиделсяДо == this.обидаЗаДобычуДо;
   }

   public void обиделсяЗаВоду(long когда) {
      this.обиделсяДо = когда;
      this.обидаЗаВодуДо = когда;
   }

   public boolean злитсяЗаВоду() {
      return this.злится() && this.обиделсяДо == this.обидаЗаВодуДо;
   }

   public void обиделсяЗаПечку(long когда) {
      this.обиделсяДо = когда;
      this.обидаЗаПечкуДо = когда;
   }

   public boolean злитсяЗаПечку() {
      return this.злится() && this.обиделсяДо == this.обидаЗаПечкуДо;
   }

   public class_1657 толкнул(long тиков) {
      return this.толкнулКто != null && this.method_37908().method_8510() - this.толкнулВ <= тиков ? this.method_37908().method_18470(this.толкнулКто) : null;
   }

   private void толкнули(class_1657 кто) {
      this.толкнулКто = кто.method_5667();
      this.толкнулВ = this.method_37908().method_8510();
   }

   public void method_5697(class_1297 кто) {
      if (!this.method_37908().field_9236 && кто instanceof class_1657 игрок) {
         if (!игрок.method_7325()) {
            this.толкнули(игрок);
         }
      }

      super.method_5697(кто);
   }

   public void скажуКогдаПодойдёшь(class_2960 вид, class_1657 кому, long помнитТиков) {
      this.подойдёшьВид = вид;
      this.подойдёшьКому = кому;
      this.подойдёшьДо = this.method_37908().method_8510() + помнитТиков;
   }

   public class_2960 скажуКогдаПодойдёшь() {
      return this.подойдёшьВид;
   }

   private void когдаПодойдёшь() {
      if (this.подойдёшьВид != null) {
         class_1657 ты = this.подойдёшьКому;
         if (this.method_37908().method_8510() <= this.подойдёшьДо && ты != null && ты.method_5805() && ты.method_37908() == this.method_37908()) {
            if (!((double)ты.method_5739(this) > (double)5.0F) && !this.method_6113() && !this.вОбмороке() && !this.bubble.говорит()) {
               class_2960 вид = this.подойдёшьВид;
               this.подойдёшьВид = null;
               this.подойдёшьКому = null;
               this.ворчать(вид, Set.of(), ты);
               McFriend.LOGGER.info("Боря: ты подошёл — «{}»", вид.method_12832());
            }
         } else {
            this.подойдёшьВид = null;
            this.подойдёшьКому = null;
         }
      }
   }

   private void ворчаГлядит() {
      if (this.ворчитНа != null && this.bubble.чья() == this.ворчание && !this.method_6113() && !this.вОбмороке() && this.eyes().кто() != this.ворчитНа) {
         this.eyes().оглянуться(this.ворчитНа.method_33571(), 2);
      }

   }

   public void смотретьПокаГоворит(class_243 куда, Object чья) {
      this.смотрюНа = куда;
      this.смотрюЧья = чья;
      this.смотрюЖдатьДо = this.method_37908().method_8510() + 600L;
      this.смотрюНачал = false;
   }

   public class_243 смотритПодРеплику() {
      return this.смотрюНа != null && this.bubble.чья() == this.смотрюЧья ? this.смотрюНа : null;
   }

   private void смотритПокаГоворит() {
      if (this.смотрюНа != null) {
         if (this.bubble.чья() == this.смотрюЧья) {
            this.смотрюНачал = true;
            if (!this.method_6113() && !this.вОбмороке()) {
               this.eyes().оглянуться(this.смотрюНа, 2);
            }

         } else {
            if (this.смотрюНачал || !this.bubble.моя(this.смотрюЧья) || this.method_37908().method_8510() > this.смотрюЖдатьДо) {
               this.смотрюНа = null;
               this.смотрюЧья = null;
            }

         }
      }
   }

   public boolean ответить(class_2960 вид, class_1657 кому) {
      return this.ответить(вид, кому, Set.of());
   }

   public boolean ответить(class_2960 вид, class_1657 кому, Set<String> есть) {
      Object знак = new Object();
      if (!Remark.сказать(this, вид, знак, есть)) {
         return false;
      } else {
         this.ответ = знак;
         this.отвечаю = кому;
         this.отвечаюС = -1L;
         this.отвечаюДоехал = -1L;
         this.отвечаюВ = this.method_37908().method_8510();
         return true;
      }
   }

   public void method_5759(double x, double y, double z, float поворот, float наклон, int шагов) {
      if (this.method_37908().method_8608() && this.method_5649(x, y, z) > (double)256.0F) {
         this.method_5814(x, y, z);
         this.field_6014 = this.field_6038 = x;
         this.field_6036 = this.field_5971 = y;
         this.field_5969 = this.field_5989 = z;
      }

      super.method_5759(x, y, z, поворот, наклон, шагов);
   }

   public boolean отвечает() {
      return this.отвечаю != null || this.тебеФраза != null && !this.опасно();
   }

   private boolean безДела() {
      Task дело = this.tasks.current();
      return дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle || дело instanceof УВхода || this.tasks.стоитЗаТобой(this);
   }

   public void тебеЗазвучала(Lines.Фраза фраза, Object чья) {
      if (!this.method_37908().method_8608() && фраза != null && !this.method_6113() && !this.вОбмороке()) {
         if (!this.свойВзгляд(чья)) {
            if (!фраза.наВещи() && !фраза.прячется() && !фраза.храбрится() && !фраза.подКровать() && !фраза.пятится()) {
               class_1657 ты = this.method_37908().method_18460(this, (double)12.0F);
               if (ты != null && !ты.method_7325()) {
                  this.тебеФраза = фраза;
                  this.тебеКто = ты;
                  this.тебеС = this.method_37908().method_8510();
                  this.тебеДоехал = -1L;
               }
            }
         }
      }
   }

   public boolean фразаТебе() {
      Object чья = this.bubble.чья();
      if (чья == null) {
         return false;
      } else if (чья != this.ответ && чья != this.ворчание) {
         Lines.Фраза ф = this.bubble.фразаСейчас();
         return ф != null && ф.тебе();
      } else {
         return true;
      }
   }

   public boolean тебяНеВидит(Object чья) {
      if (!this.method_37908().method_8608() && !this.method_6113() && !this.вОбмороке() && !this.дерётся && !this.опасно() && !(this.tasks.current() instanceof Foe) && !(чья instanceof Foe) && !(чья instanceof Fight)) {
         if (this.tasks.current() instanceof Замурован) {
            return false;
         } else {
            class_1657 ты = this.method_37908().method_18460(this, (double)64.0F);
            return ты != null && !ты.method_7325() && !Sights.видитТебя(this, ты);
         }
      } else {
         return false;
      }
   }

   private void тебеГлядит() {
      if (this.тебеФраза != null) {
         long сейчас = this.method_37908().method_8510();
         class_1657 ты = this.тебеКто;
         if (this.bubble.фразаСейчас() == this.тебеФраза && ты != null && ты.method_5805() && ты.method_37908() == this.method_37908() && !this.method_6113() && !this.вОбмороке() && (this.смотрюЧья == null || this.bubble.чья() != this.смотрюЧья)) {
            if (!this.дерётся && !Foe.смотритНаЗлого(this)) {
               double вбок = Gaze.вбокДо(this, ты.method_33571());
               if (this.тебеДоехал < 0L && вбок <= (double)this.eyes().ходЗрачков()) {
                  this.тебеДоехал = сейчас;
               }

               boolean var10000;
               label51: {
                  label50: {
                     if (!this.безДела()) {
                        if (this.тебеДоехал >= 0L) {
                           if (сейчас - this.тебеДоехал >= 20L) {
                              break label50;
                           }
                        } else if (сейчас - this.тебеС >= 40L) {
                           break label50;
                        }
                     }

                     var10000 = false;
                     break label51;
                  }

                  var10000 = true;
               }

               boolean хватит = var10000;
               if (хватит) {
                  this.тебеФраза = null;
                  this.тебеКто = null;
               } else if (this.опасно()) {
                  if (вбок <= (double)this.eyes().ходЗрачков()) {
                     this.eyes().оглянуться(ты.method_33571(), 2);
                  }

               } else {
                  this.eyes().глядетьГоловой(ты.method_33571(), 2);
               }
            }
         } else {
            this.тебеФраза = null;
            this.тебеКто = null;
         }
      }
   }

   public void послеДраки(class_1657 ты) {
      if (!this.method_37908().method_8608() && ты != null && !this.method_6113() && !this.вОбмороке()) {
         McFriend.LOGGER.info("Боря: после драки — гляжу на тебя");
         this.послеДракиКто = ты;
         this.послеДракиС = this.method_37908().method_8510();
         this.послеДракиДоехал = -1L;
         this.послеДракиСказать = true;
      }
   }

   public void пронесло() {
      this.пронеслоСказать = true;
   }

   private void послеДракиГлядит() {
      if (this.пронеслоСказать && !Boom.смотритНаВзрыв(this)) {
         this.пронеслоСказать = false;
         if (!this.method_6113() && !this.вОбмороке() && !Remark.сказать(this, Lines.БОЙ_СПАССЯ, (Object)null)) {
            this.eyes().выходка(9, 1.0F);
         }
      }

      class_1657 ты = this.послеДракиКто;
      if (ты != null) {
         long сейчас = this.method_37908().method_8510();
         if (Boom.смотритНаВзрыв(this)) {
            this.послеДракиС = сейчас;
            this.послеДракиДоехал = -1L;
         } else if (ты.method_5805() && ты.method_37908() == this.method_37908() && !this.method_6113() && !this.вОбмороке() && !((double)ты.method_5739(this) > (double)24.0F)) {
            double вбок = Gaze.вбокДо(this, ты.method_33571());
            if (this.послеДракиДоехал < 0L && вбок <= (double)this.eyes().ходЗрачков()) {
               this.послеДракиДоехал = сейчас;
               if (this.послеДракиСказать) {
                  this.послеДракиСказать = false;
                  Remark.сказать(this, Lines.БОЙ_СПАССЯ, (Object)null);
               }
            }

            boolean хватит = this.послеДракиДоехал >= 0L ? сейчас - this.послеДракиДоехал >= 30L : сейчас - this.послеДракиС >= 60L;
            if (хватит) {
               this.послеДракиКто = null;
            } else {
               this.eyes().оглянуться(ты.method_33571(), 2);
            }
         } else {
            McFriend.LOGGER.info("Боря: после драки глядеть не вышло — {}", !ты.method_5805() ? "тебя нет" : (this.method_6113() ? "спит" : (this.вОбмороке() ? "в обмороке" : "ты далеко")));
            this.послеДракиКто = null;
         }
      }
   }

   private boolean свойВзгляд(Object чья) {
      return чья != null && (чья == this.ответ || чья == this.ворчание || чья == this.смотрюЧья);
   }

   public boolean стеречьМожно() {
      return !this.method_6113() && !this.вОбмороке() && !this.опасно() && this.тебеФраза == null && (this.отвечаю == null || this.отвечаюС < 0L) && (this.смотрюЧья == null || this.bubble.чья() != this.смотрюЧья);
   }

   public String почемуНеСтеречь() {
      if (this.method_6113()) {
         return "спит";
      } else if (this.вОбмороке()) {
         return "в обмороке";
      } else if (this.опасно()) {
         return this.удирает ? "удирает" : "опасно";
      } else if (this.тебеФраза != null) {
         return "фраза тебе";
      } else if (this.отвечаю != null && this.отвечаюС >= 0L) {
         return "отвечает тебе";
      } else {
         return this.смотрюЧья != null && this.bubble.чья() == this.смотрюЧья ? "смотрит, пока говорит" : "";
      }
   }

   private boolean опасно() {
      Task дело = this.tasks.current();
      return дело instanceof Fear || дело instanceof Ashore || дело instanceof Boom || дело instanceof Faint || this.удирает || this.method_5809() || this.method_5771();
   }

   private boolean стоитГлядя() {
      if (this.tasks.ведётВТоннеле(this)) {
         return false;
      } else {
         boolean глядит = this.тебеФраза != null || this.отвечаю != null && this.отвечаюС >= 0L || this.послеДракиКто != null;
         return глядит && !this.дерётся && !this.опасно() && this.method_24828() && !this.method_5799() && !this.method_6101();
      }
   }

   private void отвечаетГлядя() {
      if (this.отвечаю != null) {
         long сейчас = this.method_37908().method_8510();
         boolean звучит = this.bubble.чья() == this.ответ;
         if (звучит && this.отвечаюС < 0L) {
            this.отвечаюС = сейчас;
         }

         if (звучит && this.отвечаюДоехал < 0L && Gaze.вбокДо(this, this.отвечаю.method_33571()) <= (double)this.eyes().ходЗрачков()) {
            this.отвечаюДоехал = сейчас;
         }

         boolean ждёт;
         boolean var10000;
         label68: {
            label67: {
               ждёт = this.отвечаюС < 0L && this.bubble.моя(this.ответ) && сейчас - this.отвечаюВ <= 200L;
               if (!this.безДела()) {
                  if (this.отвечаюДоехал >= 0L) {
                     if (сейчас - this.отвечаюДоехал >= 20L) {
                        break label67;
                     }
                  } else if (сейчас - this.отвечаюС >= 40L) {
                     break label67;
                  }
               }

               var10000 = false;
               break label68;
            }

            var10000 = true;
         }

         boolean хватит = var10000;
         if ((ждёт || звучит && !хватит) && this.отвечаю.method_5805() && this.отвечаю.method_37908() == this.method_37908() && !this.method_6113() && !this.вОбмороке()) {
            if (звучит && !this.дерётся && !Foe.смотритНаЗлого(this)) {
               this.eyes().глядетьГоловой(this.отвечаю.method_33571(), 2);
            }

         } else {
            this.отвечаю = null;
         }
      }
   }

   public Броски броски() {
      return this.броски;
   }

   public boolean цветокМусор(class_1542 e) {
      return this.броски.мусор(e);
   }

   public Boolean судилПодарок(class_1542 e) {
      return this.броски.судил(e);
   }

   public class_1542 брошеноМне() {
      return this.броски.ближнийПодарок(this, (s) -> true);
   }

   public class_1542 брошеноМне(Predicate<class_1799> какой) {
      return this.броски.ближнийПодарок(this, какой);
   }

   private void глядетьНаБросок() {
      class_1542 e = this.броски.глядеть(this.method_37908().method_8510());
      if (e != null && !this.method_6113() && !this.вОбмороке() && !this.дерётся) {
         this.eyes().оглянуться(e.method_19538().method_1031((double)0.0F, 0.2, (double)0.0F), 2);
      }

   }

   public void датьСдачи(class_1657 кому) {
      this.сдачиКому = кому;
      this.сдачиВ = this.method_37908().method_8510();
   }

   public boolean сдачиЖдут() {
      return this.сдачиКому != null;
   }

   public class_1657 сдачиКому() {
      return this.сдачиКому;
   }

   public boolean сдачиДогоняет() {
      return this.сдачиКому != null && this.сдачиДогоняетС >= 0L;
   }

   public boolean злится() {
      return this.method_37908().method_8510() < this.обиделсяДо;
   }

   public class_2338 замуровал() {
      return this.замуровал;
   }

   public UUID замуровалКто() {
      return this.замуровалКто;
   }

   public void замуровал(class_2338 блок, UUID кто) {
      this.замуровал = блок;
      this.замуровалКто = кто;
   }

   public boolean злитсяМолчит(Object чья) {
      return this.злится() && чья != this.ворчание;
   }

   public void вена(float секунд) {
      if (!this.method_37908().field_9236) {
         this.field_6011.method_12778(VEIN_HOLD, Math.max(1.2F, секунд));
         this.field_6011.method_12778(VEIN, (Integer)this.field_6011.method_12789(VEIN) + 1);
      }
   }

   public int венаНомер() {
      return (Integer)this.field_6011.method_12789(VEIN);
   }

   public float венаМасштаб() {
      int номер = (Integer)this.field_6011.method_12789(VEIN);
      if (this.венаЗнал < 0) {
         this.венаЗнал = номер;
         return 0.0F;
      } else {
         if (номер != this.венаЗнал) {
            this.венаЗнал = номер;
            this.венаС = System.nanoTime();
            this.венаДержит = (Float)this.field_6011.method_12789(VEIN_HOLD);
         }

         if (this.венаС == 0L) {
            return 0.0F;
         } else {
            double прошло = (double)(System.nanoTime() - this.венаС) / (double)1.0E9F;
            if (прошло >= (double)(this.венаДержит + 0.2F)) {
               return 0.0F;
            } else {
               float масштаб = 1.0F;
               if (прошло < (double)1.2F) {
                  double доля = прошло % (double)0.4F / (double)0.4F;
                  масштаб += 0.25F * (float)Math.sin(доля * Math.PI);
               }

               if (прошло > (double)this.венаДержит) {
                  масштаб *= (float)((double)1.0F - (прошло - (double)this.венаДержит) / (double)0.2F);
               }

               return масштаб;
            }
         }
      }
   }

   public void method_18403(class_2338 где) {
      this.вКровать = true;

      try {
         super.method_18403(где);
      } finally {
         this.вКровать = false;
      }

   }

   public void method_18380(class_4050 поза) {
      super.method_18380(поза);
      if (!this.method_37908().field_9236) {
         if (поза != class_4050.field_18078) {
            this.field_6011.method_12778(LIE, -1);
         } else if (!this.вКровать && this.method_18398().isEmpty() && (Integer)this.field_6011.method_12789(LIE) < 0) {
            this.field_6011.method_12778(LIE, this.лечьКуда().method_10161());
         }

      }
   }

   public class_2350 method_18401() {
      class_2350 кровать = super.method_18401();
      if (кровать == null && this.method_41328(class_4050.field_18078) && !this.method_18398().isPresent()) {
         int куда = (Integer)this.field_6011.method_12789(LIE);
         return куда >= 0 ? class_2350.method_10139(куда) : null;
      } else {
         return кровать;
      }
   }

   private class_2350 лечьКуда() {
      class_2350 лицом = class_2350.method_10150((double)this.field_6283);
      class_2350[] порядок = new class_2350[]{лицом, лицом.method_10153(), лицом.method_10170(), лицом.method_10160()};
      class_243 тут = this.method_19538();
      class_243 середина = new class_243(Math.floor(тут.field_1352) + (double)0.5F, тут.field_1351, Math.floor(тут.field_1350) + (double)0.5F);

      for(double уши : new double[]{(double)0.0F, 0.1}) {
         for(class_243 где : new class_243[]{тут, середина}) {
            for(class_2350 куда : порядок) {
               if (this.method_37908().method_8587(this, this.лёжаТело(где, куда, уши))) {
                  if (где != тут) {
                     this.method_5814(где.field_1352, где.field_1351, где.field_1350);
                     McFriend.LOGGER.info("Боря: лёг — сдвинулся на середину клетки");
                  }

                  return куда;
               }
            }
         }
      }

      class_2350 лучше = лицом;
      int меньше = Integer.MAX_VALUE;

      for(class_2350 куда : порядок) {
         int упёрся = 0;

         for(class_265 форма : this.method_37908().method_20812(this, this.лёжаТело(тут, куда, 0.1))) {
            if (!форма.method_1110()) {
               ++упёрся;
            }
         }

         if (упёрся < меньше) {
            меньше = упёрся;
            лучше = куда;
         }
      }

      McFriend.LOGGER.info("Боря: лёг — тесно со всех сторон, головой на {} (упёрся в {})", лучше.method_10151(), меньше);
      return лучше;
   }

   private class_238 лёжаТело(class_243 где, class_2350 куда, double уши) {
      double назад = (double)this.method_18381(class_4050.field_18076) - 0.1;
      double от = -назад + 0.05;
      double до = (double)2.0F - назад - уши;
      double x1 = где.field_1352 + (double)куда.method_10148() * от;
      double x2 = где.field_1352 + (double)куда.method_10148() * до;
      double z1 = где.field_1350 + (double)куда.method_10165() * от;
      double z2 = где.field_1350 + (double)куда.method_10165() * до;
      if (куда.method_10166() == class_2351.field_11048) {
         z1 = где.field_1350 - 0.35;
         z2 = где.field_1350 + 0.35;
      } else {
         x1 = где.field_1352 - 0.35;
         x2 = где.field_1352 + 0.35;
      }

      return new class_238(Math.min(x1, x2), где.field_1351 + 0.1, Math.min(z1, z2), Math.max(x1, x2), где.field_1351 + (double)0.25F, Math.max(z1, z2));
   }

   public Object ворчание() {
      return this.ворчание;
   }

   public boolean злойОтказал() {
      return this.method_37908().method_8510() < this.злойОтказалДо;
   }

   public void злойОтказал(long до) {
      this.злойОтказалДо = до;
   }

   private void сдачи() {
      if (this.сдачиКому != null) {
         long прошло = this.method_37908().method_8510() - this.сдачиВ;
         if (прошло >= 6L && (!this.bubble.моя(this.ворчание) || прошло >= 160L)) {
            Object чья = this.bubble.чья();
            if ((чья == null || чья == this.ворчание) && !this.вОбмороке() && !this.method_6113()) {
               class_1657 кому = this.сдачиКому;
               if (кому.method_5805() && кому.method_37908() == this.method_37908()) {
                  double даль = (double)кому.method_5739(this);
                  if (даль > (double)3.5F) {
                     long сейчас = this.method_37908().method_8510();
                     if (this.сдачиДогоняетС < 0L) {
                        this.сдачиДогоняетС = сейчас;
                     }

                     if (даль > (double)16.0F || сейчас - this.сдачиДогоняетС > 200L) {
                        this.сдачиКому = null;
                        this.сдачиДогоняетС = -1L;
                        this.скажуКогдаПодойдёшь(Lines.НЕ_ДОГНАЛ, кому, 2400L);
                        McFriend.LOGGER.info("Боря: сдачи — не догнал ({} бл)", String.format(Locale.ROOT, "%.1f", даль));
                     }

                  } else {
                     this.сдачиКому = null;
                     this.сдачиДогоняетС = -1L;
                     Gaze.глазами(this, (class_1297)кому);
                     this.method_6104(class_1268.field_5808);
                     boolean ранил = кому.method_6032() > 2.0F && кому.method_5643(this.сдачиУдар(), 1.0F);
                     if (!ранил) {
                        кому.method_6005(0.4, this.method_23317() - кому.method_23317(), this.method_23321() - кому.method_23321());
                        кому.field_6037 = true;
                     }

                     McFriend.LOGGER.info("Боря: третий удар во сне — дал сдачи{}", ранил ? "" : " (толчком, без урона)");
                  }
               } else {
                  this.сдачиКому = null;
                  this.сдачиДогоняетС = -1L;
               }
            } else {
               this.сдачиКому = null;
               this.сдачиДогоняетС = -1L;
               McFriend.LOGGER.info("Боря: сдачи — не стал: «Ах так?!» оборвали или упал");
            }
         }
      }
   }

   private class_1282 сдачиУдар() {
      return (class_1282)this.method_37908().method_30349().method_30530(class_7924.field_42534).method_40264(СДАЧИ_ВИД).map((вид) -> new class_1282(вид, this)).orElseGet(() -> this.method_48923().method_48812(this));
   }

   protected boolean безСознания() {
      return Faint.лежит(this) || this.погиб || Foe.лежит(this);
   }

   public boolean погиб() {
      return this.погиб;
   }

   public Проводить проводить() {
      return this.проводить;
   }

   public void проводить(Проводить как) {
      this.проводить = как;
      this.ответПроводить = "";
   }

   public String ответПроводить() {
      return this.ответПроводить;
   }

   public void ответПроводить(String ответ) {
      this.ответПроводить = ответ;
   }

   public boolean отказалиПроводить() {
      return this.отказалиПроводить;
   }

   public void отказалиПроводить(boolean было) {
      this.отказалиПроводить = было;
   }

   public Снаряжение снаряжение() {
      return this.снаряжение;
   }

   public ПодЗемлёй подЗемлёй() {
      return this.подЗемлёй;
   }

   public Кирка кирка() {
      return this.кирка;
   }

   public Постройки постройки() {
      return this.постройки;
   }

   public ДругойМир другойМир() {
      return this.другойМир;
   }

   public void смотретьДальше(class_243 куда, Object чья) {
      if (this.смотрюЧья == чья && this.смотрюНа != null) {
         this.смотрюНа = куда;
      }

   }

   public boolean method_33189() {
      return true;
   }

   public boolean method_5822(boolean сПассажирами) {
      return false;
   }

   public boolean method_61113(class_1937 откуда, class_1937 куда) {
      return ДругойМир.верхний(куда);
   }

   public class_1297 method_5731(class_5454 переход) {
      if (!ДругойМир.верхний(переход.comp_2820())) {
         McFriend.LOGGER.info("Боря: в {} меня не перенести — порталы и переносы в другой мир на меня не работают", переход.comp_2820().method_27983().method_29177().method_12832());
         return null;
      } else {
         return super.method_5731(переход);
      }
   }

   private boolean неВСвоёмМире() {
      class_1937 var2 = this.method_37908();
      if (var2 instanceof class_3218 мир) {
         if (!ДругойМир.верхний(мир)) {
            if (!this.изЗаписи) {
               McFriend.LOGGER.info("Боря: появиться в {} не могу — только в обычном мире", мир.method_27983().method_29177().method_12832());
               this.method_31472();
               return true;
            }

            class_3218 верх = мир.method_8503().method_30002();
            HomeMemory.Дом дом = this.дом().дом();
            class_2338 куда = дом != null ? class_2338.method_49637(дом.x(), (double)дом.низ(), дом.z()) : верх.method_43126();
            верх.method_22350(куда);
            int y = верх.method_8624(class_2903.field_13203, куда.method_10263(), куда.method_10260());
            McFriend.LOGGER.info("Боря: я в {} — назад в обычный мир, {}", мир.method_27983().method_29177().method_12832(), куда.method_23854());
            this.method_5731(new class_5454(верх, new class_243((double)куда.method_10263() + (double)0.5F, дом != null ? (double)куда.method_10264() : (double)y, (double)куда.method_10260() + (double)0.5F), class_243.field_1353, this.method_36454(), this.method_36455(), class_5454.field_52245));
            return true;
         }
      }

      return false;
   }

   protected boolean тихоИдёт() {
      return this.постройки.тьма();
   }

   public Инвентарь инвентарь() {
      return this.инвентарь;
   }

   public ЗапасБлоков запасБлоков() {
      return this.запасБлоков;
   }

   public ЗапасДерева запасДерева() {
      return this.запасДерева;
   }

   public ЗапасЖелеза запасЖелеза() {
      return this.запасЖелеза;
   }

   public Роща роща() {
      return this.роща;
   }

   public void method_6105(class_1282 откуда, float сколько) {
      this.method_57292(откуда, сколько, new class_1304[]{class_1304.field_6166, class_1304.field_6172, class_1304.field_6174, class_1304.field_6169});
   }

   public void method_20235(class_1792 что, class_1304 место) {
      super.method_20235(что, место);
      if (!this.method_37908().field_9236 && место.method_5925() == class_1305.field_6178) {
         McFriend.LOGGER.info("Боря: сломалась броня — {}", что);
         Remark.сказать(this, Lines.БОЙ_СЛОМАЛОСЬ, (Object)null, Set.of("броня"));
         Снаряжение.надеть(this);
      }

      if (!this.method_37908().field_9236 && место == class_1304.field_6173) {
         this.кирка.сломалась(this, что);
      }

   }

   public boolean дерётсяСейчас() {
      return this.дерётся;
   }

   public void дерётся(boolean да) {
      this.дерётся = да;
   }

   public boolean бросили() {
      return this.бросили;
   }

   public void бросили(boolean было) {
      this.бросили = было;
   }

   private void ждётОтвета() {
      if (this.field_6012 % 40 == 0) {
         boolean ждёт = Wheel.ждётОтвета(this);
         if (ждёт || (FightProgress.естьНаЧтоПотратить() || BoryaProgress.естьНаЧтоПотратить()) && this.field_6012 >= this.уровеньПоказанДо) {
            class_1657 ты = this.method_37908().method_8604(this.method_23317(), this.method_23318(), this.method_23321(), (double)32.0F, (кто) -> class_1301.field_6155.test(кто) && кто.method_5805());
            if (ты instanceof class_3222) {
               class_3222 игрок = (class_3222)ты;
               игрок.method_7353(ждёт ? class_2561.method_43469("mcfriend.wheel.waiting", new Object[]{class_2561.method_43472("key.mcfriend.wheel")}) : class_2561.method_43471("mcfriend.fight.points"), true);
            }

         }
      }
   }

   private void очкоБори() {
      class_1937 var2 = this.method_37908();
      if (var2 instanceof class_3218 мир) {
         BoryaProgress.боряЕсть(мир);
         if (this.field_6012 % 20 == 0 && !мир.method_18456().stream().noneMatch((игрокx) -> (double)игрокx.method_5739(this) <= (double)32.0F)) {
            int очко = BoryaProgress.новоеОчко();
            if (очко > 0) {
               if (!BoryaProgress.естьНаЧтоПотратить()) {
                  McFriend.LOGGER.info("Боря: новое очко ветки Бори, заработано {}, неистрачено {} — потратить не на что, молчу", очко, BoryaProgress.очки());
               } else {
                  McFriend.LOGGER.info("Боря: новое очко ветки Бори, заработано {}, неистрачено {}", очко, BoryaProgress.очки());
                  мир.method_14199(class_2398.field_11211, this.method_23317(), this.method_23318() + (double)1.0F, this.method_23321(), 40, (double)0.5F, 0.9, (double)0.5F, 0.05);
                  this.показалУровень();

                  for(class_1657 игрок : мир.method_18456()) {
                     if ((double)игрок.method_5739(this) <= (double)32.0F) {
                        игрок.method_7353(class_2561.method_43471("mcfriend.borya.point"), true);
                        игрок.method_17356(class_3417.field_26980, class_3419.field_15248, 1.0F, 1.0F);
                        игрок.method_17356((class_3414)class_3417.field_14793.comp_349(), class_3419.field_15248, 0.8F, 1.0F);
                        игрок.method_7353(class_2561.method_43469("mcfriend.borya.point_chat", new Object[]{class_2561.method_43472("key.mcfriend.skills")}).method_27692(class_124.field_1060), false);
                     }
                  }

               }
            }
         }
      }
   }

   public void показалУровень() {
      this.уровеньПоказанДо = this.field_6012 + 60;
   }

   public boolean ранен() {
      return this.method_6032() < this.method_6063() / 2.0F;
   }

   private void лечиться() {
      if (!this.погиб && this.method_5805() && !this.method_6113() && !this.вОбмороке() && !(this.method_6032() >= this.method_6063()) && !(this.meters.value("сытость") < (double)5.0F)) {
         if (this.method_37908().method_8510() - this.пострадалВ >= 200L && this.field_6012 % 80 == 0) {
            this.method_6025(1.0F);
         }

      }
   }

   protected void method_6074(class_1282 откуда, float сколько) {
      if (!(откуда.method_5529() instanceof class_1657)) {
         float было = this.method_6032();
         super.method_6074(откуда, сколько);
         if (this.method_6032() < было) {
            this.пострадалВ = this.method_37908().method_8510();
         }

      }
   }

   public void method_6078(class_1282 откуда) {
      if (!this.method_37908().field_9236 && !откуда.method_48789(class_8103.field_42242)) {
         this.method_6033(1.0F);
         if (!this.погиб) {
            this.погибнуть();
         }

      } else {
         super.method_6078(откуда);
      }
   }

   private void погибнуть() {
      this.погиб = true;
      class_2561 причина = this.method_6066().method_5548();
      class_2338 где = this.method_24515();
      this.bubble.замолчать();
      this.tasks.прервать(this, "здоровье кончилось");
      this.stop();
      this.diary.write(this.method_37908().method_8510(), "без сознания", "упал без сознания", "", 1, "без сознания", причина.getString());
      class_1937 var4 = this.method_37908();
      if (var4 instanceof class_3218 мир) {
         мир.method_8503().method_3760().method_43514(class_2561.method_43469("mcfriend.fell", new Object[]{причина, где.method_10263(), где.method_10264(), где.method_10260()}), false);
      }

      McFriend.LOGGER.info("Боря: ЗДОРОВЬЕ КОНЧИЛОСЬ — без сознания, {} ({})", где.method_23854(), причина.getString());
   }

   public void очнуться() {
      if (this.погиб) {
         this.погиб = false;
         this.method_6033(this.method_6063());
         this.пострадалВ = -4611686018427387904L;
         McFriend.LOGGER.info("Боря: очнулся (/боря очнись)");
      }
   }

   public boolean method_5679(class_1282 откуда) {
      return this.погиб && !откуда.method_48789(class_8103.field_42242) || super.method_5679(откуда);
   }

   public boolean method_33190() {
      return !this.погиб && super.method_33190();
   }

   public Notes notes() {
      return this.notes;
   }

   public Enemies враги() {
      return this.враги;
   }

   public Ears уши() {
      return (Ears)this.уши.method_43152();
   }

   public Watched watched() {
      return this.watched;
   }

   public HomeMemory дом() {
      return this.дом;
   }

   public BoryaBed кровать() {
      return this.кровать;
   }

   public HomeEvents событияДома() {
      return this.событияДома;
   }

   public Water вода() {
      return this.вода;
   }

   public Разлука разлука() {
      return this.разлука;
   }

   public ДолгийБег долгийБег() {
      return this.долгийБег;
   }

   public Ценности ценности() {
      return this.ценности;
   }

   public Голод голод() {
      return this.голод;
   }

   public Цветы цветы() {
      return this.цветы;
   }

   public Рыба рыба() {
      return this.рыба;
   }

   public boolean method_5961() {
      return false;
   }

   public Шахта шахта() {
      return this.шахта;
   }

   public СвояШахта свояШахта() {
      return this.свояШахта;
   }

   public boolean заМнойДалеко() {
      return this.заМнойДалеко;
   }

   public void заМнойДалекоСразу() {
      this.заМнойДалекоПроверить();
   }

   private void тыБылЗаписать() {
      class_1657 ты = this.method_37908().method_8604(this.method_23317(), this.method_23318(), this.method_23321(), (double)-1.0F, (кто) -> class_1301.field_6155.test(кто) && кто.method_5805());
      if (ты == null) {
         this.тыБыл.clear();
         this.тыБылКто = null;
      } else {
         if (!ты.method_5667().equals(this.тыБылКто)) {
            this.тыБыл.clear();
            this.тыБылКто = ты.method_5667();
         }

         this.тыБыл.addLast(ты.method_19538());

         while(this.тыБыл.size() > 6) {
            this.тыБыл.removeFirst();
         }

      }
   }

   public boolean тыОстановился() {
      if (this.тыБыл.size() < 6) {
         return false;
      } else {
         class_243 было = (class_243)this.тыБыл.peekFirst();
         class_243 стало = (class_243)this.тыБыл.peekLast();
         return Math.hypot(стало.field_1352 - было.field_1352, стало.field_1350 - было.field_1350) < (double)10.0F;
      }
   }

   private void заМнойДалекоПроверить() {
      class_1937 var2 = this.method_37908();
      if (var2 instanceof class_3218 мир) {
         HomeMemory.Дом var9 = this.дом.дом();
         boolean кнопка = this.switched("ходить за мной") || this.дрова != null && this.дрова.заМной || this.найдиЕды != null && this.найдиЕдыЗаМной;
         class_1657 ты = мир.method_8604(this.method_23317(), this.method_23318(), this.method_23321(), (double)-1.0F, (кто) -> class_1301.field_6155.test(кто) && кто.method_5805());
         if (var9 != null && кнопка && ты != null) {
            double ты_ = Math.hypot(ты.method_23317() - var9.x(), ты.method_23321() - var9.z());
            double он = Math.hypot(this.method_23317() - var9.x(), this.method_23321() - var9.z());
            if (!this.заМнойДалеко && ты_ > (double)100.0F && он > (double)100.0F) {
               this.заМнойДалеко = true;
               McFriend.LOGGER.info("Боря: мы с кнопкой далеко от дома (ты в {} бл, я в {} бл) — «Иди за мной» заперта, пока оба не вернёмся к дому", String.format(Locale.ROOT, "%.0f", ты_), String.format(Locale.ROOT, "%.0f", он));
            } else if (this.заМнойДалеко && ты_ <= (double)32.0F && он <= (double)32.0F) {
               this.заМнойДалеко = false;
               McFriend.LOGGER.info("Боря: мы оба у дома — «Иди за мной» снова можно выключить");
            }

         } else {
            if (this.заМнойДалеко) {
               this.заМнойДалеко = false;
               McFriend.LOGGER.info("Боря: кнопка «Иди за мной» далеко от дома больше не заперта — {}", var9 == null ? "дома нет" : (!кнопка ? "кнопка выключена" : "тебя в этом мире нет"));
            }

         }
      }
   }

   public Weather погода() {
      return this.погода;
   }

   public Shelter укрытие() {
      return this.укрытие;
   }

   public RainTalk оДожде() {
      return this.оДожде;
   }

   public void method_42147(BiConsumer<class_5715<?>, class_3218> вешать) {
      class_1937 var3 = this.method_37908();
      if (var3 instanceof class_3218 мир) {
         вешать.accept(this.уши, мир);
      }

   }

   public Diary diary() {
      return this.diary;
   }

   protected void given(class_1657 who, class_1799 what) {
      super.given(who, what);
      this.noteGift(what, who);
   }

   protected class_1269 method_5992(class_1657 player, class_1268 hand) {
      return class_1269.field_5811;
   }

   private void gather() {
      if (!this.method_41328(class_4050.field_18078)) {
         if (++this.sinceGathered >= 10) {
            this.sinceGathered = 0;
            double reach = Settings.get().pickupReach();
            class_238 коробка = this.method_5829().method_1009(reach, (double)0.5F, reach);
            Predicate<class_1542> берёт = Drops.ОТЛЕЖАВШЕЕСЯ.and((лежит) -> this.проситДело(лежит) || Drops.notFrom(this).test(лежит) && (брошеноТобой(лежит) && !this.цветокМусор(лежит) && !this.броски.ждётСуда(лежит) && !ПодЗемлёй.лишнийКамень(this, лежит) || this.хочетПоднять(лежит)));

            for(Drops.Taken taken : Drops.gather(this, коробка, this::stow, берёт)) {
               this.взял(taken);
            }

            this.инвентарь.подбор(this, коробка, берёт);
         }
      }
   }

   private void взял(Drops.Taken taken) {
      long когда = this.method_37908().method_8510();
      this.noteGift(taken.what(), taken.from());
      this.подобрал = new Подобрал(taken.what().method_7972(), taken.from(), когда, когда - (long)taken.возраст());
      this.подобрано.addLast(this.подобрал);
      if (this.подобрано.size() > 32) {
         this.подобрано.removeFirst();
      }

      this.цветы.подобрал(this, taken);
      this.подЗемлёй.подобрал(this, taken);
      this.рыба.подобрал(this, taken);
      this.снаряжение.инструменты().подобрал(this, taken);
      this.ценности.подобрал(this, taken);
   }

   public boolean притянуть(class_1542 лежит) {
      boolean взял = false;

      for(Drops.Taken taken : Drops.gather(this, лежит.method_5829(), this::stow, Drops.ОТЛЕЖАВШЕЕСЯ.and((e) -> e == лежит))) {
         this.взял(taken);
         взял = true;
      }

      return взял;
   }

   private boolean хочетПоднять(class_1542 лежит) {
      long сейчас = this.method_37908().method_8510();
      this.хочет.values().removeIf((хx) -> хx.до() < сейчас);

      for(Хочет х : this.хочет.values()) {
         if (х.что().test(лежит)) {
            return true;
         }
      }

      return false;
   }

   private static boolean брошеноТобой(class_1542 лежит) {
      return лежит.method_24921() instanceof class_1657;
   }

   private boolean проситДело(class_1542 лежит) {
      return this.хочет.containsKey("обратно") && ((Хочет)this.хочет.get("обратно")).что().test(лежит) && ((Хочет)this.хочет.get("обратно")).до() >= this.method_37908().method_8510();
   }

   public void хочу(String зачем, Predicate<class_1542> что, long до) {
      this.хочет.put(зачем, new Хочет(что, до));
   }

   public void неХочу(String зачем) {
      this.хочет.remove(зачем);
   }

   public UUID найдиЕды() {
      return this.найдиЕды;
   }

   public long найдиЕдыС() {
      return this.найдиЕдыС;
   }

   public boolean найдиЕдыЗаМной() {
      return this.найдиЕдыЗаМной;
   }

   public void найдиЕды(UUID кому, long с, boolean заМной) {
      this.найдиЕды = кому;
      this.найдиЕдыС = с;
      this.найдиЕдыЗаМной = заМной;
      this.найдиЕдыПозвал = false;
   }

   public boolean найдиЕдыПозвал() {
      return this.найдиЕдыПозвал;
   }

   public void найдиЕдыПозвать() {
      this.найдиЕдыПозвал = true;
      this.найдиЕдыЗаМной = true;
   }

   public Request дрова() {
      return this.дрова;
   }

   public void дрова(Request просьба) {
      this.дрова = просьба;
   }

   public long помощьНеНадо() {
      return this.помощьНеНадо;
   }

   public void помощьНеНадо(long серия) {
      this.помощьНеНадо = серия;
   }

   public boolean уДома() {
      return this.уДома;
   }

   public boolean домойПоКнопке() {
      return this.домойПоКнопке;
   }

   public void домой() {
      this.домойПоКнопке = true;
      this.домойРазошлись = false;
      this.домДошёл = false;
      this.уДома = true;
      McFriend.LOGGER.info("Боря: «Иди домой» — иду домой сам");
   }

   public boolean молчитБезТебя() {
      return this.уДома && this.method_37908().method_18460(this, (double)24.0F) == null;
   }

   private boolean ударНеСбиваетДорогуДомой(class_1282 откуда) {
      return УДАР_НЕ_СБИВАЕТ_ДОМОЙ && !(откуда.method_5529() instanceof class_1657) && this.tasks.current() instanceof HomeIdle && this.вПутиДомой();
   }

   public boolean вПутиДомой() {
      HomeMemory.Дом д = this.дом.дом();
      return this.уДома && д != null && (!this.домДошёл || Math.hypot(this.method_23317() - д.x(), this.method_23321() - д.z()) > (double)32.0F);
   }

   public void домДошёл(boolean да) {
      this.домДошёл = да;
   }

   public boolean поздороваться() {
      return this.поздороваться;
   }

   public void поздороваться(boolean да) {
      this.поздороваться = да;
   }

   protected boolean короткийПервый(class_2338 from, class_2338 where) {
      boolean приЗлых = СПОСОБ_ЗЛЫЕ == 2 && this.вПутиДомой() && this.злыеРядом().есть();
      if ((this.tasks().заТобой() || приЗлых) && !(from.method_10262(where) <= (double)4096.0F) && !подЗемлёй(this.method_37908(), from)) {
         HomeMemory.Дом дом = this.дом().дом();
         return дом == null || Math.hypot((double)from.method_10263() + (double)0.5F - дом.x(), (double)from.method_10260() + (double)0.5F - дом.z()) > (double)32.0F;
      } else {
         return false;
      }
   }

   public void освободился() {
      this.уДомаПроверить();
   }

   public String дроваОтказ() {
      return this.дроваОтказ;
   }

   public void дроваОтказ(String почему) {
      this.дроваОтказ = почему;
   }

   public String едаОтказ() {
      return this.едаОтказ;
   }

   public void едаОтказ(String почему) {
      this.едаОтказ = почему;
   }

   private void дроваОтказПроверить() {
      if (this.field_6012 % 20 == 0) {
         class_1937 var2 = this.method_37908();
         if (var2 instanceof class_3218) {
            class_3218 мир = (class_3218)var2;
            if (!this.едаОтказ.isEmpty()) {
               label38: {
                  if ("устал".equals(this.едаОтказ)) {
                     if (Tiredness.устал(this)) {
                        break label38;
                     }
                  } else if (Wood.дождь(мир, this)) {
                     break label38;
                  }

                  this.едаОтказ = "";
               }
            }

            if (this.дроваОтказ.isEmpty()) {
               return;
            }

            boolean прошло = "дождь".equals(this.дроваОтказ) ? !Wood.дождь(мир, this) : !Tiredness.устал(this);
            if (прошло) {
               this.дроваОтказ = "";
            }

            return;
         }
      }

   }

   private void уДомаПроверить() {
      Task сейчас = this.tasks.current();
      boolean занят = сейчас != null && !(сейчас instanceof NothingToDo) && !"ходить за мной".equals(сейчас.name()) && !(сейчас instanceof HomeIdle) && !(сейчас instanceof УВхода);
      class_1657 ты = this.method_37908().method_8604(this.method_23317(), this.method_23318(), this.method_23321(), (double)-1.0F, (кто) -> class_1301.field_6155.test(кто) && кто.method_5805());
      boolean вШахте = this.шахта.нельзяЗаТобой();
      boolean рядом = ты != null && (double)this.method_5739(ты) <= (double)60.0F && !вШахте;
      boolean домЕсть = this.дом.дом() != null;
      boolean наблюдаешь = ты == null && this.method_37908().method_18456().stream().anyMatch(class_1657::method_7325);
      boolean умер = ты == null && this.method_37908().method_18456().stream().anyMatch((п) -> !п.method_5805() && !п.method_7325());
      if (this.домойПоКнопке) {
         double до = ты == null ? Double.MAX_VALUE : (double)this.method_5739(ты);
         if (до > (double)60.0F) {
            this.домойРазошлись = true;
         }

         if (домЕсть && !this.switched("ходить за мной") && (!this.домойРазошлись || !(до <= (this.домДошёл ? (double)60.0F : (double)20.0F)))) {
            this.уДома = true;
            this.былЗанят = занят;
            return;
         }

         this.домойПоКнопке = false;
         this.домойРазошлись = false;
         McFriend.LOGGER.info("Боря: «Иди домой» — всё, {}", !домЕсть ? "дома нет" : (this.switched("ходить за мной") ? "«Иди за мной»" : "ты пришёл"));
      }

      if ((this.былЗанят || наблюдаешь || this.шахта.пораДомой(this)) && !занят && !рядом && домЕсть && !this.switched("ходить за мной") && !this.уДома && !умер && !this.пешкомПослеСмерти && !this.свояШахта.вПоходе()) {
         this.уДома = true;
         McFriend.LOGGER.info("Боря: освободился без тебя — буду у дома");
      }

      if (this.уДома && (рядом || this.switched("ходить за мной") || !домЕсть)) {
         this.уДома = false;
         McFriend.LOGGER.info("Боря: у дома — всё, {}", рядом ? "ты пришёл" : (this.switched("ходить за мной") ? "«Иди за мной»" : "дома нет"));
      }

      this.былЗанят = занят;
   }

   public boolean былРядом() {
      return this.былРядом;
   }

   public void пешкомКТебе() {
      this.пешкомПослеСмерти = true;
      this.былРядом = false;
      if (!this.method_37908().field_9236) {
         OwnLoading.держать(this);
      }

   }

   public boolean пешкомПослеСмерти() {
      return this.пешкомПослеСмерти || this.другойМир.домойПешком();
   }

   private void послеСмертиПроверить() {
      class_1937 var2 = this.method_37908();
      if (var2 instanceof class_3218 мир) {
         class_1657 ты = мир.method_8604(this.method_23317(), this.method_23318(), this.method_23321(), (double)-1.0F, (кто) -> class_1301.field_6155.test(кто) && кто.method_5805());
         if (ты instanceof class_3222 игрок) {
            int смертей = игрок.method_14248().method_15025(class_3468.field_15419.method_14956(class_3468.field_15421));
            double даль = (double)this.method_5739(игрок);
            if (this.твоихСмертей >= 0 && смертей >= this.твоихСмертей) {
               if (смертей > this.твоихСмертей) {
                  this.твоихСмертей = смертей;
                  if (даль > (double)60.0F) {
                     this.пешкомПослеСмерти = true;
                     this.былРядом = false;
                     McFriend.LOGGER.info("Боря: ты умер — иду к тебе пешком, без телепорта, пока не подойду ближе {} (ты в {} бл)", String.format("%.0f", (double)60.0F), String.format("%.0f", даль));
                  }
               }
            } else {
               this.твоихСмертей = смертей;
            }

            if (this.пешкомПослеСмерти && даль <= (double)60.0F) {
               this.пешкомПослеСмерти = false;
               McFriend.LOGGER.info("Боря: дошёл до тебя после твоей смерти (в {} бл) — телепорт снова можно", String.format("%.0f", даль));
            }

         }
      }
   }

   private void рядомПроверить() {
      Task сейчас = this.tasks.current();
      boolean свободен = !this.ordered() && (сейчас == null || сейчас instanceof NothingToDo || сейчас instanceof УВхода || "ходить за мной".equals(сейчас.name()));
      if (свободен) {
         if (!this.былРядом) {
            class_1657 ты = this.method_37908().method_8604(this.method_23317(), this.method_23318(), this.method_23321(), (double)-1.0F, (кто) -> class_1301.field_6155.test(кто) && кто.method_5805());
            if (ты != null && (double)this.method_5739(ты) <= (double)60.0F) {
               this.былРядом = true;
               McFriend.LOGGER.info("Боря: рядом с тобой — отстану, догоню телепортом");
            }
         }

      } else {
         boolean поручениеСКнопкой = this.дрова != null && this.дрова.заМной || this.найдиЕды != null && this.найдиЕдыЗаМной;
         if (this.былРядом && !this.switched("ходить за мной") && !поручениеСКнопкой && (!(сейчас instanceof Поесть) || !this.switched("ходить за мной")) && !(сейчас instanceof Fight) && !(сейчас instanceof Foe)) {
            this.былРядом = false;
         }

      }
   }

   public Подобрал подобрал() {
      return this.подобрал;
   }

   public Collection<Подобрал> подобрано() {
      return Collections.unmodifiableCollection(this.подобрано);
   }

   private void noteGift(class_1799 what, class_1657 from) {
      if (from != null && !what.method_7960()) {
         Task now = this.tasks.current();
         this.diary.write(this.method_37908().method_8510(), "игрок дал", what.method_7964().getString(), class_7923.field_41178.method_10221(what.method_7909()).toString(), what.method_7947(), now == null ? "" : now.name());
         Talk.gift(this, from, what);
      }
   }

   protected void method_5958() {
      super.method_5958();
      this.notes.tidy(this.method_37908().method_8510());
      this.gather();

      for(Panel.Flip flip : Panel.flips(this.method_5628())) {
         this.flip(flip.name(), flip.on());
      }

      TalkPanel.take(this);

      for(Panel.Edit edit : Panel.take(this.method_5628())) {
         this.meters.set(edit.meter(), edit.value());
      }

      for(Panel.Forget forget : Panel.forgets(this.method_5628())) {
         this.diary.drop(forget.entry());
      }

      this.усталость.tick(this);
      if (this.ordered && Tiredness.безСил(this)) {
         McFriend.LOGGER.info("Боря: сил нет — приказ бросаю");
         this.stop();
         Remark.сказать(this, Lines.БЕЗ_СИЛ, (Object)null);
      }

      this.ворчит();
      this.сдачи();
      this.когдаПодойдёшь();
      this.броски.тик(this);
      this.глядетьНаБросок();
      this.ворчаГлядит();
      this.смотритПокаГоворит();
      this.отвечаетГлядя();
      this.тебеГлядит();
      this.послеДракиГлядит();
      if (Tiredness.шагом(this) && !this.удирает) {
         this.наШаг("устал");
      }

      for(Meters.Change change : this.meters.tick()) {
         McFriend.LOGGER.info("Боря: {} {} — пояс {} из {}", new Object[]{change.meter().name(), change.down() ? "упало до" : "поднялось до", change.to(), change.meter().levels() - 1});
      }

      this.уши().небо(this);
      this.уши().взрывы(this);
      this.watched.tick(this);
      this.погода.tick(this);
      this.укрытие.tick(this);
      WeatherPanel.боря(this);
      if (this.дом.tick(this)) {
         this.событияДома.проверить(this, this.дом.игрок(), this.дом.последние());
         this.кровать.проверить(this);
      }

      if (this.field_6012 % 20 == 0) {
         this.кровать.глядеть(this);
      }

      if (this.field_6012 % 20 == 0) {
         this.кровать.сказатьПроНовую(this);
      }

      this.шахта.tick(this);
      this.свояШахта.tick(this);
      this.разлука.tick(this);
      this.голод.tick(this);
      this.послеСмертиПроверить();
      this.уДомаПроверить();
      boolean тихо = this.молчитБезТебя();
      this.met.молчит(тихо);
      this.said.молчит(тихо);
      if (this.поздороваться && this.field_6012 % 5 == 0) {
         Появление.поздороваться(this);
      }

      this.дроваОтказПроверить();
      this.рядомПроверить();
      if (this.field_6012 % 20 == 0) {
         this.заМнойДалекоПроверить();
         this.тыБылЗаписать();
      }

      this.враги.tick(this);
      this.лечиться();
      if (this.отказалиПроводить && this.method_37908().method_8530()) {
         this.отказалиПроводить = false;
      }

      if (this.switched("ходить за мной") && Появление.первыеДни(this.method_37908())) {
         this.flip("ходить за мной", false);
      }

      if (this.бросили && this.method_37908().method_8530()) {
         this.бросили = false;
      }

      this.очкоБори();
      this.ждётОтвета();
      Teleport.tick(this);
      this.долгийБег.tick(this);
      this.tasks.tick(this);
      this.снаряжение.тик(this);
      this.запасБлоков.тик(this);
      this.запасДерева.тик(this);
      this.запасЖелеза.тик(this);
      this.роща.тик(this);
      this.постройки.tick(this);
      this.подЗемлёй.tick(this);
      this.кирка.tick(this);
      this.другойМир.tick(this);
      this.щитЗамедляет();
      if (this.method_6113() && !(this.tasks.current() instanceof Sleep)) {
         this.method_18400();
         this.bubble.спит(false);
      } else if (this.method_6113()) {
         this.method_18398().ifPresent((к) -> {
            this.method_5814((double)к.method_10263() + (double)0.5F, (double)к.method_10264() + (double)0.6875F, (double)к.method_10260() + (double)0.5F);
            this.method_18799(class_243.field_1353);
         });
      }

      this.вода.tick(this);
      this.оДожде.tick(this);
      this.обУсталости.tick(this);
      if (Panel.running() && ++this.sinceShown >= 5) {
         this.sinceShown = 0;
         Panel.publish(this.method_5628(), this.snapshot());
      }

   }

   private String snapshot() {
      StringBuilder json = new StringBuilder();
      json.append("{\"кто\":").append(this.method_5628()).append(",\"имя\":").append(Panel.quote(this.method_5477().getString())).append(",\"где\":").append(Panel.quote(String.format("%d, %d, %d", this.method_24515().method_10263(), this.method_24515().method_10264(), this.method_24515().method_10260()))).append(",\"дело\":").append(Panel.quote(this.ordered ? "приказ человека" : this.tasks.now())).append(",\"здоровье\":").append(Panel.quote(String.format(Locale.ROOT, "%.1f из %.0f", this.method_6032(), this.method_6063()))).append(",\"погода\":").append(Panel.quote(this.погода.сейчас().словами())).append(",\"мокрый\":").append(this.вода.мокрый() ? this.вода.уровень() : 0).append(",\"вВоде\":").append(this.вода.вВоде()).append(",\"укрытие\":").append(Panel.quote(this.укрытие.словами())).append(",\"показатели\":[");
      boolean first = true;

      for(Meter meter : this.meters.all()) {
         if (!first) {
            json.append(',');
         }

         first = false;
         json.append("{\"имя\":").append(Panel.quote(meter.name())).append(",\"число\":").append(round(meter.value())).append(",\"низ\":").append(round(meter.min())).append(",\"верх\":").append(round(meter.max())).append(",\"пояс\":").append(meter.level()).append(",\"поясов\":").append(meter.levels()).append(",\"заминуту\":").append(round(meter.perMinute())).append(",\"границы\":[");
         double[] edges = meter.edges();

         for(int i = 0; i < edges.length; ++i) {
            if (i > 0) {
               json.append(',');
            }

            json.append(round(edges[i]));
         }

         json.append("]}");
      }

      json.append("],\"выключатели\":[");
      boolean firstSwitch = true;

      for(Map.Entry<String, Boolean> one : this.switches.entrySet()) {
         if (!firstSwitch) {
            json.append(',');
         }

         firstSwitch = false;
         json.append("{\"имя\":").append(Panel.quote((String)one.getKey())).append(",\"включён\":").append(one.getValue()).append('}');
      }

      json.append("],\"журнал\":[");
      long now = this.method_37908().method_8510();
      boolean firstEntry = true;

      for(Diary.Entry entry : this.diary.all(now)) {
         if (!firstEntry) {
            json.append(',');
         }

         firstEntry = false;
         json.append("{\"номер\":").append(entry.id()).append(",\"назад\":").append((now - entry.when()) / 20L).append(",\"что\":").append(Panel.quote(entry.what())).append(",\"с\":").append(Panel.quote(entry.detail())).append(",\"вещь\":").append(Panel.quote(entry.thing())).append(",\"сколько\":").append(entry.count()).append(",\"дело\":").append(Panel.quote(entry.chapter())).append(",\"почему\":").append(Panel.quote(entry.why())).append(",\"кому\":").append(Panel.quote(entry.whom())).append(",\"где\":").append(Panel.quote(entry.place())).append(",\"когда\":").append(Panel.quote(entry.daytime())).append(",\"класс\":").append(Panel.quote(Diary.классСобытия(entry.what()).имя)).append('}');
      }

      return json.append("]}").toString();
   }

   public boolean switched(String name) {
      return Boolean.TRUE.equals(this.switches.get(name));
   }

   public void flip(String name, boolean on) {
      if (this.switches.containsKey(name)) {
         this.switches.put(name, on);
      }

      if ("ходить за мной".equals(name)) {
         this.заМнойМесто = null;
      }

   }

   public class_2338 заМнойМесто() {
      return this.заМнойМесто;
   }

   public long заМнойС() {
      return this.заМнойС;
   }

   public void заМнойОтсюда(class_2338 место, long с) {
      this.заМнойМесто = место;
      this.заМнойС = с;
   }

   private static String round(double raw) {
      return String.format(Locale.ROOT, "%.2f", raw);
   }

   public boolean ordered() {
      return this.ordered;
   }

   public int trip() {
      return this.trip;
   }

   public Tasks tasks() {
      return this.tasks;
   }

   public boolean hurrying() {
      return this.hurry;
   }

   public void hurry(boolean hurry) {
      this.hurry = hurry;
   }

   protected boolean runsNow() {
      if (Tiredness.шагом(this) && !this.удирает) {
         return false;
      } else if (this.ordered) {
         return super.runsNow();
      } else if (!this.удирает && !this.догоняет) {
         return this.hurry && super.runsNow();
      } else {
         return true;
      }
   }

   public void догоняет(boolean надо) {
      this.догоняет = надо;
   }

   public boolean удираетСейчас() {
      return this.удирает;
   }

   public void удирает(boolean надо) {
      this.удирает = надо;
   }

   public boolean бежитОтЗлого() {
      return this.бежитОтЗлого;
   }

   public void бежитОтЗлого(boolean надо) {
      if (надо && !this.бежитОтЗлого) {
         this.eyes().наБегу();
      }

      this.бежитОтЗлого = надо;
   }

   protected boolean mayRunInstead() {
      if (Tiredness.шагом(this) && !this.удирает) {
         return false;
      } else {
         return this.ordered || this.hurry;
      }
   }

   public boolean sendTo(class_2338 destination, class_1657 owner) {
      if (owner != null && this.погиб) {
         return false;
      } else if (owner == null || !Tiredness.безСил(this) && !this.вОбмороке()) {
         this.ordered = owner != null;
         this.digging = false;
         this.подСебя = false;
         this.подЗемлёйКопает = false;
         this.наверхЖдуС = -1L;
         ++this.trip;
         this.присел = false;
         return super.sendTo(destination, owner);
      } else {
         McFriend.LOGGER.info("Боря: приказ не беру — сил нет");
         Remark.сказать(this, Lines.НЕ_ПОЙДУ, (Object)null);
         return false;
      }
   }

   public void stop() {
      super.stop();
      this.ordered = false;
      this.digging = false;
      this.подСебя = false;
      this.подЗемлёйКопает = false;
      this.наверхЖдуС = -1L;
      ++this.trip;
   }

   protected void fled() {
      ++this.trip;
      this.присел = false;
   }

   public void method_5859(double x, double y, double z) {
      super.method_5859(x, y, z);
      this.держатьПослеПереноса();
   }

   public boolean method_48105(class_3218 мир, double x, double y, double z, Set<class_2709> как, float поворот, float наклон) {
      boolean вышло = super.method_48105(мир, x, y, z, как, поворот, наклон);
      this.держатьПослеПереноса();
      return вышло;
   }

   private void держатьПослеПереноса() {
      class_1937 var2 = this.method_37908();
      if (var2 instanceof class_3218 мир) {
         if (this.method_5805() && !this.method_31481()) {
            мир.method_8497(this.method_31476().field_9181, this.method_31476().field_9180);
            OwnLoading.держать(this);
         }
      }

   }

   public void целишьсяВ(class_2338 клетка) {
      this.целишьсяВ = клетка.method_10062();
      this.целишьсяКогда = this.method_37908().method_8510();
   }

   public class_2338 целишьсяВ() {
      return this.целишьсяВ;
   }

   public long целишьсяКогда() {
      return this.целишьсяКогда;
   }

   public void сломалРядом(class_2338 блок) {
      this.сломалГде = блок.method_10062();
      this.сломалКогда = this.method_37908().method_8510();
   }

   public class_2338 сломалГде() {
      return this.сломалГде;
   }

   public long сломалКогда() {
      return this.сломалКогда;
   }

   protected boolean постоять(Move move) {
      return super.постоять(move) || this.вода.постоять(this, move) || this.стоитГлядя() || this.стоитНаЗвук();
   }

   public void стоятьНаЗвук(int тиков) {
      this.стоитНаЗвукДо = this.field_6012 + тиков;
   }

   private boolean стоитНаЗвук() {
      return this.field_6012 < this.стоитНаЗвукДо && this.method_24828() && !this.method_5799() && !this.method_6101();
   }

   protected boolean hasWaterDoor() {
      return true;
   }

   protected Danger злыеРядом() {
      if (!this.вПутиДомой()) {
         return Danger.NONE;
      } else {
         List<class_243> где = new ArrayList();

         for(class_1308 м : this.method_37908().method_8390(class_1308.class, this.method_5829().method_1014((double)48.0F), (мx) -> мx instanceof class_1569 && мx.method_5805())) {
            boolean ударил = м == this.method_6065() && this.field_6012 - this.method_6117() <= 40;
            if (this.враги.знает(м) || м.method_5968() == this || ударил) {
               где.add(м.method_19538());
            }
         }

         return где.isEmpty() ? Danger.NONE : new Danger(List.copyOf(где));
      }
   }

   protected boolean объезжатьЗлых() {
      return this.tasks.current() instanceof HomeIdle;
   }

   public Moves.Body body() {
      Moves.Body body = super.body();
      body = body.digging(body.digging().withShaft());
      if (this.подСебя) {
         Moves.Digging копать = this.ordered ? body.digging() : body.digging().only(Moves.Only.NATURE).own(this.постройка.блоки());
         if (this.копатьЗаБлоками && !this.ordered) {
            копать = копать.чужое(this.твоёРядом());
         }

         Moves.Body последняя = body.digging(копать.lastResort()).laying(Moves.Laying.NO);
         return !this.ordered && !this.вплавь ? последняя.afraidOfWater() : последняя;
      } else if (this.ordered) {
         return body;
      } else {
         Moves.Laying стелет = !this.строить && !this.подЗемлёйКопает ? Moves.Laying.NO : body.laying().cautious();
         boolean вШахте = this.вШахтеКопает();
         Moves.Digging копать = !this.подЗемлёйКопает && !вШахте ? body.digging().only(Moves.Only.NATURE).own(this.постройка.блоки()) : body.digging().only(this.естьКирка() ? Moves.Only.ANY : Moves.Only.МЯГКОЕ).own(this.постройка.блоки()).чужое(this.твоёРядом());
         if (this.копатьЗаБлоками) {
            копать = копать.чужое(this.твоёРядом());
         }

         Moves.Body сам = body.digging(!this.digging && !вШахте && !this.выбираетсяНаружу() ? копать.underfootOnly() : копать).laying(стелет);
         Moves.Body итог = this.вплавь ? сам : сам.afraidOfWater();
         return итог.danger(this.злыеРядом());
      }
   }

   public void вплавь(boolean можно) {
      this.вплавь = можно;
   }

   public void строить(boolean можно) {
      this.строить = можно;
   }

   public void строитьЕслиНет(boolean можно) {
      this.строитьЕслиНет = можно;
   }

   public void копатьЗаБлоками(boolean можно) {
      this.копатьЗаБлоками = можно;
   }

   private Set<class_2338> твоёРядом() {
      class_1937 var2 = this.method_37908();
      if (!(var2 instanceof class_3218 мир)) {
         return Set.of();
      } else {
         HashSet var8 = new HashSet();

         for(long к : Placed.of(мир).рядом(this.method_24515(), 72)) {
            var8.add(class_2338.method_10092(к));
         }

         var8.addAll(this.свояШахта().неКопать());
         return var8;
      }
   }

   public boolean естьЧемСтроить() {
      return this.howMany(class_1802.field_20412) + this.howMany(class_1802.field_8831) > 0;
   }

   protected boolean стелитьВообще() {
      return !this.ordered || super.стелитьВообще();
   }

   protected boolean кирпич(class_1799 stack) {
      return super.кирпич(stack) && (this.ordered || stack.method_31574(class_1802.field_20412) || stack.method_31574(class_1802.field_8831));
   }

   protected int кирпичей(class_1799 found) {
      return this.ordered ? super.кирпичей(found) : this.howMany(class_1802.field_20412) + this.howMany(class_1802.field_8831);
   }

   protected void положил(class_2338 cell) {
      if (!this.ordered) {
         this.постройка.положил(cell);
      }

   }

   public Постройка постройка() {
      return this.постройка;
   }

   public void вплавьДо(long до) {
      this.вплавьДо = до;
   }

   protected boolean плывётПоДелу() {
      return this.method_37908().method_8510() < this.вплавьДо;
   }

   public void безЛопаты(boolean нельзя) {
      this.безЛопаты = нельзя;
   }

   public boolean подЗемлёйКопает() {
      return this.подЗемлёйКопает;
   }

   private boolean вШахтеКопает() {
      boolean var10000;
      if (!this.пешком) {
         class_1937 var2 = this.method_37908();
         if (var2 instanceof class_3218) {
            class_3218 мир = (class_3218)var2;
            if (Where.подЗемлёй(мир, this.method_24515())) {
               var10000 = true;
               return var10000;
            }
         }
      }

      var10000 = false;
      return var10000;
   }

   public void пешком(boolean только) {
      this.пешком = только;
   }

   private boolean подЗемлёйКопатьЕсть() {
      if (this.выбираетсяНаружу()) {
         return true;
      } else {
         Task дело = this.tasks().current();
         if (дело != null && !(дело instanceof ПоказываетРуду) && !(дело instanceof Разглядывает) && !(дело instanceof NothingToDo)) {
            class_2338 цель = this.цельХода();
            return цель != null && this.method_37908().method_8604((double)цель.method_10263() + (double)0.5F, (double)цель.method_10264(), (double)цель.method_10260() + (double)0.5F, (double)8.0F, (кто) -> !кто.method_7325() && кто.method_5805()) != null;
         } else {
            return false;
         }
      }
   }

   protected boolean наверхБезКирки(class_2338 from) {
      if (!this.естьКирка()) {
         class_1937 var3 = this.method_37908();
         if (var3 instanceof class_3218) {
            class_3218 мир = (class_3218)var3;
            long var8 = мир.method_8510();
            if (this.наверхЖдуС >= 0L && var8 - this.наверхЖдуС > 600L) {
               return false;
            }

            int x = from.method_10263();
            int z = from.method_10260();
            мир.method_8497(x >> 4, z >> 4);
            class_2338 над = new class_2338(x, мир.method_8624(class_2903.field_13203, x, z), z);
            if (Teleport.наверх(this, над)) {
               this.наверхЖдуС = -1L;
               McFriend.LOGGER.info("Боря: выбираюсь наверх, а кирки нет — камень рукой не ломаю: наверх над собой, в {}, дальше пешком", this.method_24515().method_23854());
               return true;
            }

            if (this.наверхЖдуС < 0L) {
               this.наверхЖдуС = var8;
               McFriend.LOGGER.info("Боря: выбираюсь наверх, а кирки нет — наверх перенестись не вышло (ты видишь или места нет): жду");
            }

            return true;
         }
      }

      return false;
   }

   public boolean естьКирка() {
      if (!кирка(this.method_6047()) && !кирка(this.method_6079())) {
         for(int i = 0; i < this.bag().method_5439(); ++i) {
            if (кирка(this.bag().method_5438(i))) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static boolean кирка(class_1799 s) {
      return s.method_7909() instanceof class_1810 && !КиркаХозяйки.спрятана(s) && МешокБори.поСилам(s);
   }

   protected boolean mustReach() {
      return this.подСебя;
   }

   protected boolean послеПоследней() {
      if (!this.подСебя) {
         return false;
      } else {
         this.подСебя = false;
         if (!this.обычныйПусто() && !this.давноНеБлиже()) {
            if (this.обычныйИсчерпан()) {
               this.круговБезТолку = this.ближеТик() == this.кругБлижеТик ? this.круговБезТолку + 1 : 1;
               this.кругБлижеТик = this.ближеТик();
               if (this.круговБезТолку >= 2) {
                  this.круговБезТолку = 0;
                  McFriend.LOGGER.info("Боря: поиск обшарил всё, дороги нет и с копанием, второй круг подряд — сдаюсь сразу");
                  return false;
               }
            } else {
               this.круговБезТолку = 0;
            }

            McFriend.LOGGER.info("Боря: последняя попытка пути до цели не дала — снова обычный поиск");
            return true;
         } else {
            return false;
         }
      }
   }

   protected boolean tryHarder(String why) {
      if (this.пешком) {
         return false;
      } else if (this.строитьЕслиНет && !this.строить && !this.подСебя) {
         this.строить = true;
         McFriend.LOGGER.info("Боря: {} — пешком к тебе не пройти, строю дорогу", why);
         return true;
      } else {
         if (!this.подЗемлёйКопает && !this.подСебя) {
            class_1937 var3 = this.method_37908();
            if (var3 instanceof class_3218) {
               class_3218 мирПодЗемлёй = (class_3218)var3;
               if (Where.подЗемлёй(мирПодЗемлёй, this.method_24515()) && this.подЗемлёйКопатьЕсть()) {
                  this.подЗемлёйКопает = true;
                  this.digging = true;
                  McFriend.LOGGER.info("Боря: {} — под землёй дороги нет: копаю {}, строю тем, что есть, твоё не трогаю", why, this.естьКирка() ? "всё, кроме твоего" : "рукой (земля, песок, гравий)");
                  return true;
               }
            }
         }

         if (!this.безЛопаты && !this.подСебя) {
            if (!this.ordered && !this.digging) {
               if (this.копатьЗаБлоками) {
                  this.digging = true;
                  McFriend.LOGGER.info("Боря: {} — иду за блоками: прокапываю природное, твоё не трогаю", why);
                  return true;
               } else if (!this.застрял()) {
                  McFriend.LOGGER.info("Боря: {} — но я не застрял, копать не стану", why);
                  return false;
               } else {
                  this.digging = true;
                  McFriend.LOGGER.info("Боря: {} — застрял, пробую ещё раз, с лопатой (только природное)", why);
                  return true;
               }
            } else {
               this.подСебя = true;
               McFriend.LOGGER.info("Боря: {} — последняя попытка: копать под себя, без стройки", why);
               return true;
            }
         } else {
            return false;
         }
      }
   }

   private boolean застрял() {
      class_1937 мир = this.method_37908();
      Spots.Columns колонны = Spots.of(мир);
      double рост = (double)this.method_17682();
      ArrayDeque<class_2338> очередь = new ArrayDeque();
      Set<class_2338> были = new HashSet();
      очередь.add(this.method_24515());
      были.add(this.method_24515());
      int[][] стороны = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      int[] высоты = new int[]{0, 1, -1, -2, -3};

      while(!очередь.isEmpty()) {
         class_2338 здесь = (class_2338)очередь.poll();

         for(int[] с : стороны) {
            int x = здесь.method_10263() + с[0];
            int z = здесь.method_10260() + с[1];
            if (!колонны.loaded(x, z)) {
               return false;
            }

            for(int dy : высоты) {
               class_2338 туда = new class_2338(x, здесь.method_10264() + dy, z);
               class_2680 там = мир.method_8320(туда);
               if (!Terrain.wet(там) && Terrain.standable(мир, туда, рост, там)) {
                  if (были.add(туда)) {
                     if (были.size() >= 64) {
                        return false;
                     }

                     очередь.add(туда);
                  }
                  break;
               }
            }
         }
      }

      return true;
   }

   public void method_5650(class_1297.class_5529 reason) {
      if (!this.method_37908().field_9236) {
         OwnLoading.отпустить(this, reason);
         if (reason.method_31486()) {
            this.другойМир.отпустить(this);
         }
      }

      super.method_5650(reason);
      Panel.forget(this.method_5628());
   }

   public void method_5749(class_2487 tag) {
      super.method_5749(tag);
      this.найдиЕды = tag.method_25928("НайдиЕды") ? tag.method_25926("НайдиЕды") : null;
      this.найдиЕдыС = tag.method_10537("НайдиЕдыС");
      this.найдиЕдыЗаМной = tag.method_10577("НайдиЕдыЗаМной");
      Цветок.убратьИзРуки(this);
      ДержитРыбу.убратьИзРуки(this);
      Получил.убратьИзРуки(this);
      this.цветы.load(tag);
      this.рыба.load(tag);
      this.meters.load(tag);
      this.усталость.load(tag);
      this.обморокСохранён = tag.method_10577("Обморок");
      this.погиб = tag.method_10577("Погиб");
      int проводы = tag.method_10550("Проводы");
      this.проводить = проводы >= 0 && проводы < Проводить.values().length ? Проводить.values()[проводы] : Проводить.НЕТ;
      this.отказалиПроводить = tag.method_10577("ПроводыОтказ");
      this.бросили = tag.method_10577("ПроводыБросили");
      this.замуровал = tag.method_10545("Замуровал") ? class_2338.method_10092(tag.method_10537("Замуровал")) : null;
      this.замуровалКто = tag.method_25928("ЗамуровалКто") ? tag.method_25926("ЗамуровалКто") : null;
      this.снаряжение.прочитать(tag);
      this.запасБлоков.прочитать(tag);
      this.запасДерева.прочитать(tag, this.method_37908().method_8510());
      this.запасЖелеза.прочитать(tag);
      this.роща.прочитать(tag, this.method_37908().method_8510());
      this.заМнойМесто = tag.method_10545("ЗаМнойМесто") ? class_2338.method_10092(tag.method_10537("ЗаМнойМесто")) : null;
      this.заМнойС = tag.method_10537("ЗаМнойС");
      this.разбудилиВ = tag.method_10545("РазбудилиВ") ? Math.min(tag.method_10537("РазбудилиВ"), this.method_37908().method_8510()) : -1L;
      this.разбудилиДоУтра = tag.method_10577("РазбудилиДоУтра");
      this.разбудилиБезСил = tag.method_10577("РазбудилиБезСил");
      this.обиделсяДо = tag.method_10545("ОбиделсяДо") ? Math.min(tag.method_10537("ОбиделсяДо"), this.method_37908().method_8510() + 1200L) : -1L;
      this.обидаЗаСтенуДо = tag.method_10577("ОбидаЗаСтену") ? this.обиделсяДо : -1L;
      this.ударовВоСне = tag.method_10550("УдаровВоСне");
      this.ударыВоСнеС = tag.method_10545("УдарыВоСнеС") ? Math.min(tag.method_10537("УдарыВоСнеС"), this.method_37908().method_8510()) : -1L;
      List<class_2338> нора = new ArrayList();

      for(long где : tag.method_10565("НораОткрыть")) {
         нора.add(class_2338.method_10092(где));
      }

      this.нораОткрыть = List.copyOf(нора);
      this.нораСтоя = tag.method_10577("НораСтоя") && !нора.isEmpty();
      List<class_2338> вход = new ArrayList();

      for(long где : tag.method_10565("НораВход")) {
         вход.add(class_2338.method_10092(где));
      }

      this.нораВход = нора.isEmpty() ? List.of() : List.copyOf(вход);
      this.notes.load(tag);
      this.diary.load(tag);
      this.дом.load(tag);
      this.кровать.load(tag);
      this.событияДома.load(tag, this.method_37908().method_8510());
      this.met.load(tag);
      this.said.load(tag, this.method_37908().method_8510());
      this.дрова = tag.method_10545("Дрова") ? Request.load(tag.method_10562("Дрова")) : null;
      this.инвентарь.load(tag.method_10562("Инвентарь"));
      this.уДома = tag.method_10577("УДома");
      this.домойПоКнопке = tag.method_10577("ДомойПоКнопке");
      this.домойРазошлись = tag.method_10577("ДомойРазошлись");
      this.поздороваться = tag.method_10577("Поздороваться");
      this.былРядом = tag.method_10577("БылРядом");
      this.заМнойДалеко = tag.method_10577("ЗаМнойДалеко");
      this.пешкомПослеСмерти = tag.method_10577("ПешкомПослеСмерти");
      this.твоихСмертей = tag.method_10545("ТвоихСмертей") ? tag.method_10550("ТвоихСмертей") : -1;
      this.шахта.load(tag);
      this.свояШахта.load(tag, this.method_37908().method_8510());
      this.разлука.load(tag);
      this.долгийБег.load(tag);
      this.подЗемлёй.load(tag);
      this.кирка.load(tag);
      this.постройки.load(tag);
      this.другойМир.load(tag);
      this.изЗаписи = true;
      this.голод.load(tag, this.method_37908().method_8510());
      this.постройка.load(tag);
      this.дуетсяНа = tag.method_25928("ДуетсяНа") ? tag.method_25926("ДуетсяНа") : null;
      this.дуетсяДо = tag.method_10545("ДуетсяДо") ? Math.min(tag.method_10537("ДуетсяДо"), this.method_37908().method_8510() + 1200L) : -1L;
      this.дроваОтказ = tag.method_10558("ДроваОтказ");
      if (tag.method_10545("Выключатели")) {
         class_2487 mine = tag.method_10562("Выключатели");

         for(String name : this.switches.keySet()) {
            if (mine.method_10545(name)) {
               this.switches.put(name, mine.method_10577(name));
            }
         }
      }

   }

   public void method_5652(class_2487 tag) {
      super.method_5652(tag);
      this.цветы.save(tag);
      this.рыба.save(tag);
      this.meters.save(tag);
      this.усталость.save(tag);
      tag.method_10556("Обморок", this.вОбмороке() || this.обморокСохранён);
      tag.method_10556("Погиб", this.погиб);
      if (this.найдиЕды != null) {
         tag.method_25927("НайдиЕды", this.найдиЕды);
         tag.method_10544("НайдиЕдыС", this.найдиЕдыС);
         tag.method_10556("НайдиЕдыЗаМной", this.найдиЕдыЗаМной);
      }

      tag.method_10569("Проводы", this.проводить.ordinal());
      tag.method_10556("ПроводыОтказ", this.отказалиПроводить);
      tag.method_10556("ПроводыБросили", this.бросили);
      if (this.замуровал != null) {
         tag.method_10544("Замуровал", this.замуровал.method_10063());
      }

      if (this.замуровалКто != null) {
         tag.method_25927("ЗамуровалКто", this.замуровалКто);
      }

      this.снаряжение.сохранить(tag);
      this.запасБлоков.сохранить(tag);
      this.запасДерева.сохранить(tag);
      this.запасЖелеза.сохранить(tag);
      this.роща.сохранить(tag);
      if (this.заМнойМесто != null) {
         tag.method_10544("ЗаМнойМесто", this.заМнойМесто.method_10063());
      }

      tag.method_10544("ЗаМнойС", this.заМнойС);
      tag.method_10544("РазбудилиВ", this.разбудилиВ);
      tag.method_10556("РазбудилиДоУтра", this.разбудилиДоУтра);
      tag.method_10556("РазбудилиБезСил", this.разбудилиБезСил);
      tag.method_10544("ОбиделсяДо", this.обиделсяДо);
      tag.method_10556("ОбидаЗаСтену", this.обиделсяДо == this.обидаЗаСтенуДо);
      tag.method_10569("УдаровВоСне", this.ударовВоСне);
      tag.method_10544("УдарыВоСнеС", this.ударыВоСнеС);
      tag.method_10564("НораОткрыть", this.нораОткрыть.stream().mapToLong(class_2338::method_10063).toArray());
      tag.method_10556("НораСтоя", this.нораСтоя);
      tag.method_10564("НораВход", this.нораВход.stream().mapToLong(class_2338::method_10063).toArray());
      this.notes.save(tag);
      this.diary.save(tag);
      this.дом.save(tag);
      this.кровать.save(tag);
      this.событияДома.save(tag);
      this.met.save(tag);
      this.said.save(tag);
      if (this.дрова != null) {
         tag.method_10566("Дрова", this.дрова.save());
      }

      tag.method_10566("Инвентарь", this.инвентарь.save());
      tag.method_10556("УДома", this.уДома);
      tag.method_10556("ДомойПоКнопке", this.домойПоКнопке);
      tag.method_10556("ДомойРазошлись", this.домойРазошлись);
      tag.method_10556("Поздороваться", this.поздороваться);
      tag.method_10556("БылРядом", this.былРядом);
      tag.method_10556("ЗаМнойДалеко", this.заМнойДалеко);
      tag.method_10556("ПешкомПослеСмерти", this.пешкомПослеСмерти);
      tag.method_10569("ТвоихСмертей", this.твоихСмертей);
      this.шахта.save(tag);
      this.свояШахта.save(tag);
      this.разлука.save(tag);
      this.долгийБег.save(tag);
      this.подЗемлёй.save(tag);
      this.кирка.save(tag);
      this.постройки.save(tag);
      this.другойМир.save(tag);
      this.голод.save(tag);
      this.постройка.save(tag);
      if (this.дуетсяНа != null) {
         tag.method_25927("ДуетсяНа", this.дуетсяНа);
         tag.method_10544("ДуетсяДо", this.дуетсяДо);
      }

      tag.method_10582("ДроваОтказ", this.дроваОтказ);
      class_2487 mine = new class_2487();

      for(Map.Entry<String, Boolean> one : this.switches.entrySet()) {
         mine.method_10556((String)one.getKey(), (Boolean)one.getValue());
      }

      tag.method_10566("Выключатели", mine);
   }

   static {
      FACE = class_2945.method_12791(BoryaEntity.class, class_2943.field_13318);
      SAYS = class_2945.method_12791(BoryaEntity.class, class_2943.field_13318);
      VEIN = class_2945.method_12791(BoryaEntity.class, class_2943.field_13327);
      VEIN_HOLD = class_2945.method_12791(BoryaEntity.class, class_2943.field_13320);
      LIE = class_2945.method_12791(BoryaEntity.class, class_2943.field_13327);
      SHOWS = class_2945.method_12791(BoryaEntity.class, class_2943.field_13323);
      LOOKS = class_2945.method_12791(BoryaEntity.class, class_2943.field_13323);
      TIGHT = class_2945.method_12791(BoryaEntity.class, class_2943.field_13323);
      HUNT = class_2945.method_12791(BoryaEntity.class, class_2943.field_13320);
      ЩИТ_МЕДЛЕННО = McFriend.id("shield_slow");
      СДАЧИ_ВИД = class_5321.method_29179(class_7924.field_42534, McFriend.id("borya_hit"));
      Diary.класс("сказал игроку", Diary.Класс.ТЫ_И_ОН);
      Diary.класс("сказал зверю игрока", Diary.Класс.ТЫ_И_ОН);
      Diary.класс("сказал зверю", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("сказал про небо", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("бросил разговор", Diary.Класс.ОПАСНОСТЬ);
      Diary.класс("сказал про грохот", Diary.Класс.ОПАСНОСТЬ);
      Diary.класс("вздрогнул", Diary.Класс.ОПАСНОСТЬ);
      Diary.класс("игрок поджёг динамит", Diary.Класс.ТЫ_И_ОН);
      Diary.класс("без сознания", Diary.Класс.ОПАСНОСТЬ);
      УДАР_НЕ_СБИВАЕТ_ДОМОЙ = true;
   }

   public static enum Проводить {
      НЕТ,
      ПРОСИТ,
      ПРОВОЖАЮТ;

      // $FF: synthetic method
      private static Проводить[] $values() {
         return new Проводить[]{НЕТ, ПРОСИТ, ПРОВОЖАЮТ};
      }
   }

   public static record Хочет(Predicate<class_1542> что, long до) {
   }

   public static record Подобрал(class_1799 что, class_1657 от, long когда, long брошено) {
   }
}
