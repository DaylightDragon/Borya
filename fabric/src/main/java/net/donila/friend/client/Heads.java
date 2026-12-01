package net.donila.friend.client;

import net.minecraft.world.entity.Entity;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.client.model.EntityModel;
import com.mojang.math.Axis;
import net.minecraft.world.entity.LivingEntity;


import java.util.Iterator;
import net.donila.friend.client.mixin.ModelHeads;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class Heads {
   private static final float СТЕРЖЕНЬ = 1.501F;

   private Heads() {
   }

   public static Vec3 где(Entity кто, float доля) {
      if (кто instanceof LivingEntity живой) {
         if (!живой.isBaby()) {
            EntityRenderer<?> рисует = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(кто);
            if (!(рисует instanceof LivingEntityRenderer)) {
               return null;
            }

            LivingEntityRenderer<?, ?> живойРисует = (LivingEntityRenderer)рисует;
            EntityModel модель = живойРисует.getModel();
            float тело = Mth.rotLerp(доля, живой.yBodyRotO, живой.yBodyRot);
            float голова = Mth.rotLerp(доля, живой.yHeadRotO, живой.yHeadRot);
            float наклон = Mth.lerp(доля, живой.xRotO, живой.getXRot());
            поставить(модель, живой, доля, Mth.wrapDegrees(голова - тело), наклон);
            PoseStack стек = new PoseStack();
            стек.translate(Mth.lerp((double)доля, живой.xo, живой.getX()), Mth.lerp((double)доля, живой.yo, живой.getY()), Mth.lerp((double)доля, живой.zo, живой.getZ()));
            стек.mulPose(Axis.YP.rotationDegrees(180.0F - тело));
            стек.scale(-1.0F, -1.0F, 1.0F);
            стек.scale(живой.getScale(), живой.getScale(), живой.getScale());
            стек.translate(0.0F, -1.501F, 0.0F);
            Лучший лучший = new Лучший();
            if (модель instanceof HeadedModel) {
               HeadedModel сГоловой = (HeadedModel)модель;
               обойти(сГоловой.getHead(), стек, лучший, false);
            } else if (модель instanceof HierarchicalModel) {
               HierarchicalModel<?> дерево = (HierarchicalModel)модель;
               обойти(дерево.root(), стек, лучший, true);
            } else if (модель instanceof AgeableListModel) {
               AgeableListModel<?> список = (AgeableListModel)модель;
               Iterator<ModelPart> головы = ((ModelHeads)список).mcfriend$headParts().iterator();

               while(головы.hasNext()) {
                  обойти((ModelPart)головы.next(), стек, лучший, false);
               }
            }

            if (лучший.объём < 0.0F) {
               return null;
            }

            return new Vec3((double)лучший.середина.x(), (double)лучший.середина.y(), (double)лучший.середина.z());
         }
      }

      return null;
   }

   private static void обойти(ModelPart деталь, PoseStack стек, Лучший лучший, boolean толькоГолова) {
      деталь.visit(стек, (поза, путь, номер, кубик) -> {
         if (!толькоГолова || путь.contains("head")) {
            float объём = (кубик.maxX - кубик.minX) * (кубик.maxY - кубик.minY) * (кубик.maxZ - кубик.minZ);
            if (!(объём <= лучший.объём)) {
               лучший.объём = объём;
               лучший.середина.set((кубик.minX + кубик.maxX) / 32.0F, (кубик.minY + кубик.maxY) / 32.0F, (кубик.minZ + кубик.maxZ) / 32.0F);
               поза.pose().transformPosition(лучший.середина);
            }
         }
      });
   }

   private static void поставить(EntityModel модель, LivingEntity живой, float доля, float головаВбок, float наклон) {
      float шаг = живой.walkAnimation.position(доля);
      float размах = Math.min(1.0F, живой.walkAnimation.speed(доля));
      float возраст = (float)живой.tickCount + доля;
      модель.prepareMobModel(живой, шаг, размах, доля);
      модель.setupAnim(живой, шаг, размах, возраст, головаВбок, наклон);
   }

   @Environment(EnvType.CLIENT)
   private static final class Лучший {
      float объём = -1.0F;
      final Vector3f середина = new Vector3f();
   }
}
