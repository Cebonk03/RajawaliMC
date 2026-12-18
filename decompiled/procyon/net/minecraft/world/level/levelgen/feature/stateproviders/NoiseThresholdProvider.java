// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;

public class NoiseThresholdProvider extends NoiseBasedStateProvider
{
    public static final MapCodec<NoiseThresholdProvider> CODEC;
    private final float threshold;
    private final float highChance;
    private final BlockState defaultState;
    private final List<BlockState> lowStates;
    private final List<BlockState> highStates;
    
    public NoiseThresholdProvider(final long seed, final NormalNoise.NoiseParameters parameters, final float scale, final float threshold, final float highChance, final BlockState defaultState, final List<BlockState> lowStates, final List<BlockState> highStates) {
        super(seed, parameters, scale);
        this.threshold = threshold;
        this.highChance = highChance;
        this.defaultState = defaultState;
        this.lowStates = lowStates;
        this.highStates = highStates;
    }
    
    @Override
    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.NOISE_THRESHOLD_PROVIDER;
    }
    
    @Override
    public BlockState getState(final RandomSource random, final BlockPos pos) {
        final double noiseValue = this.getNoiseValue(pos, super.scale);
        if (noiseValue < this.threshold) {
            return Util.getRandom(this.lowStates, random);
        }
        return (random.nextFloat() < this.highChance) ? Util.getRandom(this.highStates, random) : this.defaultState;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> NoiseBasedStateProvider.noiseCodec((RecordCodecBuilder.Instance<NoiseBasedStateProvider>)instance).and((Products.P5<RecordCodecBuilder.Mu<NoiseBasedStateProvider>, Float, Float, BlockState, List, List>)instance.group(Codec.floatRange(-1.0f, 1.0f).fieldOf("threshold").forGetter(provider -> provider.threshold), Codec.floatRange(0.0f, 1.0f).fieldOf("high_chance").forGetter(provider -> provider.highChance), BlockState.CODEC.fieldOf("default_state").forGetter(provider -> provider.defaultState), ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("low_states").forGetter(provider -> provider.lowStates), ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("high_states").forGetter(provider -> provider.highStates))).apply(instance, NoiseThresholdProvider::new));
    }
}
