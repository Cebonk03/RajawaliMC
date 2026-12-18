// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.state.properties.TestBlockMode;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;

record ServerboundSetTestBlockPacket(BlockPos position, TestBlockMode mode, String message) implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundSetTestBlockPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ServerboundSetTestBlockPacket> type() {
        return GamePacketTypes.SERVERBOUND_SET_TEST_BLOCK;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleSetTestBlock(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, BlockPos>)BlockPos.STREAM_CODEC, ServerboundSetTestBlockPacket::position, (StreamCodec<? super FriendlyByteBuf, TestBlockMode>)TestBlockMode.STREAM_CODEC, ServerboundSetTestBlockPacket::mode, (StreamCodec<? super FriendlyByteBuf, String>)ByteBufCodecs.STRING_UTF8, ServerboundSetTestBlockPacket::message, ServerboundSetTestBlockPacket::new);
    }
}
