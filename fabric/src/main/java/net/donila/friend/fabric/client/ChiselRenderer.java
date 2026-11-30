package net.donila.friend.fabric.client;

import net.donila.friend.move.Breaking;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_1309;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_863;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_239.class_240;

@Environment(EnvType.CLIENT)
public final class ChiselRenderer {
   private static boolean showing;

   private ChiselRenderer() {
   }

   public static void showing(boolean on) {
      showing = on;
   }

   public static void render(WorldRenderContext context) {
      if (showing) {
         class_310 client = class_310.method_1551();
         if (client.field_1687 != null && client.field_1724 != null) {
            class_239 var3 = client.field_1765;
            if (var3 instanceof class_3965) {
               class_3965 hit = (class_3965)var3;
               if (client.field_1765.method_17783() == class_240.field_1332) {
                  class_2338 pos = hit.method_17777();
                  class_2680 state = client.field_1687.method_8320(pos);
                  if (state.method_26215()) {
                     return;
                  }

                  double ticks = Breaking.ticks(client.field_1687, pos, state, (class_1309)client.field_1724);
                  String line = ticks >= (double)1000000.0F ? "не сломать" : String.format("%.1f тика · %.2f сек", ticks, ticks / (double)20.0F);
                  double top = state.method_26218(client.field_1687, pos).method_1110() ? (double)1.0F : state.method_26218(client.field_1687, pos).method_1105(class_2351.field_11052);
                  class_863.method_23106(context.matrixStack(), context.consumers(), line, (double)pos.method_10263() + (double)0.5F, (double)pos.method_10264() + top + 0.55, (double)pos.method_10260() + (double)0.5F, -1, 0.012F);
                  return;
               }
            }
         }

      }
   }
}
