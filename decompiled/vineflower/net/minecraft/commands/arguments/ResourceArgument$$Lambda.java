package net.minecraft.commands.arguments;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;

// $VF: synthetic class
final class ResourceArgument$$Lambda implements Dynamic3CommandExceptionType.Function {
   private ResourceArgument$$Lambda() {
   }

   @Override
   public Message apply(Object var1, Object var2, Object var3) {
      return ResourceArgument.lambda$static$2(var1, var2, var3);
   }
}
