// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class AbstractChestBlock<E extends BlockEntity> extends BaseEntityBlock
{
    protected final Supplier<BlockEntityType<? extends E>> blockEntityType;
    
    protected AbstractChestBlock(final Properties properties, final Supplier<BlockEntityType<? extends E>> blockEntityType) {
        super(properties);
        this.blockEntityType = blockEntityType;
    }
    
    @Override
    protected abstract MapCodec<? extends AbstractChestBlock<E>> codec();
    
    public abstract DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combine(final BlockState p0, final Level p1, final BlockPos p2, final boolean p3);
}
