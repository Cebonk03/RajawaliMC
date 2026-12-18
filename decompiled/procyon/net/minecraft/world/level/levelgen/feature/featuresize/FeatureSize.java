// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.featuresize;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Optional;
import java.util.function.Function;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;
import com.mojang.serialization.Codec;

public abstract class FeatureSize
{
    public static final Codec<FeatureSize> CODEC;
    protected static final int MAX_WIDTH = 16;
    protected final OptionalInt minClippedHeight;
    
    protected static <S extends FeatureSize> RecordCodecBuilder<S, OptionalInt> minClippedHeightCodec() {
        return Codec.intRange(0, 80).optionalFieldOf("min_clipped_height").xmap(optional -> optional.map(OptionalInt::of).orElse(OptionalInt.empty()), optionalInt -> optionalInt.isPresent() ? Optional.of(optionalInt.getAsInt()) : Optional.empty()).forGetter(size -> size.minClippedHeight);
    }
    
    public FeatureSize(final OptionalInt minClippedHeight) {
        this.minClippedHeight = minClippedHeight;
    }
    
    protected abstract FeatureSizeType<?> type();
    
    public abstract int getSizeAtHeight(final int p0, final int p1);
    
    public OptionalInt minClippedHeight() {
        return this.minClippedHeight;
    }
    
    static {
        CODEC = BuiltInRegistries.FEATURE_SIZE_TYPE.byNameCodec().dispatch((Function<? super FeatureSize, ? extends FeatureSizeType<?>>)FeatureSize::type, (Function<? super FeatureSizeType<?>, ? extends MapCodec<? extends FeatureSize>>)FeatureSizeType::codec);
    }
}
