// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundContainerSetDataPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundContainerSetDataPacket> STREAM_CODEC;
    private final int containerId;
    private final int id;
    private final int value;
    
    public ClientboundContainerSetDataPacket(final int containerId, final int id, final int value) {
        this.containerId = containerId;
        this.id = id;
        this.value = value;
    }
    
    private ClientboundContainerSetDataPacket(final FriendlyByteBuf buffer) {
        this.containerId = buffer.readContainerId();
        this.id = buffer.readShort();
        this.value = buffer.readShort();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeContainerId(this.containerId);
        buffer.writeShort(this.id);
        buffer.writeShort(this.value);
    }
    
    @Override
    public PacketType<ClientboundContainerSetDataPacket> type() {
        return GamePacketTypes.CLIENTBOUND_CONTAINER_SET_DATA;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleContainerSetData(this);
    }
    
    public int getContainerId() {
        return this.containerId;
    }
    
    public int getId() {
        return this.id;
    }
    
    public int getValue() {
        return this.value;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundContainerSetDataPacket::write, ClientboundContainerSetDataPacket::new);
    }
}
