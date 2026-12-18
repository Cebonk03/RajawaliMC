// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.collect.Lists;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.util.InclusiveRange;
import com.mojang.serialization.MapCodec;

public class DualNoiseProvider extends NoiseProvider
{
    public static final MapCodec<DualNoiseProvider> CODEC;
    private final InclusiveRange<Integer> variety;
    private final NormalNoise.NoiseParameters slowNoiseParameters;
    private final float slowScale;
    private final NormalNoise slowNoise;
    
    public DualNoiseProvider(final InclusiveRange<Integer> variety, final NormalNoise.NoiseParameters slowNoiseParameters, final float slowScale, final long seed, final NormalNoise.NoiseParameters parameters, final float scale, final List<BlockState> states) {
        super(seed, parameters, scale, states);
        this.variety = variety;
        this.slowNoiseParameters = slowNoiseParameters;
        this.slowScale = slowScale;
        this.slowNoise = NormalNoise.create(new WorldgenRandom(new LegacyRandomSource(seed)), slowNoiseParameters);
    }
    
    @Override
    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.DUAL_NOISE_PROVIDER;
    }
    
    @Override
    public BlockState getState(final RandomSource random, final BlockPos pos) {
        final double slowNoiseValue = this.getSlowNoiseValue(pos);
        final int i = (int)Mth.clampedMap(slowNoiseValue, -1.0, 1.0, this.variety.minInclusive(), this.variety.maxInclusive() + 1);
        final List<BlockState> list = (List<BlockState>)Lists.newArrayListWithCapacity(i);
        for (int i2 = 0; i2 < i; ++i2) {
            list.add(this.getRandomState(super.states, this.getSlowNoiseValue(pos.offset(i2 * 54545, 0, i2 * 34234))));
        }
        return this.getRandomState(list, pos, super.scale);
    }
    
    protected double getSlowNoiseValue(final BlockPos pos) {
        return this.slowNoise.getValue(pos.getX() * this.slowScale, pos.getY() * this.slowScale, pos.getZ() * this.slowScale);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(InclusiveRange.codec(Codec.INT, 1, 64).fieldOf("variety").forGetter(provider -> provider.variety), NormalNoise.NoiseParameters.DIRECT_CODEC.fieldOf("slow_noise").forGetter(provider -> provider.slowNoiseParameters), ExtraCodecs.POSITIVE_FLOAT.fieldOf("slow_scale").forGetter(provider -> provider.slowScale)).and(NoiseProvider.noiseProviderCodec((RecordCodecBuilder.Instance<NoiseProvider>)instance)).apply(instance, DualNoiseProvider::new));
    }
}
