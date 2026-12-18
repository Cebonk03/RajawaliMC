// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class RarityFilter extends PlacementFilter
{
    public static final MapCodec<RarityFilter> CODEC;
    private final int chance;
    
    private RarityFilter(final int chance) {
        this.chance = chance;
    }
    
    public static RarityFilter onAverageOnceEvery(final int chance) {
        return new RarityFilter(chance);
    }
    
    @Override
    protected boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        return random.nextFloat() < 1.0f / this.chance;
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.RARITY_FILTER;
    }
    
    static {
        CODEC = ExtraCodecs.POSITIVE_INT.fieldOf("chance").xmap((Function<? super Integer, ? extends RarityFilter>)RarityFilter::new, filter -> filter.chance);
    }
}
