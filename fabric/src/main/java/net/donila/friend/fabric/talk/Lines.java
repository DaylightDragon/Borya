package net.donila.friend.fabric.talk;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Trick;
import net.donila.friend.home.HomeEvents;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.Structures;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Sounds;
import net.donila.friend.task.Enemies;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1321;
import net.minecraft.class_1420;
import net.minecraft.class_1472;
import net.minecraft.class_1496;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_2960;
import net.minecraft.class_3989;
import net.minecraft.class_5819;
import net.minecraft.class_7923;

public final class Lines {
   private static final String МУРЧИТ = "мурчит";
   private static final String МУРЧИТ_СЛОВО = "(мурчит)";
   private static final Pattern ПАУЗА = Pattern.compile("^пауза\\s+(\\d+(?:[.,]\\d+)?)$");
   private static final String ТЕБЕ = "тебе";
   private static final String ХРАБРИТСЯ = "храбрится";
   private static final String ПРЯЧЕТСЯ = "прячется";
   private static final String ПОД_КРОВАТЬ = "под кровать";
   private static final String НА_ВЕЩИ = "смотрит на вещи";
   private static final String ВЕНА = "вена";
   private static final String НА_РЕЛЬСЫ = "на рельсы";
   private static final Set<String> ПОВАДКИ = Set.of("пятится", "не моргает", "тебе", "храбрится", "прячется", "под кровать", "смотрит на вещи", "вена", "на рельсы");
   private static final Set<String> ОБСТАНОВКА = обстановка();
   private static final String МОРГНУТЬ = "моргнуть";
   private static final Set<String> УСЛОВИЯ = Set.of("нет других", "впервые", "уже видел", "один раз", "есть шерсть", "стриженая", "ручной", "дикий", "сидит", "не сидит", "с торговцем", "без торговца", "встречал торговца", "не встречал торговца", "первой", "летает", "висит", "в снегу", "не в снегу", "высоко", "полнолуние", "близко", "рядом", "видел", "у реки", "есть кровать", "нет кровати", "есть укрытие", "под крышей", "не под крышей", "нарочно", "случайно");
   private static final class_2960 ТОРГОВЕЦ = class_2960.method_60656("wandering_trader");
   public static final class_2960 СОЛНЦЕ = McFriend.id("sun");
   public static final class_2960 ЛУНА = McFriend.id("moon");
   public static final class_2960 МЫСЛЬ = McFriend.id("thought");
   public static final class_2960 УСТАВИЛСЯ = McFriend.id("stare");
   public static final class_2960 РЫБА_В_ДЕЛЕ = McFriend.id("fish_in");
   public static final class_2960 ВЗРЫВ = McFriend.id("boom");
   public static final class_2960 МОЛНИЯ = McFriend.id("lightning");
   public static final class_2960 СПРЯТАЛСЯ = McFriend.id("lightning_hid");
   public static final class_2960 КРОВАТЬ = McFriend.id("lightning_bed");
   public static final class_2960 ФИТИЛЬ = McFriend.id("fuse");
   public static final class_2960 ПОСЛЕ_ФИТИЛЯ = McFriend.id("fuse_after");
   public static final class_2960 ПЕРЕД_ВОДОЙ = McFriend.id("water_before");
   public static final class_2960 ПЛЮХ = McFriend.id("water_in");
   public static final class_2960 ВЫЛЕЗ = McFriend.id("water_out");
   public static final class_2960 ДОМ_НАЧАЛ = McFriend.id("home_start");
   public static final class_2960 ДОМОЙ_ИДУ = McFriend.id("go_home");
   public static final class_2960 ДОМОЙ_ЗЛОЙ = McFriend.id("go_home_angry");
   public static final class_2960 ДОМОЙ_БЕЗ_СИЛ = McFriend.id("go_home_tired");
   public static final class_2960 ПЕРВАЯ_ФРАЗА = McFriend.id("first_meet");
   public static final class_2960 ДОМ_ПОЧТИ = McFriend.id("home_almost");
   public static final class_2960 ДОМ_СТАЛ = McFriend.id("home_done");
   public static final class_2960 ДОЖДЬ_НАЧАЛСЯ = McFriend.id("rain_start");
   public static final class_2960 ДОЖДЬ_БЕЖИТ = McFriend.id("rain_run");
   public static final class_2960 ДОЖДЬ_УКРЫЛСЯ = McFriend.id("rain_hid");
   public static final class_2960 ДОЖДЬ_ДОМА = McFriend.id("rain_home");
   public static final class_2960 ДОЖДЬ_НЕГДЕ = McFriend.id("rain_none");
   public static final class_2960 ДОЖДЬ_ЖДЁТ = McFriend.id("rain_wait");
   public static final class_2960 ДОЖДЬ_КОНЧИЛСЯ = McFriend.id("rain_end");
   public static final class_2960 СНЕГ = McFriend.id("snow");
   public static final class_2960 СПОКОЙНОЙ_НОЧИ = McFriend.id("goodnight");
   public static final class_2960 ЖИТЕЛЬ_В_КРОВАТИ = McFriend.id("bed_villager");
   public static final class_2960 ЖИТЕЛЬ_В_ЧУЖОЙ = McFriend.id("bed_villager_other");
   public static final class_2960 ВСТАЛ_ЗА_ТОБОЙ = McFriend.id("bed_follow_up");
   public static final class_2960 УСТАЛ = McFriend.id("tired");
   public static final class_2960 ЖДУ_НОЧИ = McFriend.id("tired_wait");
   public static final class_2960 БЕЗ_СИЛ = McFriend.id("no_strength");
   public static final class_2960 НЕ_ПОЙДУ = McFriend.id("refuse_order");
   public static final class_2960 ОЧНУЛСЯ = McFriend.id("woke_faint");
   public static final class_2960 РАЗБУДИЛ = McFriend.id("woke_by_you");
   public static final class_2960 СПЛЮ_ДНЁМ = McFriend.id("sleep_day");
   public static final class_2960 НЕТ_КРОВАТИ = McFriend.id("no_bed");
   public static final class_2960 НЕТ_ДОМА = McFriend.id("no_home");
   public static final class_2960 СПАТЬ_ПОД_ДОЖДЁМ = McFriend.id("sleep_rain");
   public static final class_2960 УДАРИЛИ_СОННОГО = McFriend.id("woke_hit");
   public static final class_2960 В_ВОДЕ_БЕЗ_СИЛ = McFriend.id("water_weak");
   public static final class_2960 КРОВАТЬ_СЛОМАЛИ = McFriend.id("bed_broken");
   public static final class_2960 МОКНУ = McFriend.id("bed_wet");
   public static final class_2960 МОКНУ_БЕЗ_СИЛ = McFriend.id("bed_wet_tired");
   public static final class_2960 КРОВАТЬ_ЗАНЯЛ = McFriend.id("bed_taken");
   public static final class_2960 УСТУПИЛ = McFriend.id("bed_yield");
   public static final class_2960 ИДУ_ЗА_ТОБОЙ = McFriend.id("follow_me");
   public static final class_2960 ЗА_МНОЙ_ХВАТИТ = McFriend.id("follow_release");
   public static final class_2960 ДАЛ_СДАЧИ = McFriend.id("hit_back");
   public static final class_2960 ЗЛЮСЬ = McFriend.id("angry_refuse");
   public static final class_2960 ШАХТА_НЕ_ПОЛЕЗУ = McFriend.id("follow_mine_stop");
   public static final class_2960 ШАХТА_ДОМОЙ = McFriend.id("follow_mine_home");
   public static final class_2960 ШАХТА_ВЫШЕЛ = McFriend.id("follow_mine_out");
   public static final class_2960 НЕ_ДОГНАЛ = McFriend.id("hit_back_missed");
   public static final class_2960 ОТСТАЛ = McFriend.id("left_behind");
   public static final class_2960 НОВАЯ_КРОВАТЬ = McFriend.id("bed_new");
   public static final String КОЛЕСОМ = "колесом";
   public static final String САМ = "сам";
   public static final class_2960 КРОВАТЬ_СМЕНИЛАСЬ_В_ПУТИ = McFriend.id("bed_changed_way");
   public static final class_2960 КРОВАТЬ_УЖЕ_НЕ_МОЯ = McFriend.id("bed_changed_here");
   public static final class_2960 КРОВАТЬ_НЕ_ПРОЙТИ = McFriend.id("bed_unreachable");
   public static final class_2960 ИДУ_СПАТЬ = McFriend.id("bed_go");
   public static final class_2960 УТРО = McFriend.id("morning");
   public static final class_2960 НЕ_ВЫСПАЛСЯ = McFriend.id("woke_tired");
   public static final class_2960 ПРОМОК_ВО_СНЕ = McFriend.id("woke_wet");
   public static final class_2960 ДВОЙНАЯ = McFriend.id("bed_double");
   public static final class_2960 НЕСУ_КРОВАТЬ = McFriend.id("bed_carry");
   public static final class_2960 НЕСУ_А_ТЫ_ЗОВЁШЬ = McFriend.id("bed_carry_follow");
   public static final class_2960 ДРОВА_ИДУ = McFriend.id("wood_start");
   public static final class_2960 ДРОВА_НЕТ_ТОПОРА = McFriend.id("wood_no_axe");
   public static final class_2960 ДРОВА_ВЗЯЛ_ТОПОР = McFriend.id("wood_axe_got");
   public static final class_2960 ДРОВА_СПАСИБО_А_ТОПОР = McFriend.id("wood_thanks_more");
   public static final class_2960 ДРОВА_РУКАМИ = McFriend.id("wood_by_hand");
   public static final class_2960 ДРОВА_ДРУГАЯ_ПОРОДА = McFriend.id("wood_other_kind");
   public static final class_2960 ДРОВА_МОЖНО_ТВОЁ = McFriend.id("wood_ask_yours");
   public static final class_2960 ДРОВА_МОЖНО = McFriend.id("wood_ask_yes");
   public static final class_2960 ДРОВА_НЕЛЬЗЯ = McFriend.id("wood_ask_no");
   public static final class_2960 ДРОВА_ДЕРЖИ = McFriend.id("wood_give");
   public static final class_2960 ДРОВА_ЯБЛОКО = McFriend.id("wood_apple");
   public static final class_2960 ДРОВА_В_СУНДУКЕ = McFriend.id("wood_in_chest");
   public static final class_2960 ДРОВА_ИЗ_СУНДУКА = McFriend.id("wood_from_chest");
   public static final class_2960 ДРОВА_ПРИ_ВСТРЕЧЕ = McFriend.id("wood_met_give");
   public static final class_2960 ДРОВА_ИЩУ_ДАЛЬШЕ = McFriend.id("wood_search_far");
   public static final class_2960 ДРОВА_НЕ_НАШЁЛ = McFriend.id("wood_none");
   public static final class_2960 ДРОВА_ТОПОР_СЛОМАЛСЯ = McFriend.id("wood_axe_broke");
   public static final class_2960 ДРОВА_БЕЗ_СИЛ = McFriend.id("wood_tired_refuse");
   public static final class_2960 ДРОВА_УСТАЛ = McFriend.id("wood_tired_stop");
   public static final class_2960 ДРОВА_ВЫСПАЛСЯ = McFriend.id("wood_rested_give");
   public static final class_2960 ДРОВА_ДОЖДЬ = McFriend.id("wood_rain_refuse");
   public static final class_2960 ДРОВА_ДОЖДЬ_ПОШЁЛ = McFriend.id("wood_rain_stop");
   public static final class_2960 ДРОВА_ПРЯЧУСЬ = McFriend.id("wood_rain_hide");
   public static final class_2960 ДРОВА_УКРЫТИЕ_ДЕРЖИ = McFriend.id("wood_rain_shelter_give");
   public static final class_2960 ДРОВА_ДОЖДЬ_ДЕРЖИ = McFriend.id("wood_rain_near_give");
   public static final class_2960 ДРОВА_НОЧЬЮ = McFriend.id("wood_night");
   public static final class_2960 ДРОВА_ПОМОГУ = McFriend.id("wood_help_offer");
   public static final class_2960 ДРОВА_БЕРУСЬ_РЯДОМ = McFriend.id("wood_help_start");
   public static final class_2960 ДРОВА_ПОМОГ_ДЕРЖИ = McFriend.id("wood_help_give");
   public static final class_2960 ДРОВА_ЗЛЮСЬ = McFriend.id("wood_angry");
   public static final class_2960 ДРОВА_НЕ_ПОДНЯЛ = McFriend.id("wood_bag_full");
   public static final class_2960 ДРОВА_УЖЕ = McFriend.id("wood_already");
   public static final class_2960 ДРОВА_УЖЕ_ПОМОГАЮ = McFriend.id("wood_help_already");
   public static final class_2960 ДРОВА_ОТДАМ_СНОВА = McFriend.id("wood_give_again");
   public static final class_2960 ДРОВА_БРОСАЮ_СНИЗУ = McFriend.id("wood_toss_from");
   public static final class_2960 ДРОВА_БРОСАЮ_ОТСЮДА = McFriend.id("wood_toss_level");
   public static final class_2960 ДРОВА_СПУСКАЙСЯ = McFriend.id("wood_come_down");
   public static final class_2960 ДРОВА_МЕСТО_ЕСТЬ = McFriend.id("wood_bag_free");
   public static final class_2960 ДРОВА_ЕЩЁ_А_В_СУНДУКЕ = McFriend.id("wood_more_chest");
   public static final class_2960 ДРОВА_БОЛЬШЕ_НЕТ = McFriend.id("wood_ran_out");
   public static final class_2960 ДРОВА_НЕ_УМЕЮ = McFriend.id("wood_axe_too_good");
   public static final class_2960 ДРОВА_ПОДОЖДУ = McFriend.id("wood_help_wait");
   public static final class_2960 ДРОВА_ДЕРЕВЬЕВ_НЕТ = McFriend.id("wood_help_no_trees");
   public static final class_2960 ДРОВА_ДАЛЕКО = McFriend.id("wood_help_far");
   public static final class_2960 ДРОВА_ТЫ_УБЕЖАЛ = McFriend.id("wood_help_ran_off");
   public static final class_2960 ДРОВА_ТЫ_УШЁЛ = McFriend.id("wood_help_follow_give");
   public static final class_2960 ДРОВА_ТЫ_ЗАБРАЛ = McFriend.id("wood_chest_taken");
   public static final class_2960 ЗАМУРОВАН_ЗАЧЕМ = McFriend.id("walled_why");
   public static final class_2960 ЗАМУРОВАН_ЛОМАЮ = McFriend.id("walled_break");
   public static final class_2960 ЗАМУРОВАН_ЗЛЮСЬ = McFriend.id("walled_refuse");
   public static final class_2960 ЗАМУРОВАН_ДРОВА_ЗЛЮСЬ = McFriend.id("walled_wood_refuse");
   public static final class_2960 ЗАМУРОВАН_УКРЫТИЕ = McFriend.id("walled_shelter");
   public static final class_2960 ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ = McFriend.id("walled_warn");
   public static final class_2960 ЗАМУРОВАН_УХОЖУ = McFriend.id("walled_leave");
   public static final class_2960 ВОДА_СТОЛКНУЛ = McFriend.id("push_water");
   public static final class_2960 ВОДА_ЗЛЮСЬ = McFriend.id("push_refuse");
   public static final class_2960 ВОДА_ДРОВА_ЗЛЮСЬ = McFriend.id("push_wood_refuse");
   public static final class_2960 ЦЕННОЕ = McFriend.id("gift_valuable");
   public static final class_2960 ДРОВА_НЕ_УСПЕЛ = McFriend.id("wood_help_follow_empty");
   public static final class_2960 ДРОВА_ДОРУБЛЮ = McFriend.id("wood_resume");
   public static final class_2960 ДРОВА_ХВАТИТ = McFriend.id("wood_enough");
   public static final Set<class_2960> ДРОВА;
   public static final class_2960 УСТАЛ_ЗА_ТОБОЙ;
   public static final String БОДРЫЙ = "бодрый";
   public static final String УСТАВШИЙ = "уставший";
   public static final String БЕЗ_СИЛ_МЕТКА = "без сил";
   public static final String ЛЁГ_С_ТОБОЙ = "лёг с тобой";
   public static final String В_ОБМОРОКЕ = "в обмороке";
   public static final String ДОМ_ДАЛЕКО = "дом далеко";
   public static final String КРОВАТИ_НЕТ = "кровати нет";
   public static final String СВОЯ = "своя";
   public static final String ТВОЯ = "твоя";
   public static final String НИЧЬЯ = "ничья";
   public static final class_2960 ПАДАЮ;
   public static final class_2960 ГРОЗА_ДНЁМ;
   public static final List<String> ЭНЕРГИЯ_МЕТКИ;
   public static final class_2960 БОЙ_ЗАМЕТИЛ;
   public static final class_2960 БОЙ_К_ТЕБЕ;
   public static final class_2960 БОЙ_ЗА_СПИНОЙ;
   public static final class_2960 БОЙ_ДОМОЙ;
   public static final class_2960 БОЙ_СПАССЯ;
   public static final class_2960 БОЙ_СЗАДИ;
   public static final class_2960 БОЙ_ДЕРЖИСЬ;
   public static final class_2960 БОЙ_РАНЕН;
   public static final class_2960 БОЙ_НА_СТОЛБЕ;
   public static final class_2960 БОЙ_В_ДОМЕ;
   public static final class_2960 БОЙ_НОРА;
   public static final class_2960 БОЙ_КРИПЕР;
   public static final class_2960 БОЙ_НЕ_ЛЕЧЬ;
   public static final class_2960 БОЙ_ОПАСНО;
   public static final class_2960 БОЙ_ПРОВОДИ;
   public static final class_2960 БОЙ_НЕ_ПРОВОДИЛ;
   public static final class_2960 БОЙ_ПОШЛИ;
   public static final class_2960 БОЙ_ДОШЛИ;
   public static final class_2960 БОЙ_СТРЕЛЯЕТ;
   public static final class_2960 БОЙ_НЕ_ТУДА;
   public static final class_2960 БОЙ_ПО_ДОРОГЕ;
   public static final class_2960 БОЙ_УТРО;
   public static final class_2960 БОЙ_С_ТОБОЙ;
   public static final class_2960 БОЙ_ПРОВОДИ_СНОВА;
   public static final class_2960 БОЙ_ДЕРУСЬ;
   public static final class_2960 БОЙ_ПОМОГАЮ;
   public static final class_2960 БОЙ_ПОБЕДИЛ;
   public static final class_2960 БОЙ_БРОСАЮ;
   public static final class_2960 БОЙ_ИЗВИНИ;
   public static final class_2960 БОЙ_ВЗЯЛ;
   public static final class_2960 БОЙ_НЕ_УМЕЮ;
   public static final class_2960 ЛОПАТА_НЕ_УМЕЮ;
   public static final class_2960 ПОДАРОК_УДОЧКА;
   public static final class_2960 ПОДАРОК_ЗАНЯТ;
   public static final class_2960 ПОДАРОК_ПОЧТИ;
   public static final class_2960 ПОДАРОК_НЕКУДА;
   public static final class_2960 ПОДАРОК_МНОГО;
   public static final Set<class_2960> ПОДАРКИ;
   public static final class_2960 БЛОКИ_ИДУ;
   public static final class_2960 БЛОКИ_РЯДОМ;
   public static final class_2960 БЛОКИ_СПАСИБО;
   public static final class_2960 БЛОКИ_ПЕРЕЕХАЛ;
   public static final class_2960 БЛОКИ_УБЕЖАЛ;
   public static final class_2960 БЛОКИ_МНОГО;
   public static final class_2960 БЛОКИ_ДАЙ;
   public static final Set<class_2960> БЛОКИ;
   public static final class_2960 САЖЕНЦЫ_ИДУ;
   public static final class_2960 РОЩА_ИДУ;
   public static final class_2960 САЖЕНЦЫ_СПАСИБО;
   public static final class_2960 САЖЕНЦЫ_МНОГО;
   public static final class_2960 ИНСТР_САМ_ТОПОР;
   public static final class_2960 ИНСТР_ТОПОР_В_ЛЕСУ;
   public static final class_2960 ИНСТР_СПАСИБО;
   public static final class_2960 ИНСТР_ДЕРЕВА_НЕТ;
   public static final class_2960 ИНСТР_СДЕЛАЛ;
   public static final class_2960 ИНСТР_ИДУ;
   public static final class_2960 ВЕРСТАК_ГДЕ;
   public static final class_2960 ВЕРСТАК_ПОКАЖУ;
   public static final class_2960 ВЕРСТАК_ГДЕ_ХОЧЕШЬ;
   public static final class_2960 ВЕРСТАК_ПОСТАВИЛ;
   public static final Set<class_2960> ИНСТРУМЕНТЫ_САМ;
   public static final class_2960 КАМЕНЬ_ИДУ;
   public static final class_2960 КАМЕНЬ_РЯДОМ;
   public static final class_2960 КАМЕНЬ_УБЕЖАЛ;
   public static final class_2960 КАМЕНЬ_ДАЙ;
   public static final class_2960 КАМЕНЬ_СПАСИБО;
   public static final class_2960 КАМЕНЬ_КИРКА_ТУТ;
   public static final class_2960 КАМЕНЬ_СДЕЛАЛ;
   public static final Set<class_2960> КАМЕНЬ_САМ;
   public static final class_2960 ЖЕЛЕЗО_ДАЙ;
   public static final String ЖЕЛЕЗА_НЕТ = "железа нет";
   public static final class_2960 ЖЕЛЕЗО_СПАСИБО;
   public static final class_2960 ЖЕЛЕЗО_БЕЗ_ПРОСЬБЫ;
   public static final class_2960 ПЕЧКА_ГДЕ;
   public static final class_2960 ПЕЧКА_ПОКАЖУ;
   public static final class_2960 ПЕЧКА_ГДЕ_ХОЧЕШЬ;
   public static final class_2960 ПЕЧКА_ПОСТАВИЛ;
   public static final class_2960 ПЕЧКА_КАМЕНЬ_ДАЙ;
   public static final class_2960 ПЕЧКА_КАМЕНЬ_СПАСИБО;
   public static final class_2960 ПЕЧКА_КАМЕНЬ_МАЛО;
   public static final class_2960 ПЕЧКА_ЖДЁТ;
   public static final class_2960 ПЕЧКА_ВЕРНИ_СЛИТКИ;
   public static final class_2960 ПЕЧКА_ВЕРНИ_РУДУ;
   public static final class_2960 ПЕЧКА_ВЕРНИ_ТОПЛИВО;
   public static final class_2960 ПЕЧКА_ТОПЛИВО;
   public static final class_2960 ПЕЧКА_ВЕРНУЛ;
   public static final class_2960 ПЕЧКА_ЗЛЮСЬ;
   public static final class_2960 ПЕЧКА_ДРОВА_ЗЛЮСЬ;
   public static final class_2960 НАЙДИ_ЗЛЮСЬ_ПЕЧКА;
   public static final class_2960 ПЕЧКА_СЛОМАЛ;
   public static final class_2960 ШАХТА_ОСТАВИЛ_СЕБЕ;
   public static final class_2960 ЖЕЛЕЗО_СДЕЛАЛ;
   public static final Set<class_2960> ЖЕЛЕЗО_САМ;
   public static final class_2960 ИНВ_ДОМОЙ;
   public static final class_2960 ИНВ_ЗАБИТ;
   public static final class_2960 ИНВ_ВЫКИНУЛ;
   public static final class_2960 ИНВ_ДОГОНЮ;
   public static final Set<class_2960> ИНВЕНТАРЬ;
   public static final class_2960 ШАХТА_ВСКРЫЛ;
   public static final class_2960 ШАХТА_ЗАМЕТИЛ;
   public static final class_2960 ШАХТА_СЛЫШУ_БОЮСЬ;
   public static final class_2960 ШАХТА_СЛЫШУ_НЕ_БОЮСЬ;
   public static final class_2960 ШАХТА_ОТДАЮ;
   public static final class_2960 ШАХТА_ПРИМЕТА;
   public static final class_2960 ШАХТА_ПЫШНАЯ;
   public static final class_2960 ШАХТА_ЯГОДЫ_ЧТО;
   public static final class_2960 ШАХТА_ЯГОДЫ_СЪЕЛ;
   public static final class_2960 ШАХТА_КАРСТОВАЯ;
   public static final class_2960 ШАХТА_ВСПОМНИЛ;
   public static final class_2960 ШАХТА_ПРОСИТСЯ;
   public static final class_2960 ШАХТА_ПОШЛИ;
   public static final class_2960 ШАХТА_НЕ_ВЗЯЛ;
   public static final class_2960 ШАХТА_ДНЁМ_ПРОСИТСЯ;
   public static final class_2960 ШАХТА_ДНЁМ_ПОШЛИ;
   public static final class_2960 ШАХТА_ДНЁМ_НЕТ;
   public static final class_2960 БОЙ_ПРОСИТСЯ_НОЧЬЮ;
   public static final class_2960 БОЙ_ХОТЕЛ_ДРАТЬСЯ;
   public static final class_2960 ДОЛГИЙ_ПУТЬ;
   public static final class_2960 ДОЛГИЙ_БЕГ;
   public static final class_2960 ШАХТА_ЗАБРОШЕННАЯ;
   public static final class_2960 ШАХТА_ТЕЛЕЖКА;
   public static final class_2960 ШАХТА_ПАУТИНА;
   public static final class_2960 ШАХТА_РЕЛЬСЫ;
   public static final class_2960 ШАХТА_СПАВНЕР_ПАУКОВ;
   public static final class_2960 ШАХТА_ТЕМНИЦА;
   public static final class_2960 ШАХТА_СПАВНЕР;
   public static final class_2960 ШАХТА_СПАВНЕР_СЛОМАН;
   public static final class_2960 ШАХТА_ФАКЕЛ;
   public static final class_2960 ШАХТА_КРЕПОСТЬ;
   public static final class_2960 ШАХТА_БИБЛИОТЕКА;
   public static final class_2960 ШАХТА_РАМКА;
   public static final class_2960 ШАХТА_ЧЕШУЙНИЦА;
   public static final class_2960 ШАХТА_ПОРТАЛ_КРАЙ;
   public static final class_2960 ШАХТА_ГОРОД;
   public static final class_2960 ШАХТА_КРИКУН;
   public static final class_2960 ШАХТА_ВАРДЕН;
   public static final class_2960 ШАХТА_ЗАЛЫ;
   public static final class_2960 ШАХТА_ИСПЫТАНИЕ;
   public static final class_2960 ШАХТА_БРИЗ;
   public static final class_2960 ШАХТА_ХРАНИЛИЩЕ;
   public static final class_2960 ШАХТА_РАЗРУШЕННЫЙ_ПОРТАЛ;
   public static final class_2960 ШАХТА_ПОРТАЛ_АД;
   public static final class_2960 ШАХТА_ТЬМА;
   public static final class_2960 ШАХТА_ЖЕОДА;
   public static final class_2960 ШАХТА_ЖЕОДА_ИГРАЕТ;
   public static final class_2960 ШАХТА_КОСТИ;
   public static final class_2960 ШАХТА_КАНЬОН;
   public static final class_2960 ШАХТА_КАНЬОН_ЛАВА;
   public static final class_2960 ШАХТА_ОГРОМНАЯ;
   public static final class_2960 ШАХТА_СЛИЗЕНЬ;
   public static final class_2960 ШАХТА_ВЕРНУЛСЯ;
   public static final class_2960 ШАХТА_ДРАКОН;
   public static final class_2960 ГОРИТ;
   public static final class_2960 ШАХТА_НАУЧИЛСЯ;
   public static final class_2960 ШАХТА_ПЕРВЫЙ_УГОЛЬ;
   public static final class_2960 ШАХТА_ПЕРВОЕ_ЖЕЛЕЗО;
   public static final class_2960 ШАХТА_ПЕРВЫЙ_ЛАЗУРИТ;
   public static final class_2960 ШАХТА_ПЕРВОЕ_ЗОЛОТО;
   public static final class_2960 ШАХТА_ПЕРВАЯ_КРАСНАЯ;
   public static final class_2960 ШАХТА_ПЕРВЫЙ_АЛМАЗ;
   public static final class_2960 ШАХТА_ПЕРВЫЙ_ИЗУМРУД;
   public static final class_2960 ШАХТА_ОТДАЛ_РУДУ;
   public static final class_2960 САМ_В_ШАХТУ_ИДУ;
   public static final class_2960 САМ_В_ШАХТУ_ПОСЛЕ_ДОЖДЯ;
   public static final class_2960 САМ_В_ШАХТУ_ТЫ_ПРИШЁЛ;
   public static final class_2960 САМ_В_ШАХТУ_Я_С_ТОБОЙ;
   public static final class_2960 ШАХТА_КИРКА_ТРЕЩИТ;
   public static final class_2960 ШАХТА_КИРКА_ХОЗЯЙКИ_ВСЁ;
   public static final class_2960 ШАХТА_ДАЙ_КИРКУ;
   public static final class_2960 ШАХТА_КИРКА_ВСЁ;
   public static final class_2960 ШАХТА_НЕ_ВЗЯТЬ;
   public static final class_2960 ШАХТА_ЛАВА_ЗА;
   public static final class_2960 ШАХТА_ЛАВА_У;
   public static final class_2960 ШАХТА_УСТАЛ;
   public static final class_2960 ШАХТА_БЕЗ_СИЛ;
   public static final class_2960 СОН_НЕТ_ВТОРОЙ;
   public static final class_2960 СОН_ТЫ_ПОСТАВИЛ;
   public static final class_2960 СОН_ОДИН_ДАЛЕКО;
   public static final class_2960 СОН_ТЫ_НЕДАЛЕКО;
   public static final class_2960 СОН_ТЫ_ТУТ;
   public static final Set<class_2960> ШАХТА_МЕСТА;
   public static final Set<class_2960> ШАХТА;
   public static final class_2960 БОЙ_ДАЙ;
   public static final class_2960 БОЙ_КУЛАКАМИ;
   public static final class_2960 БОЙ_СЛОМАЛОСЬ;
   public static final class_2960 БОЙ_СТРЕЛ_НЕТ;
   public static final class_2960 БОЙ_МИМО;
   public static final class_2960 БОЙ_В_ЩИТ;
   public static final class_2960 БОЙ_КРИПЕР_ОТСКОК;
   public static final class_2960 БОЙ_КРИПЕР_ЦЕЛ;
   public static final class_2960 БОЙ_КРИПЕР_ЗАДЕЛО;
   public static final class_2960 БОЙ_КРИПЕР_ЩИТ;
   public static final class_2960 БОЙ_БРОСИЛ;
   public static final class_2960 БОЙ_С_ТОБОЙ_СНОВА;
   public static final class_2960 БОЙ_ДАЛЬШЕ_САМ;
   public static final class_2960 БОЙ_ИЗ_НОРЫ_ДОМОЙ;
   public static final class_2960 БОЙ_Я_ТУТ;
   public static final class_2960 БОЙ_ОН_ТУТ;
   public static final class_2960 БОЙ_НЕ_УХОДИ;
   public static final class_2960 БОЙ_ВЫЛЕЗ;
   public static final class_2960 БОЙ_КОРОБКА;
   public static final class_2960 БОЙ_ДРУГОЕ;
   public static final Set<class_2960> БОЙ;
   public static final List<String> ЦВЕТЫ_ОБЫЧНЫЕ;
   public static final List<String> ЦВЕТЫ_ОСОБЫЕ;
   public static final class_2960 ЦВЕТЫ_РАЗНЫЕ;
   public static final Set<class_2960> ЦВЕТЫ;
   public static final class_2960 ЕДА_ПРОСИТ;
   public static final class_2960 ЕДА_НАПОМНИТЬ;
   public static final class_2960 ЕДА_СПАСИБО;
   public static final class_2960 ЕДА_НЕ_ЕДА;
   public static final class_2960 ЕДА_НУ_ЛАДНО;
   public static final class_2960 ЕДА_СХОЖУ;
   public static final class_2960 ЕДА_ПОЕЛ;
   public static final class_2960 ЕДА_МОЁ;
   public static final class_2960 ЕДА_МОЁ_СПАСИБО;
   public static final class_2960 ЕДА_МОЁ_НЕТ;
   public static final class_2960 ДОБЫЧА_ЗЛЮСЬ;
   public static final class_2960 ДОБЫЧА_ДРОВА_ЗЛЮСЬ;
   public static final class_2960 ЕДА_ОТДАЁТ_СВОЮ;
   public static final class_2960 ЕДА_ОХОТА;
   public static final class_2960 ЕДА_ДОБЫЛ;
   public static final class_2960 ЕДА_СЫРОЕ;
   public static final class_2960 ЕДА_ЛЕНЬ;
   public static final class_2960 ЕДА_ОХОТА_НЕ_ВЫШЛА;
   public static final class_2960 ЕДА_ЗВЕРЬ_В_ВОДЕ;
   public static final class_2960 ЕДА_МЯСО_В_ВОДЕ;
   public static final class_2960 ЕДА_НЕ_ДОСТАТЬ_КОРОВУ;
   public static final class_2960 ЕДА_НЕ_ДОСТАТЬ_СВИНЬЮ;
   public static final class_2960 ЕДА_НЕ_ДОСТАТЬ_ОВЦУ;
   public static final class_2960 ЕДА_НЕ_ДОСТАТЬ_КУРИЦУ;
   public static final class_2960 ЕДА_ЗАМЕТИЛ;
   public static final class_2960 ЕДА_ОБОШЁЛ;
   public static final class_2960 ЕДА_ДОМОЙ;
   public static final class_2960 ЕДА_ПРИШЁЛ;
   public static final class_2960 ЕДА_УБЕЖАЛ;
   public static final class_2960 НАЙДИ_ИДУ;
   public static final class_2960 НАЙДИ_ДОЖДЬ;
   public static final class_2960 НАЙДИ_УСТАЛ;
   public static final class_2960 НАЙДИ_ПОД_ЗЕМЛЁЙ;
   public static final class_2960 НАЙДИ_ДЕРЖИ;
   public static final class_2960 НАЙДИ_НИЧЕГО;
   public static final class_2960 НАЙДИ_СЪЕЛ;
   public static final class_2960 НАЙДИ_НАШЁЛ_ТЕБЯ;
   public static final class_2960 НАЙДИ_ПОЛНЫЙ;
   public static final class_2960 НАЙДИ_ЗЛЮСЬ_УДАРЫ;
   public static final class_2960 НАЙДИ_ЗЛЮСЬ_СТЕНА;
   public static final class_2960 НАЙДИ_ЗЛЮСЬ_ДОБЫЧА;
   public static final class_2960 НАЙДИ_ЗЛЮСЬ_ВОДА;
   public static final class_2960 НАЙДИ_ЗА_МНОЙ_ДЕРЖИ;
   public static final class_2960 НАЙДИ_ЗА_МНОЙ_ПУСТО;
   public static final class_2960 ЕДА_БУРЧИТ;
   public static final class_2960 ЕДА_ТЫ_ЕШЬ;
   public static final class_2960 ЕДА_ЖДАЛ;
   public static final class_2960 ЕДА_ЖИТЕЛЬ;
   public static final class_2960 ЕДА_ЗОЛОТО;
   public static final class_2960 ЕДА_ЗОЛОТО_СЪЕЛ;
   public static final class_2960 ЕДА_БЕЗ_ПРОСЬБЫ;
   public static final class_2960 ЕДА_БЕЗ_ПРОСЬБЫ_МНОГО;
   public static final class_2960 ЕДА_ЗОЛОТО_ВМЕСТО;
   public static final Set<class_2960> НАЙДИ;
   public static final Set<class_2960> ЕДА;
   private static final List<class_2960> НЕ_ЗВЕРИ;
   private static final Map<class_2960, Integer> ПРИОРИТЕТ;
   private static final double РЯДОМ = (double)16.0F;
   private static final Pattern МЕТКА;
   private static final Pattern ХВОСТ;
   private static final Map<class_2960, List<Реплика>> ПРО;
   private static final Map<class_2960, String> ЗОВУТ;
   private static int отложено;
   private static final String ПАПКА = "assets/mcfriend/lines/";
   private static final Pattern С_НОМЕРОМ;
   private static final Pattern ПРИОРИТЕТ_СТРОКА;
   private static final Pattern ВЗГЛЯД_СТРОКА;
   private static final Pattern ГОЛОС_СТРОКА;
   private static final String ПОТОМ = ", потом ";
   private static final Map<String, Integer> ВЗГЛЯДЫ;
   static final double ТЕБЕ_СЛЫШНО = (double)16.0F;
   private static final Map<class_2960, Integer> ВЗГЛЯД;
   private static final Map<class_2960, String> ГОЛОС;
   private static final Map<class_2960, String> ГОЛОС_СНАЧАЛА;
   private static final Map<class_2960, class_2960> ГРУППА;
   private static final Pattern ГРУППА_СТРОКА;
   private static final Set<class_2960> БОИТСЯ;
   private static final Set<class_2960> ВЕНОЙ;
   private static final Map<class_2960, Double> ИЗДАЛЕКА;
   private static final Pattern ИЗДАЛЕКА_СТРОКА;
   private static final double ИЗДАЛЕКА_ОБЫЧНО = (double)16.0F;
   private static final double ВЫСОКО;

   private Lines() {
   }

   private static Set<String> обстановка() {
      Set<String> все = new LinkedHashSet(List.of("близко", "рядом", "видел", "у реки", "есть кровать", "нет кровати", "есть укрытие", "под крышей", "не под крышей", "нарочно", "случайно", "сухой", "ты под дождём", "не дома", "есть печка", "печка горит", "под деревом", "не под деревом", "мокрый", "энергия 0-3", "энергия 3-5", "энергия 5-7", "энергия 7-9", "энергия 9-10", "бодрый", "уставший", "без сил", "лёг с тобой", "в обмороке", "дом далеко", "своя", "твоя", "ничья", "колесом", "сам", "кровати нет"));
      все.addAll(Enemies.ГРУППЫ);
      все.addAll(Enemies.ПРИМЕТЫ);
      все.addAll(List.of("ясно", "у дома", "на меня"));
      все.addAll(List.of("один злой", "много злых"));
      все.addAll(List.of("неуверенный", "нейтральный", "уверенный", "кулаки", "много", "разные", "ранен", "ещё", "вместе", "меч", "броня", "лук", "стрелы", "щит", "умеет алмазный", "деревянный", "каменный", "железный", "золотой", "алмазный", "незеритовый", "кожаная", "кольчужная", "железная", "золотая", "алмазная", "незеритовая", "в воде", "на суше", "в деревне"));
      все.addAll(List.of("деревянная", "каменная"));
      все.add("ты пришёл");
      все.add("под");
      все.addAll(List.of("первый такой", "раз 1", "раз 2", "раз 3"));
      все.addAll(List.of("охота", "выше", "ниже", "за преградой", "сырое", "ел сам"));
      все.addAll(List.of("уголь", "железо", "золото", "красная пыль", "лазурит", "алмаз", "изумруд", "в темноте", "кто-то", "за стеной", "лава сверху", "лава звук", "гравий", "вода сверху", "пышная", "карстовая", "летучая мышь", "спрут", "аксолотль", "общее", "снова", "засвечусь"));
      все.add("туда");
      все.addAll(List.of("зачарованное яблоко", "незерит", "тотем", "элитры", "свой в деревне"));
      все.addAll(List.of("дом", "первый взгляд", "зазвенел"));
      все.addAll(List.of("роща есть", "рощи нет"));
      все.add("железа нет");
      все.addAll(Structures.метки());

      for(HomeGuess.Ступень с : HomeGuess.Ступень.values()) {
         все.add(с.слово);
      }

      for(HomeEvents.Как к : HomeEvents.Как.values()) {
         все.add(к.слово);
      }

      return Collections.unmodifiableSet(все);
   }

   public static String меткаЭнергии(double сил) {
      return сил < (double)3.0F ? (String)ЭНЕРГИЯ_МЕТКИ.get(0) : (сил < (double)5.0F ? (String)ЭНЕРГИЯ_МЕТКИ.get(1) : (сил < (double)7.0F ? (String)ЭНЕРГИЯ_МЕТКИ.get(2) : (сил < (double)9.0F ? (String)ЭНЕРГИЯ_МЕТКИ.get(3) : (String)ЭНЕРГИЯ_МЕТКИ.get(4))));
   }

   public static class_2960 подарок(String род, String место) {
      return McFriend.id("gift_" + род + "_" + место);
   }

   private static Set<class_2960> подарки() {
      Set<class_2960> все = new LinkedHashSet();

      for(String род : List.of("pickaxe", "axe", "shovel", "hoe")) {
         for(String место : List.of("thanks", "spare", "third", "better_spare", "better_main")) {
            все.add(подарок(род, место));
         }
      }

      все.add(подарок("axe", "too_good"));
      все.add(подарок("hoe", "too_good"));
      все.add(подарок("pickaxe", "too_good"));
      все.addAll(List.of(ПОДАРОК_УДОЧКА, ПОДАРОК_ЗАНЯТ, ПОДАРОК_ПОЧТИ, ПОДАРОК_НЕКУДА, ПОДАРОК_МНОГО));
      return Collections.unmodifiableSet(все);
   }

   private static Set<class_2960> вместе(Set<class_2960> было, class_2960... ещё) {
      Set<class_2960> все = new HashSet(было);
      Collections.addAll(все, ещё);
      return Set.copyOf(все);
   }

   public static class_2960 цветок(String имя) {
      return McFriend.id("flower_" + имя);
   }

   private static Set<class_2960> цветы() {
      Set<class_2960> все = new LinkedHashSet();

      for(String имя : ЦВЕТЫ_ОБЫЧНЫЕ) {
         все.add(цветок(имя));
      }

      for(String имя : ЦВЕТЫ_ОСОБЫЕ) {
         все.add(цветок(имя));
      }

      все.add(ЦВЕТЫ_РАЗНЫЕ);
      return Collections.unmodifiableSet(все);
   }

   public static boolean дождь(class_2960 вид) {
      return ДОЖДЬ_НАЧАЛСЯ.equals(вид) || ДОЖДЬ_БЕЖИТ.equals(вид) || ДОЖДЬ_УКРЫЛСЯ.equals(вид) || ДОЖДЬ_ДОМА.equals(вид) || ДОЖДЬ_НЕГДЕ.equals(вид) || ДОЖДЬ_ЖДЁТ.equals(вид) || ДОЖДЬ_КОНЧИЛСЯ.equals(вид) || СНЕГ.equals(вид);
   }

   public static boolean грохот(class_2960 вид) {
      return ВЗРЫВ.equals(вид) || МОЛНИЯ.equals(вид) || СПРЯТАЛСЯ.equals(вид) || КРОВАТЬ.equals(вид) || ФИТИЛЬ.equals(вид) || ПОСЛЕ_ФИТИЛЯ.equals(вид);
   }

   public static boolean вода(class_2960 вид) {
      return ПЕРЕД_ВОДОЙ.equals(вид) || ПЛЮХ.equals(вид) || ВЫЛЕЗ.equals(вид);
   }

   private static Integer взгляд(String слово) {
      Integer встроенное = (Integer)ВЗГЛЯДЫ.get(слово);
      return встроенное != null ? встроенное : Trick.свой(слово);
   }

   private static boolean тыРядом(class_1297 кто) {
      return кто.method_37908().method_8604(кто.method_23317(), кто.method_23318(), кто.method_23321(), (double)16.0F, (ты) -> !ты.method_7325() && ты.method_5805()) != null;
   }

   private static List<String> прочитать(String имя) {
      String файл = "assets/mcfriend/lines/" + имя + ".md";

      try {
         InputStream in = Lines.class.getClassLoader().getResourceAsStream(файл);

         List var8;
         label50: {
            try {
               if (in == null) {
                  var8 = null;
                  break label50;
               }

               var8 = (new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))).lines().toList();
            } catch (Throwable var6) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }
               }

               throw var6;
            }

            if (in != null) {
               in.close();
            }

            return var8;
         }

         if (in != null) {
            in.close();
         }

         return var8;
      } catch (Exception беда) {
         McFriend.LOGGER.warn("Реплики: {} не прочитался — {}", файл, беда.toString());
         return null;
      }
   }

   private static String группа(List<String> строки) {
      for(String строка : строки) {
         Matcher м = ГРУППА_СТРОКА.matcher(строка.trim().toLowerCase(Locale.ROOT));
         if (м.matches()) {
            return м.group(1);
         }
      }

      return null;
   }

   public static void load() {
      ПРО.clear();
      ЗОВУТ.clear();
      ПРИОРИТЕТ.clear();
      ВЗГЛЯД.clear();
      ГОЛОС.clear();
      ГОЛОС_СНАЧАЛА.clear();
      БОИТСЯ.clear();
      ВЕНОЙ.clear();
      ИЗДАЛЕКА.clear();
      отложено = 0;
      ГРУППА.clear();

      for(class_2960 вид : class_7923.field_41177.method_10235()) {
         List<String> строки = прочитать("minecraft".equals(вид.method_12836()) ? вид.method_12832() : вид.method_12836() + "_" + вид.method_12832());
         if (строки != null) {
            String группа = группа(строки);
            if (группа != null) {
               ГРУППА.put(вид, McFriend.id(группа));
            } else {
               разобрать(вид, строки);
            }
         }
      }

      for(class_2960 группа : new LinkedHashSet(ГРУППА.values())) {
         List<String> строки = прочитать(группа.method_12832());
         if (строки == null) {
            McFriend.LOGGER.warn("Реплики: группы «{}» нет — файла {}{}.md не нашлось", new Object[]{группа.method_12832(), "assets/mcfriend/lines/", группа.method_12832()});
         } else {
            разобрать(группа, строки);
         }
      }

      for(class_2960 что : НЕ_ЗВЕРИ) {
         List<String> строки = прочитать(что.method_12832());
         if (строки != null) {
            разобрать(что, строки);
         }
      }

      for(class_2960 что : ЦВЕТЫ) {
         List<String> строки = прочитать(что.method_12832());
         if (строки != null) {
            разобрать(что, строки);
         }
      }

      for(class_2960 что : ЕДА) {
         List<String> строки = прочитать(что.method_12832());
         if (строки != null) {
            разобрать(что, строки);
         }
      }

      for(class_2960 что : ПОДАРКИ) {
         List<String> строки = прочитать(что.method_12832());
         if (строки != null) {
            разобрать(что, строки);
         } else {
            McFriend.LOGGER.warn("Реплики: нет файла {}{}.md (инструменты, список беты п. 22)", "assets/mcfriend/lines/", что.method_12832());
         }
      }

      int всего = ПРО.values().stream().mapToInt(List::size).sum();
      McFriend.LOGGER.info("Реплики: {} зверей, {} фраз; ещё {} ждут условий и пока молчат", new Object[]{ПРО.size(), всего, отложено});
   }

   private static void разобрать(class_2960 вид, List<String> строки) {
      ЗОВУТ.put(вид, вид.method_12832());
      ПРИОРИТЕТ.put(вид, 1);

      for(String сырая : строки) {
         String строка = сырая.trim();
         if (строка.startsWith("# ")) {
            ЗОВУТ.put(вид, строка.substring(2).trim());
         } else if ("боится".equals(строка.toLowerCase(Locale.ROOT))) {
            БОИТСЯ.add(вид);
         } else if ("значок вена".equals(строка.toLowerCase(Locale.ROOT))) {
            ВЕНОЙ.add(вид);
         } else {
            Matcher издалека = ИЗДАЛЕКА_СТРОКА.matcher(строка.toLowerCase(Locale.ROOT));
            if (издалека.matches()) {
               ИЗДАЛЕКА.put(вид, издалека.group(1) == null ? (double)16.0F : Double.parseDouble(издалека.group(1)));
            } else {
               Matcher приоритет = ПРИОРИТЕТ_СТРОКА.matcher(строка.toLowerCase(Locale.ROOT));
               if (приоритет.matches()) {
                  ПРИОРИТЕТ.put(вид, Integer.parseInt(приоритет.group(1)));
               } else {
                  Matcher взгляд = ВЗГЛЯД_СТРОКА.matcher(строка.toLowerCase(Locale.ROOT));
                  if (взгляд.matches()) {
                     Integer какой = взгляд(взгляд.group(1).trim());
                     if (какой != null) {
                        ВЗГЛЯД.put(вид, какой);
                     } else {
                        McFriend.LOGGER.warn("Реплики: у «{}» взгляд «{}» мод не знает — знает {}", new Object[]{вид, взгляд.group(1).trim(), ВЗГЛЯДЫ.keySet()});
                     }
                  } else {
                     Matcher голос = ГОЛОС_СТРОКА.matcher(строка.toLowerCase(Locale.ROOT));
                     if (голос.matches()) {
                        String какой = голос.group(1).trim();
                        String сначала = null;
                        int потом = какой.indexOf(", потом ");
                        if (потом >= 0) {
                           сначала = какой.substring(0, потом).trim();
                           какой = какой.substring(потом + ", потом ".length()).trim();
                        }

                        if (Sounds.знаю(какой) && (сначала == null || Sounds.знаю(сначала))) {
                           ГОЛОС.put(вид, какой);
                           if (сначала != null) {
                              ГОЛОС_СНАЧАЛА.put(вид, сначала);
                           }
                        } else {
                           McFriend.LOGGER.warn("Реплики: у «{}» голос «{}» мод не знает", вид, голос.group(1).trim());
                        }
                     } else {
                        Matcher номер = С_НОМЕРОМ.matcher(строка);
                        if (номер.matches()) {
                           String текст = номер.group(1).trim();
                           if (текст.contains("(")) {
                              ++отложено;
                           } else {
                              Реплика реплика = реплика(текст);
                              if (реплика == null) {
                                 ++отложено;
                              } else if (!реплика.текст().isEmpty()) {
                                 ((List)ПРО.computeIfAbsent(вид, (любой) -> new ArrayList())).add(реплика);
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

   private static Реплика реплика(String строка) {
      List<String> условия = new ArrayList();
      List<Часть> части = new ArrayList();
      Integer взгляд = null;
      String голос = null;
      int пауза = 0;
      boolean моргнуть = false;
      Integer взглядВсей = null;
      String голосВсей = null;
      String тело = строка.trim();
      List<String> хвост = new ArrayList();

      for(Matcher конец = ХВОСТ.matcher(тело); конец.find(); конец = ХВОСТ.matcher(тело)) {
         хвост.add(0, конец.group(1));
         тело = тело.substring(0, конец.start()).trim();
      }

      boolean мурчитВКонце = false;

      for(String сырая : хвост) {
         if ("мурчит".equals(сырая.trim().toLowerCase(Locale.ROOT))) {
            мурчитВКонце = true;
         } else {
            Что что = разобрать(сырая, строка);
            if (что == null) {
               return null;
            }

            взглядВсей = что.взгляд() != null ? что.взгляд() : взглядВсей;
            голосВсей = что.голос() != null ? что.голос() : голосВсей;
            if (что.условие() != null) {
               условия.add(что.условие());
            }
         }
      }

      for(String сырой : Bubble.нарезать(тело)) {
         Matcher м = МЕТКА.matcher(сырой);

         while(м.find()) {
            Matcher какПауза = ПАУЗА.matcher(м.group(1).trim().toLowerCase(Locale.ROOT));
            if (какПауза.matches()) {
               пауза = Math.round(Float.parseFloat(какПауза.group(1).replace(',', '.')) * 20.0F);
            } else if ("моргнуть".equals(м.group(1).trim().toLowerCase(Locale.ROOT))) {
               моргнуть = true;
            } else if ("мурчит".equals(м.group(1).trim().toLowerCase(Locale.ROOT))) {
               части.add(new Часть("", взгляд, "мурчит", пауза, моргнуть));
               пауза = 0;
               моргнуть = false;
            } else {
               Что что = разобрать(м.group(1), строка);
               if (что == null) {
                  return null;
               }

               взгляд = что.взгляд() != null ? что.взгляд() : взгляд;
               голос = что.голос() != null ? что.голос() : голос;
               if (что.условие() != null) {
                  условия.add(что.условие());
               }
            }
         }

         String текст = МЕТКА.matcher(сырой).replaceAll("").trim();
         if (!текст.isEmpty()) {
            части.add(new Часть(текст, взгляд, голос, пауза, моргнуть));
            пауза = 0;
            моргнуть = false;
         }
      }

      if (мурчитВКонце) {
         части.add(new Часть("", взгляд, "мурчит", пауза, моргнуть));
      }

      if (взглядВсей != null || голосВсей != null) {
         for(int i = 0; i < части.size(); ++i) {
            Часть ч = (Часть)части.get(i);
            части.set(i, new Часть(ч.текст(), ч.взгляд() != null ? ч.взгляд() : взглядВсей, ч.голос() != null ? ч.голос() : голосВсей, ч.пауза(), ч.моргнуть()));
         }
      }

      StringBuilder текст = new StringBuilder();

      for(Часть ч : части) {
         текст.append(текст.isEmpty() ? "" : " ").append(ч.текст().isEmpty() && "мурчит".equals(ч.голос()) ? "(мурчит)" : ч.текст());
      }

      return new Реплика(текст.toString(), List.copyOf(условия), List.copyOf(части));
   }

   private static Что разобрать(String сырая, String строка) {
      String метка = сырая.trim().toLowerCase(Locale.ROOT);
      Matcher какВзгляд = ВЗГЛЯД_СТРОКА.matcher(метка);
      if (какВзгляд.matches()) {
         Integer взгляд = взгляд(какВзгляд.group(1).trim());
         if (взгляд == null) {
            McFriend.LOGGER.warn("Реплики: [{}] — такого взгляда мод не знает, знает {}; «{}» пока молчит", new Object[]{метка, ВЗГЛЯДЫ.keySet(), строка});
            return null;
         } else {
            return new Что(взгляд, (String)null, (String)null);
         }
      } else {
         Matcher какГолос = ГОЛОС_СТРОКА.matcher(метка);
         if (какГолос.matches()) {
            String голос = какГолос.group(1).trim();
            if (!Sounds.знаю(голос)) {
               McFriend.LOGGER.warn("Реплики: [{}] — такого голоса мод не знает; «{}» пока молчит", метка, строка);
               return null;
            } else {
               return new Что((Integer)null, голос, (String)null);
            }
         } else if (ПОВАДКИ.contains(метка)) {
            return new Что((Integer)null, (String)null, метка);
         } else if (!УСЛОВИЯ.contains(метка) && !ОБСТАНОВКА.contains(метка)) {
            McFriend.LOGGER.warn("Реплики: метку [{}] мод не знает — «{}» пока молчит", метка, строка);
            return null;
         } else {
            return new Что((Integer)null, (String)null, метка);
         }
      }
   }

   public static boolean знаем(class_1297 кто) {
      return знаем(имя(кто));
   }

   public static boolean знаем(class_2960 вид) {
      return !((List)ПРО.getOrDefault(вид, List.of())).isEmpty();
   }

   public static boolean сМетками(class_2960 вид, Set<String> метки) {
      for(Реплика р : (List)ПРО.getOrDefault(вид, List.of())) {
         if (р.условия().containsAll(метки)) {
            return true;
         }
      }

      return false;
   }

   public static boolean сМеткой(class_2960 вид, String метка) {
      for(Реплика р : (List)ПРО.getOrDefault(вид, List.of())) {
         if (р.условия().contains(метка)) {
            return true;
         }
      }

      return false;
   }

   public static Фраза про(class_1297 кто, Met встречи, class_5819 жребий) {
      return про(имя(кто), кто, встречи, жребий);
   }

   public static Фраза про(class_2960 вид, class_1297 кто, Met встречи, class_5819 жребий) {
      return про(вид, кто, встречи, жребий, Set.of());
   }

   public static Фраза про(class_2960 вид, class_1297 кто, Met встречи, class_5819 жребий, Set<String> есть) {
      return про(вид, кто, встречи, жребий, есть, Set.of());
   }

   public static Фраза про(class_2960 вид, class_1297 кто, Met встречи, class_5819 жребий, Set<String> есть, Set<String> нужно) {
      List<Реплика> можно = new ArrayList();

      for(Реплика р : (List)ПРО.getOrDefault(вид, List.of())) {
         if (р.условия().containsAll(нужно) && выполнено(р, вид, кто, встречи, есть)) {
            можно.add(р);
         }
      }

      if (можно.isEmpty()) {
         return new Фраза(List.of(), взгляд(вид), голос(вид));
      } else {
         if (кто != null && можно.stream().anyMatch((рx) -> рx.условия().contains("тебе"))) {
            label113: {
               if (тыРядом(кто)) {
                  if (!(кто instanceof BoryaEntity)) {
                     break label113;
                  }

                  BoryaEntity боря = (BoryaEntity)кто;
                  if (!боря.тебяНеВидит((Object)null)) {
                     break label113;
                  }
               }

               List<Реплика> безТебя = new ArrayList();

               for(Реплика р : можно) {
                  if (!р.условия().contains("тебе")) {
                     безТебя.add(р);
                  }
               }

               if (!безТебя.isEmpty()) {
                  можно = безТебя;
               }
            }
         }

         List<Реплика> впервые = new ArrayList();
         boolean перваяВстреча = встречи.встреч(вид) == 0;

         for(Реплика р : можно) {
            if (р.условия().contains("впервые") || перваяВстреча && р.условия().contains("первой")) {
               впервые.add(р);
            }
         }

         if (!впервые.isEmpty()) {
            можно = впервые;
         }

         Set<String> было = встречи.колода(вид);
         List<Реплика> свежие = new ArrayList();

         for(Реплика р : можно) {
            if (!было.contains(р.текст())) {
               свежие.add(р);
            }
         }

         if (свежие.isEmpty()) {
            было.clear();
            String прошлая = встречи.прошлая(вид);

            for(Реплика р : можно) {
               if (!р.текст().equals(прошлая)) {
                  свежие.add(р);
               }
            }

            if (свежие.isEmpty()) {
               свежие.addAll(можно);
            }
         }

         Реплика выбрана = (Реплика)свежие.get(жребий.method_43048(свежие.size()));
         String взята = выбрана.текст();
         было.add(взята);
         встречи.прошлая(вид, взята);
         if (выбрана.условия().contains("один раз")) {
            встречи.сказалРаз(вид, взята);
         }

         return собрать(выбрана, вид);
      }
   }

   public static List<Фраза> все(class_2960 вид) {
      List<Фраза> все = new ArrayList();

      for(Реплика р : (List)ПРО.getOrDefault(вид, List.of())) {
         все.add(собрать(р, вид));
      }

      return все;
   }

   private static Фраза собрать(Реплика выбрана, class_2960 вид) {
      int взглядЗверя = взгляд(вид);
      String голосЗверя = голос(вид);
      String голосСначала = (String)ГОЛОС_СНАЧАЛА.get(вид);
      List<Кусок> куски = new ArrayList();

      for(Часть ч : выбрана.части()) {
         String голосКуска = ч.голос() != null ? ч.голос() : (куски.isEmpty() && голосСначала != null ? голосСначала : голосЗверя);
         куски.add(new Кусок(ч.текст(), ч.взгляд() != null ? ч.взгляд() : взглядЗверя, голосКуска, ч.пауза(), ч.моргнуть()));
      }

      Set<String> повадки = new HashSet(выбрана.условия());
      повадки.retainAll(ПОВАДКИ);
      if (ВЕНОЙ.contains(вид)) {
         повадки.add("вена");
      }

      return new Фраза(List.copyOf(куски), взглядЗверя, голосЗверя, Set.copyOf(повадки));
   }

   public static Set<String> тексты(class_2960 вид, String условие) {
      Set<String> все = new HashSet();

      for(Реплика р : (List)ПРО.getOrDefault(вид, List.of())) {
         if (р.условия().contains(условие)) {
            все.add(р.текст());
         }
      }

      return все;
   }

   private static boolean выполнено(Реплика р, class_2960 вид, class_1297 кто, Met встречи, Set<String> есть) {
      int встреч = встречи.встреч(вид);

      for(String условие : р.условия()) {
         boolean var10000;
         switch (условие) {
            case "нет других":
               var10000 = !естьТакиеЖе(кто);
               break;
            case "впервые":
               var10000 = встреч == 0;
               break;
            case "уже видел":
               var10000 = встреч > 0;
               break;
            case "один раз":
               var10000 = !встречи.сказанаРаз(вид, р.текст());
               break;
            case "есть шерсть":
               if (кто instanceof class_1472 овца) {
                  if (!овца.method_6629()) {
                     var10000 = true;
                     break;
                  }
               }

               var10000 = false;
               break;
            case "стриженая":
               if (кто instanceof class_1472 овца) {
                  if (овца.method_6629()) {
                     var10000 = true;
                     break;
                  }
               }

               var10000 = false;
               break;
            case "ручной":
               var10000 = ручной(кто);
               break;
            case "дикий":
               var10000 = !ручной(кто);
               break;
            case "сидит":
               var10000 = сидит(кто);
               break;
            case "не сидит":
               var10000 = !сидит(кто);
               break;
            case "с торговцем":
               var10000 = сТорговцем(кто);
               break;
            case "без торговца":
               var10000 = !сТорговцем(кто);
               break;
            case "встречал торговца":
               var10000 = встречи.встреч(ТОРГОВЕЦ) > 0;
               break;
            case "не встречал торговца":
               var10000 = встречи.встреч(ТОРГОВЕЦ) == 0;
               break;
            case "пятится":
            case "не моргает":
            case "тебе":
            case "храбрится":
            case "прячется":
            case "под кровать":
            case "смотрит на вещи":
            case "вена":
            case "на рельсы":
               var10000 = true;
               break;
            case "близко":
            case "рядом":
            case "видел":
            case "у реки":
            case "есть кровать":
            case "нет кровати":
            case "есть укрытие":
            case "под крышей":
            case "не под крышей":
            case "нарочно":
            case "случайно":
               var10000 = есть.contains(условие);
               break;
            case "первой":
               var10000 = true;
               break;
            case "летает":
               var10000 = летает(кто);
               break;
            case "висит":
               if (кто instanceof class_1420 мышь) {
                  if (мышь.method_6450()) {
                     var10000 = true;
                     break;
                  }
               }

               var10000 = false;
               break;
            case "в снегу":
               var10000 = вСнегу(кто);
               break;
            case "не в снегу":
               var10000 = !вСнегу(кто);
               break;
            case "высоко":
               var10000 = солнцеВысоко(кто);
               break;
            case "полнолуние":
               var10000 = кто.method_37908().method_30273() == 0;
               break;
            default:
               var10000 = ОБСТАНОВКА.contains(условие) && есть.contains(условие);
         }

         boolean да = var10000;
         if (!да) {
            return false;
         }
      }

      return true;
   }

   public static boolean ручной(class_1297 кто) {
      if (кто instanceof class_1321 зверь) {
         return зверь.method_6181();
      } else {
         boolean var10000;
         if (кто instanceof class_1496 лошадь) {
            if (лошадь.method_6727()) {
               var10000 = true;
               return var10000;
            }
         }

         var10000 = false;
         return var10000;
      }
   }

   private static boolean сидит(class_1297 кто) {
      boolean var10000;
      if (кто instanceof class_1321 зверь) {
         if (зверь.method_6172()) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public static boolean боится(class_1297 кто) {
      return БОИТСЯ.contains(имя(кто));
   }

   public static boolean боится(class_2960 вид) {
      return БОИТСЯ.contains(вид);
   }

   public static boolean издалека(class_1297 кто) {
      return ИЗДАЛЕКА.containsKey(имя(кто));
   }

   public static double издалекаДаль(class_1297 кто) {
      return (Double)ИЗДАЛЕКА.getOrDefault(имя(кто), (double)0.0F);
   }

   private static boolean летает(class_1297 кто) {
      boolean var10000;
      if (кто instanceof class_1420 мышь) {
         if (!мышь.method_6450()) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   private static boolean сТорговцем(class_1297 кто) {
      return !кто.method_37908().method_8390(class_3989.class, кто.method_5829().method_1014((double)16.0F), class_1297::method_5805).isEmpty();
   }

   public static int приоритет(class_1297 кто) {
      return (Integer)ПРИОРИТЕТ.getOrDefault(имя(кто), 1);
   }

   public static int взгляд(class_2960 вид) {
      return (Integer)ВЗГЛЯД.getOrDefault(вид, 6);
   }

   private static String голос(class_2960 вид) {
      return (String)ГОЛОС.getOrDefault(вид, "спокойно");
   }

   private static boolean вСнегу(class_1297 кто) {
      class_2338 где = кто.method_24515();
      return ((class_1959)кто.method_37908().method_23753(где).comp_349()).method_33599(где);
   }

   private static boolean солнцеВысоко(class_1297 кто) {
      return Math.cos((double)кто.method_37908().method_8442(1.0F)) >= ВЫСОКО;
   }

   private static boolean естьТакиеЖе(class_1297 кто) {
      class_1299<?> вид = кто.method_5864();
      return !кто.method_37908().method_8333(кто, кто.method_5829().method_1014((double)16.0F), (рядом) -> рядом.method_5864() == вид && рядом.method_5805()).isEmpty();
   }

   public static class_2960 имя(class_1297 кто) {
      class_2960 вид = class_7923.field_41177.method_10221(кто.method_5864());
      return (class_2960)ГРУППА.getOrDefault(вид, вид);
   }

   public static String зовут(class_2960 вид) {
      return (String)ЗОВУТ.getOrDefault(вид, вид.method_12832());
   }

   public static Map<class_2960, String> звери() {
      return Collections.unmodifiableMap(ЗОВУТ);
   }

   public static boolean незверь(class_2960 вид) {
      return НЕ_ЗВЕРИ.contains(вид) || ПОДАРКИ.contains(вид);
   }

   public static int сколько(class_2960 вид) {
      return ((List)ПРО.getOrDefault(вид, List.of())).size();
   }

   public static class_1299<?> вид(class_2960 имя) {
      return (class_1299)class_7923.field_41177.method_17966(имя).orElse((Object)null);
   }

   static {
      ДРОВА = Set.of(ДРОВА_ИДУ, ДРОВА_НЕТ_ТОПОРА, ДРОВА_ВЗЯЛ_ТОПОР, ДРОВА_СПАСИБО_А_ТОПОР, ДРОВА_РУКАМИ, ДРОВА_ДРУГАЯ_ПОРОДА, ДРОВА_МОЖНО_ТВОЁ, ДРОВА_МОЖНО, ДРОВА_НЕЛЬЗЯ, ДРОВА_ДЕРЖИ, ДРОВА_ЯБЛОКО, ДРОВА_В_СУНДУКЕ, ДРОВА_ИЗ_СУНДУКА, ДРОВА_ПРИ_ВСТРЕЧЕ, ДРОВА_ИЩУ_ДАЛЬШЕ, ДРОВА_НЕ_НАШЁЛ, ДРОВА_ТОПОР_СЛОМАЛСЯ, ДРОВА_БЕЗ_СИЛ, ДРОВА_УСТАЛ, ДРОВА_ВЫСПАЛСЯ, ДРОВА_ДОЖДЬ, ДРОВА_ДОЖДЬ_ПОШЁЛ, ДРОВА_ПРЯЧУСЬ, ДРОВА_УКРЫТИЕ_ДЕРЖИ, ДРОВА_ДОЖДЬ_ДЕРЖИ, ДРОВА_НОЧЬЮ, ДРОВА_ПОМОГУ, ДРОВА_БЕРУСЬ_РЯДОМ, ДРОВА_ПОМОГ_ДЕРЖИ, ДРОВА_ЗЛЮСЬ, ДРОВА_НЕ_ПОДНЯЛ, ДРОВА_УЖЕ, ДРОВА_ДОРУБЛЮ, ДРОВА_ХВАТИТ, ДРОВА_УЖЕ_ПОМОГАЮ, ДРОВА_ОТДАМ_СНОВА, ДРОВА_БРОСАЮ_СНИЗУ, ДРОВА_БРОСАЮ_ОТСЮДА, ДРОВА_СПУСКАЙСЯ, ДРОВА_МЕСТО_ЕСТЬ, ДРОВА_ЕЩЁ_А_В_СУНДУКЕ, ДРОВА_БОЛЬШЕ_НЕТ, ДРОВА_НЕ_УМЕЮ, ДРОВА_ПОДОЖДУ, ДРОВА_ДЕРЕВЬЕВ_НЕТ, ДРОВА_ДАЛЕКО, ДРОВА_ТЫ_УБЕЖАЛ, ДРОВА_ТЫ_УШЁЛ, ДРОВА_НЕ_УСПЕЛ, ДРОВА_ТЫ_ЗАБРАЛ);
      УСТАЛ_ЗА_ТОБОЙ = McFriend.id("tired_follow");
      ПАДАЮ = McFriend.id("faint_fall");
      ГРОЗА_ДНЁМ = McFriend.id("sleep_storm");
      ЭНЕРГИЯ_МЕТКИ = List.of("энергия 0-3", "энергия 3-5", "энергия 5-7", "энергия 7-9", "энергия 9-10");
      БОЙ_ЗАМЕТИЛ = McFriend.id("foe_seen");
      БОЙ_К_ТЕБЕ = McFriend.id("foe_to_you");
      БОЙ_ЗА_СПИНОЙ = McFriend.id("foe_behind");
      БОЙ_ДОМОЙ = McFriend.id("foe_home");
      БОЙ_СПАССЯ = McFriend.id("foe_safe");
      БОЙ_СЗАДИ = McFriend.id("foe_warn");
      БОЙ_ДЕРЖИСЬ = McFriend.id("foe_cheer");
      БОЙ_РАНЕН = McFriend.id("foe_hurt");
      БОЙ_НА_СТОЛБЕ = McFriend.id("foe_pillar");
      БОЙ_В_ДОМЕ = McFriend.id("foe_in_house");
      БОЙ_НОРА = McFriend.id("foe_burrow");
      БОЙ_КРИПЕР = McFriend.id("foe_creeper");
      БОЙ_НЕ_ЛЕЧЬ = McFriend.id("foe_no_sleep");
      БОЙ_ОПАСНО = McFriend.id("foe_refuse");
      БОЙ_ПРОВОДИ = McFriend.id("foe_escort");
      БОЙ_НЕ_ПРОВОДИЛ = McFriend.id("foe_escort_no");
      БОЙ_ПОШЛИ = McFriend.id("foe_escort_yes");
      БОЙ_ДОШЛИ = McFriend.id("foe_escort_home");
      БОЙ_СТРЕЛЯЕТ = McFriend.id("foe_arrows");
      БОЙ_НЕ_ТУДА = McFriend.id("foe_escort_wrong");
      БОЙ_ПО_ДОРОГЕ = McFriend.id("foe_escort_talk");
      БОЙ_УТРО = McFriend.id("foe_escort_morning");
      БОЙ_С_ТОБОЙ = McFriend.id("foe_with_you");
      БОЙ_ПРОВОДИ_СНОВА = McFriend.id("foe_escort_again");
      БОЙ_ДЕРУСЬ = McFriend.id("fight_start");
      БОЙ_ПОМОГАЮ = McFriend.id("fight_help");
      БОЙ_ПОБЕДИЛ = McFriend.id("fight_won");
      БОЙ_БРОСАЮ = McFriend.id("fight_quit");
      БОЙ_ИЗВИНИ = McFriend.id("fight_sorry");
      БОЙ_ВЗЯЛ = McFriend.id("fight_gear_got");
      БОЙ_НЕ_УМЕЮ = McFriend.id("fight_gear_too_good");
      ЛОПАТА_НЕ_УМЕЮ = McFriend.id("shovel_too_good");
      ПОДАРОК_УДОЧКА = McFriend.id("gift_rod");
      ПОДАРОК_ЗАНЯТ = McFriend.id("gift_busy");
      ПОДАРОК_ПОЧТИ = McFriend.id("gift_worn");
      ПОДАРОК_НЕКУДА = McFriend.id("gift_full");
      ПОДАРОК_МНОГО = McFriend.id("gift_many");
      ПОДАРКИ = подарки();
      БЛОКИ_ИДУ = McFriend.id("blocks_go");
      БЛОКИ_РЯДОМ = McFriend.id("blocks_dig_near");
      БЛОКИ_СПАСИБО = McFriend.id("blocks_thanks");
      БЛОКИ_ПЕРЕЕХАЛ = McFriend.id("blocks_spot_moved");
      БЛОКИ_УБЕЖАЛ = McFriend.id("blocks_ran_off");
      БЛОКИ_МНОГО = McFriend.id("blocks_too_many");
      БЛОКИ_ДАЙ = McFriend.id("blocks_ask");
      БЛОКИ = Set.of(БЛОКИ_ИДУ, БЛОКИ_РЯДОМ, БЛОКИ_СПАСИБО, БЛОКИ_ПЕРЕЕХАЛ, БЛОКИ_УБЕЖАЛ, БЛОКИ_МНОГО, БЛОКИ_ДАЙ);
      САЖЕНЦЫ_ИДУ = McFriend.id("sapling_go");
      РОЩА_ИДУ = McFriend.id("grove_go");
      САЖЕНЦЫ_СПАСИБО = McFriend.id("gift_sapling");
      САЖЕНЦЫ_МНОГО = McFriend.id("gift_sapling_many");
      ИНСТР_САМ_ТОПОР = McFriend.id("tools_axe_myself");
      ИНСТР_ТОПОР_В_ЛЕСУ = McFriend.id("tools_axe_forest");
      ИНСТР_СПАСИБО = McFriend.id("tools_thanks");
      ИНСТР_ДЕРЕВА_НЕТ = McFriend.id("tools_no_trees");
      ИНСТР_СДЕЛАЛ = McFriend.id("tools_made");
      ИНСТР_ИДУ = McFriend.id("tools_go");
      ВЕРСТАК_ГДЕ = McFriend.id("table_where");
      ВЕРСТАК_ПОКАЖУ = McFriend.id("table_show");
      ВЕРСТАК_ГДЕ_ХОЧЕШЬ = McFriend.id("table_anywhere");
      ВЕРСТАК_ПОСТАВИЛ = McFriend.id("table_placed");
      ИНСТРУМЕНТЫ_САМ = Set.of(ИНСТР_САМ_ТОПОР, ИНСТР_ТОПОР_В_ЛЕСУ, ИНСТР_СПАСИБО, ИНСТР_ДЕРЕВА_НЕТ, ИНСТР_ИДУ, ВЕРСТАК_ГДЕ, ВЕРСТАК_ПОКАЖУ, ВЕРСТАК_ГДЕ_ХОЧЕШЬ, ВЕРСТАК_ПОСТАВИЛ);
      КАМЕНЬ_ИДУ = McFriend.id("stone_go");
      КАМЕНЬ_РЯДОМ = McFriend.id("stone_dig_near");
      КАМЕНЬ_УБЕЖАЛ = McFriend.id("stone_ran_off");
      КАМЕНЬ_ДАЙ = McFriend.id("stone_ask");
      КАМЕНЬ_СПАСИБО = McFriend.id("stone_thanks");
      КАМЕНЬ_КИРКА_ТУТ = McFriend.id("stone_pickaxe_here");
      КАМЕНЬ_СДЕЛАЛ = McFriend.id("stone_made");
      КАМЕНЬ_САМ = Set.of(КАМЕНЬ_ИДУ, КАМЕНЬ_РЯДОМ, КАМЕНЬ_УБЕЖАЛ, КАМЕНЬ_ДАЙ, КАМЕНЬ_СПАСИБО, КАМЕНЬ_КИРКА_ТУТ);
      ЖЕЛЕЗО_ДАЙ = McFriend.id("iron_ask");
      ЖЕЛЕЗО_СПАСИБО = McFriend.id("iron_thanks");
      ЖЕЛЕЗО_БЕЗ_ПРОСЬБЫ = McFriend.id("iron_thanks_unasked");
      ПЕЧКА_ГДЕ = McFriend.id("furnace_where");
      ПЕЧКА_ПОКАЖУ = McFriend.id("furnace_show");
      ПЕЧКА_ГДЕ_ХОЧЕШЬ = McFriend.id("furnace_anywhere");
      ПЕЧКА_ПОСТАВИЛ = McFriend.id("furnace_placed");
      ПЕЧКА_КАМЕНЬ_ДАЙ = McFriend.id("furnace_stone_ask");
      ПЕЧКА_КАМЕНЬ_СПАСИБО = McFriend.id("furnace_stone_thanks");
      ПЕЧКА_КАМЕНЬ_МАЛО = McFriend.id("furnace_stone_few");
      ПЕЧКА_ЖДЁТ = McFriend.id("furnace_wait");
      ПЕЧКА_ВЕРНИ_СЛИТКИ = McFriend.id("furnace_give_ingots");
      ПЕЧКА_ВЕРНИ_РУДУ = McFriend.id("furnace_give_ore");
      ПЕЧКА_ВЕРНИ_ТОПЛИВО = McFriend.id("furnace_give_fuel");
      ПЕЧКА_ТОПЛИВО = McFriend.id("furnace_fuel_taken");
      ПЕЧКА_ВЕРНУЛ = McFriend.id("furnace_returned");
      ПЕЧКА_ЗЛЮСЬ = McFriend.id("furnace_refuse");
      ПЕЧКА_ДРОВА_ЗЛЮСЬ = McFriend.id("furnace_wood_refuse");
      НАЙДИ_ЗЛЮСЬ_ПЕЧКА = McFriend.id("hunger_fetch_refuse_furnace");
      ПЕЧКА_СЛОМАЛ = McFriend.id("furnace_broken");
      ШАХТА_ОСТАВИЛ_СЕБЕ = McFriend.id("mine_ore_keep");
      ЖЕЛЕЗО_СДЕЛАЛ = McFriend.id("iron_made");
      ЖЕЛЕЗО_САМ = Set.of(ЖЕЛЕЗО_ДАЙ, ЖЕЛЕЗО_СПАСИБО, ЖЕЛЕЗО_БЕЗ_ПРОСЬБЫ, ПЕЧКА_ГДЕ, ПЕЧКА_ПОКАЖУ, ПЕЧКА_ГДЕ_ХОЧЕШЬ, ПЕЧКА_ПОСТАВИЛ, ПЕЧКА_КАМЕНЬ_ДАЙ, ПЕЧКА_КАМЕНЬ_СПАСИБО, ПЕЧКА_КАМЕНЬ_МАЛО, ПЕЧКА_ЖДЁТ, ПЕЧКА_ВЕРНИ_СЛИТКИ, ПЕЧКА_ВЕРНИ_РУДУ, ПЕЧКА_ВЕРНИ_ТОПЛИВО, ПЕЧКА_ТОПЛИВО, ПЕЧКА_ВЕРНУЛ, ПЕЧКА_СЛОМАЛ, ШАХТА_ОСТАВИЛ_СЕБЕ);
      ИНВ_ДОМОЙ = McFriend.id("inv_go_unload");
      ИНВ_ЗАБИТ = McFriend.id("inv_follow_full");
      ИНВ_ВЫКИНУЛ = McFriend.id("inv_drop");
      ИНВ_ДОГОНЮ = McFriend.id("inv_follow_unload");
      ИНВЕНТАРЬ = Set.of(ИНВ_ДОМОЙ, ИНВ_ЗАБИТ, ИНВ_ВЫКИНУЛ, ИНВ_ДОГОНЮ);
      ШАХТА_ВСКРЫЛ = McFriend.id("mine_ore_opened");
      ШАХТА_ЗАМЕТИЛ = McFriend.id("mine_ore_seen");
      ШАХТА_СЛЫШУ_БОЮСЬ = McFriend.id("mine_heard_scared");
      ШАХТА_СЛЫШУ_НЕ_БОЮСЬ = McFriend.id("mine_heard_brave");
      ШАХТА_ОТДАЮ = McFriend.id("mine_ore_return");
      ШАХТА_ПРИМЕТА = McFriend.id("mine_danger_signs");
      ШАХТА_ПЫШНАЯ = McFriend.id("mine_lush_first");
      ШАХТА_ЯГОДЫ_ЧТО = McFriend.id("mine_berries_ask");
      ШАХТА_ЯГОДЫ_СЪЕЛ = McFriend.id("mine_berries_ate");
      ШАХТА_КАРСТОВАЯ = McFriend.id("mine_dripstone_first");
      ШАХТА_ВСПОМНИЛ = McFriend.id("mine_first_meet_recall");
      ШАХТА_ПРОСИТСЯ = McFriend.id("mine_ask_along");
      ШАХТА_ПОШЛИ = McFriend.id("mine_ask_yes");
      ШАХТА_НЕ_ВЗЯЛ = McFriend.id("mine_ask_no");
      ШАХТА_ДНЁМ_ПРОСИТСЯ = McFriend.id("ask_mine_day");
      ШАХТА_ДНЁМ_ПОШЛИ = McFriend.id("ask_mine_day_yes");
      ШАХТА_ДНЁМ_НЕТ = McFriend.id("ask_mine_day_no");
      БОЙ_ПРОСИТСЯ_НОЧЬЮ = McFriend.id("ask_fight_night");
      БОЙ_ХОТЕЛ_ДРАТЬСЯ = McFriend.id("ask_bed_wanted");
      ДОЛГИЙ_ПУТЬ = McFriend.id("follow_long_way");
      ДОЛГИЙ_БЕГ = McFriend.id("follow_run_long");
      ШАХТА_ЗАБРОШЕННАЯ = McFriend.id("mine_mineshaft_first");
      ШАХТА_ТЕЛЕЖКА = McFriend.id("mine_cart_chest");
      ШАХТА_ПАУТИНА = McFriend.id("mine_web_stuck");
      ШАХТА_РЕЛЬСЫ = McFriend.id("mine_rails");
      ШАХТА_СПАВНЕР_ПАУКОВ = McFriend.id("mine_spawner_spiders");
      ШАХТА_ТЕМНИЦА = McFriend.id("mine_dungeon_after");
      ШАХТА_СПАВНЕР = McFriend.id("mine_dungeon_spawner");
      ШАХТА_СПАВНЕР_СЛОМАН = McFriend.id("mine_spawner_broken");
      ШАХТА_ФАКЕЛ = McFriend.id("mine_spawner_torch");
      ШАХТА_КРЕПОСТЬ = McFriend.id("mine_stronghold_first");
      ШАХТА_БИБЛИОТЕКА = McFriend.id("mine_library");
      ШАХТА_РАМКА = McFriend.id("mine_end_portal_room");
      ШАХТА_ЧЕШУЙНИЦА = McFriend.id("mine_silverfish");
      ШАХТА_ПОРТАЛ_КРАЙ = McFriend.id("mine_end_portal_open");
      ШАХТА_ГОРОД = McFriend.id("mine_ancient_city_first");
      ШАХТА_КРИКУН = McFriend.id("mine_shrieker");
      ШАХТА_ВАРДЕН = McFriend.id("mine_warden");
      ШАХТА_ЗАЛЫ = McFriend.id("mine_trial_first");
      ШАХТА_ИСПЫТАНИЕ = McFriend.id("mine_trial_start");
      ШАХТА_БРИЗ = McFriend.id("mine_breeze_first");
      ШАХТА_ХРАНИЛИЩЕ = McFriend.id("mine_vault_open");
      ШАХТА_РАЗРУШЕННЫЙ_ПОРТАЛ = McFriend.id("mine_ruined_portal");
      ШАХТА_ПОРТАЛ_АД = McFriend.id("mine_nether_portal_lit");
      ШАХТА_ТЬМА = McFriend.id("mine_deep_dark_first");
      ШАХТА_ЖЕОДА = McFriend.id("mine_geode_first");
      ШАХТА_ЖЕОДА_ИГРАЕТ = McFriend.id("mine_geode_play");
      ШАХТА_КОСТИ = McFriend.id("mine_fossil_first");
      ШАХТА_КАНЬОН = McFriend.id("mine_canyon_first");
      ШАХТА_КАНЬОН_ЛАВА = McFriend.id("mine_canyon_lava");
      ШАХТА_ОГРОМНАЯ = McFriend.id("mine_huge_cave_first");
      ШАХТА_СЛИЗЕНЬ = McFriend.id("mine_slime_first");
      ШАХТА_ВЕРНУЛСЯ = McFriend.id("mine_nether_return");
      ШАХТА_ДРАКОН = McFriend.id("mine_end_dragon_won");
      ГОРИТ = McFriend.id("on_fire");
      ШАХТА_НАУЧИЛСЯ = McFriend.id("mine_pickaxe_learned");
      ШАХТА_ПЕРВЫЙ_УГОЛЬ = McFriend.id("mine_first_coal");
      ШАХТА_ПЕРВОЕ_ЖЕЛЕЗО = McFriend.id("mine_first_iron");
      ШАХТА_ПЕРВЫЙ_ЛАЗУРИТ = McFriend.id("mine_first_lapis");
      ШАХТА_ПЕРВОЕ_ЗОЛОТО = McFriend.id("mine_first_gold");
      ШАХТА_ПЕРВАЯ_КРАСНАЯ = McFriend.id("mine_first_redstone");
      ШАХТА_ПЕРВЫЙ_АЛМАЗ = McFriend.id("mine_first_diamond");
      ШАХТА_ПЕРВЫЙ_ИЗУМРУД = McFriend.id("mine_first_emerald");
      ШАХТА_ОТДАЛ_РУДУ = McFriend.id("mine_ore_give");
      САМ_В_ШАХТУ_ИДУ = McFriend.id("mine_solo_go");
      САМ_В_ШАХТУ_ПОСЛЕ_ДОЖДЯ = McFriend.id("mine_solo_rain");
      САМ_В_ШАХТУ_ТЫ_ПРИШЁЛ = McFriend.id("mine_solo_guest");
      САМ_В_ШАХТУ_Я_С_ТОБОЙ = McFriend.id("mine_solo_with_you");
      ШАХТА_КИРКА_ТРЕЩИТ = McFriend.id("mine_old_pickaxe_worn");
      ШАХТА_КИРКА_ХОЗЯЙКИ_ВСЁ = McFriend.id("mine_old_pickaxe_broke");
      ШАХТА_ДАЙ_КИРКУ = McFriend.id("mine_pickaxe_ask");
      ШАХТА_КИРКА_ВСЁ = McFriend.id("mine_pickaxe_broke");
      ШАХТА_НЕ_ВЗЯТЬ = McFriend.id("mine_ore_cant_pickaxe");
      ШАХТА_ЛАВА_ЗА = McFriend.id("mine_ore_lava_behind");
      ШАХТА_ЛАВА_У = McFriend.id("mine_ore_lava_near");
      ШАХТА_УСТАЛ = McFriend.id("mine_tired_stop");
      ШАХТА_БЕЗ_СИЛ = McFriend.id("mine_exhausted_home");
      СОН_НЕТ_ВТОРОЙ = McFriend.id("sleep_no_bed_near_you");
      СОН_ТЫ_ПОСТАВИЛ = McFriend.id("sleep_bed_you_placed");
      СОН_ОДИН_ДАЛЕКО = McFriend.id("sleep_woke_alone_far");
      СОН_ТЫ_НЕДАЛЕКО = McFriend.id("sleep_woke_you_near");
      СОН_ТЫ_ТУТ = McFriend.id("sleep_woke_you_here");
      ШАХТА_МЕСТА = Set.of(ШАХТА_ЗАБРОШЕННАЯ, ШАХТА_ТЕЛЕЖКА, ШАХТА_ПАУТИНА, ШАХТА_РЕЛЬСЫ, ШАХТА_СПАВНЕР_ПАУКОВ, ШАХТА_ТЕМНИЦА, ШАХТА_СПАВНЕР, ШАХТА_СПАВНЕР_СЛОМАН, ШАХТА_ФАКЕЛ, ШАХТА_КРЕПОСТЬ, ШАХТА_БИБЛИОТЕКА, ШАХТА_РАМКА, ШАХТА_ЧЕШУЙНИЦА, ШАХТА_ПОРТАЛ_КРАЙ, ШАХТА_ГОРОД, ШАХТА_КРИКУН, ШАХТА_ВАРДЕН, ШАХТА_ЗАЛЫ, ШАХТА_ИСПЫТАНИЕ, ШАХТА_БРИЗ, ШАХТА_ХРАНИЛИЩЕ, ШАХТА_РАЗРУШЕННЫЙ_ПОРТАЛ, ШАХТА_ПОРТАЛ_АД, ШАХТА_ТЬМА, ШАХТА_ЖЕОДА, ШАХТА_ЖЕОДА_ИГРАЕТ, ШАХТА_КОСТИ, ШАХТА_КАНЬОН, ШАХТА_КАНЬОН_ЛАВА, ШАХТА_ОГРОМНАЯ, ШАХТА_СЛИЗЕНЬ, ШАХТА_ВЕРНУЛСЯ, ШАХТА_ДРАКОН);
      ШАХТА = вместе(ШАХТА_МЕСТА, ШАХТА_ВСКРЫЛ, ШАХТА_ЗАМЕТИЛ, ШАХТА_СЛЫШУ_БОЮСЬ, ШАХТА_СЛЫШУ_НЕ_БОЮСЬ, ШАХТА_ОТДАЮ, ШАХТА_ПРИМЕТА, ШАХТА_ПЫШНАЯ, ШАХТА_ЯГОДЫ_ЧТО, ШАХТА_ЯГОДЫ_СЪЕЛ, ШАХТА_КАРСТОВАЯ, ШАХТА_ВСПОМНИЛ, ШАХТА_ПРОСИТСЯ, ШАХТА_ПОШЛИ, ШАХТА_НЕ_ВЗЯЛ, ШАХТА_ДНЁМ_ПРОСИТСЯ, ШАХТА_ДНЁМ_ПОШЛИ, ШАХТА_ДНЁМ_НЕТ, ШАХТА_ПЕРВОЕ_ЖЕЛЕЗО, ШАХТА_ПЕРВЫЙ_ЛАЗУРИТ, ШАХТА_ПЕРВОЕ_ЗОЛОТО, ШАХТА_ПЕРВАЯ_КРАСНАЯ, ШАХТА_ПЕРВЫЙ_АЛМАЗ, ШАХТА_ПЕРВЫЙ_ИЗУМРУД, ШАХТА_НАУЧИЛСЯ, ШАХТА_ПЕРВЫЙ_УГОЛЬ, ШАХТА_ОТДАЛ_РУДУ, САМ_В_ШАХТУ_ИДУ, САМ_В_ШАХТУ_ПОСЛЕ_ДОЖДЯ, САМ_В_ШАХТУ_ТЫ_ПРИШЁЛ, САМ_В_ШАХТУ_Я_С_ТОБОЙ, ШАХТА_КИРКА_ТРЕЩИТ, ШАХТА_КИРКА_ХОЗЯЙКИ_ВСЁ, ШАХТА_ДАЙ_КИРКУ, ШАХТА_КИРКА_ВСЁ, ШАХТА_НЕ_ВЗЯТЬ, ШАХТА_ЛАВА_ЗА, ШАХТА_ЛАВА_У, ШАХТА_УСТАЛ, ШАХТА_БЕЗ_СИЛ, СОН_НЕТ_ВТОРОЙ, СОН_ТЫ_ПОСТАВИЛ, СОН_ОДИН_ДАЛЕКО, СОН_ТЫ_НЕДАЛЕКО, СОН_ТЫ_ТУТ);
      БОЙ_ДАЙ = McFriend.id("fight_gear_ask");
      БОЙ_КУЛАКАМИ = McFriend.id("fight_gear_fists");
      БОЙ_СЛОМАЛОСЬ = McFriend.id("fight_gear_broke");
      БОЙ_СТРЕЛ_НЕТ = McFriend.id("fight_arrows_out");
      БОЙ_МИМО = McFriend.id("fight_dodge");
      БОЙ_В_ЩИТ = McFriend.id("fight_shield_arrow");
      БОЙ_КРИПЕР_ОТСКОК = McFriend.id("fight_creeper_hop");
      БОЙ_КРИПЕР_ЦЕЛ = McFriend.id("fight_creeper_safe");
      БОЙ_КРИПЕР_ЗАДЕЛО = McFriend.id("fight_creeper_hurt");
      БОЙ_КРИПЕР_ЩИТ = McFriend.id("fight_creeper_pit");
      БОЙ_БРОСИЛ = McFriend.id("foe_escort_left");
      БОЙ_С_ТОБОЙ_СНОВА = McFriend.id("foe_with_you_again");
      БОЙ_ДАЛЬШЕ_САМ = McFriend.id("foe_escort_self");
      БОЙ_ИЗ_НОРЫ_ДОМОЙ = McFriend.id("foe_burrow_self");
      БОЙ_Я_ТУТ = McFriend.id("foe_burrow_here");
      БОЙ_ОН_ТУТ = McFriend.id("foe_burrow_still");
      БОЙ_НЕ_УХОДИ = McFriend.id("foe_burrow_dontgo");
      БОЙ_ВЫЛЕЗ = McFriend.id("foe_burrow_out");
      БОЙ_КОРОБКА = McFriend.id("foe_box");
      БОЙ_ДРУГОЕ = McFriend.id("fight_gear_more");
      БОЙ = Set.of(БОЙ_ЗАМЕТИЛ, БОЙ_К_ТЕБЕ, БОЙ_ЗА_СПИНОЙ, БОЙ_ДОМОЙ, БОЙ_СПАССЯ, БОЙ_СЗАДИ, БОЙ_ДЕРЖИСЬ, БОЙ_РАНЕН, БОЙ_НА_СТОЛБЕ, БОЙ_В_ДОМЕ, БОЙ_НОРА, БОЙ_КРИПЕР, БОЙ_НЕ_ЛЕЧЬ, БОЙ_ОПАСНО, БОЙ_ПРОВОДИ, БОЙ_НЕ_ПРОВОДИЛ, БОЙ_ПОШЛИ, БОЙ_ДОШЛИ, БОЙ_СТРЕЛЯЕТ, БОЙ_НЕ_ТУДА, БОЙ_ПО_ДОРОГЕ, БОЙ_УТРО, БОЙ_С_ТОБОЙ, БОЙ_ПРОВОДИ_СНОВА, БОЙ_БРОСИЛ, БОЙ_ДЕРУСЬ, БОЙ_ПОМОГАЮ, БОЙ_ПОБЕДИЛ, БОЙ_БРОСАЮ, БОЙ_ИЗВИНИ, БОЙ_ВЗЯЛ, БОЙ_НЕ_УМЕЮ, БОЙ_ДАЙ, БОЙ_КУЛАКАМИ, БОЙ_СЛОМАЛОСЬ, БОЙ_С_ТОБОЙ_СНОВА, БОЙ_ДАЛЬШЕ_САМ, БОЙ_ИЗ_НОРЫ_ДОМОЙ, БОЙ_Я_ТУТ, БОЙ_ОН_ТУТ, БОЙ_НЕ_УХОДИ, БОЙ_ВЫЛЕЗ, БОЙ_КОРОБКА, БОЙ_ДРУГОЕ, БОЙ_СТРЕЛ_НЕТ, БОЙ_МИМО, БОЙ_В_ЩИТ, БОЙ_КРИПЕР_ОТСКОК, БОЙ_КРИПЕР_ЦЕЛ, БОЙ_КРИПЕР_ЗАДЕЛО, БОЙ_КРИПЕР_ЩИТ);
      ЦВЕТЫ_ОБЫЧНЫЕ = List.of("dandelion", "poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy", "cornflower", "lily_of_the_valley", "sunflower", "lilac", "peony", "rose_bush");
      ЦВЕТЫ_ОСОБЫЕ = List.of("wither_rose", "torchflower", "pitcher_plant");
      ЦВЕТЫ_РАЗНЫЕ = McFriend.id("flower_many");
      ЦВЕТЫ = цветы();
      ЕДА_ПРОСИТ = McFriend.id("hunger_ask");
      ЕДА_НАПОМНИТЬ = McFriend.id("hunger_remind");
      ЕДА_СПАСИБО = McFriend.id("hunger_thanks");
      ЕДА_НЕ_ЕДА = McFriend.id("hunger_not_food");
      ЕДА_НУ_ЛАДНО = McFriend.id("hunger_never_mind");
      ЕДА_СХОЖУ = McFriend.id("hunger_go");
      ЕДА_ПОЕЛ = McFriend.id("hunger_back");
      ЕДА_МОЁ = McFriend.id("hunger_mine");
      ЕДА_МОЁ_СПАСИБО = McFriend.id("hunger_mine_thanks");
      ЕДА_МОЁ_НЕТ = McFriend.id("hunger_mine_no");
      ДОБЫЧА_ЗЛЮСЬ = McFriend.id("hunger_mine_refuse");
      ДОБЫЧА_ДРОВА_ЗЛЮСЬ = McFriend.id("hunger_mine_wood_refuse");
      ЕДА_ОТДАЁТ_СВОЮ = McFriend.id("hunger_give_own");
      ЕДА_ОХОТА = McFriend.id("hunger_hunt");
      ЕДА_ДОБЫЛ = McFriend.id("hunger_got");
      ЕДА_СЫРОЕ = McFriend.id("hunger_raw");
      ЕДА_ЛЕНЬ = McFriend.id("hunger_lazy_ask");
      ЕДА_ОХОТА_НЕ_ВЫШЛА = McFriend.id("hunger_hunt_fail");
      ЕДА_ЗВЕРЬ_В_ВОДЕ = McFriend.id("hunger_animal_water");
      ЕДА_МЯСО_В_ВОДЕ = McFriend.id("hunger_meat_water");
      ЕДА_НЕ_ДОСТАТЬ_КОРОВУ = McFriend.id("hunger_cant_reach_cow");
      ЕДА_НЕ_ДОСТАТЬ_СВИНЬЮ = McFriend.id("hunger_cant_reach_pig");
      ЕДА_НЕ_ДОСТАТЬ_ОВЦУ = McFriend.id("hunger_cant_reach_sheep");
      ЕДА_НЕ_ДОСТАТЬ_КУРИЦУ = McFriend.id("hunger_cant_reach_chicken");
      ЕДА_ЗАМЕТИЛ = McFriend.id("hunger_spotted");
      ЕДА_ОБОШЁЛ = McFriend.id("hunger_around_empty");
      ЕДА_ДОМОЙ = McFriend.id("hunger_go_home");
      ЕДА_ПРИШЁЛ = McFriend.id("hunger_came_to_you");
      ЕДА_УБЕЖАЛ = McFriend.id("hunger_escaped");
      НАЙДИ_ИДУ = McFriend.id("hunger_fetch_ok");
      НАЙДИ_ДОЖДЬ = McFriend.id("hunger_fetch_rain");
      НАЙДИ_УСТАЛ = McFriend.id("hunger_fetch_tired");
      НАЙДИ_ПОД_ЗЕМЛЁЙ = McFriend.id("hunger_fetch_underground");
      НАЙДИ_ДЕРЖИ = McFriend.id("hunger_fetch_give");
      НАЙДИ_НИЧЕГО = McFriend.id("hunger_fetch_none");
      НАЙДИ_СЪЕЛ = McFriend.id("hunger_fetch_eat_own");
      НАЙДИ_НАШЁЛ_ТЕБЯ = McFriend.id("hunger_fetch_found_you");
      НАЙДИ_ПОЛНЫЙ = McFriend.id("hunger_fetch_full");
      НАЙДИ_ЗЛЮСЬ_УДАРЫ = McFriend.id("hunger_fetch_refuse_hit");
      НАЙДИ_ЗЛЮСЬ_СТЕНА = McFriend.id("hunger_fetch_refuse_wall");
      НАЙДИ_ЗЛЮСЬ_ДОБЫЧА = McFriend.id("hunger_fetch_refuse_loot");
      НАЙДИ_ЗЛЮСЬ_ВОДА = McFriend.id("hunger_fetch_refuse_push");
      НАЙДИ_ЗА_МНОЙ_ДЕРЖИ = McFriend.id("hunger_fetch_follow_give");
      НАЙДИ_ЗА_МНОЙ_ПУСТО = McFriend.id("hunger_fetch_follow_empty");
      ЕДА_БУРЧИТ = McFriend.id("hunger_follow_grumble");
      ЕДА_ТЫ_ЕШЬ = McFriend.id("hunger_you_eat");
      ЕДА_ЖДАЛ = McFriend.id("hunger_long_waited");
      ЕДА_ЖИТЕЛЬ = McFriend.id("hunger_village_house");
      ЕДА_ЗОЛОТО = McFriend.id("hunger_golden_given");
      ЕДА_ЗОЛОТО_СЪЕЛ = McFriend.id("hunger_golden_eaten");
      ЕДА_БЕЗ_ПРОСЬБЫ = McFriend.id("hunger_unasked_thanks");
      ЕДА_БЕЗ_ПРОСЬБЫ_МНОГО = McFriend.id("hunger_unasked_plenty");
      ЕДА_ЗОЛОТО_ВМЕСТО = McFriend.id("hunger_golden_instead");
      НАЙДИ = Set.of(НАЙДИ_ИДУ, НАЙДИ_ДОЖДЬ, НАЙДИ_УСТАЛ, НАЙДИ_ПОД_ЗЕМЛЁЙ, НАЙДИ_ЗЛЮСЬ_УДАРЫ, НАЙДИ_ЗЛЮСЬ_СТЕНА, НАЙДИ_ЗЛЮСЬ_ДОБЫЧА, НАЙДИ_ЗЛЮСЬ_ВОДА, НАЙДИ_ЗЛЮСЬ_ПЕЧКА, НАЙДИ_ЗА_МНОЙ_ДЕРЖИ, НАЙДИ_ЗА_МНОЙ_ПУСТО);
      ЕДА = Set.of(ЕДА_ПРОСИТ, ЕДА_НАПОМНИТЬ, ЕДА_СПАСИБО, ЕДА_НЕ_ЕДА, ЕДА_НУ_ЛАДНО, ЕДА_СХОЖУ, ЕДА_ПОЕЛ, ЕДА_МОЁ, ЕДА_МОЁ_СПАСИБО, ЕДА_МОЁ_НЕТ);
      НЕ_ЗВЕРИ = List.of(МЫСЛЬ, ЖЕЛЕЗО_ДАЙ, ЖЕЛЕЗО_СПАСИБО, ЖЕЛЕЗО_БЕЗ_ПРОСЬБЫ, ПЕЧКА_ГДЕ, ПЕЧКА_ПОКАЖУ, ПЕЧКА_ГДЕ_ХОЧЕШЬ, ПЕЧКА_ПОСТАВИЛ, ПЕЧКА_КАМЕНЬ_ДАЙ, ПЕЧКА_КАМЕНЬ_СПАСИБО, ПЕЧКА_КАМЕНЬ_МАЛО, ПЕЧКА_ЖДЁТ, ПЕЧКА_ВЕРНИ_СЛИТКИ, ПЕЧКА_ВЕРНИ_РУДУ, ПЕЧКА_ВЕРНИ_ТОПЛИВО, ПЕЧКА_ТОПЛИВО, ПЕЧКА_ВЕРНУЛ, ПЕЧКА_ЗЛЮСЬ, ПЕЧКА_ДРОВА_ЗЛЮСЬ, НАЙДИ_ЗЛЮСЬ_ПЕЧКА, ПЕЧКА_СЛОМАЛ, ШАХТА_ОСТАВИЛ_СЕБЕ, ЖЕЛЕЗО_СДЕЛАЛ, ДРОВА_ТЫ_ЗАБРАЛ, ЗАМУРОВАН_УКРЫТИЕ, ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ, ЗАМУРОВАН_УХОЖУ, ВОДА_СТОЛКНУЛ, ВОДА_ЗЛЮСЬ, ВОДА_ДРОВА_ЗЛЮСЬ, ЦЕННОЕ, НАЙДИ_ЗЛЮСЬ_ВОДА, НАЙДИ_ЗА_МНОЙ_ДЕРЖИ, НАЙДИ_ЗА_МНОЙ_ПУСТО, СОЛНЦЕ, ЛУНА, УСТАВИЛСЯ, ВЗРЫВ, МОЛНИЯ, СПРЯТАЛСЯ, КРОВАТЬ, ФИТИЛЬ, ПОСЛЕ_ФИТИЛЯ, ПЕРЕД_ВОДОЙ, ПЛЮХ, ВЫЛЕЗ, ДОМ_НАЧАЛ, ДОМ_ПОЧТИ, ДОМ_СТАЛ, ДОЖДЬ_НАЧАЛСЯ, ДОЖДЬ_БЕЖИТ, ДОЖДЬ_УКРЫЛСЯ, ДОЖДЬ_ДОМА, ДОЖДЬ_НЕГДЕ, ДОЖДЬ_ЖДЁТ, ДОЖДЬ_КОНЧИЛСЯ, СНЕГ, СПОКОЙНОЙ_НОЧИ, ЖИТЕЛЬ_В_КРОВАТИ, ЖИТЕЛЬ_В_ЧУЖОЙ, ВСТАЛ_ЗА_ТОБОЙ, УСТАЛ, ЖДУ_НОЧИ, БЕЗ_СИЛ, НЕ_ПОЙДУ, ОЧНУЛСЯ, РАЗБУДИЛ, СПЛЮ_ДНЁМ, НЕТ_КРОВАТИ, НЕТ_ДОМА, СПАТЬ_ПОД_ДОЖДЁМ, УДАРИЛИ_СОННОГО, В_ВОДЕ_БЕЗ_СИЛ, КРОВАТЬ_СЛОМАЛИ, МОКНУ, МОКНУ_БЕЗ_СИЛ, ГРОЗА_ДНЁМ, ПАДАЮ, КРОВАТЬ_ЗАНЯЛ, УСТУПИЛ, ИДУ_ЗА_ТОБОЙ, ЗА_МНОЙ_ХВАТИТ, ШАХТА_НЕ_ПОЛЕЗУ, ШАХТА_ДОМОЙ, ШАХТА_ВЫШЕЛ, УСТАЛ_ЗА_ТОБОЙ, ДАЛ_СДАЧИ, ЗЛЮСЬ, ЗАМУРОВАН_ЗЛЮСЬ, ЗАМУРОВАН_ДРОВА_ЗЛЮСЬ, ДОБЫЧА_ЗЛЮСЬ, ДОБЫЧА_ДРОВА_ЗЛЮСЬ, ЕДА_ОТДАЁТ_СВОЮ, ЕДА_ОХОТА, ЕДА_ДОБЫЛ, ЕДА_СЫРОЕ, ЕДА_ЛЕНЬ, ЕДА_ОХОТА_НЕ_ВЫШЛА, ЕДА_ЗВЕРЬ_В_ВОДЕ, ЕДА_МЯСО_В_ВОДЕ, ЕДА_НЕ_ДОСТАТЬ_КОРОВУ, ЕДА_НЕ_ДОСТАТЬ_СВИНЬЮ, ЕДА_НЕ_ДОСТАТЬ_ОВЦУ, ЕДА_НЕ_ДОСТАТЬ_КУРИЦУ, ЕДА_ЗАМЕТИЛ, ЕДА_ОБОШЁЛ, ЕДА_ДОМОЙ, ЕДА_ПРИШЁЛ, ЕДА_УБЕЖАЛ, НАЙДИ_ИДУ, НАЙДИ_ДОЖДЬ, НАЙДИ_УСТАЛ, НАЙДИ_ПОД_ЗЕМЛЁЙ, НАЙДИ_ДЕРЖИ, НАЙДИ_НИЧЕГО, НАЙДИ_СЪЕЛ, НАЙДИ_НАШЁЛ_ТЕБЯ, НАЙДИ_ПОЛНЫЙ, НАЙДИ_ЗЛЮСЬ_УДАРЫ, НАЙДИ_ЗЛЮСЬ_СТЕНА, НАЙДИ_ЗЛЮСЬ_ДОБЫЧА, ЕДА_БУРЧИТ, ЕДА_ТЫ_ЕШЬ, ЕДА_ЖДАЛ, ЕДА_ЖИТЕЛЬ, ЕДА_ЗОЛОТО, ЕДА_ЗОЛОТО_СЪЕЛ, ЕДА_БЕЗ_ПРОСЬБЫ, ЕДА_БЕЗ_ПРОСЬБЫ_МНОГО, ЕДА_ЗОЛОТО_ВМЕСТО, НЕ_ДОГНАЛ, ОТСТАЛ, НОВАЯ_КРОВАТЬ, КРОВАТЬ_СМЕНИЛАСЬ_В_ПУТИ, КРОВАТЬ_УЖЕ_НЕ_МОЯ, КРОВАТЬ_НЕ_ПРОЙТИ, ИДУ_СПАТЬ, УТРО, НЕ_ВЫСПАЛСЯ, ПРОМОК_ВО_СНЕ, ДВОЙНАЯ, НЕСУ_КРОВАТЬ, НЕСУ_А_ТЫ_ЗОВЁШЬ, ДРОВА_ИДУ, ДРОВА_НЕТ_ТОПОРА, ДРОВА_ВЗЯЛ_ТОПОР, ДРОВА_СПАСИБО_А_ТОПОР, ДРОВА_РУКАМИ, ДРОВА_ДРУГАЯ_ПОРОДА, ДРОВА_МОЖНО_ТВОЁ, ДРОВА_МОЖНО, ДРОВА_НЕЛЬЗЯ, ДРОВА_ДЕРЖИ, ДРОВА_ЯБЛОКО, ДРОВА_В_СУНДУКЕ, ДРОВА_ИЗ_СУНДУКА, ДРОВА_ПРИ_ВСТРЕЧЕ, ДРОВА_ИЩУ_ДАЛЬШЕ, ДРОВА_НЕ_НАШЁЛ, ДРОВА_ТОПОР_СЛОМАЛСЯ, ДРОВА_БЕЗ_СИЛ, ДРОВА_УСТАЛ, ДРОВА_ВЫСПАЛСЯ, ДРОВА_ДОЖДЬ, ДРОВА_ДОЖДЬ_ПОШЁЛ, ДРОВА_ПРЯЧУСЬ, ДРОВА_УКРЫТИЕ_ДЕРЖИ, ДРОВА_ДОЖДЬ_ДЕРЖИ, ДРОВА_НОЧЬЮ, ДРОВА_ПОМОГУ, ДРОВА_БЕРУСЬ_РЯДОМ, ДРОВА_ПОМОГ_ДЕРЖИ, ДРОВА_ЗЛЮСЬ, ДРОВА_НЕ_ПОДНЯЛ, ДРОВА_УЖЕ, ДРОВА_ДОРУБЛЮ, ДРОВА_ХВАТИТ, ДРОВА_УЖЕ_ПОМОГАЮ, ДРОВА_ОТДАМ_СНОВА, ДРОВА_БРОСАЮ_СНИЗУ, ДРОВА_БРОСАЮ_ОТСЮДА, ДРОВА_СПУСКАЙСЯ, ДРОВА_МЕСТО_ЕСТЬ, ДРОВА_ЕЩЁ_А_В_СУНДУКЕ, ДРОВА_БОЛЬШЕ_НЕТ, ДРОВА_НЕ_УМЕЮ, ДРОВА_ПОДОЖДУ, ДРОВА_ДЕРЕВЬЕВ_НЕТ, ДРОВА_ДАЛЕКО, ДРОВА_ТЫ_УБЕЖАЛ, ДРОВА_ТЫ_УШЁЛ, ДРОВА_НЕ_УСПЕЛ, ЗАМУРОВАН_ЗАЧЕМ, ЗАМУРОВАН_ЛОМАЮ, БОЙ_ЗАМЕТИЛ, БОЙ_К_ТЕБЕ, БОЙ_ЗА_СПИНОЙ, БОЙ_ДОМОЙ, БОЙ_СПАССЯ, БОЙ_СЗАДИ, БОЙ_ДЕРЖИСЬ, БОЙ_РАНЕН, БОЙ_НА_СТОЛБЕ, БОЙ_В_ДОМЕ, БОЙ_НОРА, БОЙ_КРИПЕР, БОЙ_НЕ_ЛЕЧЬ, БОЙ_ОПАСНО, БОЙ_ПРОВОДИ, БОЙ_НЕ_ПРОВОДИЛ, БОЙ_ПОШЛИ, БОЙ_ДОШЛИ, БОЙ_СТРЕЛЯЕТ, БОЙ_НЕ_ТУДА, БОЙ_ПО_ДОРОГЕ, БОЙ_УТРО, БОЙ_С_ТОБОЙ, БОЙ_ПРОВОДИ_СНОВА, БОЙ_БРОСИЛ, БОЙ_ДЕРУСЬ, БОЙ_ПОМОГАЮ, БОЙ_ПОБЕДИЛ, БОЙ_БРОСАЮ, БОЙ_ИЗВИНИ, БОЙ_ВЗЯЛ, БОЙ_НЕ_УМЕЮ, БОЙ_ДАЙ, БОЙ_КУЛАКАМИ, БОЙ_СЛОМАЛОСЬ, БОЙ_С_ТОБОЙ_СНОВА, БОЙ_ДАЛЬШЕ_САМ, БОЙ_ИЗ_НОРЫ_ДОМОЙ, БОЙ_Я_ТУТ, БОЙ_ОН_ТУТ, БОЙ_НЕ_УХОДИ, БОЙ_ВЫЛЕЗ, БОЙ_КОРОБКА, БОЙ_ДРУГОЕ, БОЙ_СТРЕЛ_НЕТ, БОЙ_МИМО, БОЙ_В_ЩИТ, БОЙ_КРИПЕР_ОТСКОК, БОЙ_КРИПЕР_ЦЕЛ, БОЙ_КРИПЕР_ЗАДЕЛО, БОЙ_КРИПЕР_ЩИТ, ЛОПАТА_НЕ_УМЕЮ, РЫБА_В_ДЕЛЕ, БЛОКИ_ИДУ, БЛОКИ_РЯДОМ, БЛОКИ_СПАСИБО, БЛОКИ_ПЕРЕЕХАЛ, БЛОКИ_УБЕЖАЛ, БЛОКИ_МНОГО, БЛОКИ_ДАЙ, САЖЕНЦЫ_ИДУ, РОЩА_ИДУ, САЖЕНЦЫ_СПАСИБО, САЖЕНЦЫ_МНОГО, ИНСТР_САМ_ТОПОР, ИНСТР_ТОПОР_В_ЛЕСУ, ИНСТР_СПАСИБО, ИНСТР_ДЕРЕВА_НЕТ, ИНСТР_СДЕЛАЛ, ИНСТР_ИДУ, ВЕРСТАК_ГДЕ, ВЕРСТАК_ПОКАЖУ, ВЕРСТАК_ГДЕ_ХОЧЕШЬ, ВЕРСТАК_ПОСТАВИЛ, КАМЕНЬ_ИДУ, КАМЕНЬ_РЯДОМ, КАМЕНЬ_УБЕЖАЛ, КАМЕНЬ_ДАЙ, КАМЕНЬ_СПАСИБО, КАМЕНЬ_КИРКА_ТУТ, КАМЕНЬ_СДЕЛАЛ, ШАХТА_ВСКРЫЛ, ШАХТА_ЗАМЕТИЛ, ШАХТА_СЛЫШУ_БОЮСЬ, ШАХТА_СЛЫШУ_НЕ_БОЮСЬ, ШАХТА_ОТДАЮ, ШАХТА_ПРИМЕТА, ШАХТА_ПЫШНАЯ, ШАХТА_ЯГОДЫ_ЧТО, ШАХТА_ЯГОДЫ_СЪЕЛ, ШАХТА_КАРСТОВАЯ, ШАХТА_ВСПОМНИЛ, ШАХТА_ПРОСИТСЯ, ШАХТА_ПОШЛИ, ШАХТА_НЕ_ВЗЯЛ, ШАХТА_ДНЁМ_ПРОСИТСЯ, ШАХТА_ДНЁМ_ПОШЛИ, ШАХТА_ДНЁМ_НЕТ, БОЙ_ПРОСИТСЯ_НОЧЬЮ, БОЙ_ХОТЕЛ_ДРАТЬСЯ, ДОЛГИЙ_ПУТЬ, ДОЛГИЙ_БЕГ, ШАХТА_ЗАБРОШЕННАЯ, ШАХТА_ТЕЛЕЖКА, ШАХТА_ПАУТИНА, ШАХТА_РЕЛЬСЫ, ШАХТА_СПАВНЕР_ПАУКОВ, ШАХТА_ТЕМНИЦА, ШАХТА_СПАВНЕР, ШАХТА_СПАВНЕР_СЛОМАН, ШАХТА_ФАКЕЛ, ШАХТА_КРЕПОСТЬ, ШАХТА_БИБЛИОТЕКА, ШАХТА_РАМКА, ШАХТА_ЧЕШУЙНИЦА, ШАХТА_ПОРТАЛ_КРАЙ, ШАХТА_ГОРОД, ШАХТА_КРИКУН, ШАХТА_ВАРДЕН, ШАХТА_ЗАЛЫ, ШАХТА_ИСПЫТАНИЕ, ШАХТА_БРИЗ, ШАХТА_ХРАНИЛИЩЕ, ШАХТА_РАЗРУШЕННЫЙ_ПОРТАЛ, ШАХТА_ПОРТАЛ_АД, ШАХТА_ТЬМА, ШАХТА_ЖЕОДА, ШАХТА_ЖЕОДА_ИГРАЕТ, ШАХТА_КОСТИ, ШАХТА_КАНЬОН, ШАХТА_КАНЬОН_ЛАВА, ШАХТА_ОГРОМНАЯ, ШАХТА_СЛИЗЕНЬ, ШАХТА_ВЕРНУЛСЯ, ШАХТА_ДРАКОН, ИНВ_ДОМОЙ, ИНВ_ЗАБИТ, ИНВ_ВЫКИНУЛ, ИНВ_ДОГОНЮ, ДОМОЙ_ИДУ, ДОМОЙ_ЗЛОЙ, ДОМОЙ_БЕЗ_СИЛ, ПЕРВАЯ_ФРАЗА, ГОРИТ, ШАХТА_ПЕРВОЕ_ЖЕЛЕЗО, ШАХТА_ПЕРВЫЙ_ЛАЗУРИТ, ШАХТА_ПЕРВОЕ_ЗОЛОТО, ШАХТА_ПЕРВАЯ_КРАСНАЯ, ШАХТА_ПЕРВЫЙ_АЛМАЗ, ШАХТА_ПЕРВЫЙ_ИЗУМРУД, ШАХТА_НАУЧИЛСЯ, ШАХТА_ПЕРВЫЙ_УГОЛЬ, ШАХТА_ОТДАЛ_РУДУ, САМ_В_ШАХТУ_ИДУ, САМ_В_ШАХТУ_ПОСЛЕ_ДОЖДЯ, САМ_В_ШАХТУ_ТЫ_ПРИШЁЛ, САМ_В_ШАХТУ_Я_С_ТОБОЙ, ШАХТА_КИРКА_ТРЕЩИТ, ШАХТА_КИРКА_ХОЗЯЙКИ_ВСЁ, ШАХТА_ДАЙ_КИРКУ, ШАХТА_КИРКА_ВСЁ, ШАХТА_НЕ_ВЗЯТЬ, ШАХТА_ЛАВА_ЗА, ШАХТА_ЛАВА_У, ШАХТА_УСТАЛ, ШАХТА_БЕЗ_СИЛ, СОН_НЕТ_ВТОРОЙ, СОН_ТЫ_ПОСТАВИЛ, СОН_ОДИН_ДАЛЕКО, СОН_ТЫ_НЕДАЛЕКО, СОН_ТЫ_ТУТ);
      ПРИОРИТЕТ = new LinkedHashMap();
      МЕТКА = Pattern.compile("\\[([^\\]]+)\\]");
      ХВОСТ = Pattern.compile("\\s*\\[([^\\]]+)\\]\\s*$");
      ПРО = new LinkedHashMap();
      ЗОВУТ = new LinkedHashMap();
      С_НОМЕРОМ = Pattern.compile("^\\d+\\.\\s*(.*)$");
      ПРИОРИТЕТ_СТРОКА = Pattern.compile("^приоритет\\s+(-?\\d+)$");
      ВЗГЛЯД_СТРОКА = Pattern.compile("^взгляд\\s+(.+)$");
      ГОЛОС_СТРОКА = Pattern.compile("^голос\\s+(.+)$");
      ВЗГЛЯДЫ = Map.ofEntries(Map.entry("удивление", 6), Map.entry("прищур", 3), Map.entry("испуг", 5), Map.entry("обычный", 0), Map.entry("сильный прищур", 7), Map.entry("вопрос", 8), Map.entry("радость", 9), Map.entry("не испугался", 10), Map.entry("злость", 11), Map.entry("грусть", 12), Map.entry("обида", 13), Map.entry("недовольный", 14), Map.entry("настороженный", 15), Map.entry("страх", 16));
      ВЗГЛЯД = new LinkedHashMap();
      ГОЛОС = new LinkedHashMap();
      ГОЛОС_СНАЧАЛА = new LinkedHashMap();
      ГРУППА = new LinkedHashMap();
      ГРУППА_СТРОКА = Pattern.compile("^группа\\s+([a-z0-9_]+)$");
      БОИТСЯ = new HashSet();
      ВЕНОЙ = new HashSet();
      ИЗДАЛЕКА = new LinkedHashMap();
      ИЗДАЛЕКА_СТРОКА = Pattern.compile("^издалека(?:\\s+(\\d+))?$");
      ВЫСОКО = Math.sin(Math.toRadians((double)60.0F));
   }

   private static record Реплика(String текст, List<String> условия, List<Часть> части) {
   }

   private static record Часть(String текст, Integer взгляд, String голос, int пауза, boolean моргнуть) {
   }

   public static record Кусок(String текст, int взгляд, String голос, int пауза, boolean моргнуть) {
      public Кусок(String текст, int взгляд, String голос) {
         this(текст, взгляд, голос, 0, false);
      }

      public Кусок(String текст, int взгляд, String голос, int пауза) {
         this(текст, взгляд, голос, пауза, false);
      }

      public boolean мурчит() {
         return this.текст.isEmpty() && "мурчит".equals(this.голос);
      }

      String слово() {
         return this.мурчит() ? "(мурчит)" : this.текст;
      }
   }

   public static record Фраза(List<Кусок> куски, int взгляд, String голос, Set<String> повадки) {
      public Фраза(List<Кусок> куски, int взгляд, String голос) {
         this(куски, взгляд, голос, Set.of());
      }

      public boolean пусто() {
         return this.куски.isEmpty();
      }

      public boolean пятится() {
         return this.повадки.contains("пятится");
      }

      public boolean неМоргает() {
         return this.повадки.contains("не моргает");
      }

      public boolean вена() {
         return this.повадки.contains("вена");
      }

      public boolean тебе() {
         return this.повадки.contains("тебе");
      }

      public boolean храбрится() {
         return this.повадки.contains("храбрится");
      }

      public boolean прячется() {
         return this.повадки.contains("прячется");
      }

      public boolean подКровать() {
         return this.повадки.contains("под кровать");
      }

      public boolean наРельсы() {
         return this.повадки.contains("на рельсы");
      }

      public boolean наВещи() {
         return this.повадки.contains("смотрит на вещи");
      }

      public Фраза тон(String взгляд, String голос) {
         Integer лицо = взгляд == null ? null : Lines.взгляд(взгляд);
         List<Кусок> вышло = new ArrayList();

         for(Кусок к : this.куски) {
            вышло.add(new Кусок(к.текст(), лицо != null ? лицо : к.взгляд(), голос != null ? голос : к.голос(), к.пауза(), к.моргнуть()));
         }

         return new Фраза(List.copyOf(вышло), лицо != null ? лицо : this.взгляд, голос != null ? голос : this.голос, this.повадки);
      }

      public Фраза безИспуга() {
         List<Кусок> тише = new ArrayList();

         for(Кусок к : this.куски) {
            тише.add(new Кусок(к.текст(), к.взгляд() == 5 ? 15 : к.взгляд(), "урон".equals(к.голос()) ? "ворчит" : к.голос(), к.пауза(), к.моргнуть()));
         }

         return new Фраза(List.copyOf(тише), this.взгляд == 5 ? 15 : this.взгляд, "урон".equals(this.голос) ? "ворчит" : this.голос, this.повадки);
      }

      public Фраза подставить(Map<String, String> слова) {
         if (слова.isEmpty()) {
            return this;
         } else {
            List<Кусок> вышло = new ArrayList();

            for(Кусок к : this.куски) {
               String т = к.текст();

               int i;
               String слово;
               for(Map.Entry<String, String> с : слова.entrySet()) {
                  for(String метка = "{" + (String)с.getKey() + "}"; (i = т.indexOf(метка)) >= 0; т = т.substring(0, i) + слово + т.substring(i + метка.length())) {
                     String до = т.substring(0, i).stripTrailing();
                     boolean сБольшой = до.isEmpty() || до.endsWith(".") || до.endsWith("!") || до.endsWith("?");
                     слово = (String)с.getValue();
                     if (сБольшой && !слово.isEmpty()) {
                        char var10000 = Character.toUpperCase(слово.charAt(0));
                        слово = var10000 + слово.substring(1);
                     }
                  }
               }

               вышло.add(new Кусок(т, к.взгляд(), к.голос(), к.пауза(), к.моргнуть()));
            }

            return new Фраза(List.copyOf(вышло), this.взгляд, this.голос, this.повадки);
         }
      }

      public String текст() {
         StringBuilder всё = new StringBuilder();

         for(Кусок к : this.куски) {
            всё.append(всё.isEmpty() ? "" : " ").append(к.слово());
         }

         return всё.toString();
      }

      public int взглядНачала() {
         return this.куски.isEmpty() ? this.взгляд : ((Кусок)this.куски.get(0)).взгляд();
      }

      public int взглядКуска(int с) {
         return с >= 0 && с < this.куски.size() ? ((Кусок)this.куски.get(с)).взгляд() : this.взгляд;
      }

      public float прогон(int с) {
         if (с >= 0 && с < this.куски.size()) {
            int лицо = ((Кусок)this.куски.get(с)).взгляд();
            int тиков = 0;

            for(int i = с; i < this.куски.size() && ((Кусок)this.куски.get(i)).взгляд() == лицо; ++i) {
               тиков += Bubble.висеть((Кусок)this.куски.get(i));
            }

            return (float)тиков / 20.0F;
         } else {
            return 0.0F;
         }
      }

      public float держать(int с) {
         if (с >= 0 && с < this.куски.size()) {
            int лицо = ((Кусок)this.куски.get(с)).взгляд();
            int тиков = 0;

            for(int i = с; i < this.куски.size() && ((Кусок)this.куски.get(i)).взгляд() == лицо; ++i) {
               тиков += Bubble.висеть((Кусок)this.куски.get(i)) + ((Кусок)this.куски.get(i)).пауза();
            }

            return (float)тиков / 20.0F;
         } else {
            return 0.0F;
         }
      }

      public float длится() {
         int тиков = 0;

         for(Кусок к : this.куски) {
            тиков += Bubble.висеть(к) + к.пауза();
         }

         return (float)тиков / 20.0F;
      }
   }

   private static record Что(Integer взгляд, String голос, String условие) {
   }
}
