package net.donila.friend.client;

import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;


import java.util.List;
import java.util.Objects;
import net.donila.friend.McFriendFabric;
import net.donila.friend.debug.Отметка;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
@Environment(EnvType.CLIENT)
public final class MarkScreen extends Screen {
   private static final int ШИРИНА = 360;
   private static final int ВЫСОТА = 80;
   private final int номер;
   private MultiLineEditBox поле;
   private String набрано = "";

   private MarkScreen(int номер) {
      super(Component.translatable("mcfriend.mark.title"));
      this.номер = номер;
   }

   public static void открыть(Minecraft игра) {
      int номер = Отметка.следующая();
      McFriendFabric.LOGGER.info("ОТМЕТКА {} | ==== нажал клавишу, {} ====", номер, игра.fpsString);
      IntegratedServer сервер = игра.getSingleplayerServer();
      if (сервер != null) {
         сервер.execute(() -> Отметка.снимок(сервер, номер));
      }

      игра.setScreen(new MarkScreen(номер));
   }

   protected void init() {
      if (this.поле != null) {
         this.набрано = this.поле.getValue();
      }

      int ширина = Math.min(360, this.width - 40);
      int слева = (this.width - ширина) / 2;
      int сверху = this.height / 2 - 40;
      this.поле = new MultiLineEditBox(this.font, слева, сверху, ширина, 80, Component.empty(), this.title);
      this.поле.setCharacterLimit(2000);
      this.поле.setValue(this.набрано);
      this.addRenderableWidget(this.поле);
      this.setInitialFocus(this.поле);
      this.addRenderableWidget(Button.builder(Component.translatable("mcfriend.mark.save"), (кнопка) -> this.onClose()).bounds(this.width / 2 - 60, сверху + 80 + 8, 120, 20).build());
   }

   public boolean keyPressed(int клавиша, int код, int моды) {
      if ((клавиша == 257 || клавиша == 335) && !Screen.hasShiftDown()) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(клавиша, код, моды);
      }
   }

   public void onClose() {
      Отметка.текст(this.номер, this.поле.getValue());
      if (this.minecraft != null && this.minecraft.player != null) {
         this.minecraft.player.displayClientMessage(Component.translatable("mcfriend.mark.saved", new Object[]{this.номер}), false);
      }

      super.onClose();
   }

   public void render(GuiGraphics холст, int x, int y, float доля) {
      super.render(холст, x, y, доля);
      int сверху = this.поле.getY();
      List<FormattedCharSequence> строки = this.font.split(Component.translatable("mcfriend.mark.hint"), Math.min(360, this.width - 40));
      int var10000 = сверху - 8;
      int var10001 = строки.size();
      Objects.requireNonNull(this.font);
      int где = var10000 - var10001 * (9 + 1);
      Font var10 = this.font;
      Component var10002 = this.title;
      int var10003 = this.width / 2;
      Objects.requireNonNull(this.font);
      холст.drawCenteredString(var10, var10002, var10003, где - 9 - 6, 16777215);

      for(FormattedCharSequence строка : строки) {
         холст.drawCenteredString(this.font, строка, this.width / 2, где, 12632256);
         Objects.requireNonNull(this.font);
         где += 9 + 1;
      }

   }
}
