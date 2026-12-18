// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class BiomeFilter extends PlacementFilter
{
    private static final BiomeFilter INSTANCE;
    public static MapCodec<BiomeFilter> CODEC;
    
    private BiomeFilter() {
    }
    
    public static BiomeFilter biome() {
        return BiomeFilter.INSTANCE;
    }
    
    @Override
    protected boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        final PlacedFeature placedFeature = context.topFeature().orElseThrow(() -> new IllegalStateException("Tried to biome check an unregistered feature, or a feature that should not restrict the biome"));
        final Holder<Biome> biome = context.getLevel().getBiome(pos);
        return context.generator().getBiomeGenerationSettings(biome).hasFeature(placedFeature);
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.BIOME_FILTER;
    }
    
    static {
        INSTANCE = new BiomeFilter();
        BiomeFilter.CODEC = MapCodec.unit(() -> BiomeFilter.INSTANCE);
    }
}
