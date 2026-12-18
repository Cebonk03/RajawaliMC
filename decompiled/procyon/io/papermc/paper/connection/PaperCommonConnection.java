// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import net.minecraft.network.protocol.common.ClientboundStoreCookiePacket;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import com.google.common.base.Preconditions;
import org.bukkit.NamespacedKey;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.server.level.ClientInformation;
import com.destroystokyo.paper.PaperSkinParts;
import com.destroystokyo.paper.ClientOption;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.network.protocol.common.ClientboundServerLinksPacket;
import org.bukkit.craftbukkit.CraftServerLinks;
import org.bukkit.ServerLinks;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomReportDetailsPacket;
import java.util.Map;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;

public abstract class PaperCommonConnection<T extends ServerCommonPacketListenerImpl> extends ReadablePlayerCookieConnectionImpl implements PlayerCommonConnection
{
    protected final T handle;
    
    public PaperCommonConnection(final T serverConfigurationPacketListenerImpl) {
        super(serverConfigurationPacketListenerImpl.connection);
        this.handle = serverConfigurationPacketListenerImpl;
    }
    
    @Override
    public void sendReportDetails(final Map<String, String> details) {
        this.handle.send(new ClientboundCustomReportDetailsPacket(details));
    }
    
    @Override
    public void sendLinks(final ServerLinks links) {
        this.handle.send(new ClientboundServerLinksPacket(((CraftServerLinks)links).getServerLinks().untrust()));
    }
    
    @Override
    public void transfer(final String host, final int port) {
        this.handle.send(new ClientboundTransferPacket(host, port));
    }
    
    @Override
    public <T> T getClientOption(final ClientOption<T> type) {
        final ClientInformation information = this.getClientInformation();
        if (ClientOption.SKIN_PARTS == type) {
            return type.getType().cast(new PaperSkinParts(information.modelCustomisation()));
        }
        if (ClientOption.CHAT_COLORS_ENABLED == type) {
            return type.getType().cast(information.chatColors());
        }
        if (ClientOption.CHAT_VISIBILITY == type) {
            return type.getType().cast(ClientOption.ChatVisibility.valueOf(information.chatVisibility().name()));
        }
        if (ClientOption.LOCALE == type) {
            return type.getType().cast(information.language());
        }
        if (ClientOption.MAIN_HAND == type) {
            return type.getType().cast(information.mainHand());
        }
        if (ClientOption.VIEW_DISTANCE == type) {
            return type.getType().cast(information.viewDistance());
        }
        if (ClientOption.TEXT_FILTERING_ENABLED == type) {
            return type.getType().cast(information.textFilteringEnabled());
        }
        if (ClientOption.ALLOW_SERVER_LISTINGS == type) {
            return type.getType().cast(information.allowsListing());
        }
        if (ClientOption.PARTICLE_VISIBILITY == type) {
            return type.getType().cast(ClientOption.ParticleVisibility.valueOf(information.particleStatus().name()));
        }
        throw new RuntimeException("Unknown settings type");
    }
    
    @Override
    public void disconnect(final Component component) {
        this.handle.disconnect(PaperAdventure.asVanilla(component), DisconnectionReason.UNKNOWN);
    }
    
    @Override
    public boolean isTransferred() {
        return this.handle.isTransferred();
    }
    
    @Override
    public SocketAddress getAddress() {
        return this.handle.connection.channel.remoteAddress();
    }
    
    @Override
    public InetSocketAddress getClientAddress() {
        return (InetSocketAddress)this.handle.connection.getRemoteAddress();
    }
    
    @Override
    public InetSocketAddress getVirtualHost() {
        return this.handle.connection.virtualHost;
    }
    
    @Override
    public InetSocketAddress getHAProxyAddress() {
        final SocketAddress haProxyAddress = this.handle.connection.haProxyAddress;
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
    public void storeCookie(final NamespacedKey key, final byte[] value) {
        Preconditions.checkArgument(key != null, (Object)"Cookie key cannot be null");
        Preconditions.checkArgument(value != null, (Object)"Cookie value cannot be null");
        Preconditions.checkArgument(value.length <= 5120, (Object)"Cookie value too large, must be smaller than 5120 bytes");
        Preconditions.checkState(this.canStoreCookie(), (Object)"Can only store cookie in CONFIGURATION or PLAY protocol.");
        this.handle.send(new ClientboundStoreCookiePacket(CraftNamespacedKey.toMinecraft(key), value));
    }
    
    public abstract ClientInformation getClientInformation();
}
