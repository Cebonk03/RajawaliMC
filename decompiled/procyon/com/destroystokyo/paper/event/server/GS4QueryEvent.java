// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.server;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Collection;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import java.net.InetAddress;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public final class GS4QueryEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final QueryType queryType;
    private final InetAddress querierAddress;
    private QueryResponse response;
    
    @ApiStatus.Internal
    public GS4QueryEvent(final QueryType queryType, final InetAddress querierAddress, final QueryResponse response) {
        super(true);
        this.queryType = queryType;
        this.querierAddress = querierAddress;
        this.response = response;
    }
    
    public QueryType getQueryType() {
        return this.queryType;
    }
    
    public InetAddress getQuerierAddress() {
        return this.querierAddress;
    }
    
    public QueryResponse getResponse() {
        return this.response;
    }
    
    public void setResponse(final QueryResponse response) {
        this.response = Preconditions.checkNotNull(response, (Object)"response");
    }
    
    @Override
    public HandlerList getHandlers() {
        return GS4QueryEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return GS4QueryEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum QueryType
    {
        BASIC, 
        FULL;
    }
    
    public static final class QueryResponse
    {
        private final String motd;
        private final String gameVersion;
        private final String map;
        private final int currentPlayers;
        private final int maxPlayers;
        private final String hostname;
        private final int port;
        private final Collection<String> players;
        private final String serverVersion;
        private final Collection<PluginInformation> plugins;
        
        private QueryResponse(final String motd, final String gameVersion, final String map, final int currentPlayers, final int maxPlayers, final String hostname, final int port, final Collection<String> players, final String serverVersion, final Collection<PluginInformation> plugins) {
            this.motd = motd;
            this.gameVersion = gameVersion;
            this.map = map;
            this.currentPlayers = currentPlayers;
            this.maxPlayers = maxPlayers;
            this.hostname = hostname;
            this.port = port;
            this.players = players;
            this.serverVersion = serverVersion;
            this.plugins = plugins;
        }
        
        public String getMotd() {
            return this.motd;
        }
        
        public String getGameVersion() {
            return this.gameVersion;
        }
        
        public String getMap() {
            return this.map;
        }
        
        public int getCurrentPlayers() {
            return this.currentPlayers;
        }
        
        public int getMaxPlayers() {
            return this.maxPlayers;
        }
        
        public String getHostname() {
            return this.hostname;
        }
        
        public int getPort() {
            return this.port;
        }
        
        public Collection<String> getPlayers() {
            return this.players;
        }
        
        public String getServerVersion() {
            return this.serverVersion;
        }
        
        public Collection<PluginInformation> getPlugins() {
            return this.plugins;
        }
        
        public Builder toBuilder() {
            return builder().motd(this.getMotd()).gameVersion(this.getGameVersion()).map(this.getMap()).currentPlayers(this.getCurrentPlayers()).maxPlayers(this.getMaxPlayers()).hostname(this.getHostname()).port(this.getPort()).players(this.getPlayers()).serverVersion(this.getServerVersion()).plugins(this.getPlugins());
        }
        
        public static Builder builder() {
            return new Builder();
        }
        
        public static final class Builder
        {
            private String motd;
            private String gameVersion;
            private String map;
            private String hostname;
            private String serverVersion;
            private int currentPlayers;
            private int maxPlayers;
            private int port;
            private final List<String> players;
            private final List<PluginInformation> plugins;
            
            private Builder() {
                this.players = new ArrayList<String>();
                this.plugins = new ArrayList<PluginInformation>();
            }
            
            public Builder motd(final String motd) {
                this.motd = Preconditions.checkNotNull(motd, (Object)"motd");
                return this;
            }
            
            public Builder gameVersion(final String gameVersion) {
                this.gameVersion = Preconditions.checkNotNull(gameVersion, (Object)"gameVersion");
                return this;
            }
            
            public Builder map(final String map) {
                this.map = Preconditions.checkNotNull(map, (Object)"map");
                return this;
            }
            
            public Builder currentPlayers(final int currentPlayers) {
                Preconditions.checkArgument(currentPlayers >= 0, (Object)"currentPlayers cannot be negative");
                this.currentPlayers = currentPlayers;
                return this;
            }
            
            public Builder maxPlayers(final int maxPlayers) {
                Preconditions.checkArgument(maxPlayers >= 0, (Object)"maxPlayers cannot be negative");
                this.maxPlayers = maxPlayers;
                return this;
            }
            
            public Builder hostname(final String hostname) {
                this.hostname = Preconditions.checkNotNull(hostname, (Object)"hostname");
                return this;
            }
            
            public Builder port(final int port) {
                Preconditions.checkArgument(port >= 1 && port <= 65535, (Object)"port must be between 1-65535");
                this.port = port;
                return this;
            }
            
            public Builder players(final Collection<String> players) {
                this.players.addAll(Preconditions.checkNotNull(players, (Object)"players"));
                return this;
            }
            
            public Builder players(final String... players) {
                this.players.addAll((Collection<? extends String>)Arrays.asList((Object[])Preconditions.checkNotNull((T[])players, (Object)"players")));
                return this;
            }
            
            public Builder clearPlayers() {
                this.players.clear();
                return this;
            }
            
            public Builder serverVersion(final String serverVersion) {
                this.serverVersion = Preconditions.checkNotNull(serverVersion, (Object)"serverVersion");
                return this;
            }
            
            public Builder plugins(final Collection<PluginInformation> plugins) {
                this.plugins.addAll(Preconditions.checkNotNull(plugins, (Object)"plugins"));
                return this;
            }
            
            public Builder plugins(final PluginInformation... plugins) {
                this.plugins.addAll((Collection<? extends PluginInformation>)Arrays.asList((Object[])Preconditions.checkNotNull((T[])plugins, (Object)"plugins")));
                return this;
            }
            
            public Builder clearPlugins() {
                this.plugins.clear();
                return this;
            }
            
            public QueryResponse build() {
                return new QueryResponse(Preconditions.checkNotNull(this.motd, (Object)"motd"), Preconditions.checkNotNull(this.gameVersion, (Object)"gameVersion"), Preconditions.checkNotNull(this.map, (Object)"map"), this.currentPlayers, this.maxPlayers, Preconditions.checkNotNull(this.hostname, (Object)"hostname"), this.port, (Collection<String>)ImmutableList.copyOf((Collection<?>)this.players), Preconditions.checkNotNull(this.serverVersion, (Object)"serverVersion"), (Collection<PluginInformation>)ImmutableList.copyOf((Collection<?>)this.plugins));
            }
        }
        
        public static class PluginInformation
        {
            private String name;
            private String version;
            
            public PluginInformation(final String name, final String version) {
                this.name = Preconditions.checkNotNull(name, (Object)"name");
                this.version = Preconditions.checkNotNull(version, (Object)"version");
            }
            
            public String getName() {
                return this.name;
            }
            
            public void setName(final String name) {
                this.name = name;
            }
            
            public void setVersion(final String version) {
                this.version = version;
            }
            
            public String getVersion() {
                return this.version;
            }
            
            public static PluginInformation of(final String name, final String version) {
                return new PluginInformation(name, version);
            }
        }
    }
}
