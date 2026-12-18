// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import net.minecraft.commands.CommandSourceStack;
import io.papermc.paper.annotation.DoNotUse;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.ServerPlayer;

@FunctionalInterface
public interface ChatDecorator
{
    public static final ChatDecorator PLAIN = (player, message) -> CompletableFuture.completedFuture(message);
    
    @Deprecated
    @DoNotUse
    CompletableFuture<Component> decorate(final ServerPlayer p0, final Component p1);
    
    default CompletableFuture<Component> decorate(final ServerPlayer sender, final CommandSourceStack commandSourceStack, final Component message) {
        throw new UnsupportedOperationException("Must override this implementation");
    }
}
