// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundClearTitlesPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundClearTitlesPacket> STREAM_CODEC;
    private final boolean resetTimes;
    
    public ClientboundClearTitlesPacket(final boolean resetTimes) {
        this.resetTimes = resetTimes;
    }
    
    private ClientboundClearTitlesPacket(final FriendlyByteBuf buffer) {
        this.resetTimes = buffer.readBoolean();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.resetTimes);
    }
    
    @Override
    public PacketType<ClientboundClearTitlesPacket> type() {
        return GamePacketTypes.CLIENTBOUND_CLEAR_TITLES;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleTitlesClear(this);
    }
    
    public boolean shouldResetTimes() {
        return this.resetTimes;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundClearTitlesPacket::write, ClientboundClearTitlesPacket::new);
    }
}
