// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public interface EntityBlock
{
    BlockEntity newBlockEntity(final BlockPos p0, final BlockState p1);
    
    default <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return null;
    }
    
    default <T extends BlockEntity> GameEventListener getListener(final ServerLevel level, final T blockEntity) {
        Object listener;
        if (blockEntity instanceof GameEventListener.Provider) {
            final GameEventListener.Provider<?> provider = (GameEventListener.Provider<?>)blockEntity;
            listener = provider.getListener();
        }
        else {
            listener = null;
        }
        return (GameEventListener)listener;
    }
}
