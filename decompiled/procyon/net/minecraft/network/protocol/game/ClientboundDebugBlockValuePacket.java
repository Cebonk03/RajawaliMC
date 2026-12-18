// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;

record ClientboundDebugBlockValuePacket(BlockPos blockPos, DebugSubscription.Update<?> update) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundDebugBlockValuePacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundDebugBlockValuePacket> type() {
        return GamePacketTypes.CLIENTBOUND_DEBUG_BLOCK_VALUE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleDebugBlockValue(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, BlockPos>)BlockPos.STREAM_CODEC, ClientboundDebugBlockValuePacket::blockPos, (StreamCodec<? super RegistryFriendlyByteBuf, DebugSubscription.Update<?>>)DebugSubscription.Update.STREAM_CODEC, ClientboundDebugBlockValuePacket::update, ClientboundDebugBlockValuePacket::new);
    }
}
