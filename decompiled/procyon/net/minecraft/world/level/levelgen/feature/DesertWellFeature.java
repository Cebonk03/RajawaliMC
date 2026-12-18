// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.util.RandomSource;
import java.util.Iterator;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class DesertWellFeature extends Feature<NoneFeatureConfiguration>
{
    private static final BlockStatePredicate IS_SAND;
    private final BlockState sand;
    private final BlockState sandSlab;
    private final BlockState sandstone;
    private final BlockState water;
    
    public DesertWellFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
        this.sand = Blocks.SAND.defaultBlockState();
        this.sandSlab = Blocks.SANDSTONE_SLAB.defaultBlockState();
        this.sandstone = Blocks.SANDSTONE.defaultBlockState();
        this.water = Blocks.WATER.defaultBlockState();
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel worldGenLevel;
        BlockPos blockPos;
        for (worldGenLevel = context.level(), blockPos = context.origin(), blockPos = blockPos.above(); worldGenLevel.isEmptyBlock(blockPos) && blockPos.getY() > worldGenLevel.getMinY() + 2; blockPos = blockPos.below()) {}
        if (!DesertWellFeature.IS_SAND.test(worldGenLevel.getBlockState(blockPos))) {
            return false;
        }
        for (int i = -2; i <= 2; ++i) {
            for (int i2 = -2; i2 <= 2; ++i2) {
                if (worldGenLevel.isEmptyBlock(blockPos.offset(i, -1, i2)) && worldGenLevel.isEmptyBlock(blockPos.offset(i, -2, i2))) {
                    return false;
                }
            }
        }
        for (int i = -2; i <= 0; ++i) {
            for (int i1x = -2; i1x <= 2; ++i1x) {
                for (int i3 = -2; i3 <= 2; ++i3) {
                    worldGenLevel.setBlock(blockPos.offset(i1x, i, i3), this.sandstone, 2);
                }
            }
        }
        worldGenLevel.setBlock(blockPos, this.water, 2);
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            worldGenLevel.setBlock(blockPos.relative(direction), this.water, 2);
        }
        final BlockPos blockPos2 = blockPos.below();
        worldGenLevel.setBlock(blockPos2, this.sand, 2);
        for (final Direction direction2 : Direction.Plane.HORIZONTAL) {
            worldGenLevel.setBlock(blockPos2.relative(direction2), this.sand, 2);
        }
        for (int i1x = -2; i1x <= 2; ++i1x) {
            for (int i3 = -2; i3 <= 2; ++i3) {
                if (i1x == -2 || i1x == 2 || i3 == -2 || i3 == 2) {
                    worldGenLevel.setBlock(blockPos.offset(i1x, 1, i3), this.sandstone, 2);
                }
            }
        }
        worldGenLevel.setBlock(blockPos.offset(2, 1, 0), this.sandSlab, 2);
        worldGenLevel.setBlock(blockPos.offset(-2, 1, 0), this.sandSlab, 2);
        worldGenLevel.setBlock(blockPos.offset(0, 1, 2), this.sandSlab, 2);
        worldGenLevel.setBlock(blockPos.offset(0, 1, -2), this.sandSlab, 2);
        for (int i1x = -1; i1x <= 1; ++i1x) {
            for (int i2x = -1; i2x <= 1; ++i2x) {
                if (i1x == 0 && i2x == 0) {
                    worldGenLevel.setBlock(blockPos.offset(i1x, 4, i2x), this.sandstone, 2);
                }
                else {
                    worldGenLevel.setBlock(blockPos.offset(i1x, 4, i2x), this.sandSlab, 2);
                }
            }
        }
        for (int i1x = 1; i1x <= 3; ++i1x) {
            worldGenLevel.setBlock(blockPos.offset(-1, i1x, -1), this.sandstone, 2);
            worldGenLevel.setBlock(blockPos.offset(-1, i1x, 1), this.sandstone, 2);
            worldGenLevel.setBlock(blockPos.offset(1, i1x, -1), this.sandstone, 2);
            worldGenLevel.setBlock(blockPos.offset(1, i1x, 1), this.sandstone, 2);
        }
        final List<BlockPos> list = List.of(blockPos, blockPos.east(), blockPos.south(), blockPos.west(), blockPos.north());
        final RandomSource randomSource = context.random();
        placeSusSand(worldGenLevel, Util.getRandom(list, randomSource).below(1));
        placeSusSand(worldGenLevel, Util.getRandom(list, randomSource).below(2));
        return true;
    }
    
    private static void placeSusSand(final WorldGenLevel level, final BlockPos pos) {
        level.setBlock(pos, Blocks.SUSPICIOUS_SAND.defaultBlockState(), 3);
        level.getBlockEntity(pos, BlockEntityType.BRUSHABLE_BLOCK).ifPresent(brushableBlockEntity -> brushableBlockEntity.setLootTable(BuiltInLootTables.DESERT_WELL_ARCHAEOLOGY, pos.asLong()));
    }
    
    static {
        IS_SAND = BlockStatePredicate.forBlock(Blocks.SAND);
    }
}
