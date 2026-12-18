package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

// $VF: synthetic class
final class ButtonBlock$$Lambda implements Function {
   private final Map arg$1;
   private final VoxelShape arg$2;
   private final VoxelShape arg$3;

   private ButtonBlock$$Lambda(Map var1, VoxelShape var2, VoxelShape var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object apply(Object var1) {
      return ButtonBlock.lambda$makeShapes$3(this.arg$1, this.arg$2, this.arg$3, (BlockState)var1);
   }
}
