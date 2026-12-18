// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import com.mojang.logging.LogUtils;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Iterator;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import java.util.function.Predicate;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.EntityType;
import org.slf4j.Logger;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class MonsterRoomFeature extends Feature<NoneFeatureConfiguration>
{
    private static final Logger LOGGER;
    private static final EntityType<?>[] MOBS;
    private static final BlockState AIR;
    
    public MonsterRoomFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return this.place(context, false);
    }
    
    private boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context, final boolean ignoreRestrictions) {
        final Predicate<BlockState> predicate = Feature.isReplaceable(BlockTags.FEATURES_CANNOT_REPLACE);
        final BlockPos blockPos = context.origin();
        final RandomSource randomSource = context.random();
        final WorldGenLevel worldGenLevel = context.level();
        final int i = 3;
        final int i2 = randomSource.nextInt(2) + 2;
        final int i3 = -i2 - 1;
        final int i4 = i2 + 1;
        final int i5 = -1;
        final int i6 = 4;
        final int i7 = randomSource.nextInt(2) + 2;
        final int i8 = -i7 - 1;
        final int i9 = i7 + 1;
        int i10 = 0;
        for (int i11 = i3; i11 <= i4; ++i11) {
            for (int i12 = -1; i12 <= 4; ++i12) {
                for (int i13 = i8; i13 <= i9; ++i13) {
                    final BlockPos blockPos2 = blockPos.offset(i11, i12, i13);
                    final boolean isSolid = worldGenLevel.getBlockState(blockPos2).isSolid();
                    if (!ignoreRestrictions) {
                        if (i12 == -1 && !isSolid) {
                            return false;
                        }
                        if (i12 == 4 && !isSolid) {
                            return false;
                        }
                    }
                    if ((i11 == i3 || i11 == i4 || i13 == i8 || i13 == i9) && i12 == 0 && worldGenLevel.isEmptyBlock(blockPos2) && worldGenLevel.isEmptyBlock(blockPos2.above())) {
                        ++i10;
                    }
                }
            }
        }
        if (ignoreRestrictions || (i10 >= 1 && i10 <= 5)) {
            for (int i11 = i3; i11 <= i4; ++i11) {
                for (int i12 = 3; i12 >= -1; --i12) {
                    for (int i13 = i8; i13 <= i9; ++i13) {
                        final BlockPos blockPos1x = blockPos.offset(i11, i12, i13);
                        final BlockState blockState = worldGenLevel.getBlockState(blockPos1x);
                        if (i11 == i3 || i12 == -1 || i13 == i8 || i11 == i4 || i12 == 4 || i13 == i9) {
                            if (blockPos1x.getY() >= worldGenLevel.getMinY() && !worldGenLevel.getBlockState(blockPos1x.below()).isSolid()) {
                                worldGenLevel.setBlock(blockPos1x, MonsterRoomFeature.AIR, 2);
                            }
                            else if (blockState.isSolid() && !blockState.is(Blocks.CHEST)) {
                                if (i12 == -1 && randomSource.nextInt(4) != 0) {
                                    this.safeSetBlock(worldGenLevel, blockPos1x, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), predicate);
                                }
                                else {
                                    this.safeSetBlock(worldGenLevel, blockPos1x, Blocks.COBBLESTONE.defaultBlockState(), predicate);
                                }
                            }
                        }
                        else if (!blockState.is(Blocks.CHEST) && !blockState.is(Blocks.SPAWNER)) {
                            this.safeSetBlock(worldGenLevel, blockPos1x, MonsterRoomFeature.AIR, predicate);
                        }
                    }
                }
            }
            for (int i11 = 0; i11 < 2; ++i11) {
                for (int i12 = 0; i12 < 3; ++i12) {
                    final int i12x = blockPos.getX() + randomSource.nextInt(i2 * 2 + 1) - i2;
                    final int y = blockPos.getY();
                    final int i14 = blockPos.getZ() + randomSource.nextInt(i7 * 2 + 1) - i7;
                    final BlockPos blockPos3 = new BlockPos(i12x, y, i14);
                    if (worldGenLevel.isEmptyBlock(blockPos3)) {
                        int i15 = 0;
                        for (final Direction direction : Direction.Plane.HORIZONTAL) {
                            if (worldGenLevel.getBlockState(blockPos3.relative(direction)).isSolid()) {
                                ++i15;
                            }
                        }
                        if (i15 == 1) {
                            this.safeSetBlock(worldGenLevel, blockPos3, StructurePiece.reorient(worldGenLevel, blockPos3, Blocks.CHEST.defaultBlockState()), predicate);
                            RandomizableContainer.setBlockEntityLootTable(worldGenLevel, randomSource, blockPos3, BuiltInLootTables.SIMPLE_DUNGEON);
                            break;
                        }
                    }
                }
            }
            this.safeSetBlock(worldGenLevel, blockPos, Blocks.SPAWNER.defaultBlockState(), predicate);
            final BlockEntity blockEntity = worldGenLevel.getBlockEntity(blockPos);
            if (blockEntity instanceof final SpawnerBlockEntity spawnerBlockEntity) {
                spawnerBlockEntity.setEntityId(this.randomEntityId(randomSource), randomSource);
            }
            else {
                MonsterRoomFeature.LOGGER.error("Failed to fetch mob spawner entity at ({}, {}, {})", blockPos.getX(), blockPos.getY(), blockPos.getZ());
            }
            return true;
        }
        return false;
    }
    
    public boolean placeIgnoringRestrictions(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return this.place(context, true);
    }
    
    private EntityType<?> randomEntityId(final RandomSource random) {
        return Util.getRandom(MonsterRoomFeature.MOBS, random);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        MOBS = new EntityType[] { EntityType.SKELETON, EntityType.ZOMBIE, EntityType.ZOMBIE, EntityType.SPIDER };
        AIR = Blocks.CAVE_AIR.defaultBlockState();
    }
}
