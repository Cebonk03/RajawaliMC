// 
// Decompiled by Procyon v0.6.0
// 

package purpur.command;

import org.bukkit.craftbukkit.CraftServer;
import java.util.Iterator;
import org.bukkit.Bukkit;
import net.minecraft.server.level.ServerLevel;
import purpur.PurpurConfig;
import java.io.File;
import net.minecraft.server.MinecraftServer;
import org.bukkit.ChatColor;
import java.util.Collections;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.command.Command;

public class PurpurCommand extends Command
{
    public PurpurCommand(final String name) {
        super(name);
        this.description = "Purpur related commands";
        this.usageMessage = "/purpur [reload | version]";
        this.setPermission("bukkit.command.purpur");
    }
    
    @Override
    public List<String> tabComplete(final CommandSender sender, final String alias, final String[] args, final Location location) throws IllegalArgumentException {
        if (args.length == 1) {
            return Stream.of(new String[] { "reload", "version" }).filter(arg -> arg.startsWith(args[0].toLowerCase())).collect((Collector<? super String, ?, List<String>>)Collectors.toList());
        }
        return Collections.emptyList();
    }
    
    @Override
    public boolean execute(final CommandSender sender, final String commandLabel, final String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        if (args.length != 1) {
            sender.sendMessage(String.valueOf(ChatColor.RED) + "Usage: " + this.usageMessage);
            return false;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            Command.broadcastCommandMessage(sender, String.valueOf(ChatColor.RED) + "Please note that this command is not supported and may cause issues.");
            Command.broadcastCommandMessage(sender, String.valueOf(ChatColor.RED) + "If you encounter any issues please use the /stop command to restart your server.");
            final MinecraftServer console = MinecraftServer.getServer();
            PurpurConfig.init((File)console.options.valueOf("purpur-settings"));
            for (final ServerLevel level : console.getAllLevels()) {
                level.purpurConfig.init();
            }
            final CraftServer server = console.server;
            ++server.reloadCount;
            Command.broadcastCommandMessage(sender, String.valueOf(ChatColor.GREEN) + "Purpur config reload complete.");
        }
        else if (args[0].equalsIgnoreCase("version")) {
            final Command verCmd = Bukkit.getServer().getCommandMap().getCommand("version");
            if (verCmd != null) {
                return verCmd.execute(sender, commandLabel, new String[0]);
            }
        }
        return true;
    }
}
