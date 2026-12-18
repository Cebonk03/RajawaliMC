package net.minecraft.commands.arguments;

import java.util.function.Supplier;
import net.minecraft.world.level.block.Mirror;

// $VF: synthetic class
final class TemplateMirrorArgument$$Lambda implements Supplier {
   private TemplateMirrorArgument$$Lambda() {
   }

   @Override
   public Object get() {
      return Mirror.values();
   }
}
