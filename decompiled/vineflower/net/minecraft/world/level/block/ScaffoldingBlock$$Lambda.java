package net.minecraft.world.level.block;

import java.util.function.BinaryOperator;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// $VF: synthetic class
final class ScaffoldingBlock$$Lambda implements BinaryOperator {
   private ScaffoldingBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return Shapes.or((VoxelShape)var1, (VoxelShape)var2);
   }
}
