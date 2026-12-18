// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.TickRateManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ClientboundTickingStatePacket(float tickRate, boolean isFrozen) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundTickingStatePacket> STREAM_CODEC;
    
    private ClientboundTickingStatePacket(final FriendlyByteBuf buffer) {
        this(buffer.readFloat(), buffer.readBoolean());
    }
    
    public static ClientboundTickingStatePacket from(final TickRateManager tickRateManager) {
        return new ClientboundTickingStatePacket(tickRateManager.tickrate(), tickRateManager.isFrozen());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeFloat(this.tickRate);
        buffer.writeBoolean(this.isFrozen);
    }
    
    @Override
    public PacketType<ClientboundTickingStatePacket> type() {
        return GamePacketTypes.CLIENTBOUND_TICKING_STATE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleTickingState(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundTickingStatePacket::write, ClientboundTickingStatePacket::new);
    }
}
