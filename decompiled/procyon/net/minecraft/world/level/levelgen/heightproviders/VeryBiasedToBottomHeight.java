// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.logging.LogUtils;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import org.slf4j.Logger;
import com.mojang.serialization.MapCodec;

public class VeryBiasedToBottomHeight extends HeightProvider
{
    public static final MapCodec<VeryBiasedToBottomHeight> CODEC;
    private static final Logger LOGGER;
    private final VerticalAnchor minInclusive;
    private final VerticalAnchor maxInclusive;
    private final int inner;
    
    private VeryBiasedToBottomHeight(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int inner) {
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
        this.inner = inner;
    }
    
    public static VeryBiasedToBottomHeight of(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int inner) {
        return new VeryBiasedToBottomHeight(minInclusive, maxInclusive, inner);
    }
    
    @Override
    public int sample(final RandomSource random, final WorldGenerationContext context) {
        final int i = this.minInclusive.resolveY(context);
        final int i2 = this.maxInclusive.resolveY(context);
        if (i2 - i - this.inner + 1 <= 0) {
            VeryBiasedToBottomHeight.LOGGER.warn("Empty height range: {}", this);
            return i;
        }
        final int randomInt = Mth.nextInt(random, i + this.inner, i2);
        final int randomInt2 = Mth.nextInt(random, i, randomInt - 1);
        return Mth.nextInt(random, i, randomInt2 - 1 + this.inner);
    }
    
    @Override
    public HeightProviderType<?> getType() {
        return HeightProviderType.VERY_BIASED_TO_BOTTOM;
    }
    
    @Override
    public String toString() {
        return "biased[" + String.valueOf(this.minInclusive) + "-" + String.valueOf(this.maxInclusive) + " inner: " + this.inner;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(provider -> provider.minInclusive), VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(provider -> provider.maxInclusive), Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("inner", 1).forGetter(provider -> provider.inner)).apply(instance, VeryBiasedToBottomHeight::new));
        LOGGER = LogUtils.getLogger();
    }
}
