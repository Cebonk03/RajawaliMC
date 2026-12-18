// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class SoulFireBlock extends BaseFireBlock
{
    public static final MapCodec<SoulFireBlock> CODEC;
    
    public MapCodec<SoulFireBlock> codec() {
        return SoulFireBlock.CODEC;
    }
    
    public SoulFireBlock(final Properties properties) {
        super(properties, 2.0f);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return this.canSurvive(state, level, pos) ? this.defaultBlockState() : Blocks.AIR.defaultBlockState();
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return canSurviveOnBlock(level.getBlockState(pos.below()));
    }
    
    public static boolean canSurviveOnBlock(final BlockState state) {
        return state.is(BlockTags.SOUL_FIRE_BASE_BLOCKS);
    }
    
    @Override
    protected boolean canBurn(final BlockState state) {
        return true;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SoulFireBlock::new);
    }
}
