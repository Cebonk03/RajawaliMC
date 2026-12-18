// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.DataResult;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class ClampedInt extends IntProvider
{
    public static final MapCodec<ClampedInt> CODEC;
    private final IntProvider source;
    private final int minInclusive;
    private final int maxInclusive;
    
    public static ClampedInt of(final IntProvider source, final int minInclusive, final int maxInclusive) {
        return new ClampedInt(source, minInclusive, maxInclusive);
    }
    
    public ClampedInt(final IntProvider source, final int minInclusive, final int maxInclusive) {
        this.source = source;
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
    }
    
    @Override
    public int sample(final RandomSource random) {
        return Mth.clamp(this.source.sample(random), this.minInclusive, this.maxInclusive);
    }
    
    @Override
    public int getMinValue() {
        return Math.max(this.minInclusive, this.source.getMinValue());
    }
    
    @Override
    public int getMaxValue() {
        return Math.min(this.maxInclusive, this.source.getMaxValue());
    }
    
    @Override
    public IntProviderType<?> getType() {
        return IntProviderType.CLAMPED;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(IntProvider.CODEC.fieldOf("source").forGetter(clampedInt -> clampedInt.source), Codec.INT.fieldOf("min_inclusive").forGetter(clampedInt -> clampedInt.minInclusive), Codec.INT.fieldOf("max_inclusive").forGetter(clampedInt -> clampedInt.maxInclusive)).apply(instance, ClampedInt::new)).validate(clampedInt -> (clampedInt.maxInclusive < clampedInt.minInclusive) ? DataResult.error(() -> "Max must be at least min, min_inclusive: " + clampedInt.minInclusive + ", max_inclusive: " + clampedInt.maxInclusive) : DataResult.success(clampedInt));
    }
}
