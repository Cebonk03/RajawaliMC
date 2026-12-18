// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import java.util.Objects;
import net.kyori.adventure.translation.Translator;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import java.util.Locale;
import org.bukkit.event.HandlerList;

public class PlayerLocaleChangeEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final String locale;
    private final Locale adventure$locale;
    
    @ApiStatus.Internal
    public PlayerLocaleChangeEvent(@NotNull final Player player, @NotNull final String locale) {
        super(player);
        this.locale = locale;
        this.adventure$locale = Objects.requireNonNullElse(Translator.parseLocale(locale), Locale.US);
    }
    
    @Deprecated
    @NotNull
    public String getLocale() {
        return this.locale;
    }
    
    @NotNull
    public Locale locale() {
        return this.adventure$locale;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerLocaleChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerLocaleChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
