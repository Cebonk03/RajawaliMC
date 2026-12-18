// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.featuresize;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;
import com.mojang.serialization.MapCodec;

public class TwoLayersFeatureSize extends FeatureSize
{
    public static final MapCodec<TwoLayersFeatureSize> CODEC;
    private final int limit;
    private final int lowerSize;
    private final int upperSize;
    
    public TwoLayersFeatureSize(final int limit, final int lowerSize, final int upperSize) {
        this(limit, lowerSize, upperSize, OptionalInt.empty());
    }
    
    public TwoLayersFeatureSize(final int limit, final int lowerSize, final int upperSize, final OptionalInt minClippedHeight) {
        super(minClippedHeight);
        this.limit = limit;
        this.lowerSize = lowerSize;
        this.upperSize = upperSize;
    }
    
    @Override
    protected FeatureSizeType<?> type() {
        return FeatureSizeType.TWO_LAYERS_FEATURE_SIZE;
    }
    
    @Override
    public int getSizeAtHeight(final int height, final int midpoint) {
        return (midpoint < this.limit) ? this.lowerSize : this.upperSize;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.intRange(0, 81).fieldOf("limit").orElse(1).forGetter(twoLayersFeatureSize -> twoLayersFeatureSize.limit), Codec.intRange(0, 16).fieldOf("lower_size").orElse(0).forGetter(twoLayersFeatureSize -> twoLayersFeatureSize.lowerSize), Codec.intRange(0, 16).fieldOf("upper_size").orElse(1).forGetter(twoLayersFeatureSize -> twoLayersFeatureSize.upperSize), FeatureSize.minClippedHeightCodec()).apply(instance, TwoLayersFeatureSize::new));
    }
}
