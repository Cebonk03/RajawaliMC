// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import java.util.Iterator;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Direction;
import java.util.Optional;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.Function;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.Column;
import java.util.OptionalInt;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.UnderwaterMagmaConfiguration;

public class UnderwaterMagmaFeature extends Feature<UnderwaterMagmaConfiguration>
{
    public UnderwaterMagmaFeature(final Codec<UnderwaterMagmaConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<UnderwaterMagmaConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final UnderwaterMagmaConfiguration underwaterMagmaConfiguration = context.config();
        final RandomSource randomSource = context.random();
        final OptionalInt floorY = getFloorY(worldGenLevel, blockPos, underwaterMagmaConfiguration);
        if (floorY.isEmpty()) {
            return false;
        }
        final BlockPos blockPos2 = blockPos.atY(floorY.getAsInt());
        final Vec3i vec3i = new Vec3i(underwaterMagmaConfiguration.placementRadiusAroundFloor, underwaterMagmaConfiguration.placementRadiusAroundFloor, underwaterMagmaConfiguration.placementRadiusAroundFloor);
        final BoundingBox boundingBox = BoundingBox.fromCorners(blockPos2.subtract(vec3i), blockPos2.offset(vec3i));
        return BlockPos.betweenClosedStream(boundingBox).filter(blockPos2 -> randomSource.nextFloat() < underwaterMagmaConfiguration.placementProbabilityPerValidPosition).filter(blockPos2 -> this.isValidPlacement(worldGenLevel, blockPos2)).mapToInt(blockPos2 -> {
            worldGenLevel.setBlock(blockPos2, Blocks.MAGMA_BLOCK.defaultBlockState(), 2);
            return 1;
        }).sum() > 0;
    }
    
    private static OptionalInt getFloorY(final WorldGenLevel level, final BlockPos pos, final UnderwaterMagmaConfiguration config) {
        final Predicate<BlockState> predicate = blockState -> blockState.is(Blocks.WATER);
        final Predicate<BlockState> predicate2 = blockState -> !blockState.is(Blocks.WATER);
        final Optional<Column> optional = Column.scan(level, pos, config.floorSearchRange, predicate, predicate2);
        return optional.map((Function<? super Column, ? extends OptionalInt>)Column::getFloor).orElseGet(OptionalInt::empty);
    }
    
    private boolean isValidPlacement(final WorldGenLevel level, final BlockPos pos) {
        if (!isWaterOrAir(level.getBlockState(pos)) && !this.isVisibleFromOutside(level, pos.below(), Direction.UP)) {
            for (final Direction direction : Direction.Plane.HORIZONTAL) {
                if (this.isVisibleFromOutside(level, pos.relative(direction), direction.getOpposite())) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    private static boolean isWaterOrAir(final BlockState state) {
        return state.is(Blocks.WATER) || state.isAir();
    }
    
    private boolean isVisibleFromOutside(final LevelAccessor level, final BlockPos pos, final Direction face) {
        final BlockState blockState = level.getBlockState(pos);
        final VoxelShape faceOcclusionShape = blockState.getFaceOcclusionShape(face);
        return faceOcclusionShape == Shapes.empty() || !Block.isShapeFullBlock(faceOcclusionShape);
    }
}
