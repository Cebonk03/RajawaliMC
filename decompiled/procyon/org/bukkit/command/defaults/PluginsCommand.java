// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command.defaults;

import org.bukkit.plugin.Plugin;
import org.bukkit.ChatColor;
import org.bukkit.Bukkit;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import java.util.Arrays;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public class PluginsCommand extends BukkitCommand
{
    public PluginsCommand(@NotNull final String name) {
        super(name);
        this.description = "Gets a list of plugins running on the server";
        this.usageMessage = "/plugins";
        this.setPermission("bukkit.command.plugins");
        this.setAliases(Arrays.asList("pl"));
    }
    
    @Override
    public boolean execute(@NotNull final CommandSender sender, @NotNull final String currentAlias, @NotNull final String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        sender.sendMessage("Plugins " + this.getPluginList());
        return true;
    }
    
    @NotNull
    @Override
    public List<String> tabComplete(@NotNull final CommandSender sender, @NotNull final String alias, @NotNull final String[] args) throws IllegalArgumentException {
        return Collections.emptyList();
    }
    
    @NotNull
    private String getPluginList() {
        final StringBuilder pluginList = new StringBuilder();
        final Plugin[] plugins2;
        final Plugin[] plugins = plugins2 = Bukkit.getPluginManager().getPlugins();
        for (final Plugin plugin : plugins2) {
            if (pluginList.length() > 0) {
                pluginList.append(ChatColor.WHITE);
                pluginList.append(", ");
            }
            pluginList.append(plugin.isEnabled() ? ChatColor.GREEN : ChatColor.RED);
            pluginList.append(plugin.getDescription().getName());
            if (plugin.getDescription().getProvides().size() > 0) {
                pluginList.append(" (").append(String.join(", ", plugin.getDescription().getProvides())).append(")");
            }
        }
        return "(" + plugins.length + "): " + pluginList.toString();
    }
}
