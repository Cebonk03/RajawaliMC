package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

// $VF: synthetic class
final class CrossCollisionBlock$$Lambda implements Function {
   private final VoxelShape arg$1;
   private final Map arg$2;

   private CrossCollisionBlock$$Lambda(VoxelShape var1, Map var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return CrossCollisionBlock.lambda$makeShapes$1(this.arg$1, this.arg$2, (BlockState)var1);
   }
}
