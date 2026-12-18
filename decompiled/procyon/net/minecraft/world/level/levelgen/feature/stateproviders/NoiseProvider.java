// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import com.mojang.datafixers.kinds.App;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
import com.mojang.serialization.MapCodec;

public class NoiseProvider extends NoiseBasedStateProvider
{
    public static final MapCodec<NoiseProvider> CODEC;
    protected final List<BlockState> states;
    
    protected static <P extends NoiseProvider> Products.P4<RecordCodecBuilder.Mu<P>, Long, NormalNoise.NoiseParameters, Float, List<BlockState>> noiseProviderCodec(final RecordCodecBuilder.Instance<P> instance) {
        return NoiseBasedStateProvider.noiseCodec(instance).and((App<RecordCodecBuilder.Mu<P>, List<BlockState>>)ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("states").forGetter(noiseProvider -> noiseProvider.states));
    }
    
    public NoiseProvider(final long seed, final NormalNoise.NoiseParameters parameters, final float scale, final List<BlockState> states) {
        super(seed, parameters, scale);
        this.states = states;
    }
    
    @Override
    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.NOISE_PROVIDER;
    }
    
    @Override
    public BlockState getState(final RandomSource random, final BlockPos pos) {
        return this.getRandomState(this.states, pos, super.scale);
    }
    
    protected BlockState getRandomState(final List<BlockState> possibleStates, final BlockPos pos, final double delta) {
        final double noiseValue = this.getNoiseValue(pos, delta);
        return this.getRandomState(possibleStates, noiseValue);
    }
    
    protected BlockState getRandomState(final List<BlockState> possibleStates, final double delta) {
        final double d = Mth.clamp((1.0 + delta) / 2.0, 0.0, 0.9999);
        return possibleStates.get((int)(d * possibleStates.size()));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> noiseProviderCodec((RecordCodecBuilder.Instance<NoiseProvider>)instance).apply(instance, NoiseProvider::new));
    }
}
