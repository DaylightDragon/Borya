package net.donila.friend.client;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.model.PlayerModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.model.HumanoidModel;


import net.donila.friend.McFriendFabric;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
@Environment(EnvType.CLIENT)
public class BoryaRenderer extends WalkerRenderer {
   private static final ResourceLocation SKIN = McFriendFabric.id("textures/entity/borya2.png");

   public BoryaRenderer(EntityRendererProvider.Context context) {
      super(context, SKIN, new BoryaModel(context.bakeLayer(ModelLayers.PLAYER_SLIM)));
      this.addLayer(new FaceLayer(this));
      this.addLayer(new HumanoidArmorLayer(this, new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_SLIM_INNER_ARMOR)), new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_SLIM_OUTER_ARMOR)), context.getModelManager()));
   }

   public Vec3 getRenderOffset(WalkerEntity who, float доляКадра) {
      return who.isCrouching() ? new Vec3((double)0.0F, (double)-0.125F, (double)0.0F) : super.getRenderOffset(who, доляКадра);
   }

   public void render(WalkerEntity who, float поворот, float доляКадра, PoseStack поза, MultiBufferSource буферы, int свет) {
      ((PlayerModel)this.getModel()).crouching = who.isCrouching();
      super.render(who, поворот, доляКадра, поза, буферы, свет);
      if (BubbleHud.надГоловой()) {
         Bubbles.draw(who, поза, буферы, свет);
      }

   }
}
