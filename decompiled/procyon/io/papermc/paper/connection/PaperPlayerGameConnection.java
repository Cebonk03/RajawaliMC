// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import java.util.Set;
import org.bukkit.plugin.Plugin;
import org.bukkit.entity.Player;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

public class PaperPlayerGameConnection extends PaperCommonConnection<ServerGamePacketListenerImpl> implements PlayerGameConnection
{
    public PaperPlayerGameConnection(final ServerGamePacketListenerImpl serverConfigurationPacketListenerImpl) {
        super(serverConfigurationPacketListenerImpl);
    }
    
    @Override
    public ClientInformation getClientInformation() {
        return ((ServerGamePacketListenerImpl)super.handle).player.clientInformation();
    }
    
    @Override
    public void reenterConfiguration() {
        if (HorriblePlayerLoginEventHack.warnReenterConfiguration(((T)super.handle).connection)) {
            return;
        }
        ((ServerGamePacketListenerImpl)super.handle).switchToConfig();
    }
    
    @Override
    public Player getPlayer() {
        return ((ServerGamePacketListenerImpl)super.handle).getCraftPlayer();
    }
    
    @Override
    public void sendPluginMessage(final Plugin source, final String channel, final byte[] message) {
        this.getPlayer().sendPluginMessage(source, channel, message);
    }
    
    @Override
    public Set<String> getListeningPluginChannels() {
        return this.getPlayer().getListeningPluginChannels();
    }
    
    @Override
    public boolean isConnected() {
        return this.getPlayer().isConnected();
    }
}
