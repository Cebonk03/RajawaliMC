// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundMountScreenOpenPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundMountScreenOpenPacket> STREAM_CODEC;
    private final int containerId;
    private final int inventoryColumns;
    private final int entityId;
    
    public ClientboundMountScreenOpenPacket(final int containerId, final int inventoryColumns, final int entityId) {
        this.containerId = containerId;
        this.inventoryColumns = inventoryColumns;
        this.entityId = entityId;
    }
    
    private ClientboundMountScreenOpenPacket(final FriendlyByteBuf buffer) {
        this.containerId = buffer.readContainerId();
        this.inventoryColumns = buffer.readVarInt();
        this.entityId = buffer.readInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeContainerId(this.containerId);
        buffer.writeVarInt(this.inventoryColumns);
        buffer.writeInt(this.entityId);
    }
    
    @Override
    public PacketType<ClientboundMountScreenOpenPacket> type() {
        return GamePacketTypes.CLIENTBOUND_MOUNT_SCREEN_OPEN;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleMountScreenOpen(this);
    }
    
    public int getContainerId() {
        return this.containerId;
    }
    
    public int getInventoryColumns() {
        return this.inventoryColumns;
    }
    
    public int getEntityId() {
        return this.entityId;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundMountScreenOpenPacket::write, ClientboundMountScreenOpenPacket::new);
    }
}
