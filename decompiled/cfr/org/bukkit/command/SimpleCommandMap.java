/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.command;

import co.aikar.timings.Timing;
import co.aikar.timings.TimingsCommand;
import co.aikar.timings.TimingsManager;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerCommandException;
import com.destroystokyo.paper.exception.ServerTabCompleteException;
import com.google.common.base.Preconditions;
import gg.hoplite.silvera.event.command.PreCommandDispatchEvent;
import gg.hoplite.silvera.event.command.PreCommandSuggestionEvent;
import gg.hoplite.silvera.event.command.PreTabCompleteDispatchEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.FormattedCommandAlias;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.command.defaults.HelpCommand;
import org.bukkit.command.defaults.ReloadCommand;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SimpleCommandMap
implements CommandMap {
    protected final Map<String, Command> knownCommands;
    private final Server server;
    private static transient /* synthetic */ String ChmqxOFgmW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public SimpleCommandMap(@NotNull Server server, Map<String, Command> backing) {
        this.knownCommands = backing;
        this.server = server;
        this.setDefaultCommands();
    }

    private void setDefaultCommands() {
        ReloadCommand reload = new ReloadCommand("reload");
        this.knownCommands.put("bukkit:reload", reload);
        this.knownCommands.put("bukkit:rl", reload);
        this.register("bukkit", new TimingsCommand("timings"));
    }

    public void setFallbackCommands() {
        this.register("bukkit", new HelpCommand());
    }

    @Override
    public void registerAll(@NotNull String fallbackPrefix, @NotNull List<Command> commands) {
        if (commands != null) {
            for (Command c : commands) {
                this.register(fallbackPrefix, c);
            }
        }
    }

    @Override
    public boolean register(@NotNull String fallbackPrefix, @NotNull Command command) {
        return this.register(command.getName(), fallbackPrefix, command);
    }

    @Override
    public boolean register(@NotNull String label, @NotNull String fallbackPrefix, @NotNull Command command) {
        command.timings = TimingsManager.getCommandTiming(fallbackPrefix, command);
        label = label.toLowerCase(Locale.ROOT).trim();
        fallbackPrefix = fallbackPrefix.toLowerCase(Locale.ROOT).trim();
        boolean registered = this.register(label, command, false, fallbackPrefix);
        Iterator<String> iterator = command.getAliases().iterator();
        while (iterator.hasNext()) {
            if (this.register(iterator.next(), command, true, fallbackPrefix)) continue;
            iterator.remove();
        }
        if (!registered) {
            command.setLabel(fallbackPrefix + ":" + label);
        }
        command.register(this);
        return registered;
    }

    private synchronized boolean register(@NotNull String label, @NotNull Command command, boolean isAlias, @NotNull String fallbackPrefix) {
        this.knownCommands.put(fallbackPrefix + ":" + label, command);
        Command known = this.knownCommands.get(label);
        if ((command instanceof BukkitCommand || isAlias) && known != null && !known.canBeOverriden()) {
            return false;
        }
        boolean registered = true;
        Command conflict = this.knownCommands.get(label);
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
    public boolean dispatch(@NotNull CommandSender sender, @NotNull String commandLine) throws CommandException {
        String[] args = StringUtils.split(commandLine, ' ');
        if (args.length == 0) {
            return false;
        }
        String sentCommandLabel = args[0].toLowerCase(Locale.ROOT);
        Command target = this.getCommand(sentCommandLabel);
        if (PreCommandDispatchEvent.getHandlerList().getRegisteredListeners().length > 0 && !new PreCommandDispatchEvent(sender, sentCommandLabel, target).callEvent()) {
            return false;
        }
        if (target == null) {
            return false;
        }
        if (target.timings == null) {
            target.timings = TimingsManager.getCommandTiming(null, target);
        }
        try (Timing ignored = target.timings.startTiming();){
            target.execute(sender, sentCommandLabel, Arrays.copyOfRange(args, 1, args.length));
        }
        catch (CommandException ex) {
            this.server.getPluginManager().callEvent(new ServerExceptionEvent(new ServerCommandException(ex, target, sender, args)));
            throw ex;
        }
        catch (Throwable ex) {
            String msg = "Unhandled exception executing '" + commandLine + "' in " + String.valueOf(target);
            this.server.getPluginManager().callEvent(new ServerExceptionEvent(new ServerCommandException(ex, target, sender, args)));
            throw new CommandException(msg, ex);
        }
        return true;
    }

    @Override
    public synchronized void clearCommands() {
        for (Map.Entry<String, Command> entry : this.knownCommands.entrySet()) {
            entry.getValue().unregister(this);
        }
        this.knownCommands.clear();
        this.setDefaultCommands();
    }

    @Override
    @Nullable
    public Command getCommand(@NotNull String name) {
        Command target = this.knownCommands.get(name.toLowerCase(Locale.ROOT));
        return target;
    }

    @Override
    @Nullable
    public List<String> tabComplete(@NotNull CommandSender sender, @NotNull String cmdLine) {
        return this.tabComplete(sender, cmdLine, null);
    }

    @Override
    @Nullable
    public List<String> tabComplete(@NotNull CommandSender sender, @NotNull String cmdLine, @Nullable Location location) {
        Preconditions.checkArgument(sender != null, "Sender cannot be null");
        Preconditions.checkArgument(cmdLine != null, "Command line cannot null");
        int spaceIndex = cmdLine.indexOf(32);
        if (spaceIndex == -1) {
            String prefix;
            ArrayList<String> completions = new ArrayList<String>();
            Map<String, Command> knownCommands = this.knownCommands;
            String string = prefix = sender instanceof Player ? "/" : "";
            if (PreCommandSuggestionEvent.getHandlerList().getRegisteredListeners().length > 0) {
                new PreCommandSuggestionEvent(knownCommands).callEvent();
            }
            for (Map.Entry<String, Command> commandEntry : knownCommands.entrySet()) {
                String name;
                Command command = commandEntry.getValue();
                if (!command.testPermissionSilent(sender) || !StringUtil.startsWithIgnoreCase(name = commandEntry.getKey(), cmdLine)) continue;
                completions.add(prefix + name);
            }
            Collections.sort(completions, String.CASE_INSENSITIVE_ORDER);
            return completions;
        }
        String commandName = cmdLine.substring(0, spaceIndex);
        Command target = this.getCommand(commandName);
        if (PreTabCompleteDispatchEvent.getHandlerList().getRegisteredListeners().length > 0 && !new PreTabCompleteDispatchEvent(sender, commandName, target).callEvent()) {
            return null;
        }
        if (target == null) {
            return null;
        }
        if (!target.testPermissionSilent(sender)) {
            return null;
        }
        String[] args = cmdLine.substring(spaceIndex + 1, cmdLine.length()).split(" ", -1);
        try {
            return target.tabComplete(sender, commandName, args, location);
        }
        catch (CommandException ex) {
            throw ex;
        }
        catch (Throwable ex) {
            String msg = "Unhandled exception executing tab-completer for '" + cmdLine + "' in " + String.valueOf(target);
            this.server.getPluginManager().callEvent(new ServerExceptionEvent(new ServerTabCompleteException(msg, ex, target, sender, args)));
            throw new CommandException(msg, ex);
        }
    }

    @NotNull
    public Collection<Command> getCommands() {
        return Collections.unmodifiableCollection(this.knownCommands.values());
    }

    public void registerServerAliases() {
        Map<String, String[]> values = this.server.getCommandAliases();
        for (Map.Entry<String, String[]> entry : values.entrySet()) {
            String alias = entry.getKey();
            if (alias.contains(" ")) {
                this.server.getLogger().warning("Could not register alias " + alias + " because it contains illegal characters");
                continue;
            }
            String[] commandStrings = entry.getValue();
            ArrayList<String> targets = new ArrayList<String>();
            StringBuilder bad = new StringBuilder();
            for (String commandString : commandStrings) {
                String[] commandArgs = commandString.split(" ");
                Command command = this.getCommand(commandArgs[0]);
                if (command == null) {
                    if (bad.length() > 0) {
                        bad.append(", ");
                    }
                    bad.append(commandString);
                    continue;
                }
                targets.add(commandString);
            }
            if (bad.length() > 0) {
                this.server.getLogger().warning("Could not register alias " + alias + " because it contains commands that do not exist: " + String.valueOf(bad));
                continue;
            }
            if (targets.size() > 0) {
                this.knownCommands.put(alias.toLowerCase(Locale.ROOT), new FormattedCommandAlias(alias.toLowerCase(Locale.ROOT), targets.toArray(new String[targets.size()])));
                continue;
            }
            this.knownCommands.remove(alias.toLowerCase(Locale.ROOT));
        }
    }

    @Override
    @NotNull
    public Map<String, Command> getKnownCommands() {
        return this.knownCommands;
    }
}

