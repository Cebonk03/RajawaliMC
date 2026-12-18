package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

// $VF: synthetic class
final class MatchingBlockTagPredicate$$Lambda implements BiFunction {
   private MatchingBlockTagPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new MatchingBlockTagPredicate((Vec3i)var1, (TagKey<Block>)var2);
   }
}
