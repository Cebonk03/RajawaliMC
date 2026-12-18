// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.permissions;

import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.tree.CommandNode;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;

record PermissionProviderCheck<T extends PermissionSetSupplier>(PermissionCheck test, AtomicReference<CommandNode<CommandSourceStack>> vanillaNode) implements Predicate<T> {
    public PermissionProviderCheck(final PermissionCheck test) {
        this(test, (AtomicReference)new AtomicReference(null));
    }
    
    @Override
    public boolean test(final T permissionsSupplier) {
        final CommandNode<CommandSourceStack> currentCommand = this.vanillaNode.get();
        if (currentCommand != null && permissionsSupplier instanceof CommandSourceStack) {
            final CommandSourceStack commandSourceStack = (CommandSourceStack)permissionsSupplier;
            final PermissionCheck test = this.test;
            if (test instanceof final PermissionCheck.Require req) {
                return commandSourceStack.hasPermission(req.permission(), VanillaCommandWrapper.getPermission(currentCommand));
            }
        }
        return this.test.check(permissionsSupplier.permissions());
    }
}
