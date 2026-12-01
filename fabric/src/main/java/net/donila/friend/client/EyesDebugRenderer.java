package net.donila.friend.client;

import net.minecraft.world.entity.Entity;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.AABB;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.debug.DebugRenderer;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.perception.Eyes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
@Environment(EnvType.CLIENT)
public final class EyesDebugRenderer {
   private static final double MAX_DISTANCE = (double)48.0F;
   private static final long RECOUNT_EVERY_MS = 100L;
   private static final double FIELD_OF_VIEW = (double)0.5F;
   private static final double CONE_LENGTH = (double)3.0F;
   private static final double AXIS_LENGTH = (double)4.5F;
   private static final int CONE_SEGMENTS = 16;
   private static final RenderType LINES = RenderType.debugLineStrip((double)2.0F);
   private static boolean enabled = false;
   private static final Map<Integer, List<Eyes.Sighting>> CACHE = new HashMap();
   private static long lastRecount = 0L;

   private EyesDebugRenderer() {
   }

   public static void toggle() {
      enabled = !enabled;
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static void render(WorldRenderContext context) {
      if (enabled) {
         Minecraft client = Minecraft.getInstance();
         PoseStack stack = context.matrixStack();
         if (client.level != null && stack != null) {
            Vec3 camera = context.camera().getPosition();
            MultiBufferSource consumers = context.consumers();
            if (System.currentTimeMillis() - lastRecount >= 100L) {
               lastRecount = System.currentTimeMillis();
               CACHE.clear();
            }

            stack.pushPose();
            stack.translate(-camera.x, -camera.y, -camera.z);

            for(Entity entity : client.level.entitiesForRendering()) {
               if (entity instanceof FriendEntity) {
                  FriendEntity friend = (FriendEntity)entity;
                  if (!(friend.distanceToSqr(camera) > (double)2304.0F)) {
                     for(Eyes.Sighting sighting : (List)CACHE.computeIfAbsent(friend.getId(), (id) -> Eyes.inspect(friend))) {
                        float[] rgb = colorOf(sighting.verdict());
                        AABB box = (new AABB(sighting.pos())).inflate(0.002);
                        DebugRenderer.renderFilledBox(stack, consumers, box, rgb[0], rgb[1], rgb[2], 0.35F);
                     }

                     drawViewCone(stack, consumers, friend.getEyePosition(), Eyes.gaze(friend));
                  }
               }
            }

            stack.popPose();
         }
      }
   }

   private static void drawViewCone(PoseStack stack, MultiBufferSource consumers, Vec3 eye, Vec3 look) {
      Vec3 axis = look.normalize();
      Vec3 helper = Math.abs(axis.y) > 0.99 ? new Vec3((double)1.0F, (double)0.0F, (double)0.0F) : new Vec3((double)0.0F, (double)1.0F, (double)0.0F);
      Vec3 right = axis.cross(helper).normalize();
      Vec3 up = axis.cross(right).normalize();
      double cos = (double)0.5F;
      double sin = Math.sqrt((double)1.0F - cos * cos);
      List<Vec3> rim = new ArrayList(16);

      for(int i = 0; i < 16; ++i) {
         double angle = (Math.PI * 2D) * (double)i / (double)16.0F;
         Vec3 direction = axis.scale(cos).add(right.scale(sin * Math.cos(angle))).add(up.scale(sin * Math.sin(angle)));
         rim.add(eye.add(direction.scale((double)3.0F)));
      }

      List<Vec3> path = new ArrayList();

      for(Vec3 point : rim) {
         path.add(eye);
         path.add(point);
      }

      path.add(eye);
      path.add(eye.add(axis.scale((double)4.5F)));
      path.add(eye);
      path.addAll(rim);
      path.add((Vec3)rim.get(0));
      VertexConsumer lines = consumers.getBuffer(LINES);
      PoseStack.Pose pose = stack.last();

      for(int i = 0; i < path.size(); ++i) {
         Vec3 point = (Vec3)path.get(i);
         Vec3 next = (Vec3)path.get(Math.min(i + 1, path.size() - 1));
         Vec3 normal = next.subtract(point);
         if (normal.lengthSqr() < 1.0E-6) {
            normal = axis;
         } else {
            normal = normal.normalize();
         }

         lines.addVertex(pose, (float)point.x, (float)point.y, (float)point.z).setColor(1.0F, 0.95F, 0.35F, 0.85F).setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z);
      }

      if (consumers instanceof MultiBufferSource.BufferSource source) {
         source.endBatch(LINES);
      }

   }

   private static float[] colorOf(Eyes.Verdict verdict) {
      float[] var10000;
      switch (verdict) {
         case SEEN -> var10000 = new float[]{0.2F, 1.0F, 0.3F};
         case BURIED -> var10000 = new float[]{0.5F, 0.5F, 0.5F};
         case OUT_OF_VIEW -> var10000 = new float[]{0.25F, 0.6F, 1.0F};
         case BLOCKED -> var10000 = new float[]{1.0F, 0.55F, 0.1F};
         case TOO_DARK -> var10000 = new float[]{0.7F, 0.25F, 0.95F};
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }
}
