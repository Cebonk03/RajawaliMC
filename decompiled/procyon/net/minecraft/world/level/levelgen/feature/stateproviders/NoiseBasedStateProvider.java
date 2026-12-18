// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.stateproviders;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import com.mojang.datafixers.kinds.App;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public abstract class NoiseBasedStateProvider extends BlockStateProvider
{
    protected final long seed;
    protected final NormalNoise.NoiseParameters parameters;
    protected final float scale;
    protected final NormalNoise noise;
    
    protected static <P extends NoiseBasedStateProvider> Products.P3<RecordCodecBuilder.Mu<P>, Long, NormalNoise.NoiseParameters, Float> noiseCodec(final RecordCodecBuilder.Instance<P> instance) {
        return instance.group((App<RecordCodecBuilder.Mu<P>, Long>)Codec.LONG.fieldOf("seed").forGetter(provider -> provider.seed), (App<RecordCodecBuilder.Mu<P>, NormalNoise.NoiseParameters>)NormalNoise.NoiseParameters.DIRECT_CODEC.fieldOf("noise").forGetter(provider -> provider.parameters), (App<RecordCodecBuilder.Mu<P>, Float>)ExtraCodecs.POSITIVE_FLOAT.fieldOf("scale").forGetter(provider -> provider.scale));
    }
    
    protected NoiseBasedStateProvider(final long seed, final NormalNoise.NoiseParameters parameters, final float scale) {
        this.seed = seed;
        this.parameters = parameters;
        this.scale = scale;
        this.noise = NormalNoise.create(new WorldgenRandom(new LegacyRandomSource(seed)), parameters);
    }
    
    protected double getNoiseValue(final BlockPos pos, final double delta) {
        return this.noise.getValue(pos.getX() * delta, pos.getY() * delta, pos.getZ() * delta);
    }
}
