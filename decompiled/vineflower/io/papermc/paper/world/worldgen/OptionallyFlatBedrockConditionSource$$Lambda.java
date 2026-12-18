package io.papermc.paper.world.worldgen;

import com.mojang.datafixers.util.Function4;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.VerticalAnchor;

// $VF: synthetic class
final class OptionallyFlatBedrockConditionSource$$Lambda implements Function4 {
   private OptionallyFlatBedrockConditionSource$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new OptionallyFlatBedrockConditionSource((Identifier)var1, (VerticalAnchor)var2, (VerticalAnchor)var3, (Boolean)var4);
   }
}
