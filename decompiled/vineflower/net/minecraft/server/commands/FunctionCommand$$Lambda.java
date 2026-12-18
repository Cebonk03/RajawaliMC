package net.minecraft.server.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import java.util.function.Function;
import net.minecraft.server.commands.data.DataCommands;

// $VF: synthetic class
final class FunctionCommand$$Lambda implements Function {
   private final DataCommands.DataProvider arg$1;

   private FunctionCommand$$Lambda(DataCommands.DataProvider var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return FunctionCommand.lambda$register$4(this.arg$1, (ArgumentBuilder)var1);
   }
}
