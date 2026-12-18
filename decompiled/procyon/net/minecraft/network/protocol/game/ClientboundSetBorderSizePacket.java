// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetBorderSizePacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetBorderSizePacket> STREAM_CODEC;
    private final double size;
    
    public ClientboundSetBorderSizePacket(final WorldBorder worldBorder) {
        this.size = worldBorder.getLerpTarget();
    }
    
    private ClientboundSetBorderSizePacket(final FriendlyByteBuf buffer) {
        this.size = buffer.readDouble();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeDouble(this.size);
    }
    
    @Override
    public PacketType<ClientboundSetBorderSizePacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_BORDER_SIZE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetBorderSize(this);
    }
    
    public double getSize() {
        return this.size;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetBorderSizePacket::write, ClientboundSetBorderSizePacket::new);
    }
}
