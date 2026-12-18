// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundBlockEntityTagQueryPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundBlockEntityTagQueryPacket> STREAM_CODEC;
    private final int transactionId;
    private final BlockPos pos;
    
    public ServerboundBlockEntityTagQueryPacket(final int transactionId, final BlockPos pos) {
        this.transactionId = transactionId;
        this.pos = pos;
    }
    
    private ServerboundBlockEntityTagQueryPacket(final FriendlyByteBuf buffer) {
        this.transactionId = buffer.readVarInt();
        this.pos = buffer.readBlockPos();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.transactionId);
        buffer.writeBlockPos(this.pos);
    }
    
    @Override
    public PacketType<ServerboundBlockEntityTagQueryPacket> type() {
        return GamePacketTypes.SERVERBOUND_BLOCK_ENTITY_TAG_QUERY;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleBlockEntityTagQuery(this);
    }
    
    public int getTransactionId() {
        return this.transactionId;
    }
    
    public BlockPos getPos() {
        return this.pos;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundBlockEntityTagQueryPacket::write, ServerboundBlockEntityTagQueryPacket::new);
    }
}
