package io.papermc.paper.command.brigadier.bukkit;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.function.Predicate;
import org.bukkit.command.Command;

// $VF: synthetic class
final class BukkitCommandNode$$Lambda implements Predicate {
   private final Command arg$1;

   private BukkitCommandNode$$Lambda(Command var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return BukkitCommandNode.lambda$new$0(this.arg$1, (CommandSourceStack)var1);
   }
}
