package net.minecraft.world.level.storage.loot;

import java.util.function.Function;

// $VF: synthetic class
final class ContainerComponentManipulators$$Lambda implements Function {
   private ContainerComponentManipulators$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((ContainerComponentManipulator)var1).type();
   }
}
