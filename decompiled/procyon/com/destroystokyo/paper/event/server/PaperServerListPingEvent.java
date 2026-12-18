// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.server;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.Collection;
import com.destroystokyo.paper.profile.ProfileProperty;
import java.util.Set;
import org.bukkit.profile.PlayerTextures;
import com.google.common.base.Preconditions;
import java.util.UUID;
import java.util.NoSuchElementException;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.Iterator;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;
import java.util.ArrayList;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.bukkit.util.CachedServerIcon;
import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.util.TransformingRandomAccessList;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import com.destroystokyo.paper.network.StatusClient;
import org.bukkit.event.Cancellable;
import org.bukkit.event.server.ServerListPingEvent;

public class PaperServerListPingEvent extends ServerListPingEvent implements Cancellable
{
    @NotNull
    private final StatusClient client;
    private int numPlayers;
    private boolean hidePlayers;
    @NotNull
    private final List<ListedPlayerInfo> listedPlayers;
    @NotNull
    private final TransformingRandomAccessList<ListedPlayerInfo, PlayerProfile> playerSample;
    @NotNull
    private String version;
    private int protocolVersion;
    @Nullable
    private CachedServerIcon favicon;
    private boolean cancelled;
    private boolean originalPlayerCount;
    private Object[] players;
    
    @ApiStatus.Internal
    public PaperServerListPingEvent(@NotNull final StatusClient client, @NotNull final Component motd, final int numPlayers, final int maxPlayers, @NotNull final String version, final int protocolVersion, @Nullable final CachedServerIcon favicon) {
        super("", client.getAddress().getAddress(), motd, numPlayers, maxPlayers);
        this.listedPlayers = new ArrayList<ListedPlayerInfo>();
        this.playerSample = new TransformingRandomAccessList<ListedPlayerInfo, PlayerProfile>(this.listedPlayers, info -> new UncheckedPlayerProfile(info.name(), info.id()), profile -> new ListedPlayerInfo(profile.getName(), profile.getId()));
        this.originalPlayerCount = true;
        this.client = client;
        this.numPlayers = numPlayers;
        this.version = version;
        this.protocolVersion = protocolVersion;
        this.setServerIcon(favicon);
    }
    
    @NotNull
    public StatusClient getClient() {
        return this.client;
    }
    
    @Override
    public int getNumPlayers() {
        if (this.hidePlayers) {
            return -1;
        }
        return this.numPlayers;
    }
    
    public void setNumPlayers(final int numPlayers) {
        if (this.numPlayers != numPlayers) {
            this.numPlayers = numPlayers;
            this.originalPlayerCount = false;
        }
    }
    
    @Override
    public int getMaxPlayers() {
        if (this.hidePlayers) {
            return -1;
        }
        return super.getMaxPlayers();
    }
    
    public boolean shouldHidePlayers() {
        return this.hidePlayers;
    }
    
    public void setHidePlayers(final boolean hidePlayers) {
        this.hidePlayers = hidePlayers;
    }
    
    @NotNull
    public List<ListedPlayerInfo> getListedPlayers() {
        return this.listedPlayers;
    }
    
    @Deprecated(forRemoval = true, since = "1.20.6")
    @NotNull
    public List<PlayerProfile> getPlayerSample() {
        return (List<PlayerProfile>)this.playerSample;
    }
    
    @NotNull
    public String getVersion() {
        return this.version;
    }
    
    public void setVersion(@NotNull final String version) {
        this.version = Objects.requireNonNull(version, "version");
    }
    
    public int getProtocolVersion() {
        return this.protocolVersion;
    }
    
    public void setProtocolVersion(final int protocolVersion) {
        this.protocolVersion = protocolVersion;
    }
    
    @Nullable
    public CachedServerIcon getServerIcon() {
        return this.favicon;
    }
    
    @Override
    public void setServerIcon(@Nullable CachedServerIcon icon) {
        if (icon != null && icon.isEmpty()) {
            icon = null;
        }
        this.favicon = icon;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Deprecated(forRemoval = true, since = "1.20.6")
    @NotNull
    @Override
    public Iterator<Player> iterator() {
        if (this.players == null) {
            this.players = this.getOnlinePlayers();
        }
        return new PlayerIterator();
    }
    
    @NotNull
    protected Object[] getOnlinePlayers() {
        return Bukkit.getOnlinePlayers().toArray();
    }
    
    @NotNull
    protected Player getBukkitPlayer(@NotNull final Object player) {
        return (Player)player;
    }
    
    @ApiStatus.Internal
    private final class PlayerIterator implements Iterator<Player>
    {
        private int next;
        private int current;
        @Nullable
        private Player player;
        
        @Override
        public boolean hasNext() {
            while (this.next < PaperServerListPingEvent.this.players.length) {
                if (PaperServerListPingEvent.this.players[this.next] != null) {
                    return true;
                }
                ++this.next;
            }
            return false;
        }
        
        @NotNull
        @Override
        public Player next() {
            if (!this.hasNext()) {
                this.player = null;
                throw new NoSuchElementException();
            }
            this.current = this.next++;
            return this.player = PaperServerListPingEvent.this.getBukkitPlayer(PaperServerListPingEvent.this.players[this.current]);
        }
        
        @Override
        public void remove() {
            if (this.player == null) {
                throw new IllegalStateException();
            }
            final UUID uniqueId = this.player.getUniqueId();
            this.player = null;
            PaperServerListPingEvent.this.players[this.current] = null;
            PaperServerListPingEvent.this.getPlayerSample().removeIf(p -> uniqueId.equals(p.getId()));
            if (PaperServerListPingEvent.this.originalPlayerCount) {
                final PaperServerListPingEvent this$0 = PaperServerListPingEvent.this;
                --this$0.numPlayers;
            }
        }
    }
    
    record ListedPlayerInfo(@NotNull String name, @NotNull UUID id) {
        @NotNull
        public String name() {
            return this.name;
        }
        
        @NotNull
        public UUID id() {
            return this.id;
        }
    }
    
    @ApiStatus.Internal
    private static final class UncheckedPlayerProfile implements PlayerProfile
    {
        private String name;
        private UUID uuid;
        
        public UncheckedPlayerProfile(@NotNull final String name, @NotNull final UUID uuid) {
            Preconditions.checkNotNull(name, (Object)"name cannot be null");
            Preconditions.checkNotNull(uuid, (Object)"uuid cannot be null");
            this.name = name;
            this.uuid = uuid;
        }
        
        @Nullable
        @Override
        public UUID getUniqueId() {
            return this.uuid;
        }
        
        @Nullable
        @Override
        public String getName() {
            return this.name;
        }
        
        @NotNull
        @Override
        public String setName(@Nullable final String name) {
            Preconditions.checkNotNull(name, (Object)"name cannot be null");
            return this.name = name;
        }
        
        @Nullable
        @Override
        public UUID getId() {
            return this.uuid;
        }
        
        @Nullable
        @Override
        public UUID setId(@Nullable final UUID uuid) {
            Preconditions.checkNotNull(uuid, (Object)"uuid cannot be null");
            return this.uuid = uuid;
        }
        
        @NotNull
        @Override
        public PlayerTextures getTextures() {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void setTextures(@Nullable final PlayerTextures textures) {
            throw new UnsupportedOperationException();
        }
        
        @NotNull
        @Override
        public Set<ProfileProperty> getProperties() {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean hasProperty(@Nullable final String property) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void setProperty(@NotNull final ProfileProperty property) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void setProperties(@NotNull final Collection<ProfileProperty> properties) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean removeProperty(@Nullable final String property) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public void clearProperties() {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean isComplete() {
            return false;
        }
        
        @Override
        public boolean completeFromCache() {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean completeFromCache(final boolean onlineMode) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean completeFromCache(final boolean lookupUUID, final boolean onlineMode) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean complete(final boolean textures) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean complete(final boolean textures, final boolean onlineMode) {
            throw new UnsupportedOperationException();
        }
        
        @NotNull
        @Override
        public CompletableFuture<PlayerProfile> update() {
            throw new UnsupportedOperationException();
        }
        
        @NotNull
        @Override
        public PlayerProfile clone() {
            throw new UnsupportedOperationException();
        }
        
        @NotNull
        @Override
        public Map<String, Object> serialize() {
            throw new UnsupportedOperationException();
        }
    }
}
