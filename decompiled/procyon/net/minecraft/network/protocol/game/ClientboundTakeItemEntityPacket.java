// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundTakeItemEntityPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundTakeItemEntityPacket> STREAM_CODEC;
    private final int itemId;
    private final int playerId;
    private final int amount;
    
    public ClientboundTakeItemEntityPacket(final int itemId, final int playerId, final int amount) {
        this.itemId = itemId;
        this.playerId = playerId;
        this.amount = amount;
    }
    
    private ClientboundTakeItemEntityPacket(final FriendlyByteBuf buffer) {
        this.itemId = buffer.readVarInt();
        this.playerId = buffer.readVarInt();
        this.amount = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.itemId);
        buffer.writeVarInt(this.playerId);
        buffer.writeVarInt(this.amount);
    }
    
    @Override
    public PacketType<ClientboundTakeItemEntityPacket> type() {
        return GamePacketTypes.CLIENTBOUND_TAKE_ITEM_ENTITY;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleTakeItemEntity(this);
    }
    
    public int getItemId() {
        return this.itemId;
    }
    
    public int getPlayerId() {
        return this.playerId;
    }
    
    public int getAmount() {
        return this.amount;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundTakeItemEntityPacket::write, ClientboundTakeItemEntityPacket::new);
    }
}
