package io.papermc.paper.command.subcommands;

import io.papermc.paper.command.PaperSubcommand;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftServer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class ReloadCommand implements PaperSubcommand {
   @Override
   public boolean execute(CommandSender sender, String subCommand, String[] args) {
      this.doReload(sender);
      return true;
   }

   private void doReload(CommandSender sender) {
      Command.broadcastCommandMessage(sender, Component.text("Please note that this command is not supported and may cause issues.", NamedTextColor.RED));
      Command.broadcastCommandMessage(
         sender, Component.text("If you encounter any issues please use the /stop command to restart your server.", NamedTextColor.RED)
      );
      MinecraftServer server = ((CraftServer)sender.getServer()).getServer();
      server.paperConfigurations.reloadConfigs(server);
      server.server.reloadCount++;
      Command.broadcastCommandMessage(sender, Component.text("Paper config reload complete.", NamedTextColor.GREEN));
   }
}
