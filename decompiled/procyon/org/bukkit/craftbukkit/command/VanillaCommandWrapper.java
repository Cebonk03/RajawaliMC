// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.command;

import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.google.common.base.Joiner;
import io.papermc.paper.commands.FeedbackForwardingSender;
import org.bukkit.command.ProxiedCommandSender;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.RemoteConsoleCommandSender;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import net.minecraft.commands.CommandSource;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.craftbukkit.entity.CraftMinecartCommand;
import org.bukkit.entity.minecart.CommandMinecart;
import org.bukkit.craftbukkit.entity.CraftEntity;
import com.mojang.brigadier.ParseResults;
import java.util.ArrayList;
import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import java.util.Collections;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.Commands;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.tree.CommandNode;
import org.bukkit.command.defaults.BukkitCommand;

public class VanillaCommandWrapper extends BukkitCommand
{
    public final CommandNode<CommandSourceStack> vanillaCommand;
    public final String helpCommandNamespace;
    
    public VanillaCommandWrapper(final String name, final String description, final String usageMessage, final List<String> aliases, final CommandNode<CommandSourceStack> vanillaCommand, final String helpCommandNamespace) {
        super(name, description, usageMessage, aliases);
        this.vanillaCommand = vanillaCommand;
        this.helpCommandNamespace = helpCommandNamespace;
    }
    
    Commands commands() {
        return MinecraftServer.getServer().getCommands();
    }
    
    public VanillaCommandWrapper(final CommandNode<CommandSourceStack> vanillaCommand) {
        super(vanillaCommand.getName(), "A Mojang provided command.", vanillaCommand.getUsageText(), Collections.emptyList());
        this.vanillaCommand = vanillaCommand;
        this.setPermission(getPermission(vanillaCommand));
        this.helpCommandNamespace = "Minecraft";
    }
    
    @Override
    public boolean execute(final CommandSender sender, final String commandLabel, final String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        final CommandSourceStack source = getListener(sender);
        this.commands().performPrefixedCommand(source, this.toDispatcher(args, this.getName()));
        return true;
    }
    
    @Override
    public List<String> tabComplete(final CommandSender sender, final String alias, final String[] args, final Location location) throws IllegalArgumentException {
        Preconditions.checkArgument(sender != null, (Object)"Sender cannot be null");
        Preconditions.checkArgument(args != null, (Object)"Arguments cannot be null");
        Preconditions.checkArgument(alias != null, (Object)"Alias cannot be null");
        final CommandSourceStack source = getListener(sender);
        final ParseResults<CommandSourceStack> parsed = this.commands().getDispatcher().parse(this.toDispatcher(args, this.getName()), source);
        final List<String> results = new ArrayList<String>();
        this.commands().getDispatcher().getCompletionSuggestions(parsed).thenAccept(suggestions -> suggestions.getList().forEach(s -> results.add(s.getText())));
        return results;
    }
    
    public static CommandSourceStack getListener(final CommandSender sender) {
        if (sender instanceof final CraftEntity entity) {
            if (sender instanceof CommandMinecart) {
                return ((CraftMinecartCommand)sender).getHandle().getCommandBlock().createCommandSourceStack((ServerLevel)entity.getHandle().level(), ((CraftMinecartCommand)sender).getHandle().getCommandBlock().createSource((ServerLevel)entity.getHandle().level()));
            }
            if (sender instanceof final CraftPlayer player) {
                return player.getHandle().createCommandSourceStack();
            }
            return entity.getHandle().createCommandSourceStackForNameResolution((ServerLevel)entity.getHandle().level());
        }
        else {
            if (sender instanceof BlockCommandSender) {
                return ((CraftBlockCommandSender)sender).getWrapper();
            }
            if (sender instanceof RemoteConsoleCommandSender) {
                return ((CraftRemoteConsoleCommandSender)sender).getListener().createCommandSourceStack();
            }
            if (sender instanceof ConsoleCommandSender) {
                return ((CraftServer)sender.getServer()).getServer().createCommandSourceStack();
            }
            if (sender instanceof ProxiedCommandSender) {
                return ((ProxiedNativeCommandSender)sender).getHandle();
            }
            if (sender instanceof final FeedbackForwardingSender feedback) {
                return feedback.asVanilla();
            }
            throw new IllegalArgumentException("Cannot make " + String.valueOf(sender) + " a vanilla command listener");
        }
    }
    
    public static String getPermission(CommandNode<CommandSourceStack> vanillaCommand) {
        while (vanillaCommand.getRedirect() != null) {
            vanillaCommand = vanillaCommand.getRedirect();
        }
        final String commandName = vanillaCommand.getName();
        return "minecraft.command." + stripDefaultNamespace(commandName);
    }
    
    private static String stripDefaultNamespace(final String maybeNamespaced) {
        final String prefix = "minecraft:";
        if (maybeNamespaced.startsWith("minecraft:")) {
            return maybeNamespaced.substring("minecraft:".length());
        }
        return maybeNamespaced;
    }
    
    private String toDispatcher(final String[] args, final String name) {
        return name + ((args.length > 0) ? (" " + Joiner.on(' ').join(args)) : "");
    }
    
    @Override
    public boolean canBeOverriden() {
        return true;
    }
    
    @Override
    public boolean isRegistered() {
        return true;
    }
}
