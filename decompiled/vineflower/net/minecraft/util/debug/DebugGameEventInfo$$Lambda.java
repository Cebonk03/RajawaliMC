package net.minecraft.util.debug;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

// $VF: synthetic class
final class DebugGameEventInfo$$Lambda implements BiFunction {
   private DebugGameEventInfo$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new DebugGameEventInfo((Holder<GameEvent>)var1, (Vec3)var2);
   }
}
