package io.papermc.paper.command.subcommands;

import io.papermc.paper.command.PaperSubcommand;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class VersionCommand implements PaperSubcommand {
   @Override
   public boolean execute(CommandSender sender, String subCommand, String[] args) {
      Command redirect = MinecraftServer.getServer().server.getCommandMap().getCommand("version");
      if (redirect != null) {
         redirect.execute(sender, "paper", new String[0]);
      }

      return true;
   }
}
