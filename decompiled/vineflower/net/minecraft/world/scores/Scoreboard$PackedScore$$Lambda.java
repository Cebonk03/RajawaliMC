package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function3;

// $VF: synthetic class
final class Scoreboard$PackedScore$$Lambda implements Function3 {
   private Scoreboard$PackedScore$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new Scoreboard.PackedScore((String)var1, (String)var2, (Score.Packed)var3);
   }
}
