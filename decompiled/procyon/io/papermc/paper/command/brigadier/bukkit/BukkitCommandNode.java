// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.bukkit;

import java.util.Iterator;
import org.bukkit.Location;
import java.util.List;
import org.bukkit.event.server.TabCompleteEvent;
import java.util.ArrayList;
import org.bukkit.entity.Player;
import org.bukkit.command.CommandException;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.bukkit.command.CommandSender;
import java.util.Arrays;
import org.apache.commons.lang3.StringUtils;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandSource;
import org.bukkit.command.Command;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.mojang.brigadier.tree.LiteralCommandNode;

public class BukkitCommandNode extends LiteralCommandNode<CommandSourceStack>
{
    private final Command command;
    
    private BukkitCommandNode(final String literal, final Command command, final BukkitBrigCommand bukkitBrigCommand) {
        super(literal, bukkitBrigCommand, source -> {
            if (source instanceof final net.minecraft.commands.CommandSourceStack commandSourceStack) {
                if (commandSourceStack.source == CommandSource.NULL) {
                    return true;
                }
            }
            return command.testPermissionSilent(source.getSender());
        }, null, null, false);
        this.command = command;
    }
    
    public static BukkitCommandNode of(final String name, final Command command) {
        final BukkitBrigCommand bukkitBrigCommand = new BukkitBrigCommand(command, name);
        final BukkitCommandNode commandNode = new BukkitCommandNode(name, command, bukkitBrigCommand);
        commandNode.addChild(RequiredArgumentBuilder.argument("args", (ArgumentType<Object>)StringArgumentType.greedyString()).suggests((SuggestionProvider<Object>)new BukkitBrigSuggestionProvider(command, name)).executes((com.mojang.brigadier.Command<Object>)bukkitBrigCommand).build());
        return commandNode;
    }
    
    public Command getBukkitCommand() {
        return this.command;
    }
    
    public static class BukkitBrigCommand implements Command<CommandSourceStack>
    {
        private final org.bukkit.command.Command command;
        private final String literal;
        
        BukkitBrigCommand(final org.bukkit.command.Command command, final String literal) {
            this.command = command;
            this.literal = literal;
        }
        
        @Override
        public int run(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
            final CommandSender sender = context.getSource().getSender();
            final String content = context.getRange().get(context.getInput());
            final String[] args = StringUtils.split(content, ' ');
            this.command.execute(sender, this.literal, Arrays.copyOfRange(args, 1, args.length));
            return 1;
        }
    }
    
    static class BukkitBrigSuggestionProvider implements SuggestionProvider<CommandSourceStack>
    {
        private final Command command;
        private final String literal;
        
        BukkitBrigSuggestionProvider(final Command command, final String literal) {
            this.command = command;
            this.literal = literal;
        }
        
        @Override
        public CompletableFuture<Suggestions> getSuggestions(final CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {
            final CommandSender sender = context.getSource().getSender();
            final String[] args = builder.getRemaining().split(" ", -1);
            List<String> results = null;
            final Location pos = context.getSource().getLocation();
            try {
                results = this.command.tabComplete(sender, this.literal, args, pos.clone());
            }
            catch (final CommandException ex) {
                sender.sendMessage(Component.text("An internal error occurred while attempting to tab-complete this command", NamedTextColor.RED));
                Bukkit.getServer().getLogger().log(Level.SEVERE, "Exception when " + sender.getName() + " attempted to tab complete " + builder.getRemaining(), (Throwable)ex);
            }
            if (sender instanceof final Player player) {
                final TabCompleteEvent tabEvent = new TabCompleteEvent(player, builder.getInput(), (results != null) ? results : new ArrayList<String>(), true, pos);
                if (!tabEvent.callEvent()) {
                    results = null;
                }
                else {
                    results = tabEvent.getCompletions();
                }
            }
            if (results == null) {
                return builder.buildFuture();
            }
            builder = builder.createOffset(builder.getInput().lastIndexOf(32) + 1);
            for (final String s : results) {
                builder.suggest(s);
            }
            return builder.buildFuture();
        }
    }
}
