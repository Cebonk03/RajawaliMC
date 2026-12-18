/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.subcommands;

import io.papermc.paper.command.PaperSubcommand;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.server.dedicated.DedicatedServer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftServer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public final class ReloadCommand
implements PaperSubcommand {
    private static transient /* synthetic */ String LaxXsBkrgu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean execute(CommandSender sender, String subCommand, String[] args) {
        this.doReload(sender);
        return true;
    }

    private void doReload(CommandSender sender) {
        Command.broadcastCommandMessage(sender, Component.text("Please note that this command is not supported and may cause issues.", (TextColor)NamedTextColor.RED));
        Command.broadcastCommandMessage(sender, Component.text("If you encounter any issues please use the /stop command to restart your server.", (TextColor)NamedTextColor.RED));
        DedicatedServer server = ((CraftServer)sender.getServer()).getServer();
        server.paperConfigurations.reloadConfigs(server);
        ++server.server.reloadCount;
        Command.broadcastCommandMessage(sender, Component.text("Paper config reload complete.", (TextColor)NamedTextColor.GREEN));
    }
}

