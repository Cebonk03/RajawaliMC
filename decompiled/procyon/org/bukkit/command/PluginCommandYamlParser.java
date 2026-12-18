// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import java.util.Iterator;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public class PluginCommandYamlParser
{
    @NotNull
    public static List<Command> parse(@NotNull final Plugin plugin) {
        final List<Command> pluginCmds = new ArrayList<Command>();
        final Map<String, Map<String, Object>> map = plugin.getDescription().getCommands();
        if (map == null) {
            return pluginCmds;
        }
        for (Map.Entry<String, Map<String, Object>> entry : map.entrySet()) {
            if (entry.getKey().contains(":")) {
                Bukkit.getServer().getLogger().severe("Could not load command " + (String)entry.getKey() + " for plugin " + plugin.getName() + ": Illegal Characters");
            }
            else {
                final Command newCmd = new PluginCommand(entry.getKey(), plugin);
                final Object description = entry.getValue().get("description");
                final Object usage = entry.getValue().get("usage");
                final Object aliases = entry.getValue().get("aliases");
                final Object permission = entry.getValue().get("permission");
                final Object permissionMessage = entry.getValue().get("permission-message");
                if (description != null) {
                    newCmd.setDescription(description.toString());
                }
                if (usage != null) {
                    newCmd.setUsage(usage.toString());
                }
                if (aliases != null) {
                    final List<String> aliasList = new ArrayList<String>();
                    if (aliases instanceof final List list) {
                        for (Object o : list) {
                            if (o.toString().contains(":")) {
                                Bukkit.getServer().getLogger().severe("Could not load alias " + o.toString() + " for plugin " + plugin.getName() + ": Illegal Characters");
                            }
                            else {
                                aliasList.add(o.toString());
                            }
                        }
                    }
                    else if (aliases.toString().contains(":")) {
                        Bukkit.getServer().getLogger().severe("Could not load alias " + aliases.toString() + " for plugin " + plugin.getName() + ": Illegal Characters");
                    }
                    else {
                        aliasList.add(aliases.toString());
                    }
                    newCmd.setAliases(aliasList);
                }
                if (permission != null) {
                    newCmd.setPermission(permission.toString());
                }
                if (permissionMessage != null) {
                    newCmd.permissionMessage(LegacyComponentSerializer.legacySection().deserialize(permissionMessage.toString()));
                }
                pluginCmds.add(newCmd);
            }
        }
        return pluginCmds;
    }
}
