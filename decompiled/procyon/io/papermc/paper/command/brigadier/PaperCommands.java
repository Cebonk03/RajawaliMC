// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier;

import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.function.Consumer;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import io.papermc.paper.command.brigadier.bukkit.BukkitCommandNode;
import java.util.Iterator;
import java.util.Collections;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.Objects;
import java.util.Set;
import java.util.Collection;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.google.common.base.Preconditions;
import com.mojang.brigadier.tree.RootCommandNode;
import net.minecraft.commands.CommandBuildContext;
import com.mojang.brigadier.CommandDispatcher;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.registrar.PaperRegistrar;

@NullMarked
public class PaperCommands implements Commands, PaperRegistrar<LifecycleEventOwner>
{
    public static final PaperCommands INSTANCE;
    private LifecycleEventOwner currentContext;
    private CommandDispatcher<CommandSourceStack> dispatcher;
    private CommandBuildContext buildContext;
    private boolean invalid;
    
    public PaperCommands() {
        this.invalid = false;
    }
    
    @Override
    public void setCurrentContext(final LifecycleEventOwner context) {
        this.currentContext = context;
    }
    
    public void setDispatcher(final net.minecraft.commands.Commands commands, final CommandBuildContext commandBuildContext) {
        this.invalid = false;
        this.dispatcher = new CommandDispatcher<CommandSourceStack>(new ApiMirrorRootNode(this) {
            @Override
            public CommandDispatcher<net.minecraft.commands.CommandSourceStack> getDispatcher() {
                return commands.getDispatcher();
            }
        });
        this.buildContext = commandBuildContext;
    }
    
    public void setValid() {
        this.invalid = false;
    }
    
    @Override
    public void invalidate() {
        this.invalid = true;
    }
    
    public CommandDispatcher<CommandSourceStack> getDispatcherInternal() {
        Preconditions.checkState(this.dispatcher != null, (Object)"the dispatcher hasn't been set yet");
        return this.dispatcher;
    }
    
    public CommandBuildContext getBuildContext() {
        Preconditions.checkState(this.buildContext != null, (Object)"the build context hasn't been set yet");
        return this.buildContext;
    }
    
    @Override
    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        Preconditions.checkState(!this.invalid && this.dispatcher != null, (Object)"cannot access the dispatcher in this context");
        return this.dispatcher;
    }
    
    @Override
    public Set<String> register(final LiteralCommandNode<CommandSourceStack> node, final String description, final Collection<String> aliases) {
        return this.register(Objects.requireNonNull(this.currentContext, "No lifecycle owner context is set").getPluginMeta(), node, description, aliases);
    }
    
    @Override
    public Set<String> register(final PluginMeta pluginMeta, final LiteralCommandNode<CommandSourceStack> node, final String description, final Collection<String> aliases) {
        return this.registerWithFlags(pluginMeta, node, description, aliases, Set.of());
    }
    
    @Override
    public Set<String> registerWithFlags(final PluginMeta pluginMeta, final LiteralCommandNode<CommandSourceStack> node, final String description, final Collection<String> aliases, final Set<CommandRegistrationFlag> flags) {
        return this.registerWithFlagsInternal(pluginMeta, pluginMeta.namespace(), null, node, description, aliases, flags);
    }
    
    public Set<String> registerWithFlagsInternal(final PluginMeta pluginMeta, final String namespace, final String helpNamespaceOverride, final LiteralCommandNode<CommandSourceStack> node, final String description, final Collection<String> aliases, final Set<CommandRegistrationFlag> flags) {
        final APICommandMeta meta = new APICommandMeta(pluginMeta, description, List.of(), helpNamespaceOverride);
        final String literal = node.getLiteral();
        final LiteralCommandNode<CommandSourceStack> pluginLiteral = PaperBrigadier.copyLiteral(namespace + ":" + literal, node);
        final Set<String> registeredLabels = new HashSet<String>(aliases.size() * 2 + 2);
        if (this.registerIntoDispatcher(pluginLiteral, true)) {
            registeredLabels.add(pluginLiteral.getLiteral());
        }
        if (this.registerIntoDispatcher(node, true)) {
            registeredLabels.add(literal);
        }
        final List<String> registeredAliases = new ArrayList<String>(aliases.size() * 2);
        for (String alias : aliases) {
            if (this.registerCopy(alias, pluginLiteral, meta)) {
                registeredAliases.add(alias);
            }
            if (this.registerCopy(namespace + ":" + alias, pluginLiteral, meta)) {
                registeredAliases.add(namespace + ":" + alias);
            }
        }
        pluginLiteral.apiCommandMeta = meta.withAliases(registeredAliases);
        node.apiCommandMeta = pluginLiteral.apiCommandMeta;
        registeredLabels.addAll(registeredAliases);
        return registeredLabels.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet((Set<? extends String>)registeredLabels);
    }
    
    private boolean registerCopy(final String aliasLiteral, final LiteralCommandNode<CommandSourceStack> redirectTo, final APICommandMeta meta) {
        final LiteralCommandNode<CommandSourceStack> node = PaperBrigadier.copyLiteral(aliasLiteral, redirectTo);
        node.apiCommandMeta = meta;
        return this.registerIntoDispatcher(node, false);
    }
    
    private boolean registerIntoDispatcher(final LiteralCommandNode<CommandSourceStack> node, boolean override) {
        final CommandNode<CommandSourceStack> existingChild = this.getDispatcher().getRoot().getChild(node.getLiteral());
        if (existingChild != null && existingChild.apiCommandMeta == null && !(existingChild instanceof BukkitCommandNode)) {
            override = true;
        }
        if (existingChild == null || override) {
            if (override) {
                this.getDispatcher().getRoot().removeCommand(node.getLiteral());
            }
            this.getDispatcher().getRoot().addChild(node);
            return true;
        }
        return false;
    }
    
    @Override
    public Set<String> register(final String label, final String description, final Collection<String> aliases, final BasicCommand basicCommand) {
        return this.register(Objects.requireNonNull(this.currentContext, "No lifecycle owner context is set").getPluginMeta(), label, description, aliases, basicCommand);
    }
    
    @Override
    public Set<String> register(final PluginMeta pluginMeta, final String label, final String description, final Collection<String> aliases, final BasicCommand basicCommand) {
        final LiteralArgumentBuilder<CommandSourceStack> builder = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal(label).requires(stack -> basicCommand.canUse(stack.getSender())).then(Commands.argument("args", (ArgumentType<Object>)StringArgumentType.greedyString()).suggests((context, suggestionsBuilder) -> {
            String[] args = StringUtils.split(suggestionsBuilder.getRemaining());
            if (suggestionsBuilder.getRemaining().endsWith(" ")) {
                args = ArrayUtils.add(args, "");
            }
            final SuggestionsBuilder offsetSuggestionsBuilder = suggestionsBuilder.createOffset(suggestionsBuilder.getInput().lastIndexOf(32) + 1);
            final Collection<String> suggest;
            final Collection<String> suggestions = suggest = basicCommand.suggest(context.getSource(), args);
            final SuggestionsBuilder obj;
            Objects.requireNonNull(obj);
            suggest.forEach(obj::suggest);
            return offsetSuggestionsBuilder.buildFuture();
        }).executes(stack -> {
            basicCommand.execute(stack.getSource(), StringUtils.split(stack.getArgument("args", String.class), ' '));
            return 1;
        })).executes(stack -> {
            basicCommand.execute(stack.getSource(), new String[0]);
            return 1;
        });
        return this.register(pluginMeta, builder.build(), description, aliases);
    }
    
    static {
        INSTANCE = new PaperCommands();
    }
}
