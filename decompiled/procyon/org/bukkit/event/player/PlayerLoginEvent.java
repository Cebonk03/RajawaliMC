// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import java.net.InetAddress;
import org.bukkit.event.HandlerList;
import org.bukkit.Warning;

@Warning(reason = "Listening to this event causes the player to be created early.")
@Deprecated(since = "1.21.6")
public class PlayerLoginEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final String hostname;
    private final InetAddress address;
    private final InetAddress realAddress;
    private Result result;
    private Component message;
    
    @ApiStatus.Internal
    public PlayerLoginEvent(@NotNull final Player player, @NotNull final String hostname, @NotNull final InetAddress address, @NotNull final InetAddress realAddress) {
        super(player);
        this.result = Result.ALLOWED;
        this.message = Component.empty();
        this.hostname = hostname;
        this.address = address;
        this.realAddress = realAddress;
    }
    
    @ApiStatus.Internal
    public PlayerLoginEvent(@NotNull final Player player, @NotNull final String hostname, @NotNull final InetAddress address) {
        this(player, hostname, address, address);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerLoginEvent(@NotNull final Player player, @NotNull final String hostname, @NotNull final InetAddress address, @NotNull final Result result, @NotNull final String message, @NotNull final InetAddress realAddress) {
        this(player, hostname, address, realAddress);
        this.result = result;
        this.message = LegacyComponentSerializer.legacySection().deserialize(message);
    }
    
    @ApiStatus.Internal
    public PlayerLoginEvent(@NotNull final Player player, @NotNull final String hostname, @NotNull final InetAddress address, @NotNull final Result result, @NotNull final Component message, @NotNull final InetAddress realAddress) {
        this(player, hostname, address, realAddress);
        this.result = result;
        this.message = message;
    }
    
    @NotNull
    public String getHostname() {
        return this.hostname;
    }
    
    @NotNull
    public InetAddress getAddress() {
        return this.address;
    }
    
    @NotNull
    public InetAddress getRealAddress() {
        return this.realAddress;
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
    
    public void disallow(@NotNull final Result result, @NotNull final Component message) {
        this.result = result;
        this.message = message;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerLoginEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerLoginEvent.HANDLER_LIST;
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
