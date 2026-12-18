// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import org.bukkit.UndefinedNullability;
import org.bukkit.util.CachedServerIcon;
import org.jetbrains.annotations.Contract;
import java.util.Iterator;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.Component;
import java.net.InetAddress;
import org.bukkit.event.HandlerList;
import org.bukkit.entity.Player;

public class ServerListPingEvent extends ServerEvent implements Iterable<Player>
{
    private static final int MAGIC_PLAYER_COUNT = Integer.MIN_VALUE;
    private static final HandlerList HANDLER_LIST;
    private final String hostname;
    private final InetAddress address;
    private final int numPlayers;
    private Component motd;
    private int maxPlayers;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public ServerListPingEvent(@NotNull final String hostname, @NotNull final InetAddress address, @NotNull final String motd, final int numPlayers, final int maxPlayers) {
        super(true);
        Preconditions.checkArgument(numPlayers >= 0, "Cannot have negative number of players online", numPlayers);
        this.hostname = hostname;
        this.address = address;
        this.motd = LegacyComponentSerializer.legacySection().deserialize(motd);
        this.numPlayers = numPlayers;
        this.maxPlayers = maxPlayers;
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    protected ServerListPingEvent(@NotNull final String hostname, @NotNull final InetAddress address, @NotNull final String motd, final int maxPlayers) {
        super(true);
        this.numPlayers = Integer.MIN_VALUE;
        this.hostname = hostname;
        this.address = address;
        this.motd = LegacyComponentSerializer.legacySection().deserialize(motd);
        this.maxPlayers = maxPlayers;
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public ServerListPingEvent(@NotNull final InetAddress address, @NotNull final Component motd, final int numPlayers, final int maxPlayers) {
        this("", address, motd, numPlayers, maxPlayers);
    }
    
    @ApiStatus.Internal
    public ServerListPingEvent(@NotNull final String hostname, @NotNull final InetAddress address, @NotNull final Component motd, final int numPlayers, final int maxPlayers) {
        super(true);
        this.hostname = hostname;
        this.address = address;
        this.motd = motd;
        this.numPlayers = numPlayers;
        this.maxPlayers = maxPlayers;
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    protected ServerListPingEvent(@NotNull final InetAddress address, @NotNull final Component motd, final int maxPlayers) {
        this("", address, motd, maxPlayers);
    }
    
    @ApiStatus.Internal
    protected ServerListPingEvent(@NotNull final String hostname, @NotNull final InetAddress address, @NotNull final Component motd, final int maxPlayers) {
        this.numPlayers = Integer.MIN_VALUE;
        this.hostname = hostname;
        this.address = address;
        this.motd = motd;
        this.maxPlayers = maxPlayers;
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
    public Component motd() {
        return this.motd;
    }
    
    public void motd(@NotNull final Component motd) {
        this.motd = motd;
    }
    
    @Deprecated
    @NotNull
    public String getMotd() {
        return LegacyComponentSerializer.legacySection().serialize(this.motd);
    }
    
    @Deprecated
    public void setMotd(@NotNull final String motd) {
        this.motd = LegacyComponentSerializer.legacySection().deserialize(motd);
    }
    
    public int getNumPlayers() {
        int numPlayers = this.numPlayers;
        if (numPlayers == Integer.MIN_VALUE) {
            numPlayers = 0;
            for (final Player player : this) {
                ++numPlayers;
            }
        }
        return numPlayers;
    }
    
    public int getMaxPlayers() {
        return this.maxPlayers;
    }
    
    public void setMaxPlayers(final int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }
    
    @Deprecated(since = "1.19.3", forRemoval = true)
    @Contract("-> false")
    public boolean shouldSendChatPreviews() {
        return false;
    }
    
    public void setServerIcon(@UndefinedNullability("implementation dependent") final CachedServerIcon icon) throws IllegalArgumentException, UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }
    
    @Deprecated(forRemoval = true, since = "1.20.6")
    @NotNull
    @Override
    public Iterator<Player> iterator() throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return ServerListPingEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ServerListPingEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
