package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

// $VF: synthetic class
final class SegmentableBlock$$Lambda implements Function {
   private final EnumProperty arg$1;
   private final IntegerProperty arg$2;
   private final Map arg$3;

   private SegmentableBlock$$Lambda(EnumProperty var1, IntegerProperty var2, Map var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object apply(Object var1) {
      return SegmentableBlock.lambda$getShapeCalculator$0(this.arg$1, this.arg$2, this.arg$3, (BlockState)var1);
   }
}
