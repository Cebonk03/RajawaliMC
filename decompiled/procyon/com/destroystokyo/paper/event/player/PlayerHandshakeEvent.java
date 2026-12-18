// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import com.google.common.base.Preconditions;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.Component;
import java.util.UUID;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

@NullMarked
public class PlayerHandshakeEvent extends Event implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final String originalHandshake;
    private final String originalSocketAddressHostname;
    private String serverHostname;
    private String socketAddressHostname;
    private UUID uniqueId;
    private String propertiesJson;
    private boolean failed;
    private Component failMessage;
    private boolean cancelled;
    
    @Deprecated
    @ApiStatus.Internal
    public PlayerHandshakeEvent(final String originalHandshake, final boolean cancelled) {
        this(originalHandshake, "127.0.0.1", cancelled);
    }
    
    @ApiStatus.Internal
    public PlayerHandshakeEvent(final String originalHandshake, final String originalSocketAddressHostname, final boolean cancelled) {
        super(true);
        this.failMessage = Component.text("If you wish to use IP forwarding, please enable it in your BungeeCord config as well!", NamedTextColor.YELLOW);
        this.originalHandshake = originalHandshake;
        this.originalSocketAddressHostname = originalSocketAddressHostname;
        this.cancelled = cancelled;
    }
    
    public String getOriginalHandshake() {
        return this.originalHandshake;
    }
    
    public String getOriginalSocketAddressHostname() {
        return this.originalSocketAddressHostname;
    }
    
    public String getServerHostname() {
        return this.serverHostname;
    }
    
    public void setServerHostname(final String serverHostname) {
        this.serverHostname = serverHostname;
    }
    
    public String getSocketAddressHostname() {
        return this.socketAddressHostname;
    }
    
    public void setSocketAddressHostname(final String socketAddressHostname) {
        this.socketAddressHostname = socketAddressHostname;
    }
    
    public UUID getUniqueId() {
        return this.uniqueId;
    }
    
    public void setUniqueId(final UUID uniqueId) {
        this.uniqueId = uniqueId;
    }
    
    public String getPropertiesJson() {
        return this.propertiesJson;
    }
    
    public boolean isFailed() {
        return this.failed;
    }
    
    public void setFailed(final boolean failed) {
        this.failed = failed;
    }
    
    public void setPropertiesJson(final String propertiesJson) {
        this.propertiesJson = propertiesJson;
    }
    
    public Component failMessage() {
        return this.failMessage;
    }
    
    public void failMessage(final Component failMessage) {
        this.failMessage = failMessage;
    }
    
    @Deprecated
    public String getFailMessage() {
        return LegacyComponentSerializer.legacySection().serialize(this.failMessage());
    }
    
    @Deprecated
    public void setFailMessage(final String failMessage) {
        Preconditions.checkArgument(failMessage != null && !failMessage.isEmpty(), (Object)"fail message cannot be null or empty");
        this.failMessage(LegacyComponentSerializer.legacySection().deserialize(failMessage));
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerHandshakeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerHandshakeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
