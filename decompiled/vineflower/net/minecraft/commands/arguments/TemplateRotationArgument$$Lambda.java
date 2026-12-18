package net.minecraft.commands.arguments;

import java.util.function.Supplier;
import net.minecraft.world.level.block.Rotation;

// $VF: synthetic class
final class TemplateRotationArgument$$Lambda implements Supplier {
   private TemplateRotationArgument$$Lambda() {
   }

   @Override
   public Object get() {
      return Rotation.values();
   }
}
