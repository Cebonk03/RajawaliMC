// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.command.subcommands.misc;

import java.io.OutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.util.logging.Level;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.File;
import java.util.Properties;
import com.universeprojects.command.util.CommandUtil;
import org.bukkit.Bukkit;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class SetSlotsSubCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final LiteralCommandNode<CommandSourceStack> parent) {
        dispatcher.register(Commands.literal("universespigot").then(Commands.literal("setSlots").then(Commands.argument("slots", (ArgumentType<Object>)IntegerArgumentType.integer(1)).executes(SetSlotsSubCommand::execute))));
    }
    
    private static int execute(final CommandContext<CommandSourceStack> context) {
        final CommandSourceStack source = context.getSource();
        final int slots = IntegerArgumentType.getInteger(context, "slots");
        Bukkit.setMaxPlayers(slots);
        updateServerProperties(slots);
        CommandUtil.sendMessage(source, "Modified server max-player count to " + slots);
        return 1;
    }
    
    private static void updateServerProperties(final int slots) {
        final Properties properties = new Properties();
        final File propertiesFile = new File("server.properties");
        try {
            try (final InputStream is = new FileInputStream(propertiesFile)) {
                properties.load(is);
            }
            final String maxPlayers = Integer.toString(slots);
            if (properties.getProperty("max-players").equals(maxPlayers)) {
                return;
            }
            properties.setProperty("max-players", maxPlayers);
            try (final OutputStream os = new FileOutputStream(propertiesFile)) {
                properties.store(os, "Minecraft server properties");
            }
        }
        catch (final IOException e) {
            Bukkit.getLogger().log(Level.SEVERE, "An error occurred while updating the server properties", e);
        }
    }
}
