/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.InternalAPIBridge;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandRegistrationFlag;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.lifecycle.event.registrar.Registrar;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.function.Predicate;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public interface Commands
extends Registrar {
    public static LiteralArgumentBuilder<CommandSourceStack> literal(String literal) {
        return LiteralArgumentBuilder.literal(literal);
    }

    public static <T> RequiredArgumentBuilder<CommandSourceStack, T> argument(String name, ArgumentType<T> argumentType) {
        return RequiredArgumentBuilder.argument(name, argumentType);
    }

    public static Predicate<CommandSourceStack> restricted(Predicate<CommandSourceStack> predicate) {
        return InternalAPIBridge.get().restricted(predicate);
    }

    @ApiStatus.Experimental
    public CommandDispatcher<CommandSourceStack> getDispatcher();

    default public @Unmodifiable Set<String> register(LiteralCommandNode<CommandSourceStack> node) {
        return this.register(node, null, Collections.emptyList());
    }

    default public @Unmodifiable Set<String> register(LiteralCommandNode<CommandSourceStack> node, @Nullable String description) {
        return this.register(node, description, Collections.emptyList());
    }

    default public @Unmodifiable Set<String> register(LiteralCommandNode<CommandSourceStack> node, Collection<String> aliases) {
        return this.register(node, null, aliases);
    }

    public @Unmodifiable Set<String> register(LiteralCommandNode<CommandSourceStack> var1, @Nullable String var2, Collection<String> var3);

    public @Unmodifiable Set<String> register(PluginMeta var1, LiteralCommandNode<CommandSourceStack> var2, @Nullable String var3, Collection<String> var4);

    @ApiStatus.Internal
    public @Unmodifiable Set<String> registerWithFlags(PluginMeta var1, LiteralCommandNode<CommandSourceStack> var2, @Nullable String var3, Collection<String> var4, Set<CommandRegistrationFlag> var5);

    default public @Unmodifiable Set<String> register(String label, BasicCommand basicCommand) {
        return this.register(label, null, Collections.emptyList(), basicCommand);
    }

    default public @Unmodifiable Set<String> register(String label, @Nullable String description, BasicCommand basicCommand) {
        return this.register(label, description, Collections.emptyList(), basicCommand);
    }

    default public @Unmodifiable Set<String> register(String label, Collection<String> aliases, BasicCommand basicCommand) {
        return this.register(label, null, aliases, basicCommand);
    }

    public @Unmodifiable Set<String> register(String var1, @Nullable String var2, Collection<String> var3, BasicCommand var4);

    public @Unmodifiable Set<String> register(PluginMeta var1, String var2, @Nullable String var3, Collection<String> var4, BasicCommand var5);
}

