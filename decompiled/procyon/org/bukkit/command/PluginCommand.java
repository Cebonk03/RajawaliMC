// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import com.google.common.base.Preconditions;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public final class PluginCommand extends Command implements PluginIdentifiableCommand
{
    private final Plugin owningPlugin;
    private CommandExecutor executor;
    private TabCompleter completer;
    
    PluginCommand(@NotNull final String name, @NotNull final Plugin owner) {
        super(name);
        this.executor = owner;
        this.owningPlugin = owner;
        this.usageMessage = "";
    }
    
    @Override
    public boolean execute(@NotNull final CommandSender sender, @NotNull final String commandLabel, @NotNull final String[] args) {
        boolean success = false;
        if (!this.owningPlugin.isEnabled()) {
            throw new CommandException("Cannot execute command '" + commandLabel + "' in plugin " + this.owningPlugin.getDescription().getFullName() + " - plugin is disabled.");
        }
        if (!this.testPermission(sender)) {
            return true;
        }
        try {
            success = this.executor.onCommand(sender, this, commandLabel, args);
        }
        catch (final Throwable ex) {
            throw new CommandException("Unhandled exception executing command '" + commandLabel + "' in plugin " + this.owningPlugin.getDescription().getFullName(), ex);
        }
        if (!success && this.usageMessage.length() > 0) {
            for (final String line : this.usageMessage.replace("<command>", commandLabel).split("\n")) {
                sender.sendMessage(line);
            }
        }
        return success;
    }
    
    public void setExecutor(@Nullable final CommandExecutor executor) {
        this.executor = ((executor == null) ? this.owningPlugin : executor);
    }
    
    @NotNull
    public CommandExecutor getExecutor() {
        return this.executor;
    }
    
    public void setTabCompleter(@Nullable final TabCompleter completer) {
        this.completer = completer;
    }
    
    @Nullable
    public TabCompleter getTabCompleter() {
        return this.completer;
    }
    
    @NotNull
    @Override
    public Plugin getPlugin() {
        return this.owningPlugin;
    }
    
    @NotNull
    @Override
    public List<String> tabComplete(@NotNull final CommandSender sender, @NotNull final String alias, @NotNull final String[] args) throws CommandException, IllegalArgumentException {
        Preconditions.checkArgument(sender != null, (Object)"Sender cannot be null");
        Preconditions.checkArgument(args != null, (Object)"Arguments cannot be null");
        Preconditions.checkArgument(alias != null, (Object)"Alias cannot be null");
        List<String> completions = null;
        try {
            if (this.completer != null) {
                completions = this.completer.onTabComplete(sender, this, alias, args);
            }
            if (completions == null && this.executor instanceof TabCompleter) {
                completions = ((TabCompleter)this.executor).onTabComplete(sender, this, alias, args);
            }
        }
        catch (final Throwable ex) {
            final StringBuilder message = new StringBuilder();
            message.append("Unhandled exception during tab completion for command '/").append(alias).append(' ');
            for (final String arg : args) {
                message.append(arg).append(' ');
            }
            message.deleteCharAt(message.length() - 1).append("' in plugin ").append(this.owningPlugin.getDescription().getFullName());
            throw new CommandException(message.toString(), ex);
        }
        if (completions == null) {
            return super.tabComplete(sender, alias, args);
        }
        return completions;
    }
    
    @Override
    public String toString() {
        final StringBuilder stringBuilder = new StringBuilder(super.toString());
        stringBuilder.deleteCharAt(stringBuilder.length() - 1);
        stringBuilder.append(", ").append(this.owningPlugin.getDescription().getFullName()).append(')');
        return stringBuilder.toString();
    }
}
