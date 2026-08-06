package net.tidal.client.impl.module.combat.trap;

public enum TrapLayer {
   FEET,
   BODY,
   CEILING,
   FLOOR,
   EXTEND_FEET,
   EXTEND_BODY,
   FEET_INTERSECT,
   BODY_INTERSECT;

   // $FF: synthetic method
   private static TrapLayer[] $values() {
      return new TrapLayer[]{FEET, BODY, CEILING, FLOOR, EXTEND_FEET, EXTEND_BODY, FEET_INTERSECT, BODY_INTERSECT};
   }
}
