package net.donila.friend.fabric.wheel;

import net.donila.friend.McFriend;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;

public record WheelAsk(long смотрю) implements class_8710 {
   public static final long НИКУДА = Long.MIN_VALUE;
   public static final class_8710.class_9154<WheelAsk> TYPE = new class_8710.class_9154(McFriend.id("wheel_ask"));
   public static final class_9139<class_2540, WheelAsk> CODEC = class_8710.method_56484(WheelAsk::write, WheelAsk::read);

   public class_8710.class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_52974(this.смотрю);
   }

   private static WheelAsk read(class_2540 buf) {
      return new WheelAsk(buf.readLong());
   }
}
