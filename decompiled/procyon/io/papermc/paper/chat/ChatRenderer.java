// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.chat;

import net.kyori.adventure.text.ComponentLike;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

@NullMarked
@FunctionalInterface
public interface ChatRenderer
{
    @ApiStatus.OverrideOnly
    Component render(final Player p0, final Component p1, final Component p2, final Audience p3);
    
    default ChatRenderer defaultRenderer() {
        return new ViewerUnawareImpl.Default((source, sourceDisplayName, message) -> Component.translatable("chat.type.text", sourceDisplayName, message));
    }
    
    default ChatRenderer viewerUnaware(final ViewerUnaware renderer) {
        return new ViewerUnawareImpl(renderer);
    }
    
    public interface ViewerUnaware
    {
        @ApiStatus.OverrideOnly
        Component render(final Player p0, final Component p1, final Component p2);
    }
    
    @ApiStatus.Internal
    public sealed interface Default extends ChatRenderer, ViewerUnaware permits ViewerUnawareImpl.Default
    {
    }
}
