// 
// Decompiled by Procyon v0.6.0
// 

package purpur.command.rambar;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import purpur.PurpurConfig;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class RamBarCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("rambar").requires(listener -> listener.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.rambar")).executes(context -> execute(context.getSource(), Collections.singleton(context.getSource().getPlayerOrException()))).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).requires(listener -> listener.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.rambar.other")).executes(context -> execute(context.getSource(), EntityArgument.getPlayers(context, "targets")))));
    }
    
    private static int execute(final CommandSourceStack sender, final Collection<ServerPlayer> targets) {
        for (final ServerPlayer player : targets) {
            final boolean result = RamBarTask.instance().togglePlayer(player.getBukkitEntity());
            player.ramBar = result;
            final Component output = MiniMessage.miniMessage().deserialize(PurpurConfig.rambarCommandOutput, Placeholder.component("onoff", (ComponentLike)Component.translatable(result ? "options.on" : "options.off").color((TextColor)(result ? NamedTextColor.GREEN : NamedTextColor.RED))), Placeholder.parsed("target", player.getGameProfile().name()));
            sender.sendSuccess(() -> PaperAdventure.asVanilla(output), false);
        }
        return targets.size();
    }
}
