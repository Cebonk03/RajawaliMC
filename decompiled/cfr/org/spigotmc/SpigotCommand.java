/*
 * Decompiled with CFR 0.152.
 */
package org.spigotmc;

import java.io.File;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.spigotmc.SpigotConfig;

public class SpigotCommand
extends Command {
    private static transient /* synthetic */ String yihYACOBwz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SpigotCommand(String name) {
        super(name);
        this.description = "Spigot related commands";
        this.usageMessage = "/spigot reload";
        this.setPermission("bukkit.command.spigot");
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        if (args.length != 1 || !args[0].equals("reload")) {
            sender.sendMessage(Component.text("Usage: " + this.usageMessage, (TextColor)NamedTextColor.RED));
            return false;
        }
        Command.broadcastCommandMessage(sender, (Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().color(NamedTextColor.RED)).append((Component)Component.text("Please note that this command is not supported and may cause issues."))).appendNewline()).append((Component)Component.text("If you encounter any issues please use the /stop command to restart your server."))).build());
        MinecraftServer console = MinecraftServer.getServer();
        SpigotConfig.init((File)console.options.valueOf("spigot-settings"));
        for (ServerLevel world : console.getAllLevels()) {
            world.spigotConfig.init();
        }
        ++console.server.reloadCount;
        Command.broadcastCommandMessage(sender, Component.text("Reload complete.", (TextColor)NamedTextColor.GREEN));
        return true;
    }
}

