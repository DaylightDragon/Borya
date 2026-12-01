package net.donila.friend.mixin;

import net.minecraft.network.syncher.SynchedEntityData;


import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({SynchedEntityData.class})
public interface SynchedEntityDataAccess {
   @Accessor("itemsById")
   SynchedEntityData.DataItem<?>[] mcfriend$все();
}
