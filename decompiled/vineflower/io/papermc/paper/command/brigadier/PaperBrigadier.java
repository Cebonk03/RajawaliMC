package io.papermc.paper.command.brigadier;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.bukkit.BukkitCommandNode;
import java.util.Map;
import net.minecraft.commands.CommandSource;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.bukkit.command.Command;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;

public final class PaperBrigadier {
   static final net.minecraft.commands.CommandSourceStack DUMMY = new net.minecraft.commands.CommandSourceStack(
      CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null, LevelBasedPermissionSet.OWNER, "", CommonComponents.EMPTY, null, null
   );

   public static Command wrapNode(CommandNode node) {
      if (!(node instanceof LiteralCommandNode)) {
         throw new IllegalArgumentException("Unsure how to wrap a " + node);
      }

      APICommandMeta meta = node.apiCommandMeta;
      if (node.apiCommandMeta == null) {
         return new VanillaCommandWrapper(node);
      }

      CommandNode<CommandSourceStack> argumentCommandNode = node;
      if (argumentCommandNode.getRedirect() != null) {
         argumentCommandNode = argumentCommandNode.getRedirect();
      }

      Map<CommandNode<CommandSourceStack>, String> map = PaperCommands.INSTANCE.getDispatcherInternal().getSmartUsage(argumentCommandNode, DUMMY);
      String usage = map.isEmpty() ? node.getUsageText() : node.getUsageText() + " " + String.join("\n" + node.getUsageText() + " ", map.values());
      return meta.pluginMeta() == null
         ? new VanillaCommandWrapper(node.getName(), meta.description(), usage, meta.aliases(), node, meta.helpCommandNamespace())
         : new PluginVanillaCommandWrapper(node.getName(), meta.description(), usage, meta.aliases(), node, meta.plugin());
   }

   public static void moveBukkitCommands(net.minecraft.commands.Commands before, net.minecraft.commands.Commands after) {
      CommandDispatcher erasedDispatcher = before.getDispatcher();

      for (Object node : erasedDispatcher.getRoot().getChildren()) {
         if (node instanceof CommandNode<?> commandNode && commandNode.getCommand() instanceof BukkitCommandNode.BukkitBrigCommand) {
            after.getDispatcher().getRoot().removeCommand(((CommandNode)node).getName());
            after.getDispatcher().getRoot().addChild((CommandNode<net.minecraft.commands.CommandSourceStack>)node);
         }
      }
   }

   public static <S> LiteralCommandNode<S> copyLiteral(String newLiteral, LiteralCommandNode<S> source) {
      LiteralArgumentBuilder<S> copyBuilder = LiteralArgumentBuilder.<S>literal(newLiteral)
         .requires(source.getRequirement())
         .forward(source.getRedirect(), source.getRedirectModifier(), source.isFork());
      if (source.getCommand() != null) {
         copyBuilder.executes(source.getCommand());
      }

      for (CommandNode<S> child : source.getChildren()) {
         copyBuilder.then(child);
      }

      return copyBuilder.build();
   }
}
