// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundContainerClosePacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundContainerClosePacket> STREAM_CODEC;
    private final int containerId;
    
    public ServerboundContainerClosePacket(final int containerId) {
        this.containerId = containerId;
    }
    
    private ServerboundContainerClosePacket(final FriendlyByteBuf buffer) {
        this.containerId = buffer.readContainerId();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeContainerId(this.containerId);
    }
    
    @Override
    public PacketType<ServerboundContainerClosePacket> type() {
        return GamePacketTypes.SERVERBOUND_CONTAINER_CLOSE;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleContainerClose(this);
    }
    
    public int getContainerId() {
        return this.containerId;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundContainerClosePacket::write, ServerboundContainerClosePacket::new);
    }
}
