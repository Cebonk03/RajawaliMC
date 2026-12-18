/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.command.subcommands.misc;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.universeprojects.command.util.CommandUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.logging.Level;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.bukkit.Bukkit;

public class SetSlotsSubCommand {
    private static transient /* synthetic */ String FhYiqxGAdi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, LiteralCommandNode<CommandSourceStack> parent) {
        dispatcher.register((LiteralArgumentBuilder)Commands.literal("universespigot").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("setSlots").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("slots", IntegerArgumentType.integer(1)).executes(SetSlotsSubCommand::execute))));
    }

    private static int execute(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        int slots = IntegerArgumentType.getInteger(context, "slots");
        Bukkit.setMaxPlayers(slots);
        SetSlotsSubCommand.updateServerProperties(slots);
        CommandUtil.sendMessage(source, "Modified server max-player count to " + slots);
        return 1;
    }

    private static void updateServerProperties(int slots) {
        Properties properties = new Properties();
        File propertiesFile = new File("server.properties");
        try {
            try (FileInputStream is = new FileInputStream(propertiesFile);){
                properties.load(is);
            }
            String maxPlayers = Integer.toString(slots);
            if (properties.getProperty("max-players").equals(maxPlayers)) {
                return;
            }
            properties.setProperty("max-players", maxPlayers);
            try (FileOutputStream os = new FileOutputStream(propertiesFile);){
                properties.store(os, "Minecraft server properties");
            }
        }
        catch (IOException e) {
            Bukkit.getLogger().log(Level.SEVERE, "An error occurred while updating the server properties", e);
        }
    }
}

