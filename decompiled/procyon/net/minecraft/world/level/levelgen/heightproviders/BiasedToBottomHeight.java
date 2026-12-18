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
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import org.slf4j.Logger;
import com.mojang.serialization.MapCodec;

public class BiasedToBottomHeight extends HeightProvider
{
    public static final MapCodec<BiasedToBottomHeight> CODEC;
    private static final Logger LOGGER;
    private final VerticalAnchor minInclusive;
    private final VerticalAnchor maxInclusive;
    private final int inner;
    
    private BiasedToBottomHeight(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int inner) {
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
        this.inner = inner;
    }
    
    public static BiasedToBottomHeight of(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int inner) {
        return new BiasedToBottomHeight(minInclusive, maxInclusive, inner);
    }
    
    @Override
    public int sample(final RandomSource random, final WorldGenerationContext context) {
        final int i = this.minInclusive.resolveY(context);
        final int i2 = this.maxInclusive.resolveY(context);
        if (i2 - i - this.inner + 1 <= 0) {
            BiasedToBottomHeight.LOGGER.warn("Empty height range: {}", this);
            return i;
        }
        final int randomInt = random.nextInt(i2 - i - this.inner + 1);
        return random.nextInt(randomInt + this.inner) + i;
    }
    
    @Override
    public HeightProviderType<?> getType() {
        return HeightProviderType.BIASED_TO_BOTTOM;
    }
    
    @Override
    public String toString() {
        return "biased[" + String.valueOf(this.minInclusive) + "-" + String.valueOf(this.maxInclusive) + " inner: " + this.inner;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(provider -> provider.minInclusive), VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(provider -> provider.maxInclusive), Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("inner", 1).forGetter(provider -> provider.inner)).apply(instance, BiasedToBottomHeight::new));
        LOGGER = LogUtils.getLogger();
    }
}
