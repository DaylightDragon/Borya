package net.donila.friend.fabric.move;

import java.util.List;
import net.minecraft.class_2338;

public record Move(class_2338 from, class_2338 to, double cost, Kind kind, List<class_2338> breaks) {
   public Move(class_2338 from, class_2338 to, double cost, Kind kind) {
      this(from, to, cost, kind, List.of());
   }

   public Move breaking(List<class_2338> cells) {
      return new Move(this.from, this.to, this.cost, this.kind, cells.isEmpty() ? List.of() : List.copyOf(cells));
   }

   public static enum Kind {
      WALK,
      DIAGONAL,
      ASCEND,
      DESCEND,
      JUMP,
      DROP,
      DIG,
      DOOR,
      SWIM,
      LADDER,
      BRIDGE,
      PILLAR,
      STEP_OUT,
      DRY_SHAFT;

      // $FF: synthetic method
      private static Kind[] $values() {
         return new Kind[]{WALK, DIAGONAL, ASCEND, DESCEND, JUMP, DROP, DIG, DOOR, SWIM, LADDER, BRIDGE, PILLAR, STEP_OUT, DRY_SHAFT};
      }
   }
}
