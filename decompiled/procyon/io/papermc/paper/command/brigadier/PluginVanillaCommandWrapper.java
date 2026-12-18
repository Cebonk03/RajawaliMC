// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier;

import org.bukkit.command.Command;
import org.jetbrains.annotations.NotNull;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.tree.CommandNode;
import java.util.List;
import org.bukkit.plugin.Plugin;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;

public class PluginVanillaCommandWrapper extends VanillaCommandWrapper implements PluginIdentifiableCommand
{
    private final Plugin plugin;
    private final List<String> aliases;
    
    public PluginVanillaCommandWrapper(final String name, final String description, final String usageMessage, final List<String> aliases, final CommandNode<CommandSourceStack> vanillaCommand, final Plugin plugin) {
        super(name, description, usageMessage, aliases, vanillaCommand, null);
        this.plugin = plugin;
        this.aliases = aliases;
    }
    
    @NotNull
    @Override
    public List<String> getAliases() {
        return this.aliases;
    }
    
    @NotNull
    @Override
    public Command setAliases(@NotNull final List<String> aliases) {
        return this;
    }
    
    @NotNull
    @Override
    public Plugin getPlugin() {
        return this.plugin;
    }
}
