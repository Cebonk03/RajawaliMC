package com.universeprojects.command.subcommands.misc;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.universeprojects.command.util.CommandUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;
import java.util.logging.Level;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.bukkit.Bukkit;

public class SetSlotsSubCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher, LiteralCommandNode<CommandSourceStack> parent) {
      dispatcher.register(
         Commands.literal("universespigot")
            .then(Commands.literal("setSlots").then(Commands.argument("slots", IntegerArgumentType.integer(1)).executes(SetSlotsSubCommand::execute)))
      );
   }

   private static int execute(CommandContext<CommandSourceStack> context) {
      CommandSourceStack source = context.getSource();
      int slots = IntegerArgumentType.getInteger(context, "slots");
      Bukkit.setMaxPlayers(slots);
      updateServerProperties(slots);
      CommandUtil.sendMessage(source, "Modified server max-player count to " + slots);
      return 1;
   }

   private static void updateServerProperties(int slots) {
      Properties properties = new Properties();
      File propertiesFile = new File("server.properties");

      try {
         InputStream is = new FileInputStream(propertiesFile);

         try {
            properties.load(is);
         } catch (Throwable var10) {
            try {
               is.close();
            } catch (Throwable var8) {
               var10.addSuppressed(var8);
            }

            throw var10;
         }

         is.close();
         String var12 = Integer.toString(slots);
         if (properties.getProperty("max-players").equals(var12)) {
            return;
         }

         properties.setProperty("max-players", var12);

         try (OutputStream os = new FileOutputStream(propertiesFile)) {
            properties.store(os, "Minecraft server properties");
         }
      } catch (IOException e) {
         Bukkit.getLogger().log(Level.SEVERE, "An error occurred while updating the server properties", e);
      }
   }
}
