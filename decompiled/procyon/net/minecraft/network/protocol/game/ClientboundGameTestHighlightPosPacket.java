// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;

record ClientboundGameTestHighlightPosPacket(BlockPos absolutePos, BlockPos relativePos) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<ByteBuf, ClientboundGameTestHighlightPosPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundGameTestHighlightPosPacket> type() {
        return GamePacketTypes.CLIENTBOUND_GAME_TEST_HIGHLIGHT_POS;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleGameTestHighlightPos(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, BlockPos>)BlockPos.STREAM_CODEC, ClientboundGameTestHighlightPosPacket::absolutePos, (StreamCodec<? super ByteBuf, BlockPos>)BlockPos.STREAM_CODEC, ClientboundGameTestHighlightPosPacket::relativePos, ClientboundGameTestHighlightPosPacket::new);
    }
}
