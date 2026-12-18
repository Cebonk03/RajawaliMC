// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class SurfaceWaterDepthFilter extends PlacementFilter
{
    public static final MapCodec<SurfaceWaterDepthFilter> CODEC;
    private final int maxWaterDepth;
    
    private SurfaceWaterDepthFilter(final int maxWaterDepth) {
        this.maxWaterDepth = maxWaterDepth;
    }
    
    public static SurfaceWaterDepthFilter forMaxDepth(final int maxWaterDepth) {
        return new SurfaceWaterDepthFilter(maxWaterDepth);
    }
    
    @Override
    protected boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        final int height = context.getHeight(Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ());
        final int height2 = context.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
        return height2 - height <= this.maxWaterDepth;
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.SURFACE_WATER_DEPTH_FILTER;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.fieldOf("max_water_depth").forGetter(filter -> filter.maxWaterDepth)).apply(instance, SurfaceWaterDepthFilter::new));
    }
}
