package net.minecraft.commands.arguments;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;

// $VF: synthetic class
final class ResourceSelectorArgument$$Lambda implements Dynamic2CommandExceptionType.Function {
   private ResourceSelectorArgument$$Lambda() {
   }

   @Override
   public Message apply(Object var1, Object var2) {
      return ResourceSelectorArgument.lambda$static$0(var1, var2);
   }
}
