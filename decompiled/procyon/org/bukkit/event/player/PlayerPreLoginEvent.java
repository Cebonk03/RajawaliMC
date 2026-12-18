// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.Component;
import java.util.UUID;
import java.net.InetAddress;
import org.bukkit.event.HandlerList;
import org.bukkit.Warning;
import org.bukkit.event.Event;

@Deprecated(since = "1.3.2")
@Warning(reason = "This event causes a login thread to synchronize with the main thread")
public class PlayerPreLoginEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final String name;
    private final InetAddress ipAddress;
    private final UUID uniqueId;
    private Result result;
    private Component message;
    
    @Deprecated(since = "1.7.5", forRemoval = true)
    @ApiStatus.Internal
    public PlayerPreLoginEvent(@NotNull final String name, @NotNull final InetAddress ipAddress) {
        this(name, ipAddress, null);
    }
    
    @ApiStatus.Internal
    public PlayerPreLoginEvent(@NotNull final String name, @NotNull final InetAddress ipAddress, @NotNull final UUID uniqueId) {
        this.result = Result.ALLOWED;
        this.message = Component.empty();
        this.name = name;
        this.ipAddress = ipAddress;
        this.uniqueId = uniqueId;
    }
    
    @NotNull
    public Result getResult() {
        return this.result;
    }
    
    public void setResult(@NotNull final Result result) {
        this.result = result;
    }
    
    @NotNull
    public Component kickMessage() {
        return this.message;
    }
    
    public void kickMessage(@NotNull final Component message) {
        this.message = message;
    }
    
    public void disallow(@NotNull final Result result, @NotNull final Component message) {
        this.result = result;
        this.message = message;
    }
    
    @Deprecated
    @NotNull
    public String getKickMessage() {
        return LegacyComponentSerializer.legacySection().serialize(this.message);
    }
    
    @Deprecated
    public void setKickMessage(@NotNull final String message) {
        this.message = LegacyComponentSerializer.legacySection().deserialize(message);
    }
    
    public void allow() {
        this.result = Result.ALLOWED;
        this.message = Component.empty();
    }
    
    @Deprecated
    public void disallow(@NotNull final Result result, @NotNull final String message) {
        this.result = result;
        this.message = LegacyComponentSerializer.legacySection().deserialize(message);
    }
    
    @NotNull
    public String getName() {
        return this.name;
    }
    
    @NotNull
    public InetAddress getAddress() {
        return this.ipAddress;
    }
    
    @NotNull
    public UUID getUniqueId() {
        return this.uniqueId;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerPreLoginEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerPreLoginEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Result
    {
        ALLOWED, 
        KICK_FULL, 
        KICK_BANNED, 
        KICK_WHITELIST, 
        KICK_OTHER;
    }
}
