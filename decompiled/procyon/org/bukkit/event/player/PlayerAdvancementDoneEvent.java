// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import org.bukkit.advancement.Advancement;
import org.bukkit.event.HandlerList;

public class PlayerAdvancementDoneEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Advancement advancement;
    private Component message;
    
    @Deprecated(since = "1.21.5", forRemoval = true)
    @ApiStatus.Internal
    public PlayerAdvancementDoneEvent(@NotNull final Player player, @NotNull final Advancement advancement) {
        this(player, advancement, null);
    }
    
    @ApiStatus.Internal
    public PlayerAdvancementDoneEvent(@NotNull final Player player, @NotNull final Advancement advancement, @Nullable final Component message) {
        super(player);
        this.advancement = advancement;
        this.message = message;
    }
    
    @NotNull
    public Advancement getAdvancement() {
        return this.advancement;
    }
    
    @Nullable
    public Component message() {
        return this.message;
    }
    
    public void message(@Nullable final Component message) {
        this.message = message;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerAdvancementDoneEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerAdvancementDoneEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
