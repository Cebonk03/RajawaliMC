package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class AttachedToLogsDecorator$$Lambda implements Function3 {
   private AttachedToLogsDecorator$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new AttachedToLogsDecorator((Float)var1, (BlockStateProvider)var2, (List<Direction>)var3);
   }
}
