// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.heightproviders.TrapezoidHeight;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import com.mojang.serialization.MapCodec;

public class HeightRangePlacement extends PlacementModifier
{
    public static final MapCodec<HeightRangePlacement> CODEC;
    private final HeightProvider height;
    
    private HeightRangePlacement(final HeightProvider height) {
        this.height = height;
    }
    
    public static HeightRangePlacement of(final HeightProvider height) {
        return new HeightRangePlacement(height);
    }
    
    public static HeightRangePlacement uniform(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
        return of(UniformHeight.of(minInclusive, maxInclusive));
    }
    
    public static HeightRangePlacement triangle(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
        return of(TrapezoidHeight.of(minInclusive, maxInclusive));
    }
    
    @Override
    public Stream<BlockPos> getPositions(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        return Stream.of(pos.atY(this.height.sample(random, context)));
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.HEIGHT_RANGE;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(HeightProvider.CODEC.fieldOf("height").forGetter(placement -> placement.height)).apply(instance, HeightRangePlacement::new));
    }
}
