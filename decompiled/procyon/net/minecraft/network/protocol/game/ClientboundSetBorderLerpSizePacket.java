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

public class ClientboundSetBorderLerpSizePacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetBorderLerpSizePacket> STREAM_CODEC;
    private final double oldSize;
    private final double newSize;
    private final long lerpTime;
    
    public ClientboundSetBorderLerpSizePacket(final WorldBorder worldBorder) {
        this.oldSize = worldBorder.getSize();
        this.newSize = worldBorder.getLerpTarget();
        this.lerpTime = worldBorder.getLerpTime();
    }
    
    private ClientboundSetBorderLerpSizePacket(final FriendlyByteBuf buffer) {
        this.oldSize = buffer.readDouble();
        this.newSize = buffer.readDouble();
        this.lerpTime = buffer.readVarLong();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeDouble(this.oldSize);
        buffer.writeDouble(this.newSize);
        buffer.writeVarLong(this.lerpTime);
    }
    
    @Override
    public PacketType<ClientboundSetBorderLerpSizePacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_BORDER_LERP_SIZE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetBorderLerpSize(this);
    }
    
    public double getOldSize() {
        return this.oldSize;
    }
    
    public double getNewSize() {
        return this.newSize;
    }
    
    public long getLerpTime() {
        return this.lerpTime;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetBorderLerpSizePacket::write, ClientboundSetBorderLerpSizePacket::new);
    }
}
