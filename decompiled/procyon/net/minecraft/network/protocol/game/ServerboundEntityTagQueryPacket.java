// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundEntityTagQueryPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundEntityTagQueryPacket> STREAM_CODEC;
    private final int transactionId;
    private final int entityId;
    
    public ServerboundEntityTagQueryPacket(final int transactionId, final int entityId) {
        this.transactionId = transactionId;
        this.entityId = entityId;
    }
    
    private ServerboundEntityTagQueryPacket(final FriendlyByteBuf buffer) {
        this.transactionId = buffer.readVarInt();
        this.entityId = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.transactionId);
        buffer.writeVarInt(this.entityId);
    }
    
    @Override
    public PacketType<ServerboundEntityTagQueryPacket> type() {
        return GamePacketTypes.SERVERBOUND_ENTITY_TAG_QUERY;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleEntityTagQuery(this);
    }
    
    public int getTransactionId() {
        return this.transactionId;
    }
    
    public int getEntityId() {
        return this.entityId;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundEntityTagQueryPacket::write, ServerboundEntityTagQueryPacket::new);
    }
}
