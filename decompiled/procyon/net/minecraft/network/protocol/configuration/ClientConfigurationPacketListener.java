// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.configuration;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;

public interface ClientConfigurationPacketListener extends ClientCommonPacketListener
{
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.CONFIGURATION;
    }
    
    void handleCodeOfConduct(final ClientboundCodeOfConductPacket p0);
    
    void handleConfigurationFinished(final ClientboundFinishConfigurationPacket p0);
    
    void handleRegistryData(final ClientboundRegistryDataPacket p0);
    
    void handleEnabledFeatures(final ClientboundUpdateEnabledFeaturesPacket p0);
    
    void handleSelectKnownPacks(final ClientboundSelectKnownPacks p0);
    
    void handleResetChat(final ClientboundResetChatPacket p0);
}
