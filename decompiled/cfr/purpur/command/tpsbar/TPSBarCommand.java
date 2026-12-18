/*
 * Decompiled with CFR 0.152.
 */
package purpur.command.tpsbar;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import io.papermc.paper.adventure.PaperAdventure;
import java.util.Collection;
import java.util.Collections;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import purpur.PurpurConfig;
import purpur.command.tpsbar.TPSBarTask;

public class TPSBarCommand {
    private static transient /* synthetic */ String WBnnnfSfFt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("tpsbar").requires(listener -> listener.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.tpsbar"))).executes(context -> TPSBarCommand.execute((CommandSourceStack)context.getSource(), Collections.singleton(((CommandSourceStack)context.getSource()).getPlayerOrException())))).then(((RequiredArgumentBuilder)Commands.argument("targets", EntityArgument.players()).requires(listener -> listener.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.tpsbar.other"))).executes(context -> TPSBarCommand.execute((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets")))));
    }

    private static int execute(CommandSourceStack sender, Collection<ServerPlayer> targets) {
        for (ServerPlayer player : targets) {
            boolean result;
            player.tpsBar = result = TPSBarTask.instance().togglePlayer(player.getBukkitEntity());
            Component output = MiniMessage.miniMessage().deserialize(PurpurConfig.tpsbarCommandOutput, Placeholder.component("onoff", Component.translatable(result ? "options.on" : "options.off").color(result ? NamedTextColor.GREEN : NamedTextColor.RED)), Placeholder.parsed("target", player.getGameProfile().name()));
            sender.sendSuccess(() -> PaperAdventure.asVanilla(output), false);
        }
        return targets.size();
    }
}

