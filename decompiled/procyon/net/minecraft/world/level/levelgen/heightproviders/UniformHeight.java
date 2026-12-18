// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.logging.LogUtils;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.util.RandomSource;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import org.slf4j.Logger;
import com.mojang.serialization.MapCodec;

public class UniformHeight extends HeightProvider
{
    public static final MapCodec<UniformHeight> CODEC;
    private static final Logger LOGGER;
    private final VerticalAnchor minInclusive;
    private final VerticalAnchor maxInclusive;
    private final LongSet warnedFor;
    
    private UniformHeight(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
        this.warnedFor = new LongOpenHashSet();
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
    }
    
    public static UniformHeight of(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
        return new UniformHeight(minInclusive, maxInclusive);
    }
    
    @Override
    public int sample(final RandomSource random, final WorldGenerationContext context) {
        final int i = this.minInclusive.resolveY(context);
        final int i2 = this.maxInclusive.resolveY(context);
        if (i > i2) {
            if (this.warnedFor.add((long)i << 32 | (long)i2)) {
                UniformHeight.LOGGER.warn("Empty height range: {}", this);
            }
            return i;
        }
        return Mth.randomBetweenInclusive(random, i, i2);
    }
    
    @Override
    public HeightProviderType<?> getType() {
        return HeightProviderType.UNIFORM;
    }
    
    @Override
    public String toString() {
        return "[" + String.valueOf(this.minInclusive) + "-" + String.valueOf(this.maxInclusive);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(provider -> provider.minInclusive), VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(provider -> provider.maxInclusive)).apply(instance, UniformHeight::new));
        LOGGER = LogUtils.getLogger();
    }
}
