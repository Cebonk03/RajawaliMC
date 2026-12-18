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

public class ClientboundBlockDestructionPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundBlockDestructionPacket> STREAM_CODEC;
    private final int id;
    private final BlockPos pos;
    private final int progress;
    
    public ClientboundBlockDestructionPacket(final int id, final BlockPos pos, final int progress) {
        this.id = id;
        this.pos = pos;
        this.progress = progress;
    }
    
    private ClientboundBlockDestructionPacket(final FriendlyByteBuf buffer) {
        this.id = buffer.readVarInt();
        this.pos = buffer.readBlockPos();
        this.progress = buffer.readUnsignedByte();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.id);
        buffer.writeBlockPos(this.pos);
        buffer.writeByte(this.progress);
    }
    
    @Override
    public PacketType<ClientboundBlockDestructionPacket> type() {
        return GamePacketTypes.CLIENTBOUND_BLOCK_DESTRUCTION;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleBlockDestruction(this);
    }
    
    public int getId() {
        return this.id;
    }
    
    public BlockPos getPos() {
        return this.pos;
    }
    
    public int getProgress() {
        return this.progress;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundBlockDestructionPacket::write, ClientboundBlockDestructionPacket::new);
    }
}
