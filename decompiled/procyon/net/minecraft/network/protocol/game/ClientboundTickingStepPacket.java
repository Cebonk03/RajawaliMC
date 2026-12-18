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

record ClientboundTickingStepPacket(int tickSteps) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundTickingStepPacket> STREAM_CODEC;
    
    private ClientboundTickingStepPacket(final FriendlyByteBuf buffer) {
        this(buffer.readVarInt());
    }
    
    public static ClientboundTickingStepPacket from(final TickRateManager tickRateManager) {
        return new ClientboundTickingStepPacket(tickRateManager.frozenTicksToRun());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.tickSteps);
    }
    
    @Override
    public PacketType<ClientboundTickingStepPacket> type() {
        return GamePacketTypes.CLIENTBOUND_TICKING_STEP;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleTickingStep(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundTickingStepPacket::write, ClientboundTickingStepPacket::new);
    }
}
