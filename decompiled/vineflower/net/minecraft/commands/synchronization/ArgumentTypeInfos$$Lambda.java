package net.minecraft.commands.synchronization;

import java.util.function.Supplier;
import net.minecraft.commands.arguments.UuidArgument;

// $VF: synthetic class
final class ArgumentTypeInfos$$Lambda implements Supplier {
   private ArgumentTypeInfos$$Lambda() {
   }

   @Override
   public Object get() {
      return UuidArgument.uuid();
   }
}
