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

public class TrapezoidHeight extends HeightProvider
{
    public static final MapCodec<TrapezoidHeight> CODEC;
    private static final Logger LOGGER;
    private final VerticalAnchor minInclusive;
    private final VerticalAnchor maxInclusive;
    private final int plateau;
    
    private TrapezoidHeight(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int plateau) {
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
        this.plateau = plateau;
    }
    
    public static TrapezoidHeight of(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int plateau) {
        return new TrapezoidHeight(minInclusive, maxInclusive, plateau);
    }
    
    public static TrapezoidHeight of(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
        return of(minInclusive, maxInclusive, 0);
    }
    
    @Override
    public int sample(final RandomSource random, final WorldGenerationContext context) {
        final int i = this.minInclusive.resolveY(context);
        final int i2 = this.maxInclusive.resolveY(context);
        if (i > i2) {
            TrapezoidHeight.LOGGER.warn("Empty height range: {}", this);
            return i;
        }
        final int i3 = i2 - i;
        if (this.plateau >= i3) {
            return Mth.randomBetweenInclusive(random, i, i2);
        }
        final int i4 = (i3 - this.plateau) / 2;
        final int i5 = i3 - i4;
        return i + Mth.randomBetweenInclusive(random, 0, i5) + Mth.randomBetweenInclusive(random, 0, i4);
    }
    
    @Override
    public HeightProviderType<?> getType() {
        return HeightProviderType.TRAPEZOID;
    }
    
    @Override
    public String toString() {
        return (this.plateau == 0) ? ("triangle (" + String.valueOf(this.minInclusive) + "-" + String.valueOf(this.maxInclusive)) : ("trapezoid(" + this.plateau + ") in [" + String.valueOf(this.minInclusive) + "-" + String.valueOf(this.maxInclusive));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(provider -> provider.minInclusive), VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(provider -> provider.maxInclusive), Codec.INT.optionalFieldOf("plateau", 0).forGetter(provider -> provider.plateau)).apply(instance, TrapezoidHeight::new));
        LOGGER = LogUtils.getLogger();
    }
}
