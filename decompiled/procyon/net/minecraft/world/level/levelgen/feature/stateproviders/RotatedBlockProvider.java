// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.stateproviders;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import com.mojang.serialization.MapCodec;

public class RotatedBlockProvider extends BlockStateProvider
{
    public static final MapCodec<RotatedBlockProvider> CODEC;
    private final Block block;
    
    public RotatedBlockProvider(final Block block) {
        this.block = block;
    }
    
    @Override
    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.ROTATED_BLOCK_PROVIDER;
    }
    
    @Override
    public BlockState getState(final RandomSource random, final BlockPos pos) {
        final Direction.Axis random2 = Direction.Axis.getRandom(random);
        return ((StateHolder<O, BlockState>)this.block.defaultBlockState()).trySetValue(RotatedPillarBlock.AXIS, random2);
    }
    
    static {
        CODEC = BlockState.CODEC.fieldOf("state").xmap((Function<? super BlockState, ?>)BlockBehaviour.BlockStateBase::getBlock, (Function<? super Object, ? extends BlockState>)Block::defaultBlockState).xmap((Function<? super Object, ? extends RotatedBlockProvider>)RotatedBlockProvider::new, rotatedBlockProvider -> rotatedBlockProvider.block);
    }
}
