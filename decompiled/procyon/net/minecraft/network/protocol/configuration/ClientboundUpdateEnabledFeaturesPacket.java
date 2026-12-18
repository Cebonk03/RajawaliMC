// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.configuration;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import java.util.Collection;
import java.util.HashSet;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import java.util.Set;
import net.minecraft.network.protocol.Packet;

record ClientboundUpdateEnabledFeaturesPacket(Set<Identifier> features) implements Packet<ClientConfigurationPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundUpdateEnabledFeaturesPacket> STREAM_CODEC;
    
    private ClientboundUpdateEnabledFeaturesPacket(final FriendlyByteBuf buffer) {
        this(buffer.readCollection(HashSet::new, FriendlyByteBuf::readIdentifier));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeCollection(this.features, FriendlyByteBuf::writeIdentifier);
    }
    
    @Override
    public PacketType<ClientboundUpdateEnabledFeaturesPacket> type() {
        return ConfigurationPacketTypes.CLIENTBOUND_UPDATE_ENABLED_FEATURES;
    }
    
    @Override
    public void handle(final ClientConfigurationPacketListener handler) {
        handler.handleEnabledFeatures(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundUpdateEnabledFeaturesPacket::write, ClientboundUpdateEnabledFeaturesPacket::new);
    }
}
