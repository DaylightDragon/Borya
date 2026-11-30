package net.donila.friend.fabric.client;

import net.donila.friend.McFriend;
import net.donila.friend.client.WalkerRenderer;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5602;
import net.minecraft.class_5617;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_970;

@Environment(EnvType.CLIENT)
public class BoryaRenderer extends WalkerRenderer {
   private static final class_2960 SKIN = McFriend.id("textures/entity/borya2.png");

   public BoryaRenderer(class_5617.class_5618 context) {
      super(context, SKIN, new BoryaModel(context.method_32167(class_5602.field_27581)));
      this.method_4046(new FaceLayer(this));
      this.method_4046(new class_970(this, new class_572(context.method_32167(class_5602.field_27582)), new class_572(context.method_32167(class_5602.field_27583)), context.method_48481()));
   }

   public class_243 getRenderOffset(WalkerEntity who, float доляКадра) {
      return who.method_18276() ? new class_243((double)0.0F, (double)-0.125F, (double)0.0F) : super.method_23169(who, доляКадра);
   }

   public void render(WalkerEntity who, float поворот, float доляКадра, class_4587 поза, class_4597 буферы, int свет) {
      ((class_591)this.method_4038()).field_3400 = who.method_18276();
      super.method_4054(who, поворот, доляКадра, поза, буферы, свет);
      if (BubbleHud.надГоловой()) {
         Bubbles.draw(who, поза, буферы, свет);
      }

   }
}
