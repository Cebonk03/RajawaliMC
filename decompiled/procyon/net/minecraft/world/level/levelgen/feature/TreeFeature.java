// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.Iterator;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.Collection;
import com.google.common.collect.Lists;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import com.google.common.collect.Iterables;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import java.util.Set;
import com.google.common.collect.Sets;
import net.minecraft.core.Vec3i;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import java.util.function.BiConsumer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedReader;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class TreeFeature extends Feature<TreeConfiguration>
{
    @Block.UpdateFlags
    private static final int BLOCK_UPDATE_FLAGS = 19;
    
    public TreeFeature(final Codec<TreeConfiguration> codec) {
        super(codec);
    }
    
    public static boolean isVine(final LevelSimulatedReader level, final BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.is(Blocks.VINE));
    }
    
    public static boolean isAirOrLeaves(final LevelSimulatedReader level, final BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.isAir() || state.is(BlockTags.LEAVES));
    }
    
    private static void setBlockKnownShape(final LevelWriter level, final BlockPos pos, final BlockState state) {
        level.setBlock(pos, state, 19);
    }
    
    public static boolean validTreePos(final LevelSimulatedReader level, final BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.isAir() || state.is(BlockTags.REPLACEABLE_BY_TREES));
    }
    
    private boolean doPlace(final WorldGenLevel level, final RandomSource random, final BlockPos pos, final BiConsumer<BlockPos, BlockState> rootBlockSetter, final BiConsumer<BlockPos, BlockState> trunkBlockSetter, final FoliagePlacer.FoliageSetter foliageBlockSetter, final TreeConfiguration config) {
        final int treeHeight = config.trunkPlacer.getTreeHeight(random);
        final int i = config.foliagePlacer.foliageHeight(random, treeHeight, config);
        final int i2 = treeHeight - i;
        final int i3 = config.foliagePlacer.foliageRadius(random, i2);
        final BlockPos blockPos = config.rootPlacer.map(placer -> placer.getTrunkOrigin(pos, random)).orElse(pos);
        final int min = Math.min(pos.getY(), blockPos.getY());
        final int i4 = Math.max(pos.getY(), blockPos.getY()) + treeHeight + 1;
        if (min < level.getMinY() + 1 || i4 > level.getMaxY() + 1) {
            return false;
        }
        final OptionalInt optionalInt = config.minimumSize.minClippedHeight();
        final int maxFreeTreeHeight = this.getMaxFreeTreeHeight(level, treeHeight, blockPos, config);
        if (maxFreeTreeHeight < treeHeight && (optionalInt.isEmpty() || maxFreeTreeHeight < optionalInt.getAsInt())) {
            return false;
        }
        if (config.rootPlacer.isPresent() && !config.rootPlacer.get().placeRoots(level, rootBlockSetter, random, pos, blockPos, config)) {
            return false;
        }
        final List<FoliagePlacer.FoliageAttachment> list = config.trunkPlacer.placeTrunk(level, trunkBlockSetter, random, maxFreeTreeHeight, blockPos, config);
        list.forEach(attachment -> config.foliagePlacer.createFoliage(level, foliageBlockSetter, random, config, maxFreeTreeHeight, attachment, i, i2));
        return true;
    }
    
    private int getMaxFreeTreeHeight(final LevelSimulatedReader level, final int trunkHeight, final BlockPos topPosition, final TreeConfiguration config) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i <= trunkHeight + 1; ++i) {
            for (int sizeAtHeight = config.minimumSize.getSizeAtHeight(trunkHeight, i), i2 = -sizeAtHeight; i2 <= sizeAtHeight; ++i2) {
                for (int i3 = -sizeAtHeight; i3 <= sizeAtHeight; ++i3) {
                    mutableBlockPos.setWithOffset(topPosition, i2, i, i3);
                    if (!config.trunkPlacer.isFree(level, mutableBlockPos) || (!config.ignoreVines && isVine(level, mutableBlockPos))) {
                        return i - 2;
                    }
                }
            }
        }
        return trunkHeight;
    }
    
    @Override
    protected void setBlock(final LevelWriter level, final BlockPos pos, final BlockState state) {
        setBlockKnownShape(level, pos, state);
    }
    
    @Override
    public final boolean place(final FeaturePlaceContext<TreeConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        final BlockPos blockPos = context.origin();
        final TreeConfiguration treeConfiguration = context.config();
        final Set<BlockPos> set = (Set<BlockPos>)Sets.newHashSet();
        final Set<BlockPos> set2 = (Set<BlockPos>)Sets.newHashSet();
        final Set<BlockPos> set3 = (Set<BlockPos>)Sets.newHashSet();
        final Set<BlockPos> set4 = (Set<BlockPos>)Sets.newHashSet();
        final BiConsumer<BlockPos, BlockState> biConsumer = (pos, state) -> {
            set.add(pos.immutable());
            worldGenLevel.setBlock(pos, state, 19);
            return;
        };
        final BiConsumer<BlockPos, BlockState> biConsumer2 = (pos, state) -> {
            set1.add(pos.immutable());
            worldGenLevel.setBlock(pos, state, 19);
            return;
        };
        final FoliagePlacer.FoliageSetter foliageSetter = new FoliagePlacer.FoliageSetter(this) {
            @Override
            public void set(final BlockPos pos, final BlockState state) {
                set3.add(pos.immutable());
                worldGenLevel.setBlock(pos, state, 19);
            }
            
            @Override
            public boolean isSet(final BlockPos pos) {
                return set3.contains(pos);
            }
        };
        final BiConsumer<BlockPos, BlockState> biConsumer3 = (pos, state) -> {
            set3.add(pos.immutable());
            worldGenLevel.setBlock(pos, state, 19);
            return;
        };
        final boolean flag = this.doPlace(worldGenLevel, randomSource, blockPos, biConsumer, biConsumer2, foliageSetter, treeConfiguration);
        if (flag && (!set2.isEmpty() || !set3.isEmpty())) {
            if (!treeConfiguration.decorators.isEmpty()) {
                final TreeDecorator.Context context2 = new TreeDecorator.Context(worldGenLevel, biConsumer3, randomSource, set2, set3, set);
                treeConfiguration.decorators.forEach(decorator -> decorator.place(context1));
            }
            return BoundingBox.encapsulatingPositions(Iterables.concat((Iterable<? extends BlockPos>)set, (Iterable<? extends BlockPos>)set2, (Iterable<? extends BlockPos>)set3, (Iterable<? extends BlockPos>)set4)).map(box -> {
                final DiscreteVoxelShape discreteVoxelShape = updateLeaves(worldGenLevel, box, set1, set3, set);
                StructureTemplate.updateShapeAtEdge(worldGenLevel, 3, discreteVoxelShape, box.minX(), box.minY(), box.minZ());
                return true;
            }).orElse(false);
        }
        return false;
    }
    
    private static DiscreteVoxelShape updateLeaves(final LevelAccessor level, final BoundingBox box, final Set<BlockPos> trunkPositions, final Set<BlockPos> foliagePositions, final Set<BlockPos> rootPositions) {
        final DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(box.getXSpan(), box.getYSpan(), box.getZSpan());
        final int i = 7;
        final List<Set<BlockPos>> list = (List<Set<BlockPos>>)Lists.newArrayList();
        for (int i2 = 0; i2 < 7; ++i2) {
            list.add((Set<BlockPos>)Sets.newHashSet());
        }
        for (final BlockPos blockPos : Lists.newArrayList((Iterable<? extends BlockPos>)Sets.union((Set<?>)foliagePositions, (Set<?>)rootPositions))) {
            if (box.isInside(blockPos)) {
                discreteVoxelShape.fill(blockPos.getX() - box.minX(), blockPos.getY() - box.minY(), blockPos.getZ() - box.minZ());
            }
        }
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int i3 = 0;
        list.get(0).addAll(trunkPositions);
        while (true) {
            if (i3 >= 7 || !list.get(i3).isEmpty()) {
                if (i3 >= 7) {
                    break;
                }
                final Iterator<BlockPos> iterator = list.get(i3).iterator();
                final BlockPos blockPos2 = iterator.next();
                iterator.remove();
                if (!box.isInside(blockPos2)) {
                    continue;
                }
                if (i3 != 0) {
                    final BlockState blockState = level.getBlockState(blockPos2);
                    setBlockKnownShape(level, blockPos2, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)BlockStateProperties.DISTANCE, i3));
                }
                discreteVoxelShape.fill(blockPos2.getX() - box.minX(), blockPos2.getY() - box.minY(), blockPos2.getZ() - box.minZ());
                for (final Direction direction : Direction.VALUES) {
                    mutableBlockPos.setWithOffset(blockPos2, direction);
                    if (box.isInside(mutableBlockPos)) {
                        final int i4 = mutableBlockPos.getX() - box.minX();
                        final int i5 = mutableBlockPos.getY() - box.minY();
                        final int i6 = mutableBlockPos.getZ() - box.minZ();
                        if (!discreteVoxelShape.isFull(i4, i5, i6)) {
                            final BlockState blockState2 = level.getBlockState(mutableBlockPos);
                            final OptionalInt optionalDistanceAt = LeavesBlock.getOptionalDistanceAt(blockState2);
                            if (!optionalDistanceAt.isEmpty()) {
                                final int min = Math.min(optionalDistanceAt.getAsInt(), i3 + 1);
                                if (min < 7) {
                                    list.get(min).add(mutableBlockPos.immutable());
                                    i3 = Math.min(i3, min);
                                }
                            }
                        }
                    }
                }
            }
            else {
                ++i3;
            }
        }
        return discreteVoxelShape;
    }
    
    public static List<BlockPos> getLowestTrunkOrRootOfTree(final TreeDecorator.Context context) {
        final List<BlockPos> list = (List<BlockPos>)Lists.newArrayList();
        final List<BlockPos> list2 = context.roots();
        final List<BlockPos> list3 = context.logs();
        if (list2.isEmpty()) {
            list.addAll(list3);
        }
        else if (!list3.isEmpty() && list2.get(0).getY() == list3.get(0).getY()) {
            list.addAll(list3);
            list.addAll(list2);
        }
        else {
            list.addAll(list2);
        }
        return list;
    }
}
