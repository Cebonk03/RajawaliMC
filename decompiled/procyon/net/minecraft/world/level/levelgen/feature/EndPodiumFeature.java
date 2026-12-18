// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import java.util.Iterator;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class EndPodiumFeature extends Feature<NoneFeatureConfiguration>
{
    public static final int PODIUM_RADIUS = 4;
    public static final int PODIUM_PILLAR_HEIGHT = 4;
    public static final int RIM_RADIUS = 1;
    public static final float CORNER_ROUNDING = 0.5f;
    private static final BlockPos END_PODIUM_LOCATION;
    private final boolean active;
    
    public static BlockPos getLocation(final BlockPos pos) {
        return EndPodiumFeature.END_PODIUM_LOCATION.offset(pos);
    }
    
    public EndPodiumFeature(final boolean active) {
        super(NoneFeatureConfiguration.CODEC);
        this.active = active;
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        final BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        for (final BlockPos blockPos2 : BlockPos.betweenClosed(new BlockPos(blockPos.getX() - 4, blockPos.getY() - 1, blockPos.getZ() - 4), new BlockPos(blockPos.getX() + 4, blockPos.getY() + 32, blockPos.getZ() + 4))) {
            final boolean flag = blockPos2.closerThan(blockPos, 2.5);
            if (flag || blockPos2.closerThan(blockPos, 3.5)) {
                if (blockPos2.getY() < blockPos.getY()) {
                    if (flag) {
                        this.setBlock(worldGenLevel, blockPos2, Blocks.BEDROCK.defaultBlockState());
                    }
                    else {
                        if (blockPos2.getY() >= blockPos.getY()) {
                            continue;
                        }
                        if (this.active) {
                            this.dropPreviousAndSetBlock(worldGenLevel, blockPos2, Blocks.END_STONE);
                        }
                        else {
                            this.setBlock(worldGenLevel, blockPos2, Blocks.END_STONE.defaultBlockState());
                        }
                    }
                }
                else if (blockPos2.getY() > blockPos.getY()) {
                    if (this.active) {
                        this.dropPreviousAndSetBlock(worldGenLevel, blockPos2, Blocks.AIR);
                    }
                    else {
                        this.setBlock(worldGenLevel, blockPos2, Blocks.AIR.defaultBlockState());
                    }
                }
                else if (!flag) {
                    this.setBlock(worldGenLevel, blockPos2, Blocks.BEDROCK.defaultBlockState());
                }
                else if (this.active) {
                    this.dropPreviousAndSetBlock(worldGenLevel, new BlockPos(blockPos2), Blocks.END_PORTAL);
                }
                else {
                    this.setBlock(worldGenLevel, new BlockPos(blockPos2), Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (int i = 0; i < 4; ++i) {
            this.setBlock(worldGenLevel, blockPos.above(i), Blocks.BEDROCK.defaultBlockState());
        }
        final BlockPos blockPos3 = blockPos.above(2);
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            this.setBlock(worldGenLevel, blockPos3.relative(direction), ((StateHolder<O, BlockState>)Blocks.WALL_TORCH.defaultBlockState()).setValue(WallTorchBlock.FACING, direction));
        }
        return true;
    }
    
    private void dropPreviousAndSetBlock(final WorldGenLevel level, final BlockPos pos, final Block block) {
        if (!level.getBlockState(pos).is(block)) {
            level.destroyBlock(pos, true, null);
            this.setBlock(level, pos, block.defaultBlockState());
        }
    }
    
    static {
        END_PODIUM_LOCATION = BlockPos.ZERO;
    }
}
