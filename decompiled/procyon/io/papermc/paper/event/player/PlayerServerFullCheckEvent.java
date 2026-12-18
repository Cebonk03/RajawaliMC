// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.Component;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class PlayerServerFullCheckEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final PlayerProfile profile;
    private Component kickMessage;
    private boolean allow;
    
    @ApiStatus.Internal
    public PlayerServerFullCheckEvent(final PlayerProfile profile, final Component kickMessage, final boolean shouldKick) {
        this.profile = profile;
        this.kickMessage = kickMessage;
        this.allow = !shouldKick;
    }
    
    @Contract(pure = true)
    public Component kickMessage() {
        return this.kickMessage;
    }
    
    public void deny(final Component kickMessage) {
        this.kickMessage = kickMessage;
    }
    
    public PlayerProfile getPlayerProfile() {
        return this.profile;
    }
    
    public void allow(final boolean allow) {
        this.allow = allow;
    }
    
    public boolean isAllowed() {
        return this.allow;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerServerFullCheckEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerServerFullCheckEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
