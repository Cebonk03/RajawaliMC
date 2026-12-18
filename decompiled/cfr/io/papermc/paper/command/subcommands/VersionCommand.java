/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.subcommands;

import io.papermc.paper.command.PaperSubcommand;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public final class VersionCommand
implements PaperSubcommand {
    private static transient /* synthetic */ String qyoeMWliDt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean execute(CommandSender sender, String subCommand, String[] args) {
        @Nullable Command redirect = MinecraftServer.getServer().server.getCommandMap().getCommand("version");
        if (redirect != null) {
            redirect.execute(sender, "paper", new String[0]);
        }
        return true;
    }
}

