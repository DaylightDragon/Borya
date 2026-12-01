package net.donila.friend.task;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.LightningBolt;


import java.util.Set;
import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.server.MinecraftServer;

public final class Уход extends SavedData {
   public static final boolean ВКЛЮЧЁН = true;
   static final int ЧАСТИЦ = 320;
   private static final String ИМЯ = "mcfriend_borya_left";
   private static final SavedData.Factory<Уход> FACTORY = new SavedData.Factory<>(Уход::new, Уход::load, (DataFixTypes)null);
   private boolean ушёл;

   private Уход() {
   }

   private static Уход load(CompoundTag тег, HolderLookup.Provider реестры) {
      Уход у = new Уход();
      у.ушёл = тег.getBoolean("ушёл");
      return у;
   }

   public CompoundTag save(CompoundTag тег, HolderLookup.Provider реестры) {
      тег.putBoolean("ушёл", this.ушёл);
      return тег;
   }

   private static Уход of(MinecraftServer сервер) {
      return (Уход)сервер.overworld().getDataStorage().computeIfAbsent(FACTORY, "mcfriend_borya_left");
   }

   public static boolean ушёл(Level мир) {
      boolean var10000;
      if (мир instanceof ServerLevel с) {
         if (of(с.getServer()).ушёл) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public static void забытьДляПроверки(ServerLevel мир) {
      Уход у = of(мир.getServer());
      у.ушёл = false;
      у.setDirty();
   }

   public static void register() {
      ServerEntityEvents.ENTITY_LOAD.register((ServerEntityEvents.Load)(сущность, мир) -> {
         if (сущность instanceof BoryaEntity && ушёл(мир)) {
            McFriendFabric.LOGGER.info("Боря: он ушёл из этого мира навсегда — не появляется");
            сущность.discard();
         }

      });
   }

   static void предупредить(BoryaEntity who, Player ты) {
      McFriendFabric.LOGGER.info("Боря: замуровал — ты снова заложил проход: предупреждаю");
      who.bubble().замолчать();
      if (ты != null) {
         who.ворчать(Lines.ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ, Set.of(), ты);
         ты.sendSystemMessage(Component.translatable("mcfriend.walled.warn").withStyle(ChatFormatting.RED));
      } else {
         who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ);
      }

   }

   static void сказатьПрощай(BoryaEntity who, Player ты) {
      who.bubble().замолчать();
      if (ты != null) {
         who.ворчать(Lines.ЗАМУРОВАН_УХОЖУ, Set.of(), ты);
      } else {
         who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_УХОЖУ);
      }

   }

   static void уйти(BoryaEntity who, ServerLevel мир) {
      if (!who.isRemoved()) {
         Vec3 где = who.position();
         мир.sendParticles(ParticleTypes.PORTAL, где.x, где.y + (double)who.getBbHeight() * (double)0.5F, где.z, 320, 0.6, (double)who.getBbHeight() * (double)0.5F, 0.6, 0.8);
         мир.playSound((Player)null, где.x, где.y, где.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 1.0F, 1.0F);
         LightningBolt молния = (LightningBolt)EntityType.LIGHTNING_BOLT.create(мир);
         if (молния != null) {
            молния.moveTo(где.x, где.y, где.z);
            мир.addFreshEntity(молния);
         }

         for(ServerPlayer игрок : мир.getServer().getPlayerList().getPlayers()) {
            игрок.sendSystemMessage(Component.translatable("mcfriend.walled.left").withStyle(ChatFormatting.RED));
         }

         Уход у = of(мир.getServer());
         у.ушёл = true;
         у.setDirty();
         McFriendFabric.LOGGER.info("Боря: ушёл из этого мира навсегда, у {} {} {}", new Object[]{Math.round(где.x), Math.round(где.y), Math.round(где.z)});
         who.discard();
      }
   }
}
