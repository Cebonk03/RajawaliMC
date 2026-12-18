// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import com.mojang.serialization.MapCodec;

public class SurfaceRelativeThresholdFilter extends PlacementFilter
{
    public static final MapCodec<SurfaceRelativeThresholdFilter> CODEC;
    private final Heightmap.Types heightmap;
    private final int minInclusive;
    private final int maxInclusive;
    
    private SurfaceRelativeThresholdFilter(final Heightmap.Types heightmap, final int minInclusive, final int maxInclusive) {
        this.heightmap = heightmap;
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
    }
    
    public static SurfaceRelativeThresholdFilter of(final Heightmap.Types heightmap, final int minInclusive, final int maxInclusive) {
        return new SurfaceRelativeThresholdFilter(heightmap, minInclusive, maxInclusive);
    }
    
    @Override
    protected boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        final long l = context.getHeight(this.heightmap, pos.getX(), pos.getZ());
        final long l2 = l + this.minInclusive;
        final long l3 = l + this.maxInclusive;
        return l2 <= pos.getY() && pos.getY() <= l3;
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.SURFACE_RELATIVE_THRESHOLD_FILTER;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Heightmap.Types.CODEC.fieldOf("heightmap").forGetter(filter -> filter.heightmap), Codec.INT.optionalFieldOf("min_inclusive", Integer.MIN_VALUE).forGetter(filter -> filter.minInclusive), Codec.INT.optionalFieldOf("max_inclusive", Integer.MAX_VALUE).forGetter(filter -> filter.maxInclusive)).apply(instance, SurfaceRelativeThresholdFilter::new));
    }
}
