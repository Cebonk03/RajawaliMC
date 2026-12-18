// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import java.util.Objects;
import org.bukkit.entity.Player;
import io.papermc.paper.chat.ChatRenderer;
import net.kyori.adventure.chat.SignedMessage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.audience.Audience;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
@ApiStatus.NonExtendable
public abstract class AbstractChatEvent extends PlayerEvent implements Cancellable
{
    private final Set<Audience> viewers;
    private final Component originalMessage;
    private final SignedMessage signedMessage;
    private ChatRenderer renderer;
    private Component message;
    private boolean cancelled;
    
    AbstractChatEvent(final boolean async, final Player player, final Set<Audience> viewers, final ChatRenderer renderer, final Component message, final Component originalMessage, final SignedMessage signedMessage) {
        super(player, async);
        this.viewers = viewers;
        this.renderer = renderer;
        this.message = message;
        this.originalMessage = originalMessage;
        this.signedMessage = signedMessage;
    }
    
    public final Set<Audience> viewers() {
        return this.viewers;
    }
    
    public final void renderer(final ChatRenderer renderer) {
        this.renderer = Objects.requireNonNull(renderer, "renderer");
    }
    
    public final ChatRenderer renderer() {
        return this.renderer;
    }
    
    public final Component message() {
        return this.message;
    }
    
    public final void message(final Component message) {
        this.message = Objects.requireNonNull(message, "message");
    }
    
    public final Component originalMessage() {
        return this.originalMessage;
    }
    
    public final SignedMessage signedMessage() {
        return this.signedMessage;
    }
    
    @Override
    public final boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public final void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
}
