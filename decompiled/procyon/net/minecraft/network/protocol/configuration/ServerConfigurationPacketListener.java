// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.configuration;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;

public interface ServerConfigurationPacketListener extends ServerCommonPacketListener
{
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.CONFIGURATION;
    }
    
    void handleConfigurationFinished(final ServerboundFinishConfigurationPacket p0);
    
    void handleSelectKnownPacks(final ServerboundSelectKnownPacks p0);
    
    void handleAcceptCodeOfConduct(final ServerboundAcceptCodeOfConductPacket p0);
}
