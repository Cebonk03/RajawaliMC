// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.profile;

import org.jetbrains.annotations.Contract;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.Component;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class ProfileWhitelistVerifyEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final PlayerProfile profile;
    private final boolean whitelistEnabled;
    private final boolean isOp;
    private boolean whitelisted;
    private Component kickMessage;
    
    @ApiStatus.Internal
    public ProfileWhitelistVerifyEvent(final PlayerProfile profile, final boolean whitelistEnabled, final boolean whitelisted, final boolean isOp, final Component kickMessage) {
        this.profile = profile;
        this.whitelistEnabled = whitelistEnabled;
        this.whitelisted = whitelisted;
        this.isOp = isOp;
        this.kickMessage = kickMessage;
    }
    
    @Deprecated
    public String getKickMessage() {
        return (this.kickMessage == null) ? null : LegacyComponentSerializer.legacySection().serialize(this.kickMessage);
    }
    
    @Deprecated
    public void setKickMessage(final String kickMessage) {
        this.kickMessage((kickMessage == null) ? null : LegacyComponentSerializer.legacySection().deserialize(kickMessage));
    }
    
    @Contract(pure = true)
    public Component kickMessage() {
        return this.kickMessage;
    }
    
    public void kickMessage(final Component kickMessage) {
        this.kickMessage = kickMessage;
    }
    
    public PlayerProfile getPlayerProfile() {
        return this.profile;
    }
    
    public boolean isWhitelisted() {
        return this.whitelisted;
    }
    
    public void setWhitelisted(final boolean whitelisted) {
        this.whitelisted = whitelisted;
    }
    
    public boolean isOp() {
        return this.isOp;
    }
    
    public boolean isWhitelistEnabled() {
        return this.whitelistEnabled;
    }
    
    @Override
    public HandlerList getHandlers() {
        return ProfileWhitelistVerifyEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return ProfileWhitelistVerifyEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
