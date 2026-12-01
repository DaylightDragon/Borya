package net.donila.friend.client.okno;

import net.minecraft.client.gui.screens.MenuScreens;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;


import net.donila.friend.McFriendFabric;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориМир;
import net.donila.friend.okno.ОкноБориОткрыть;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public final class ОкноБориКлиент {
   static KeyMapping клавиша;
   static boolean зажатаБыла;

   private ОкноБориКлиент() {
   }

   static boolean зажата(Minecraft игра) {
      InputConstants.Key кнопка = KeyBindingHelper.getBoundKeyOf(клавиша);
      long окно = игра.getWindow().getWindow();
      if (кнопка.getType() == InputConstants.Type.MOUSE) {
         return GLFW.glfwGetMouseButton(окно, кнопка.getValue()) == 1;
      } else {
         return кнопка.getValue() != InputConstants.UNKNOWN.getValue() && InputConstants.isKeyDown(окно, кнопка.getValue());
      }
   }

   public static void register() {
      MenuScreens.register(ОкноБори.ТИП, ОкноБориScreen::new);
      клавиша = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.mcfriend.borya_window", InputConstants.Type.KEYSYM, 72, "category.mcfriend"));
      ClientTickEvents.END_CLIENT_TICK.register((ClientTickEvents.EndTick)(client) -> {
         boolean было = зажатаБыла;
         зажатаБыла = зажата(client);

         boolean щёлкнули;
         for(щёлкнули = false; клавиша.consumeClick(); щёлкнули = true) {
         }

         if (щёлкнули && !было && client.screen == null && client.player != null) {
            ClientPlayNetworking.send(new ОкноБориОткрыть());
         }

      });
      ClientPlayNetworking.registerGlobalReceiver(ОкноБориСостояние.TYPE, (состояние, context) -> context.client().execute(() -> ОкноБориScreen.состояние = состояние));
      ClientPlayNetworking.registerGlobalReceiver(ОкноБориФигура.TYPE, (фигура, context) -> context.client().execute(() -> ОкноБориScreen.фигура(фигура)));
      ClientPlayNetworking.registerGlobalReceiver(ОкноБориМир.TYPE, (мир, context) -> context.client().execute(() -> МирКопия.принять(мир)));
      ClientPlayNetworking.registerGlobalReceiver(ОкноБориСущества.TYPE, (кто, context) -> context.client().execute(() -> СуществаВОкне.принять(кто)));
      CoreShaderRegistrationCallback.EVENT.register((CoreShaderRegistrationCallback)(контекст) -> контекст.register(McFriendFabric.id("okno_mir"), DefaultVertexFormat.BLOCK, (шейдер) -> КамераБори.шейдер = шейдер));
   }
}
