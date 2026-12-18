// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.chat;

import net.kyori.adventure.audience.Audience;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
sealed class ViewerUnawareImpl implements ChatRenderer, ViewerUnaware permits Default
{
    private final ViewerUnaware unaware;
    private Component message;
    
    ViewerUnawareImpl(final ViewerUnaware unaware) {
        this.unaware = unaware;
    }
    
    @Override
    public Component render(final Player source, final Component sourceDisplayName, final Component message, final Audience viewer) {
        return this.render(source, sourceDisplayName, message);
    }
    
    @Override
    public Component render(final Player source, final Component sourceDisplayName, final Component message) {
        if (this.message == null) {
            this.message = this.unaware.render(source, sourceDisplayName, message);
        }
        return this.message;
    }
    
    static final class Default extends ViewerUnawareImpl implements ChatRenderer.Default
    {
        Default(final ViewerUnaware unaware) {
            super(unaware);
        }
    }
}
