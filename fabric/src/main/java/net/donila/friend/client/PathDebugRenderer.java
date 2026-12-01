package net.donila.friend.client;

import net.minecraft.world.entity.Entity;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.debug.DebugRenderer;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.debug.PathReport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
@Environment(EnvType.CLIENT)
public final class PathDebugRenderer {
   private static final RenderType LINES = RenderType.debugLineStrip((double)2.5F);
   private static final Map<Integer, PathReport> REPORTS = new HashMap();
   private static boolean enabled = false;

   private PathDebugRenderer() {
   }

   public static void toggle() {
      enabled = !enabled;
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static void accept(PathReport report) {
      REPORTS.put(report.entityId(), report);
   }

   public static void forget() {
      REPORTS.clear();
   }

   public static void render(WorldRenderContext context) {
      if (enabled && !REPORTS.isEmpty()) {
         Minecraft client = Minecraft.getInstance();
         PoseStack stack = context.matrixStack();
         if (client.level != null && stack != null) {
            Vec3 camera = context.camera().getPosition();
            MultiBufferSource consumers = context.consumers();

            for(Map.Entry<Integer, PathReport> entry : REPORTS.entrySet()) {
               Entity friend = client.level.getEntity((Integer)entry.getKey());
               if (friend != null) {
                  PathReport report = (PathReport)entry.getValue();
                  stack.pushPose();
                  labels(stack, consumers, report);
                  stack.popPose();
                  stack.pushPose();
                  stack.translate(-camera.x, -camera.y, -camera.z);
                  Vec3 from = friend.position().add((double)0.0F, 0.6, (double)0.0F);
                  boxes(stack, consumers, report);
                  route(stack, consumers, report, from);
                  attempt(stack, consumers, report, from);
                  stack.popPose();
               }
            }

         }
      }
   }

   private static void boxes(PoseStack stack, MultiBufferSource consumers, PathReport report) {
      for(BlockPos pos : report.rejected()) {
         DebugRenderer.renderFilledBox(stack, consumers, (new AABB(pos)).inflate(0.004), 1.0F, 0.15F, 0.15F, 0.4F);
      }

      for(BlockPos pos : report.queued()) {
         DebugRenderer.renderFilledBox(stack, consumers, (new AABB(pos)).inflate(0.004), 1.0F, 0.9F, 0.2F, 0.3F);
      }

      if (report.target() != null) {
         DebugRenderer.renderFilledBox(stack, consumers, (new AABB(report.target())).inflate(0.02), 0.2F, 1.0F, 0.35F, 0.55F);
      }

   }

   private static void route(PoseStack stack, MultiBufferSource consumers, PathReport report, Vec3 from) {
      List<BlockPos> points = report.route();
      if (points.isEmpty()) {
         if (report.target() != null) {
            strip(stack, consumers, List.of(from, Vec3.atCenterOf(report.target())), 0.2F, 1.0F, 0.35F);
         }

      } else {
         List<Vec3> line = new ArrayList();
         line.add(from);

         for(BlockPos pos : points) {
            line.add(step(pos));
         }

         strip(stack, consumers, line, 0.2F, 1.0F, 0.35F);

         for(int i = 0; i < points.size(); ++i) {
            boolean passed = i < report.nextNode();
            DebugRenderer.renderFilledBox(stack, consumers, box((BlockPos)points.get(i)), 0.2F, 1.0F, 0.35F, passed ? 0.15F : 0.45F);
         }

      }
   }

   private static void attempt(PoseStack stack, MultiBufferSource consumers, PathReport report, Vec3 from) {
      List<BlockPos> points = report.attempt();
      if (!points.isEmpty()) {
         List<Vec3> line = new ArrayList();
         line.add(from);

         for(BlockPos pos : points) {
            line.add(step(pos));
         }

         strip(stack, consumers, line, 1.0F, 0.45F, 0.05F);
         DebugRenderer.renderFilledBox(stack, consumers, box((BlockPos)points.get(points.size() - 1)).deflate(0.28), 1.0F, 0.25F, 0.05F, 0.85F);
      }
   }

   private static Vec3 step(BlockPos pos) {
      return new Vec3((double)pos.getX() + (double)0.5F, (double)pos.getY() + 0.15, (double)pos.getZ() + (double)0.5F);
   }

   private static AABB box(BlockPos pos) {
      return new AABB((double)pos.getX() + (double)0.25F, (double)pos.getY() + 0.02, (double)pos.getZ() + (double)0.25F, (double)pos.getX() + (double)0.75F, (double)pos.getY() + 0.1, (double)pos.getZ() + (double)0.75F);
   }

   private static void strip(PoseStack stack, MultiBufferSource consumers, List<Vec3> points, float r, float g, float b) {
      if (points.size() >= 2) {
         VertexConsumer lines = consumers.getBuffer(LINES);
         PoseStack.Pose pose = stack.last();

         for(int i = 0; i < points.size(); ++i) {
            Vec3 point = (Vec3)points.get(i);
            Vec3 next = (Vec3)points.get(Math.min(i + 1, points.size() - 1));
            Vec3 normal = next.subtract(point);
            normal = normal.lengthSqr() < 1.0E-6 ? new Vec3((double)0.0F, (double)1.0F, (double)0.0F) : normal.normalize();
            lines.addVertex(pose, (float)point.x, (float)point.y, (float)point.z).setColor(r, g, b, 0.9F).setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z);
         }

         if (consumers instanceof MultiBufferSource.BufferSource) {
            MultiBufferSource.BufferSource source = (MultiBufferSource.BufferSource)consumers;
            source.endBatch(LINES);
         }

      }
   }

   private static void labels(PoseStack stack, MultiBufferSource consumers, PathReport report) {
      if (report.target() != null) {
         text(stack, consumers, "ЦЕЛЬ", report.target(), -13369515);
      }

      for(BlockPos pos : report.rejected()) {
         text(stack, consumers, "НЕТ ПУТИ", pos, -48060);
      }

      for(BlockPos pos : report.queued()) {
         text(stack, consumers, "в очереди", pos, -8909);
      }

   }

   private static void text(PoseStack stack, MultiBufferSource consumers, String label, BlockPos pos, int color) {
      DebugRenderer.renderFloatingText(stack, consumers, label, (double)pos.getX() + (double)0.5F, (double)pos.getY() + 1.1, (double)pos.getZ() + (double)0.5F, color);
   }
}
