package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.Block;

// $VF: synthetic class
final class Tool$Rule$$Lambda implements Function3 {
   private Tool$Rule$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new Tool.Rule((HolderSet<Block>)var1, (Optional<Float>)var2, (Optional<Boolean>)var3);
   }
}
