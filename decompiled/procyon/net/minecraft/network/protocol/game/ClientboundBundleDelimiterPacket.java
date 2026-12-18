// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.BundleDelimiterPacket;

public class ClientboundBundleDelimiterPacket extends BundleDelimiterPacket<ClientGamePacketListener>
{
    @Override
    public PacketType<ClientboundBundleDelimiterPacket> type() {
        return GamePacketTypes.CLIENTBOUND_BUNDLE_DELIMITER;
    }
}
