package net.donila.friend.task;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriendFabric;
import net.donila.friend.debug.Откуда;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Aim;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Terrain;
import net.donila.friend.perception.Ears;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
public final class Foe implements Task {
   static final int RANK = 55;
   static final double ОПАСНО_БЛИЖЕ = (double)16.0F;
   static final double ПЯТИТСЯ = (double)20.0F;
   static final double ПЯТИТСЯ_ДО = (double)22.0F;
   static final double БЕЖАТЬ = (double)10.0F;
   static final double К_ТЕБЕ = (double)32.0F;
   static final double ДОМ = (double)100.0F;
   static final double ДОМ_САМ = (double)30.0F;
   public static double домСамПроводы = (double)30.0F;
   public static double домСам = (double)100.0F;
   static final int ТЫ_БЕЖИШЬ = 20;
   static final double ТЫ_БЕЖИШЬ_ШАГ = 2.4;
   static final int НА_СТОН = 25;
   static final int ДОМА_ГЛЯДИТ = 50;
   static final double СТОН_УГОЛ = (double)70.0F;
   static final int ДОМА_ДАЛЬ = 12;
   static final double КРИЧИТ_БЛИЖЕ = (double)7.0F;
   static final int ТУТ_ЖДЁТ = 40;
   static final int ТУТ_НЕДАВНО = 100;
   static final double ОТКОПАЛ_БЛИЖЕ = (double)8.0F;
   static final int ВЫШЕЛ_ИДЁТ = 100;
   static final int УЗНАЛ_ЗЛЫХ = 10;
   static final double УШЁЛ_ОТ_НОРЫ = (double)10.0F;
   static final double РЯДОМ_С_ТОБОЙ = (double)8.0F;
   static final int ГЛЯДИТ = 30;
   static final int УДИВИЛСЯ = 12;
   static final int ОГЛЯДЫВАЕТСЯ = 30;
   static final int ДОСМОТРЕТЬ = 6;
   static final double БЕЖАТЬ_СРАЗУ = (double)8.0F;
   static final double ВПЛОТНУЮ = (double)3.0F;
   static final int ПЯТИТЬСЯ_ТИКОВ = 200;
   static final int ТИШИНА = 200;
   static final double ЗА_СПИНОЙ = (double)2.0F;
   static final int ЗА_СПИНОЙ_ВЫСОТА = 1;
   static final double ДОШЁЛ = 1.6;
   static final double ОТСТАЛ = (double)3.0F;
   static final int СПОКОЙНО = 40;
   static final int СПОКОЙНО_УБИТ = 20;
   static final int ЗА_СПИНОЙ_ГОВОРИТ = 100;
   static final int ПРОЧЬ = 14;
   static final double[] ПРОЧЬ_ВЕЕР = new double[]{(double)0.0F, (double)0.5F, (double)-0.5F, (double)1.0F, (double)-1.0F, (double)1.5F, (double)-1.5F, (double)2.0F, (double)-2.0F};
   static final int ПРОЧЬ_ВЫСОТА = 8;
   static final int ПРОЧЬ_ДУМАЕТ = 10;
   static final int ПРОЧЬ_ДУМАЕТ_ДО = 80;
   static final double СТОЛБ_ОТРЫВ = (double)8.0F;
   static final int ДОМ_НЕ_ДОВЕРЯЕТ = 1200;
   static final int ДОМОЙ_ТИКОВ = 600;
   static final int ДВЕРЬ_ТИКОВ = 200;
   static final double У_ДВЕРИ = 1.6;
   static final double У_ДВЕРИ_ПОЧТИ = 2.2;
   static final int ЗАЛИВКА = 10;
   static final int ДВЕРЕЙ = 4;
   static final double ТЫ_У_ДВЕРИ = (double)2.0F;
   static final double КОМНАТ_ДАЛЬ = (double)16.0F;
   static final int КОМНАТ = 6;
   static final double НЕ_МИМО = (double)2.0F;
   static final double НАСТИГ = (double)2.0F;
   static final double КРИПЕР_БЛИЖЕ = (double)8.0F;
   private static final Set<Шаг> СЛЫШИТ_НА_БЕГУ;
   static final double ОТ_КРИПЕРА = (double)8.0F;
   static final int ОТ_КРИПЕРА_ТИКОВ = 120;
   static final double ЩИТ_ОТ_КРИПЕРА = (double)6.0F;
   static final int УКРЫТИЕ_ИЩЕТ = 10;
   static final double ПОДОШЁЛ = (double)4.0F;
   static final double УШЁЛ = (double)24.0F;
   static final int ТИХО_ВЫЙТИ = 100;
   static final int СЛАТЬ_НЕ_ЧАЩЕ = 20;
   static final int НЕ_ПРОЙТИ = 3;
   static final int К_ТЕБЕ_НЕЛЬЗЯ = 600;
   static final int БИЛИ_У_ТЕБЯ = 40;
   static final double У_ТЕБЯ = (double)4.0F;
   private Шаг шаг;
   private static final Set<Шаг> ПРЯЧЕТСЯ;
   private Mob моб;
   private int тиков;
   private int trip;
   private BlockPos куда;
   private Burrow нора;
   private boolean нораПодЗемлёй;
   private boolean лёжа;
   private boolean сказал;
   private int доехал;
   private String откудаШаг;
   private BlockPos через;
   private boolean безОбхода;
   private long оглянулсяВ;
   private long оглянутьсяВ;
   private Mob глядит;
   private Player заКем;
   private Set<BlockPos> дом;
   private boolean закрыватьДвери;
   private ArrayDeque<BlockPos[]> комнаты;
   private Поиск комнатаПоиск;
   private BlockPos дверь;
   private BlockPos уДвери;
   private boolean закрывает;
   private final Set<BlockPos> неВышло;
   private long заливкаВ;
   private boolean дырявый;
   private BlockPos ждётУ;
   private long спокойноС;
   private long прочьВ;
   private int прочьСдвиг;
   private long домНеДоверяетДо;
   private BlockPos[] кКомнате;
   private Set<BlockPos> ударенДома;
   private int кКомнатеТиков;
   private long ударенДомаВ;
   private long кТебеНельзяДо;
   private long послалВ;
   private int неДошёл;
   private boolean загнан;
   private long нораСноваВ;
   private boolean пятитсяЗаТобой;
   private int толкнул;
   private long толкнутьВ;
   private long стонБыл;
   private List<BlockPos> проёмы;
   private Vec3 домаКуда;
   private long домаДо;
   private Vec3 тыБыл;
   private long тыБылВ;
   private long тыБежишьС;
   private boolean самДомой;
   private boolean комнатаВыбрана;
   private boolean кНореШёл;
   private boolean кНореПодошёл;
   private boolean крикнулТут;
   private boolean крикнулОнТут;
   private long ближеС;
   private long кричалТутВ;
   private boolean приТебе;
   private boolean сказатьЗарылся;
   private boolean зарылсяСказал;
   private long шлоВ;
   private Pillar столб;
   private Bunker коробка;
   static final double КОРОБКА_НЕ_БЛИЖЕ = (double)1.5F;
   static final double У_КОРОБКИ = (double)16.0F;
   private boolean сказатьЗаметил;
   static final int СКАЗАТЬ_НЕ_ПОЗЖЕ = 15;
   static final int ОГЛЯНУТЬСЯ_КАЖДЫЕ = 50;
   static final int ОГЛЯНУТЬСЯ_НА = 10;
   static final double ОБХОД = (double)2.0F;
   static final double ОБХОД_СБОКУ = (double)3.0F;
   static final double ДОБЕЖАЛ = (double)6.0F;
   static final double ПРИЖАЛ = (double)1.0F;
   static final double МЕСТО_ОТЪЕХАЛО = (double)1.0F;
   static final double МЕСТО_ДОШЁЛ = (double)0.5F;
   static final double СТРЕЛА_ДО_ТЕБЯ = (double)8.0F;
   private static final BlockPos[] ИЩЕТ;
   private Поиск поиск;
   static final double У_СТОЛБА = (double)4.0F;
   private float сторонаВНоре;
   private int сторонаВНореДо;
   private int вНореБыл;
   static final int НОРА_СНОВА = 100;
   static final double ЗЛОЙ_НА_ПОДХОДЕ = (double)8.0F;
   static final double ЗАГНАЛ_БЛИЖЕ = (double)4.0F;
   static final double ВЫЗЫВАТЕЛЬ_ДОСТАЁТ = (double)22.0F;
   static final double ВЫЗЫВАТЕЛЬ_ДАЛЬ = (double)26.0F;
   static final double ВЫЗЫВАТЕЛЬ_НЕ_ДАЛЬШЕ = (double)42.0F;
   static final double ВЫЗЫВАТЕЛЬ_ЗАБЫТЬ = (double)48.0F;
   private double отВызывателяДаль;
   private int отВызывателяУдар;
   static final double СБОКУ = (double)2.0F;
   static final double СТОИШЬ_РЯДОМ = (double)3.0F;
   static final double ТЫ_ИДЁШЬ = 0.04;
   private Vec3 провожуБыл;
   private long провожуБылВ;
   private Vec3 провожуШёл;
   static final double НЕ_ТУДА = (double)16.0F;
   static final double ПРОВОДЫ_БЕГОМ = (double)6.0F;
   private double доДомаВНачале;
   private boolean неТудаСказал;
   private HomeMemory.Дом домПроводов;
   private long проводыС;
   private boolean проситьСнова;
   private boolean сразуИдём;
   static final int ПО_ДОРОГЕ_НЕ_РАНЬШЕ = 600;
   private static final double У_ДОМА = (double)24.0F;
   static final int ДРАЛСЯ = 100;

   public Foe() {
      this.шаг = Шаг.НЕТ;
      this.trip = -1;
      this.доехал = -1;
      this.оглянулсяВ = -1L;
      this.дом = Set.of();
      this.неВышло = new HashSet();
      this.спокойноС = -1L;
      this.домНеДоверяетДо = Long.MIN_VALUE;
      this.кТебеНельзяДо = Long.MIN_VALUE;
      this.послалВ = -4611686018427387904L;
      this.нораСноваВ = -4611686018427387904L;
      this.толкнутьВ = -4611686018427387904L;
      this.стонБыл = Long.MIN_VALUE;
      this.тыБежишьС = -1L;
      this.ближеС = -1L;
      this.кричалТутВ = -4611686018427387904L;
      this.шлоВ = -4611686018427387904L;
      this.вНореБыл = -1000;
      this.отВызывателяДаль = (double)26.0F;
      this.доДомаВНачале = (double)-1.0F;
   }

   public boolean провожают() {
      return this.шаг == Шаг.ПРОВОЖАЮТ;
   }

   public static boolean лежит(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.лёжа) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public static boolean сидитДома(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.ДОМА) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public static Player прячетсяЗа(BoryaEntity who) {
      Task var2 = who.tasks().current();
      Player var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.ЗА_СПИНОЙ) {
            var10000 = дело.заКем;
            return var10000;
         }
      }

      var10000 = null;
      return var10000;
   }

   public static boolean бежитКТебе(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.К_ТЕБЕ) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   static boolean заСпиной(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.ЗА_СПИНОЙ) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public String name() {
      return "враг атакует";
   }

   public int rank() {
      return 55;
   }

   public String doing() {
      return this.шаг.label;
   }

   public boolean claims(BoryaEntity who) {
      if (who.level() instanceof ServerLevel && who.isAlive() && !who.погиб() && !who.isSleeping()) {
         if (!who.нораОткрыть().isEmpty() && !who.обморокСохранён()) {
            return true;
         } else if (who.проводить() != BoryaEntity.Проводить.НЕТ) {
            return true;
         } else if (this.столб != null && this.столб.наСтолбе(who)) {
            return true;
         } else if (this.коробка != null && this.коробка.наМесте(who)) {
            return true;
         } else {
            Enemies враги = who.враги();
            if (who.вПутиДомой()) {
               return враги.шипит(who, (double)8.0F) != null || вызыватель(who) != null || who.ранен() && враги.ближний(who, (double)16.0F) != null;
            } else if (враги.шипит(who, (double)8.0F) == null && вызыватель(who) == null && бежатьОт(who) == null && (!who.ранен() || враги.ближний(who, (double)16.0F) == null)) {
               if (Follow.наХоду(who)) {
                  return false;
               } else {
                  return враги.новый(who) != null || враги.услышан(who) != null && !ПодЗемлёй.слушаетСам(who) && !СамВШахту.слушаетСам(who) || пятиться(who) != null;
               }
            } else {
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private static Mob бежатьОт(BoryaEntity who) {
      Enemies враги = who.враги();
      Mob стрелок = враги.стрелок(who);
      if (стрелок != null && !ЗлойВШахте.заСтеной(who, стрелок)) {
         return стрелок;
      } else {
         Mob нацелился = враги.нацелился(who);
         return нацелился != null && ((double)нацелился.distanceTo(who) <= (double)10.0F || who.hurtTime > 0 || рядомСТобой(who)) && !Fight.возьмётся(who, нацелился) && !ЗлойВШахте.заСтеной(who, нацелился) ? нацелился : null;
      }
   }

   public static boolean рядомОпасно(BoryaEntity who) {
      Enemies враги = who.враги();
      return who.tasks().current() instanceof Foe || враги.нацелился(who) != null || враги.ближний(who, (double)16.0F) != null;
   }

   public static Set<String> тонОтказа(BoryaEntity who) {
      Enemies враги = who.враги();
      Mob м = враги.нацелился(who);
      return Set.of(Уверенность.тонДоДраки(who, м != null ? м : враги.ближний(who, (double)16.0F)));
   }

   public void begin(BoryaEntity who) {
      this.сброс();
      if (who.level().getGameTime() - this.шлоВ > 200L) {
         this.зарылсяСказал = false;
      }

      if (this.коробка != null) {
         if (this.коробка.наМесте(who)) {
            this.моб = who.враги().нацелился(who);
            this.сказатьЗарылся = true;
            this.наШаг(Шаг.КОРОБКА);
            return;
         }

         McFriendFabric.LOGGER.info("Боря: сбили с места — коробку бросаю");
         this.коробка = null;
      }

      if (!who.нораОткрыть().isEmpty()) {
         McFriendFabric.LOGGER.info("Боря: перезашли — сижу в норе дальше");
         this.лечь(who);
         this.наШаг(who.нораСтоя() ? Шаг.В_КОРОБКЕ : Шаг.В_НОРЕ);
      } else {
         if (this.столб != null) {
            if (this.столб.наСтолбе(who)) {
               this.моб = who.враги().нацелился(who);
               this.наШаг(this.столб.готов() ? Шаг.НА_СТОЛБЕ : Шаг.СТОЛБ);
               return;
            }

            McFriendFabric.LOGGER.info("Боря: сбили со столба — бросаю его");
            this.столб = null;
         }

         if (this.ударенДома == null || !this.послеУдараДома(who)) {
            if (who.проводить() == BoryaEntity.Проводить.ПРОСИТ) {
               this.наШаг(Шаг.ПРОСИТ);
               if (this.проситьСнова) {
                  this.проситьСнова = false;
                  McFriendFabric.LOGGER.info("Боря: опасность кончилась — прошу снова");
                  Remark.сказать(who, who.дом().дом() != null ? Lines.БОЙ_ПРОВОДИ_СНОВА : Lines.БОЙ_С_ТОБОЙ_СНОВА, this);
               }

            } else if (who.проводить() == BoryaEntity.Проводить.ПРОВОЖАЮТ) {
               this.провожают(who);
            } else {
               Enemies враги = who.враги();
               Mob крипер = враги.шипит(who, (double)8.0F);
               if (крипер != null) {
                  this.отКрипера(who, крипер);
               } else {
                  Mob вызыватель = вызыватель(who);
                  if (вызыватель != null) {
                     враги.заметил(вызыватель);
                     this.отВызывателя(who, вызыватель);
                  } else {
                     Mob нацелился = бежатьОт(who);
                     if (нацелился != null) {
                        if (!враги.замечен(нацелился) && !сразу(who, нацелился)) {
                           if (враги.видит(нацелился)) {
                              this.заметить(who, нацелился);
                           } else {
                              this.оглянуться(who, нацелился);
                           }

                        } else {
                           враги.заметил(нацелился);
                           this.бежать(who, нацелился, (ResourceLocation)null);
                        }
                     } else {
                        Mob рядом = who.ранен() ? враги.ближний(who, (double)16.0F) : null;
                        if (рядом != null) {
                           враги.заметил(рядом);
                           this.бежать(who, рядом, Lines.БОЙ_РАНЕН);
                        } else {
                           Mob новый = враги.новый(who);
                           if (новый != null) {
                              this.заметить(who, новый);
                           } else {
                              Mob услышан = враги.услышан(who);
                              if (услышан != null) {
                                 this.оглянуться(who, услышан);
                              } else {
                                 Mob от = пятиться(who);
                                 if (от != null) {
                                    this.пятиться(who, от);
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
   }

   public void tick(BoryaEntity who) {
      if (this.шаг != Шаг.НЕТ) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            this.шлоВ = мир.getGameTime();
            if (this.грохнуло(who, мир)) {
               return;
            }

            ++this.тиков;
            if (ПРЯЧЕТСЯ.contains(this.шаг)) {
               who.eyes().бой(16);
            }

            if (this.щитОтКрипера(who)) {
               return;
            }

            if (СЛЫШИТ_НА_БЕГУ.contains(this.шаг)) {
               Mob крипер = who.враги().шипит(who, (double)8.0F);
               if (крипер != null) {
                  who.крадётся(false);
                  this.отКрипера(who, крипер);
                  return;
               }
            }

            who.бежитОтЗлого(this.бежит(who));
            this.оглядыватьсяНаБегу(who);
            who.закрыватьЗаСобой(this.шаг == Шаг.ДОМОЙ || this.шаг == Шаг.В_КОМНАТУ);
            switch (this.шаг.ordinal()) {
               case 0:
                  this.глядит(who);
                  break;
               case 1:
                  this.оглядывается(who);
                  break;
               case 2:
                  this.пятится(who);
                  break;
               case 3:
               case 4:
                  this.уТебя(who);
                  break;
               case 5:
                  this.бежитДомой(who);
                  break;
               case 6:
                  this.дома(who);
                  break;
               case 7:
                  this.кДвери(who);
                  break;
               case 8:
                  this.вКомнате(who);
                  break;
               case 9:
                  this.прячется(who, мир);
                  break;
               case 10:
                  this.строитСтолб(who, мир);
                  break;
               case 11:
                  this.наСтолбе(who, мир);
                  break;
               case 12:
                  this.слезает(who, мир);
                  break;
               case 13:
                  this.строитКоробку(who, мир);
                  break;
               case 14:
               case 15:
                  this.вНоре(who, мир);
                  break;
               case 16:
                  this.выходит(who, мир);
                  break;
               case 17:
                  this.убегает(who);
                  break;
               case 18:
                  this.отКрипера(who);
                  break;
               case 19:
                  this.вУкрытии(who);
                  break;
               case 20:
                  this.выкапывается(who, мир);
                  break;
               case 21:
                  this.вышелКТебе(who);
                  break;
               case 22:
                  this.просит(who, мир);
                  break;
               case 23:
                  this.провожаешь(who, мир);
                  break;
               case 24:
                  this.отходитОтВызывателя(who);
            }

            return;
         }
      }

   }

   public void end(BoryaEntity who) {
      Task кто = who.tasks().вытесняет();
      who.опуститьЩит();
      who.закрыватьЗаСобой(false);
      who.бежитОтЗлого(false);
      who.неЗакрывать(this.дверь);
      who.вплавь(false);
      who.строить(false);
      who.строитьЕслиНет(false);
      this.через = null;
      if (who.hurtTime > 0 && who.getLastHurtByMob() instanceof Mob) {
         boolean бежит = this.шаг == Шаг.В_КОМНАТУ && this.ещёБежитВКомнату(who);
         if (бежит || this.шаг == Шаг.ДОМА || this.шаг == Шаг.ДВЕРЬ || this.шаг == Шаг.В_КОМНАТУ) {
            this.кКомнате = бежит ? new BlockPos[]{this.дверь, this.уДвери} : null;
            this.ударенДома = this.дом;
            this.кКомнатеТиков = this.тиков;
            this.ударенДомаВ = who.level().getGameTime();
         }
      }

      if (this.идёт(who)) {
         who.stop();
      }

      this.вольно(who);
      if (who.ordered()) {
         who.проводить(BoryaEntity.Проводить.НЕТ);
      }

      if (!(кто instanceof Faint) && !who.нораОткрыть().isEmpty()) {
         Level var4 = who.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var4;

            for(BlockPos где : who.нораОткрыть()) {
               мир.destroyBlock(где, true, who);
               who.подобрать(где);
            }

            who.нораОткрыть(List.of());
         }
      }

      if (this.лёжа) {
         this.лёжа = false;
         if (!(кто instanceof Faint) && !(кто instanceof Fallen)) {
            who.setPose(Pose.STANDING);
         }
      }

      this.сброс();
   }

   public boolean done(BoryaEntity who) {
      return this.шаг == Шаг.НЕТ;
   }

   private void сброс() {
      this.наШаг(Шаг.НЕТ);
      this.моб = null;
      this.тиков = 0;
      this.trip = -1;
      this.куда = null;
      this.нора = null;
      this.сказал = false;
      this.доехал = -1;
      this.глядит = null;
      this.заКем = null;
      this.дом = Set.of();
      this.спокойноС = -1L;
      this.неДошёл = 0;
      this.закрыватьДвери = false;
      this.дверь = null;
      this.уДвери = null;
      this.закрывает = false;
      this.неВышло.clear();
      this.заливкаВ = 0L;
      this.поиск = null;
      this.комнаты = null;
      this.комнатаПоиск = null;
      this.дырявый = false;
      this.ждётУ = null;
      this.проёмы = null;
      this.домаКуда = null;
      this.тыБыл = null;
      this.тыБежишьС = -1L;
      this.самДомой = false;
      this.комнатаВыбрана = false;
      this.сказатьЗарылся = false;
      this.прочьСдвиг = 0;
      this.загнан = false;
      this.нораСноваВ = -4611686018427387904L;
      this.толкнул = 0;
      this.толкнутьВ = -4611686018427387904L;
      this.пятитсяЗаТобой = false;
      this.изНорыЗабыть();
   }

   private void вольно(BoryaEntity who) {
      who.удирает(false);
      who.безЛопаты(false);
      who.крадётся(false);
      who.присесть(false);
      who.hurry(false);
      who.догоняет(false);
      who.eyes().отпустить();
   }

   private void кончить(BoryaEntity who) {
      if (this.идёт(who)) {
         who.stop();
      }

      this.вольно(who);
      this.наШаг(Шаг.НЕТ);
      this.зарылсяСказал = false;
      this.загнан = false;
   }

   private boolean идёт(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   private boolean послать(BoryaEntity who, BlockPos цель) {
      this.куда = цель;
      this.послалВ = who.level().getGameTime();
      boolean вплавь = this.шаг == Шаг.ПРОВОЖАЮТ && !Tiredness.устал(who);
      who.вплавь(вплавь);
      if (вплавь) {
         who.вплавьДо(who.level().getGameTime() + 40L);
      }

      who.строить(false);
      who.строитьЕслиНет(this.шаг == Шаг.К_ТЕБЕ || this.шаг == Шаг.ЗА_СПИНОЙ);
      if (who.sendTo(цель)) {
         this.trip = who.trip();
         return true;
      } else {
         this.trip = -1;
         ++this.неДошёл;
         return false;
      }
   }

   private boolean можноСлать(BoryaEntity who) {
      return who.level().getGameTime() - this.послалВ >= 20L;
   }

   private void заметить(BoryaEntity who, Mob м) {
      who.враги().заметил(м);
      this.наШаг(Шаг.ГЛЯДИТ);
      this.моб = м;
      this.тиков = 0;
      this.доехал = -1;
      who.eyes().смотреть(м);
      who.враги().стеречь(м);
      вздрогнуть(who, м);
      this.сказал = false;
      this.сказатьЗаметил = true;
      McFriendFabric.LOGGER.info("Боря: заметил злого — {} в {} бл", м.getType().getDescription().getString(), String.format(Locale.ROOT, "%.1f", м.distanceTo(who)));
   }

   private void сказатьКакДоехал(BoryaEntity who) {
      if (this.сказатьЗаметил && this.моб != null && this.моб.isAlive() && (повёрнут(who, this.моб) || this.тиков >= 15)) {
         boolean var10001;
         label50: {
            this.сказатьЗаметил = false;
            if (!Постройки.заметил(who, this.моб, this)) {
               label48: {
                  if (ПодЗемлёй.вТемноте(who, this.моб)) {
                     if (ПодЗемлёй.вТемнотеСказал(who, this.моб, this)) {
                        break label48;
                     }
                  } else if (Remark.сказать(who, Lines.БОЙ_ЗАМЕТИЛ, this, заметилМетки(who, this.моб))) {
                     break label48;
                  }

                  var10001 = false;
                  break label50;
               }
            }

            var10001 = true;
         }

         this.сказал = var10001;
         if (this.сказал) {
            who.подЗемлёй().сказалПро(this.моб);
         }

      }
   }

   public static boolean смотритНаЗлого(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.ГЛЯДИТ || дело.шаг == Шаг.ОГЛЯДЫВАЕТСЯ) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   private void глядит(BoryaEntity who) {
      this.рывком(who);
      this.сказатьКакДоехал(who);
      if (!this.досмотрел(who) || !this.бежатьЕсли(who)) {
         if (this.моб != null && this.моб.isAlive()) {
            Gaze.глазами(who, (Entity)this.моб);
            if (this.тиков == 12 && !this.сказал) {
               if (who.eyes().выходкаСейчас() == 15) {
                  who.eyes().продлить(15, 1.0F);
               } else {
                  who.eyes().выходка(15, 1.0F);
               }
            }

            if (this.тиков >= 30) {
               Mob от = пятиться(who);
               if (от != null) {
                  this.пятиться(who, от);
               } else {
                  this.кончить(who);
               }

            }
         } else {
            this.кончить(who);
         }
      }
   }

   private void оглянуться(BoryaEntity who, Mob м) {
      who.враги().оглянулся(м);
      this.наШаг(Шаг.ОГЛЯДЫВАЕТСЯ);
      this.моб = м;
      this.тиков = 0;
      this.доехал = -1;
      boolean близко = (double)м.distanceTo(who) <= (double)8.0F;
      who.eyes().смотреть(м.getEyePosition(), false);
      if (близко) {
         вздрогнуть(who, м);
         this.рывком(who);
      }

      McFriendFabric.LOGGER.info("Боря: услышал злого — {}, оборачиваюсь{}", м.getType().getDescription().getString(), близко ? " рывком" : "");
   }

   private void рывком(BoryaEntity who) {
      Mob м = this.моб;
      if (м != null && м.isAlive() && (double)м.distanceTo(who) <= (double)8.0F && !повёрнут(who, м)) {
         who.eyes().вздрогнуть(м.getEyePosition(), 2);
      }

   }

   private void оглядывается(BoryaEntity who) {
      this.рывком(who);
      if (!this.досмотрел(who) || !this.бежатьЕсли(who)) {
         Enemies враги = who.враги();
         Mob новый = враги.новый(who);
         if (новый != null) {
            this.заметить(who, новый);
         } else {
            if (this.тиков >= 30 || this.моб == null || !this.моб.isAlive()) {
               Mob от = пятиться(who);
               if (от != null) {
                  this.пятиться(who, от);
               } else {
                  this.кончить(who);
               }
            }

         }
      }
   }

   static Vec3 заметилНаБегу(BoryaEntity who, Object чья) {
      Enemies враги = who.враги();
      Mob новый = враги.новый(who);
      if (новый == null) {
         Mob услышан = враги.услышан(who);
         if (услышан == null) {
            return null;
         } else {
            враги.оглянулся(услышан);
            if ((double)услышан.distanceTo(who) <= (double)8.0F) {
               вздрогнуть(who, услышан);
            }

            McFriendFabric.LOGGER.info("Боря: услышал злого на бегу — {}", услышан.getType().getDescription().getString());
            return услышан.getEyePosition();
         }
      } else {
         boolean var10000;
         label51: {
            враги.заметил(новый);
            вздрогнуть(who, новый);
            if (!Постройки.заметил(who, новый, чья)) {
               label48: {
                  if (ПодЗемлёй.вТемноте(who, новый)) {
                     if (ПодЗемлёй.вТемнотеСказал(who, новый, чья)) {
                        break label48;
                     }
                  } else if (Remark.сказать(who, Lines.БОЙ_ЗАМЕТИЛ, чья, заметилМетки(who, новый))) {
                     break label48;
                  }

                  var10000 = false;
                  break label51;
               }
            }

            var10000 = true;
         }

         boolean сказал = var10000;
         if (сказал) {
            who.подЗемлёй().сказалПро(новый);
         }

         McFriendFabric.LOGGER.info("Боря: заметил злого на бегу — {} в {} бл{}", new Object[]{новый.getType().getDescription().getString(), String.format(Locale.ROOT, "%.1f", новый.distanceTo(who)), сказал ? ", сказал" : ""});
         return новый.getEyePosition();
      }
   }

   private static Mob пятиться(BoryaEntity who) {
      Enemies враги = who.враги();
      Mob м = рядомСТобой(who) ? null : враги.подходит(who, (double)20.0F);
      if (м == null) {
         м = враги.ближний(who, (double)10.0F);
         if (м != null && Threat.наКого(м) == who) {
            м = null;
         }
      }

      return м != null && !враги.сторонился(м) && !неПятится(who, м) && !ЗлойВШахте.заСтеной(who, м) ? м : null;
   }

   private static boolean неПятится(BoryaEntity who, Mob м) {
      return Threat.наКого(м) == null && !Enemies.невраждебенСейчас(м) && "уверенный".equals(Уверенность.тонДоДраки(who, м));
   }

   private void пятиться(BoryaEntity who, Mob м) {
      this.наШаг(Шаг.ПЯТИТСЯ);
      this.моб = м;
      this.тиков = 0;
      if (this.идёт(who)) {
         who.stop();
      }

      who.крадётся(true);
      who.eyes().смотреть(м);
   }

   private void пятится(BoryaEntity who) {
      if (!this.бежатьЕсли(who)) {
         Enemies враги = who.враги();
         Mob м = this.моб;
         boolean ты = рядомСТобой(who);
         boolean хватит = м == null || !м.isAlive() || (double)м.distanceTo(who) > (double)10.0F && (ты || !враги.подходит(м) || !((double)м.distanceTo(who) <= (double)22.0F));
         if (хватит || this.тиков > 200 || !Fear.шагНазад(who, (Entity)м)) {
            who.крадётся(false);
            if (!хватит) {
               if (Threat.наКого(м) == who) {
                  McFriendFabric.LOGGER.info("Боря: пятиться {} — бегу", this.тиков > 200 ? "долго" : "некуда");
                  враги.заметил(м);
                  this.бежать(who, м, (ResourceLocation)null);
                  return;
               }

               враги.сторонится(м);
            } else if (ты && м != null && м.isAlive()) {
               враги.сторонится(м);
            }

            this.кончить(who);
         }
      }
   }

   private boolean досмотрел(BoryaEntity who) {
      return this.досмотрел(who, 0);
   }

   private boolean досмотрел(BoryaEntity who, int наперёд) {
      int тиков = this.тиков + наперёд;
      Enemies враги = who.враги();
      Mob нацелился = враги.нацелился(who);
      Mob близкий = враги.ближний(who, (double)8.0F);
      boolean обернулсяКБлизкому = this.моб != null && this.моб.isAlive() && (double)this.моб.distanceTo(who) <= (double)8.0F && повёрнут(who, this.моб) && !Sights.видноЧасть(who, this.моб);
      if (тиков < 30 && враги.шипит(who, (double)8.0F) == null && (близкий == null || !повёрнут(who, близкий)) && !обернулсяКБлизкому && (нацелился == null || !сразу(who, нацелился))) {
         if (this.доехал < 0 && this.моб != null && враги.видит(this.моб) && повёрнут(who, this.моб)) {
            this.доехал = тиков;
         }

         return this.доехал >= 0 && тиков - this.доехал >= 6;
      } else {
         return true;
      }
   }

   static boolean можноВДраку(BoryaEntity who, Mob м) {
      if (сразу(who, м)) {
         return true;
      } else {
         Task var3 = who.tasks().current();
         if (!(var3 instanceof Foe)) {
            return who.враги().замечен(м);
         } else {
            Foe дело = (Foe)var3;
            return дело.шаг != Шаг.ГЛЯДИТ && дело.шаг != Шаг.ОГЛЯДЫВАЕТСЯ || дело.досмотрел(who, 1);
         }
      }
   }

   public static boolean ударНеСбивает(BoryaEntity who) {
      Task var2 = who.tasks().current();
      if (var2 instanceof Fight драка) {
         if (драка.доСмерти()) {
            return true;
         }
      }

      var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.загнан || дело.шаг == Шаг.К_ТЕБЕ || дело.идёт(who) && (дело.шаг == Шаг.ДОМОЙ || дело.шаг == Шаг.ПРОЧЬ || дело.шаг == Шаг.ОТ_КРИПЕРА)) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   static boolean загнан(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.загнан) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   private boolean бежит(BoryaEntity who) {
      return (this.шаг == Шаг.К_ТЕБЕ || this.шаг == Шаг.ДОМОЙ || this.шаг == Шаг.НОРА || this.шаг == Шаг.ПРОЧЬ || this.шаг == Шаг.ОТ_КРИПЕРА || this.шаг == Шаг.В_КОМНАТУ || this.шаг == Шаг.ОТ_ВЫЗЫВАТЕЛЯ) && who.удираетСейчас() && this.идёт(who);
   }

   private void оглядыватьсяНаБегу(BoryaEntity who) {
      boolean бежит = this.бежит(who);
      Mob за = who.враги().нацелился(who);
      long сейчас = who.level().getGameTime();
      if (бежит && за != null) {
         if (this.оглянулсяВ >= 0L) {
            if (сейчас - this.оглянулсяВ >= 10L) {
               this.оглянулсяВ = -1L;
               this.оглянутьсяВ = сейчас + 50L;
               who.eyes().отпустить();
            }

         } else {
            if (сейчас >= this.оглянутьсяВ) {
               this.оглянулсяВ = сейчас;
               who.eyes().глянуть(за.getEyePosition());
            }

         }
      } else {
         if (this.оглянулсяВ >= 0L) {
            who.eyes().отпустить();
         }

         this.оглянулсяВ = -1L;
         this.оглянутьсяВ = сейчас + 50L;
      }
   }

   private void наШаг(Шаг шаг) {
      this.шаг = шаг;
      this.откудаШаг = Откуда.где();
   }

   public String откуда() {
      return this.откудаШаг;
   }

   static boolean повёрнут(BoryaEntity who, Mob м) {
      Vec3 глаза = м.getEyePosition();
      float[] углы = Aim.pupil(who.getX(), who.getY() + 1.501, who.getZ(), глаза.x, глаза.y, глаза.z, who.getYHeadRot(), who.getXRot(), 1.0F);
      return Math.max(Math.abs(углы[0]), Math.abs(углы[1])) <= who.eyes().ходЗрачков();
   }

   private static void вздрогнуть(BoryaEntity who, Mob м) {
      who.eyes().выходка((double)м.distanceTo(who) < (double)8.0F ? 5 : 15, 1.0F);
   }

   private static boolean сразу(BoryaEntity who, Mob м) {
      return (double)м.distanceTo(who) <= (double)3.0F || who.hurtTime > 0;
   }

   private boolean бежатьЕсли(BoryaEntity who) {
      Enemies враги = who.враги();
      Mob крипер = враги.шипит(who, (double)8.0F);
      if (крипер != null) {
         who.крадётся(false);
         this.отКрипера(who, крипер);
         return true;
      } else {
         Mob вызыватель = вызыватель(who);
         if (вызыватель != null) {
            who.крадётся(false);
            враги.заметил(вызыватель);
            this.отВызывателя(who, вызыватель);
            return true;
         } else {
            Mob нацелился = бежатьОт(who);
            if (нацелился != null) {
               who.крадётся(false);
               враги.заметил(нацелился);
               this.бежать(who, нацелился, (ResourceLocation)null);
               return true;
            } else {
               Mob рядом = who.ранен() ? враги.ближний(who, (double)16.0F) : null;
               if (рядом != null) {
                  who.крадётся(false);
                  враги.заметил(рядом);
                  this.бежать(who, рядом, Lines.БОЙ_РАНЕН);
                  return true;
               } else {
                  return false;
               }
            }
         }
      }
   }

   private void бежать(BoryaEntity who, Mob м, ResourceLocation первая) {
      this.моб = м;
      this.спокойноС = -1L;
      ServerLevel мир = (ServerLevel)who.level();
      boolean домМожно = мир.getGameTime() >= this.домНеДоверяетДо;
      boolean говорить = true;
      if (ЗлойВШахте.заложить(who, мир, м)) {
         this.кончить(who);
      } else {
         if (первая == null && who.враги().стрелок(who) != null) {
            первая = Lines.БОЙ_СТРЕЛЯЕТ;
         }

         if (первая != null && Remark.сказать(who, первая, this, Enemies.про(м))) {
            говорить = false;
         }

         Set<BlockPos> места = домМожно ? домРядом(who, мир) : Set.of();
         if (места.contains(who.blockPosition())) {
            McFriendFabric.LOGGER.info(who.враги().вДоме(who, места) == null ? "Боря: злой нацелился — я дома, сижу дома" : "Боря: злой нацелился — я дома, и он в доме");
            this.дом = места;
            this.закрыватьДвери = true;
            this.вДоме(who);
         } else {
            if (битУТебя(who)) {
               McFriendFabric.LOGGER.info("Боря: у тебя бьют, а я ранен — бегу без тебя");
               this.кТебеНельзяДо = мир.getGameTime() + 600L;
            }

            Player ты = мир.getGameTime() >= this.кТебеНельзяДо && !who.вПутиДомой() ? игрок(who, (double)32.0F) : null;
            if (ты != null) {
               McFriendFabric.LOGGER.info("Боря: злой нацелился — бегу к тебе");
               this.наШаг(Шаг.К_ТЕБЕ);
               this.тиков = 0;
               this.куда = null;
               if (говорить && (м.getType() != EntityType.WARDEN || !Постройки.заметил(who, м, this))) {
                  Remark.сказать(who, Lines.БОЙ_К_ТЕБЕ, this, Enemies.про(м));
               }

               who.безЛопаты(true);
               who.удирает(true);
               who.eyes().отпустить();
               this.через = null;
               this.безОбхода = false;
               this.кТебе(who, ты, true);
            } else {
               BlockPos место = Burrow.серединаДома(места);
               BlockPos вСвойХод = ЗлойВШахте.кудаБежать(who, мир, м);
               if (вСвойХод != null && место != null && ЗлойВШахте.домойОтВхода(who, мир, м, вСвойХод)) {
                  говорить = false;
               } else if (вСвойХод != null) {
                  место = вСвойХод;
                  места = Set.of();
                  говорить = false;
               } else if (ЗлойВШахте.свои(who)) {
                  место = null;
                  места = Set.of();
               }

               if (место != null) {
                  McFriendFabric.LOGGER.info("Боря: злой нацелился — бегу домой, {}", место.toShortString());
                  this.наШаг(Шаг.ДОМОЙ);
                  this.тиков = 0;
                  this.комнатаВыбрана = false;
                  if (говорить) {
                     Remark.сказать(who, Lines.БОЙ_ДОМОЙ, this, Enemies.про(м));
                  }

                  who.безЛопаты(true);
                  who.удирает(true);
                  who.eyes().отпустить();
                  this.дом = места;
                  if (this.послать(who, место)) {
                     return;
                  }

                  McFriendFabric.LOGGER.info("Боря: домой не добежать — дальше");
                  this.домНеДоверяетДо = мир.getGameTime() + 1200L;
               }

               if (домРядом(who, мир).contains(who.blockPosition()) || !this.вКоробку(who, мир, м, говорить)) {
                  this.сказатьЗарылся = this.вНору(who, мир, говорить);
               }
            }
         }
      }
   }

   private static BlockPos обход(BoryaEntity who, Player ты, BlockPos цель) {
      List<Mob> рядом = new ArrayList();

      for(Mob м : who.враги().злые()) {
         if (м.isAlive() && who.враги().знает(м) && (double)м.distanceTo(ты) <= (double)16.0F) {
            рядом.add(м);
         }
      }

      Vec3 от = who.position();
      Vec3 до = Vec3.atBottomCenterOf(цель);
      double прямо = дальОтЗлых(от, до, рядом);
      if (!рядом.isEmpty() && !(прямо >= (double)2.0F)) {
         double сx = (double)0.0F;
         double сz = (double)0.0F;

         for(Mob м : рядом) {
            сx += м.getX();
            сz += м.getZ();
         }

         double dx = ты.getX() - сx / (double)рядом.size();
         double dz = ты.getZ() - сz / (double)рядом.size();
         double длина = Math.hypot(dx, dz);
         if (длина < 0.001) {
            return null;
         } else {
            dx /= длина;
            dz /= длина;
            Vec3 лево = new Vec3(ты.getX() - dz * (double)3.0F, ты.getY(), ты.getZ() + dx * (double)3.0F);
            Vec3 право = new Vec3(ты.getX() + dz * (double)3.0F, ты.getY(), ты.getZ() - dx * (double)3.0F);
            double л = Math.min(дальОтЗлых(от, лево, рядом), дальОтЗлых(лево, до, рядом));
            double п = Math.min(дальОтЗлых(от, право, рядом), дальОтЗлых(право, до, рядом));
            return Math.max(л, п) <= прямо ? null : BlockPos.containing(л >= п ? лево : право);
         }
      } else {
         return null;
      }
   }

   private static double дальОтЗлых(Vec3 а, Vec3 б, List<Mob> злые) {
      double мин = Double.MAX_VALUE;

      for(Mob м : злые) {
         double вx = б.x - а.x;
         double вz = б.z - а.z;
         double дл = вx * вx + вz * вz;
         double k = дл < 1.0E-6 ? (double)0.0F : Mth.clamp(((м.getX() - а.x) * вx + (м.getZ() - а.z) * вz) / дл, (double)0.0F, (double)1.0F);
         мин = Math.min(мин, Math.hypot(м.getX() - (а.x + вx * k), м.getZ() - (а.z + вz * k)));
      }

      return мин;
   }

   private static boolean сзади(BoryaEntity who, Entity от, BlockPos где) {
      double назадX = who.getX() - от.getX();
      double назадZ = who.getZ() - от.getZ();
      double кX = (double)где.getX() + (double)0.5F - who.getX();
      double кZ = (double)где.getZ() + (double)0.5F - who.getZ();
      double длины = Math.hypot(назадX, назадZ) * Math.hypot(кX, кZ);
      return длины > 0.001 && (назадX * кX + назадZ * кZ) / длины >= -0.1;
   }

   private static boolean злойСзади(BoryaEntity who, Entity от) {
      double кX = who.getX() - от.getX();
      double кZ = who.getZ() - от.getZ();

      for(Mob м : who.level().getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate((double)3.0F), (к) -> к != от && к.isAlive() && Enemies.злой(к))) {
         if ((м.getX() - who.getX()) * кX + (м.getZ() - who.getZ()) * кZ > (double)0.0F) {
            return true;
         }
      }

      return false;
   }

   private static BlockPos заСпиной(BoryaEntity who, Player ты, Mob м) {
      Vec3 от = м != null && м.isAlive() ? м.position() : who.position();
      double dx = ты.getX() - от.x;
      double dz = ты.getZ() - от.z;
      double длина = Math.hypot(dx, dz);
      if (длина < 0.01) {
         dx = ты.getX() - who.getX();
         dz = ты.getZ() - who.getZ();
         длина = Math.hypot(dx, dz);
      }

      if (длина < 0.01) {
         return null;
      } else {
         int x = Mth.floor(ты.getX() + dx / длина * (double)2.0F);
         int z = Mth.floor(ты.getZ() + dz / длина * (double)2.0F);
         return Spots.ground(who.level(), x, z, ты.getBlockY(), 1, 1, (double)who.getBbHeight());
      }
   }

   private void кТебе(BoryaEntity who, Player ты, boolean сразу) {
      BlockPos цель = this.тыУбегаешь(who) ? рядомСТобой(who, ты, (double)2.0F) : заСпиной(who, ты, this.страшный(who, ты));
      if (цель == null) {
         цель = ты.blockPosition();
      }

      if (this.через != null && who.position().distanceTo(Vec3.atBottomCenterOf(this.через)) <= 1.6) {
         this.через = null;
         сразу = true;
      }

      if (this.через == null && !this.безОбхода && (сразу || this.можноСлать(who))) {
         BlockPos через = обход(who, ты, цель);
         if (через != null && this.послать(who, через)) {
            this.через = через;
            return;
         }
      }

      if (this.через == null) {
         boolean встал = !this.идёт(who) && who.position().distanceTo(Vec3.atBottomCenterOf(цель)) > 1.6;
         if (сразу || this.можноСлать(who)) {
            if (сразу || this.куда == null || цель.distSqr(this.куда) > (double)2.25F || встал) {
               if (встал && !сразу) {
                  ++this.неДошёл;
               }

               this.послать(who, цель);
            }

         }
      }
   }

   private Mob страшный(BoryaEntity who, Player ты) {
      Enemies враги = who.враги();
      Mob м = враги.стрелок(who);
      if (м == null) {
         м = враги.нацелился(who);
      }

      if (м == null && ты != null) {
         м = враги.наТебя(ты);
      }

      if (м == null) {
         м = враги.ближний(who, (double)16.0F);
      }

      return м != null ? м : (this.моб != null && this.моб.isAlive() ? this.моб : null);
   }

   private static int спокойно(BoryaEntity who) {
      return who.враги().убилиПоследнего() ? 20 : 40;
   }

   private static boolean опасно(BoryaEntity who, Player ты) {
      Enemies враги = who.враги();
      return враги.злыеУ(ты) || who.ранен() && враги.ближний(who, (double)16.0F) != null;
   }

   private static boolean битУТебя(BoryaEntity who) {
      Player ты = игрок(who, (double)32.0F);
      return ты != null && who.ранен() && who.getLastHurtByMob() instanceof Mob && who.tickCount - who.getLastHurtByMobTimestamp() <= 40 && (double)ты.distanceTo(who) <= (double)4.0F;
   }

   private boolean стрелаНаБегу(BoryaEntity who) {
      DamageSource чем = who.getLastDamageSource();
      if (чем != null && who.hurtTime > 0 && чем.is(DamageTypeTags.IS_PROJECTILE)) {
         Level var4 = who.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var4;
            Player ты = игрок(who, (double)64.0F);
            if (ты != null && (double)ты.distanceTo(who) <= (double)8.0F) {
               return false;
            }

            Entity var7 = чем.getEntity();
            Mob var10000;
            if (var7 instanceof Mob) {
               Mob стрелок = (Mob)var7;
               var10000 = стрелок;
            } else {
               var10000 = this.страшный(who, (Player)null);
            }

            Mob от = var10000;
            String доТебя = ты == null ? "—" : String.format(Locale.ROOT, "%.1f", ты.distanceTo(who));
            if (!this.вКоробку(who, мир, от, true) && !this.зарыться(who, мир, true)) {
               return false;
            }

            McFriendFabric.LOGGER.info("Боря: стрела на бегу к тебе, до тебя {} бл — дальше не бегу, прячусь на месте", доТебя);
            this.кТебеНельзяДо = мир.getGameTime() + 600L;
            return true;
         }
      }

      return false;
   }

   private void уТебя(BoryaEntity who) {
      if (this.шаг != Шаг.К_ТЕБЕ || !this.стрелаНаБегу(who)) {
         if (битУТебя(who) && who.level().getGameTime() >= this.кТебеНельзяДо) {
            Mob от = this.страшный(who, (Player)null);
            if (от != null) {
               this.бежать(who, от, (ResourceLocation)null);
               return;
            }
         }

         Player ты = игрок(who, (double)64.0F);
         if (ты == null) {
            Mob м = this.страшный(who, (Player)null);
            if (м == null) {
               this.спасся(who);
            } else {
               this.бежать(who, м, (ResourceLocation)null);
            }
         } else {
            long сейчас = who.level().getGameTime();
            if (опасно(who, ты)) {
               this.спокойноС = -1L;
            } else if (this.спокойноС < 0L) {
               this.спокойноС = сейчас;
            }

            if (this.спокойноС >= 0L && сейчас - this.спокойноС >= (long)спокойно(who)) {
               this.спасся(who);
            } else {
               Mob страшный = this.страшный(who, ты);
               this.замеритьТебя(who, ты, страшный);
               if (this.тыУбегаешь(who) && (double)ты.distanceTo(who) > (double)24.0F) {
                  McFriendFabric.LOGGER.info("Боря: ты убежал — не догнать, бегу без тебя");
                  this.кТебеНельзяДо = сейчас + 600L;
                  Mob м = this.страшный(who, (Player)null);
                  if (м != null) {
                     this.бежать(who, м, (ResourceLocation)null);
                  } else {
                     this.спасся(who);
                  }

               } else {
                  if (this.шаг != Шаг.ЗА_СПИНОЙ && this.тиков % 10 == 0) {
                     this.кТебе(who, ты, false);
                  }

                  double доМеста = this.куда == null ? (double)0.0F : who.position().distanceTo(Vec3.atBottomCenterOf(this.куда));
                  if (this.через == null || this.неДошёл < 3 && (this.идёт(who) || !(доМеста > 1.6) || this.тиков <= 20)) {
                     if (this.шаг == Шаг.К_ТЕБЕ && !this.идёт(who) && доМеста > 1.6 && this.тиков > 20 && !добежал(who, ты) && (who.hurtTime > 0 || who.враги().нацелился(who) != null && (double)who.враги().нацелился(who).distanceTo(who) < (double)8.0F)) {
                        this.неДошёл = 3;
                     }

                     if (this.неДошёл >= 3) {
                        if (добежал(who, ты)) {
                           McFriendFabric.LOGGER.info("Боря: на место не встать, но я рядом с тобой, в {} бл — за спину", String.format(Locale.ROOT, "%.1f", ты.distanceTo(who)));
                           this.неДошёл = 0;
                           this.через = null;
                           this.куда = who.blockPosition();
                           this.наШаг(Шаг.ЗА_СПИНОЙ);
                           this.тиков = 0;
                           this.заКем = ты;
                           if (this.идёт(who)) {
                              who.stop();
                           }

                           who.удирает(false);
                           this.отдатьМобов(who, ты);
                        } else {
                           McFriendFabric.LOGGER.info("Боря: к тебе не пройти — бегу без тебя");
                           this.кТебеНельзяДо = сейчас + 600L;
                           this.неДошёл = 0;
                           Mob м = this.страшный(who, (Player)null);
                           if (м != null) {
                              this.бежать(who, м, (ResourceLocation)null);
                           } else {
                              this.спасся(who);
                           }

                        }
                     } else {
                        if (доМеста <= 1.6) {
                           this.неДошёл = 0;
                        }

                        if (this.шаг == Шаг.К_ТЕБЕ && this.через == null && !this.тыУбегаешь(who) && (доМеста <= 1.6 || !this.идёт(who) && this.тиков > 20 && добежал(who, ты))) {
                           this.наШаг(Шаг.ЗА_СПИНОЙ);
                           this.тиков = 0;
                           this.заКем = ты;
                           if (this.идёт(who)) {
                              who.stop();
                           }

                           who.удирает(false);
                           this.отдатьМобов(who, ты);
                        }

                        if (this.шаг == Шаг.ЗА_СПИНОЙ) {
                           this.заКем = ты;
                           if (this.тиков % 10 == 0) {
                              this.отдатьМобов(who, ты);
                           }

                           BlockPos место = страшный != null ? заСпиной(who, ты, страшный) : null;
                           double доНего = место == null ? доМеста : who.position().distanceTo(Vec3.atBottomCenterOf(место));
                           boolean уехало = доНего > (double)3.0F;
                           boolean местоСзади = место != null && доНего > (this.пятитсяЗаТобой ? (double)0.5F : (double)1.0F) && сзади(who, страшный, место);
                           boolean надоНазад = страшный != null && ((double)ты.distanceTo(who) < (this.пятитсяЗаТобой ? 1.3 : (double)1.0F) || местоСзади);
                           if (надоНазад && !уехало && место != null && !this.тыУбегаешь(who) && !злойСзади(who, страшный) && Fear.лицомК(who, страшный, место)) {
                              this.пятитсяЗаТобой = true;
                              this.куда = who.blockPosition();
                              who.присесть(false);
                           } else {
                              this.пятитсяЗаТобой = false;
                              if ((!уехало && !надоНазад || !this.можноСлать(who)) && !this.тыУбегаешь(who)) {
                                 this.глядетьНа(who, страшный);
                                 who.присесть(!this.идёт(who) && доМеста <= 1.6);
                                 if (страшный != null && this.тиков >= 100) {
                                    Set<String> метки = new HashSet(Enemies.про(страшный));
                                    if (who.враги().нацелился(who) != null) {
                                       метки.add("на меня");
                                    }

                                    Remark.сказать(who, Lines.БОЙ_ЗА_СПИНОЙ, this, метки);
                                 }

                              } else {
                                 this.наШаг(Шаг.К_ТЕБЕ);
                                 this.тиков = 0;
                                 who.присесть(false);
                                 who.удирает(true);
                                 this.глядетьНа(who, (Mob)null);
                                 this.кТебе(who, ты, true);
                              }
                           }
                        }
                     }
                  } else {
                     McFriendFabric.LOGGER.info("Боря: обход не вышел, {} — прямо к тебе", this.через.toShortString());
                     this.через = null;
                     this.безОбхода = true;
                     this.неДошёл = 0;
                     this.кТебе(who, ты, true);
                  }
               }
            }
         }
      }
   }

   private void замеритьТебя(BoryaEntity who, Player ты, Mob злой) {
      long сейчас = who.level().getGameTime();
      if (this.тыБыл == null || сейчас - this.тыБылВ >= 10L) {
         boolean прочь = false;
         if (this.тыБыл != null && злой != null && сейчас - this.тыБылВ <= 15L) {
            double шx = ты.getX() - this.тыБыл.x;
            double шz = ты.getZ() - this.тыБыл.z;
            double шаг = Math.hypot(шx, шz);
            double отx = ты.getX() - злой.getX();
            double отz = ты.getZ() - злой.getZ();
            double от = Math.hypot(отx, отz);
            прочь = шаг >= 2.4 && от > 0.01 && (шx * отx + шz * отz) / (шаг * от) >= 0.7;
         }

         if (!прочь) {
            this.тыБежишьС = -1L;
         } else if (this.тыБежишьС < 0L) {
            this.тыБежишьС = this.тыБылВ;
         }

         this.тыБыл = ты.position();
         this.тыБылВ = сейчас;
      }
   }

   private static boolean добежал(BoryaEntity who, Player ты) {
      return (double)ты.distanceTo(who) <= (double)6.0F && who.hasLineOfSight(ты);
   }

   private boolean тыУбегаешь(BoryaEntity who) {
      return this.тыБежишьС >= 0L && who.level().getGameTime() - this.тыБежишьС >= 20L;
   }

   private void отдатьМобов(BoryaEntity who, Player ты) {
      if (ты.canBeSeenAsEnemy()) {
         int сколько = 0;

         for(Mob м : who.враги().злые()) {
            if (м.isAlive() && м.getTarget() == who) {
               м.setTarget(ты);
               ++сколько;
            }
         }

         if (сколько > 0) {
            McFriendFabric.LOGGER.info("Боря: добежал за спину — мобы на тебя ({})", сколько);
         }

      }
   }

   private void глядетьНа(BoryaEntity who, Mob м) {
      if (м != null && who.враги().видит(м)) {
         Gaze.глазами(who, (Entity)м);
         this.глядит = м;
      } else if (this.глядит != null) {
         Gaze.отпустить(who, this.глядит);
         this.глядит = null;
      }

   }

   private void бежитДомой(BoryaEntity who) {
      ServerLevel мир = (ServerLevel)who.level();
      if (ЗлойВШахте.наБегу(who, мир, this.моб)) {
         this.кончить(who);
      } else {
         if (!this.комнатаВыбрана && this.дом.contains(who.blockPosition()) && !who.закроетЗаСобой()) {
            this.комнатаВыбрана = true;
            Set<BlockPos> комната = this.комнатаГде(who.blockPosition());
            if (this.куда != null && !комната.contains(this.куда)) {
               BlockPos сюда = Burrow.серединаДома(комната);
               McFriendFabric.LOGGER.info("Боря: вошёл, дверь за собой закрыл — вглубь не иду, встану в {}", сюда.toShortString());
               this.послать(who, сюда);
            }
         }

         if (!this.дом.contains(who.blockPosition()) || this.идёт(who) && this.куда != null && (!(who.position().distanceTo(Vec3.atBottomCenterOf(this.куда)) <= (double)1.0F) || who.закроетЗаСобой())) {
            if (!this.самДомой || this.идёт(who) && this.тиков <= 600) {
               if (!this.идёт(who) || this.тиков > 600) {
                  McFriendFabric.LOGGER.info("Боря: до дома не добежал — дальше");
                  ЗлойВШахте.неДобежал(who, this.куда);
                  this.домНеДоверяетДо = мир.getGameTime() + 1200L;
                  this.бежать(who, this.страшный(who, игрок(who, (double)32.0F)), (ResourceLocation)null);
               }

            } else {
               McFriendFabric.LOGGER.info("Боря: сам до дома не дошёл — дальше как было");
               this.кончить(who);
            }
         } else if (this.самДомой) {
            McFriendFabric.LOGGER.info("Боря: сам добежал домой");
            this.кончить(who);
         } else {
            this.закрыватьДвери = true;
            this.вДоме(who);
         }
      }
   }

   private Set<BlockPos> комнатаГде(BlockPos я) {
      Set<BlockPos> комната = new HashSet();
      ArrayDeque<BlockPos> очередь = new ArrayDeque();
      комната.add(я);
      очередь.add(я);

      while(!очередь.isEmpty()) {
         BlockPos к = (BlockPos)очередь.poll();

         for(Direction ход : Direction.Plane.HORIZONTAL) {
            for(int dy = -1; dy <= 1; ++dy) {
               BlockPos рядом = к.relative(ход).above(dy);
               if (this.дом.contains(рядом) && комната.add(рядом)) {
                  очередь.add(рядом);
               }
            }
         }
      }

      return комната;
   }

   private void вДоме(BoryaEntity who) {
      this.наШаг(Шаг.ДОМА);
      this.тиков = 0;
      if (this.идёт(who)) {
         who.stop();
      }

      who.удирает(false);
      who.безЛопаты(false);
      this.стонБыл = who.враги().стонВ();
      this.проёмы = null;
      this.домаКуда = null;
   }

   private void дома(BoryaEntity who) {
      if (!this.опасноДома(who) && !this.закрытьЕсли(who)) {
         Enemies враги = who.враги();
         Mob ломится = враги.неспокойный(who, (double)32.0F);
         this.глядетьНа(who, ломится);
         if (ломится == null) {
            this.оглядыватьсяДома(who);
         }

         if (враги.тихо() >= 200L) {
            this.спасся(who);
         }

      }
   }

   private void оглядыватьсяДома(BoryaEntity who) {
      ServerLevel мир = (ServerLevel)who.level();
      long сейчас = мир.getGameTime();
      Enemies враги = who.враги();
      Vec3 стон = враги.стонПосле(this.стонБыл);
      if (стон != null) {
         this.стонБыл = враги.стонВ();
         Vec3 куда = this.проёмК(who, мир, стон);
         if (куда != null) {
            who.eyes().оглянуться(куда, 25);
            this.домаКуда = куда;
            this.домаДо = сейчас + 25L + 50L;
            if (who.eyes().выходкаСейчас() == 15) {
               who.eyes().продлить(15, 1.0F);
            } else if (!who.eyes().выходкаИдёт()) {
               who.eyes().выходка(15, 1.0F);
            }

            McFriendFabric.LOGGER.info("Боря: дома — стонут за стеной, гляжу на {} {}", мир.getBlockState(BlockPos.containing(куда)).getBlock() instanceof DoorBlock ? "дверь" : "окно", BlockPos.containing(куда).toShortString());
         }
      }

      if (this.домаКуда == null || сейчас >= this.домаДо) {
         this.домаКуда = this.кудаДома(who, мир);
         this.домаДо = сейчас + 50L + (long)who.getRandom().nextInt(50);
      }

      if (this.домаКуда != null) {
         Gaze.глазами(who, this.домаКуда);
      }

   }

   private List<BlockPos> проёмы(BoryaEntity who, ServerLevel мир) {
      if (this.проёмы != null) {
         return this.проёмы;
      } else {
         Set<BlockPos> нашли = new LinkedHashSet();
         BlockPos я = who.blockPosition();

         for(BlockPos клетка : this.дом) {
            if (!(клетка.distSqr(я) > (double)144.0F)) {
               for(Direction вбок : Direction.Plane.HORIZONTAL) {
                  for(int вверх = 0; вверх <= 2; ++вверх) {
                     BlockPos где = клетка.relative(вбок).above(вверх);
                     if (!this.дом.contains(где)) {
                        BlockState блок = мир.getBlockState(где);
                        if (блок.getBlock() instanceof DoorBlock) {
                           нашли.add(блок.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? где.immutable() : где.above());
                        } else if (блок.getBlock() instanceof TransparentBlock || блок.getBlock() instanceof IronBarsBlock) {
                           нашли.add(где.immutable());
                        }
                     }
                  }
               }
            }
         }

         this.проёмы = new ArrayList(нашли);
         return this.проёмы;
      }
   }

   private Vec3 проёмК(BoryaEntity who, ServerLevel мир, Vec3 стон) {
      Vec3 глаза = who.getEyePosition();
      double кx = стон.x - глаза.x;
      double кz = стон.z - глаза.z;
      double к = Math.hypot(кx, кz);
      Vec3 лучше = null;
      double ближе = Math.cos(Math.toRadians((double)70.0F));
      if (к > 0.01) {
         for(BlockPos где : this.проёмы(who, мир)) {
            Vec3 с = Vec3.atCenterOf(где);
            double дx = с.x - глаза.x;
            double дz = с.z - глаза.z;
            double д = Math.hypot(дx, дz);
            if (!(д < (double)0.5F) && !(д > (double)12.0F)) {
               double угол = (кx * дx + кz * дz) / (к * д);
               if (угол > ближе && Sights.видноВКлетке(who, где)) {
                  ближе = угол;
                  лучше = с;
               }
            }
         }
      }

      return лучше != null ? лучше : this.своюДверь(who, мир);
   }

   private Vec3 своюДверь(BoryaEntity who, ServerLevel мир) {
      Vec3 лучше = null;
      double ближе = Double.MAX_VALUE;

      for(BlockPos где : this.проёмы(who, мир)) {
         if (мир.getBlockState(где).getBlock() instanceof DoorBlock) {
            double д = who.getEyePosition().distanceToSqr(Vec3.atCenterOf(где));
            if (д < ближе && Sights.видноВКлетке(who, где)) {
               ближе = д;
               лучше = Vec3.atCenterOf(где);
            }
         }
      }

      return лучше;
   }

   private Vec3 кудаДома(BoryaEntity who, ServerLevel мир) {
      RandomSource жребий = who.getRandom();
      if (жребий.nextInt(5) < 2) {
         Vec3 дверь = this.своюДверь(who, мир);
         if (дверь != null && (this.домаКуда == null || дверь.distanceToSqr(this.домаКуда) > (double)0.25F)) {
            return дверь;
         }
      }

      List<Vec3> можно = new ArrayList();

      for(BlockPos где : this.проёмы(who, мир)) {
         if (Sights.видноВКлетке(who, где)) {
            можно.add(Vec3.atCenterOf(где));
         }
      }

      for(Sights.Приметное п : Sights.приметное(мир, who, 6, 2, жребий)) {
         if ((п.вид() == Sights.Примета.ВЕЩЬ || п.вид() == Sights.Примета.СВЕТ) && this.уКомнаты(п.где()) && Sights.видноВКлетке(who, п.где())) {
            можно.add(Vec3.atCenterOf(п.где()));
         }
      }

      if (this.домаКуда != null) {
         Vec3 было = this.домаКуда;
         можно.removeIf((в) -> в.distanceToSqr(было) < (double)0.25F);
      }

      return можно.isEmpty() ? null : (Vec3)можно.get(жребий.nextInt(можно.size()));
   }

   private boolean уКомнаты(BlockPos где) {
      if (this.дом.contains(где)) {
         return true;
      } else {
         for(Direction к : Direction.values()) {
            if (this.дом.contains(где.relative(к))) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean опасноДома(BoryaEntity who) {
      Enemies враги = who.враги();
      Mob вДоме = враги.вДоме(who, this.дом);
      Mob нацелился = враги.нацелился(who);
      boolean настиг = нацелился != null && (double)нацелился.distanceTo(who) < (double)2.0F && нацелился.hasLineOfSight(who);
      if (вДоме == null && !настиг && this.всёЕщёДома(who)) {
         this.комнаты = null;
         return false;
      } else {
         Mob ворвался = вДоме != null ? вДоме : (настиг ? нацелился : null);
         if (ворвался != null && this.всёЕщёДома(who)) {
            Level var8 = who.level();
            if (var8 instanceof ServerLevel) {
               ServerLevel мир = (ServerLevel)var8;
               if (this.комнаты == null) {
                  this.комнаты = this.комнатыРядом(who, мир, ворвался);
                  this.комнатаПоиск = new Поиск(who, Set.of());
                  this.комнатаПоиск.учесть(ворвался);
               }

               BlockPos[] где = this.комната(мир);
               if (где == ИЩЕТ) {
                  return true;
               }

               this.комнаты = null;
               if (где != null) {
                  this.вКомнату(who, где, ворвался);
                  return true;
               }
            }
         }

         this.комнаты = null;
         this.изДома(who, вДоме, нацелился, настиг);
         return true;
      }
   }

   private boolean всёЕщёДома(BoryaEntity who) {
      BlockPos где = who.blockPosition();
      if (this.дом.contains(где)) {
         return true;
      } else {
         BlockState s = who.level().getBlockState(где);
         if (!(s.getBlock() instanceof DoorBlock)) {
            return false;
         } else {
            Direction вдоль = (Direction)s.getValue(DoorBlock.FACING);
            return this.дом.contains(где.relative(вдоль)) || this.дом.contains(где.relative(вдоль.getOpposite()));
         }
      }
   }

   private void изДома(BoryaEntity who, Mob вДоме, Mob нацелился, boolean настиг) {
      McFriendFabric.LOGGER.info("Боря: дома опасно ({}) — бегу дальше", вДоме != null ? "злой в доме" : (настиг ? "настиг" : "я не дома"));
      this.отДвери(who);
      this.домНеДоверяетДо = who.level().getGameTime() + 1200L;
      this.бежать(who, вДоме != null ? вДоме : (нацелился != null ? нацелился : this.моб), вДоме != null ? Lines.БОЙ_В_ДОМЕ : null);
   }

   private ArrayDeque<BlockPos[]> комнатыРядом(BoryaEntity who, ServerLevel мир, Mob вДоме) {
      Поиск поиск = new Поиск(who, Set.of());
      поиск.учесть(вДоме);
      List<Mob> злые = поиск.злые;
      List<BlockPos[]> все = new ArrayList();

      for(BlockPos у : this.дом) {
         if (!(у.distSqr(who.blockPosition()) > (double)256.0F)) {
            for(Direction к : Direction.Plane.HORIZONTAL) {
               BlockPos дверь = у.relative(к);
               BlockState s = мир.getBlockState(дверь);
               if (Terrain.openableDoor(s) && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && ((Direction)s.getValue(DoorBlock.FACING)).getAxis() == к.getAxis() && !this.неВышло.contains(дверь) && неМимо(who, у, злые)) {
                  все.add(new BlockPos[]{дверь.immutable(), у});
               }
            }
         }
      }

      все.sort(Comparator.comparingDouble((кx) -> who.distanceToSqr(Vec3.atBottomCenterOf(кx[1]))));
      return new ArrayDeque(все.subList(0, Math.min(6, все.size())));
   }

   private BlockPos[] комната(ServerLevel мир) {
      BlockPos[] к = (BlockPos[])this.комнаты.poll();
      if (к == null) {
         return null;
      } else {
         Поиск п = this.комнатаПоиск;
         Breach.Итог итог = Breach.найти(мир, к[1], this.дом, п.где, п.падение, Set.of(к[0]));
         if (итог.вид() == Breach.Вид.ЗАКРЫТО) {
            return к;
         } else {
            return this.комнаты.isEmpty() ? null : ИЩЕТ;
         }
      }
   }

   private boolean послеУдараДома(BoryaEntity who) {
      Set<BlockPos> места = this.ударенДома;
      BlockPos[] где = this.кКомнате;
      this.ударенДома = null;
      this.кКомнате = null;
      if (who.level().getGameTime() - this.ударенДомаВ > 40L) {
         return false;
      } else {
         Mob злой = who.враги().нацелился(who);
         if (злой == null) {
            LivingEntity var6 = who.getLastHurtByMob();
            if (var6 instanceof Mob) {
               Mob м = (Mob)var6;
               if (м.isAlive()) {
                  злой = м;
               }
            }
         }

         this.дом = места;
         if (this.всёЕщёДома(who) && злой != null) {
            Mob вДоме = who.враги().вДоме(who, места);
            boolean настиг = (double)злой.distanceTo(who) < (double)2.0F && злой.hasLineOfSight(who);
            if (где != null || вДоме != null || настиг) {
               this.моб = злой;
               this.закрыватьДвери = true;
               who.враги().заметил(злой);
               if (где == null) {
                  this.вДоме(who);
                  return true;
               }

               this.вКомнату(who, где, злой);
               if (this.шаг == Шаг.В_КОМНАТУ) {
                  this.тиков = this.кКомнатеТиков;
               }

               return true;
            }
         }

         this.дом = Set.of();
         this.домНеДоверяетДо = who.level().getGameTime() + 1200L;
         return false;
      }
   }

   boolean укрылся() {
      boolean var10000;
      switch (this.шаг.ordinal()) {
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 15:
         case 16:
         case 20:
            var10000 = true;
            break;
         case 17:
         case 18:
         case 19:
         default:
            var10000 = false;
      }

      return var10000;
   }

   private boolean ещёБежитВКомнату(BoryaEntity who) {
      BlockState s = who.level().getBlockState(this.дверь);
      return s.getBlock() instanceof DoorBlock && ((Boolean)s.getValue(DoorBlock.OPEN) || who.position().distanceTo(Vec3.atBottomCenterOf(this.уДвери)) > 1.6);
   }

   private static boolean неМимо(BoryaEntity who, BlockPos куда, List<Mob> злые) {
      Vec3 а = who.position();
      Vec3 б = Vec3.atBottomCenterOf(куда);

      for(Mob м : злые) {
         if (м.position().distanceTo(а) < (double)2.0F) {
            if (б.subtract(а).normalize().dot(м.position().subtract(а).normalize()) > (double)0.5F) {
               return false;
            }
         } else if (доОтрезка(м.position(), а, б) < (double)2.0F) {
            return false;
         }
      }

      return true;
   }

   private static double доОтрезка(Vec3 т, Vec3 а, Vec3 б) {
      double dx = б.x - а.x;
      double dz = б.z - а.z;
      double длина = dx * dx + dz * dz;
      double доля = длина < 1.0E-6 ? (double)0.0F : Mth.clamp(((т.x - а.x) * dx + (т.z - а.z) * dz) / длина, (double)0.0F, (double)1.0F);
      return Math.hypot(т.x - (а.x + dx * доля), т.z - (а.z + dz * доля));
   }

   private void вКомнату(BoryaEntity who, BlockPos[] где, Mob вДоме) {
      McFriendFabric.LOGGER.info("Боря: злой в доме — прячусь в другой комнате, за дверью {}", где[0].toShortString());
      who.неЗакрывать(this.дверь);
      this.дверь = где[0];
      this.уДвери = где[1];
      this.закрывает = false;
      this.наШаг(Шаг.В_КОМНАТУ);
      this.тиков = 0;
      who.безЛопаты(true);
      who.удирает(true);
      who.eyes().отпустить();
      Remark.сказать(who, Lines.БОЙ_В_ДОМЕ, this, Enemies.про(вДоме));
      if (who.position().distanceTo(Vec3.atBottomCenterOf(где[1])) <= (double)1.0F) {
         if (this.идёт(who)) {
            who.stop();
         }

         this.trip = -1;
      } else if (!this.послать(who, где[1])) {
         this.изДома(who, вДоме, (Mob)null, false);
      }

   }

   private void вКомнате(BoryaEntity who) {
      BlockState s = who.level().getBlockState(this.дверь);
      Mob нацелился = who.враги().нацелился(who);
      boolean настиг = нацелился != null && (double)нацелился.distanceTo(who) < (double)2.0F && нацелился.hasLineOfSight(who);
      boolean наМесте = who.position().distanceTo(Vec3.atBottomCenterOf(this.уДвери)) <= 1.6;
      boolean закрывают = who.закрываетДверь();
      if (s.getBlock() instanceof DoorBlock && this.тиков <= 200) {
         label82: {
            if (настиг) {
               if (наМесте) {
                  if (!(Boolean)s.getValue(DoorBlock.OPEN)) {
                     break label82;
                  }
               } else if (!неМимо(who, this.уДвери, List.of(нацелился))) {
                  break label82;
               }
            }

            if ((!this.закрывает || закрывают || !(Boolean)s.getValue(DoorBlock.OPEN)) && (this.идёт(who) || наМесте || закрывают)) {
               if (закрывают) {
                  return;
               }

               if (!(Boolean)s.getValue(DoorBlock.OPEN)) {
                  if (наМесте) {
                     McFriendFabric.LOGGER.info("Боря: спрятался за дверью {}", this.дверь.toShortString());
                     this.неВышло.add(this.дверь);
                     this.отДвери(who);
                     this.вДоме(who);
                  }

                  return;
               }

               if (наМесте && !this.закрывает) {
                  if (this.идёт(who)) {
                     who.stop();
                  }

                  who.закрытьДверь(this.дверь, this.уДвери);
                  this.закрывает = true;
                  return;
               }

               return;
            }
         }
      }

      this.изДома(who, who.враги().вДоме(who, this.дом), нацелился, настиг);
   }

   private boolean закрытьЕсли(BoryaEntity who) {
      if (this.закрыватьДвери && !who.закрываетДверь()) {
         Level var3 = who.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel мир = (ServerLevel)var3;
            if (this.поиск == null) {
               if (мир.getGameTime() < this.заливкаВ) {
                  return false;
               }

               this.поиск = new Поиск(who, this.неВышло);
            }

            BlockPos[] найдена = this.искать(who, мир);
            if (найдена == null) {
               return false;
            }

            this.дверь = найдена[0];
            this.уДвери = найдена[1];
            this.закрывает = false;
            this.наШаг(Шаг.ДВЕРЬ);
            this.тиков = 0;
            if (доДвери(who, найдена[0]) <= 1.6) {
               if (this.идёт(who)) {
                  who.stop();
               }

               this.trip = -1;
            } else if (!this.послать(who, найдена[1])) {
               McFriendFabric.LOGGER.info("Боря: к двери не пройти — сижу дома как есть");
               this.неВышло.add(найдена[0]);
               this.отДвери(who);
               this.вДоме(who);
            }

            return true;
         }
      }

      return false;
   }

   private BlockPos[] искать(BoryaEntity who, ServerLevel мир) {
      Поиск п = this.поиск;
      long с = System.nanoTime();
      Breach.Итог итог = Breach.найти(мир, who.blockPosition(), this.дом, п.где, п.падение, п.мимо);
      п.нс += System.nanoTime() - с;
      п.клеток += итог.клеток();
      ++п.заливок;
      if (итог.вид() == Breach.Вид.ДВЕРЬ) {
         п.двери.add(итог);
         п.мимо.add(итог.дверь());
         if (п.двери.size() < 4) {
            return null;
         }
      } else if (итог.вид() == Breach.Вид.ДЫРЯВЫЙ && п.двери.isEmpty() && !this.дырявый && this.дом.contains(who.blockPosition())) {
         this.дырявый = true;
         McFriendFabric.LOGGER.info("Боря: дом дырявый — с улицы дойдут мимо дверей, двери не трогаю (заливка {} клеток)", п.клеток);
      }

      this.поиск = null;
      this.заливкаВ = мир.getGameTime() + 10L;
      return this.выбрать(who, мир, п);
   }

   private BlockPos[] выбрать(BoryaEntity who, ServerLevel мир, Поиск п) {
      Breach.Итог лучше = null;
      double ближе = Double.MAX_VALUE;

      for(Breach.Итог д : п.двери) {
         Vec3 середина = Vec3.atCenterOf(д.дверь());
         double мне = who.position().distanceTo(середина);
         if (!п.злые.stream().anyMatch((м) -> м.position().distanceTo(середина) < мне)) {
            if (тыУ(мир, д.дверь())) {
               if (!д.дверь().equals(this.ждётУ)) {
                  this.ждётУ = д.дверь();
                  McFriendFabric.LOGGER.info("Боря: ты у двери {} — жду, пока отойдёшь", д.дверь().toShortString());
               }
            } else {
               double даль = who.distanceToSqr(Vec3.atBottomCenterOf(д.изнутри()));
               if (даль < ближе) {
                  ближе = даль;
                  лучше = д;
               }
            }
         }
      }

      if (лучше == null) {
         return null;
      } else {
         this.ждётУ = null;
         McFriendFabric.LOGGER.info("Боря: с улицы дойдут через дверь {} — иду закрыть (дверей {}, заливок {} по тику, {} клеток, {} мс)", new Object[]{лучше.дверь().toShortString(), п.двери.size(), п.заливок, п.клеток, String.format(Locale.ROOT, "%.2f", (double)п.нс / (double)1000000.0F)});
         return new BlockPos[]{лучше.дверь(), лучше.изнутри()};
      }
   }

   private static boolean тыУ(ServerLevel мир, BlockPos дверь) {
      Vec3 середина = Vec3.atBottomCenterOf(дверь);

      for(Player ты : мир.players()) {
         if (EntitySelector.NO_SPECTATORS.test(ты) && ты.isAlive() && Math.abs(ты.getY() - середина.y) < (double)2.0F && ты.position().subtract(середина).horizontalDistance() < (double)2.0F) {
            return true;
         }
      }

      return false;
   }

   private void кДвери(BoryaEntity who) {
      if (!this.опасноДома(who)) {
         BlockState s = who.level().getBlockState(this.дверь);
         if (s.getBlock() instanceof DoorBlock && (Boolean)s.getValue(DoorBlock.OPEN)) {
            Level var4 = who.level();
            if (var4 instanceof ServerLevel) {
               ServerLevel мир = (ServerLevel)var4;
               if (тыУ(мир, this.дверь)) {
                  McFriendFabric.LOGGER.info("Боря: ты у двери {} — жду, пока отойдёшь", this.дверь.toShortString());
                  this.ждётУ = this.дверь;
                  this.отДвери(who);
                  this.вДоме(who);
                  return;
               }
            }

            if (this.тиков <= 200 && (!this.закрывает || who.закрываетДверь())) {
               if (!this.закрывает) {
                  this.глядетьНа(who, who.враги().ближний(who, (double)32.0F));
                  boolean уДвери = доДвери(who, this.дверь) <= 1.6;
                  if (!this.идёт(who) || уДвери) {
                     if (!уДвери && доДвери(who, this.дверь) > 2.2) {
                        McFriendFabric.LOGGER.info("Боря: до двери {} не дошёл — сижу дома как есть", this.дверь.toShortString());
                        this.неВышло.add(this.дверь);
                        this.отДвери(who);
                        this.вДоме(who);
                     } else {
                        if (this.идёт(who)) {
                           who.stop();
                        }

                        if (this.глядит != null) {
                           Gaze.отпустить(who, this.глядит);
                           this.глядит = null;
                        }

                        who.закрытьДверь(this.дверь, this.уДвери);
                        this.закрывает = true;
                     }
                  }
               }
            } else {
               McFriendFabric.LOGGER.info("Боря: дверь {} закрыть не вышло — сижу дома как есть", this.дверь.toShortString());
               this.неВышло.add(this.дверь);
               this.отДвери(who);
               this.вДоме(who);
            }
         } else {
            McFriendFabric.LOGGER.info("Боря: дверь {} закрыта — сижу дома", this.дверь.toShortString());
            this.отДвери(who);
            this.вДоме(who);
         }
      }
   }

   private static double доДвери(BoryaEntity who, BlockPos дверь) {
      return who.position().subtract(Vec3.atBottomCenterOf(дверь)).horizontalDistance();
   }

   private void отДвери(BoryaEntity who) {
      who.неЗакрывать(this.дверь);
      this.дверь = null;
      this.уДвери = null;
      this.закрывает = false;
      this.заливкаВ = 0L;
      this.поиск = null;
   }

   private boolean вНору(BoryaEntity who, ServerLevel мир, boolean говорить) {
      if (this.зарыться(who, мир, говорить)) {
         return true;
      } else {
         McFriendFabric.LOGGER.info("Боря: злой нацелился — спрятаться негде, бегу прочь");
         this.прочь(who);
         return false;
      }
   }

   private boolean зарыться(BoryaEntity who, ServerLevel мир, boolean говорить) {
      Burrow нора = Burrow.найтиБезДома(who, мир);
      if (нора == null) {
         return false;
      } else {
         McFriendFabric.LOGGER.info("Боря: злой нацелился — прячусь: {}", нора);
         if (говорить) {
            Set<String> метки = new HashSet(Enemies.про(this.моб));
            метки.addAll(небо(who));
            Remark.сказать(who, Lines.БОЙ_НОРА, this, метки);
         }

         this.нора = нора;
         this.нораПодЗемлёй = Where.подЗемлёй(мир, who.blockPosition());
         this.наШаг(Шаг.НОРА);
         this.тиков = 0;
         this.изНорыЗабыть();
         who.безЛопаты(true);
         who.удирает(true);
         who.eyes().отпустить();
         return true;
      }
   }

   private void прячется(BoryaEntity who, ServerLevel мир) {
      Mob нацелился = who.враги().нацелился(who);
      if (нацелился != null && (double)нацелился.distanceTo(who) < (double)2.0F && !this.нора.лёг && !this.загнан) {
         this.нора = null;
         this.моб = нацелился;
         if (!this.наСтолб(who, мир, нацелился)) {
            McFriendFabric.LOGGER.info("Боря: прятался — настиг, бегу");
            this.прочь(who);
         }
      } else {
         if (нацелился != null && this.загнан && !this.нора.лёг && (double)нацелился.distanceTo(who) < (double)2.0F && this.толкнул < 2 && мир.getGameTime() >= this.толкнутьВ) {
            ++this.толкнул;
            this.толкнутьВ = мир.getGameTime() + 12L;
            Bunker.оттолкнуть(who, нацелился);
         }

         if (!this.нора.tick(who, мир)) {
            McFriendFabric.LOGGER.info("Боря: спрятаться не вышло — {}", this.нора);
            this.нора = null;
            this.нораСноваВ = мир.getGameTime() + 100L;
            this.прочь(who);
         } else {
            if (this.нора.лёг) {
               this.лечь(who);
               if (this.нора.шаг == Burrow.Шаг.ЛЕЖИТ) {
                  if (this.нора.ниша()) {
                     this.нора.лицомКВыходу(who);
                  }

                  this.приТебе = игрок(who, (double)16.0F) != null;
                  this.наШаг(Шаг.В_НОРЕ);
                  this.тиков = 0;
                  this.загнан = false;
                  this.зарылся(who, мир);
               }
            }

         }
      }
   }

   private void зарылся(BoryaEntity who, ServerLevel мир) {
      if (this.сказатьЗарылся && !this.зарылсяСказал) {
         this.сказатьЗарылся = false;
         this.зарылсяСказал = true;
         Player кому = мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), (double)512.0F, (кто) -> кто.isAlive());
         if (кому != null) {
            кому.displayClientMessage(Component.translatable(who.нораСтоя() ? "mcfriend.box.hid" : "mcfriend.burrow.hid", new Object[]{who.getBlockX(), who.getBlockY(), who.getBlockZ()}), false);
         }

      }
   }

   private boolean вКоробку(BoryaEntity who, ServerLevel мир, Mob от, boolean говорить) {
      Bunker коробка = Bunker.вокруг(who, мир, от);
      if (коробка == null) {
         return false;
      } else {
         if (от != null && (double)от.distanceTo(who) < (double)1.5F) {
            if (this.наСтолб(who, мир, от)) {
               return true;
            }

            if (!this.загнан) {
               return false;
            }

            if (this.толкнул < 2 && мир.getGameTime() >= this.толкнутьВ) {
               ++this.толкнул;
               this.толкнутьВ = мир.getGameTime() + 12L;
               Bunker.оттолкнуть(who, от);
            }
         }

         McFriendFabric.LOGGER.info("Боря: {} в {} бл — окапываюсь в {}", new Object[]{от != null ? от.getType().getDescription().getString() : "злых нет", от != null ? String.format(Locale.ROOT, "%.1f", от.distanceTo(who)) : "-", коробка.низ.toShortString()});
         if (говорить) {
            Remark.сказать(who, Lines.БОЙ_КОРОБКА, this, от != null ? Enemies.про(от) : Set.of());
         }

         коробка.толкнул = this.толкнул;
         this.коробка = коробка;
         this.нораПодЗемлёй = Where.подЗемлёй(мир, who.blockPosition());
         this.нора = null;
         this.моб = от;
         this.сказатьЗарылся = true;
         this.наШаг(Шаг.КОРОБКА);
         this.тиков = 0;
         if (this.идёт(who)) {
            who.stop();
         }

         who.удирает(false);
         who.безЛопаты(false);
         who.eyes().отпустить();
         коробка.держать(who);
         return true;
      }
   }

   private void строитКоробку(BoryaEntity who, ServerLevel мир) {
      if (this.коробка.готов()) {
         McFriendFabric.LOGGER.info("Боря: окопался — {} блоков, {}", this.коробка.поставлено.size(), this.коробка.низ.toShortString());
         List<BlockPos> ломать = new ArrayList(who.нораОткрыть());
         ломать.addAll(this.коробка.чтоЛомать(who, мир));
         who.нораОткрыть(ломать);
         who.нораСтоя(true);
         this.коробка = null;
         this.загнан = false;
         this.наШаг(Шаг.В_КОРОБКЕ);
         this.тиков = 0;
         this.изНорыЗабыть();
         this.зарылся(who, мир);
      } else if (this.коробка.наМесте(who) && this.коробка.строить(who, мир)) {
         if (this.коробка.ждёт()) {
            Mob нацелился = who.враги().нацелился(who);
            if (нацелился != null && who.hasLineOfSight(нацелился)) {
               Gaze.глазами(who, (Entity)нацелился);
            }
         }

      } else {
         McFriendFabric.LOGGER.info("Боря: коробка не вышла — поставил {}", this.коробка.поставлено.size());
         this.толкнул = this.коробка.толкнул;
         this.коробка = null;
         Mob нацелился = who.враги().нацелился(who);
         if (нацелился == null || !this.наСтолб(who, мир, нацелился)) {
            this.прочь(who);
         }

      }
   }

   private static boolean злойУКоробки(BoryaEntity who) {
      return who.враги().рядом(who, (double)16.0F);
   }

   private boolean пробита(BoryaEntity who, ServerLevel мир) {
      if (who.tickCount % 10 == 0 && this.дыра(who, мир)) {
         Mob от = who.враги().нацелился(who);
         McFriendFabric.LOGGER.info("Боря: коробку пробили");
         if (this.вКоробку(who, мир, от, false)) {
            return true;
         } else {
            who.нораОткрыть(List.of());
            Mob кто = от != null ? от : this.моб;
            if (кто != null && кто.isAlive()) {
               this.бежать(who, кто, (ResourceLocation)null);
            } else {
               this.спасся(who);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private boolean дыра(BoryaEntity who, ServerLevel мир) {
      for(BlockPos где : who.нораОткрыть()) {
         if (мир.getBlockState(где).isAir()) {
            return true;
         }
      }

      return false;
   }

   private boolean наСтолб(BoryaEntity who, ServerLevel мир, Mob от) {
      Pillar столб = от instanceof Zombie ? Pillar.под(who, мир, от) : null;
      if (столб == null) {
         return false;
      } else {
         McFriendFabric.LOGGER.info("Боря: {} в {} бл — ставлю столб в {} блока", new Object[]{от.getType().getDescription().getString(), String.format(Locale.ROOT, "%.1f", от.distanceTo(who)), столб.высота});
         this.столб = столб;
         this.наШаг(Шаг.СТОЛБ);
         this.тиков = 0;
         if (this.идёт(who)) {
            who.stop();
         }

         who.удирает(false);
         столб.держать(who);
         return true;
      }
   }

   private void строитСтолб(BoryaEntity who, ServerLevel мир) {
      if (this.столб.готов()) {
         McFriendFabric.LOGGER.info("Боря: на столбе — сижу, пока не уйдёт");
         if (!this.столб.сказал) {
            this.столб.сказал = true;
            Remark.сказать(who, Lines.БОЙ_НА_СТОЛБЕ, this, Enemies.про(this.моб));
         }

         this.наШаг(Шаг.НА_СТОЛБЕ);
         this.тиков = 0;
      } else if (this.столб.наСтолбе(who) && this.столб.строить(who, мир)) {
         Mob внизу = who.враги().нацелился(who);
         if (внизу != null) {
            this.моб = внизу;
            Gaze.глазами(who, (Entity)внизу);
         }

      } else {
         McFriendFabric.LOGGER.info("Боря: столб не вышел — бегу");
         this.столб = null;
         this.прочь(who);
      }
   }

   private void наСтолбе(BoryaEntity who, ServerLevel мир) {
      Mob достаёт = Wood.достаёт(who);
      if (this.столб.наСтолбе(who) && достаёт == null) {
         this.столб.держать(who);
         Mob внизу = who.враги().нацелился(who);
         if (внизу != null) {
            this.моб = внизу;
            Gaze.глазами(who, (Entity)внизу);
         } else {
            if (тихоРядом(who) && !злойУСтолба(who)) {
               McFriendFabric.LOGGER.info("Боря: ушёл — слезаю, разбирая столб");
               this.наШаг(Шаг.СЛЕЗАЕТ);
               this.тиков = 0;
            }

         }
      } else {
         McFriendFabric.LOGGER.info("Боря: со столба — {}", достаёт != null ? "достаёт " + достаёт.getType().getDescription().getString() : "сбили");
         this.столб = null;
         Mob от = достаёт != null ? достаёт : who.враги().нацелился(who);
         if (от != null) {
            this.бежать(who, от, (ResourceLocation)null);
         } else {
            this.спасся(who);
         }

      }
   }

   private static boolean злойУСтолба(BoryaEntity who) {
      for(Mob м : who.враги().злые()) {
         if (м.isAlive() && Math.hypot(м.getX() - who.getX(), м.getZ() - who.getZ()) <= (double)4.0F) {
            return true;
         }
      }

      return false;
   }

   private void слезает(BoryaEntity who, ServerLevel мир) {
      if (who.враги().нацелился(who) != null) {
         McFriendFabric.LOGGER.info("Боря: слезал — снова нацелился, наверх");
         this.наШаг(Шаг.СТОЛБ);
      } else {
         if (this.столб.разобрать(who, мир)) {
            McFriendFabric.LOGGER.info("Боря: слез, столб разобрал");
            this.столб = null;
            this.спасся(who);
         }

      }
   }

   private void лечь(BoryaEntity who) {
      label27: {
         if (!who.нораСтоя()) {
            if (this.нора != null) {
               if (!this.нора.ниша()) {
                  break label27;
               }
            } else if (!Burrow.вРост(who)) {
               break label27;
            }
         }

         this.лёжа = false;
         if (who.hasPose(Pose.SLEEPING)) {
            who.setPose(Pose.STANDING);
         }

         Vec3 стоя = who.getDeltaMovement();
         who.setDeltaMovement((double)0.0F, стоя.y, (double)0.0F);
         return;
      }

      this.лёжа = true;
      who.удирает(false);
      if (!who.hasPose(Pose.SLEEPING)) {
         who.setPose(Pose.SLEEPING);
      }

      Vec3 v = who.getDeltaMovement();
      who.setDeltaMovement((double)0.0F, v.y, (double)0.0F);
   }

   private void бояться(BoryaEntity who) {
      if (!this.лёжа) {
         who.присесть(true);
      }

      who.осматриваться();
      if (who.tickCount - this.вНореБыл > 40) {
         McFriendFabric.LOGGER.info("Боря: в норе — {}, голова по сторонам, лицо страх", this.лёжа ? "лёжа" : "присел");
      }

      this.вНореБыл = who.tickCount;
      if (who.tickCount >= this.сторонаВНореДо || this.сторонаВНореДо - who.tickCount > 120) {
         float угол = 20.0F + who.getRandom().nextFloat() * 40.0F;
         this.сторонаВНоре = this.сторонаВНоре > 0.0F ? -угол : угол;
         float наклон = who.getRandom().nextFloat() < 0.3F ? -(5.0F + who.getRandom().nextFloat() * 15.0F) : 0.0F;
         this.сторонаВНореДо = who.tickCount + 40 + who.getRandom().nextInt(61);
         Vec3 куда = who.getEyePosition().add(Vec3.directionFromRotation(наклон, who.yBodyRot + this.сторонаВНоре).scale((double)8.0F));
         who.eyes().смотреть(куда, false);
         who.eyes().выходка(16, (float)(this.сторонаВНореДо - who.tickCount) / 20.0F + 0.5F);
      }
   }

   private boolean ночьДляНоры(ServerLevel мир) {
      return мир.isNight() && мир.getDifficulty() != Difficulty.PEACEFUL && !this.нораПодЗемлёй;
   }

   private void вНоре(BoryaEntity who, ServerLevel мир) {
      this.лечь(who);
      this.бояться(who);
      boolean вКоробке = who.нораСтоя();
      if (!вКоробке || !this.пробита(who, мир)) {
         if (вКоробке || !this.откопали(who, мир)) {
            boolean тихо;
            boolean var10000;
            label86: {
               label85: {
                  тихо = this.тиков >= 10 && тихоУНоры(who) && (!вКоробке || !злойУКоробки(who) && this.тиков >= 100);
                  this.кричатьИзНоры(who, тихо);
                  if (!вКоробке) {
                     if (this.нора != null) {
                        if (this.нора.ниша()) {
                           break label85;
                        }
                     } else if (Burrow.вРост(who)) {
                        break label85;
                     }
                  }

                  var10000 = false;
                  break label86;
               }

               var10000 = true;
            }

            boolean вНише = var10000;
            if ((вКоробке || вНише) && ЗлойВШахте.изКоробкиНаверх(who, мир, тихо)) {
               who.нораОткрыть(List.of());
               this.коробка = null;
               this.нора = null;
               this.лёжа = false;
               who.setPose(Pose.STANDING);
               this.кончить(who);
            } else if (!this.ночьДляНоры(мир) || who.вПутиДомой() && !who.ранен()) {
               if (вКоробке) {
                  if (!тихо) {
                     return;
                  }
               } else if (!тихо || who.враги().тихо() < 200L && игрок(who, (double)4.0F) == null) {
                  return;
               }

               this.наШаг(Шаг.ВЫХОДИТ);
               this.тиков = 0;
            } else if ("провожу".equals(who.ответПроводить())) {
               who.ответПроводить("");
               this.сразуИдём = true;
               this.наШаг(Шаг.ВЫКАПЫВАЕТСЯ);
               this.тиков = 0;
            } else {
               if (игрок(who, (double)4.0F) != null && !who.отказалиПроводить() && тихо) {
                  this.наШаг(Шаг.ВЫКАПЫВАЕТСЯ);
                  this.тиков = 0;
               }

            }
         }
      }
   }

   private static Set<BlockPos> домРядом(BoryaEntity who, ServerLevel мир) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом != null && мир.isLoaded(BlockPos.containing(дом.x(), (double)дом.низ(), дом.z())) ? Burrow.местаДома(who, мир, (double)100.0F) : Set.of();
   }

   private static boolean тихоРядом(BoryaEntity who) {
      Enemies враги = who.враги();
      return враги.нацелился(who) == null && враги.ближний(who, (double)16.0F) == null && враги.тихо() >= 100L;
   }

   private static boolean тихоУНоры(BoryaEntity who) {
      Player ты = игрок(who, (double)7.0F);
      return ты != null ? who.враги().уНоры(who, ты).isEmpty() : тихоРядом(who);
   }

   private boolean откопали(BoryaEntity who, ServerLevel мир) {
      Player ты = игрок(who, (double)8.0F);
      if (ты != null && who.tickCount % 5 == 0) {
         List<BlockPos> вход = who.нораВход().isEmpty() ? who.нораОткрыть() : who.нораВход();
         if (вход.stream().noneMatch((где) -> мир.getBlockState(где).isAir())) {
            return false;
         } else {
            McFriendFabric.LOGGER.info("Боря: ты меня откопал");
            List<Mob> злые = who.враги().уНоры(who, ты);
            if (!злые.isEmpty() && Burrow.вРост(who)) {
               who.нораОткрыть(List.of());
               this.лёжа = false;
               who.setPose(Pose.STANDING);
               this.бежать(who, (Mob)злые.get(0), (ResourceLocation)null);
               return true;
            } else {
               this.наШаг(this.ночьДляНоры(мир) && !who.отказалиПроводить() ? Шаг.ВЫКАПЫВАЕТСЯ : Шаг.ВЫХОДИТ);
               this.тиков = 0;
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private void вылезКТебе(BoryaEntity who, ServerLevel мир, Player ты) {
      McFriendFabric.LOGGER.info("Боря: вылез к тебе{}", this.приТебе ? ", зарылся при тебе" : "");
      if (мир.getGameTime() - this.кричалТутВ < 100L || !Remark.сказать(who, Lines.БОЙ_ВЫЛЕЗ, this, this.тыПришёл())) {
         who.eyes().выходка(9, 1.0F);
      }

      BlockPos место = Spots.near(who.level(), Spots.of(who.level()), ты.blockPosition(), 1, 4, 4, 3, ты.blockPosition(), (double)who.getBbHeight());
      if (место != null && !место.equals(who.blockPosition())) {
         this.наШаг(Шаг.ВЫШЕЛ_К_ТЕБЕ);
         this.тиков = 0;
         who.hurry(true);
         if (!this.послать(who, место)) {
            this.кончить(who);
         }

      } else {
         this.кончить(who);
      }
   }

   private Set<String> тыПришёл() {
      return this.приТебе ? Set.of() : Set.of("ты пришёл");
   }

   private void вышелКТебе(BoryaEntity who) {
      if (!this.бежатьЕсли(who)) {
         if (!this.идёт(who) || this.тиков > 100) {
            this.кончить(who);
         }

      }
   }

   private void кричатьИзНоры(BoryaEntity who, boolean тихо) {
      Player ты = игрок(who, (double)16.0F);
      double даль = ты == null ? Double.MAX_VALUE : (double)ты.distanceTo(who);
      long сейчас = who.level().getGameTime();
      if (даль <= (double)4.0F) {
         this.кНореПодошёл = true;
      }

      if (даль <= (double)7.0F) {
         this.кНореШёл = true;
         if (this.ближеС < 0L) {
            this.ближеС = сейчас;
         }

         if (тихо && !this.крикнулТут && даль > (double)4.0F && сейчас - this.ближеС >= 40L) {
            this.крикнулТут = true;
            this.кричалТутВ = сейчас;
            McFriendFabric.LOGGER.info("Боря: из норы тебе — «я тут»");
            Remark.сказать(who, Lines.БОЙ_Я_ТУТ, this, this.тыПришёл());
         } else if (!тихо && !this.крикнулОнТут && this.тиков >= 10) {
            this.крикнулОнТут = true;
            int злых = who.враги().уНоры(who, ты).size();
            McFriendFabric.LOGGER.info("Боря: из норы тебе — «он ещё тут», злых {}", злых);
            Remark.сказать(who, Lines.БОЙ_ОН_ТУТ, this, Set.of(злых > 1 ? "много злых" : "один злой"));
         }

      } else {
         this.ближеС = -1L;
         if (даль > (double)10.0F && this.кНореШёл) {
            if (!this.кНореПодошёл) {
               McFriendFabric.LOGGER.info("Боря: из норы тебе — «не уходи»");
               Remark.сказать(who, Lines.БОЙ_НЕ_УХОДИ, this);
            }

            this.изНорыЗабыть();
         }

      }
   }

   private void изНорыЗабыть() {
      this.кНореШёл = false;
      this.кНореПодошёл = false;
      this.крикнулТут = false;
      this.крикнулОнТут = false;
      this.ближеС = -1L;
   }

   private boolean домойСам(BoryaEntity who, ServerLevel мир) {
      Set<BlockPos> места = домРядом(who, мир);
      BlockPos место = Burrow.серединаДома(места);
      if (место == null) {
         return false;
      } else {
         this.дом = места;
         this.самДомой = true;
         this.моб = null;
         this.наШаг(Шаг.ДОМОЙ);
         this.тиков = 0;
         this.комнатаВыбрана = false;
         who.безЛопаты(true);
         who.hurry(true);
         who.догоняет(true);
         who.eyes().отпустить();
         if (this.послать(who, место)) {
            return true;
         } else {
            this.самДомой = false;
            this.вольно(who);
            return false;
         }
      }
   }

   private void выходит(BoryaEntity who, ServerLevel мир) {
      if (who.нораСтоя() && who.враги().нацелился(who) != null && this.вКоробку(who, мир, who.враги().нацелился(who), false)) {
         McFriendFabric.LOGGER.info("Боря: выходил из коробки — снова нацелился, закрываюсь");
      } else if (!Burrow.открыть(who, мир, this)) {
         this.лечь(who);
      } else {
         this.лёжа = false;
         who.setPose(Pose.STANDING);
         Player ты = игрок(who, (double)7.0F);
         if (ты != null && !тыДрался(ты)) {
            List<Mob> злые = who.враги().уНоры(who, ты);
            if (!злые.isEmpty()) {
               this.бежать(who, (Mob)злые.get(0), (ResourceLocation)null);
            } else {
               this.вылезКТебе(who, мир, ты);
            }

         } else {
            this.спасся(who);
         }
      }
   }

   private void прочь(BoryaEntity who) {
      Mob стрелок = who.враги().стрелок(who);
      BlockPos укрытие = стрелок != null ? укрытие(who, стрелок) : null;
      if (укрытие != null) {
         McFriendFabric.LOGGER.info("Боря: стреляют — в укрытие {}", укрытие.toShortString());
         Remark.сказать(who, Lines.БОЙ_СТРЕЛЯЕТ, this);
         this.моб = стрелок;
         this.наШаг(Шаг.УКРЫТИЕ);
         this.тиков = 0;
         this.спокойноС = -1L;
         who.безЛопаты(true);
         who.удирает(true);
         this.послать(who, укрытие);
      } else {
         Mob от = this.моб != null && this.моб.isAlive() ? this.моб : who.враги().нацелился(who);
         if (от == null) {
            this.кончить(who);
         } else {
            this.моб = от;
            this.наШаг(Шаг.ПРОЧЬ);
            this.тиков = 0;
            BlockPos цель = прочьОт(who, от, (double)14.0F, this.прочьСдвиг);
            who.безЛопаты(true);
            who.удирает(true);
            this.прочьВ = who.level().getGameTime();
            if (цель != null) {
               this.загнан = false;
               this.глядетьНа(who, (Mob)null);
               this.послать(who, цель);
            } else {
               this.некуда(who);
            }

         }
      }
   }

   private void некуда(BoryaEntity who) {
      ServerLevel мир = (ServerLevel)who.level();
      boolean был = this.загнан;
      this.загнан = true;
      this.куда = null;
      if (!this.вКоробку(who, мир, this.моб != null && this.моб.isAlive() ? this.моб : who.враги().нацелился(who), false)) {
         if (мир.getGameTime() >= this.нораСноваВ && this.зарыться(who, мир, false)) {
            this.сказатьЗарылся = true;
         } else {
            who.удирает(false);
            if (!был) {
               McFriendFabric.LOGGER.info("Боря: бежать прочь некуда, зарыться негде — стою, гляжу на него");
            }

         }
      }
   }

   private void убегает(BoryaEntity who) {
      long сейчас = who.level().getGameTime();
      Mob нацелился = who.враги().нацелился(who);
      if (нацелился != null || who.ранен() && who.враги().ближний(who, (double)16.0F) != null) {
         this.спокойноС = -1L;
         if (нацелился == null || !who.onGround() || !((double)нацелился.distanceTo(who) >= (double)8.0F) || !this.вКоробку(who, (ServerLevel)who.level(), нацелился, true) && !this.наСтолб(who, (ServerLevel)who.level(), нацелился)) {
            boolean идёт = this.идёт(who);
            boolean думает = идёт && who.getRoute().isEmpty();
            if (идёт && !думает) {
               this.прочьСдвиг = 0;
            }

            Mob злой = нацелился != null ? нацелился : who.враги().ближний(who, (double)16.0F);
            boolean вплотную = злой != null && (double)злой.distanceTo(who) < (double)4.0F;
            if (!идёт && !this.загнан && вплотную && this.куда != null && who.position().distanceTo(Vec3.atBottomCenterOf(this.куда)) > 1.6) {
               this.некуда(who);
               if (this.шаг != Шаг.ПРОЧЬ) {
                  return;
               }
            }

            if (this.загнан && вплотную) {
               if (сейчас - this.прочьВ >= 20L) {
                  this.прочьВ = сейчас;
                  this.некуда(who);
                  if (this.шаг != Шаг.ПРОЧЬ) {
                     return;
                  }
               }

               if (who.hasLineOfSight(злой)) {
                  Gaze.глазами(who, (Entity)злой);
                  this.глядит = злой;
               }

            } else {
               if (!идёт && сейчас - this.прочьВ >= 20L || думает && сейчас - this.прочьВ >= (long)Math.min(80, 10 << this.прочьСдвиг)) {
                  if (думает) {
                     this.прочьСдвиг = (this.прочьСдвиг + 1) % ПРОЧЬ_ВЕЕР.length;
                  }

                  this.моб = нацелился != null ? нацелился : this.моб;
                  this.прочь(who);
               }

            }
         }
      } else {
         if (this.спокойноС < 0L) {
            this.спокойноС = сейчас;
         }

         if (сейчас - this.спокойноС >= (long)спокойно(who)) {
            this.спасся(who);
         }

      }
   }

   private boolean грохнуло(BoryaEntity who, ServerLevel мир) {
      long сейчас = мир.getGameTime();
      Ears.Звук взрыв = who.уши().найти(сейчас, (з) -> з.это(GameEvent.EXPLODE));
      if (взрыв == null) {
         return false;
      } else {
         boolean знакомый = взрыв.кто() instanceof Creeper && who.враги().помнит(взрыв.кто().getUUID());
         if (знакомый && !Boom.опасноРядом(who) && !this.claims(who)) {
            McFriendFabric.LOGGER.info("Боря: рванул крипер, больше никого — гляну, где рванул ({})", this.шаг.label);
            Player ты = игрок(who, (double)16.0F);
            if (ты != null) {
               who.послеДраки(ты);
            } else {
               who.пронесло();
            }

            who.враги().забытьДраку();
            this.кончить(who);
            return true;
         } else {
            who.уши().взять(сейчас, (з) -> з == взрыв);
            McFriendFabric.LOGGER.info("Боря: грохнуло в бою — вздрогнул ({})", this.шаг.label);
            Boom.вздрогнутьВБою(who, взрыв.где());
            return false;
         }
      }
   }

   private boolean щитОтКрипера(BoryaEntity who) {
      Mob крипер = who.враги().шипит(who, (double)6.0F);
      if (крипер != null) {
         label20: {
            if (крипер instanceof Creeper) {
               Creeper к = (Creeper)крипер;
               if (Fight.успеет(who, к)) {
                  break label20;
               }
            }

            if (Снаряжение.умеетЩит(who) && who.снаряжение().достатьЩит(who)) {
               if (this.идёт(who)) {
                  who.stop();
               }

               Fear.телом(who, крипер);
               who.eyes().смотреть(крипер);
               who.поднятьЩит();
               return true;
            }
         }
      }

      who.опуститьЩит();
      return false;
   }

   private void отКрипера(BoryaEntity who, Mob крипер) {
      McFriendFabric.LOGGER.info("Боря: крипер шипит в {} бл — прочь", String.format(Locale.ROOT, "%.1f", крипер.distanceTo(who)));
      this.наШаг(Шаг.ОТ_КРИПЕРА);
      this.моб = крипер;
      this.тиков = 0;
      Remark.сказать(who, Lines.БОЙ_КРИПЕР, this);
      who.безЛопаты(true);
      who.удирает(true);
      who.eyes().отпустить();
      this.отКрипераНоги(who, крипер);
   }

   private void отКрипераНоги(BoryaEntity who, Mob крипер) {
      BlockPos цель = прочьОт(who, крипер, (double)11.0F, 0);
      if (цель != null) {
         this.послать(who, цель);
      }

   }

   private void отКрипера(BoryaEntity who) {
      Mob крипер = this.моб;
      boolean далеко = крипер == null || !крипер.isAlive() || (double)крипер.distanceTo(who) >= (double)8.0F;
      if (!далеко && Enemies.шипит(крипер) && this.тиков <= 120) {
         if (!this.идёт(who) && this.можноСлать(who)) {
            this.отКрипераНоги(who, крипер);
         }

      } else {
         Mob нацелился = who.враги().нацелился(who);
         if (нацелился != null && нацелился != крипер) {
            this.бежать(who, нацелился, (ResourceLocation)null);
         } else if (крипер != null && крипер.isAlive() && Threat.наКого(крипер) == who && !далеко) {
            this.бежать(who, крипер, (ResourceLocation)null);
         } else {
            this.спасся(who);
         }

      }
   }

   static Mob вызыватель(BoryaEntity who) {
      Mob ближний = null;
      double ближе = Double.MAX_VALUE;

      for(Evoker м : who.level().getEntitiesOfClass(Evoker.class, who.getBoundingBox().inflate((double)22.0F), (мx) -> мx.isAlive() && мx.getTarget() != null)) {
         double д = (double)м.distanceTo(who);
         if (д <= (double)22.0F && д < ближе && !Fight.возьмётся(who, м)) {
            ближний = м;
            ближе = д;
         }
      }

      return ближний;
   }

   private void отВызывателя(BoryaEntity who, Mob м) {
      if (this.шаг != Шаг.ОТ_ВЫЗЫВАТЕЛЯ) {
         this.отВызывателяДаль = (double)26.0F;
         this.отВызывателяУдар = who.getLastHurtByMobTimestamp();
         McFriendFabric.LOGGER.info("Боря: вызыватель в {} бл — отхожу от клыков", String.format(Locale.ROOT, "%.1f", м.distanceTo(who)));
      }

      this.наШаг(Шаг.ОТ_ВЫЗЫВАТЕЛЯ);
      this.моб = м;
      this.тиков = 0;
      who.удирает(true);
      who.eyes().отпустить();
      this.отВызывателяНоги(who, м);
   }

   private void отВызывателяНоги(BoryaEntity who, Mob м) {
      double ещё = Math.max((double)4.0F, this.отВызывателяДаль - (double)м.distanceTo(who) + (double)2.0F);
      BlockPos цель = прочьОт(who, м, ещё, 0);
      if (цель != null) {
         this.послать(who, цель);
      }

   }

   private void отходитОтВызывателя(BoryaEntity who) {
      Enemies враги = who.враги();
      Mob крипер = враги.шипит(who, (double)8.0F);
      if (крипер != null) {
         this.отКрипера(who, крипер);
      } else {
         Mob другой = вызыватель(who);
         if (другой != null) {
            this.моб = другой;
         }

         Mob м = this.моб;
         if (м instanceof Evoker) {
            Evoker вызыватель = (Evoker)м;
            if (вызыватель.isAlive() && вызыватель.level() == who.level() && !((double)вызыватель.distanceTo(who) > (double)48.0F) && (вызыватель.getTarget() != null || !((double)вызыватель.distanceTo(who) > (double)22.0F))) {
               if (who.getLastHurtByMobTimestamp() != this.отВызывателяУдар && who.getLastHurtByMob() instanceof Evoker) {
                  this.отВызывателяУдар = who.getLastHurtByMobTimestamp();
                  this.отВызывателяДаль = Math.min((double)42.0F, this.отВызывателяДаль + (double)8.0F);
                  McFriendFabric.LOGGER.info("Боря: клыки задели и тут — отхожу дальше, на {} бл", (int)this.отВызывателяДаль);
                  who.удирает(true);
                  this.отВызывателяНоги(who, вызыватель);
                  return;
               }

               if ((double)вызыватель.distanceTo(who) >= this.отВызывателяДаль - (double)2.0F) {
                  if (this.идёт(who)) {
                     who.stop();
                  }

                  who.удирает(false);
                  who.eyes().смотреть(вызыватель);
                  return;
               }

               if (!this.идёт(who) && this.можноСлать(who)) {
                  who.удирает(true);
                  this.отВызывателяНоги(who, вызыватель);
               }

               return;
            }
         }

         McFriendFabric.LOGGER.info("Боря: вызывателя не стало — дальше как было");
         who.удирает(false);
         this.кончить(who);
      }
   }

   static BlockPos прочьОт(BoryaEntity who, Mob от, double даль, int сдвиг) {
      double dx = who.getX() - от.getX();
      double dz = who.getZ() - от.getZ();
      double угол = Math.hypot(dx, dz) < 0.01 ? who.getRandom().nextDouble() * Math.PI * (double)2.0F : Math.atan2(dz, dx);

      for(double сколько : new double[]{даль, даль * 0.7}) {
         for(int i = сдвиг; i < ПРОЧЬ_ВЕЕР.length; ++i) {
            double куда = угол + ПРОЧЬ_ВЕЕР[i];
            int x = Mth.floor(who.getX() + Math.cos(куда) * сколько);
            int z = Mth.floor(who.getZ() + Math.sin(куда) * сколько);
            BlockPos клетка = Spots.ground(who.level(), x, z, who.getBlockY(), 8, 8, (double)who.getBbHeight());
            if (клетка != null && Vec3.atBottomCenterOf(клетка).distanceTo(от.position()) >= сколько - (double)1.0F) {
               return клетка;
            }
         }
      }

      return null;
   }

   private static BlockPos укрытие(BoryaEntity who, Mob стрелок) {
      BlockPos лучше = null;
      double ближе = Double.MAX_VALUE;
      Vec3 глаза = стрелок.getEyePosition();

      for(int dx = -10; dx <= 10; ++dx) {
         for(int dz = -10; dz <= 10; ++dz) {
            double даль = (double)(dx * dx + dz * dz);
            if (!(даль > (double)100.0F) && !(даль >= ближе)) {
               BlockPos клетка = Spots.ground(who.level(), who.getBlockX() + dx, who.getBlockZ() + dz, who.getBlockY(), 3, 3, (double)who.getBbHeight());
               if (клетка != null && !(Vec3.atBottomCenterOf(клетка).distanceTo(стрелок.position()) < (double)4.0F)) {
                  Vec3 низ = Vec3.atBottomCenterOf(клетка);
                  if (закрыто(who, глаза, низ.add((double)0.0F, (double)who.getEyeHeight(), (double)0.0F), стрелок) && закрыто(who, глаза, низ.add((double)0.0F, (double)who.getBbHeight() * (double)0.5F, (double)0.0F), стрелок)) {
                     ближе = даль;
                     лучше = клетка;
                  }
               }
            }
         }
      }

      return лучше;
   }

   private static boolean закрыто(BoryaEntity who, Vec3 от, Vec3 до, Mob стрелок) {
      return who.level().clip(new ClipContext(от, до, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, стрелок)).getType() != HitResult.Type.MISS;
   }

   private void вУкрытии(BoryaEntity who) {
      long сейчас = who.level().getGameTime();
      Mob стрелок = who.враги().стрелок(who);
      Mob нацелился = who.враги().нацелился(who);
      if (нацелился != null && (double)нацелился.distanceTo(who) < (double)3.0F) {
         this.моб = нацелился;
         this.прочь(who);
      } else if (стрелок == null && нацелился == null) {
         if (this.спокойноС < 0L) {
            this.спокойноС = сейчас;
         }

         if (сейчас - this.спокойноС >= (long)спокойно(who)) {
            this.спасся(who);
         }

      } else {
         this.спокойноС = -1L;
         if (стрелок != null && !this.идёт(who) && this.тиков % 20 == 0) {
            BlockPos другое = укрытие(who, стрелок);
            if (другое != null && !другое.equals(this.куда)) {
               who.удирает(true);
               this.послать(who, другое);
            }
         }

         if (!this.идёт(who)) {
            who.удирает(false);
            this.глядетьНа(who, стрелок != null ? стрелок : нацелился);
         }

      }
   }

   private void выкапывается(BoryaEntity who, ServerLevel мир) {
      if (!Burrow.открыть(who, мир, this)) {
         this.лечь(who);
      } else {
         this.лёжа = false;
         who.setPose(Pose.STANDING);
         if (this.сразуИдём) {
            this.сразуИдём = false;
            who.проводить(BoryaEntity.Проводить.ПРОВОЖАЮТ);
            McFriendFabric.LOGGER.info("Боря: позвал колесом у норы — выкопался, идём");
            Remark.сказать(who, Lines.БОЙ_ПОШЛИ, this);
            this.проводыНачались(who);
            this.провожают(who);
         } else {
            Player рядом = игрок(who, (double)7.0F);
            if (who.switched("ходить за мной") && рядом != null) {
               this.вылезКТебе(who, мир, рядом);
            } else if (доДома(who) <= домСам && this.домойСам(who, мир)) {
               McFriendFabric.LOGGER.info("Боря: ночью в норе — ты пришёл, дом близко, бегу домой сам");
               Remark.сказать(who, Lines.БОЙ_ИЗ_НОРЫ_ДОМОЙ, this);
            } else {
               who.проводить(BoryaEntity.Проводить.ПРОСИТ);
               this.наШаг(Шаг.ПРОСИТ);
               this.тиков = 0;
               McFriendFabric.LOGGER.info("Боря: ночью в норе — ты пришёл, выкопался, прошу {}", who.дом().дом() != null ? "проводить" : "с тобой");
               if (!who.бросили() || !Remark.сказать(who, Lines.БОЙ_БРОСИЛ, this)) {
                  Remark.сказать(who, who.дом().дом() != null ? Lines.БОЙ_ПРОВОДИ : Lines.БОЙ_С_ТОБОЙ, this);
               }

            }
         }
      }
   }

   private void просит(BoryaEntity who, ServerLevel мир) {
      if (this.бежатьЕсли(who)) {
         this.проситьСнова = true;
      } else if (!мир.isNight() || !никогоВИгре(мир)) {
         Player ты = игрок(who, (double)24.0F);
         if (мир.isNight() && ты != null) {
            Gaze.глазами(who, (Entity)ты);
            String ответ = who.ответПроводить();
            if ("провожу".equals(ответ)) {
               who.проводить(BoryaEntity.Проводить.ПРОВОЖАЮТ);
               McFriendFabric.LOGGER.info("Боря: «Провожу» — идём домой");
               Remark.сказать(who, Lines.БОЙ_ПОШЛИ, this);
               this.проводыНачались(who);
               this.провожают(who);
            } else if ("не_провожу".equals(ответ)) {
               who.проводить(BoryaEntity.Проводить.НЕТ);
               who.отказалиПроводить(true);
               McFriendFabric.LOGGER.info("Боря: «Нет» — зарываюсь обратно до утра");
               Remark.сказать(who, Lines.БОЙ_НЕ_ПРОВОДИЛ, this);
               this.вНору(who, мир, false);
            }

         } else {
            who.проводить(BoryaEntity.Проводить.НЕТ);
            if (мир.isNight()) {
               McFriendFabric.LOGGER.info("Боря: ты ушёл, не ответив — зарываюсь обратно");
               this.вНору(who, мир, false);
            } else {
               this.кончить(who);
            }

         }
      }
   }

   public static boolean вНоре(BoryaEntity who) {
      Task var2 = who.tasks().current();
      boolean var10000;
      if (var2 instanceof Foe дело) {
         if (дело.шаг == Шаг.В_НОРЕ || дело.шаг == Шаг.В_КОРОБКЕ) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   private void проводыНачались(BoryaEntity who) {
      this.доДомаВНачале = доДома(who);
      this.неТудаСказал = false;
      this.проводыС = who.level().getGameTime();
   }

   private static double доДома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом == null ? Double.MAX_VALUE : Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z());
   }

   private static boolean домЦел(HomeMemory.Дом дом) {
      return дом != null && (дом.вероятность() > (double)0.0F || дом.ночует());
   }

   private void освежитьДом(BoryaEntity who, ServerLevel мир) {
      HomeMemory.Дом д = who.дом().дом();
      if (д != this.домПроводов) {
         boolean былПуст = this.дом.isEmpty();
         this.домПроводов = д;
         this.дом = домЦел(д) ? Burrow.местаДома(who, мир, Double.MAX_VALUE) : Set.of();
         if (былПуст && !this.дом.isEmpty()) {
            this.доДомаВНачале = доДома(who);
            this.неТудаСказал = false;
            McFriendFabric.LOGGER.info("Боря: провожаешь — дом появился, мест {}", this.дом.size());
         } else if (!былПуст && this.дом.isEmpty()) {
            McFriendFabric.LOGGER.info("Боря: провожаешь — дома больше нет, иду с тобой дальше");
         }

      }
   }

   private boolean домСтоит(BoryaEntity who, ServerLevel мир) {
      Player var4 = игрок(who, (double)64.0F);
      if (var4 instanceof ServerPlayer ты) {
         who.дом().проверить(who, ты);
      }

      this.освежитьДом(who, мир);
      return !this.дом.isEmpty();
   }

   private void провожают(BoryaEntity who) {
      ServerLevel мир = (ServerLevel)who.level();
      this.домПроводов = who.дом().дом();
      this.дом = домЦел(this.домПроводов) ? Burrow.местаДома(who, мир, Double.MAX_VALUE) : Set.of();
      this.наШаг(Шаг.ПРОВОЖАЮТ);
      this.тиков = 0;
      this.куда = null;
      this.провожуБыл = null;
      this.провожуШёл = null;
      if (this.доДомаВНачале < (double)0.0F) {
         this.проводыНачались(who);
      }

      this.вольно(who);
   }

   private void провожаешь(BoryaEntity who, ServerLevel мир) {
      if (!this.бежатьЕсли(who)) {
         if (Sleep.тыЛёг(мир, who)) {
            this.проводыКончились(who);
            McFriendFabric.LOGGER.info("Боря: провожал — ты лёг, ложусь и я");
            who.бросили(false);
            this.кончить(who);
         } else {
            this.освежитьДом(who, мир);
            if (this.дом.contains(who.blockPosition()) && this.домСтоит(who, мир) && this.дом.contains(who.blockPosition())) {
               this.проводыКончились(who);
               McFriendFabric.LOGGER.info("Боря: проводил — дома");
               who.бросили(false);
               Remark.сказать(who, Lines.БОЙ_ДОШЛИ, this);
               this.кончить(who);
            } else if (!мир.isNight()) {
               this.проводыКончились(who);
               McFriendFabric.LOGGER.info("Боря: провожал — утро, дальше сам");
               who.бросили(false);
               Remark.сказать(who, Lines.БОЙ_УТРО, this, небо(who));
               this.кончить(who);
            } else if (!никогоВИгре(мир)) {
               Player ты = игрок(who, (double)64.0F);
               if (ты != null && !((double)ты.distanceTo(who) > (double)24.0F)) {
                  if (!this.дом.isEmpty() && доДома(who) <= домСамПроводы && тихоРядом(who) && this.домСтоит(who, мир) && this.домойСам(who, мир)) {
                     this.проводыКончились(who);
                     McFriendFabric.LOGGER.info("Боря: провожал — дом рядом, дальше сам");
                     Remark.сказать(who, Lines.БОЙ_ДАЛЬШЕ_САМ, this);
                  } else {
                     if (!this.неТудаСказал && !this.дом.isEmpty() && доДома(who) >= this.доДомаВНачале + (double)16.0F) {
                        this.неТудаСказал = true;
                        McFriendFabric.LOGGER.info("Боря: провожаешь не к дому — спрашиваю");
                        Remark.сказать(who, Lines.БОЙ_НЕ_ТУДА, this);
                     }

                     if (who.level().getGameTime() - this.проводыС >= 600L) {
                        Remark.сказать(who, Lines.БОЙ_ПО_ДОРОГЕ, this, небо(who));
                     }

                     Enemies враги = who.враги();
                     Mob новый = враги.новый(who);
                     if (новый != null) {
                        враги.заметил(новый);
                        вздрогнуть(who, новый);
                        if (!Постройки.заметил(who, новый, this)) {
                           Remark.сказать(who, Lines.БОЙ_ЗАМЕТИЛ, this, заметилМетки(who, новый));
                        }
                     }

                     Mob отКого = пятиться(who);
                     if (отКого != null) {
                        McFriendFabric.LOGGER.info("Боря: провожаешь — злой рядом, пячусь, как без проводов");
                        this.пятиться(who, отКого);
                     } else {
                        if (who.isInWater() && !Tiredness.устал(who)) {
                           who.вплавьДо(who.level().getGameTime() + 40L);
                        }

                        if (this.тиков % 5 == 0 && (this.можноСлать(who) || this.идёт(who))) {
                           long сейчас = who.level().getGameTime();
                           Vec3 тыСейчас = ты.position();
                           boolean стоишь = true;
                           if (this.провожуБыл != null && сейчас > this.провожуБылВ) {
                              double шёл = Math.hypot(тыСейчас.x - this.провожуБыл.x, тыСейчас.z - this.провожуБыл.z);
                              if (шёл / (double)(сейчас - this.провожуБылВ) >= 0.04) {
                                 стоишь = false;
                                 this.провожуШёл = new Vec3(тыСейчас.x - this.провожуБыл.x, (double)0.0F, тыСейчас.z - this.провожуБыл.z);
                              }
                           }

                           this.провожуБыл = тыСейчас;
                           this.провожуБылВ = сейчас;
                           if (!стоишь || !((double)who.distanceTo(ты) <= (double)3.0F)) {
                              BlockPos место = рядомСТобой(who, ты, (double)2.0F, стоишь ? null : this.провожуШёл);
                              if (место != null) {
                                 boolean уехало = this.куда == null || место.distSqr(this.куда) > (double)2.25F;
                                 boolean встал = !this.идёт(who) && who.position().distanceTo(Vec3.atBottomCenterOf(место)) > 1.2;
                                 if ((уехало || встал) && this.можноСлать(who)) {
                                    who.hurry(true);
                                    who.догоняет(ты.isSprinting() || (double)who.distanceTo(ты) > (double)6.0F);
                                    who.eyes().отпустить();
                                    this.послать(who, место);
                                 }

                              }
                           }
                        }
                     }
                  }
               } else {
                  this.проводыКончились(who);
                  McFriendFabric.LOGGER.info("Боря: провожал — ты ушёл, не успел; зарываюсь");
                  Player далеко = мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), (double)512.0F, EntitySelector.NO_SPECTATORS);
                  if (далеко != null) {
                     далеко.displayClientMessage(Component.translatable("mcfriend.escort.lost", new Object[]{who.getBlockX(), who.getBlockY(), who.getBlockZ()}), false);
                     who.бросили(далеко.isAlive());
                  }

                  this.вНору(who, мир, false);
               }
            }
         }
      }
   }

   private static Set<String> небо(BoryaEntity who) {
      Set<String> метки = new HashSet();
      if (!who.level().isRaining() && !who.level().isThundering()) {
         метки.add("ясно");
      }

      метки.add(who.level().canSeeSky(BlockPos.containing(who.getEyePosition())) ? "не под крышей" : "под крышей");
      return метки;
   }

   private static Set<String> заметилМетки(BoryaEntity who, Mob м) {
      Set<String> метки = new HashSet(Enemies.про(м));
      if (доДома(who) <= (double)24.0F) {
         метки.add("у дома");
      }

      метки.add(Уверенность.тонДоДраки(who, м));
      return метки;
   }

   private void проводыКончились(BoryaEntity who) {
      who.проводить(BoryaEntity.Проводить.НЕТ);
      this.доДомаВНачале = (double)-1.0F;
      this.неТудаСказал = false;
   }

   private static BlockPos рядомСТобой(BoryaEntity who, Player ты, double сбоку) {
      Vec3 взгляд = ты.getViewVector(1.0F);
      if (Math.hypot(взгляд.x, взгляд.z) < 0.01) {
         взгляд = new Vec3(who.getX() - ты.getX(), (double)0.0F, who.getZ() - ты.getZ());
      }

      return рядомСТобой(who, ты, сбоку, взгляд);
   }

   private static BlockPos рядомСТобой(BoryaEntity who, Player ты, double сбоку, Vec3 ход) {
      double вx = ход == null ? (double)0.0F : ход.x;
      double вz = ход == null ? (double)0.0F : ход.z;
      double длина = Math.hypot(вx, вz);
      double бx;
      double бz;
      if (длина < 0.01) {
         double кнего = Math.max(0.01, Math.hypot(who.getX() - ты.getX(), who.getZ() - ты.getZ()));
         бx = (who.getX() - ты.getX()) / кнего;
         бz = (who.getZ() - ты.getZ()) / кнего;
      } else {
         бx = -вz / длина;
         бz = вx / длина;
         if (бx * (who.getX() - ты.getX()) + бz * (who.getZ() - ты.getZ()) < (double)0.0F) {
            бx = -бx;
            бz = -бz;
         }
      }

      int x = Mth.floor(ты.getX() + бx * сбоку);
      int z = Mth.floor(ты.getZ() + бz * сбоку);
      BlockPos плечом = Spots.ground(who.level(), x, z, ты.getBlockY(), 3, 3, (double)who.getBbHeight());
      if (плечом != null) {
         return плечом;
      } else {
         BlockPos рядом = Spots.near(who.level(), Spots.of(who.level()), ты.blockPosition(), 2, 4, 4, 3, who.blockPosition(), (double)who.getBbHeight());
         if (рядом != null) {
            return рядом;
         } else {
            BlockPos ноги = ты.blockPosition();

            for(BlockPos вода : List.of(ноги, ноги.below())) {
               if (Terrain.wet(who.level().getBlockState(вода))) {
                  BlockPos верх;
                  for(верх = вода; Terrain.wet(who.level().getBlockState(верх.above())); верх = верх.above()) {
                  }

                  return верх;
               }
            }

            return null;
         }
      }
   }

   private void спасся(BoryaEntity who) {
      McFriendFabric.LOGGER.info("Боря: опасность кончилась ({})", this.шаг.label);
      Player ты = игрок(who, (double)16.0F);
      if (ты != null && тыДрался(ты)) {
         who.послеДраки(ты);
         who.враги().забытьДраку();
      } else if (!Remark.сказать(who, Lines.БОЙ_СПАССЯ, this)) {
         who.eyes().выходка(9, 1.0F);
      }

      this.кончить(who);
   }

   static boolean тыДрался(Player ты) {
      return ты.getLastHurtMob() instanceof Enemy && ты.tickCount - ты.getLastHurtMobTimestamp() <= 100;
   }

   private static boolean никогоВИгре(ServerLevel мир) {
      return мир.getServer().getPlayerList().getPlayerCount() == 0;
   }

   static Player игрок(BoryaEntity who, double даль) {
      return who.шахта().тыНедоступен() ? null : who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), даль, (кто) -> EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
   }

   static boolean рядомСТобой(BoryaEntity who) {
      return игрок(who, (double)8.0F) != null;
   }

   static {
      СЛЫШИТ_НА_БЕГУ = EnumSet.of(Шаг.К_ТЕБЕ, Шаг.ЗА_СПИНОЙ, Шаг.ДОМОЙ, Шаг.НОРА, Шаг.ПРОЧЬ);
      ПРЯЧЕТСЯ = EnumSet.of(Шаг.ПЯТИТСЯ, Шаг.К_ТЕБЕ, Шаг.ЗА_СПИНОЙ, Шаг.ДОМОЙ, Шаг.ДОМА, Шаг.ДВЕРЬ, Шаг.В_КОМНАТУ, Шаг.НОРА, Шаг.СТОЛБ, Шаг.НА_СТОЛБЕ, Шаг.КОРОБКА, Шаг.В_КОРОБКЕ, Шаг.В_НОРЕ, Шаг.ПРОЧЬ, Шаг.ОТ_КРИПЕРА, Шаг.УКРЫТИЕ, Шаг.ОТ_ВЫЗЫВАТЕЛЯ);
      ИЩЕТ = new BlockPos[0];
   }

   static enum Шаг {
      ГЛЯДИТ("заметил злого"),
      ОГЛЯДЫВАЕТСЯ("оглянулся на звук"),
      ПЯТИТСЯ("пятится от злого"),
      К_ТЕБЕ("бежит к тебе"),
      ЗА_СПИНОЙ("у тебя за спиной"),
      ДОМОЙ("бежит домой"),
      ДОМА("прячется дома"),
      ДВЕРЬ("закрывает дверь"),
      В_КОМНАТУ("прячется в другой комнате"),
      НОРА("прячется в нору"),
      СТОЛБ("лезет на столб"),
      НА_СТОЛБЕ("сидит на столбе"),
      СЛЕЗАЕТ("слезает со столба"),
      КОРОБКА("окапывается"),
      В_КОРОБКЕ("сидит в коробке"),
      В_НОРЕ("сидит в норе"),
      ВЫХОДИТ("выходит из норы"),
      ПРОЧЬ("убегает"),
      ОТ_КРИПЕРА("убегает от крипера"),
      УКРЫТИЕ("прячется от стрел"),
      ВЫКАПЫВАЕТСЯ("выкапывается к тебе"),
      ВЫШЕЛ_К_ТЕБЕ("вылез, идёт к тебе"),
      ПРОСИТ("просит проводить до дома"),
      ПРОВОЖАЮТ("идёт домой с тобой"),
      ОТ_ВЫЗЫВАТЕЛЯ("отходит от вызывателя"),
      НЕТ("");

      final String label;

      private Шаг(String label) {
         this.label = label;
      }

      // $FF: synthetic method
      private static Шаг[] $values() {
         return new Шаг[]{ГЛЯДИТ, ОГЛЯДЫВАЕТСЯ, ПЯТИТСЯ, К_ТЕБЕ, ЗА_СПИНОЙ, ДОМОЙ, ДОМА, ДВЕРЬ, В_КОМНАТУ, НОРА, СТОЛБ, НА_СТОЛБЕ, СЛЕЗАЕТ, КОРОБКА, В_КОРОБКЕ, В_НОРЕ, ВЫХОДИТ, ПРОЧЬ, ОТ_КРИПЕРА, УКРЫТИЕ, ВЫКАПЫВАЕТСЯ, ВЫШЕЛ_К_ТЕБЕ, ПРОСИТ, ПРОВОЖАЮТ, ОТ_ВЫЗЫВАТЕЛЯ, НЕТ};
      }
   }

   private static final class Поиск {
      final List<Mob> злые = new ArrayList();
      final List<BlockPos> где = new ArrayList();
      final Set<BlockPos> мимо;
      final List<Breach.Итог> двери = new ArrayList();
      int падение = 3;
      int заливок;
      int клеток;
      long нс;

      Поиск(BoryaEntity who, Set<BlockPos> неВышло) {
         this.мимо = new HashSet(неВышло);

         for(Mob м : who.враги().злые()) {
            if (м.isAlive() && who.враги().знает(м)) {
               this.злые.add(м);
               this.где.add(м.blockPosition());
               this.падение = Math.max(this.падение, м.getMaxFallDistance());
            }
         }

      }

      void учесть(Mob м) {
         if (!this.злые.contains(м)) {
            this.злые.add(м);
            this.где.add(м.blockPosition());
            this.падение = Math.max(this.падение, м.getMaxFallDistance());
         }

      }
   }
}
