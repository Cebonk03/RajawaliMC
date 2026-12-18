package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

// $VF: synthetic class
final class WallBlock$$Lambda implements Function {
   private final VoxelShape arg$1;
   private final Map arg$2;
   private final Map arg$3;

   private WallBlock$$Lambda(VoxelShape var1, Map var2, Map var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object apply(Object var1) {
      return WallBlock.lambda$makeShapes$0(this.arg$1, this.arg$2, this.arg$3, (BlockState)var1);
   }
}
