/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

public class TreeFeature
extends Feature<TreeConfiguration> {
    @Block.UpdateFlags
    private static final int BLOCK_UPDATE_FLAGS = 19;
    private static transient /* synthetic */ String CwjbuNAXtp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TreeFeature(Codec<TreeConfiguration> codec) {
        super(codec);
    }

    public static boolean isVine(LevelSimulatedReader level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.is(Blocks.VINE));
    }

    public static boolean isAirOrLeaves(LevelSimulatedReader level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.isAir() || state.is(BlockTags.LEAVES));
    }

    private static void setBlockKnownShape(LevelWriter level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 19);
    }

    public static boolean validTreePos(LevelSimulatedReader level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.isAir() || state.is(BlockTags.REPLACEABLE_BY_TREES));
    }

    private boolean doPlace(WorldGenLevel level, RandomSource random, BlockPos pos, BiConsumer<BlockPos, BlockState> rootBlockSetter, BiConsumer<BlockPos, BlockState> trunkBlockSetter, FoliagePlacer.FoliageSetter foliageBlockSetter, TreeConfiguration config) {
        int treeHeight = config.trunkPlacer.getTreeHeight(random);
        int i = config.foliagePlacer.foliageHeight(random, treeHeight, config);
        int i1 = treeHeight - i;
        int i2 = config.foliagePlacer.foliageRadius(random, i1);
        BlockPos blockPos = config.rootPlacer.map(placer -> placer.getTrunkOrigin(pos, random)).orElse(pos);
        int min = Math.min(pos.getY(), blockPos.getY());
        int i3 = Math.max(pos.getY(), blockPos.getY()) + treeHeight + 1;
        if (min >= level.getMinY() + 1 && i3 <= level.getMaxY() + 1) {
            OptionalInt optionalInt = config.minimumSize.minClippedHeight();
            int maxFreeTreeHeight = this.getMaxFreeTreeHeight(level, treeHeight, blockPos, config);
            if (maxFreeTreeHeight >= treeHeight || !optionalInt.isEmpty() && maxFreeTreeHeight >= optionalInt.getAsInt()) {
                if (config.rootPlacer.isPresent() && !config.rootPlacer.get().placeRoots(level, rootBlockSetter, random, pos, blockPos, config)) {
                    return false;
                }
                List<FoliagePlacer.FoliageAttachment> list = config.trunkPlacer.placeTrunk(level, trunkBlockSetter, random, maxFreeTreeHeight, blockPos, config);
                list.forEach(attachment -> config.foliagePlacer.createFoliage(level, foliageBlockSetter, random, config, maxFreeTreeHeight, (FoliagePlacer.FoliageAttachment)attachment, i, i2));
                return true;
            }
            return false;
        }
        return false;
    }

    private int getMaxFreeTreeHeight(LevelSimulatedReader level, int trunkHeight, BlockPos topPosition, TreeConfiguration config) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i <= trunkHeight + 1; ++i) {
            int sizeAtHeight = config.minimumSize.getSizeAtHeight(trunkHeight, i);
            for (int i1 = -sizeAtHeight; i1 <= sizeAtHeight; ++i1) {
                for (int i2 = -sizeAtHeight; i2 <= sizeAtHeight; ++i2) {
                    mutableBlockPos.setWithOffset(topPosition, i1, i, i2);
                    if (config.trunkPlacer.isFree(level, mutableBlockPos) && (config.ignoreVines || !TreeFeature.isVine(level, mutableBlockPos))) continue;
                    return i - 2;
                }
            }
        }
        return trunkHeight;
    }

    @Override
    protected void setBlock(LevelWriter level, BlockPos pos, BlockState state) {
        TreeFeature.setBlockKnownShape(level, pos, state);
    }

    @Override
    public final boolean place(FeaturePlaceContext<TreeConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        RandomSource randomSource = context.random();
        BlockPos blockPos = context.origin();
        TreeConfiguration treeConfiguration = context.config();
        HashSet<BlockPos> set = Sets.newHashSet();
        HashSet<BlockPos> set1 = Sets.newHashSet();
        final HashSet<BlockPos> set2 = Sets.newHashSet();
        HashSet set3 = Sets.newHashSet();
        BiConsumer<BlockPos, BlockState> biConsumer = (pos, state) -> {
            set.add(pos.immutable());
            worldGenLevel.setBlock((BlockPos)pos, (BlockState)state, 19);
        };
        BiConsumer<BlockPos, BlockState> biConsumer1 = (pos, state) -> {
            set1.add(pos.immutable());
            worldGenLevel.setBlock((BlockPos)pos, (BlockState)state, 19);
        };
        FoliagePlacer.FoliageSetter foliageSetter = new FoliagePlacer.FoliageSetter(){
            private static transient /* synthetic */ String fQhaoZvqpf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public void set(BlockPos pos, BlockState state) {
                set2.add(pos.immutable());
                worldGenLevel.setBlock(pos, state, 19);
            }

            @Override
            public boolean isSet(BlockPos pos) {
                return set2.contains(pos);
            }
        };
        BiConsumer<BlockPos, BlockState> biConsumer2 = (pos, state) -> {
            set3.add(pos.immutable());
            worldGenLevel.setBlock((BlockPos)pos, (BlockState)state, 19);
        };
        boolean flag = this.doPlace(worldGenLevel, randomSource, blockPos, biConsumer, biConsumer1, foliageSetter, treeConfiguration);
        if (!(!flag || set1.isEmpty() && set2.isEmpty())) {
            if (!treeConfiguration.decorators.isEmpty()) {
                TreeDecorator.Context context1 = new TreeDecorator.Context(worldGenLevel, biConsumer2, randomSource, set1, set2, set);
                treeConfiguration.decorators.forEach(decorator -> decorator.place(context1));
            }
            return BoundingBox.encapsulatingPositions(Iterables.concat(set, set1, set2, set3)).map(box -> {
                DiscreteVoxelShape discreteVoxelShape = TreeFeature.updateLeaves(worldGenLevel, box, set1, set3, set);
                StructureTemplate.updateShapeAtEdge(worldGenLevel, 3, discreteVoxelShape, box.minX(), box.minY(), box.minZ());
                return true;
            }).orElse(false);
        }
        return false;
    }

    private static DiscreteVoxelShape updateLeaves(LevelAccessor level, BoundingBox box, Set<BlockPos> trunkPositions, Set<BlockPos> foliagePositions, Set<BlockPos> rootPositions) {
        BitSetDiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(box.getXSpan(), box.getYSpan(), box.getZSpan());
        int i = 7;
        ArrayList list = Lists.newArrayList();
        for (int i1 = 0; i1 < 7; ++i1) {
            list.add(Sets.newHashSet());
        }
        for (BlockPos blockPos : Lists.newArrayList(Sets.union(foliagePositions, rootPositions))) {
            if (!box.isInside(blockPos)) continue;
            ((DiscreteVoxelShape)discreteVoxelShape).fill(blockPos.getX() - box.minX(), blockPos.getY() - box.minY(), blockPos.getZ() - box.minZ());
        }
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int i2 = 0;
        ((Set)list.get(0)).addAll(trunkPositions);
        block2: while (true) {
            if (i2 >= 7 || !((Set)list.get(i2)).isEmpty()) {
                if (i2 >= 7) {
                    return discreteVoxelShape;
                }
                Iterator iterator = ((Set)list.get(i2)).iterator();
                BlockPos blockPos1 = (BlockPos)iterator.next();
                iterator.remove();
                if (!box.isInside(blockPos1)) continue;
                if (i2 != 0) {
                    BlockState blockState = level.getBlockState(blockPos1);
                    TreeFeature.setBlockKnownShape(level, blockPos1, (BlockState)blockState.setValue(BlockStateProperties.DISTANCE, i2));
                }
                ((DiscreteVoxelShape)discreteVoxelShape).fill(blockPos1.getX() - box.minX(), blockPos1.getY() - box.minY(), blockPos1.getZ() - box.minZ());
                Direction[] directionArray = Direction.VALUES;
                int n = directionArray.length;
                int n2 = 0;
                while (true) {
                    int min;
                    BlockState blockState1;
                    OptionalInt optionalDistanceAt;
                    int i5;
                    int i4;
                    int i3;
                    if (n2 >= n) continue block2;
                    Direction direction = directionArray[n2];
                    mutableBlockPos.setWithOffset((Vec3i)blockPos1, direction);
                    if (box.isInside(mutableBlockPos) && !((DiscreteVoxelShape)discreteVoxelShape).isFull(i3 = mutableBlockPos.getX() - box.minX(), i4 = mutableBlockPos.getY() - box.minY(), i5 = mutableBlockPos.getZ() - box.minZ()) && !(optionalDistanceAt = LeavesBlock.getOptionalDistanceAt(blockState1 = level.getBlockState(mutableBlockPos))).isEmpty() && (min = Math.min(optionalDistanceAt.getAsInt(), i2 + 1)) < 7) {
                        ((Set)list.get(min)).add(mutableBlockPos.immutable());
                        i2 = Math.min(i2, min);
                    }
                    ++n2;
                }
            }
            ++i2;
        }
    }

    public static List<BlockPos> getLowestTrunkOrRootOfTree(TreeDecorator.Context context) {
        ArrayList<BlockPos> list = Lists.newArrayList();
        ObjectArrayList<BlockPos> list1 = context.roots();
        ObjectArrayList<BlockPos> list2 = context.logs();
        if (list1.isEmpty()) {
            list.addAll(list2);
        } else if (!list2.isEmpty() && ((BlockPos)list1.get(0)).getY() == ((BlockPos)list2.get(0)).getY()) {
            list.addAll(list2);
            list.addAll(list1);
        } else {
            list.addAll(list1);
        }
        return list;
    }
}

