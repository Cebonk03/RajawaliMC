package io.papermc.paper.command.brigadier;

import com.mojang.brigadier.tree.CommandNode;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public class PluginVanillaCommandWrapper extends VanillaCommandWrapper implements PluginIdentifiableCommand {
   private final Plugin plugin;
   private final List<String> aliases;

   public PluginVanillaCommandWrapper(
      String name,
      String description,
      String usageMessage,
      List<String> aliases,
      CommandNode<net.minecraft.commands.CommandSourceStack> vanillaCommand,
      Plugin plugin
   ) {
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
   public Command setAliases(@NotNull List<String> aliases) {
      return this;
   }

   @NotNull
   @Override
   public Plugin getPlugin() {
      return this.plugin;
   }
}
