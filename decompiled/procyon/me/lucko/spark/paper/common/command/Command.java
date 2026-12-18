// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.command;

import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.Component;
import me.lucko.spark.paper.common.command.sender.CommandSender;
import me.lucko.spark.paper.common.SparkPlatform;
import java.util.Collections;
import java.util.Objects;
import com.google.common.collect.ImmutableList;
import java.util.List;

public class Command
{
    private final List<String> aliases;
    private final List<ArgumentInfo> arguments;
    private final Executor executor;
    private final TabCompleter tabCompleter;
    private final boolean allowSubCommand;
    
    public static Builder builder() {
        return new Builder();
    }
    
    private Command(final List<String> aliases, final List<ArgumentInfo> arguments, final Executor executor, final TabCompleter tabCompleter, final boolean allowSubCommand) {
        this.aliases = aliases;
        this.arguments = arguments;
        this.executor = executor;
        this.tabCompleter = tabCompleter;
        this.allowSubCommand = allowSubCommand;
    }
    
    public List<String> aliases() {
        return this.aliases;
    }
    
    public List<ArgumentInfo> arguments() {
        return this.arguments;
    }
    
    public Executor executor() {
        return this.executor;
    }
    
    public TabCompleter tabCompleter() {
        return this.tabCompleter;
    }
    
    public String primaryAlias() {
        return this.aliases.get(0);
    }
    
    public boolean allowSubCommand() {
        return this.allowSubCommand;
    }
    
    public static final class Builder
    {
        private final ImmutableList.Builder<String> aliases;
        private final ImmutableList.Builder<ArgumentInfo> arguments;
        private Executor executor;
        private TabCompleter tabCompleter;
        private boolean allowSubCommand;
        
        Builder() {
            this.aliases = ImmutableList.builder();
            this.arguments = ImmutableList.builder();
            this.executor = null;
            this.tabCompleter = null;
            this.allowSubCommand = false;
        }
        
        public Builder aliases(final String... aliases) {
            this.aliases.add(aliases);
            return this;
        }
        
        public Builder argumentUsage(final String subCommandName, final String argumentName, final String parameterDescription) {
            this.arguments.add(new ArgumentInfo(subCommandName, argumentName, parameterDescription));
            return this;
        }
        
        public Builder argumentUsage(final String argumentName, final String parameterDescription) {
            this.arguments.add(new ArgumentInfo("", argumentName, parameterDescription));
            return this;
        }
        
        public Builder executor(final Executor executor) {
            this.executor = Objects.requireNonNull(executor, "executor");
            return this;
        }
        
        public Builder tabCompleter(final TabCompleter tabCompleter) {
            this.tabCompleter = Objects.requireNonNull(tabCompleter, "tabCompleter");
            return this;
        }
        
        public Builder allowSubCommand(final boolean allowSubCommand) {
            this.allowSubCommand = allowSubCommand;
            return this;
        }
        
        public Command build() {
            final List<String> aliases = this.aliases.build();
            if (aliases.isEmpty()) {
                throw new IllegalStateException("No aliases defined");
            }
            if (this.executor == null) {
                throw new IllegalStateException("No defined executor");
            }
            if (this.tabCompleter == null) {
                this.tabCompleter = TabCompleter.empty();
            }
            return new Command(aliases, this.arguments.build(), this.executor, this.tabCompleter, this.allowSubCommand, null);
        }
    }
    
    @FunctionalInterface
    public interface TabCompleter
    {
        default <S> TabCompleter empty() {
            return (platform, sender, arguments) -> Collections.emptyList();
        }
        
        List<String> completions(final SparkPlatform p0, final CommandSender p1, final List<String> p2);
    }
    
    public static final class ArgumentInfo
    {
        private final String subCommandName;
        private final String argumentName;
        private final String parameterDescription;
        
        public ArgumentInfo(final String subCommandName, final String argumentName, final String parameterDescription) {
            this.subCommandName = subCommandName;
            this.argumentName = argumentName;
            this.parameterDescription = parameterDescription;
        }
        
        public String subCommandName() {
            return this.subCommandName;
        }
        
        public String argumentName() {
            return this.argumentName;
        }
        
        public String parameterDescription() {
            return this.parameterDescription;
        }
        
        public boolean requiresParameter() {
            return this.parameterDescription != null;
        }
        
        public Component toComponent(final String padding) {
            if (this.requiresParameter()) {
                return ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content(padding)).append(Component.text("[", NamedTextColor.DARK_GRAY))).append(Component.text("--" + this.argumentName(), NamedTextColor.GRAY))).append(Component.space())).append(Component.text("<" + this.parameterDescription() + ">", NamedTextColor.DARK_GRAY))).append(Component.text("]", NamedTextColor.DARK_GRAY))).build();
            }
            return ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content(padding)).append(Component.text("[", NamedTextColor.DARK_GRAY))).append(Component.text("--" + this.argumentName(), NamedTextColor.GRAY))).append(Component.text("]", NamedTextColor.DARK_GRAY))).build();
        }
    }
    
    @FunctionalInterface
    public interface Executor
    {
        void execute(final SparkPlatform p0, final CommandSender p1, final CommandResponseHandler p2, final Arguments p3);
    }
}
