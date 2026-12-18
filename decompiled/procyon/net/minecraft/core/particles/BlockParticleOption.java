// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.IdMap;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.Codec;

public class BlockParticleOption implements ParticleOptions
{
    private static final Codec<BlockState> BLOCK_STATE_CODEC;
    private final ParticleType<BlockParticleOption> type;
    private final BlockState state;
    
    public static MapCodec<BlockParticleOption> codec(final ParticleType<BlockParticleOption> particleType) {
        return BlockParticleOption.BLOCK_STATE_CODEC.xmap(state -> new BlockParticleOption(particleType, state), state -> state.state).fieldOf("block_state");
    }
    
    public static StreamCodec<? super RegistryFriendlyByteBuf, BlockParticleOption> streamCodec(final ParticleType<BlockParticleOption> particleType) {
        return ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY).map(blockState -> new BlockParticleOption(particleType, blockState), blockParticleOption -> blockParticleOption.state);
    }
    
    public BlockParticleOption(final ParticleType<BlockParticleOption> type, final BlockState state) {
        this.type = type;
        this.state = state;
    }
    
    @Override
    public ParticleType<BlockParticleOption> getType() {
        return this.type;
    }
    
    public BlockState getState() {
        return this.state;
    }
    
    static {
        BLOCK_STATE_CODEC = Codec.withAlternative(BlockState.CODEC, BuiltInRegistries.BLOCK.byNameCodec(), Block::defaultBlockState);
    }
}
