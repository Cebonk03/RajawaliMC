/*
 * Decompiled with CFR 0.152.
 */
package purpur.command.rambar;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permissions;
import purpur.PurpurConfig;
import purpur.command.rambar.RamBarTask;

public class RamCommand {
    private static transient /* synthetic */ String RlCbKmzRSk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("ram").requires(listener -> listener.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.ram"))).executes(context -> {
            CommandSourceStack sender = (CommandSourceStack)context.getSource();
            RamBarTask ramBar = RamBarTask.instance();
            sender.sendSuccess(() -> PaperAdventure.asVanilla(MiniMessage.miniMessage().deserialize(PurpurConfig.ramCommandOutput, Placeholder.component("allocated", ramBar.format(ramBar.getAllocated())), Placeholder.component("used", ramBar.format(ramBar.getUsed())), Placeholder.component("xmx", ramBar.format(ramBar.getXmx())), Placeholder.component("xms", ramBar.format(ramBar.getXms())), Placeholder.unparsed("percent", (int)(ramBar.getPercent() * 100.0f) + "%"))), false);
            return 1;
        }));
    }
}

