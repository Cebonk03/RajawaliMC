// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import org.jetbrains.annotations.ApiStatus;
import java.util.Set;
import org.bukkit.permissions.Permissible;
import org.bukkit.entity.minecart.CommandMinecart;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.GameRules;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.TextReplacementConfig;
import org.bukkit.Bukkit;
import java.util.Iterator;
import java.util.Comparator;
import java.util.Collections;
import org.bukkit.util.StringUtil;
import org.bukkit.entity.Player;
import com.google.common.collect.ImmutableList;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import java.util.Collection;
import java.util.ArrayList;
import org.jetbrains.annotations.NotNull;
import co.aikar.timings.Timing;
import net.kyori.adventure.text.Component;
import java.util.List;

public abstract class Command
{
    private String name;
    private String nextLabel;
    private String label;
    private List<String> aliases;
    private List<String> activeAliases;
    private CommandMap commandMap;
    protected String description;
    protected String usageMessage;
    private String permission;
    private Component permissionMessage;
    @Deprecated(forRemoval = true)
    public Timing timings;
    
    @Deprecated(forRemoval = true)
    @NotNull
    public String getTimingName() {
        return this.getName();
    }
    
    protected Command(@NotNull final String name) {
        this(name, "", "/" + name, (List<String>)new ArrayList<String>());
    }
    
    protected Command(@NotNull final String name, @NotNull final String description, @NotNull final String usageMessage, @NotNull final List<String> aliases) {
        this.name = name;
        this.nextLabel = name;
        this.label = name;
        this.description = ((description == null) ? "" : description);
        this.usageMessage = ((usageMessage == null) ? ("/" + name) : usageMessage);
        this.aliases = aliases;
        this.activeAliases = new ArrayList<String>(aliases);
    }
    
    public abstract boolean execute(@NotNull final CommandSender p0, @NotNull final String p1, @NotNull final String[] p2);
    
    @NotNull
    public List<String> tabComplete(@NotNull final CommandSender sender, @NotNull final String alias, @NotNull final String[] args) throws IllegalArgumentException {
        return this.tabComplete0(sender, alias, args, null);
    }
    
    @NotNull
    public List<String> tabComplete(@NotNull final CommandSender sender, @NotNull final String alias, @NotNull final String[] args, @Nullable final Location location) throws IllegalArgumentException {
        return this.tabComplete(sender, alias, args);
    }
    
    @NotNull
    private List<String> tabComplete0(@NotNull final CommandSender sender, @NotNull final String alias, @NotNull final String[] args, @Nullable final Location location) throws IllegalArgumentException {
        Preconditions.checkArgument(sender != null, (Object)"Sender cannot be null");
        Preconditions.checkArgument(args != null, (Object)"Arguments cannot be null");
        Preconditions.checkArgument(alias != null, (Object)"Alias cannot be null");
        if (args.length == 0 || !sender.getServer().suggestPlayerNamesWhenNullTabCompletions()) {
            return (List<String>)ImmutableList.of();
        }
        final String lastWord = args[args.length - 1];
        final Player senderPlayer = (sender instanceof Player) ? ((Player)sender) : null;
        final ArrayList<String> matchedPlayers = new ArrayList<String>();
        for (final Player player : sender.getServer().getOnlinePlayers()) {
            final String name = player.getName();
            if ((senderPlayer == null || senderPlayer.canSee(player)) && StringUtil.startsWithIgnoreCase(name, lastWord)) {
                matchedPlayers.add(name);
            }
        }
        Collections.sort(matchedPlayers, String.CASE_INSENSITIVE_ORDER);
        return matchedPlayers;
    }
    
    @NotNull
    public String getName() {
        return this.name;
    }
    
    public boolean setName(@NotNull final String name) {
        if (!this.isRegistered()) {
            this.name = ((name == null) ? "" : name);
            return true;
        }
        return false;
    }
    
    @Nullable
    public String getPermission() {
        return this.permission;
    }
    
    public void setPermission(@Nullable final String permission) {
        this.permission = permission;
    }
    
    public boolean testPermission(@NotNull final CommandSender target) {
        if (this.testPermissionSilent(target)) {
            return true;
        }
        final Component permissionMessage = (this.permissionMessage != null) ? this.permissionMessage : Bukkit.permissionMessage();
        if (!permissionMessage.equals(Component.empty())) {
            target.sendMessage(permissionMessage.replaceText((TextReplacementConfig)TextReplacementConfig.builder().matchLiteral("<permission>").replacement(this.permission).build()));
        }
        return false;
    }
    
    public boolean testPermissionSilent(@NotNull final CommandSender target) {
        if (this.permission == null || this.permission.length() == 0) {
            return true;
        }
        for (final String p : this.permission.split(";")) {
            if (target.hasPermission(p)) {
                return true;
            }
        }
        return false;
    }
    
    @NotNull
    public String getLabel() {
        return this.label;
    }
    
    public boolean setLabel(@NotNull String name) {
        if (name == null) {
            name = "";
        }
        this.nextLabel = name;
        if (!this.isRegistered()) {
            this.label = name;
            return true;
        }
        return false;
    }
    
    public boolean register(@NotNull final CommandMap commandMap) {
        if (this.allowChangesFrom(commandMap)) {
            this.commandMap = commandMap;
            return true;
        }
        return false;
    }
    
    public boolean unregister(@NotNull final CommandMap commandMap) {
        if (this.allowChangesFrom(commandMap)) {
            this.commandMap = null;
            this.activeAliases = new ArrayList<String>(this.aliases);
            this.label = this.nextLabel;
            return true;
        }
        return false;
    }
    
    private boolean allowChangesFrom(@NotNull final CommandMap commandMap) {
        return null == this.commandMap || this.commandMap == commandMap;
    }
    
    public boolean isRegistered() {
        return null != this.commandMap;
    }
    
    @NotNull
    public List<String> getAliases() {
        return this.activeAliases;
    }
    
    @Deprecated(since = "1.20.4")
    @Nullable
    public String getPermissionMessage() {
        return ((ComponentSerializer<Component, O, String>)LegacyComponentSerializer.legacySection()).serializeOrNull(this.permissionMessage);
    }
    
    @NotNull
    public String getDescription() {
        return this.description;
    }
    
    @NotNull
    public String getUsage() {
        return this.usageMessage;
    }
    
    @NotNull
    public Command setAliases(@NotNull final List<String> aliases) {
        this.aliases = aliases;
        if (!this.isRegistered()) {
            this.activeAliases = new ArrayList<String>(aliases);
        }
        return this;
    }
    
    @NotNull
    public Command setDescription(@NotNull final String description) {
        this.description = ((description == null) ? "" : description);
        return this;
    }
    
    @Deprecated(since = "1.20.4")
    @NotNull
    public Command setPermissionMessage(@Nullable final String permissionMessage) {
        this.permissionMessage = ((ComponentSerializer<I, Component, String>)LegacyComponentSerializer.legacySection()).deserializeOrNull(permissionMessage);
        return this;
    }
    
    @NotNull
    public Command setUsage(@NotNull final String usage) {
        this.usageMessage = ((usage == null) ? "" : usage);
        return this;
    }
    
    @Deprecated
    public Component permissionMessage() {
        return this.permissionMessage;
    }
    
    @Deprecated
    public void permissionMessage(final Component permissionMessage) {
        this.permissionMessage = permissionMessage;
    }
    
    public static void broadcastCommandMessage(@NotNull final CommandSender source, @NotNull final String message) {
        broadcastCommandMessage(source, message, true);
    }
    
    public static void broadcastCommandMessage(@NotNull final CommandSender source, @NotNull final String message, final boolean sendToSource) {
        broadcastCommandMessage(source, LegacyComponentSerializer.legacySection().deserialize(message), sendToSource);
    }
    
    public static void broadcastCommandMessage(@NotNull final CommandSender source, final Component message) {
        broadcastCommandMessage(source, message, true);
    }
    
    public static void broadcastCommandMessage(@NotNull final CommandSender source, final Component message, final boolean sendToSource) {
        final TextComponent.Builder result = ((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.WHITE)).decoration(TextDecoration.ITALIC, false)).append(source.name())).append(Component.text(": "))).append(message);
        if (source instanceof final BlockCommandSender blockCommandSender) {
            if (!blockCommandSender.getBlock().getWorld().getGameRuleValue(GameRules.COMMAND_BLOCK_OUTPUT)) {
                Bukkit.getConsoleSender().sendMessage(result);
                return;
            }
        }
        else if (source instanceof final CommandMinecart commandMinecart) {
            if (!commandMinecart.getWorld().getGameRuleValue(GameRules.COMMAND_BLOCK_OUTPUT)) {
                Bukkit.getConsoleSender().sendMessage(result);
                return;
            }
        }
        final Set<Permissible> users = Bukkit.getPluginManager().getPermissionSubscriptions("bukkit.broadcast.admin");
        final TextComponent.Builder colored = ((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.GRAY)).decorate(TextDecoration.ITALIC)).append(new ComponentLike[] { Component.text("["), result, Component.text("]") });
        if (sendToSource && !(source instanceof ConsoleCommandSender)) {
            source.sendMessage(message);
        }
        for (final Permissible user : users) {
            if (user instanceof CommandSender && user.hasPermission("bukkit.broadcast.admin")) {
                final CommandSender target = (CommandSender)user;
                if (target instanceof ConsoleCommandSender) {
                    target.sendMessage(result);
                }
                else {
                    if (target == source) {
                        continue;
                    }
                    target.sendMessage(colored);
                }
            }
        }
    }
    
    @Override
    public String toString() {
        return this.getClass().getName() + "(" + this.name;
    }
    
    @ApiStatus.Internal
    public boolean canBeOverriden() {
        return false;
    }
}
