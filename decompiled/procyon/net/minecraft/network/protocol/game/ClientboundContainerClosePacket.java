// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundContainerClosePacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundContainerClosePacket> STREAM_CODEC;
    private final int containerId;
    
    public ClientboundContainerClosePacket(final int containerId) {
        this.containerId = containerId;
    }
    
    private ClientboundContainerClosePacket(final FriendlyByteBuf buffer) {
        this.containerId = buffer.readContainerId();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeContainerId(this.containerId);
    }
    
    @Override
    public PacketType<ClientboundContainerClosePacket> type() {
        return GamePacketTypes.CLIENTBOUND_CONTAINER_CLOSE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleContainerClose(this);
    }
    
    public int getContainerId() {
        return this.containerId;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundContainerClosePacket::write, ClientboundContainerClosePacket::new);
    }
}
