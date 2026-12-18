// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier;

import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.CommandDispatcher;
import io.papermc.paper.InternalAPIBridge;
import java.util.function.Predicate;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.lifecycle.event.registrar.Registrar;

@ApiStatus.NonExtendable
public interface Commands extends Registrar
{
    default LiteralArgumentBuilder<CommandSourceStack> literal(final String literal) {
        return LiteralArgumentBuilder.literal(literal);
    }
    
    default <T> RequiredArgumentBuilder<CommandSourceStack, T> argument(final String name, final ArgumentType<T> argumentType) {
        return RequiredArgumentBuilder.argument(name, argumentType);
    }
    
    default Predicate<CommandSourceStack> restricted(final Predicate<CommandSourceStack> predicate) {
        return InternalAPIBridge.get().restricted(predicate);
    }
    
    @ApiStatus.Experimental
    CommandDispatcher<CommandSourceStack> getDispatcher();
    
    default Set<String> register(final LiteralCommandNode<CommandSourceStack> node) {
        return this.register(node, null, (Collection<String>)Collections.emptyList());
    }
    
    default Set<String> register(final LiteralCommandNode<CommandSourceStack> node, final String description) {
        return this.register(node, description, (Collection<String>)Collections.emptyList());
    }
    
    default Set<String> register(final LiteralCommandNode<CommandSourceStack> node, final Collection<String> aliases) {
        return this.register(node, null, aliases);
    }
    
    Set<String> register(final LiteralCommandNode<CommandSourceStack> p0, final String p1, final Collection<String> p2);
    
    Set<String> register(final PluginMeta p0, final LiteralCommandNode<CommandSourceStack> p1, final String p2, final Collection<String> p3);
    
    @ApiStatus.Internal
    Set<String> registerWithFlags(final PluginMeta p0, final LiteralCommandNode<CommandSourceStack> p1, final String p2, final Collection<String> p3, final Set<CommandRegistrationFlag> p4);
    
    default Set<String> register(final String label, final BasicCommand basicCommand) {
        return this.register(label, null, (Collection<String>)Collections.emptyList(), basicCommand);
    }
    
    default Set<String> register(final String label, final String description, final BasicCommand basicCommand) {
        return this.register(label, description, (Collection<String>)Collections.emptyList(), basicCommand);
    }
    
    default Set<String> register(final String label, final Collection<String> aliases, final BasicCommand basicCommand) {
        return this.register(label, null, aliases, basicCommand);
    }
    
    Set<String> register(final String p0, final String p1, final Collection<String> p2, final BasicCommand p3);
    
    Set<String> register(final PluginMeta p0, final String p1, final String p2, final Collection<String> p3, final BasicCommand p4);
}
