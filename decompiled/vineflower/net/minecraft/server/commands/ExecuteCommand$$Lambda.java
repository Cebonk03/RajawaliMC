package net.minecraft.server.commands;

import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import java.util.function.Function;

// $VF: synthetic class
final class ExecuteCommand$$Lambda implements RedirectModifier {
   private final Function arg$1;

   private ExecuteCommand$$Lambda(Function var1) {
      this.arg$1 = var1;
   }

   @Override
   public Collection apply(CommandContext var1) {
      return ExecuteCommand.lambda$expandOneToManyEntityRelation$77(this.arg$1, var1);
   }
}
