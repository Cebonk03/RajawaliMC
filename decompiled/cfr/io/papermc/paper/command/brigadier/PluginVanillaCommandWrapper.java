/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier;

import com.mojang.brigadier.tree.CommandNode;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import org.bukkit.command.Command;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public class PluginVanillaCommandWrapper
extends VanillaCommandWrapper
implements PluginIdentifiableCommand {
    private final Plugin plugin;
    private final List<String> aliases;
    private static transient /* synthetic */ String mklKhdeEIg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PluginVanillaCommandWrapper(String name, String description, String usageMessage, List<String> aliases, CommandNode<CommandSourceStack> vanillaCommand, Plugin plugin) {
        super(name, description, usageMessage, aliases, vanillaCommand, null);
        this.plugin = plugin;
        this.aliases = aliases;
    }

    @Override
    @NotNull
    public List<String> getAliases() {
        return this.aliases;
    }

    @Override
    @NotNull
    public Command setAliases(@NotNull List<String> aliases) {
        return this;
    }

    @Override
    @NotNull
    public Plugin getPlugin() {
        return this.plugin;
    }
}

