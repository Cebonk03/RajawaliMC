package net.minecraft.server.permissions;

import com.mojang.brigadier.tree.CommandNode;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;

public record PermissionProviderCheck<T extends PermissionSetSupplier>(PermissionCheck test, AtomicReference<CommandNode<CommandSourceStack>> vanillaNode)
   implements Predicate<T> {
   public PermissionProviderCheck(PermissionCheck test) {
      this(test, new AtomicReference<>(null));
   }

   public boolean test(T permissionsSupplier) {
      CommandNode<CommandSourceStack> currentCommand = this.vanillaNode.get();
      return currentCommand != null && permissionsSupplier instanceof CommandSourceStack commandSourceStack && this.test instanceof PermissionCheck.Require req
         ? commandSourceStack.hasPermission(req.permission(), VanillaCommandWrapper.getPermission(currentCommand))
         : this.test.check(permissionsSupplier.permissions());
   }
}
