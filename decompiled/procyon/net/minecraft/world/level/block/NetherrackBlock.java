// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import java.util.Iterator;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class NetherrackBlock extends Block implements BonemealableBlock
{
    public static final MapCodec<NetherrackBlock> CODEC;
    
    public MapCodec<NetherrackBlock> codec() {
        return NetherrackBlock.CODEC;
    }
    
    public NetherrackBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        if (!level.getBlockState(pos.above()).propagatesSkylightDown()) {
            return false;
        }
        for (final BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (level.getBlockState(blockPos).is(BlockTags.NYLIUM)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        boolean flag = false;
        boolean flag2 = false;
        for (final BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            final BlockState blockState = level.getBlockState(blockPos);
            if (blockState.is(Blocks.WARPED_NYLIUM)) {
                flag2 = true;
            }
            if (blockState.is(Blocks.CRIMSON_NYLIUM)) {
                flag = true;
            }
            if (flag2 && flag) {
                break;
            }
        }
        if (flag2 && flag) {
            level.setBlock(pos, random.nextBoolean() ? Blocks.WARPED_NYLIUM.defaultBlockState() : Blocks.CRIMSON_NYLIUM.defaultBlockState(), 3);
        }
        else if (flag2) {
            level.setBlock(pos, Blocks.WARPED_NYLIUM.defaultBlockState(), 3);
        }
        else if (flag) {
            level.setBlock(pos, Blocks.CRIMSON_NYLIUM.defaultBlockState(), 3);
        }
    }
    
    @Override
    public Type getType() {
        return Type.NEIGHBOR_SPREADER;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(NetherrackBlock::new);
    }
}
