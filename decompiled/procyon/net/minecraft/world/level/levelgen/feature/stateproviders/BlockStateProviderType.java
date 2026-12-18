// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.stateproviders;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;

public class BlockStateProviderType<P extends BlockStateProvider>
{
    public static final BlockStateProviderType<SimpleStateProvider> SIMPLE_STATE_PROVIDER;
    public static final BlockStateProviderType<WeightedStateProvider> WEIGHTED_STATE_PROVIDER;
    public static final BlockStateProviderType<NoiseThresholdProvider> NOISE_THRESHOLD_PROVIDER;
    public static final BlockStateProviderType<NoiseProvider> NOISE_PROVIDER;
    public static final BlockStateProviderType<DualNoiseProvider> DUAL_NOISE_PROVIDER;
    public static final BlockStateProviderType<RotatedBlockProvider> ROTATED_BLOCK_PROVIDER;
    public static final BlockStateProviderType<RandomizedIntStateProvider> RANDOMIZED_INT_STATE_PROVIDER;
    private final MapCodec<P> codec;
    
    private static <P extends BlockStateProvider> BlockStateProviderType<P> register(final String name, final MapCodec<P> codec) {
        return Registry.register(BuiltInRegistries.BLOCKSTATE_PROVIDER_TYPE, name, new BlockStateProviderType<P>(codec));
    }
    
    private BlockStateProviderType(final MapCodec<P> codec) {
        this.codec = codec;
    }
    
    public MapCodec<P> codec() {
        return this.codec;
    }
    
    static {
        SIMPLE_STATE_PROVIDER = register("simple_state_provider", SimpleStateProvider.CODEC);
        WEIGHTED_STATE_PROVIDER = register("weighted_state_provider", WeightedStateProvider.CODEC);
        NOISE_THRESHOLD_PROVIDER = register("noise_threshold_provider", NoiseThresholdProvider.CODEC);
        NOISE_PROVIDER = register("noise_provider", NoiseProvider.CODEC);
        DUAL_NOISE_PROVIDER = register("dual_noise_provider", DualNoiseProvider.CODEC);
        ROTATED_BLOCK_PROVIDER = register("rotated_block_provider", RotatedBlockProvider.CODEC);
        RANDOMIZED_INT_STATE_PROVIDER = register("randomized_int_state_provider", RandomizedIntStateProvider.CODEC);
    }
}
