// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.BundlePacket;

public class ClientboundBundlePacket extends BundlePacket<ClientGamePacketListener>
{
    public ClientboundBundlePacket(final Iterable<Packet<? super ClientGamePacketListener>> packets) {
        super(packets);
    }
    
    @Override
    public PacketType<ClientboundBundlePacket> type() {
        return GamePacketTypes.CLIENTBOUND_BUNDLE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleBundlePacket(this);
    }
}
