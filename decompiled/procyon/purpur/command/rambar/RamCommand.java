// 
// Decompiled by Procyon v0.6.0
// 

package purpur.command.rambar;

import net.minecraft.network.chat.Component;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import purpur.PurpurConfig;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class RamCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("ram").requires(listener -> listener.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.ram")).executes(context -> {
            final CommandSourceStack sender = context.getSource();
            final RamBarTask ramBar = RamBarTask.instance();
            sender.sendSuccess(() -> PaperAdventure.asVanilla(MiniMessage.miniMessage().deserialize(PurpurConfig.ramCommandOutput, Placeholder.component("allocated", (ComponentLike)ramBar.format(ramBar.getAllocated())), Placeholder.component("used", (ComponentLike)ramBar.format(ramBar.getUsed())), Placeholder.component("xmx", (ComponentLike)ramBar.format(ramBar.getXmx())), Placeholder.component("xms", (ComponentLike)ramBar.format(ramBar.getXms())), Placeholder.unparsed("percent", "" + (int)(ramBar.getPercent() * 100.0f)))), false);
            return 1;
        }));
    }
}
