// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command.defaults;

import net.kyori.adventure.text.ComponentBuilder;
import java.io.BufferedReader;
import java.io.IOException;
import com.google.gson.JsonSyntaxException;
import java.io.Reader;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.common.io.Resources;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.TextDecoration;
import com.google.common.collect.ImmutableList;
import org.bukkit.util.StringUtil;
import java.util.ArrayList;
import com.google.common.base.Preconditions;
import java.util.List;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.ChatColor;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.plugin.Plugin;
import java.util.Locale;
import java.util.Arrays;
import java.util.HashSet;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import java.util.Set;
import net.kyori.adventure.text.Component;
import java.util.concurrent.locks.ReentrantLock;
import com.destroystokyo.paper.util.VersionFetcher;

@Deprecated(forRemoval = true)
public class VersionCommand extends BukkitCommand
{
    private VersionFetcher versionFetcher;
    private final ReentrantLock versionLock;
    private boolean hasVersion;
    private Component versionMessage;
    private final Set<CommandSender> versionWaiters;
    private boolean versionTaskStarted;
    private long lastCheck;
    
    private VersionFetcher getVersionFetcher() {
        if (this.versionFetcher == null) {
            this.versionFetcher = Bukkit.getUnsafe().getVersionFetcher();
        }
        return this.versionFetcher;
    }
    
    public VersionCommand(@NotNull final String name) {
        super(name);
        this.versionLock = new ReentrantLock();
        this.hasVersion = false;
        this.versionMessage = null;
        this.versionWaiters = new HashSet<CommandSender>();
        this.versionTaskStarted = false;
        this.lastCheck = 0L;
        this.description = "Gets the version of this server including any plugins in use";
        this.usageMessage = "/version [plugin name]";
        this.setPermission("bukkit.command.version");
        this.setAliases(Arrays.asList("ver", "about"));
    }
    
    @Override
    public boolean execute(@NotNull final CommandSender sender, @NotNull final String currentAlias, @NotNull final String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        if (args.length == 0) {
            this.sendVersion(sender);
        }
        else {
            final StringBuilder name = new StringBuilder();
            for (final String arg : args) {
                if (name.length() > 0) {
                    name.append(' ');
                }
                name.append(arg);
            }
            String pluginName = name.toString();
            final Plugin exactPlugin = Bukkit.getPluginManager().getPlugin(pluginName);
            if (exactPlugin != null) {
                this.describeToSender(exactPlugin, sender);
                return true;
            }
            boolean found = false;
            pluginName = pluginName.toLowerCase(Locale.ROOT);
            for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
                if (plugin.getName().toLowerCase(Locale.ROOT).contains(pluginName)) {
                    this.describeToSender(plugin, sender);
                    found = true;
                }
            }
            if (!found) {
                sender.sendMessage("This server is not running any plugin by that name.");
                sender.sendMessage("Use /plugins to get a list of plugins.");
            }
        }
        return true;
    }
    
    private void describeToSender(@NotNull final Plugin plugin, @NotNull final CommandSender sender) {
        final PluginDescriptionFile desc = plugin.getDescription();
        sender.sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text(desc.getName(), NamedTextColor.GREEN))).append(Component.text(" version "))).append(Component.text(desc.getVersion(), NamedTextColor.GREEN).hoverEvent((HoverEventSource<?>)Component.text("Click to copy to clipboard", NamedTextColor.WHITE)).clickEvent(ClickEvent.copyToClipboard(desc.getVersion()))));
        if (desc.getDescription() != null) {
            sender.sendMessage(desc.getDescription());
        }
        if (desc.getWebsite() != null) {
            sender.sendMessage("Website: " + String.valueOf(ChatColor.GREEN) + desc.getWebsite());
        }
        if (!desc.getAuthors().isEmpty()) {
            if (desc.getAuthors().size() == 1) {
                sender.sendMessage("Author: " + this.getNameList(desc.getAuthors()));
            }
            else {
                sender.sendMessage("Authors: " + this.getNameList(desc.getAuthors()));
            }
        }
        if (!desc.getContributors().isEmpty()) {
            sender.sendMessage("Contributors: " + this.getNameList(desc.getContributors()));
        }
    }
    
    @NotNull
    private String getNameList(@NotNull final List<String> names) {
        final StringBuilder result = new StringBuilder();
        for (int i = 0; i < names.size(); ++i) {
            if (result.length() > 0) {
                result.append(ChatColor.WHITE);
                if (i < names.size() - 1) {
                    result.append(", ");
                }
                else {
                    result.append(" and ");
                }
            }
            result.append(ChatColor.GREEN);
            result.append(names.get(i));
        }
        return result.toString();
    }
    
    @NotNull
    @Override
    public List<String> tabComplete(@NotNull final CommandSender sender, @NotNull final String alias, @NotNull final String[] args) {
        Preconditions.checkArgument(sender != null, (Object)"Sender cannot be null");
        Preconditions.checkArgument(args != null, (Object)"Arguments cannot be null");
        Preconditions.checkArgument(alias != null, (Object)"Alias cannot be null");
        if (args.length == 1) {
            final List<String> completions = new ArrayList<String>();
            final String toComplete = args[0].toLowerCase(Locale.ROOT);
            for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
                if (StringUtil.startsWithIgnoreCase(plugin.getName(), toComplete)) {
                    completions.add(plugin.getName());
                }
            }
            return completions;
        }
        return (List<String>)ImmutableList.of();
    }
    
    private void sendVersion(@NotNull final CommandSender sender) {
        if (this.hasVersion) {
            if (System.currentTimeMillis() - this.lastCheck <= this.getVersionFetcher().getCacheTime()) {
                sender.sendMessage(this.versionMessage);
                return;
            }
            this.lastCheck = System.currentTimeMillis();
            this.hasVersion = false;
        }
        this.versionLock.lock();
        try {
            if (this.hasVersion) {
                sender.sendMessage(this.versionMessage);
                return;
            }
            this.versionWaiters.add(sender);
            sender.sendMessage(Component.text("Checking version, please wait...", NamedTextColor.WHITE, TextDecoration.ITALIC));
            if (!this.versionTaskStarted) {
                this.versionTaskStarted = true;
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        VersionCommand.this.obtainVersion();
                    }
                }).start();
            }
        }
        finally {
            this.versionLock.unlock();
        }
    }
    
    private void obtainVersion() {
        final String version = Bukkit.getVersion();
        if (version.startsWith("null")) {
            this.setVersionMessage(Component.text("Unknown version, custom build?", NamedTextColor.YELLOW));
            return;
        }
        this.setVersionMessage(this.getVersionFetcher().getVersionMessage(version));
    }
    
    private void setVersionMessage(@NotNull final Component msg) {
        this.lastCheck = System.currentTimeMillis();
        final Component message = Component.textOfChildren(Component.text(Bukkit.getVersionMessage(), NamedTextColor.WHITE), Component.newline(), msg);
        this.versionMessage = ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(message)).hoverEvent((HoverEventSource<?>)Component.text("Click to copy to clipboard", NamedTextColor.WHITE))).clickEvent(ClickEvent.copyToClipboard(PlainTextComponentSerializer.plainText().serialize(message)))).build();
        this.versionLock.lock();
        try {
            this.hasVersion = true;
            this.versionTaskStarted = false;
            for (final CommandSender sender : this.versionWaiters) {
                sender.sendMessage(this.versionMessage);
            }
            this.versionWaiters.clear();
        }
        finally {
            this.versionLock.unlock();
        }
    }
    
    private static int getDistance(@NotNull final String repo, @NotNull final String hash) {
        try {
            final BufferedReader reader = Resources.asCharSource(new URL("https://hub.spigotmc.org/stash/rest/api/1.0/projects/SPIGOT/repos/" + repo + "/commits?since=" + URLEncoder.encode(hash, StandardCharsets.UTF_8) + "&withCounts=true"), StandardCharsets.UTF_8).openBufferedStream();
            try {
                final JsonObject obj = new Gson().fromJson(reader, JsonObject.class);
                return obj.get("totalCount").getAsInt();
            }
            catch (final JsonSyntaxException ex) {
                ex.printStackTrace();
                return -1;
            }
            finally {
                reader.close();
            }
        }
        catch (final IOException e) {
            e.printStackTrace();
            return -1;
        }
    }
}
