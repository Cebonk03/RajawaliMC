// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.chunk.ChunkGenerator;
import java.util.Iterator;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.Vec3i;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;

public class VegetationPatchFeature extends Feature<VegetationPatchConfiguration>
{
    public VegetationPatchFeature(final Codec<VegetationPatchConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<VegetationPatchConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final VegetationPatchConfiguration vegetationPatchConfiguration = context.config();
        final RandomSource randomSource = context.random();
        final BlockPos blockPos = context.origin();
        final Predicate<BlockState> predicate = blockState -> blockState.is(vegetationPatchConfiguration.replaceable);
        final int i = vegetationPatchConfiguration.xzRadius.sample(randomSource) + 1;
        final int i2 = vegetationPatchConfiguration.xzRadius.sample(randomSource) + 1;
        final Set<BlockPos> set = this.placeGroundPatch(worldGenLevel, vegetationPatchConfiguration, randomSource, blockPos, predicate, i, i2);
        this.distributeVegetation(context, worldGenLevel, vegetationPatchConfiguration, randomSource, set, i, i2);
        return !set.isEmpty();
    }
    
    protected Set<BlockPos> placeGroundPatch(final WorldGenLevel level, final VegetationPatchConfiguration config, final RandomSource random, final BlockPos pos, final Predicate<BlockState> state, final int xRadius, final int zRadius) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        final BlockPos.MutableBlockPos mutableBlockPos2 = mutableBlockPos.mutable();
        final Direction direction = config.surface.getDirection();
        final Direction opposite = direction.getOpposite();
        final Set<BlockPos> set = new HashSet<BlockPos>();
        for (int i = -xRadius; i <= xRadius; ++i) {
            final boolean flag = i == -xRadius || i == xRadius;
            for (int i2 = -zRadius; i2 <= zRadius; ++i2) {
                final boolean flag2 = i2 == -zRadius || i2 == zRadius;
                final boolean flag3 = flag || flag2;
                final boolean flag4 = flag && flag2;
                final boolean flag5 = flag3 && !flag4;
                if (!flag4 && (!flag5 || (config.extraEdgeColumnChance != 0.0f && random.nextFloat() <= config.extraEdgeColumnChance))) {
                    mutableBlockPos.setWithOffset(pos, i, 0, i2);
                    for (int i3 = 0; level.isStateAtPosition(mutableBlockPos, BlockBehaviour.BlockStateBase::isAir) && i3 < config.verticalRange; ++i3) {
                        mutableBlockPos.move(direction);
                    }
                    for (int var25 = 0; level.isStateAtPosition(mutableBlockPos, blockState1 -> !blockState1.isAir()) && var25 < config.verticalRange; ++var25) {
                        mutableBlockPos.move(opposite);
                    }
                    mutableBlockPos2.setWithOffset(mutableBlockPos, config.surface.getDirection());
                    final BlockState blockState = level.getBlockState(mutableBlockPos2);
                    if (level.isEmptyBlock(mutableBlockPos) && blockState.isFaceSturdy(level, mutableBlockPos2, config.surface.getDirection().getOpposite())) {
                        final int i4 = config.depth.sample(random) + ((config.extraBottomBlockChance > 0.0f && random.nextFloat() < config.extraBottomBlockChance) ? 1 : 0);
                        final BlockPos blockPos = mutableBlockPos2.immutable();
                        final boolean flag6 = this.placeGround(level, config, state, random, mutableBlockPos2, i4);
                        if (flag6) {
                            set.add(blockPos);
                        }
                    }
                }
            }
        }
        return set;
    }
    
    protected void distributeVegetation(final FeaturePlaceContext<VegetationPatchConfiguration> context, final WorldGenLevel level, final VegetationPatchConfiguration config, final RandomSource random, final Set<BlockPos> possiblePositions, final int xRadius, final int zRadius) {
        for (final BlockPos blockPos : possiblePositions) {
            if (config.vegetationChance > 0.0f && random.nextFloat() < config.vegetationChance) {
                this.placeVegetation(level, config, context.chunkGenerator(), random, blockPos);
            }
        }
    }
    
    protected boolean placeVegetation(final WorldGenLevel level, final VegetationPatchConfiguration config, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos pos) {
        return config.vegetationFeature.value().place(level, chunkGenerator, random, pos.relative(config.surface.getDirection().getOpposite()));
    }
    
    protected boolean placeGround(final WorldGenLevel level, final VegetationPatchConfiguration config, final Predicate<BlockState> replaceableBlocks, final RandomSource random, final BlockPos.MutableBlockPos mutablePos, final int maxDistance) {
        for (int i = 0; i < maxDistance; ++i) {
            final BlockState state = config.groundState.getState(random, mutablePos);
            final BlockState blockState = level.getBlockState(mutablePos);
            if (!state.is(blockState.getBlock())) {
                if (!replaceableBlocks.test(blockState)) {
                    return i != 0;
                }
                level.setBlock(mutablePos, state, 2);
                mutablePos.move(config.surface.getDirection());
            }
        }
        return true;
    }
}
