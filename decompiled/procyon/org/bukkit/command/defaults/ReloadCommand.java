// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command.defaults;

import com.google.common.collect.Lists;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import java.util.Arrays;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

public class ReloadCommand extends BukkitCommand
{
    @ApiStatus.Internal
    public static final String RELOADING_DISABLED_MESSAGE = "A lifecycle event handler has been registered which makes reloading plugins not possible";
    
    public ReloadCommand(@NotNull final String name) {
        super(name);
        this.description = "Reloads the server configuration and plugins";
        this.usageMessage = "/reload [permissions|commands|confirm]";
        this.setPermission("bukkit.command.reload");
        this.setAliases(Arrays.asList("rl"));
    }
    
    @Override
    public boolean execute(@NotNull final CommandSender sender, @NotNull final String currentAlias, @NotNull final String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        boolean confirmed = System.getProperty("LetMeReload") != null;
        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("permissions")) {
                Bukkit.getServer().reloadPermissions();
                Command.broadcastCommandMessage(sender, Component.text("Permissions successfully reloaded.", NamedTextColor.GREEN));
                return true;
            }
            if ("commands".equalsIgnoreCase(args[0])) {
                if (Bukkit.getServer().reloadCommandAliases()) {
                    Command.broadcastCommandMessage(sender, Component.text("Command aliases successfully reloaded.", NamedTextColor.GREEN));
                }
                else {
                    Command.broadcastCommandMessage(sender, Component.text("An error occurred while trying to reload command aliases.", NamedTextColor.RED));
                }
                return true;
            }
            if (!"confirm".equalsIgnoreCase(args[0])) {
                Command.broadcastCommandMessage(sender, Component.text("Usage: " + this.usageMessage, (TextColor)NamedTextColor.RED));
                return true;
            }
            confirmed = true;
        }
        if (!confirmed) {
            Command.broadcastCommandMessage(sender, Component.text("Are you sure you wish to reload your server? This command will be removed soon. Doing so may cause bugs and memory leaks. It is recommended to restart instead of using /bukkit:reload. To confirm, please type ", NamedTextColor.RED).append(Component.text("/bukkit:reload confirm", NamedTextColor.YELLOW)));
            return true;
        }
        Command.broadcastCommandMessage(sender, String.valueOf(ChatColor.RED) + "Please note that this command is not supported, may cause issues when using some plugins, and will be removed soon.");
        Command.broadcastCommandMessage(sender, String.valueOf(ChatColor.RED) + "If you encounter any issues please use the /stop command to restart your server.");
        try {
            Bukkit.reload();
        }
        catch (final IllegalStateException ex) {
            if (ex.getMessage().equals("A lifecycle event handler has been registered which makes reloading plugins not possible")) {
                Command.broadcastCommandMessage(sender, String.valueOf(ChatColor.RED) + "A lifecycle event handler has been registered which makes reloading plugins not possible");
                return true;
            }
        }
        Command.broadcastCommandMessage(sender, String.valueOf(ChatColor.GREEN) + "Reload complete.");
        return true;
    }
    
    @NotNull
    @Override
    public List<String> tabComplete(@NotNull final CommandSender sender, @NotNull final String alias, @NotNull final String[] args) throws IllegalArgumentException {
        return Lists.newArrayList("permissions", "commands");
    }
}
