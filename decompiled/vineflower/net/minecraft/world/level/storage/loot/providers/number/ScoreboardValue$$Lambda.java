package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.storage.loot.providers.score.ScoreboardNameProvider;

// $VF: synthetic class
final class ScoreboardValue$$Lambda implements Function3 {
   private ScoreboardValue$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ScoreboardValue((ScoreboardNameProvider)var1, (String)var2, (Float)var3);
   }
}
