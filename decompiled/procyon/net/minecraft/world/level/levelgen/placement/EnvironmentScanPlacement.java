// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.function.BiPredicate;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.WorldGenLevel;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.core.Direction;

public class EnvironmentScanPlacement extends PlacementModifier
{
    private final Direction directionOfSearch;
    private final BlockPredicate targetCondition;
    private final BlockPredicate allowedSearchCondition;
    private final int maxSteps;
    public static final MapCodec<EnvironmentScanPlacement> CODEC;
    
    private EnvironmentScanPlacement(final Direction directionOfSearch, final BlockPredicate targetCondition, final BlockPredicate allowedSearchCondition, final int maxSteps) {
        this.directionOfSearch = directionOfSearch;
        this.targetCondition = targetCondition;
        this.allowedSearchCondition = allowedSearchCondition;
        this.maxSteps = maxSteps;
    }
    
    public static EnvironmentScanPlacement scanningFor(final Direction directionOfSearch, final BlockPredicate targetCondition, final BlockPredicate allowedSearchCondition, final int maxSteps) {
        return new EnvironmentScanPlacement(directionOfSearch, targetCondition, allowedSearchCondition, maxSteps);
    }
    
    public static EnvironmentScanPlacement scanningFor(final Direction directionOfSearch, final BlockPredicate targetCondition, final int maxSteps) {
        return scanningFor(directionOfSearch, targetCondition, BlockPredicate.alwaysTrue(), maxSteps);
    }
    
    @Override
    public Stream<BlockPos> getPositions(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        final WorldGenLevel level = context.getLevel();
        if (!((BiPredicate<WorldGenLevel, BlockPos.MutableBlockPos>)this.allowedSearchCondition).test(level, mutableBlockPos)) {
            return Stream.of(new BlockPos[0]);
        }
        for (int i = 0; i < this.maxSteps; ++i) {
            if (((BiPredicate<WorldGenLevel, BlockPos.MutableBlockPos>)this.targetCondition).test(level, mutableBlockPos)) {
                return (Stream<BlockPos>)Stream.of(mutableBlockPos);
            }
            mutableBlockPos.move(this.directionOfSearch);
            if (level.isOutsideBuildHeight(mutableBlockPos.getY())) {
                return Stream.of(new BlockPos[0]);
            }
            if (!((BiPredicate<WorldGenLevel, BlockPos.MutableBlockPos>)this.allowedSearchCondition).test(level, mutableBlockPos)) {
                break;
            }
        }
        return (Stream<BlockPos>)(((BiPredicate<WorldGenLevel, BlockPos.MutableBlockPos>)this.targetCondition).test(level, mutableBlockPos) ? Stream.of(mutableBlockPos) : Stream.of((BlockPos.MutableBlockPos[])new BlockPos[0]));
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.ENVIRONMENT_SCAN;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Direction.VERTICAL_CODEC.fieldOf("direction_of_search").forGetter(placement -> placement.directionOfSearch), BlockPredicate.CODEC.fieldOf("target_condition").forGetter(placement -> placement.targetCondition), BlockPredicate.CODEC.optionalFieldOf("allowed_search_condition", BlockPredicate.alwaysTrue()).forGetter(placement -> placement.allowedSearchCondition), Codec.intRange(1, 32).fieldOf("max_steps").forGetter(placement -> placement.maxSteps)).apply(instance, EnvironmentScanPlacement::new));
    }
}
