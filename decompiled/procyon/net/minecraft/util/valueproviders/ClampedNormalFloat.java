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

public class ClampedNormalFloat extends FloatProvider
{
    public static final MapCodec<ClampedNormalFloat> CODEC;
    private final float mean;
    private final float deviation;
    private final float min;
    private final float max;
    
    public static ClampedNormalFloat of(final float mean, final float deviation, final float min, final float max) {
        return new ClampedNormalFloat(mean, deviation, min, max);
    }
    
    private ClampedNormalFloat(final float mean, final float deviation, final float min, final float max) {
        this.mean = mean;
        this.deviation = deviation;
        this.min = min;
        this.max = max;
    }
    
    @Override
    public float sample(final RandomSource random) {
        return sample(random, this.mean, this.deviation, this.min, this.max);
    }
    
    public static float sample(final RandomSource random, final float mean, final float deviation, final float min, final float max) {
        return Mth.clamp(Mth.normal(random, mean, deviation), min, max);
    }
    
    @Override
    public float getMinValue() {
        return this.min;
    }
    
    @Override
    public float getMaxValue() {
        return this.max;
    }
    
    @Override
    public FloatProviderType<?> getType() {
        return FloatProviderType.CLAMPED_NORMAL;
    }
    
    @Override
    public String toString() {
        return "normal(" + this.mean + ", " + this.deviation + ") in [" + this.min + "-" + this.max;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("mean").forGetter(clampedNormalFloat -> clampedNormalFloat.mean), Codec.FLOAT.fieldOf("deviation").forGetter(clampedNormalFloat -> clampedNormalFloat.deviation), Codec.FLOAT.fieldOf("min").forGetter(clampedNormalFloat -> clampedNormalFloat.min), Codec.FLOAT.fieldOf("max").forGetter(clampedNormalFloat -> clampedNormalFloat.max)).apply(instance, ClampedNormalFloat::new)).validate(clampedNormalFloat -> (clampedNormalFloat.max < clampedNormalFloat.min) ? DataResult.error(() -> "Max must be larger than min: [" + clampedNormalFloat.min + ", " + clampedNormalFloat.max) : DataResult.success(clampedNormalFloat));
    }
}
