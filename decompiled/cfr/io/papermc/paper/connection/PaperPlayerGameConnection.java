/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.connection;

import io.papermc.paper.connection.HorriblePlayerLoginEventHack;
import io.papermc.paper.connection.PaperCommonConnection;
import io.papermc.paper.connection.PlayerGameConnection;
import java.util.Set;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class PaperPlayerGameConnection
extends PaperCommonConnection<ServerGamePacketListenerImpl>
implements PlayerGameConnection {
    private static transient /* synthetic */ String lANMTTDOcj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperPlayerGameConnection(ServerGamePacketListenerImpl serverConfigurationPacketListenerImpl) {
        super(serverConfigurationPacketListenerImpl);
    }

    @Override
    public ClientInformation getClientInformation() {
        return ((ServerGamePacketListenerImpl)this.handle).player.clientInformation();
    }

    @Override
    public void reenterConfiguration() {
        if (HorriblePlayerLoginEventHack.warnReenterConfiguration(((ServerGamePacketListenerImpl)this.handle).connection)) {
            return;
        }
        ((ServerGamePacketListenerImpl)this.handle).switchToConfig();
    }

    @Override
    public Player getPlayer() {
        return ((ServerGamePacketListenerImpl)this.handle).getCraftPlayer();
    }

    @Override
    public void sendPluginMessage(Plugin source, String channel, byte[] message) {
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

