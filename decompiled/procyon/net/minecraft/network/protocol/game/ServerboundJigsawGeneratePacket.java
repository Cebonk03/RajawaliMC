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

public class ServerboundJigsawGeneratePacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundJigsawGeneratePacket> STREAM_CODEC;
    private final BlockPos pos;
    private final int levels;
    private final boolean keepJigsaws;
    
    public ServerboundJigsawGeneratePacket(final BlockPos pos, final int levels, final boolean keepJigsaws) {
        this.pos = pos;
        this.levels = levels;
        this.keepJigsaws = keepJigsaws;
    }
    
    private ServerboundJigsawGeneratePacket(final FriendlyByteBuf buffer) {
        this.pos = buffer.readBlockPos();
        this.levels = buffer.readVarInt();
        this.keepJigsaws = buffer.readBoolean();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeBlockPos(this.pos);
        buffer.writeVarInt(this.levels);
        buffer.writeBoolean(this.keepJigsaws);
    }
    
    @Override
    public PacketType<ServerboundJigsawGeneratePacket> type() {
        return GamePacketTypes.SERVERBOUND_JIGSAW_GENERATE;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleJigsawGenerate(this);
    }
    
    public BlockPos getPos() {
        return this.pos;
    }
    
    public int levels() {
        return this.levels;
    }
    
    public boolean keepJigsaws() {
        return this.keepJigsaws;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundJigsawGeneratePacket::write, ServerboundJigsawGeneratePacket::new);
    }
}
