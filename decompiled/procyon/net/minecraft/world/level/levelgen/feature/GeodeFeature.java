// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.material.FluidState;
import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;
import java.util.List;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import com.universeprojects.util.secureseed.WorldgenCryptoRandom;
import com.universeprojects.util.secureseed.Globals;
import com.universeprojects.config.UniverseConfig;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;

public class GeodeFeature extends Feature<GeodeConfiguration>
{
    private static final Direction[] DIRECTIONS;
    
    public GeodeFeature(final Codec<GeodeConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<GeodeConfiguration> context) {
        return this.place(context, false);
    }
    
    private boolean place(final FeaturePlaceContext<GeodeConfiguration> context, final boolean ignoreAir) {
        final GeodeConfiguration geodeConfiguration = context.config();
        final RandomSource randomSource = context.random();
        final BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        final int i = geodeConfiguration.minGenOffset;
        final int i2 = geodeConfiguration.maxGenOffset;
        final List<Pair<BlockPos, Integer>> list = (List<Pair<BlockPos, Integer>>)Lists.newLinkedList();
        final int i3 = geodeConfiguration.distributionPoints.sample(randomSource);
        final WorldgenRandom worldgenRandom = UniverseConfig.useSecureSeedLogic ? new WorldgenCryptoRandom(0, 0, Globals.Salt.GEODE_FEATURE, 0L) : new WorldgenRandom(new LegacyRandomSource(worldGenLevel.getSeed()));
        final NormalNoise normalNoise = NormalNoise.create(worldgenRandom, -4, 1.0);
        final List<BlockPos> list2 = (List<BlockPos>)Lists.newLinkedList();
        final double d = i3 / (double)geodeConfiguration.outerWallDistance.getMaxValue();
        final GeodeLayerSettings geodeLayerSettings = geodeConfiguration.geodeLayerSettings;
        final GeodeBlockSettings geodeBlockSettings = geodeConfiguration.geodeBlockSettings;
        final GeodeCrackSettings geodeCrackSettings = geodeConfiguration.geodeCrackSettings;
        final double d2 = 1.0 / Math.sqrt(geodeLayerSettings.filling);
        final double d3 = 1.0 / Math.sqrt(geodeLayerSettings.innerLayer + d);
        final double d4 = 1.0 / Math.sqrt(geodeLayerSettings.middleLayer + d);
        final double d5 = 1.0 / Math.sqrt(geodeLayerSettings.outerLayer + d);
        final double d6 = 1.0 / Math.sqrt(geodeCrackSettings.baseCrackSize + randomSource.nextDouble() / 2.0 + ((i3 > 3) ? d : 0.0));
        final boolean flag = randomSource.nextFloat() < geodeCrackSettings.generateCrackChance;
        int i4 = 0;
        for (int i5 = 0; i5 < i3; ++i5) {
            final int i6 = geodeConfiguration.outerWallDistance.sample(randomSource);
            final int i7 = geodeConfiguration.outerWallDistance.sample(randomSource);
            final int i8 = geodeConfiguration.outerWallDistance.sample(randomSource);
            final BlockPos blockPos2 = blockPos.offset(i6, i7, i8);
            final BlockState blockState = worldGenLevel.getBlockState(blockPos2);
            if (!ignoreAir && (blockState.isAir() || blockState.is(geodeBlockSettings.invalidBlocks)) && ++i4 > geodeConfiguration.invalidBlocksThreshold) {
                return false;
            }
            list.add(Pair.of(blockPos2, geodeConfiguration.pointOffset.sample(randomSource)));
        }
        if (flag) {
            final int i5 = randomSource.nextInt(4);
            final int i6 = i3 * 2 + 1;
            if (i5 == 0) {
                list2.add(blockPos.offset(i6, 7, 0));
                list2.add(blockPos.offset(i6, 5, 0));
                list2.add(blockPos.offset(i6, 1, 0));
            }
            else if (i5 == 1) {
                list2.add(blockPos.offset(0, 7, i6));
                list2.add(blockPos.offset(0, 5, i6));
                list2.add(blockPos.offset(0, 1, i6));
            }
            else if (i5 == 2) {
                list2.add(blockPos.offset(i6, 7, i6));
                list2.add(blockPos.offset(i6, 5, i6));
                list2.add(blockPos.offset(i6, 1, i6));
            }
            else {
                list2.add(blockPos.offset(0, 7, 0));
                list2.add(blockPos.offset(0, 5, 0));
                list2.add(blockPos.offset(0, 1, 0));
            }
        }
        final List<BlockPos> list3 = (List<BlockPos>)Lists.newArrayList();
        final Predicate<BlockState> predicate = Feature.isReplaceable(geodeConfiguration.geodeBlockSettings.cannotReplace);
        for (final BlockPos blockPos3 : BlockPos.betweenClosed(blockPos.offset(i, i, i), blockPos.offset(i2, i2, i2))) {
            final double d7 = normalNoise.getValue(blockPos3.getX(), blockPos3.getY(), blockPos3.getZ()) * geodeConfiguration.noiseMultiplier;
            double d8 = 0.0;
            double d9 = 0.0;
            for (final Pair<BlockPos, Integer> pair : list) {
                d8 += Mth.invSqrt(blockPos3.distSqr(pair.getFirst()) + pair.getSecond()) + d7;
            }
            for (final BlockPos blockPos4 : list2) {
                d9 += Mth.invSqrt(blockPos3.distSqr(blockPos4) + geodeCrackSettings.crackPointOffset) + d7;
            }
            if (d8 >= d5) {
                if (flag && d9 >= d6 && d8 < d2) {
                    this.safeSetBlock(worldGenLevel, blockPos3, Blocks.AIR.defaultBlockState(), predicate);
                    for (final Direction direction : GeodeFeature.DIRECTIONS) {
                        final BlockPos blockPos5 = blockPos3.relative(direction);
                        final FluidState fluidState = worldGenLevel.getFluidState(blockPos5);
                        if (!fluidState.isEmpty()) {
                            worldGenLevel.scheduleTick(blockPos5, fluidState.getType(), 0);
                        }
                    }
                }
                else if (d8 >= d2) {
                    this.safeSetBlock(worldGenLevel, blockPos3, geodeBlockSettings.fillingProvider.getState(randomSource, blockPos3), predicate);
                }
                else if (d8 >= d3) {
                    final boolean flag2 = randomSource.nextFloat() < geodeConfiguration.useAlternateLayer0Chance;
                    if (flag2) {
                        this.safeSetBlock(worldGenLevel, blockPos3, geodeBlockSettings.alternateInnerLayerProvider.getState(randomSource, blockPos3), predicate);
                    }
                    else {
                        this.safeSetBlock(worldGenLevel, blockPos3, geodeBlockSettings.innerLayerProvider.getState(randomSource, blockPos3), predicate);
                    }
                    if ((geodeConfiguration.placementsRequireLayer0Alternate && !flag2) || randomSource.nextFloat() >= geodeConfiguration.usePotentialPlacementsChance) {
                        continue;
                    }
                    list3.add(blockPos3.immutable());
                }
                else if (d8 >= d4) {
                    this.safeSetBlock(worldGenLevel, blockPos3, geodeBlockSettings.middleLayerProvider.getState(randomSource, blockPos3), predicate);
                }
                else {
                    if (d8 < d5) {
                        continue;
                    }
                    this.safeSetBlock(worldGenLevel, blockPos3, geodeBlockSettings.outerLayerProvider.getState(randomSource, blockPos3), predicate);
                }
            }
        }
        final List<BlockState> list4 = geodeBlockSettings.innerPlacements;
        final Iterator<BlockPos> iterator4 = list3.iterator();
        while (iterator4.hasNext()) {
            final BlockPos blockPos2 = iterator4.next();
            BlockState blockState = Util.getRandom(list4, randomSource);
            for (final Direction direction2 : GeodeFeature.DIRECTIONS) {
                if (blockState.hasProperty(BlockStateProperties.FACING)) {
                    blockState = ((StateHolder<O, BlockState>)blockState).setValue(BlockStateProperties.FACING, direction2);
                }
                final BlockPos blockPos6 = blockPos2.relative(direction2);
                final BlockState blockState2 = worldGenLevel.getBlockState(blockPos6);
                if (blockState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                    blockState = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, blockState2.getFluidState().isSource());
                }
                if (BuddingAmethystBlock.canClusterGrowAtState(blockState2)) {
                    this.safeSetBlock(worldGenLevel, blockPos6, blockState, predicate);
                    break;
                }
            }
        }
        return true;
    }
    
    public boolean placeIgnoringAir(final FeaturePlaceContext<GeodeConfiguration> context) {
        return this.place(context, true);
    }
    
    static {
        DIRECTIONS = Direction.VALUES;
    }
}
