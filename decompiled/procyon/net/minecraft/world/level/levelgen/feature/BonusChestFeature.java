// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.Iterator;
import net.minecraft.world.level.block.state.BlockState;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.Direction;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Util;
import java.util.stream.IntStream;
import net.minecraft.world.level.ChunkPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class BonusChestFeature extends Feature<NoneFeatureConfiguration>
{
    public BonusChestFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        final RandomSource randomSource = context.random();
        final WorldGenLevel worldGenLevel = context.level();
        final ChunkPos chunkPos = new ChunkPos(context.origin());
        final IntArrayList list = Util.toShuffledList(IntStream.rangeClosed(chunkPos.getMinBlockX(), chunkPos.getMaxBlockX()), randomSource);
        final IntArrayList list2 = Util.toShuffledList(IntStream.rangeClosed(chunkPos.getMinBlockZ(), chunkPos.getMaxBlockZ()), randomSource);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Integer integer : list) {
            for (final Integer integer2 : list2) {
                mutableBlockPos.set(integer, 0, integer2);
                final BlockPos heightmapPos = worldGenLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mutableBlockPos);
                if (worldGenLevel.isEmptyBlock(heightmapPos) || worldGenLevel.getBlockState(heightmapPos).getCollisionShape(worldGenLevel, heightmapPos).isEmpty()) {
                    worldGenLevel.setBlock(heightmapPos, Blocks.CHEST.defaultBlockState(), 2);
                    RandomizableContainer.setBlockEntityLootTable(worldGenLevel, randomSource, heightmapPos, BuiltInLootTables.SPAWN_BONUS_CHEST);
                    final BlockState blockState = Blocks.TORCH.defaultBlockState();
                    for (final Direction direction : Direction.Plane.HORIZONTAL) {
                        final BlockPos blockPos = heightmapPos.relative(direction);
                        if (blockState.canSurvive(worldGenLevel, blockPos)) {
                            worldGenLevel.setBlock(blockPos, blockState, 2);
                        }
                    }
                    return true;
                }
            }
        }
        return false;
    }
}
