// 
// Decompiled by Procyon v0.6.0
// 

package org.spigotmc;

import net.kyori.adventure.text.ComponentBuilder;
import org.bukkit.craftbukkit.CraftServer;
import java.util.Iterator;
import net.minecraft.server.level.ServerLevel;
import java.io.File;
import net.minecraft.server.MinecraftServer;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.Command;

public class SpigotCommand extends Command
{
    public SpigotCommand(final String name) {
        super(name);
        this.description = "Spigot related commands";
        this.usageMessage = "/spigot reload";
        this.setPermission("bukkit.command.spigot");
    }
    
    @Override
    public boolean execute(final CommandSender sender, final String commandLabel, final String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        if (args.length != 1 || !args[0].equals("reload")) {
            sender.sendMessage(Component.text("Usage: " + this.usageMessage, (TextColor)NamedTextColor.RED));
            return false;
        }
        Command.broadcastCommandMessage(sender, ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.RED)).append(Component.text("Please note that this command is not supported and may cause issues."))).appendNewline()).append(Component.text("If you encounter any issues please use the /stop command to restart your server."))).build());
        final MinecraftServer console = MinecraftServer.getServer();
        SpigotConfig.init((File)console.options.valueOf("spigot-settings"));
        for (final ServerLevel world : console.getAllLevels()) {
            world.spigotConfig.init();
        }
        final CraftServer server = console.server;
        ++server.reloadCount;
        Command.broadcastCommandMessage(sender, Component.text("Reload complete.", NamedTextColor.GREEN));
        return true;
    }
}
