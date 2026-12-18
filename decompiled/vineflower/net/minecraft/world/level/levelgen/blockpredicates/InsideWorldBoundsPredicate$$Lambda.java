package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.Function;
import net.minecraft.core.Vec3i;

// $VF: synthetic class
final class InsideWorldBoundsPredicate$$Lambda implements Function {
   private InsideWorldBoundsPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new InsideWorldBoundsPredicate((Vec3i)var1);
   }
}
