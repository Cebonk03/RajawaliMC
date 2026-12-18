package net.minecraft.commands;

import com.mojang.brigadier.context.ContextChain;
import java.util.function.Consumer;
import net.minecraft.commands.execution.ExecutionContext;

// $VF: synthetic class
final class Commands$$Lambda implements Consumer {
   private final String arg$1;
   private final ContextChain arg$2;
   private final CommandSourceStack arg$3;

   private Commands$$Lambda(String var1, ContextChain var2, CommandSourceStack var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public void accept(Object var1) {
      Commands.lambda$performCommand$1(this.arg$1, this.arg$2, this.arg$3, (ExecutionContext)var1);
   }
}
