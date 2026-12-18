// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import com.destroystokyo.paper.profile.CraftPlayerProfile;
import com.destroystokyo.paper.profile.PlayerProfile;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PaperPlayerLoginConnection extends ReadablePlayerCookieConnectionImpl implements PlayerLoginConnection
{
    private final ServerLoginPacketListenerImpl packetListener;
    
    public PaperPlayerLoginConnection(final ServerLoginPacketListenerImpl packetListener) {
        super(packetListener.connection);
        this.packetListener = packetListener;
    }
    
    @Override
    public PlayerProfile getAuthenticatedProfile() {
        return (this.packetListener.authenticatedProfile == null) ? null : CraftPlayerProfile.asBukkitCopy(this.packetListener.authenticatedProfile);
    }
    
    @Override
    public PlayerProfile getUnsafeProfile() {
        return new CraftPlayerProfile(this.packetListener.requestedUuid, this.packetListener.requestedUsername);
    }
    
    @Override
    public SocketAddress getAddress() {
        return this.packetListener.connection.channel.remoteAddress();
    }
    
    @Override
    public InetSocketAddress getClientAddress() {
        return (InetSocketAddress)this.packetListener.connection.getRemoteAddress();
    }
    
    @Override
    public InetSocketAddress getVirtualHost() {
        return this.packetListener.connection.virtualHost;
    }
    
    @Override
    public InetSocketAddress getHAProxyAddress() {
        final SocketAddress haProxyAddress = this.packetListener.connection.haProxyAddress;
        InetSocketAddress inetSocketAddress2;
        if (haProxyAddress instanceof final InetSocketAddress inetSocketAddress3) {
            final InetSocketAddress inetSocketAddress = inetSocketAddress2 = inetSocketAddress3;
        }
        else {
            inetSocketAddress2 = null;
        }
        return inetSocketAddress2;
    }
    
    @Override
    public boolean isTransferred() {
        return this.packetListener.transferred;
    }
    
    @Override
    public void disconnect(final Component component) {
        this.packetListener.disconnect(PaperAdventure.asVanilla(component));
    }
    
    @Override
    public boolean isConnected() {
        return this.packetListener.connection.isConnected();
    }
}
