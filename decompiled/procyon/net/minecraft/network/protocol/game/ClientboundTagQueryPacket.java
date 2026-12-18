// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundTagQueryPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundTagQueryPacket> STREAM_CODEC;
    private final int transactionId;
    private final CompoundTag tag;
    
    public ClientboundTagQueryPacket(final int transactionId, final CompoundTag tag) {
        this.transactionId = transactionId;
        this.tag = tag;
    }
    
    private ClientboundTagQueryPacket(final FriendlyByteBuf buffer) {
        this.transactionId = buffer.readVarInt();
        this.tag = buffer.readNbt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.transactionId);
        buffer.writeNbt(this.tag);
    }
    
    @Override
    public PacketType<ClientboundTagQueryPacket> type() {
        return GamePacketTypes.CLIENTBOUND_TAG_QUERY;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleTagQueryPacket(this);
    }
    
    public int getTransactionId() {
        return this.transactionId;
    }
    
    public CompoundTag getTag() {
        return this.tag;
    }
    
    @Override
    public boolean isSkippable() {
        return true;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundTagQueryPacket::write, ClientboundTagQueryPacket::new);
    }
}
