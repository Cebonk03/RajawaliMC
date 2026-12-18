// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class TallFlowerBlock extends DoublePlantBlock implements BonemealableBlock
{
    public static final MapCodec<TallFlowerBlock> CODEC;
    
    @Override
    public MapCodec<TallFlowerBlock> codec() {
        return TallFlowerBlock.CODEC;
    }
    
    public TallFlowerBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        Block.popResource(level, pos, new ItemStack(this));
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TallFlowerBlock::new);
    }
}
