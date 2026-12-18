// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.ApiStatus;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.connection.PlayerLoginConnection;
import com.destroystokyo.paper.profile.PlayerProfile;
import net.kyori.adventure.text.Component;
import java.net.InetAddress;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Event;

public class AsyncPlayerPreLoginEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final InetAddress ipAddress;
    private final InetAddress rawAddress;
    private final String hostname;
    private final boolean transferred;
    private Result result;
    private Component message;
    private PlayerProfile profile;
    private final PlayerLoginConnection playerLoginConnection;
    
    @Deprecated(since = "1.7.5", forRemoval = true)
    @ApiStatus.Internal
    public AsyncPlayerPreLoginEvent(@NotNull final String name, @NotNull final InetAddress ipAddress) {
        this(name, ipAddress, null);
    }
    
    @Deprecated(since = "1.20.5", forRemoval = true)
    @ApiStatus.Internal
    public AsyncPlayerPreLoginEvent(@NotNull final String name, @NotNull final InetAddress ipAddress, @NotNull final UUID uniqueId) {
        this(name, ipAddress, uniqueId, false);
    }
    
    @ApiStatus.Internal
    public AsyncPlayerPreLoginEvent(@NotNull final String name, @NotNull final InetAddress ipAddress, @NotNull final UUID uniqueId, final boolean transferred) {
        this(name, ipAddress, uniqueId, transferred, Bukkit.createProfile(uniqueId, name));
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public AsyncPlayerPreLoginEvent(@NotNull final String name, @NotNull final InetAddress ipAddress, @NotNull final UUID uniqueId, final boolean transferred, @NotNull final PlayerProfile profile) {
        this(name, ipAddress, ipAddress, uniqueId, transferred, profile);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public AsyncPlayerPreLoginEvent(@NotNull final String name, @NotNull final InetAddress ipAddress, @NotNull final InetAddress rawAddress, @NotNull final UUID uniqueId, final boolean transferred, @NotNull final PlayerProfile profile) {
        this(name, ipAddress, rawAddress, uniqueId, transferred, profile, "", null);
    }
    
    @ApiStatus.Internal
    public AsyncPlayerPreLoginEvent(@NotNull final String name, @NotNull final InetAddress ipAddress, @NotNull final InetAddress rawAddress, @NotNull final UUID uniqueId, final boolean transferred, @NotNull final PlayerProfile profile, @NotNull final String hostname, final PlayerLoginConnection playerLoginConnection) {
        super(true);
        this.result = Result.ALLOWED;
        this.message = Component.empty();
        this.profile = profile;
        this.ipAddress = ipAddress;
        this.rawAddress = rawAddress;
        this.hostname = hostname;
        this.transferred = transferred;
        this.playerLoginConnection = playerLoginConnection;
    }
    
    @NotNull
    public Result getLoginResult() {
        return this.result;
    }
    
    @Deprecated(since = "1.3.2")
    @NotNull
    public PlayerPreLoginEvent.Result getResult() {
        return (this.result == null) ? null : this.result.old();
    }
    
    public void setLoginResult(@NotNull final Result result) {
        this.result = result;
    }
    
    @Deprecated(since = "1.3.2")
    public void setResult(@NotNull final PlayerPreLoginEvent.Result result) {
        this.result = ((result == null) ? null : Result.valueOf(result.name()));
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
    public void disallow(@NotNull final PlayerPreLoginEvent.Result result, @NotNull final Component message) {
        this.result = ((result == null) ? null : Result.valueOf(result.name()));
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
    
    @Deprecated(since = "1.3.2")
    public void disallow(@NotNull final PlayerPreLoginEvent.Result result, @NotNull final String message) {
        this.result = ((result == null) ? null : Result.valueOf(result.name()));
        this.message = LegacyComponentSerializer.legacySection().deserialize(message);
    }
    
    @NotNull
    public String getName() {
        return this.profile.getName();
    }
    
    @NotNull
    public InetAddress getAddress() {
        return this.ipAddress;
    }
    
    @NotNull
    public UUID getUniqueId() {
        return this.profile.getId();
    }
    
    @NotNull
    public PlayerProfile getPlayerProfile() {
        return this.profile;
    }
    
    public void setPlayerProfile(@NotNull final PlayerProfile profile) {
        this.profile = profile;
    }
    
    @NotNull
    public InetAddress getRawAddress() {
        return this.rawAddress;
    }
    
    @NotNull
    public String getHostname() {
        return this.hostname;
    }
    
    public boolean isTransferred() {
        return this.transferred;
    }
    
    @ApiStatus.Experimental
    @NotNull
    public PlayerLoginConnection getConnection() {
        return this.playerLoginConnection;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return AsyncPlayerPreLoginEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return AsyncPlayerPreLoginEvent.HANDLER_LIST;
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
        
        @Deprecated(since = "1.3.2")
        @NotNull
        private PlayerPreLoginEvent.Result old() {
            return PlayerPreLoginEvent.Result.valueOf(this.name());
        }
    }
}
