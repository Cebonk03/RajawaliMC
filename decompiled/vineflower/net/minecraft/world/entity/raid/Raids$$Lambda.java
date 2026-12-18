package net.minecraft.world.entity.raid;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.function.Function;

// $VF: synthetic class
final class Raids$$Lambda implements Function {
   private Raids$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return Raids.RaidWithId.from((Int2ObjectMap.Entry<Raid>)var1);
   }
}
