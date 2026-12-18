package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.datafixers.util.Function6;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class AttachedToLeavesDecorator$$Lambda implements Function6 {
   private AttachedToLeavesDecorator$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new AttachedToLeavesDecorator((Float)var1, (Integer)var2, (Integer)var3, (BlockStateProvider)var4, (Integer)var5, (List<Direction>)var6);
   }
}
