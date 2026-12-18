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

public class NoiseThresholdCountPlacement extends RepeatingPlacement
{
    public static final MapCodec<NoiseThresholdCountPlacement> CODEC;
    private final double noiseLevel;
    private final int belowNoise;
    private final int aboveNoise;
    
    private NoiseThresholdCountPlacement(final double noiseLevel, final int belowNoise, final int aboveNoise) {
        this.noiseLevel = noiseLevel;
        this.belowNoise = belowNoise;
        this.aboveNoise = aboveNoise;
    }
    
    public static NoiseThresholdCountPlacement of(final double noiseLevel, final int belowNoise, final int aboveNoise) {
        return new NoiseThresholdCountPlacement(noiseLevel, belowNoise, aboveNoise);
    }
    
    @Override
    protected int count(final RandomSource random, final BlockPos pos) {
        final double value = Biome.BIOME_INFO_NOISE.getValue(pos.getX() / 200.0, pos.getZ() / 200.0, false);
        return (value < this.noiseLevel) ? this.belowNoise : this.aboveNoise;
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.NOISE_THRESHOLD_COUNT;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.DOUBLE.fieldOf("noise_level").forGetter(placement -> placement.noiseLevel), Codec.INT.fieldOf("below_noise").forGetter(placement -> placement.belowNoise), Codec.INT.fieldOf("above_noise").forGetter(placement -> placement.aboveNoise)).apply(instance, NoiseThresholdCountPlacement::new));
    }
}
