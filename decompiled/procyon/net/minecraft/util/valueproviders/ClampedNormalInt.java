// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.DataResult;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class ClampedNormalInt extends IntProvider
{
    public static final MapCodec<ClampedNormalInt> CODEC;
    private final float mean;
    private final float deviation;
    private final int minInclusive;
    private final int maxInclusive;
    
    public static ClampedNormalInt of(final float mean, final float deviation, final int minInclusive, final int maxInclusive) {
        return new ClampedNormalInt(mean, deviation, minInclusive, maxInclusive);
    }
    
    private ClampedNormalInt(final float mean, final float deviation, final int minInclusive, final int maxInclusive) {
        this.mean = mean;
        this.deviation = deviation;
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
    }
    
    @Override
    public int sample(final RandomSource random) {
        return sample(random, this.mean, this.deviation, (float)this.minInclusive, (float)this.maxInclusive);
    }
    
    public static int sample(final RandomSource random, final float mean, final float deviation, final float minInclusive, final float maxInclusive) {
        return (int)Mth.clamp(Mth.normal(random, mean, deviation), minInclusive, maxInclusive);
    }
    
    @Override
    public int getMinValue() {
        return this.minInclusive;
    }
    
    @Override
    public int getMaxValue() {
        return this.maxInclusive;
    }
    
    @Override
    public IntProviderType<?> getType() {
        return IntProviderType.CLAMPED_NORMAL;
    }
    
    @Override
    public String toString() {
        return "normal(" + this.mean + ", " + this.deviation + ") in [" + this.minInclusive + "-" + this.maxInclusive;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("mean").forGetter(clampedNormalInt -> clampedNormalInt.mean), Codec.FLOAT.fieldOf("deviation").forGetter(clampedNormalInt -> clampedNormalInt.deviation), Codec.INT.fieldOf("min_inclusive").forGetter(clampedNormalInt -> clampedNormalInt.minInclusive), Codec.INT.fieldOf("max_inclusive").forGetter(clampedNormalInt -> clampedNormalInt.maxInclusive)).apply(instance, ClampedNormalInt::new)).validate(clampedNormalInt -> (clampedNormalInt.maxInclusive < clampedNormalInt.minInclusive) ? DataResult.error(() -> "Max must be larger than min: [" + clampedNormalInt.minInclusive + ", " + clampedNormalInt.maxInclusive) : DataResult.success(clampedNormalInt));
    }
}
