// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure;

import org.bukkit.craftbukkit.entity.CraftPlayer;
import java.util.concurrent.Executor;
import io.papermc.paper.event.player.AsyncChatDecorateEvent;
import org.bukkit.entity.Player;
import io.papermc.paper.event.player.AsyncChatCommandDecorateEvent;
import net.minecraft.commands.CommandSourceStack;
import java.util.concurrent.CompletableFuture;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import net.minecraft.network.chat.ChatDecorator;

@DefaultQualifier(NonNull.class)
public final class ImprovedChatDecorator implements ChatDecorator
{
    private final MinecraftServer server;
    
    public ImprovedChatDecorator(final MinecraftServer server) {
        this.server = server;
    }
    
    @Override
    public CompletableFuture<Component> decorate(final ServerPlayer sender, final Component message) {
        return decorate(this.server, sender, null, message);
    }
    
    @Override
    public CompletableFuture<Component> decorate(final ServerPlayer sender, final CommandSourceStack commandSourceStack, final Component message) {
        return decorate(this.server, sender, commandSourceStack, message);
    }
    
    private static CompletableFuture<Component> decorate(final MinecraftServer server, final ServerPlayer player, final CommandSourceStack commandSourceStack, final Component originalMessage) {
        return CompletableFuture.supplyAsync(() -> {
            final net.kyori.adventure.text.Component initialResult = PaperAdventure.asAdventure(originalMessage);
            final CraftPlayer craftPlayer = (player == null) ? null : player.getBukkitEntity();
            AsyncChatDecorateEvent event;
            if (commandSourceStack != null) {
                event = new AsyncChatCommandDecorateEvent(craftPlayer, initialResult);
            }
            else {
                event = new AsyncChatDecorateEvent(craftPlayer, initialResult);
            }
            if (event.callEvent()) {
                return PaperAdventure.asVanilla(event.result());
            }
            else {
                return originalMessage;
            }
        }, server.chatExecutor);
    }
}
