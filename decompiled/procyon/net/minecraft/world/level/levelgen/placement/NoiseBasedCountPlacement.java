// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class NoiseBasedCountPlacement extends RepeatingPlacement
{
    public static final MapCodec<NoiseBasedCountPlacement> CODEC;
    private final int noiseToCountRatio;
    private final double noiseFactor;
    private final double noiseOffset;
    
    private NoiseBasedCountPlacement(final int noiseToCountRatio, final double noiseFactor, final double noiseOffset) {
        this.noiseToCountRatio = noiseToCountRatio;
        this.noiseFactor = noiseFactor;
        this.noiseOffset = noiseOffset;
    }
    
    public static NoiseBasedCountPlacement of(final int noiseToCountRatio, final double noiseFactor, final double noiseOffset) {
        return new NoiseBasedCountPlacement(noiseToCountRatio, noiseFactor, noiseOffset);
    }
    
    @Override
    protected int count(final RandomSource random, final BlockPos pos) {
        final double value = Biome.BIOME_INFO_NOISE.getValue(pos.getX() / this.noiseFactor, pos.getZ() / this.noiseFactor, false);
        return (int)Math.ceil((value + this.noiseOffset) * this.noiseToCountRatio);
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.NOISE_BASED_COUNT;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.fieldOf("noise_to_count_ratio").forGetter(placement -> placement.noiseToCountRatio), Codec.DOUBLE.fieldOf("noise_factor").forGetter(placement -> placement.noiseFactor), Codec.DOUBLE.fieldOf("noise_offset").orElse(0.0).forGetter(placement -> placement.noiseOffset)).apply(instance, NoiseBasedCountPlacement::new));
    }
}
