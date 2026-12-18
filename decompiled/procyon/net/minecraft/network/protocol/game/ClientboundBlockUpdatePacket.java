// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.core.IdMap;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundBlockUpdatePacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundBlockUpdatePacket> STREAM_CODEC;
    private final BlockPos pos;
    public final BlockState blockState;
    
    public ClientboundBlockUpdatePacket(final BlockPos pos, final BlockState blockState) {
        this.pos = pos;
        this.blockState = blockState;
    }
    
    public ClientboundBlockUpdatePacket(final BlockGetter level, final BlockPos pos) {
        this(pos, level.getBlockState(pos));
    }
    
    @Override
    public PacketType<ClientboundBlockUpdatePacket> type() {
        return GamePacketTypes.CLIENTBOUND_BLOCK_UPDATE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleBlockUpdate(this);
    }
    
    public BlockState getBlockState() {
        return this.blockState;
    }
    
    public BlockPos getPos() {
        return this.pos;
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, BlockPos>)BlockPos.STREAM_CODEC, ClientboundBlockUpdatePacket::getPos, (StreamCodec<? super RegistryFriendlyByteBuf, BlockState>)ByteBufCodecs.idMapper((IdMap<T2>)Block.BLOCK_STATE_REGISTRY), ClientboundBlockUpdatePacket::getBlockState, ClientboundBlockUpdatePacket::new);
    }
}
