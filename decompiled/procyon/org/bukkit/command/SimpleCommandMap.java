// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import java.util.Collection;
import com.destroystokyo.paper.exception.ServerTabCompleteException;
import gg.hoplite.silvera.event.command.PreTabCompleteDispatchEvent;
import java.util.Comparator;
import java.util.Collections;
import org.bukkit.util.StringUtil;
import gg.hoplite.silvera.event.command.PreCommandSuggestionEvent;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;
import co.aikar.timings.Timing;
import org.bukkit.event.Event;
import com.destroystokyo.paper.exception.ServerException;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerCommandException;
import java.util.Arrays;
import gg.hoplite.silvera.event.command.PreCommandDispatchEvent;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.command.defaults.BukkitCommand;
import java.util.Locale;
import co.aikar.timings.TimingsManager;
import java.util.Iterator;
import java.util.List;
import org.bukkit.command.defaults.HelpCommand;
import co.aikar.timings.TimingsCommand;
import org.bukkit.command.defaults.ReloadCommand;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Server;
import java.util.Map;

public class SimpleCommandMap implements CommandMap
{
    protected final Map<String, Command> knownCommands;
    private final Server server;
    
    @ApiStatus.Internal
    public SimpleCommandMap(@NotNull final Server server, final Map<String, Command> backing) {
        this.knownCommands = backing;
        this.server = server;
        this.setDefaultCommands();
    }
    
    private void setDefaultCommands() {
        final ReloadCommand reload = new ReloadCommand("reload");
        this.knownCommands.put("bukkit:reload", reload);
        this.knownCommands.put("bukkit:rl", reload);
        this.register("bukkit", new TimingsCommand("timings"));
    }
    
    public void setFallbackCommands() {
        this.register("bukkit", new HelpCommand());
    }
    
    @Override
    public void registerAll(@NotNull final String fallbackPrefix, @NotNull final List<Command> commands) {
        if (commands != null) {
            for (final Command c : commands) {
                this.register(fallbackPrefix, c);
            }
        }
    }
    
    @Override
    public boolean register(@NotNull final String fallbackPrefix, @NotNull final Command command) {
        return this.register(command.getName(), fallbackPrefix, command);
    }
    
    @Override
    public boolean register(@NotNull String label, @NotNull String fallbackPrefix, @NotNull final Command command) {
        command.timings = TimingsManager.getCommandTiming(fallbackPrefix, command);
        label = label.toLowerCase(Locale.ROOT).trim();
        fallbackPrefix = fallbackPrefix.toLowerCase(Locale.ROOT).trim();
        final boolean registered = this.register(label, command, false, fallbackPrefix);
        final Iterator<String> iterator = command.getAliases().iterator();
        while (iterator.hasNext()) {
            if (!this.register(iterator.next(), command, true, fallbackPrefix)) {
                iterator.remove();
            }
        }
        if (!registered) {
            command.setLabel(fallbackPrefix + ":" + label);
        }
        command.register(this);
        return registered;
    }
    
    private synchronized boolean register(@NotNull final String label, @NotNull final Command command, final boolean isAlias, @NotNull final String fallbackPrefix) {
        this.knownCommands.put(fallbackPrefix + ":" + label, command);
        final Command known = this.knownCommands.get(label);
        if ((command instanceof BukkitCommand || isAlias) && known != null && !known.canBeOverriden()) {
            return false;
        }
        final boolean registered = true;
        final Command conflict = this.knownCommands.get(label);
        if (conflict != null && conflict.getLabel().equals(label) && !conflict.canBeOverriden()) {
            return false;
        }
        if (!isAlias) {
            command.setLabel(label);
        }
        this.knownCommands.put(label, command);
        return registered;
    }
    
    @Override
    public boolean dispatch(@NotNull final CommandSender sender, @NotNull final String commandLine) throws CommandException {
        final String[] args = StringUtils.split(commandLine, ' ');
        if (args.length == 0) {
            return false;
        }
        final String sentCommandLabel = args[0].toLowerCase(Locale.ROOT);
        final Command target = this.getCommand(sentCommandLabel);
        if (PreCommandDispatchEvent.getHandlerList().getRegisteredListeners().length > 0 && !new PreCommandDispatchEvent(sender, sentCommandLabel, target).callEvent()) {
            return false;
        }
        if (target == null) {
            return false;
        }
        if (target.timings == null) {
            target.timings = TimingsManager.getCommandTiming(null, target);
        }
        try (final Timing ignored = target.timings.startTiming()) {
            target.execute(sender, sentCommandLabel, Arrays.copyOfRange(args, 1, args.length));
        }
        catch (final CommandException ex) {
            this.server.getPluginManager().callEvent(new ServerExceptionEvent(new ServerCommandException(ex, target, sender, args)));
            throw ex;
        }
        catch (final Throwable ex2) {
            final String msg = "Unhandled exception executing '" + commandLine + "' in " + String.valueOf(target);
            this.server.getPluginManager().callEvent(new ServerExceptionEvent(new ServerCommandException(ex2, target, sender, args)));
            throw new CommandException(msg, ex2);
        }
        return true;
    }
    
    @Override
    public synchronized void clearCommands() {
        for (final Map.Entry<String, Command> entry : this.knownCommands.entrySet()) {
            entry.getValue().unregister(this);
        }
        this.knownCommands.clear();
        this.setDefaultCommands();
    }
    
    @Nullable
    @Override
    public Command getCommand(@NotNull final String name) {
        final Command target = this.knownCommands.get(name.toLowerCase(Locale.ROOT));
        return target;
    }
    
    @Nullable
    @Override
    public List<String> tabComplete(@NotNull final CommandSender sender, @NotNull final String cmdLine) {
        return this.tabComplete(sender, cmdLine, null);
    }
    
    @Nullable
    @Override
    public List<String> tabComplete(@NotNull final CommandSender sender, @NotNull final String cmdLine, @Nullable final Location location) {
        Preconditions.checkArgument(sender != null, (Object)"Sender cannot be null");
        Preconditions.checkArgument(cmdLine != null, (Object)"Command line cannot null");
        final int spaceIndex = cmdLine.indexOf(32);
        if (spaceIndex == -1) {
            final ArrayList<String> completions = new ArrayList<String>();
            final Map<String, Command> knownCommands = this.knownCommands;
            final String prefix = (sender instanceof Player) ? "/" : "";
            if (PreCommandSuggestionEvent.getHandlerList().getRegisteredListeners().length > 0) {
                new PreCommandSuggestionEvent(knownCommands).callEvent();
            }
            for (Map.Entry<String, Command> commandEntry : knownCommands.entrySet()) {
                final Command command = commandEntry.getValue();
                if (!command.testPermissionSilent(sender)) {
                    continue;
                }
                final String name = commandEntry.getKey();
                if (!StringUtil.startsWithIgnoreCase(name, cmdLine)) {
                    continue;
                }
                completions.add(prefix + name);
            }
            Collections.sort(completions, String.CASE_INSENSITIVE_ORDER);
            return completions;
        }
        final String commandName = cmdLine.substring(0, spaceIndex);
        final Command target = this.getCommand(commandName);
        if (PreTabCompleteDispatchEvent.getHandlerList().getRegisteredListeners().length > 0 && !new PreTabCompleteDispatchEvent(sender, commandName, target).callEvent()) {
            return null;
        }
        if (target == null) {
            return null;
        }
        if (!target.testPermissionSilent(sender)) {
            return null;
        }
        final String[] args = cmdLine.substring(spaceIndex + 1, cmdLine.length()).split(" ", -1);
        try {
            return target.tabComplete(sender, commandName, args, location);
        }
        catch (final CommandException ex) {
            throw ex;
        }
        catch (final Throwable ex2) {
            final String msg = "Unhandled exception executing tab-completer for '" + cmdLine + "' in " + String.valueOf(target);
            this.server.getPluginManager().callEvent(new ServerExceptionEvent(new ServerTabCompleteException(msg, ex2, target, sender, args)));
            throw new CommandException(msg, ex2);
        }
    }
    
    @NotNull
    public Collection<Command> getCommands() {
        return Collections.unmodifiableCollection((Collection<? extends Command>)this.knownCommands.values());
    }
    
    public void registerServerAliases() {
        final Map<String, String[]> values = this.server.getCommandAliases();
        for (Map.Entry<String, String[]> entry : values.entrySet()) {
            final String alias = entry.getKey();
            if (alias.contains(" ")) {
                this.server.getLogger().warning("Could not register alias " + alias + " because it contains illegal characters");
            }
            else {
                final String[] commandStrings = entry.getValue();
                final List<String> targets = new ArrayList<String>();
                final StringBuilder bad = new StringBuilder();
                for (final String commandString : commandStrings) {
                    final String[] commandArgs = commandString.split(" ");
                    final Command command = this.getCommand(commandArgs[0]);
                    if (command == null) {
                        if (bad.length() > 0) {
                            bad.append(", ");
                        }
                        bad.append(commandString);
                    }
                    else {
                        targets.add(commandString);
                    }
                }
                if (bad.length() > 0) {
                    this.server.getLogger().warning("Could not register alias " + alias + " because it contains commands that do not exist: " + String.valueOf(bad));
                }
                else if (targets.size() > 0) {
                    this.knownCommands.put(alias.toLowerCase(Locale.ROOT), new FormattedCommandAlias(alias.toLowerCase(Locale.ROOT), targets.toArray(new String[targets.size()])));
                }
                else {
                    this.knownCommands.remove(alias.toLowerCase(Locale.ROOT));
                }
            }
        }
    }
    
    @NotNull
    @Override
    public Map<String, Command> getKnownCommands() {
        return this.knownCommands;
    }
}
