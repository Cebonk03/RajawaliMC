// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ClientboundSetSimulationDistancePacket(int simulationDistance) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetSimulationDistancePacket> STREAM_CODEC;
    
    private ClientboundSetSimulationDistancePacket(final FriendlyByteBuf buffer) {
        this(buffer.readVarInt());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.simulationDistance);
    }
    
    @Override
    public PacketType<ClientboundSetSimulationDistancePacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_SIMULATION_DISTANCE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetSimulationDistance(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetSimulationDistancePacket::write, ClientboundSetSimulationDistancePacket::new);
    }
}
