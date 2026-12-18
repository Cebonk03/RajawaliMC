package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.Block;

// $VF: synthetic class
final class BlockPredicate$$Lambda implements Function4 {
   private BlockPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new BlockPredicate(
         (Optional<HolderSet<Block>>)var1, (Optional<StatePropertiesPredicate>)var2, (Optional<NbtPredicate>)var3, (DataComponentMatchers)var4
      );
   }
}
