package net.minecraft.commands.arguments;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;

// $VF: synthetic class
final class ResourceOrTagArgument$$Lambda implements Dynamic3CommandExceptionType.Function {
   private ResourceOrTagArgument$$Lambda() {
   }

   @Override
   public Message apply(Object var1, Object var2, Object var3) {
      return ResourceOrTagArgument.lambda$static$1(var1, var2, var3);
   }
}
