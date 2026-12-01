package net.donila.friend.client.mixin;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;


import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Environment(EnvType.CLIENT)
@Mixin({AgeableListModel.class})
public interface ModelHeads {
   @Invoker("headParts")
   Iterable<ModelPart> mcfriend$headParts();
}
